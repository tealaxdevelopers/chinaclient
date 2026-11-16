package dev.tealaxdev.china.client.utils.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.mixin.LivingEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Simulates where an airborne entity will touch down. Elytra targets are
 * replayed with their real fall-flying physics so combat modules can aim at
 * the landing spot instead of the current mid-air position.
 */
public final class LandingPredictor implements ClientAccess {
   private static final int MAX_TICKS = 120;

   private LandingPredictor() {
   }

   public static Vec3 predict(Entity entity, int maxTicks) {
      if (ClientAccess.cnclientMinecraft.level == null || entity == null) {
         return null;
      }
      Vec3 position = entity.position();
      Vec3 velocity = entity.position().subtract(entity.oldPosition());
      boolean fallFlying = entity instanceof LivingEntity living && living.isFallFlying();
      for (int tick = 0; tick < maxTicks; tick++) {
         if (fallFlying) {
            velocity = ((LivingEntityAccessor)(LivingEntity)entity).cnclient$updateFallFlyingMovement(velocity);
         } else {
            velocity = velocity.add(0.0D, -0.08D, 0.0D).scale(0.98D);
         }
         Vec3 next = position.add(velocity);
         HitResult hit = ClientAccess.cnclientMinecraft.level.clip(
            new ClipContext(position, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity)
         );
         if (hit.getType() != HitResult.Type.MISS) {
            return groundBelow(hit.getLocation(), entity);
         }
         position = next;
         if (position.y < ClientAccess.cnclientMinecraft.level.getMinY() - 64.0D) {
            break;
         }
      }
      return groundBelow(position, entity);
   }

   public static Vec3 predict(Entity entity) {
      return predict(entity, MAX_TICKS);
   }

   /**
    * Returns the air block where the entity's feet will be on landing.
    */
   public static BlockPos predictFeetBlock(Entity entity, int maxTicks) {
      Vec3 landing = predict(entity, maxTicks);
      if (landing == null) {
         return null;
      }
      return BlockPos.containing(landing.x, landing.y + 0.1D, landing.z);
   }

   public static BlockPos predictFeetBlock(Entity entity) {
      return predictFeetBlock(entity, MAX_TICKS);
   }

   private static Vec3 groundBelow(Vec3 from, Entity entity) {
      HitResult ground = ClientAccess.cnclientMinecraft.level.clip(
         new ClipContext(from, from.add(0.0D, -384.0D, 0.0D), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity)
      );
      return ground.getType() != HitResult.Type.MISS ? ground.getLocation() : from;
   }
}
