package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.events.LivingEntityRotationEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.combat.AutoArmorModule;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.render.LineMeshRenderer;
import dev.tealaxdev.china.client.render.WorldBoxRenderer;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.ArmorSlot;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.mixin.LivingEntityAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Follow assist for elytra flight. With Baritone installed it hands the
 * navigation to Baritone's elytra pathfinder so walls and height changes are
 * handled; otherwise it aims at the target with silent (server-side) rotations
 * and steers vertically on its own.
 */
public class ElytraFollowerModule extends Module {
   private static final List<Item> CHESTPLATE_PRIORITY = List.of(
      Items.NETHERITE_CHESTPLATE,
      Items.DIAMOND_CHESTPLATE,
      Items.IRON_CHESTPLATE,
      Items.CHAINMAIL_CHESTPLATE,
      Items.GOLDEN_CHESTPLATE,
      Items.COPPER_CHESTPLATE,
      Items.LEATHER_CHESTPLATE
   );
   private static final int TRAIL_LENGTH = 40;
   private final Setting<Float> rangeSetting;
   private final Setting<Float> stopRangeSetting;
   private final Setting<FollowSideChoice> sideSetting;
   private final Setting<Float> heightSetting;
   private final Setting<Integer> predictTicksSetting;
   private final Setting<Boolean> takeOffSetting;
   private final Setting<Boolean> landSwapSetting;
   private final Setting<Boolean> avoidSetting;
   private final Setting<Boolean> baritoneSetting;
   private final Setting<Integer> repathSetting;
   private final Setting<Boolean> tightSpacesSetting;
   private final Setting<Boolean> friendSetting;
   private final Setting<Boolean> ignoreNakedsSetting;
   private final Setting<Boolean> renderSetting;
   private final Setting<Boolean> targetBoxSetting;
   private final Setting<Boolean> followBoxSetting;
   private final Setting<Boolean> aimLineSetting;
   private final Setting<Boolean> routeSetting;
   private final Setting<Color> colorSetting;
   private final Setting<Float> lineWidthSetting;
   private final ElapsedTimer repathTimer = new ElapsedTimer();
   private final ElapsedTimer swapTimer = new ElapsedTimer();
   private final Deque<Vec3> targetTrail = new ArrayDeque<>();
   private AutoArmorModule autoArmorModule;
   private Entity target;
   private Vec3 followPoint;
   private Vec3 aimPoint;
   private int savedElytraSlot = -1;
   private boolean flownWhileActive;
   private boolean baritonePathStarted;
   private boolean baritoneOwned;
   private boolean baritoneBlocked;
   private boolean inputOverridden;
   private Boolean savedTightSpaces;
   private boolean aimActive;
   private boolean aimInitialized;
   private float aimYaw;
   private float aimPitch;

