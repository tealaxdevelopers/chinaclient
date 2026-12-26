package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.BypassProfileChoice;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public class InstantStopModule extends Module {
   private final Setting<ModeChoice> modeSetting;
   private final Setting<Double> minSpeedSetting;
   private final Setting<Double> releaseRatioSetting;
   private final Setting<Double> chanceSetting;
   private final Setting<Boolean> stopSprintSetting;
   private final Setting<BypassProfileChoice> profileSetting;
   private final ElapsedTimer brakeTimer;
   private double lastSpeed;
   private double lastForward;

   public InstantStopModule() {
      super("InstantStop", "Brakes for one tick when you release forward.", ModuleCategory.MOVEMENT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", ModeChoice.GROUND));
      this.minSpeedSetting = this.add(new NumberSetting<>("MinSpeed", 0.09D, 0.01D, 0.5D));
      this.releaseRatioSetting = this.add(new NumberSetting<>("ReleaseRatio", 82.0D, 10.0D, 99.0D).withUnit("%"));
      this.chanceSetting = this.add(new NumberSetting<>("Chance", 100.0D, 0.0D, 100.0D).withUnit("%"));
      this.stopSprintSetting = this.add(new BooleanSetting("StopSprint", true));
      this.profileSetting = this.add(new EnumSetting<>("Profile", BypassProfileChoice.VANILLA));
      this.brakeTimer = new ElapsedTimer();
   }

   @EventHandler
   private void onMove(LocalPlayerMoveEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || player.isInWater() || player.isInLava()) {
         this.resetState();
         return;
      }
      ModeChoice mode = this.modeSetting.getValue();
      boolean eligible = mode == ModeChoice.BOTH
         || (mode == ModeChoice.GROUND && player.onGround())
         || (mode == ModeChoice.AIR && !player.onGround());
      Vec3 velocity = event.getVelocity();
      double speed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
      if (!eligible) {
         this.lastSpeed = speed;
         this.lastForward = 0.0D;
         return;
      }
      double yaw = Math.toRadians(player.getYRot());
      double forwardX = -Math.sin(yaw);
      double forwardZ = Math.cos(yaw);
      double forwardSpeed = velocity.x * forwardX + velocity.z * forwardZ;
      boolean slowed = this.lastSpeed >= this.minSpeedSetting.getValue()
         && speed < this.lastSpeed * (this.releaseRatioSetting.getValue() * 0.01D);
      boolean reversed = this.lastForward >= 0.06D && forwardSpeed < this.lastForward * 0.55D;
      if ((slowed || reversed)
         && this.brakeTimer.hasElapsed(120L)
         && ThreadLocalRandom.current().nextDouble(100.0D) < this.chanceSetting.getValue()) {
         double keep = 1.0D - this.profileSetting.getValue().strengthFactor();
         event.setVelocity(new Vec3(velocity.x * keep, event.getY(), velocity.z * keep));
         if (this.stopSprintSetting.getValue()) {
            player.setSprinting(false);
         }
         this.resetState();
         this.brakeTimer.reset();
         return;
      }
      this.lastSpeed = speed;
      this.lastForward = Math.max(0.0D, forwardSpeed);
   }

   private void resetState() {
      this.lastSpeed = 0.0D;
      this.lastForward = 0.0D;
   }

   @Override
   public void onEnable() {
      this.resetState();
      this.brakeTimer.clear();
   }

   @Override
   public void onDisable() {
      this.resetState();
   }

   public enum ModeChoice implements NamedEntry {
      GROUND("Ground"),
      AIR("Air"),
      BOTH("Both");

      private final String displayName;

      ModeChoice(String displayName) {
         this.displayName = displayName;
      }

      @Override
      public String getName() {
         return this.displayName;
      }
   }
}
