package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * AntiElytraTarget: while elytra flying, locks the pitch and scales the
 * horizontal velocity. The multiplier is chosen by whether the crosshair is
 * on an entity, and jump/sneak override the vertical speed.
 *
 * <p>The pitch lock runs in {@link LocalPlayerPreTickEvent} (priority -400,
 * after ElytraFly's -300 pre-tick). The speed scaling runs on
 * {@link LocalPlayerMoveEvent} at priority -300: ElytraFly's own move handler
 * (-200) recomputes the movement vector from its flight mode, so scaling the
 * velocity earlier would be overwritten. Both modules therefore compose:
 * ElytraFly decides the movement, this module tunes its speed.</p>
 */
public class AntiElytraTargetModule extends Module {
   private final Setting<Float> speedWithTargetSetting;
   private final Setting<Float> speedNoTargetSetting;
   private final Setting<Float> speedLivingSetting;
   private final Setting<Float> pitchSetting;

   public AntiElytraTargetModule() {
      super(
         "AntiElytraTarget",
         "Locks elytra pitch and scales flight speed depending on whether your crosshair is on an entity.",
         ModuleCategory.MOVEMENT
      );
      this.speedWithTargetSetting = this.add(new NumberSetting<>("SpeedWithTarget", 1.65F, 1.0F, 2.0F));
      this.speedNoTargetSetting = this.add(new NumberSetting<>("SpeedNoTarget", 1.65F, 1.0F, 2.0F));
      this.speedLivingSetting = this.add(new NumberSetting<>("SpeedLiving", 1.0F, 1.0F, 4.0F));
      this.pitchSetting = this.add(new NumberSetting<>("Pitch", -35.0F, -90.0F, 90.0F).withUnit("°"));
   }

   @EventHandler(priority = -400)
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || !player.isFallFlying()) {
         return;
      }
      // Pitch only: it feeds this tick's travel() look vector. Velocity is
      // handled in onLocalPlayerMove, after ElytraFly has finished with it.
      player.setXRot(this.pitchSetting.getValue());
   }

   @EventHandler(priority = -300)
   private void onLocalPlayerMove(LocalPlayerMoveEvent event) {
      if (event.isCancelled() || this.isWorldUnavailable()) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || !player.isFallFlying()) {
         return;
      }
      float speed = this.hasTarget() ? this.speedWithTargetSetting.getValue() : this.speedNoTargetSetting.getValue();
      double verticalSpeed = event.getY();
      if (ClientAccess.mc().options.keyJump.isDown()) {
         verticalSpeed = 0.1D * this.speedLivingSetting.getValue();
      } else if (ClientAccess.mc().options.keyShift.isDown()) {
         verticalSpeed = -0.1D * this.speedLivingSetting.getValue();
      }
      event.setVelocity(new Vec3(event.getX() * speed, verticalSpeed, event.getZ() * speed));
   }

   private boolean hasTarget() {
      HitResult hitResult = ClientAccess.mc().hitResult;
      return hitResult instanceof EntityHitResult entityHit && entityHit.getEntity() != null;
   }
}
