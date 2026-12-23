package dev.tealaxdev.china.client.utils.movement;

import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.math.Vec3Utils;
import dev.tealaxdev.china.client.utils.network.PacketSender;

import static dev.tealaxdev.china.client.utils.math.MathConstants.NINETY_DEGREES;

import static dev.tealaxdev.china.client.utils.math.MathConstants.FORTY_FIVE_DEGREES;

import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.LivingEntityRotationEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MinecraftRunTickEvent;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule;
import dev.tealaxdev.china.client.modules.movement.ObstaclePasserModule;
import dev.tealaxdev.china.client.integrations.ProtocolCompatibility;

import dev.tealaxdev.china.mixin.ServerboundMovePlayerPacketAccessor;
import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BounceElytraFlyHandler extends ElytraFlyModeHandler {

   // getHorizontalSpeedKmh converts blocks per tick with * 20 ticks * 3.6.
   private static final double KMH_PER_BLOCK_PER_TICK = 72.0D;
   private static final double MAX_TRIDENT_SPEED_KMH = 500.0D;
   private static final long TRIDENT_BOOST_INTERVAL_MILLIS = 500L;

   private static ObstaclePasserModule obstaclePasserModule;
   private final ElapsedTimer normalFlightRetryTimer = new ElapsedTimer();
   private final ElapsedTimer tridentBoostTimer = new ElapsedTimer();
   // PacketEvent.Send is also posted from Netty threads (keepalive replies),
   // and those packets are queued here as well, while the client thread
   // flushes the queue. A plain ArrayDeque corrupts under that access pattern.
   private final Queue<Packet<?>> queuedPackets = new ConcurrentLinkedQueue<>();
   private int bounceCooldownTicks;
   private int bounceInputTicks;
   private boolean durabilityBypassAtTickStart;
   private boolean fallFlyingAtTickStart;
   private boolean diagonalPacketPending;
   private float automaticPitch = 90.0F;

   private void flushQueuedPackets() {
      if (this.isWorldUnavailable()) {
         this.queuedPackets.clear();
      } else {
         while (!this.queuedPackets.isEmpty()) {
            Packet<?> packet = this.queuedPackets.poll();
            if (packet == null) {
               break;
            }
            PacketSender.sendDirect(packet);
         }
      }
   }

   public BounceElytraFlyHandler(ElytraFlyModule module) {
      super(module);
   }

   @Override
   public void onEnable() {
      // Packets left over from a previous session must never be replayed into
      // a new connection.
      this.queuedPackets.clear();
      this.bounceInputTicks = 0;
      this.diagonalPacketPending = this.module.diagonalSetting.getValue();
      this.tridentBoostTimer.reset();
   }

   @Override
   public void onDisconnect() {
      // The compensation queue holds packets addressed to the old server.
      // Flushing them on the next world would send stale positions/actions.
      this.queuedPackets.clear();
      this.bounceCooldownTicks = 0;
   }

   @Override
   public void onDisable() {
      // Restore the real key state instead of forcing the key up: with jump
      // physically held, setDown(false) would swallow the press until the key
      // is released and pressed again.
      ClientAccess.mc().options.keyJump
         .setDown(KeyUtils.isPhysicallyDown(ClientAccess.mc().options.keyJump));
      LocalPlayer player = ClientAccess.mc().player;
      if (player != null) {
         player.setSprinting(false);
      }
      this.flushQueuedPackets();
   }

   private boolean canApplyBounce() {
      return this.durabilityBypassAtTickStart || this.module.isElytraEquipped();
   }

   @Override
   public void handlePrePlayerTick(LocalPlayerPreTickEvent event) {
      this.handleTridentBoost();
      if (this.diagonalPacketPending) {
         return;
      }
      this.fallFlyingAtTickStart = PlayerStateUtils.isFallFlying();
      if (!this.isObstaclePasserActive() && this.canApplyBounce()
         && !this.module.isItemUseSlowingFlight()) {
         ClientContext.inputOverrides.requestJump(this.bounceInputTicks != 2);
         ClientContext.inputOverrides.requestForward(true);
         ClientContext.inputOverrides.requestSprint(true);
         ClientContext.inputOverrides.requestForwardMovement(1.0F);
         ClientAccess.mc().player.setSprinting(true);
         this.bounceInputTicks++;
      } else {
         this.bounceInputTicks = 0;
      }

      this.durabilityBypassAtTickStart = this.module.isDurabilityBypassActive();
      if (ClientAccess.mc().player.isFallFlying()) {
         int groundedTicks = ClientContext.playerStateTracker.getGroundedTicks();
         if (groundedTicks > 5) {
            ClientAccess.mc().player.stopFallFlying();
            return;
         }
      }

      boolean bounceAllowed = this.canApplyBounce();
      if (PlayerStateUtils.isInLiquid(ClientAccess.mc().player)) {
         return;
      }
      if (PlayerStateUtils.isInCobweb(ClientAccess.mc().player) || this.module.isItemUseSlowingFlight()) {
         return;
      }
      if (this.isObstaclePasserActive() || !bounceAllowed) {
         return;
      }
      if (!PlayerStateUtils.isFallFlying()) {
         int takeoffGroundedTicks = ClientContext.playerStateTracker.getGroundedTicks();
         if (takeoffGroundedTicks < 3 && !this.durabilityBypassAtTickStart) {
            ClientAccess.mc().player.stopFallFlying();
            PacketSender.sendStartFallFlying();
         }
      }
      if (!ClientAccess.mc().player.horizontalCollision && MovementPhysics.isLocalPlayerMoving()) {
         ClientAccess.mc().player.setSprinting(true);
         if (ClientAccess.mc().player.isFallFlying()) {
            ClientAccess.mc().player.setShiftKeyDown(false);
         }
      }
      Boolean pitchLocked = this.module.pitchLockSetting.getValue();
      if (pitchLocked) {
         Boolean silent = this.module.silentSetting.getValue();
         if (!silent) {
            LocalPlayer pitchPlayer = ClientAccess.mc().player;
            Float pitchValue = this.getPitch();
            float configuredPitch = pitchValue;
            pitchPlayer.setXRot(configuredPitch);
         }
      }
   }

   @Override
   public void handleOutgoingPacket(PacketEvent.Send event) {
      if (this.isObstaclePasserActive() || this.diagonalPacketPending
         || !this.fallFlyingAtTickStart || !this.canApplyBounce()) {
         return;
      }
      if (event.getPacket() instanceof ServerboundMovePlayerPacketAccessor packetAccess) {
         Boolean silent = this.module.silentSetting.getValue();
         if (silent) {
            Boolean pitchLocked = this.module.pitchLockSetting.getValue();
            if (pitchLocked && !this.module.isItemUseSlowingFlight()) {
               Float configuredPitch = this.getPitch();
               packetAccess.setPitch(configuredPitch);
            }
         }
      }
      Boolean compensate = this.module.compensateSetting.getValue();
      if (compensate && !this.module.isItemUseSlowingFlight()) {
         // KeepAlive is answered by the server's timeout: holding it in the
         // compensation queue (which only drains once the bounce cooldown hits
         // zero) can starve the reply and get the player kicked.
         if (!(event.getPacket() instanceof ServerboundPlayerCommandPacket)
            && !(event.getPacket() instanceof ServerboundPongPacket)
            && !(event.getPacket() instanceof ServerboundKeepAlivePacket)) {
            Queue<Packet<?>> packetQueue = this.queuedPackets;
            Packet<?> packetToQueue = event.getPacket();
            packetQueue.add(packetToQueue);
            event.cancel();
         }
      }
   }

   @Override
   public void handleMovement(LocalPlayerMoveEvent event) {
      if (this.diagonalPacketPending) {
         Vec3 bounceTarget = this.getBounceTarget();
         Vec3 currentPosition = ClientAccess.mc().player.position();

         float targetDistance = Vec3Utils.horizontalDistance(bounceTarget, currentPosition);

         float clampedDistance = Mth.clamp(targetDistance, 0.0F, 0.1F);
         double distanceAsDouble = clampedDistance;

         if (distanceAsDouble < 0.1D) {
            this.diagonalPacketPending = false;
            event.setHorizontalVelocity(0.0D, 0.0D);
            LocalPlayer playerToPosition = ClientAccess.mc().player;
            double targetX = bounceTarget.x;
            double currentHeight = ClientAccess.mc().player.getY();
            double targetZ = bounceTarget.z;
            playerToPosition.setPos(targetX, currentHeight, targetZ);
         } else {
            Vec3 playerPosition = ClientAccess.mc().player.position();
            Vec3 targetDelta = bounceTarget.subtract(playerPosition);
            Vec3 targetDirection = targetDelta.normalize();
            Vec3 step = targetDirection.scale(0.11D);
            event.setHorizontalVelocity(0.0D, 0.0D);
            double stepZ = step.z;
            double stepX = step.x;
            event.setHorizontalVelocity(stepX, stepZ);
         }
      } else {
         if (ClientContext.serverStateManager.hasElapsedSinceSetback(200L)) {
            if (!PlayerStateUtils.isHungerLimited()) {
               if (PlayerStateUtils.isFallFlying()) {
                  double displaySpeed = ClientContext.movementSpeedTracker.getDisplaySpeed();
                  if (ClientAccess.mc().player.onGround()) {
                     Integer maximumBoost = this.module.maxBoostSetting.getValue();
                     if (displaySpeed < maximumBoost.intValue()) {
                        if (displaySpeed >= 97.0D) {
                           event.setY(0.0D);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void handlePlayerTick(LocalPlayerTickEvent event) {
      boolean canProcessPackets = !this.isObstaclePasserActive() || this.queuedPackets.isEmpty();
      if (canProcessPackets && !this.diagonalPacketPending) {

         if (!this.module.isItemUseSlowingFlight()) {
            Boolean diagonal = this.module.diagonalSetting.getValue();
            if (diagonal) {
               float playerYaw = ClientAccess.mc().player.getYRot();

               // Snap to the NEAREST diagonal (45/135/225/315). The old
               // round((yaw+1)/45)*45 "+45 if cardinal" chain jumped to the
               // diagonal on the far side for the last ~23 degrees before
               // every cardinal (67 degrees -> 135 instead of 45).
               float diagonalYaw = Math.round((playerYaw - FORTY_FIVE_DEGREES) / NINETY_DEGREES)
                  * NINETY_DEGREES + FORTY_FIVE_DEGREES;

               ClientAccess.mc().player.setYRot(diagonalYaw);
            }

            if (ClientAccess.mc().player.isFallFlying()) {
               ClientAccess.mc().player.avatarState().walkDist = 0.0F;
            }

            if (!PlayerStateUtils.isInLiquid(ClientAccess.mc().player)) {
               if (!PlayerStateUtils.isInCobweb(ClientAccess.mc().player)) {
                  Boolean compensate = this.module.compensateSetting.getValue();
                  if (compensate) {
                     // The cooldown only decreases while airborne and collision-free, so it
                     // sticks at 2 after landing and the held packets would never be released
                     // until the next flight or module disable (replaying stale positions).
                     // Grounded with no fall-flying at tick start means bouncing stopped.
                     boolean bounceStopped = !this.fallFlyingAtTickStart
                        && ClientAccess.mc().player.onGround();
                     if (this.bounceCooldownTicks == 0 || bounceStopped) {
                        this.flushQueuedPackets();
                     }
                  } else {
                     if (!this.queuedPackets.isEmpty()) {
                        this.flushQueuedPackets();
                     }
                  }

                  return;
               }
            }

            this.flushQueuedPackets();
         }
      } else {
         this.flushQueuedPackets();
      }
   }

   /**
    * Uses a held Riptide trident as a speed source while bouncing under an
    * elytra. The boost direction follows the look vector and its magnitude is
    * the vanilla spin-attack strength, so higher Riptide levels accelerate
    * faster; horizontal speed is capped at 500 km/h like upstream.
    *
    * <p>Without BlockDesync the boost needs water or rain, matching vanilla's
    * Riptide requirement. BlockDesync drops that check (it only works when the
    * ViaFabric protocol is 1.20.6 or below, as the server still validates the
    * riptide).
    */
   private void handleTridentBoost() {
      if (!this.module.tridentSetting.getValue() || this.diagonalPacketPending
         || this.isObstaclePasserActive() || this.module.isItemUseSlowingFlight()) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || !PlayerStateUtils.isFallFlying()) {
         return;
      }
      boolean blockDesyncActive = this.module.blockDesyncSetting.getValue()
         && ProtocolCompatibility.getTargetVersion().olderEq_1_20_6();
      if (!blockDesyncActive && !player.isInWaterOrRain()) {
         return;
      }
      if (!this.tridentBoostTimer.hasElapsedAndReset(TRIDENT_BOOST_INTERVAL_MILLIS)) {
         return;
      }
      ItemStack tridentStack = player.getMainHandItem();
      if (!(tridentStack.getItem() instanceof TridentItem)) {
         tridentStack = player.getOffhandItem();
         if (!(tridentStack.getItem() instanceof TridentItem)) {
            return;
         }
      }
      float spinStrength = EnchantmentHelper.getTridentSpinAttackStrength(tridentStack, player);
      if (spinStrength <= 0.0F) {
         return;
      }
      Vec3 lookDirection = player.getViewVector(1.0F);
      player.push(
         lookDirection.x * spinStrength,
         lookDirection.y * spinStrength,
         lookDirection.z * spinStrength
      );
      this.capTridentSpeed(player);
   }

   private void capTridentSpeed(LocalPlayer player) {
      Vec3 velocity = player.getDeltaMovement();
      double horizontalSpeed = Math.hypot(velocity.x, velocity.z);
      double maximumSpeed = MAX_TRIDENT_SPEED_KMH / KMH_PER_BLOCK_PER_TICK;
      if (horizontalSpeed <= maximumSpeed) {
         return;
      }
      double scale = maximumSpeed / horizontalSpeed;
      Vec3Utils.setComponents(velocity, velocity.x * scale, velocity.y, velocity.z * scale);
   }

   @Override
   public void handleClientTick(MinecraftRunTickEvent event) {
      if (!this.isWorldUnavailable()) {
         LocalPlayer player = ClientAccess.mc().player;
         if (!player.isFallFlying()) {
            if (this.normalFlightRetryTimer.hasElapsedAndReset(10L) && this.bounceInputTicks >= 4) {
               this.module.tryStartNormalFlight();
            }
         }
      }
   }

   @Override
   public void handleTravelRotation(LivingEntityRotationEvent event) {
      if (this.canApplyBounce()) {
         if (!this.isObstaclePasserActive()
            && !this.diagonalPacketPending) {
            Boolean pitchLocked = this.module.pitchLockSetting.getValue();
            if (pitchLocked) {

               if (!this.module.isItemUseSlowingFlight()) {
                  if (this.module.autoPitchSetting.getValue() && !event.isJump()) {
                     this.automaticPitch = ClientAccess.mc().player.getDeltaMovement().y > -0.2D ? 90.0F : 2.0F;
                  }
                  Float pitchValue = this.getPitch();
                  float configuredPitch = pitchValue;
                  event.setPitch(configuredPitch);
                  event.cancel();
               }
            }

            return;
         }
      }
   }

   @Override
   public void handleSendPosition(LocalPlayerSendPositionEvent event) {
      if (this.diagonalPacketPending) {
         if (event.getStage() != EventStage.Post) {
            Vec3 bounceTarget = this.getBounceTarget();
            float[] targetRotations = RotationManager.getRotationsToPosition(bounceTarget);
            event.setRotation(targetRotations);
         }
      } else {
         cooldownUpdate:
         if (event.getStage() == EventStage.Pre) {
            double deltaX = ClientAccess.mc().player.getX() - ClientAccess.mc().player.xo;

            double deltaY = ClientAccess.mc().player.getY() - ClientAccess.mc().player.yo;

            double deltaZ = ClientAccess.mc().player.getZ() - ClientAccess.mc().player.zo;

            Vec3 playerPosition = ClientAccess.mc().player.position();
            Vec3 projectedPosition = playerPosition.add(deltaX, deltaY, deltaZ);
            ClientLevel collisionLevel = ClientAccess.mc().level;
            LocalPlayer collisionPlayer = ClientAccess.mc().player;

            AABB collisionBox = AABB.ofSize(projectedPosition, 0.2D, 0.2D, 0.2D);
            boolean collisionFree = collisionLevel.noBlockCollision(collisionPlayer, collisionBox);
            if (collisionFree) {
               if (!ClientAccess.mc().player.onGround()) {
                  if (this.bounceCooldownTicks > 0) {
                     this.bounceCooldownTicks--;
                  }
                  break cooldownUpdate;
               }
            }

            this.bounceCooldownTicks = 2;
         }

         if (!this.module.isItemUseSlowingFlight()) {
            if (this.canApplyBounce()) {
               if (!this.isObstaclePasserActive()) {
                  if (event.getStage() != EventStage.Post) {
                     Boolean pitchLock = this.module.pitchLockSetting.getValue();
                     if (pitchLock) {
                        Boolean silent = this.module.silentSetting.getValue();
                        if (silent) {
                           Float configuredPitch = this.getPitch();
                           float pitch = configuredPitch;
                           event.setPitch(pitch);
                        }
                     }

                     return;
                  }
               }
            }
         }
      }
   }

   @Override
   public void handleIncomingPacket(PacketEvent.Receive event) {
      if (!(event.getPacket() instanceof ClientboundPlayerCombatKillPacket)) {
         if (!(event.getPacket() instanceof ClientboundPlayerPositionPacket)) {
            return;
         }
      }

      var minecraft = ClientAccess.mc();
      Runnable flushTask = this::flushQueuedPackets;
      minecraft.execute(flushTask);
   }

   private boolean isObstaclePasserActive() {
      return obstaclePasserModule != null && obstaclePasserModule.isPassingObstacles();
   }

   private float getPitch() {
      return this.module.autoPitchSetting.getValue() ? this.automaticPitch : this.module.pitchSetting.getValue();
   }

   public Vec3 getBounceTarget() {
      Direction openSide = this.getOpenHorizontalSide();
      BlockPos localPosition = PlayerStateUtils.getLocalRoundedBlockPosition();
      if (openSide == null) {
         return localPosition.getBottomCenter();
      }
      return localPosition.relative(openSide).getBottomCenter();
   }

   public Direction getOpenHorizontalSide() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return null;
      }
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return null;
      }
      BlockPos playerPosition = player.blockPosition();
      int blockedSides = 0;
      Direction lastOpenSide = null;
      Plane horizontal = Plane.HORIZONTAL;
      Iterator<Direction> sides = horizontal.iterator();
      while (sides.hasNext()) {
         Direction side = sides.next();
         BlockPos adjacentPosition = playerPosition.relative(side);
         BlockState adjacentState = level.getBlockState(adjacentPosition);
         if (!adjacentState.canBeReplaced()) {
            blockedSides++;
         } else {
            lastOpenSide = side;
         }
      }
      return blockedSides == 0 ? null : lastOpenSide;
   }

   public boolean isDiagonalPacketPending() {
      return this.diagonalPacketPending;
   }

   public static void bindModuleReferences(ModuleRegistry registry) {
      obstaclePasserModule = (ObstaclePasserModule)registry.getModule(ObstaclePasserModule.class);
   }
}
