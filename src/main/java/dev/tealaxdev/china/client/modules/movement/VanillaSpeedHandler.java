package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.utils.movement.MovementPhysics;


public final class VanillaSpeedHandler extends SpeedModeHandler {
   public VanillaSpeedHandler(SpeedModule speedModule) {
      super(speedModule);
   }

   @Override
   public void onMove(LocalPlayerMoveEvent event) {
      if (this.speedModule.shouldPauseInBlocks() || this.speedModule.shouldPauseInLiquid()
         || ClientAccess.mc().player.isFallFlying() || this.speedModule.shouldYieldToObstaclePasser()) {
         return;
      }
      double speed = this.speedModule.speedSetting.getValue();
      double[] motion = MovementPhysics.applyHorizontalMotion(
         event, MovementPhysics.applySpeedEffects(false, speed)
      );
      if (this.speedModule.avoidUnloadedSetting.getValue()) {
         // Flying into an unloaded chunk gets rubber-banded back by the
         // server; halt the movement instead (openboze Speed "AvoidUnloaded").
         int ticks = this.speedModule.avoidUnloadedTicksSetting.getValue();
         double aheadX = ClientAccess.mc().player.getX() + motion[0] * ticks;
         double aheadZ = ClientAccess.mc().player.getZ() + motion[1] * ticks;
         if (!MovementPhysics.isChunkLoadedAt(aheadX, aheadZ)) {
            event.setHorizontalVelocity(0.0, 0.0);
         }
      }
   }
}
