package dev.tealaxdev.china.client.modules.movement;

//#if MC_1_21_11
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.behavior.IPathingBehavior;
import baritone.api.process.IElytraProcess;
//#else
//#endif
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
import dev.tealaxdev.china.client.utils.combat.RaycastUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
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
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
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
public class ElytraTargetModule extends Module {
   private static final int TRAIL_LENGTH = 40;
   private final Setting<Float> rangeSetting;
   private final Setting<Float> stopRangeSetting;
   private final Setting<FollowSideChoice> sideSetting;
   private final Setting<Float> heightSetting;
   private final Setting<Integer> predictTicksSetting;
   private final Setting<Boolean> takeOffSetting;
   private final Setting<Boolean> landSwapSetting;
   private final Setting<Boolean> tempGlideSetting;
   private final Setting<Boolean> tempVerticalSetting;
   private final Setting<Boolean> groundFollowSetting;
   private final Setting<Boolean> avoidSetting;
   private final Setting<Boolean> playersSetting;
   private final Setting<Boolean> hostilesSetting;
   private final Setting<Boolean> passivesSetting;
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
   private final ElapsedTimer walkRepathTimer = new ElapsedTimer();
   private final ElapsedTimer walkStartTimer = new ElapsedTimer();
   private final ElapsedTimer groundStuckTimer = new ElapsedTimer();
   private final ElapsedTimer ignoredTimer = new ElapsedTimer();
   private final Deque<Vec3> targetTrail = new ArrayDeque<>();
   private AutoArmorModule autoArmorModule;
   private ElytraFlyModule elytraFlyModule;
   private LivingEntity target;
   private LivingEntity ignoredTarget;
   private Vec3 followPoint;
   private Vec3 aimPoint;
   private Vec3 smoothedAim;
   private Vec3 lastGroundPosition;
   private Float savedGlide;
   private ElytraFlyModule.VerticalChoice savedVertical;
   private BlockPos lastWalkGoal;
   private boolean walkPathStarted;
   private boolean forwardRequested;
   private boolean jumpRequested;
   private boolean sneakRequested;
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

