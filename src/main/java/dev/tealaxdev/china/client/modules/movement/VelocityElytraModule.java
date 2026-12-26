package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * VelocityElytra: applies ForceVelocity (Real mode) while elytra flying.
 *
 * <p>It saves the position where it was enabled. After you leave that point,
 * every time you come back to it (within 0.01 blocks on X, Y and Z) it applies
 * the velocity every tick for the configured amount of ticks.</p>
 */
public class VelocityElytraModule extends Module {
   private static final double RETURN_ACCURACY = 0.01D;
   private final Setting<Float> horizontalSetting;
   private final Setting<Float> verticalSetting;
   private final Setting<DirectionChoice> directionSetting;
   private final Setting<WayChoice> waySetting;
   private final Setting<Integer> ticksSetting;
   private Vec3 startPosition;
   private Vec3 pendingMove;
   private int remainingTicks;
   private boolean leftStart;

   @Override
   public String getInfo() {
      return "Real";
   }

   @Override
   public void onEnable() {
      this.startPosition = null;
      this.pendingMove = null;
      this.remainingTicks = 0;
      this.leftStart = false;
      if (!this.isWorldUnavailable() && ClientAccess.mc().player != null) {
         this.startPosition = ClientAccess.mc().player.position();
      }
   }

   @Override
   public void onDisable() {
      this.startPosition = null;
      this.pendingMove = null;
      this.remainingTicks = 0;
      this.leftStart = false;
   }

   @EventHandler
   private void onLocalPlayerPreTickEvent(LocalPlayerPreTickEvent event) {
      if (this.isWorldUnavailable()) {
         this.pendingMove = null;
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return;
      }
      if (this.startPosition == null) {
         this.startPosition = player.position();
         return;
      }
      if (this.remainingTicks > 0) {
         this.applyVelocity(player);
         this.remainingTicks--;
         return;
      }
      double distanceSqr = player.position().distanceToSqr(this.startPosition);
      if (distanceSqr > RETURN_ACCURACY * RETURN_ACCURACY) {
         this.leftStart = true;
         return;
      }
      if (this.leftStart) {
         this.leftStart = false;
         this.remainingTicks = this.ticksSetting.getValue();
         this.applyVelocity(player);
         this.remainingTicks--;
      }
   }

   @EventHandler
   private void onLocalPlayerMoveEvent(LocalPlayerMoveEvent event) {
      if (this.pendingMove == null) {
         return;
      }
      Vec3 pending = this.pendingMove;
      this.pendingMove = null;
      event.setVelocity(event.getVelocity().add(pending));
   }

   private Vec3 computeVelocity(LocalPlayer player) {
      double yawRadians = Math.toRadians(player.getYRot());
      double forwardX = -Math.sin(yawRadians);
      double forwardZ = Math.cos(yawRadians);
      double leftX = Math.cos(yawRadians);
      double leftZ = Math.sin(yawRadians);
      double directionX;
      double directionZ;
      switch (this.directionSetting.getValue()) {
         case FORWARD -> {
            directionX = forwardX;
            directionZ = forwardZ;
         }
         case LEFT -> {
            directionX = leftX;
            directionZ = leftZ;
         }
         case RIGHT -> {
            directionX = -leftX;
            directionZ = -leftZ;
         }
         case RANDOM -> {
            double angle = Math.random() * Math.PI * 2.0D;
            directionX = Math.cos(angle);
            directionZ = Math.sin(angle);
         }
         default -> {
            directionX = -forwardX;
            directionZ = -forwardZ;
         }
      }
      double horizontal = this.horizontalSetting.getValue();
      double vertical = this.verticalSetting.getValue();
      return new Vec3(directionX * horizontal, vertical, directionZ * horizontal);
   }

   private void applyVelocity(LocalPlayer player) {
      Vec3 velocity = this.computeVelocity(player);
      switch (this.waySetting.getValue()) {
         case PUSH -> player.push(velocity.x, velocity.y, velocity.z);
         case MOTION -> player.setDeltaMovement(velocity);
         case MOVE -> this.pendingMove = this.pendingMove == null ? velocity : this.pendingMove.add(velocity);
      }
   }

   public VelocityElytraModule() {
      super("VelocityElytra", "Elytra ForceVelocity (Real mode). Triggers when you return to your start position.", ModuleCategory.MOVEMENT, new String[0]);
      this.horizontalSetting = this.add(new NumberSetting<>("Horizontal", 0.4F, 0.0F, 5.0F));
      this.verticalSetting = this.add(new NumberSetting<>("Vertical", 0.4F, 0.0F, 5.0F));
      this.directionSetting = this.add(new EnumSetting<>("Direction", DirectionChoice.FORWARD));
      this.waySetting = this.add(new EnumSetting<>("Way", WayChoice.PUSH));
      this.ticksSetting = this.add(new NumberSetting<>("Ticks", 20, 1, 1000).withUnit("t"));
   }

   public enum WayChoice implements NamedEntry {
      PUSH("Push"),
      MOTION("Motion"),
      MOVE("Move");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      WayChoice(String displayName) {
         this.displayName = displayName;
      }
   }

   public enum DirectionChoice implements NamedEntry {
      BACKWARD("Backward"),
      FORWARD("Forward"),
      LEFT("Left"),
      RIGHT("Right"),
      RANDOM("Random");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      DirectionChoice(String displayName) {
         this.displayName = displayName;
      }
   }
}