   public ElytraFollowerModule() {
      super("ElytraFollower", "Follows a player while elytra flying; uses Baritone to path around obstacles.", ModuleCategory.MOVEMENT);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 64.0F, 8.0F, 256.0F).withUnit("m"));
      this.stopRangeSetting = this.add(new NumberSetting<>("StopRange", 4.0F, 0.0F, 32.0F).withUnit("m"));
      this.sideSetting = this.add(new EnumSetting<>("Side", FollowSideChoice.CENTER));
      Predicate<Object> heightVisibility = ignored -> this.sideSetting.getValue() != FollowSideChoice.CENTER;
      this.heightSetting = this.add(
         new NumberSetting<>("Height", 2.5F, 0.5F, 5.0F, heightVisibility).withUnit("m")
      );
      this.predictTicksSetting = this.add(new NumberSetting<>("PredictTicks", 2, 0, 10));
      this.takeOffSetting = this.add(new BooleanSetting("TakeOff", true));
      this.landSwapSetting = this.add(new BooleanSetting("LandSwap", true));
      this.avoidSetting = this.add(new BooleanSetting("Avoid", true));
      this.baritoneSetting = this.add(new BooleanSetting("Baritone", true));
      this.baritoneSetting.hideWithoutBaritone();
      this.repathSetting = this.add(new NumberSetting<>("Repath", 500, 100, 2000).withUnit("ms").dependsOn(this.baritoneSetting));
      this.repathSetting.hideWithoutBaritone();
      this.tightSpacesSetting = this.add(new BooleanSetting("TightSpaces", true).dependsOn(this.baritoneSetting));
      this.tightSpacesSetting.hideWithoutBaritone();
      this.friendSetting = this.add(new BooleanSetting("Friend", false));
      this.ignoreNakedsSetting = this.add(new BooleanSetting("IgnoreNakeds", false));
      this.renderSetting = this.add(new BooleanSetting("Render", true));
      this.targetBoxSetting = this.add(new BooleanSetting("TargetBox", true).dependsOn(this.renderSetting));
      this.followBoxSetting = this.add(new BooleanSetting("FollowBox", true).dependsOn(this.renderSetting));
      this.aimLineSetting = this.add(new BooleanSetting("AimLine", true).dependsOn(this.renderSetting));
      this.routeSetting = this.add(
         new BooleanSetting("Route", true).dependsOn(this.renderSetting, this.baritoneSetting)
      );
      this.routeSetting.hideWithoutBaritone();
      this.colorSetting = this.add(
         new ColorSetting("Color", new Color(0, 200, 255, 180)).dependsOn(this.renderSetting)
      );
      this.lineWidthSetting = this.add(
         new NumberSetting<>("LineWidth", 1.5F, 0.5F, 5.0F).dependsOn(this.renderSetting)
      );
   }

   @Override
   public void onEnable() {
      if (this.savedTightSpaces == null) {
         this.savedTightSpaces = ClientContext.baritoneBridge.getElytraTightSpaces();
      }
      ClientContext.baritoneBridge.setElytraTightSpaces(this.tightSpacesSetting.getValue());
      this.flownWhileActive = false;
   }

   @Override
   public void onDisable() {
      this.resetFollow();
      this.restoreElytra(true);
      if (this.savedTightSpaces != null) {
         ClientContext.baritoneBridge.setElytraTightSpaces(this.savedTightSpaces);
         this.savedTightSpaces = null;
      }
      this.baritoneBlocked = false;
      this.flownWhileActive = false;
   }

   @EventHandler
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent event) {
      if (this.isWorldUnavailable()) {
         this.resetFollow();
         return;
      }
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (player.isSpectator()) {
         this.resetFollow();
         return;
      }
      if (player.isFallFlying()) {
         this.flownWhileActive = true;
      }

      if (this.target == null || !this.isValidTarget(this.target)) {
         this.target = this.findTarget();
      }
      if (this.target == null) {
         this.resetFollow();
         return;
      }
      this.recordTrail(this.target);

      Vec3 pearlPoint = this.pearlFollowPoint(this.target);
      Vec3 followPoint;
      if (pearlPoint != null) {
         followPoint = pearlPoint.add(0.0D, this.verticalOffset(), 0.0D);
      } else {
         Vec3 predicted = this.predictPosition(this.target, this.predictTicksSetting.getValue());
         followPoint = predicted.add(
            0.0D,
            this.target.getBbHeight() * 0.5D + this.verticalOffset(),
            0.0D
         );
      }
      this.followPoint = followPoint;
      this.updateLandSwap(player, followPoint, pearlPoint != null);

      if (!player.isFallFlying()) {
         this.aimActive = false;
         if (!this.takeOffSetting.getValue() || !this.shouldTakeOff(player, followPoint, pearlPoint != null)) {
            this.resetFollow();
            return;
         }
         if (!this.ensureElytraEquipped()) {
            return;
         }
         this.attemptTakeOff(player);
         return;
      }

      if (this.useBaritone(followPoint)) {
         this.aimActive = false;
         this.aimPoint = null;
         return;
      }

      this.updateAim(player, followPoint);
      this.updateMovement(player, followPoint);
   }

   /**
    * Silent rotation: the movement packets and the physics for this tick use the
    * follow direction while the camera stays under the player's control.
    */
   @EventHandler(priority = -300)
   private void onTravelRotation(LivingEntityRotationEvent event) {
      if (!this.aimActive || event.isJump()) {
         return;
      }
      event.setYaw(this.aimYaw);
      event.setPitch(this.aimPitch);
      event.cancel();
   }

   @EventHandler(priority = -300)
   private void onSendPosition(LocalPlayerSendPositionEvent event) {
      if (!this.aimActive || event.getStage() != EventStage.Pre) {
         return;
      }
      event.setYaw(this.aimYaw);
      event.setPitch(this.aimPitch);
   }

   @EventHandler
   private void onWorldRender(WorldRenderEvent.Main event) {
      if (!this.renderSetting.getValue() || this.isWorldUnavailable()) {
         return;
      }
      Color color = this.colorSetting.getValue();
      float lineWidth = this.lineWidthSetting.getValue();
      float partialTick = event.getPartialTick();
      PoseStack poses = event.getPoseStack();
      this.renderTarget(poses, partialTick, color, lineWidth);
      this.renderFollowPoint(poses, partialTick, color, lineWidth);
      this.renderRoute(poses, color, lineWidth);
   }

   private void renderTarget(PoseStack poses, float partialTick, Color color, float lineWidth) {
      Entity current = this.target;
      if (!this.targetBoxSetting.getValue() || current == null
         || !current.isAlive() || current.level() != ClientAccess.cnclientMinecraft.level) {
         return;
      }
      Vec3 interpolated = current.getPosition(partialTick);
      AABB box = current.getBoundingBox()
         .move(interpolated.subtract(current.position()))
         .inflate(0.05D);
      WorldBoxRenderer.fillBox(poses, box, ColorUtils.withAlpha(color, 45));
      WorldBoxRenderer.outlineBox(poses, box, color, lineWidth);
   }

   private void renderFollowPoint(PoseStack poses, float partialTick, Color color, float lineWidth) {
      Vec3 point = this.followPoint;
      if (point == null) {
         return;
      }
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (this.aimLineSetting.getValue() && player != null) {
         Vec3 lineTarget = this.aimPoint != null ? this.aimPoint : point;
         LineMeshRenderer.begin(poses, lineWidth);
         LineMeshRenderer.addLine(player.getEyePosition(partialTick), lineTarget, color);
         LineMeshRenderer.draw();
      }
      if (this.followBoxSetting.getValue()) {
         AABB marker = AABB.ofSize(point, 0.35D, 0.35D, 0.35D);
         WorldBoxRenderer.fillBox(poses, marker, ColorUtils.withAlpha(color, 60));
         WorldBoxRenderer.outlineBox(poses, marker, color, lineWidth);
      }
   }

   private void renderRoute(PoseStack poses, Color color, float lineWidth) {
      if (!this.routeSetting.getValue()) {
         return;
      }
      List<? extends BlockPos> path = ClientContext.baritoneBridge.getElytraPath();
      if (path == null || path.size() < 2) {
         return;
      }
      LineMeshRenderer.begin(poses, lineWidth);
      Color routeColor = ColorUtils.withAlpha(color, 120);
      for (int index = 0; index < path.size() - 1; index++) {
         LineMeshRenderer.addLine(path.get(index).getCenter(), path.get(index + 1).getCenter(), routeColor);
      }
      LineMeshRenderer.draw();
   }

   /**
    * The target's ender pearl is followed while it is in the air so the module
    * reaches the landing spot instead of the thrower's current position.
    */
   private Vec3 pearlFollowPoint(Entity target) {
      if (ClientAccess.cnclientMinecraft.level == null) {
         return null;
      }
      List<ThrownEnderpearl> pearls = ClientAccess.cnclientMinecraft.level.getEntitiesOfClass(
         ThrownEnderpearl.class,
         target.getBoundingBox().inflate(96.0D),
         pearl -> pearl.isAlive() && pearl.getOwner() == target
      );
      ThrownEnderpearl closest = null;
      double closestDistance = Double.MAX_VALUE;
      for (ThrownEnderpearl pearl : pearls) {
         double distance = pearl.distanceToSqr(target);
         if (distance < closestDistance) {
            closestDistance = distance;
            closest = pearl;
         }
      }
      return closest == null ? null : this.predictPearlLanding(closest);
   }

   private Vec3 predictPearlLanding(ThrownEnderpearl pearl) {
      Vec3 position = pearl.position();
      Vec3 velocity = pearl.getDeltaMovement();
      for (int tick = 0; tick < 200; tick++) {
         Vec3 next = position.add(velocity);
         HitResult hit = ClientAccess.cnclientMinecraft.level.clip(
            new ClipContext(position, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, pearl)
         );
         if (hit.getType() != HitResult.Type.MISS) {
            return hit.getLocation();
         }
         position = next;
         velocity = velocity.scale(0.99D).add(0.0D, -0.03D, 0.0D);
         if (position.y < ClientAccess.cnclientMinecraft.level.getMinY() - 32) {
            break;
         }
      }
      return position;
   }

   private boolean shouldTakeOff(LocalPlayer player, Vec3 followPoint, boolean chasingPearl) {
      if (player.isPassenger() || player.isInWater() || player.isInLava()) {
         return false;
      }
      if (chasingPearl) {
         return true;
      }
      Entity current = this.target;
      return current instanceof LivingEntity living
         && (living.isFallFlying()
            || followPoint.y > player.getY() + 1.5D
            || player.position().distanceTo(followPoint) > this.stopRangeSetting.getValue() + 6.0D);
   }

   private void attemptTakeOff(LocalPlayer player) {
      if (player.onGround()) {
         this.inputOverridden = true;
         ClientContext.inputOverrides.requestJump(true);
         return;
      }
      if (!player.isFallFlying()) {
         PacketSender.sendStartFallFlying();
         player.startFallFlying();
      }
   }

   /**
    * Keeps a chestplate equipped while the module is on the ground so incoming
    * damage is reduced, and swaps the elytra back before the next takeoff.
    */
   private void updateLandSwap(LocalPlayer player, Vec3 followPoint, boolean chasingPearl) {
      if (this.savedElytraSlot != -1) {
         this.skipAutoArmor();
      }
      if (!this.landSwapSetting.getValue()) {
         this.restoreElytra(true);
         return;
      }
      if (player.isFallFlying()) {
         if (this.savedElytraSlot != -1) {
            this.ensureElytraEquipped();
         }
         return;
      }
      if (!this.flownWhileActive) {
         return;
      }
      if (this.takeOffSetting.getValue() && this.shouldTakeOff(player, followPoint, chasingPearl)) {
         if (this.savedElytraSlot != -1) {
            this.ensureElytraEquipped();
         }
         return;
      }
      if (!this.swapTimer.hasElapsed(250L)
         || !player.onGround() && player.getDeltaMovement().y > -0.1D
         || !PlayerStateUtils.isLocalWearingElytra()) {
         return;
      }
      this.equipLandingChestplate();
   }

   private void equipLandingChestplate() {
      if (!this.canSwapEquipment() || ClientAccess.cnclientMinecraft.screen != null) {
         return;
      }
      int inventorySlot = this.findLandingChestplate();
      if (inventorySlot == -1) {
         return;
      }
      int menuSlot = InventoryUtils.toMenuSlot(inventorySlot);
      if (menuSlot == -1) {
         return;
      }
      InventoryUtils.swapMenuSlots(menuSlot, ArmorSlot.CHESTPLATE.getContainerSlot());
      this.savedElytraSlot = menuSlot;
      this.swapTimer.reset();
      this.skipAutoArmor();
   }

   private int findLandingChestplate() {
      for (Item chestplate : CHESTPLATE_PRIORITY) {
         int slot = InventoryUtils.findInventorySlot(chestplate);
         if (slot != -1) {
            return slot;
         }
      }
      return -1;
   }

   private boolean ensureElytraEquipped() {
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (player == null) {
         return false;
      }
      if (PlayerStateUtils.isLocalWearingElytra()) {
         this.savedElytraSlot = -1;
         return true;
      }
      if (!this.canSwapEquipment() || !this.swapTimer.hasElapsed(250L)) {
         return false;
      }
      int menuSlot = -1;
      if (this.savedElytraSlot >= 0 && this.isElytraInSlot(player, this.savedElytraSlot)) {
         menuSlot = this.savedElytraSlot;
      } else {
         int inventorySlot = InventoryUtils.findInventorySlot(Items.ELYTRA);
         if (inventorySlot != -1) {
            menuSlot = InventoryUtils.toMenuSlot(inventorySlot);
         }
      }
      if (menuSlot == -1) {
         this.savedElytraSlot = -1;
         return false;
      }
      InventoryUtils.swapMenuSlots(menuSlot, ArmorSlot.CHESTPLATE.getContainerSlot());
      this.savedElytraSlot = -1;
      this.swapTimer.reset();
      this.skipAutoArmor();
      return false;
   }

   private void restoreElytra(boolean force) {
      if (this.savedElytraSlot == -1) {
         return;
      }
      if (PlayerStateUtils.isLocalWearingElytra()) {
         this.savedElytraSlot = -1;
         return;
      }
      if (force) {
         this.swapTimer.clear();
      }
      this.ensureElytraEquipped();
   }

   private boolean isElytraInSlot(LocalPlayer player, int menuSlot) {
      AbstractContainerMenu menu = player.containerMenu;
      return menuSlot >= 0
         && menuSlot < menu.slots.size()
         && menu.getSlot(menuSlot).getItem().is(Items.ELYTRA);
   }

   private boolean canSwapEquipment() {
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      return player != null && player.containerMenu == player.inventoryMenu;
   }

   private void skipAutoArmor() {
      if (this.autoArmorModule == null) {
         this.autoArmorModule = ClientContext.getModule(AutoArmorModule.class);
      }
      if (this.autoArmorModule != null && this.autoArmorModule.isToggled()) {
         this.autoArmorModule.skipNextArmorUpdate();
      }
   }

   private void updateAim(LocalPlayer player, Vec3 followPoint) {
      Vec3 resolvedAim = this.resolveAimPoint(player, followPoint);
      this.aimPoint = resolvedAim;
      float[] desired = RotationManager.getRotationsToPosition(resolvedAim);
      if (!this.aimInitialized) {
         this.aimYaw = player.getYRot();
         this.aimPitch = player.getXRot();
         this.aimInitialized = true;
      }
      float yawDelta = Mth.wrapDegrees(desired[0] - this.aimYaw);
      float pitchDelta = desired[1] - this.aimPitch;
      this.aimYaw = Mth.wrapDegrees(this.aimYaw + Mth.clamp(yawDelta, -35.0F, 35.0F));
      this.aimPitch = Mth.clamp(this.aimPitch + Mth.clamp(pitchDelta, -25.0F, 25.0F), -90.0F, 90.0F);
      this.aimActive = true;
   }

   /**
    * Keeps the straight line when it is clear; otherwise leans on the target's
    * own recent flight trail and, as a last resort, on a raised or sideways
    * detour so walls are not flown into head-on.
    */
   private Vec3 resolveAimPoint(LocalPlayer player, Vec3 followPoint) {
      if (!this.avoidSetting.getValue()) {
         return followPoint;
      }
      Vec3 eye = player.getEyePosition();
      if (this.isPathClear(eye, followPoint, player)) {
         return followPoint;
      }
      Vec3 trailPoint = this.findTrailAimPoint(player, eye, followPoint);
      if (trailPoint != null) {
         return trailPoint;
      }
      return this.findDetourAimPoint(player, eye, followPoint);
   }

   private Vec3 findTrailAimPoint(LocalPlayer player, Vec3 eye, Vec3 followPoint) {
      Vec3 direction = followPoint.subtract(eye);
      if (direction.lengthSqr() < 1.0E-6D) {
         return null;
      }
      direction = direction.normalize();
      int checked = 0;
      var iterator = this.targetTrail.descendingIterator();
      while (iterator.hasNext() && checked++ < 24) {
         Vec3 point = iterator.next();
         if (point.distanceToSqr(player.position()) < 1.0D) {
            continue;
         }
         if (point.subtract(eye).dot(direction) <= 0.0D) {
            continue;
         }
         if (this.isPathClear(eye, point, player)) {
            return point;
         }
      }
      return null;
   }

   private Vec3 findDetourAimPoint(LocalPlayer player, Vec3 eye, Vec3 followPoint) {
      Vec3 direction = followPoint.subtract(eye);
      double distance = direction.length();
      if (distance < 1.0E-4D) {
         return followPoint;
      }
      Vec3 normalized = direction.scale(1.0D / distance);
      double probe = Math.min(distance, 8.0D);
      HitResult hit = this.clipPath(eye, eye.add(normalized.scale(probe)), player);
      if (hit.getType() == HitResult.Type.MISS) {
         return followPoint;
      }
      Vec3 hitLocation = hit.getLocation();
      for (double height = 2.0D; height <= 10.0D; height += 2.0D) {
         Vec3 raised = hitLocation.add(0.0D, height, 0.0D);
         if (this.isPathClear(eye, raised, player)) {
            return raised;
         }
      }
      Vec3 horizontal = new Vec3(normalized.x, 0.0D, normalized.z);
      if (horizontal.lengthSqr() > 1.0E-6D) {
         horizontal = horizontal.normalize();
         Vec3 side = new Vec3(-horizontal.z, 0.0D, horizontal.x);
         for (double offset : new double[]{3.0D, -3.0D, 5.0D, -5.0D, 7.0D, -7.0D}) {
            Vec3 candidate = hitLocation.add(side.scale(offset)).add(0.0D, 1.5D, 0.0D);
            if (this.isPathClear(eye, candidate, player)) {
               return candidate;
            }
         }
      }
      return hitLocation.add(0.0D, 6.0D, 0.0D);
   }

   private boolean isPathClear(Vec3 from, Vec3 to, LocalPlayer player) {
      return this.clipPath(from, to, player).getType() == HitResult.Type.MISS;
   }

   private HitResult clipPath(Vec3 from, Vec3 to, LocalPlayer player) {
      return ClientAccess.cnclientMinecraft.level.clip(
         new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)
      );
   }

   private void recordTrail(Entity target) {
      Vec3 point = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
      Vec3 last = this.targetTrail.peekLast();
      if (last == null || last.distanceToSqr(point) > 0.04D) {
         this.targetTrail.addLast(point);
         while (this.targetTrail.size() > TRAIL_LENGTH) {
            this.targetTrail.removeFirst();
         }
      }
   }

   private void updateMovement(LocalPlayer player, Vec3 followPoint) {
      this.inputOverridden = true;
      if (player.position().distanceTo(followPoint) > this.stopRangeSetting.getValue()) {
         ClientContext.inputOverrides.requestMovement(1.0F, 0.0F);
         ClientContext.inputOverrides.requestForward(true);
      } else {
         ClientContext.inputOverrides.requestMovement(0.0F, 0.0F);
         ClientContext.inputOverrides.requestForward(false);
      }

      double heightDifference = followPoint.y - player.getY();
      if (heightDifference > 2.0D) {
         ClientContext.inputOverrides.requestJump(true);
         ClientContext.inputOverrides.requestSneak(false);
      } else if (heightDifference < -2.0D) {
         ClientContext.inputOverrides.requestSneak(true);
         ClientContext.inputOverrides.requestJump(false);
      } else {
         ClientContext.inputOverrides.requestJump(false);
         ClientContext.inputOverrides.requestSneak(false);
      }
   }

   private boolean useBaritone(Vec3 followPoint) {
      if (!this.baritoneSetting.getValue() || !ClientContext.baritoneBridge.isAvailable()) {
         this.cancelBaritonePath();
         return false;
      }
      this.applyTightSpaces();
      if (!ClientContext.baritoneBridge.isElytraReady()) {
         if (!this.baritoneBlocked) {
            this.baritoneBlocked = true;
            this.cancelBaritonePath();
         }
         // An external elytra path (for example from the /elytra command)
         // still owns the movement; do not fight it with manual steering.
         return ClientContext.baritoneBridge.isElytraActive();
      }
      this.baritoneBlocked = false;
      if (this.baritonePathStarted && !ClientContext.baritoneBridge.isElytraActive()) {
         this.baritonePathStarted = false;
         this.baritoneOwned = false;
      }

      BlockPos goal = BlockPos.containing(followPoint);
      if (!this.baritonePathStarted) {
         if (this.repathTimer.hasElapsed(this.repathSetting.getValue())) {
            this.repathTimer.reset();
            this.baritonePathStarted = ClientContext.baritoneBridge.pathElytraTo(goal);
            this.baritoneOwned = this.baritonePathStarted;
         }
         return this.baritonePathStarted;
      }

      BlockPos destination = ClientContext.baritoneBridge.getElytraDestination();
      if ((destination == null || destination.distSqr(goal) > 64.0D)
         && this.repathTimer.hasElapsed(this.repathSetting.getValue())) {
         this.repathTimer.reset();
         ClientContext.baritoneBridge.pathElytraTo(goal);
      }
      return true;
   }

   private void applyTightSpaces() {
      if (this.savedTightSpaces == null) {
         this.savedTightSpaces = ClientContext.baritoneBridge.getElytraTightSpaces();
      }
      boolean desired = this.tightSpacesSetting.getValue();
      if (ClientContext.baritoneBridge.getElytraTightSpaces() != desired) {
         ClientContext.baritoneBridge.setElytraTightSpaces(desired);
      }
   }

   /**
    * Uses the target's own fall-flying physics for the lead, mirroring the way
    * the target will actually move instead of a straight velocity extrapolation.
    */
   private Vec3 predictPosition(Entity target, int ticks) {
      Vec3 position = target.position();
      if (ticks <= 0 || !(target instanceof LivingEntity living) || !living.isFallFlying()) {
         return position;
      }
      Vec3 velocity = target.position().subtract(target.oldPosition());
      for (int index = 0; index < ticks; index++) {
         velocity = ((LivingEntityAccessor)living).cnclient$updateFallFlyingMovement(velocity);
         position = position.add(velocity);
      }
      return position;
   }

   private void cancelBaritonePath() {
      if (this.baritoneOwned) {
         ClientContext.baritoneBridge.cancelElytraProcess();
         this.baritoneOwned = false;
      }
      this.baritonePathStarted = false;
   }

   private void resetFollow() {
      this.target = null;
      this.followPoint = null;
      this.aimPoint = null;
      this.targetTrail.clear();
      this.cancelBaritonePath();
      this.aimActive = false;
      this.aimInitialized = false;
      this.releaseMovement();
   }

   private void releaseMovement() {
      if (!this.inputOverridden) {
         return;
      }
      ClientContext.inputOverrides.requestMovement(0.0F, 0.0F);
      ClientContext.inputOverrides.requestForward(false);
      ClientContext.inputOverrides.requestJump(false);
      ClientContext.inputOverrides.requestSneak(false);
      this.inputOverridden = false;
   }

   private double verticalOffset() {
      return switch (this.sideSetting.getValue()) {
         case ABOVE -> (double)this.heightSetting.getValue();
         case BELOW -> -(double)this.heightSetting.getValue();
         case CENTER -> 0.0D;
      };
   }

   private Entity findTarget() {
      Entity best = null;
      double bestDistance = Double.MAX_VALUE;
      for (Player candidate : ClientAccess.cnclientMinecraft.level.players()) {
         if (candidate == ClientAccess.cnclientMinecraft.player || !this.isValidTarget(candidate)) {
            continue;
         }
         if (this.ignoreNakedsSetting.getValue() && !PlayerStateUtils.hasArmor(candidate)) {
            continue;
         }
         double distance = ClientAccess.cnclientMinecraft.player.distanceToSqr(candidate);
         if (distance < bestDistance) {
            bestDistance = distance;
            best = candidate;
         }
      }
      return best;
   }

   private boolean matchesFriendFilter(Player player) {
      if (ClientContext.socialRegistry == null) {
         return !this.friendSetting.getValue();
      }
      boolean friend = ClientContext.socialRegistry.isFriendPlayer(player);
      return friend == this.friendSetting.getValue();
   }

   private boolean isValidTarget(Entity entity) {
      if (!(entity instanceof Player player) || entity == ClientAccess.cnclientMinecraft.player) {
         return false;
      }
      return player.isAlive()
         && !player.isCreative()
         && !player.isSpectator()
         && ClientAccess.cnclientMinecraft.player.distanceTo(player) <= this.rangeSetting.getValue()
         && this.matchesFriendFilter(player);
   }

   @Override
   public String getInfo() {
      return this.target == null ? null : this.target.getName().getString();
   }

   private enum FollowSideChoice implements NamedEntry {
      ABOVE("Above"),
      BELOW("Below"),
      CENTER("Center");

      private final String displayName;

      FollowSideChoice(String displayName) {
         this.displayName = displayName;
      }

      @Override
      public String getName() {
         return this.displayName;
      }
   }
}
