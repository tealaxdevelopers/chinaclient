package dev.tealaxdev.china.client.utils.movement;

import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule.StopMotionChoice;

import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.managers.TickRateController;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.math.Vec3Utils;
import dev.tealaxdev.china.client.utils.network.PacketSender;

import static dev.tealaxdev.china.client.utils.math.MathConstants.NINETY_DEGREES;

import static dev.tealaxdev.china.client.utils.math.MathConstants.FORTY_FIVE_DEGREES;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.RotationRequestEvent;
import dev.tealaxdev.china.client.events.FireworkRocketEntityTickEvent;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MinecraftRunTickEvent;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.modules.combat.AutoMaceModule;
import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.mixin.LocalPlayerAccessor;

import java.util.Iterator;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class NewGrimElytraFlyHandler extends ElytraFlyModeHandler {
   private static AutoMaceModule autoMaceModule;
   private boolean movementStarted;
   private boolean negativeYawJitter;
   private boolean pitchJitterPhase;
   private float serverYaw;
   private float serverPitch;

   public NewGrimElytraFlyHandler(ElytraFlyModule module) {
      super(module);
   }

   @Override
   public void handleFireworkTick(FireworkRocketEntityTickEvent event) {
      if (autoMaceModule != null && autoMaceModule.isToggled()) {
         if (autoMaceModule.isFlightControlActive()) {
            return;
         }
      }

      float yaw = this.serverYaw;
      event.setYaw(yaw);
      float pitch = this.serverPitch;
      event.setPitch(pitch);
   }

   @Override
   public void handleMovement(LocalPlayerMoveEvent event) {
      if (EntityUtils.hasCollisionBelow(ClientAccess.mc().player)) {
         this.movementStarted = false;
      }

      if (this.isIdleAirborne()) {
         if (this.hasDurabilityFlightCondition()) {
            Setting<StopMotionChoice> stopMotionSetting = this.module.stopMotionSetting;
            if (stopMotionSetting.getValue() == ElytraFlyModule.StopMotionChoice.STATIC) {
               if (autoMaceModule != null && autoMaceModule.isToggled()) {
                  if (autoMaceModule.isFlightControlActive()) {
                     return;
                  }
               }

               Vec3 stoppedVelocity = Vec3.ZERO;
               event.setVelocity(stoppedVelocity);
            }
         }
      }
   }

   @Override
   public void handlePrePlayerTick(LocalPlayerPreTickEvent event) {
      if (!this.module.jumpSetting.getValue() || this.isWorldUnavailable()) {
         return;
      }
      this.handleGrimJump();
   }

   private void handleGrimJump() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || player.isSpectator() || player.isPassenger() || !player.isAlive()) {
         return;
      }
      if (!player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
         return;
      }
      if (player.getAbilities().flying || player.isInWater() || player.isInLava()) {
         return;
      }

      if (player.onGround()) {
         if (!player.input.keyPresses.jump()) {
            ClientContext.inputOverrides.requestJump(true);
         }
      } else if (!player.isFallFlying()) {
         // Mirror the ElytraJump bypass: jump, deploy the elytra and send the
         // START_FALL_FLYING action in the same update.
         this.releaseHeldJumpBeforeGlide(player);
         player.startFallFlying();
         PacketSender.sendStartFallFlying();
      }

      double verticalMotion = player.isFallFlying() ? 0.02658D : 0.0D;
      // The original ElytraJump module zeroes the whole motion vector and
      // re-applies only the small vertical boost while gliding.
      player.setDeltaMovement(0.0D, verticalMotion, 0.0D);
      ClientContext.inputOverrides.requestJump(true);
   }

   /**
    * Sends a jump-released input packet when the last input sent to the server
    * still had jump held.
    *
    * <p>The glide action is checked against the last input packet the server
    * received: starting to glide while that packet claims jump is treated as
    * an invalid start. The jump that got the player airborne is normally still
    * held one tick later, so the release has to be announced before the action
    * instead of letting the end-of-tick input packet carry it afterwards.
    *
    * @param player local player about to start gliding
    */
   private void releaseHeldJumpBeforeGlide(LocalPlayer player) {
      LocalPlayerAccessor access = (LocalPlayerAccessor)player;
      Input lastSent = access.cnclient$getLastPlayerInput();
      if (lastSent == null || !lastSent.jump()) {
         return;
      }
      Input released = new Input(
         lastSent.forward(), lastSent.backward(), lastSent.left(), lastSent.right(),
         false, lastSent.shift(), lastSent.sprint()
      );
      PacketSender.send(new ServerboundPlayerInputPacket(released));
      access.cnclient$setLastPlayerInput(released);
   }

   @Override
   public void onDisable() {
      if (this.module.jumpSetting.getValue()) {
         ClientContext.inputOverrides.requestJump(false);
      }
   }

   @Override
   public void handleClientTick(MinecraftRunTickEvent event) {
      ElytraFlyModule moduleForTimerRelease = this.module;
      TickRateController timerControllerForRelease = ClientContext.tickRateController;
      timerControllerForRelease.releaseMultiplier(moduleForTimerRelease);
      if (autoMaceModule != null && autoMaceModule.isToggled()) {
         if (autoMaceModule.isFlightControlActive()) {
            return;
         }
      }

      if (!this.isWorldUnavailable()) {
         Setting<StopMotionChoice> stopMotionSetting = this.module.stopMotionSetting;
         if (stopMotionSetting.getValue() == ElytraFlyModule.StopMotionChoice.TIMER) {
            if (this.hasDurabilityFlightCondition()) {
               this.movementStarted = true;

               if (this.isIdleAirborne()) {
                  TickRateController timerControllerForRequest = ClientContext.tickRateController;
                  ElytraFlyModule moduleForTimerRequest = this.module;

                  timerControllerForRequest.requestMultiplier(moduleForTimerRequest, 0.02F);
               }

               return;
            }
         }
      }
   }

   @Override
   public void handleRotationManagerEvent(RotationRequestEvent event) {
      if (!EntityUtils.hasCollisionBelow(ClientAccess.mc().player)) {
         if (this.module.jumpSetting.getValue() && PlayerStateUtils.isFallFlying()) {
            // The original ElytraJump module keeps the visual/packet pitch at 0
            // while the vertical motion boost does the climbing.
            float yaw = ClientAccess.mc().player.getYRot();
            this.serverYaw = yaw;
            this.serverPitch = 0.0F;
            ClientContext.rotationManager.requestRotation(new float[]{yaw, 0.0F}, 999999, true);
            ClientContext.rotationManager.forceRotationOverride();
            return;
         }
         if (autoMaceModule != null && autoMaceModule.isToggled()) {
            if (autoMaceModule.isFlightControlActive()) {
               return;
            }
         }
         if (PlayerStateUtils.isLocalWearingElytra()) {
            ElytraFlyModule.InfDurabilityChoice durabilityChoice = this.module.infDurabilitySetting.getValue();
            if (durabilityChoice.isDisabled()) {
               if (!PlayerStateUtils.isFallFlying()) {
                  ClientAccess.mc().player.startFallFlying();

                  PacketSender.sendStartFallFlying();
               }
            }
         }
         if (this.hasDurabilityFlightCondition()) {
            float playerYaw = ClientAccess.mc().player.getYRot();
            ClientInput movementInput = ClientAccess.mc().player.input;
            double[] horizontalMotion = MovementPhysics.getHorizontalMotion(
               playerYaw, movementInput, 1.0D
            );
            double directionZ = horizontalMotion[1];
            double directionX = horizontalMotion[0];
            double directionRadians = Math.atan2(directionZ, directionX);
            float yaw = (float)(Math.toDegrees(directionRadians)
               - NINETY_DEGREES);

            if (!MovementPhysics.isLocalPlayerMoving()) {
               yaw = playerYaw;
            }
            yaw += (this.negativeYawJitter ? -1 : 1) * AntiCheatModule.ROTATION_JITTER_STEP;

            this.negativeYawJitter = !this.negativeYawJitter;

            float pitch = -1.0F;
            if (ClientAccess.mc().player.input.keyPresses.jump()) {
               pitch = MovementPhysics.isLocalPlayerMoving()
                  ? -FORTY_FIVE_DEGREES
                  : -NINETY_DEGREES;

               if (!MovementPhysics.isLocalPlayerMoving()) {
                  float stationaryJumpYaw = yaw + 180.0F;
                  yaw = Mth.wrapDegrees(stationaryJumpYaw);
               }
            }

            if (ClientAccess.mc().player.input.keyPresses.shift()) {
               Boolean responsiveDescend = this.module.responsiveDescendSetting.getValue();
               if (responsiveDescend) {
                  float responsiveDescendPitch;
                  if (MovementPhysics.isLocalPlayerMoving()) {
                     responsiveDescendPitch = ClientAccess.mc().player.getXRot();
                  } else {
                     responsiveDescendPitch = NINETY_DEGREES;
                  }

                  pitch = responsiveDescendPitch;
               } else {
                  pitch = MovementPhysics.isLocalPlayerMoving()
                     ? FORTY_FIVE_DEGREES
                     : NINETY_DEGREES;
               }
            }

            Setting<StopMotionChoice> stopMotionSetting = this.module.stopMotionSetting;
            if (stopMotionSetting.getValue() == ElytraFlyModule.StopMotionChoice.MOTION) {
               if (this.isIdleAirborne()) {
                  if (this.pitchJitterPhase) {
                     float jitteredYaw = yaw + 180.0F;
                     yaw = Mth.wrapDegrees(jitteredYaw);
                  }

                  this.pitchJitterPhase = !this.pitchJitterPhase;
               }
            }

            this.serverYaw = yaw;
            this.serverPitch = pitch;
            RotationManager rotationManagerForRequest = ClientContext.rotationManager;

            float[] rotation = {yaw, pitch};

            rotationManagerForRequest.requestRotation(rotation, 999999, true);
            ClientContext.rotationManager.forceRotationOverride();
         }
      }
   }

   private boolean isIdleAirborne() {
      Input movementInput = ClientAccess.mc().player.input.keyPresses;
      boolean inputRequested = MovementPhysics.isLocalPlayerMoving()
         || movementInput.jump() || movementInput.shift() || this.isMovementKeyDown();
      return !EntityUtils.hasCollisionBelow(ClientAccess.mc().player) && !inputRequested;
   }

   public boolean shouldFallWithChestplate() {
      if (!this.module.isToggled() || !this.movementStarted) {
         return false;
      }
      if (!ClientAccess.mc().player.input.keyPresses.shift()) {
         return false;
      }
      Boolean fallChestplateEnabled = this.module.fallChestplateSetting.getValue();
      if (!fallChestplateEnabled) {
         return false;
      }
      float nearestPlayerDistance = 999.0F;
      ClientLevel level = ClientAccess.mc().level;
      Iterator<AbstractClientPlayer> players = level.players().iterator();
      while (players.hasNext()) {
         AbstractClientPlayer otherPlayer = players.next();
         if (otherPlayer == ClientAccess.mc().player) {
            continue;
         }
         SocialRegistry socialRegistry = ClientContext.socialRegistry;
         if (socialRegistry.isFriendPlayer(otherPlayer)) {
            continue;
         }
         double otherPlayerY = otherPlayer.getY();
         LocalPlayer playerForHeightCheck = ClientAccess.mc().player;
         if (otherPlayerY > playerForHeightCheck.getY()) {
            continue;
         }
         otherPlayerY = otherPlayer.getY();
         LocalPlayer playerForHeightDifference = ClientAccess.mc().player;
         double heightDifference = otherPlayerY - playerForHeightDifference.getY();
         double verticalDistance = Math.abs(heightDifference);
         if (verticalDistance > 15.0D) {
            continue;
         }
         Vec3 otherPosition = otherPlayer.position();
         Vec3 localPosition = ClientAccess.mc().player.position();
         float horizontalDistance = Vec3Utils.horizontalDistance(otherPosition, localPosition);
         nearestPlayerDistance = Math.min(nearestPlayerDistance, horizontalDistance);
      }

      return nearestPlayerDistance < 5.0F;
   }

   private boolean hasDurabilityFlightCondition() {
      ElytraFlyModule.InfDurabilityChoice durabilityChoice = this.module.infDurabilitySetting.getValue();
      if (durabilityChoice.isDisabled()) {
         return PlayerStateUtils.isFallFlying();
      } else {
         return !EntityUtils.hasCollisionBelow(ClientAccess.mc().player);
      }
   }

   private boolean isMovementKeyDown() {
      KeyMapping forwardKey = ClientAccess.mc().options.keyUp;
      KeyMapping backwardKey = ClientAccess.mc().options.keyDown;
      KeyMapping rightKey = ClientAccess.mc().options.keyRight;
      KeyMapping leftKey = ClientAccess.mc().options.keyLeft;
      KeyMapping sneakKey = ClientAccess.mc().options.keyShift;
      KeyMapping jumpKey = ClientAccess.mc().options.keyJump;
      return forwardKey.isDown() || backwardKey.isDown() || rightKey.isDown()
         || leftKey.isDown() || sneakKey.isDown() || jumpKey.isDown();
   }

   public static void bindModuleReferences(ModuleRegistry registry) {
      autoMaceModule = (AutoMaceModule)registry.getModule(AutoMaceModule.class);
   }
}

