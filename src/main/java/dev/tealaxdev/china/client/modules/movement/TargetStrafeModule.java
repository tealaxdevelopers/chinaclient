package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.managers.InputOverrideManager;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.BypassProfileChoice;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public class TargetStrafeModule extends Module {
   private final Setting<Double> rangeSetting;
   private final Setting<Double> minDistanceSetting;
   private final Setting<Double> maxDistanceSetting;
   private final Setting<DirectionChoice> directionSetting;
   private final Setting<Integer> switchTicksSetting;
   private final Setting<Boolean> sprintSetting;
   private final Setting<Boolean> onlyAttackingSetting;
   private final Setting<Boolean> aimSetting;
   private final Setting<BypassProfileChoice> profileSetting;
   private int switchTicks;
   private boolean clockwise;
   private boolean inputsHeld;

   public TargetStrafeModule() {
      super("TargetStrafe", "Circles around your target while you attack.", ModuleCategory.MOVEMENT, new String[0]);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 4.5D, 1.0D, 8.0D).withUnit("m"));
      this.minDistanceSetting = this.add(new NumberSetting<>("MinDistance", 1.5D, 0.0D, 4.0D).withUnit("m"));
      this.maxDistanceSetting = this.add(new NumberSetting<>("MaxDistance", 3.5D, 1.0D, 8.0D).withUnit("m"));
      this.directionSetting = this.add(new EnumSetting<>("Direction", DirectionChoice.LEFT));
      this.switchTicksSetting = this.add(new NumberSetting<>("SwitchTicks", 20, 5, 100).withUnit("t"));
      this.sprintSetting = this.add(new BooleanSetting("Sprint", true));
      this.onlyAttackingSetting = this.add(new BooleanSetting("OnlyAttacking", true));
      this.aimSetting = this.add(new BooleanSetting("Aim", false));
      this.profileSetting = this.add(new EnumSetting<>("Profile", BypassProfileChoice.VANILLA));
   }

   @EventHandler
   private void onTick(LocalPlayerTickEvent event) {
      if (this.isWorldUnavailable() || ClientAccess.mc().level == null) {
         this.releaseInputs();
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || ClientAccess.mc().screen != null) {
         this.releaseInputs();
         return;
      }
      if (this.onlyAttackingSetting.getValue() && !ClientAccess.mc().options.keyAttack.isDown()) {
         this.releaseInputs();
         return;
      }
      if (player.isUsingItem()) {
         this.releaseInputs();
         return;
      }
      AbstractClientPlayer target = this.findTarget(player);
      if (target == null) {
         this.releaseInputs();
         return;
      }
      double deltaX = target.getX() - player.getX();
      double deltaZ = target.getZ() - player.getZ();
      double distance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
      if (distance < 0.01D) {
         this.releaseInputs();
         return;
      }
      this.updateDirection();
      double side = this.clockwise ? 1.0D : -1.0D;
      double strafeAngle = Math.atan2(deltaZ, deltaX) + side * Math.PI * 0.5D;
      double moveX = Math.cos(strafeAngle);
      double moveZ = Math.sin(strafeAngle);
      double radial = 0.0D;
      if (distance > this.maxDistanceSetting.getValue()) {
         radial = 0.7D;
      } else if (distance < this.minDistanceSetting.getValue()) {
         radial = -0.7D;
      }
      if (radial != 0.0D) {
         moveX += deltaX / distance * radial;
         moveZ += deltaZ / distance * radial;
      }
      double length = Math.sqrt(moveX * moveX + moveZ * moveZ);
      if (length < 0.001D) {
         this.releaseInputs();
         return;
      }
      double strength = this.profileSetting.getValue().strengthFactor();
      moveX = moveX / length * strength;
      moveZ = moveZ / length * strength;
      double yaw = Math.toRadians(player.getYRot());
      double forwardX = -Math.sin(yaw);
      double forwardZ = Math.cos(yaw);
      double rightX = -Math.cos(yaw);
      double rightZ = -Math.sin(yaw);
      float forward = (float)(moveX * forwardX + moveZ * forwardZ);
      float sideways = (float)(moveX * rightX + moveZ * rightZ);
      InputOverrideManager overrides = ClientContext.inputOverrides;
      overrides.requestForward(true);
      overrides.requestForwardMovement(forward);
      overrides.requestSidewaysMovement(sideways);
      overrides.requestSprint(this.sprintSetting.getValue());
      this.inputsHeld = true;
      if (this.aimSetting.getValue()) {
         Vec3 aim = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
         ClientContext.rotationManager.requestRotation(RotationManager.getRotationsToPosition(aim), 40);
      }
   }

   private void updateDirection() {
      DirectionChoice choice = this.directionSetting.getValue();
      if (choice == DirectionChoice.LEFT) {
         this.clockwise = false;
         return;
      }
      if (choice == DirectionChoice.RIGHT) {
         this.clockwise = true;
         return;
      }
      this.switchTicks++;
      if (this.switchTicks >= this.switchTicksSetting.getValue()) {
         this.switchTicks = 0;
         this.clockwise = !this.clockwise;
      }
   }

   private AbstractClientPlayer findTarget(LocalPlayer self) {
      AbstractClientPlayer best = null;
      double bestDistance = Double.MAX_VALUE;
      double rangeSquared = this.rangeSetting.getValue() * this.rangeSetting.getValue();
      for (AbstractClientPlayer candidate : ClientAccess.mc().level.players()) {
         if (candidate == self || !candidate.isAlive()) {
            continue;
         }
         double distance = candidate.distanceToSqr(self);
         if (distance <= rangeSquared && distance < bestDistance) {
            bestDistance = distance;
            best = candidate;
         }
      }
      return best;
   }

   private void releaseInputs() {
      if (!this.inputsHeld) {
         return;
      }
      this.inputsHeld = false;
      if (ClientContext.inputOverrides != null) {
         ClientContext.inputOverrides.requestForward(false);
         ClientContext.inputOverrides.requestForwardMovement(0.0F);
         ClientContext.inputOverrides.requestSidewaysMovement(0.0F);
         ClientContext.inputOverrides.requestSprint(false);
      }
   }

   @Override
   public void onEnable() {
      this.switchTicks = 0;
      this.clockwise = false;
      this.inputsHeld = false;
   }

   @Override
   public void onDisable() {
      this.releaseInputs();
   }

   public enum DirectionChoice implements NamedEntry {
      LEFT("Left"),
      RIGHT("Right"),
      SWITCH("Switch");

      private final String displayName;

      DirectionChoice(String displayName) {
         this.displayName = displayName;
      }

      @Override
      public String getName() {
         return this.displayName;
      }
   }
}