   public ElytraTargetModule() {
      super("ElytraTarget", "Follows a player while elytra flying; uses Baritone to path around obstacles.", ModuleCategory.MOVEMENT);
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
      this.tempGlideSetting = this.add(new BooleanSetting("TempGlide", true));
      this.tempVerticalSetting = this.add(new BooleanSetting("TempVertical", true));
      this.groundFollowSetting = this.add(new BooleanSetting("GroundFollow", true));
      this.avoidSetting = this.add(new BooleanSetting("Avoid", true));
      this.playersSetting = this.add(new BooleanSetting("Players", true));
      this.hostilesSetting = this.add(new BooleanSetting("Hostiles", false));
      this.passivesSetting = this.add(new BooleanSetting("Passives", false));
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
//#if MC_1_21_11
         this.savedTightSpaces = elytraTightSpaces();
//#else
         this.savedTightSpaces = ClientContext.baritoneBridge.getElytraTightSpaces();
//#endif
      }
//#if MC_1_21_11
      setElytraTightSpaces(this.tightSpacesSetting.getValue());
//#else
      ClientContext.baritoneBridge.setElytraTightSpaces(this.tightSpacesSetting.getValue());
//#endif
      this.flownWhileActive = false;
      this.ignoredTarget = null;
   }

   @Override
   public void onDisable() {
      this.resetFollow();
      this.releaseAutoArmorFollow();
      if (this.savedTightSpaces != null) {
//#if MC_1_21_11
         setElytraTightSpaces(this.savedTightSpaces);
//#else
         ClientContext.baritoneBridge.setElytraTightSpaces(this.savedTightSpaces);
//#endif
         this.savedTightSpaces = null;
      }
      this.baritoneBlocked = false;
      this.flownWhileActive = false;
      this.ignoredTarget = null;
      this.lastGroundPosition = null;
   }

   @EventHandler
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent event) {
      if (this.isWorldUnavailable()) {
         this.resetFollow();
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player.isSpectator()) {
         this.resetFollow();
         return;
      }
      if (player.isFallFlying()) {
         this.flownWhileActive = true;
      }

      if (this.target == null || !this.isValidTarget(this.target)) {
         LivingEntity previousTarget = this.target;
         this.target = this.findTarget();
         if (this.target != previousTarget) {
            this.smoothedAim = null;
            // The trail belongs to the old target; keeping it made the
            // collision-avoidance aim follow the previous target's path.
            this.targetTrail.clear();
         }
      }
      if (this.target == null) {
         this.resetFollow();
         return;
      }
      this.recordTrail(this.target);

      Vec3 pearlPoint = this.target instanceof Player ? this.pearlFollowPoint(this.target) : null;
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
      this.updateArmorState(player, followPoint, pearlPoint != null);

      if (!player.isFallFlying()) {
         this.aimActive = false;
         this.cancelBaritonePath();
         this.restoreAdaptiveSettings();
         boolean wantsTakeOff = this.takeOffSetting.getValue()
            && this.shouldTakeOff(player, followPoint, pearlPoint != null);
         if (wantsTakeOff && this.ensureElytraEquipped()) {
            this.cancelGroundPath();
            this.releaseMovement();
            // Re-seed the aim from the camera for the coming flight so it does
            // not start from the yaw/pitch left over from the previous glide.
            this.aimInitialized = false;
            this.attemptTakeOff(player);
            return;
         }
         if (this.groundFollowSetting.getValue() && this.updateGroundFollow(player, followPoint)) {
            return;
         }
         this.resetFollow();
         return;
      }

      this.cancelGroundPath();
      if (this.useBaritone(followPoint)) {
         this.aimActive = false;
         this.aimPoint = null;
         this.restoreAdaptiveSettings();
         this.releaseMovement();
         return;
      }

      this.updateAdaptiveSettings(player, followPoint);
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
      if (this.elytraFlyMode() != ElytraFlyModule.ModeChoice.BOUNCE) {
         event.setPitch(this.aimPitch);
      }
      event.cancel();
   }

   @EventHandler(priority = -300)
   private void onSendPosition(LocalPlayerSendPositionEvent event) {
      if (!this.aimActive || event.getStage() != EventStage.Pre) {
         return;
      }
      event.setYaw(this.aimYaw);
      if (this.elytraFlyMode() != ElytraFlyModule.ModeChoice.BOUNCE) {
         event.setPitch(this.aimPitch);
      }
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
         || !current.isAlive() || current.level() != ClientAccess.mc().level) {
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
      LocalPlayer player = ClientAccess.mc().player;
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
//#if MC_1_21_11
      List<? extends BlockPos> path = elytraPath();
//#else
      List<? extends BlockPos> path = ClientContext.baritoneBridge.getElytraPath();
//#endif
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
      if (ClientAccess.mc().level == null) {
         return null;
      }
      List<ThrownEnderpearl> pearls = ClientAccess.mc().level.getEntitiesOfClass(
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
         HitResult hit = ClientAccess.mc().level.clip(
            new ClipContext(position, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, pearl)
         );
         if (hit.getType() != HitResult.Type.MISS) {
            return hit.getLocation();
         }
         position = next;
         velocity = velocity.scale(0.99D).add(0.0D, -0.03D, 0.0D);
         if (position.y < ClientAccess.mc().level.getMinY() - 32) {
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
      LivingEntity current = this.target;
      return current != null
         && (current.isFallFlying()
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
    * Hands the elytra/chestplate decision to AutoArmor so the module never
    * clicks inventory slots itself and follows the user's armor settings.
    */
   private void updateArmorState(LocalPlayer player, Vec3 followPoint, boolean chasingPearl) {
      AutoArmorModule autoArmor = this.autoArmor();
      if (autoArmor == null) {
         return;
      }
      boolean playerTarget = this.target instanceof Player;
//#if MC_1_21_11
      invokeAutoArmor(autoArmor, "setFollowFlightActive", 
//#else
      autoArmor.setFollowFlightActive(
//#endif
         this.landSwapSetting.getValue() && this.flownWhileActive && playerTarget
      );
      if (player.isFallFlying()) {
//#if MC_1_21_11
         invokeAutoArmor(autoArmor, "requestElytra", false);
//#else
         autoArmor.requestElytra(false);
//#endif
      } else if (this.takeOffSetting.getValue() && this.shouldTakeOff(player, followPoint, chasingPearl)) {
//#if MC_1_21_11
         invokeAutoArmor(autoArmor, "requestElytra", true);
//#else
         autoArmor.requestElytra(true);
//#endif
      } else {
//#if MC_1_21_11
         invokeAutoArmor(autoArmor, "requestElytra", false);
//#else
         autoArmor.requestElytra(false);
//#endif
      }
   }

   private boolean ensureElytraEquipped() {
      if (PlayerStateUtils.isLocalWearingElytra()) {
         return true;
      }
      AutoArmorModule autoArmor = this.autoArmor();
      if (autoArmor != null) {
//#if MC_1_21_11
         invokeAutoArmor(autoArmor, "requestElytra", true);
//#else
         autoArmor.requestElytra(true);
//#endif
      }
      return false;
   }

   private AutoArmorModule autoArmor() {
      if (this.autoArmorModule == null) {
         this.autoArmorModule = ClientContext.getModule(AutoArmorModule.class);
      }
      return this.autoArmorModule;
   }

   private void updateAim(LocalPlayer player, Vec3 followPoint) {
      ElytraFlyModule.ModeChoice mode = this.elytraFlyMode();
      Vec3 resolvedAim = this.resolveAimPoint(player, followPoint);
      this.aimPoint = resolvedAim;
      if (this.smoothedAim == null || this.smoothedAim.distanceToSqr(resolvedAim) > 64.0D) {
         this.smoothedAim = resolvedAim;
      } else {
         this.smoothedAim = this.smoothedAim.add(resolvedAim.subtract(this.smoothedAim).scale(0.45D));
      }
      float[] desired = RotationManager.getRotationsToPosition(this.smoothedAim);
      if (!this.aimInitialized) {
         this.aimYaw = player.getYRot();
         this.aimPitch = player.getXRot();
         this.aimInitialized = true;
      }
      float desiredPitch = desired[1];
      if (mode == ElytraFlyModule.ModeChoice.CONTROL) {
         desiredPitch = Mth.clamp(desiredPitch, -18.0F, 18.0F);
      } else if (mode == ElytraFlyModule.ModeChoice.PACKET) {
         desiredPitch = Mth.clamp(desiredPitch, -10.0F, 10.0F);
      }
      float yawError = Mth.wrapDegrees(desired[0] - this.aimYaw);
      float yawStep = Mth.clamp(yawError * 0.35F, -20.0F, 20.0F);
      this.aimYaw = Mth.wrapDegrees(this.aimYaw + yawStep);
      float pitchError = desiredPitch - this.aimPitch;
      float pitchStep = Mth.clamp(pitchError * 0.25F, -10.0F, 10.0F);
      this.aimPitch = Mth.clamp(this.aimPitch + pitchStep, -90.0F, 90.0F);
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
      return ClientAccess.mc().level.clip(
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
      double distance = player.position().distanceTo(followPoint);
      double stopRange = this.stopRangeSetting.getValue();
      if (distance > stopRange + 1.0D) {
         this.forwardRequested = true;
      } else if (distance < stopRange - 0.5D) {
         this.forwardRequested = false;
      }
      if (this.forwardRequested) {
         ClientContext.inputOverrides.requestMovement(1.0F, 0.0F);
         ClientContext.inputOverrides.requestForward(true);
      } else {
         ClientContext.inputOverrides.requestMovement(0.0F, 0.0F);
         ClientContext.inputOverrides.requestForward(false);
      }

      double heightDifference = followPoint.y - player.getY();
      if (!player.isFallFlying()) {
         this.jumpRequested = heightDifference > 0.5D || player.horizontalCollision;
         this.sneakRequested = false;
         ClientContext.inputOverrides.requestJump(this.jumpRequested);
         ClientContext.inputOverrides.requestSneak(false);
         return;
      }
      if (heightDifference > 2.5D) {
         this.jumpRequested = true;
         this.sneakRequested = false;
      } else if (heightDifference < -2.5D) {
         this.sneakRequested = true;
         this.jumpRequested = false;
      } else if (heightDifference > -1.5D && heightDifference < 1.5D) {
         this.jumpRequested = false;
         this.sneakRequested = false;
      }
      ClientContext.inputOverrides.requestJump(this.jumpRequested);
      ClientContext.inputOverrides.requestSneak(this.sneakRequested);
   }

   private boolean updateGroundFollow(LocalPlayer player, Vec3 followPoint) {
      if (this.useWalkBaritone()) {
         this.aimActive = false;
         this.aimPoint = null;
         this.releaseMovement();
         return true;
      }
      boolean moving = player.position().distanceTo(followPoint) > this.stopRangeSetting.getValue();
      if (moving && player.onGround()) {
         if (this.lastGroundPosition == null
            || this.lastGroundPosition.distanceToSqr(player.position()) > 0.09D) {
            this.lastGroundPosition = player.position();
            this.groundStuckTimer.reset();
         } else if (this.groundStuckTimer.hasElapsed(2500L)) {
            this.lastGroundPosition = null;
            this.ignoreCurrentTarget();
            this.resetFollow();
            return false;
         }
      } else {
         this.lastGroundPosition = null;
         this.groundStuckTimer.reset();
      }
      this.updateAim(player, followPoint);
      this.updateMovement(player, followPoint);
      return true;
   }

   private boolean useWalkBaritone() {
      if (!this.baritoneSetting.getValue() || !ClientContext.baritoneBridge.isAvailable()) {
         this.cancelGroundPath();
         return false;
      }
      LivingEntity current = this.target;
      if (current == null) {
         this.cancelGroundPath();
         return false;
      }
      BlockPos goal = current.blockPosition();
      boolean goalChanged = this.lastWalkGoal == null || this.lastWalkGoal.distSqr(goal) > 4.0D;
      if (goalChanged && this.walkRepathTimer.hasElapsed(this.repathSetting.getValue())) {
         this.walkRepathTimer.reset();
         this.walkStartTimer.reset();
         ClientContext.baritoneBridge.pathTo(goal);
         this.lastWalkGoal = goal;
         this.walkPathStarted = true;
         this.releaseMovement();
      }
      if (!this.walkPathStarted) {
         return false;
      }
//#if MC_1_21_11
      if (hasGroundPath()) {
//#else
      if (ClientContext.baritoneBridge.hasGroundPath()) {
//#endif
         return true;
      }
//#if MC_1_21_11
      if (groundPathCalculating() && !this.walkStartTimer.hasElapsed(4000L)) {
//#else
      if (ClientContext.baritoneBridge.isGroundPathCalculating() && !this.walkStartTimer.hasElapsed(4000L)) {
//#endif
         return true;
      }
      boolean reached = this.lastWalkGoal != null
         && ClientAccess.mc().player.blockPosition().distSqr(this.lastWalkGoal) <= 9.0D;
      if (!reached) {
         // Cancel while the flags still say a path is active: clearing them
         // first made cancelGroundPath() a no-op and left Baritone walking
         // while the manual aim/movement took over.
         this.cancelGroundPath();
         this.ignoreCurrentTarget();
         this.resetFollow();
      } else {
         this.walkPathStarted = false;
         this.lastWalkGoal = null;
      }
      return reached;
   }

   private void cancelGroundPath() {
      if (this.walkPathStarted) {
         ClientContext.baritoneBridge.cancelPathing();
         this.walkPathStarted = false;
      }
      this.lastWalkGoal = null;
   }

   private void ignoreCurrentTarget() {
      LivingEntity current = this.target;
      if (current != null) {
         this.ignoredTarget = current;
         this.ignoredTimer.reset();
      }
   }

   private boolean isIgnoredTarget(LivingEntity entity) {
      if (entity != this.ignoredTarget) {
         return false;
      }
      if (this.ignoredTimer.hasElapsed(5000L)) {
         this.ignoredTarget = null;
         return false;
      }
      return true;
   }

   private void updateAdaptiveSettings(LocalPlayer player, Vec3 followPoint) {
      boolean glideWanted = this.tempGlideSetting.getValue();
      boolean verticalWanted = this.tempVerticalSetting.getValue();
      ElytraFlyModule elytraFly = this.elytraFly();
      if (elytraFly == null || !elytraFly.isToggled() || !player.isFallFlying()) {
         this.restoreAdaptiveSettings();
         return;
      }
      if (glideWanted) {
         if (this.savedGlide == null) {
            this.savedGlide = elytraFly.glideSetting.getValue();
         }
         double heightError = player.getY() - followPoint.y;
         float glide = (float)Mth.clamp(heightError * 0.015D, 0.0D, 0.12D);
         elytraFly.glideSetting.setValue(glide);
      } else if (this.savedGlide != null) {
         elytraFly.glideSetting.setValue(this.savedGlide);
         this.savedGlide = null;
      }
      if (verticalWanted) {
         if (elytraFly.verticalSetting.getValue() == ElytraFlyModule.VerticalChoice.NONE) {
            if (this.savedVertical == null) {
               this.savedVertical = ElytraFlyModule.VerticalChoice.NONE;
            }
            elytraFly.verticalSetting.setValue(ElytraFlyModule.VerticalChoice.PLAIN);
         }
      } else if (this.savedVertical != null) {
         elytraFly.verticalSetting.setValue(this.savedVertical);
         this.savedVertical = null;
      }
   }

   private void restoreAdaptiveSettings() {
      ElytraFlyModule elytraFly = this.elytraFly();
      if (elytraFly != null) {
         if (this.savedGlide != null) {
            elytraFly.glideSetting.setValue(this.savedGlide);
         }
         if (this.savedVertical != null) {
            elytraFly.verticalSetting.setValue(this.savedVertical);
         }
      }
      this.savedGlide = null;
      this.savedVertical = null;
   }

   private ElytraFlyModule elytraFly() {
      if (this.elytraFlyModule == null) {
         this.elytraFlyModule = ClientContext.getModule(ElytraFlyModule.class);
      }
      return this.elytraFlyModule;
   }

   private ElytraFlyModule.ModeChoice elytraFlyMode() {
      ElytraFlyModule elytraFly = this.elytraFly();
      return elytraFly != null && elytraFly.isToggled() ? elytraFly.modeSetting.getValue() : null;
   }

   private boolean useBaritone(Vec3 followPoint) {
      if (!this.baritoneSetting.getValue() || !ClientContext.baritoneBridge.isAvailable()) {
         this.cancelBaritonePath();
         return false;
      }
      this.applyTightSpaces();
//#if MC_1_21_11
      if (!elytraReady()) {
//#else
      if (!ClientContext.baritoneBridge.isElytraReady()) {
//#endif
         if (!this.baritoneBlocked) {
            this.baritoneBlocked = true;
            this.cancelBaritonePath();
         }
         // An external elytra path (for example from the /elytra command)
         // still owns the movement; do not fight it with manual steering.
//#if MC_1_21_11
         return elytraActive();
//#else
         return ClientContext.baritoneBridge.isElytraActive();
//#endif
      }
      this.baritoneBlocked = false;
//#if MC_1_21_11
      if (this.baritonePathStarted && !elytraActive()) {
//#else
      if (this.baritonePathStarted && !ClientContext.baritoneBridge.isElytraActive()) {
//#endif
         this.baritonePathStarted = false;
         this.baritoneOwned = false;
      }

      BlockPos goal = BlockPos.containing(followPoint);
      if (!this.baritonePathStarted) {
         if (this.repathTimer.hasElapsed(this.repathSetting.getValue())) {
            this.repathTimer.reset();
//#if MC_1_21_11
            this.baritonePathStarted = pathElytra(goal);
//#else
            this.baritonePathStarted = ClientContext.baritoneBridge.pathElytraTo(goal);
//#endif
            this.baritoneOwned = this.baritonePathStarted;
         }
         return this.baritonePathStarted;
      }

//#if MC_1_21_11
      BlockPos destination = elytraDestination();
//#else
      BlockPos destination = ClientContext.baritoneBridge.getElytraDestination();
//#endif
      if ((destination == null || destination.distSqr(goal) > 64.0D)
         && this.repathTimer.hasElapsed(this.repathSetting.getValue())) {
         this.repathTimer.reset();
//#if MC_1_21_11
         pathElytra(goal);
//#else
         ClientContext.baritoneBridge.pathElytraTo(goal);
//#endif
      }
      return true;
   }

   private void applyTightSpaces() {
      if (this.savedTightSpaces == null) {
//#if MC_1_21_11
         this.savedTightSpaces = elytraTightSpaces();
//#else
         this.savedTightSpaces = ClientContext.baritoneBridge.getElytraTightSpaces();
//#endif
      }
      boolean desired = this.tightSpacesSetting.getValue();
//#if MC_1_21_11
      if (elytraTightSpaces() != desired) {
         setElytraTightSpaces(desired);
//#else
      if (ClientContext.baritoneBridge.getElytraTightSpaces() != desired) {
         ClientContext.baritoneBridge.setElytraTightSpaces(desired);
//#endif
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
//#if MC_1_21_11
         cancelElytra();
//#else
         ClientContext.baritoneBridge.cancelElytraProcess();
//#endif
         this.baritoneOwned = false;
      }
      this.baritonePathStarted = false;
   }

   private void resetFollow() {
      boolean hadTarget = this.target != null;
      this.target = null;
      this.followPoint = null;
      this.aimPoint = null;
      this.smoothedAim = null;
      this.forwardRequested = false;
      this.jumpRequested = false;
      this.sneakRequested = false;
      this.targetTrail.clear();
      this.cancelBaritonePath();
      this.cancelGroundPath();
      this.restoreAdaptiveSettings();
      this.aimActive = false;
      this.aimInitialized = false;
      this.lastGroundPosition = null;
      this.groundStuckTimer.reset();
      if (hadTarget) {
         // The follow flags are only re-evaluated while a target exists; a
         // target lost mid-takeoff would otherwise leave AutoArmor preferring
         // the elytra on the ground until the module is disabled.
         this.releaseAutoArmorFollow();
      }
      this.releaseMovement();
   }

   private void releaseAutoArmorFollow() {
      AutoArmorModule autoArmor = this.autoArmor();
      if (autoArmor == null) {
         return;
      }
//#if MC_1_21_11
      invokeAutoArmor(autoArmor, "setFollowFlightActive", false);
      invokeAutoArmor(autoArmor, "requestElytra", false);
//#else
      autoArmor.setFollowFlightActive(false);
      autoArmor.requestElytra(false);
//#endif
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

   private LivingEntity findTarget() {
      LocalPlayer player = ClientAccess.mc().player;
      List<LivingEntity> candidates = ClientAccess.mc().level.getEntitiesOfClass(
         LivingEntity.class,
         player.getBoundingBox().inflate(this.rangeSetting.getValue()),
         this::isValidTarget
      );
      LivingEntity best = null;
      double bestDistance = Double.MAX_VALUE;
      for (LivingEntity candidate : candidates) {
         double distance = player.distanceToSqr(candidate);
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

   private boolean isAllowedTargetType(LivingEntity entity) {
      if (entity instanceof Player) {
         return this.playersSetting.getValue();
      }
      if (entity instanceof Enemy) {
         return this.hostilesSetting.getValue();
      }
      if (entity instanceof Animal
         || entity instanceof WaterAnimal
         || entity instanceof AmbientCreature
         || entity instanceof AbstractVillager) {
         return this.passivesSetting.getValue();
      }
      return false;
   }

   private boolean isValidTarget(LivingEntity entity) {
      if (entity == ClientAccess.mc().player
         || !entity.isAlive()
         || entity.isSpectator()
         || this.isIgnoredTarget(entity)
         || !this.isAllowedTargetType(entity)
         || ClientAccess.mc().player.distanceTo(entity) > this.rangeSetting.getValue()) {
         return false;
      }
      if (entity instanceof Player player) {
         if (player.isCreative() || player.isSpectator()) {
            return false;
         }
         if (this.ignoreNakedsSetting.getValue() && !PlayerStateUtils.hasArmor(player)) {
            return false;
         }
         return this.matchesFriendFilter(player);
      }
      return RaycastUtils.hasVisibleEntitySample(entity);
   }

//#if MC_1_21_11
   // ---- 1.21.11 Baritone compatibility -----------------------------------
   // The 1.21.11 BaritoneBridge exposes only the ground-path subset of the
   // 26.1.2 API, so elytra state is read from Baritone directly.

   private static IBaritone baritone() {
      try {
         return BaritoneAPI.getProvider().getPrimaryBaritone();
      } catch (Throwable failure) {
         return null;
      }
   }

   private static IElytraProcess elytraProcess() {
      IBaritone instance = baritone();
      return instance == null ? null : instance.getElytraProcess();
   }

   private static IPathingBehavior pathingBehavior() {
      IBaritone instance = baritone();
      return instance == null ? null : instance.getPathingBehavior();
   }

   private boolean elytraReady() {
      LocalPlayer player = ClientAccess.mc().player;
      return player != null && PlayerStateUtils.isLocalWearingElytra();
   }

   private boolean elytraActive() {
      IElytraProcess process = elytraProcess();
      return process != null && process.isActive();
   }

   private boolean pathElytra(BlockPos goal) {
      IElytraProcess process = elytraProcess();
      if (process == null) {
         return false;
      }
      try {
         process.pathTo(goal);
         return process.isActive();
      } catch (RuntimeException failure) {
         return false;
      }
   }

   private BlockPos elytraDestination() {
      IElytraProcess process = elytraProcess();
      return process == null ? null : process.currentDestination();
   }

   private void cancelElytra() {
      IElytraProcess process = elytraProcess();
      if (process != null && process.isActive()) {
         process.onLostControl();
      }
   }

   private List<? extends BlockPos> elytraPath() {
      IBaritone instance = baritone();
      if (instance == null || !this.elytraActive()) {
         return null;
      }
      return instance.getPathingBehavior().getPath()
         .map(path -> path.positions()).orElse(null);
   }

   private boolean hasGroundPath() {
      IPathingBehavior pathing = pathingBehavior();
      return pathing != null && (pathing.hasPath() || pathing.isPathing());
   }

   private boolean groundPathCalculating() {
      IPathingBehavior pathing = pathingBehavior();
      return pathing != null && pathing.getInProgress().isPresent();
   }

   // 1.21.11 Baritone has no elytraAllowTightSpaces setting.
   private boolean elytraTightSpaces() {
      return false;
   }

   private void setElytraTightSpaces(boolean allowed) {
      // No-op on 1.21.11: the setting does not exist.
   }

   private static void invokeAutoArmor(AutoArmorModule module, String method, boolean value) {
      if (module == null) {
         return;
      }
      try {
         java.lang.reflect.Method target = module.getClass().getMethod(method, boolean.class);
         target.invoke(module, value);
      } catch (ReflectiveOperationException ignored) {
         // 1.21.11 AutoArmorModule has no follow-flight hooks. No-op.
      }
   }
//#else
//#endif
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

