package dev.tealaxdev.china.client.utils.movement;

import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.movement.SpeedModeHandler;
import dev.tealaxdev.china.client.modules.movement.LongJumpModule;
import dev.tealaxdev.china.client.modules.movement.SpeedModule;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class StrictStrafeSpeedHandler extends SpeedModeHandler {
   private static LongJumpModule longJumpModule;

   @Override
   public void onRotationUpdate() {
      if (this.shouldPauseStrictStrafe() || !MovementPhysics.isLocalPlayerMoving()
         || !ClientAccess.mc().player.verticalCollisionBelow) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      double[] motion = MovementPhysics.getHorizontalMotion(player.getYRot(), player.input, 1.0D);
      float movementYaw = (float)(Math.toDegrees(Math.atan2(motion[1], motion[0])) - MathConstants.NINETY_DEGREES);
      float radians = (float)Math.toRadians((double)movementYaw);
      Vec3 velocity = player.getDeltaMovement();
      player.setDeltaMovement(velocity.x, 0.4D + MovementPhysics.getJumpBoost(), velocity.z);
      player.addDeltaMovement(new Vec3(-Mth.sin((double)radians) * 0.2F, 0.0, Mth.cos((double)radians) * 0.2F));
      player.setSprinting(true);
   }

   public StrictStrafeSpeedHandler(SpeedModule speedModule) {
      super(speedModule);
   }

   @Override
   public void onMove(LocalPlayerMoveEvent event) {
      if (this.shouldPauseStrictStrafe()) {
         // Same owner/skip shape as StrafeSpeedHandler: the pause guard sits
         // above the request/release pair, so release here too.
         ClientContext.tickRateController.releaseMultiplier(this.speedModule);
         return;
      }
      if (this.speedModule.useTimerSetting.getValue()
         && ClientContext.serverStateManager.getSetbackTimer().hasElapsed(250L)) {
         ClientContext.tickRateController.requestMultiplier(this.speedModule, 1.0888F);
      } else {
         // Covers both the setback guard and UseTimer being switched off:
         // a request from an earlier tick must not outlive either.
         ClientContext.tickRateController.releaseMultiplier(this.speedModule);
      }
      if (!MovementPhysics.isLocalPlayerMoving()) {
         event.setHorizontalVelocity(0.0, 0.0);
         return;
      }
      double speed = MovementPhysics.getBaseMoveSpeed(false);
      if (ClientContext.serverStateManager.getSetbackTimer().hasElapsed(500L)) {
         speed = Math.max(speed, Math.hypot(event.getX(), event.getZ()));
      }
      MovementPhysics.applyHorizontalMotion(event, speed);
   }

   private boolean shouldPauseStrictStrafe() {
      var player = ClientAccess.mc().player;
      if (player == null) return true;
      return this.speedModule.shouldPauseInBlocks() || this.speedModule.shouldPauseInLiquid()
         || PlayerStateUtils.isHungerLimited() || player.isFallFlying()
         || player.isSpectator() || (longJumpModule != null && longJumpModule.isToggled());
   }

   public static void bindModules(ModuleRegistry modules) {
      longJumpModule = (LongJumpModule)modules.getModule(
         LongJumpModule.class
      );
   }

}
