package dev.tealaxdev.china.client.utils.movement;

import dev.tealaxdev.china.client.render.RenderUtils;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;

import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MovementPhysics implements ClientAccess {
   public static float baseMoveSpeed = 0.2873F;
   public static float scaledBaseMoveSpeed = baseMoveSpeed * 0.2F;

   public static float getMovementYaw() {
      LocalPlayer player = ClientAccess.mc().player;
      return player != null ? getMovementYaw(player.getYRot()) : 0.0F;
   }

   public static double getJumpBoost() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || !player.hasEffect(MobEffects.JUMP_BOOST)) {
         return 0.0;
      }
      return (player.getEffect(MobEffects.JUMP_BOOST).getAmplifier() + 1) * 0.1D;
   }

   public static float getMovementYaw(float yaw) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || player.input == null) {
         return yaw;
      }
      double[] motion = getHorizontalMotion(yaw, player.input, 1.0D);
      if (Math.abs(motion[0]) < 1.0E-6D && Math.abs(motion[1]) < 1.0E-6D) {
         // atan2(0, 0) is 0, which would report -90 degrees instead of the
         // passed yaw while there is no movement input.
         return yaw;
      }
      return (float)(Math.toDegrees(Math.atan2(motion[1], motion[0])) - MathConstants.NINETY_DEGREES);
   }

   public static boolean isMovingToward(Player player, Vec3 target) {
      if (player == null || target == null || !isMoving(player)) {
         return false;
      }
      Vec3 velocity = player.getDeltaMovement();
      if (velocity.x == 0.0D && velocity.z == 0.0D) {
         velocity = new Vec3(player.getX() - player.xOld, 0.0D, player.getZ() - player.zOld);
      }
      if (velocity.x == 0.0D && velocity.z == 0.0D) {
         return false;
      }
      Vec3 forward = player.position().add(velocity.x() * 10000.0D, 0.0, velocity.z() * 10000.0D);
      Vec3 backward = player.position().add(velocity.x() * -10000.0D, 0.0, velocity.z() * -10000.0D);
      return forward.distanceToSqr(target) < backward.distanceToSqr(target);
   }

   public static double applySpeedEffects(boolean includeSlowness, double baseSpeed) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return baseSpeed;
      }
      // Vanilla applies both effects as ADD_MULTIPLIED_TOTAL modifiers on the
      // movement speed attribute: Speed adds 20% per level, Slowness subtracts
      // 15% per level, and the amounts are summed into a single multiplier.
      // The old code divided by (1 + 0.2 * level) for Slowness, which used the
      // wrong per-level amount and compounded the effects instead of adding
      // them (Speed I + Slowness I came out as 1.0x instead of 1.05x).
      double multiplier = 1.0D;
      if (player.hasEffect(MobEffects.SPEED)) {
         multiplier += 0.2D * (player.getEffect(MobEffects.SPEED).getAmplifier() + 1);
      }
      if (includeSlowness && player.hasEffect(MobEffects.SLOWNESS)) {
         multiplier -= 0.15D * (player.getEffect(MobEffects.SLOWNESS).getAmplifier() + 1);
      }
      return baseSpeed * Math.max(0.0D, multiplier);
   }

   public static double[] getHorizontalMotion(float yaw, ClientInput input, double speed) {
      float forward = input.moveVector.y;
      float strafe = input.moveVector.x;
      if (forward != 0.0F) {
         if (strafe > 0.0F) {
            yaw += forward > 0.0F ? -MathConstants.FORTY_FIVE_DEGREES : MathConstants.FORTY_FIVE_DEGREES;
         } else if (strafe < 0.0F) {
            yaw += forward > 0.0F ? MathConstants.FORTY_FIVE_DEGREES : -MathConstants.FORTY_FIVE_DEGREES;
         }
         strafe = 0.0F;
         if (forward > 0.0F) {
            forward = 1.0F;
         } else if (forward < 0.0F) {
            forward = -1.0F;
         }
      }

      double radians = Math.toRadians(yaw);
      double x = forward * speed * -Math.sin(radians) + strafe * speed * Math.cos(radians);
      double z = forward * speed * Math.cos(radians) - strafe * speed * -Math.sin(radians);
      return new double[]{x, z};
   }

   public static double accelerateTo(
      double target, double initial, double durationSeconds, long startedAtMillis
   ) {
      if (initial >= target) {
         return target;
      }

      double elapsedFraction = System.currentTimeMillis() - startedAtMillis;
      elapsedFraction /= durationSeconds * 1000.0D;
      double progress = Mth.clamp(elapsedFraction, 0.0, 1.0D);
      double value = initial + (target - initial) * progress;
      return Math.min(value, target);
   }

   public static double[] applyHorizontalMotion(LocalPlayerMoveEvent event, double speed) {
      if (!isLocalPlayerMoving()) {
         event.setHorizontalVelocity(0.0, 0.0);
         return new double[]{0.0, 0.0};
      }

      LocalPlayer player = ClientAccess.mc().player;
      float yaw = player.getViewYRot(RenderUtils.getPartialTick());
      double[] motion = getHorizontalMotion(yaw, player.input, speed);
      event.setHorizontalVelocity(motion[0], motion[1]);
      return motion;
   }

   public static double getHorizontalSpeedKmh(Entity entity) {
      double x = entity.getX() - entity.xo;
      double z = entity.getZ() - entity.zo;
      double speed = Math.hypot(x, z);
      speed *= 20.0D;
      return speed * 3.6D;
   }

   public static double findStepHeight(double maximumHeight) {
      LocalPlayer player = ClientAccess.mc().player;
      if (!player.onGround() || !player.horizontalCollision) {
         return 0.0;
      }
      AABB probeBounds = player.getBoundingBox().move(0.0, 0.05D, 0.0).inflate(0.05D);
      probeBounds = probeBounds.setMaxY(probeBounds.maxY + maximumHeight);
      double height = -1.0D;
      for (VoxelShape shape : ClientAccess.mc().level.getCollisions(player, probeBounds)) {
         for (AABB collisionBox : shape.toAabbs()) {
            if (collisionBox.maxY > height) {
               height = collisionBox.maxY;
            }
         }
      }
      height -= player.getY();
      return height > 0.0 && height <= maximumHeight ? height : 0.0;
   }

   public static boolean isLocalPlayerMoving() {
      return isMoving(ClientAccess.mc().player);
   }

   /**
    * Checks whether the chunk containing the given world coordinates is
    * loaded on the client.
    *
    * <p>Chunk coordinates are derived with plain math instead of
    * {@code ChunkPos} accessors because those changed shape between the
    * supported multiversion targets.
    *
    * @param x world x coordinate
    * @param z world z coordinate
    * @return true when the chunk is loaded, or when no world is available
    */
   public static boolean isChunkLoadedAt(double x, double z) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || ClientAccess.mc().level == null) {
         return true;
      }
      ClientChunkCache chunks = ClientAccess.mc().level.getChunkSource();
      int chunkX = (int)Math.floor(x) >> 4;
      int chunkZ = (int)Math.floor(z) >> 4;
      return chunks.hasChunk(chunkX, chunkZ);
   }

   public static boolean isMoving(Player player) {
      if (player == null) {
         return false;
      }
      if (player instanceof LocalPlayer localPlayer) {
         if (localPlayer.input == null) {
            return false;
         }
         Vec2 movement = localPlayer.input.getMoveVector();
         return movement.y != 0.0F || movement.x != 0.0F;
      }
      return player.zza != 0.0F
         || player.xxa != 0.0F
         || player.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4D
         || Math.abs(player.getX() - player.xOld) > 0.001D
         || Math.abs(player.getZ() - player.zOld) > 0.001D;
   }

   public static boolean isMovingToward(Vec3 target) {
      return isMovingToward(ClientAccess.mc().player, target);
   }

   public static double getBaseMoveSpeed(boolean includeSlowness) {
      return applySpeedEffects(includeSlowness, baseMoveSpeed);
   }

}
