package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import net.minecraft.client.player.LocalPlayer;

public final class HoleSnapChargeController implements ClientAccess {
   private final HoleSnapModule module;
   private int chargeTicks;
   private boolean drainingCharge;

   public HoleSnapChargeController(HoleSnapModule module) {
      this.module = module;
      ClientAccess.eventBus.subscribe(this);
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      if (!this.module.isToggled()) {
         // The controller is subscribed for the whole client lifetime; without
         // this guard the charge kept filling while the module was off, so the
         // next enable started with a full charge it never earned.
         return;
      }
      if (ClientContext.playerTickController.getMultiplier() > 1.0F) {
         this.drainingCharge = true;
      }
      boolean moving = this.isPlayerMoving();
      if (!moving) {
         this.drainingCharge = false;
      }
      if (moving && this.drainingCharge) {
         this.chargeTicks = Math.max(0, this.chargeTicks - 1);
      } else {
         int maximumCharge = this.module.chargeSetting.getValue();
         this.chargeTicks = Math.min(maximumCharge, this.chargeTicks + 1);
      }
   }

   /**
    * Drops the charge accumulated in a previous session. Called from the module
    * toggle so a re-enable never inherits a full charge or a stuck drain latch.
    */
   public void reset() {
      this.chargeTicks = 0;
      this.drainingCharge = false;
   }

   public void requestShift() {
      if (this.chargeTicks <= 0 || !this.isPlayerMoving()
         || !ClientAccess.mc().player.onGround()
         || ClientContext.playerStateTracker.getGroundedTicks() <= 1) {
         return;
      }
      float factor = (this.module.factorSetting.getValue()).intValue();
      ClientContext.playerTickController.requestMultiplier(this.module, factor);
   }

   private boolean isPlayerMoving() {
      LocalPlayer player = ClientAccess.mc().player;
      return player.position().distanceToSqr(player.xo, player.yo, player.zo) > 0.0;
   }
}
