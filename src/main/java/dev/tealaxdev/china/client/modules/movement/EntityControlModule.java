package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.VehicleMoveEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.utils.movement.MovementPhysics;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.integrations.ProtocolCompatibility;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;

public class EntityControlModule extends Module {
   private static final double GRIM_BOAT_MAX_SPEED = 200.0D / 72.0D;
   private static AntiCheatModule antiCheatModule;
   private final Setting<Boolean> copyYawSetting;
   public final Setting<Boolean> horseJumpSetting;
   private final Setting<Boolean> grimOverflowSetting;
   private final Setting<Mode> modeSetting;
   final Setting<Boolean> entitySpeedSetting;
   private final Setting<Double> speedSetting;
   private final Setting<Boolean> noCollisionSetting;
   private final Setting<Boolean> pathFinderSetting;
   private final Setting<Boolean> glideSetting;
   private final Setting<Boolean> accelerateSetting;
   private final Setting<Boolean> fastFallSetting;
   private final Setting<Boolean> flightSetting;
   private final Setting<Float> verticalSetting;
   private boolean useNegativeFlightJitter;
   private long accelerationStartMillis;
   private volatile boolean grimOverflowActive;
   private final Supplier<Vec3> pathfinderMotion;
   private final EntityControlPathfinder pathfinder;
   private Boat gravityOverriddenBoat;

   public EntityControlModule() {
      super("EntityControl", "Helps with riding entities.", ModuleCategory.MOVEMENT, new String[0]);
      this.copyYawSetting = this.add(new BooleanSetting("CopyYaw", false));
      this.horseJumpSetting = this.add(new BooleanSetting("HorseJump", true));
      this.grimOverflowSetting = this.add(new BooleanSetting("GrimOverflow", false));
      this.modeSetting = this.add(new EnumSetting<>("Mode", Mode.NORMAL));
      this.entitySpeedSetting = this.add(new BooleanSetting("EntitySpeed", true).markVisibilityDependency());
      Predicate<Object> speedVisibility = ignored -> this.entitySpeedSetting.isExpanded();
      this.speedSetting = this.add(new NumberSetting<>("Speed", 1.0, 0.1, 20.0, speedVisibility));
      Predicate<Object> noCollisionVisibility = ignored -> this.entitySpeedSetting.isExpanded();
      this.noCollisionSetting = this.add(new BooleanSetting("NoCollision", true, noCollisionVisibility));
      this.pathFinderSetting = this.add(new BooleanSetting("Baritone", false).dependsOn(this.entitySpeedSetting));
      this.pathFinderSetting.hideWithoutBaritone();
      Predicate<Object> glideVisibility = ignored -> this.entitySpeedSetting.isExpanded();
      this.glideSetting = this.add(new BooleanSetting("Glide", false, glideVisibility));
      Predicate<Object> accelerateVisibility = ignored -> this.entitySpeedSetting.isExpanded();
      this.accelerateSetting = this.add(new BooleanSetting("Accelerate", false, accelerateVisibility));
      Predicate<Object> fastFallVisibility = ignored -> this.entitySpeedSetting.isExpanded();
      this.fastFallSetting = this.add(new BooleanSetting("FastFall", false, fastFallVisibility));
      Predicate<Object> flightVisibility = ignored -> this.entitySpeedSetting.isExpanded();
      this.flightSetting = this.add(new BooleanSetting("Flight", false, flightVisibility).markVisibilityDependency());
      this.verticalSetting = this.add(new NumberSetting<>("Vertical", 10.0F, 0.0F, 20.0F).dependsOn(this.flightSetting, this.entitySpeedSetting));
      this.speedSetting.setChangeCallback(() -> this.accelerationStartMillis = System.currentTimeMillis());
      if (ClientContext.baritoneBridge != null && ClientContext.baritoneBridge.isAvailable()) {
         this.pathfinder = new EntityControlPathfinder(this);
         this.pathfinderMotion = this.pathfinder::getMotion;
      } else {
         this.pathfinder = null;
         this.pathfinderMotion = null;
      }
   }

   @Override
   public void onDisable() {
      this.grimOverflowActive = false;
      this.restoreBoatGravity();
      if (this.pathfinder != null) {
         this.pathfinder.closeContext();
      }
   }

