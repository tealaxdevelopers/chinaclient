package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.ClientPacketListenerHandleSetEntityMotionEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * ForceVelocity: adds velocity to the local player.
 *
 * <p>FAKE simulates a hit: it posts the same SetEntityMotion event the server
 * sends for knockback, marked as ForceVelocity so the Velocity module can
 * ignore it with its IgnoreForceVelocity option, then applies the resulting
 * velocity locally.</p>
 *
 * <p>REAL applies the velocity directly and never goes through the Velocity
 * module. The Way setting selects how the velocity is applied: Push adds to
 * your current motion like a hit, Motion replaces your motion, and Move adds
 * the velocity through the movement handler on the next move.</p>
 */
public class ForceVelocityModule extends Module {
   private final Setting<ModeChoice> modeSetting;
   private final Setting<WayChoice> waySetting;
   private final Setting<Float> horizontalSetting;
   private final Setting<Float> verticalSetting;
   private final Setting<DirectionChoice> directionSetting;
   private final Setting<Integer> delaySetting;
   private int elapsedTicks;
   private Vec3 pendingMove;

   @Override
   public String getInfo() {
      return this.modeSetting.getValue().getName();
   }

   @Override
   public void onEnable() {
      this.elapsedTicks = 0;
      this.pendingMove = null;
      this.applyVelocity();
   }

   @Override
   public void onDisable() {
      this.elapsedTicks = 0;
      this.pendingMove = null;
   }

   @EventHandler
   private void onLocalPlayerPreTickEvent(LocalPlayerPreTickEvent event) {
      if (this.isWorldUnavailable()) {
         this.pendingMove = null;
         return;
      }
      int delay = this.delaySetting.getValue();
      if (delay <= 0) {
         return;
      }
      if (++this.elapsedTicks >= delay) {
         this.elapsedTicks = 0;
         this.applyVelocity();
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

   private void applyVelocity() {
      if (this.isWorldUnavailable()) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return;
      }
      Vec3 velocity = this.computeVelocity(player);
      if (this.modeSetting.getValue() == ModeChoice.FAKE) {
         ClientPacketListenerHandleSetEntityMotionEvent event = new ClientPacketListenerHandleSetEntityMotionEvent(
            player.getId(), (float)velocity.x, (float)velocity.y, (float)velocity.z
         );
         event.setForceVelocity(true);
         ClientAccess.eventBus.post(event);
         if (event.isCancelled()) {
            return;
         }
         Vec3 finalVelocity = event.getVelocity();
         player.setDeltaMovement(finalVelocity.x, finalVelocity.y, finalVelocity.z);
         return;
      }
      switch (this.waySetting.getValue()) {
         case PUSH -> player.push(velocity.x, velocity.y, velocity.z);
         case MOTION -> player.setDeltaMovement(velocity);
         case MOVE -> this.pendingMove = this.pendingMove == null ? velocity : this.pendingMove.add(velocity);
      }
   }

   public ForceVelocityModule() {
      super("ForceVelocity", "Adds velocity to you like you have been hit.", ModuleCategory.MOVEMENT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", ModeChoice.FAKE));
      Predicate<Object> realVisibility = ignored -> this.modeSetting.getValue() == ModeChoice.REAL;
      this.waySetting = this.add(new EnumSetting<>("Way", WayChoice.PUSH, realVisibility));
      this.horizontalSetting = this.add(new NumberSetting<>("Horizontal", 0.4F, 0.0F, 5.0F));
      this.verticalSetting = this.add(new NumberSetting<>("Vertical", 0.4F, 0.0F, 5.0F));
      this.directionSetting = this.add(new EnumSetting<>("Direction", DirectionChoice.BACKWARD));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 0, 0, 100));
   }

   public enum ModeChoice implements NamedEntry {
      FAKE("Fake"),
      REAL("Real");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      ModeChoice(String displayName) {
         this.displayName = displayName;
      }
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
