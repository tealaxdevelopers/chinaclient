package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.entity.PlayerStateTracker;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.modules.movement.FlightModule;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.AntiCheatRotationsChoice;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.AABB;

public final class AuraAttackReadiness implements ClientAccess {
   private static AntiCheatModule antiCheat;
   private static FlightModule flight;
   private static CriticalsModule criticals;
   private final AuraModule aura;

   private static AntiCheatModule getAntiCheat() {
      if (antiCheat == null) {
         antiCheat = (AntiCheatModule)ClientContext.getModule(AntiCheatModule.class);
      }
      return antiCheat;
   }

   private static FlightModule getFlight() {
      if (flight == null) {
         flight = (FlightModule)ClientContext.getModule(FlightModule.class);
      }
      return flight;
   }

   private static CriticalsModule getCriticals() {
      if (criticals == null) {
         criticals = (CriticalsModule)ClientContext.getModule(CriticalsModule.class);
      }
      return criticals;
   }

   private boolean shouldWaitForCriticalMovement() {
      if (ClientAccess.mc().player == null) {
         return false;
      }
      boolean onGround = ClientAccess.mc().player.onGround();

      if (!PlayerStateUtils.isInCobweb(ClientAccess.mc().player)) {
         if (!ClientAccess.mc().player.isPassenger()) {
            AntiCheatModule ac = getAntiCheat();
            boolean motionSynchronized = false;
            if (ac != null) {
               Setting<AntiCheatRotationsChoice> rotations = ac.rotationsSetting;
               if (rotations != null && rotations.getValue() == AntiCheatRotationsChoice.MOTION) {
                  Setting<Boolean> movementSync = ac.movementSyncSetting;
                  motionSynchronized = movementSync != null && movementSync.getValue();
               }
            }

            if (motionSynchronized) {
               return this.shouldWaitForMotionCritical(onGround);
            }

            return this.shouldWaitForAirborneCritical(onGround);
         }
      }

      return false;
   }

   private boolean shouldWaitForCritical(Entity target) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return false;
      }

      FlightModule fl = getFlight();
      if ((fl != null && fl.isToggled()) || player.getAbilities().flying || player.isFallFlying()
         || player.onClimbable() || PlayerStateUtils.isInLiquid(player)) {
         return false;
      }

      CriticalsModule cr = getCriticals();
      if (cr != null && cr.isToggled()) {
         if (cr.getMode() == CriticalsModule.ModeChoice.GRIM) {
            return false;
         }
      }
      Holder<MobEffect> levitation = MobEffects.LEVITATION;
      if (player.hasEffect(levitation)) {
         return false;
      }
      return target instanceof LivingEntity && this.shouldWaitForCriticalMovement();
   }

   public AuraAttackReadiness(AuraModule aura) {
      this.aura = aura;
   }

   private boolean shouldWaitForAirborneCritical(boolean onGround) {
      if (PlayerStateUtils.getTrackedFallDistance() <= 0.0F && !onGround) {
         return true;
      }

      if (onGround) {
         if (ClientContext.playerStateTracker.getGroundedTicks() <= 1) {
            return true;
         }
      }

      return false;
   }

   private boolean shouldWaitForMotionCritical(boolean onGround) {
      double currentY = ClientContext.playerStateTracker.getCurrentTickY();
      PlayerStateTracker previousYSource = ClientContext.playerStateTracker;
      float verticalMovement = (float)(currentY - previousYSource.getPreviousTickY());

      AABB playerBounds = ClientAccess.mc().player.getBoundingBox();
      AABB collisionBounds;
      if (verticalMovement > 0.0F) {
         // Space entered while moving up: from the head to the next position.
         // Deflating a zero-height slice used to invert the box (minY > maxY),
         // so the upward collision check could never match.
         collisionBounds = new AABB(
            playerBounds.minX, playerBounds.maxY, playerBounds.minZ,
            playerBounds.maxX, playerBounds.maxY + verticalMovement, playerBounds.maxZ
         );
      } else {
         // Space entered while moving down: from the next position to the feet.
         collisionBounds = new AABB(
            playerBounds.minX, playerBounds.minY + verticalMovement, playerBounds.minZ,
            playerBounds.maxX, playerBounds.minY, playerBounds.maxZ
         );
      }

      CollisionGetter descendingLevel = ClientAccess.mc().level;
      LocalPlayer descendingPlayer = ClientAccess.mc().player;
      AABB descendingBounds = collisionBounds;
      if (!descendingLevel.noBlockCollision(descendingPlayer, descendingBounds)
         && verticalMovement < 0.0F) {
         // Falling with a block inside the last movement: this is the last
         // tick where the server may still see us airborne with fall
         // distance, i.e. the last window for a critical hit. Waiting for the
         // landing throws that crit away, so only wait while there is no
         // fall distance to crit with yet.
         return PlayerStateUtils.getTrackedFallDistance() <= 0.0F;
      }

      CollisionGetter ascendingLevel = ClientAccess.mc().level;
      LocalPlayer ascendingPlayer = ClientAccess.mc().player;
      AABB ascendingBounds = collisionBounds;
      if (!ascendingLevel.noBlockCollision(ascendingPlayer, ascendingBounds)
         && verticalMovement > 0.0F) {
         return false;
      }

      return PlayerStateUtils.getTrackedFallDistance() <= 0.0F && !onGround;
   }

   public boolean canAttack(Entity target, float attackStrength) {
      if (target instanceof EndCrystal) {
         return true;
      }

      if (this.shouldWaitForCritical(target)) {
         return false;
      }

      if (!(target instanceof Player) && target instanceof LivingEntity livingTarget) {
         AntiCheatModule ac = getAntiCheat();
         if (ac != null && !ac.is2b2tEnabled()) {
            double health = EntityUtils.getHealthWithAbsorption(livingTarget);
            if (health <= 1.0D) {
               float maximumHealth = livingTarget.getMaxHealth();
               if (maximumHealth <= 4.0F) {
                  double strength = attackStrength;
                  return strength >= 0.2D;
               }
            }
         }
      }

      AuraModule delaySource = this.aura;
      return attackStrength >= delaySource.getAttackDelay();
   }

   public static void bindModuleRegistry(ModuleRegistry modules) {
      antiCheat = (AntiCheatModule)modules.getModule(
         AntiCheatModule.class
      );
      flight = (FlightModule)modules.getModule(
         FlightModule.class
      );
      criticals = (CriticalsModule)modules.getModule(
         CriticalsModule.class
      );
   }
}