   /**
    * Undoes the flight gravity override on whichever boat received it.
    *
    * <p>Restoring only the currently ridden boat leaked the override when the
    * player dismounted before disabling the module.
    */
   private void restoreBoatGravity() {
      if (this.gravityOverriddenBoat != null) {
         this.gravityOverriddenBoat.setNoGravity(false);
         this.gravityOverriddenBoat = null;
      }
   }

   @EventHandler
   private void onVehicleMoveEvent(VehicleMoveEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      Entity vehicle = player.getVehicle();
      if (this.gravityOverriddenBoat != null && vehicle != this.gravityOverriddenBoat) {
         // Dismounted or switched vehicles: the old boat must get its gravity back.
         this.restoreBoatGravity();
      }
      if (vehicle == null) {
         return;
      }
      if (!MovementPhysics.isLocalPlayerMoving()) {
         this.accelerationStartMillis = System.currentTimeMillis();
      }
      if (this.copyYawSetting.getValue()) {
         vehicle.setYRot(player.getViewYRot(RenderUtils.getPartialTick()));
      }
      if (vehicle instanceof Mob mob && !mob.isSaddled()) {
         return;
      }
      Mode mode = this.modeSetting.getValue();
      if (!this.isModeVehicleSupported(vehicle, mode)) {
         // A mode switch while riding can leave a boat that received the
         // flight gravity override without its restoring else-branch below.
         this.restoreBoatGravity();
         return;
      }
      double speed = this.speedSetting.getValue();
      double verticalSpeed = this.verticalSetting.getValue();
      if (speed >= 20.0D) {
         speed = 19.99D;
      }
      if (this.accelerateSetting.getValue()) {
         speed = MovementPhysics.accelerateTo(
            this.speedSetting.getValue(), 0.1D, this.speedSetting.getValue(), this.accelerationStartMillis
         );
         // Accelerate ramps up to the configured speed, which can be 20.0 -
         // the value the clamp above exists to keep off the wire.
         speed = Math.min(speed, 19.99D);
      }
      Vec3 pathMotion = this.pathfinderMotion == null ? null : this.pathfinderMotion.get();
      if (!this.entitySpeedSetting.getValue()) {
         // The speed handler is off: undo a gravity override applied by an
         // earlier tick instead of returning before the restoring branch.
         this.restoreBoatGravity();
         return;
      }
      if (pathMotion == null && this.shouldPauseVehicleSpeed()) {
         return;
      }
      double[] horizontalVelocity = pathMotion == null
         ? MovementPhysics.getHorizontalMotion(player.getViewYRot(RenderUtils.getPartialTick()), player.input, speed)
         : new double[]{pathMotion.x, pathMotion.z};
      if (mode == Mode.GRIM_BOAT) {
         // GrimBoat is documented to top out at 200 km/h.
         horizontalVelocity = limitHorizontalSpeed(horizontalVelocity, GRIM_BOAT_MAX_SPEED);
      }
      double velocityY;
      if (this.flightSetting.getValue()) {
         if (vehicle instanceof Boat boat) {
            if (this.gravityOverriddenBoat != boat) {
               this.restoreBoatGravity();
               this.gravityOverriddenBoat = boat;
            }
            boat.setNoGravity(true);
         }
         boolean descend = KeyUtils.isPhysicallyDown(ClientAccess.mc().options.keySprint);
         if (ClientAccess.mc().screen instanceof ChatScreen || ClientAccess.mc().screen instanceof ClientScreen) {
            descend = false;
         }
         if (pathMotion != null) {
            velocityY = Math.abs(pathMotion.y) > (double)0.04125F
               ? pathMotion.y : this.useNegativeFlightJitter ? (double)-0.04125F : (double)0.04125F;
         } else if (ClientAccess.mc().options.keyJump.isDown()) {
            velocityY = verticalSpeed;
         } else if (this.glideSetting.getValue() || descend) {
            velocityY = -verticalSpeed;
         } else {
            velocityY = this.useNegativeFlightJitter ? (double)-0.04125F : (double)0.04125F;
         }
      } else {
         // Flight was switched off while riding; undo the gravity override.
         this.restoreBoatGravity();
         double currentY = event.getY();
         // Descend faster while airborne on a vehicle (openboze EntitySpeed
         // "FastFall"). Water/lava are excluded so a floating boat does not
         // dive, and ground vehicles keep their normal collision-clamped fall.
         boolean fastFall = this.fastFallSetting.getValue()
            && currentY < 0.0D
            && !vehicle.onGround()
            && !vehicle.isInWater()
            && !vehicle.isInLava();
         velocityY = fastFall ? -3.0D : currentY;
      }
      event.setVelocity(new Vec3(horizontalVelocity[0], velocityY, horizontalVelocity[1]));
      this.useNegativeFlightJitter = !this.useNegativeFlightJitter;
   }

