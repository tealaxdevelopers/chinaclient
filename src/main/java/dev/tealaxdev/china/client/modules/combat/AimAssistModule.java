/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.utils.inventory.ItemUtils;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.math.MathConstants;
import java.util.Comparator;
import java.util.stream.Stream;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public class AimAssistModule extends Module {
   private final Setting<Float> rangeSetting;
   private final Setting<Float> speedSetting;
   private final Setting<Float> fovSetting;
   private final Setting<Boolean> onlyWeaponSetting;
   private final Setting<Boolean> ignoreInvisibleSetting;
   private final Setting<Boolean> lockTargetSetting;
   private final Setting<Boolean> friendsSetting;
   private final Setting<Boolean> instantSetting;
   private AbstractClientPlayer targetPlayer;

   public AimAssistModule() {
      super("AimAssist", "Helps you aiming at players.", ModuleCategory.COMBAT, new String[0]);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 4.0F, 1.0F, 6.0F).withUnit("m"));
      this.speedSetting = this.add(new NumberSetting<>("Speed", 1.0F, 0.1F, 15.0F));
      this.fovSetting = this.add(new NumberSetting<>("Fov", 90.0F, 1.0F, 360.0F));
      this.onlyWeaponSetting = this.add(new BooleanSetting("OnlyWeapon", true));
      this.ignoreInvisibleSetting = this.add(new BooleanSetting("IgnoreInvisible", true));
      this.lockTargetSetting = this.add(new BooleanSetting("LockTarget", true));
      this.friendsSetting = this.add(new BooleanSetting("Friends", true));
      this.instantSetting = this.add(new BooleanSetting("Instant", false));
   }

   @Override
   public void onDisable() {
      this.targetPlayer = null;
   }

   @EventHandler
   private void onWorldRender(WorldRenderEvent.Main event) {
      if (this.isWorldUnavailable() || ClientAccess.cnclientMinecraft.screen != null) {
         return;
      }

      if (!(ClientAccess.cnclientMinecraft.player.getMainHandItem().getItem() instanceof AxeItem)) {
         if (!ItemUtils.isSword(ClientAccess.cnclientMinecraft.player.getMainHandItem())) {
            if (this.onlyWeaponSetting.getValue()) {
               return;
            }
         }
      }

      boolean keepTarget = false;
      if (this.targetPlayer != null) {
         keepTarget = this.lockTargetSetting.getValue();
      }
      if (!keepTarget) {
         Stream<AbstractClientPlayer> players = ClientAccess.cnclientMinecraft.level.players().stream();
         Comparator<AbstractClientPlayer> byDistance = Comparator.comparing(candidate -> {
            return ClientAccess.cnclientMinecraft.player.distanceTo(candidate);
         });
         this.targetPlayer = players.sorted(byDistance).filter(this::isValidTarget).findFirst().orElse(null);
      }

      AbstractClientPlayer checkedTarget = this.targetPlayer;

      if (!this.isValidTarget(checkedTarget)) {
         this.targetPlayer = null;
         return;
      }
      if (ClientAccess.cnclientMinecraft.crosshairPickEntity == this.targetPlayer) {
         return;
      }

      AbstractClientPlayer aimedTarget = this.targetPlayer;
      AABB bounds = aimedTarget.getBoundingBox();
      Vec3 center = bounds.getCenter();
      float[] rotations = RotationManager.getRotationsToPosition(center);
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      float targetYaw = rotations[0];
      float targetPitch = Mth.clamp(rotations[1], -90.0F, 90.0F);

      if (this.instantSetting.getValue()) {
         player.setYRot(targetYaw);
         player.setXRot(targetPitch);
         return;
      }

      float partialTick = RenderUtils.getPartialTick();
      float viewYaw = player.getViewYRot(partialTick);
      float viewPitch = player.getViewXRot(partialTick);
      double yawDifference = Mth.degreesDifference(viewYaw, targetYaw);
      double pitchDifference = Mth.degreesDifference(viewPitch, targetPitch);
      if (Math.abs(yawDifference) < 0.5D && Math.abs(pitchDifference) < 0.5D) {
         return;
      }

      // "Speed" is the fraction of the remaining angle covered per frame in
      // percent, so 1 means roughly one percent per rendered frame on both axes.
      float speedValue = this.speedSetting.getValue();
      float stepFactor = Mth.clamp(speedValue * 0.01F, 0.0F, 1.0F);
      player.setYRot(viewYaw - (float)(yawDifference * stepFactor));
      player.setXRot(Mth.clamp(viewPitch - (float)(pitchDifference * stepFactor), -90.0F, 90.0F));
   }

   private boolean isValidTarget(Entity entity) {
      if (!(entity instanceof Player) || entity == ClientAccess.cnclientMinecraft.player) {
         return false;
      }

      if (!entity.isAlive()) {
         return false;
      }

      if (this.ignoreInvisibleSetting.getValue() && entity.isInvisible()) {
         return false;
      }

      double fieldOfView = (this.fovSetting.getValue()).floatValue();
      if (!isWithinFov(entity, fieldOfView)) {
         return false;
      }

      float distance = ClientAccess.cnclientMinecraft.player.distanceTo(entity);

      Float rangeValue = this.rangeSetting.getValue();
      if (!(distance <= rangeValue)) {
         return false;
      }

      if (this.friendsSetting.getValue()) {
         SocialRegistry socialRegistry = ClientContext.socialRegistry;

         String name = ((Player)entity).getGameProfile().name();

         if (socialRegistry.isFriendName(name)) {
            return false;
         }
      }
      return hasLineOfSight(entity);
   }

   private boolean hasLineOfSight(Entity entity) {
      Vec3 start = new Vec3(ClientAccess.cnclientMinecraft.player.getX(),
         ClientAccess.cnclientMinecraft.player.getY() + ClientAccess.cnclientMinecraft.player.getEyeHeight(),
         ClientAccess.cnclientMinecraft.player.getZ());
      Vec3 feet = new Vec3(entity.getX(), entity.getY(), entity.getZ());
      ClientLevel feetWorld = ClientAccess.cnclientMinecraft.level;
      ClipContext feetRay = new ClipContext(start, feet, Block.COLLIDER, Fluid.NONE, ClientAccess.cnclientMinecraft.player);

      BlockHitResult feetHit = ((BlockGetter)feetWorld).clip(feetRay);
      if (feetHit.getType() == Type.MISS) {
         return true;
      }
      Vec3 eyes = new Vec3(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ());
      ClientLevel eyesWorld = ClientAccess.cnclientMinecraft.level;
      ClipContext eyesRay = new ClipContext(start, eyes, Block.COLLIDER, Fluid.NONE, ClientAccess.cnclientMinecraft.player);
      BlockHitResult eyesHit = ((BlockGetter)eyesWorld).clip(eyesRay);
      return eyesHit.getType() == Type.MISS;
   }

   private static boolean isWithinFov(Entity entity, double fieldOfView) {
      if (fieldOfView >= MathConstants.FULL_TURN_DEGREES) {
         return true;
      }

      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      float partialTick = RenderUtils.getPartialTick();
      float viewYaw = player.getViewYRot(partialTick);
      double yawDifference = Mth.degreesDifference(viewYaw, yawToEntity(entity));
      return Math.abs(yawDifference) <= fieldOfView * MathConstants.ONE_HALF;
   }

   private static float yawToEntity(Entity entity) {
      double targetX = entity.getX();
      LocalPlayer xPlayer = ClientAccess.cnclientMinecraft.player;

      double deltaX = targetX - xPlayer.getX();
      double targetZ = entity.getZ();
      LocalPlayer zPlayer = ClientAccess.cnclientMinecraft.player;
      double deltaZ = targetZ - zPlayer.getZ();
      double angle = Math.atan2(deltaX, deltaZ);
      double degrees = angle * 57.2957795D;
      return (float)(degrees * -1.0D);
   }
}
