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
 * VelocityElytra: enables the ForceVelocity module when you reach your start Y level.
 *
 * <p>It saves the Y level where it was enabled. After you leave that level,
 * every time you come back to it (within 0.01 blocks on Y, X and Z ignored)
 * it enables ForceVelocity for the configured amount of ticks.</p>
 */
public class VelocityElytraModule extends Module {
   private static final double RETURN_ACCURACY = 0.01D;
   private final Setting<Integer> ticksSetting;
   private double startY;
   private boolean hasStartY;
   private int remainingTicks;
   private boolean leftStart;
   private boolean enabledForceVelocity;

   @Override
   public String getInfo() {
      return "Real";
   }

   @Override
   public void onEnable() {
      this.startY = 0.0D;
      this.hasStartY = false;
      this.remainingTicks = 0;
      this.leftStart = false;
      this.enabledForceVelocity = false;
      if (!this.isWorldUnavailable() && ClientAccess.mc().player != null) {
         this.startY = ClientAccess.mc().player.getY();
         this.hasStartY = true;
      }
   }

   @Override
   public void onDisable() {
      this.stopForceVelocity();
      this.hasStartY = false;
      this.remainingTicks = 0;
      this.leftStart = false;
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
      if (!this.hasStartY) {
         this.startY = player.getY();
         this.hasStartY = true;
         return;
      }
      if (this.remainingTicks > 0) {
         this.remainingTicks--;
         if (this.remainingTicks <= 0) {
            this.stopForceVelocity();
         }
         return;
      }
      double yDifference = Math.abs(player.getY() - this.startY);
      if (yDifference > RETURN_ACCURACY) {
         this.leftStart = true;
         return;
      }
      if (this.leftStart) {
         this.leftStart = false;
         this.startForceVelocity();
         this.remainingTicks = this.ticksSetting.getValue();
         if (this.remainingTicks <= 1) {
            this.stopForceVelocity();
            this.remainingTicks = 0;
         }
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
      super("VelocityElytra", "Enables ForceVelocity when you return to your start Y level.", ModuleCategory.MOVEMENT, new String[0]);
      this.ticksSetting = this.add(new NumberSetting<>("Ticks", 20, 1, 1000).withUnit("t"));
   }
}