   boolean isEntityPathfindingEnabled() {
      return this.isToggled() && this.pathFinderSetting.getValue() && this.entitySpeedSetting.getValue() && this.flightSetting.getValue();
   }

   double getEntityPathSpeed() {
      return Math.min(this.speedSetting.getValue(), 19.99D);
   }

   double getEntityPathVerticalSpeed() {
      return this.verticalSetting.getValue();
   }

   private boolean shouldPauseVehicleSpeed() {
      Entity vehicle = ClientAccess.mc().player.getVehicle();
      return vehicle != null && vehicle.horizontalCollision && this.noCollisionSetting.getValue();
   }

   @EventHandler
   private void updateGrimOverflow(LocalPlayerPreTickEvent event) {
      Entity vehicle = ClientAccess.mc().player.getVehicle();
      this.grimOverflowActive = this.grimOverflowSetting.getValue()
         && vehicle instanceof AbstractHorse && this.isControlledByLocalPlayer(vehicle);
   }

   private boolean isControlledByLocalPlayer(Entity entity) {
      if (entity == null) {
         return false;
      }
      return entity.getControllingPassenger() == ClientAccess.mc().player;
   }

   @EventHandler
   private void resetGrimOverflow(MinecraftDisconnectEvent event) {
      this.grimOverflowActive = false;
      this.restoreBoatGravity();
      if (this.pathfinder != null) {
         this.pathfinder.closeContext();
      }
   }

   public boolean isGrimOverflowActive() {
      return this.grimOverflowActive;
   }

   @EventHandler
   public void onPacketReceive(
      PacketEvent.Receive event
   ) {
      if (event.getPacket() instanceof ClientboundPlayerPositionPacket) {
         this.accelerationStartMillis = System.currentTimeMillis();
      }
   }

   private static double[] limitHorizontalSpeed(double[] velocity, double maximumSpeed) {
      double horizontalSpeed = Math.hypot(velocity[0], velocity[1]);
      if (horizontalSpeed <= maximumSpeed) {
         return velocity;
      }
      double scale = maximumSpeed / horizontalSpeed;
      return new double[]{velocity[0] * scale, velocity[1] * scale};
   }

   private boolean isModeVehicleSupported(Entity vehicle, Mode mode) {
      return switch (mode) {
         case NORMAL -> true;
         // The boat exploit relies on another entity (upstream: "someone riding a
         // pig") being the controlling passenger, so Grim's boat checks follow it
         // instead of us while we push the vehicle.
         case GRIM_BOAT -> vehicle instanceof Boat
            && vehicle.getControllingPassenger() != ClientAccess.mc().player;
         case GRIM_CAMEL -> vehicle instanceof Camel
            && this.isProtocolAtLeast1_21_5()
            && !this.is2b2tServer();
      };
   }

   private boolean isProtocolAtLeast1_21_5() {
      // olderEq_1_21_4 is true for 1.21.4 and below, so this means 1.21.5+.
      return !ProtocolCompatibility.getTargetVersion().olderEq_1_21_4();
   }

   private boolean is2b2tServer() {
      if (antiCheatModule == null) {
         antiCheatModule = ClientContext.getModule(AntiCheatModule.class);
      }
      return antiCheatModule != null && antiCheatModule.is2b2tEnabled();
   }

   public enum Mode implements NamedEntry {
      NORMAL("Normal"),
      GRIM_BOAT("GrimBoat"),
      GRIM_CAMEL("GrimCamel");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      Mode(String displayName) {
         this.displayName = displayName;
      }
   }

}
