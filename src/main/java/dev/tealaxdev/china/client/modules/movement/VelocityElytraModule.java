package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import net.minecraft.client.player.LocalPlayer;

/**
 * VelocityElytra: enables the ForceVelocity module when you touch or cross
 * your start Y level.
 *
 * <p>It saves the Y level where it was enabled. Every tick it checks if the
 * player touched that level (within 0.01 blocks) or skipped it (previous Y and
 * current Y are on different sides of it). If yes, it enables ForceVelocity
 * for the configured amount of ticks. X and Z are ignored.</p>
 */
public class VelocityElytraModule extends Module {
   private static final double RETURN_ACCURACY = 0.01D;
   private final Setting<Integer> ticksSetting;
   private double startY;
   private double previousY;
   private boolean hasStartY;
   private int remainingTicks;
   private boolean enabledForceVelocity;

   @Override
   public String getInfo() {
      return "Real";
   }

   @Override
   public void onEnable() {
      this.startY = 0.0D;
      this.previousY = 0.0D;
      this.hasStartY = false;
      this.remainingTicks = 0;
      this.enabledForceVelocity = false;
      if (!this.isWorldUnavailable() && ClientAccess.mc().player != null) {
         this.startY = ClientAccess.mc().player.getY();
         this.previousY = this.startY;
         this.hasStartY = true;
      }
   }

   @Override
   public void onDisable() {
      this.stopForceVelocity();
      this.hasStartY = false;
      this.remainingTicks = 0;
   }

   @EventHandler
   private void onLocalPlayerPreTickEvent(LocalPlayerPreTickEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return;
      }
      double currentY = player.getY();
      if (!this.hasStartY) {
         this.startY = currentY;
         this.previousY = currentY;
         this.hasStartY = true;
         return;
      }
      if (this.remainingTicks > 0) {
         this.remainingTicks--;
         if (this.remainingTicks <= 0) {
            this.stopForceVelocity();
         }
      }
      double lowestY = Math.min(this.previousY, currentY);
      double highestY = Math.max(this.previousY, currentY);
      boolean touchedOrCrossed = this.startY >= lowestY - RETURN_ACCURACY
         && this.startY <= highestY + RETURN_ACCURACY;
      this.previousY = currentY;
      if (!touchedOrCrossed) {
         return;
      }
      this.startForceVelocity();
      this.remainingTicks = this.ticksSetting.getValue();
      if (this.remainingTicks <= 1) {
         this.stopForceVelocity();
         this.remainingTicks = 0;
      }
   }

   private void startForceVelocity() {
      ForceVelocityModule forceVelocity = ClientContext.getModule(ForceVelocityModule.class);
      if (forceVelocity == null) {
         return;
      }
      if (!forceVelocity.isToggled()) {
         forceVelocity.enable();
         this.enabledForceVelocity = true;
      }
   }

   private void stopForceVelocity() {
      if (!this.enabledForceVelocity) {
         return;
      }
      this.enabledForceVelocity = false;
      ForceVelocityModule forceVelocity = ClientContext.getModule(ForceVelocityModule.class);
      if (forceVelocity != null) {
         forceVelocity.disable();
      }
   }

   public VelocityElytraModule() {
      super("VelocityElytra", "Enables ForceVelocity when you touch or cross your start Y level.", ModuleCategory.MOVEMENT, new String[0]);
      this.ticksSetting = this.add(new NumberSetting<>("Ticks", 20, 1, 1000).withUnit("t"));
   }
}
