/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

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
         || ClientAccess.cnclientMinecraft.player.isFallFlying() || this.speedModule.shouldYieldToObstaclePasser()) {
         return;
      }
      double speed = this.speedModule.speedSetting.getValue();
      MovementPhysics.applyHorizontalMotion(event, MovementPhysics.applySpeedEffects(false, speed));
   }
}
