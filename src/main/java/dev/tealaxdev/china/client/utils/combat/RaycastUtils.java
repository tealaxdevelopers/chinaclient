package dev.tealaxdev.china.client.utils.combat;

import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;

import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.modules.exploit.ReachModule;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class RaycastUtils implements ClientAccess {
   private RaycastUtils() {
   }

   public static BlockHitResult raycast(BlockRaycastContext context) {
      Vec3 start = context.getStart();
      Vec3 end = context.getEnd();
      if (ClientAccess.cnclientMinecraft.level == null) {
         return BlockHitResult.miss(start, Direction.UP, BlockPos.containing(end));
      }
      BiFunction<BlockRaycastContext, BlockPos, BlockHitResult> clipBlock = (blockContext, blockPos) -> {
         BlockState state = ClientAccess.cnclientMinecraft.level.getBlockState(blockPos);
         BlockRaycastClassifier classifier = blockContext.getClassifier();

         BlockRaycastOverride override = classifier.test(blockPos, state);
         if (override == BlockRaycastOverride.IGNORE) {
            Block air = Blocks.AIR;

            state = air.defaultBlockState();
         } else if (override == BlockRaycastOverride.SOLID) {
            Block bedrock = Blocks.BEDROCK;

            state = bedrock.defaultBlockState();
         }

         ClientLevel shapeLevel = ClientAccess.cnclientMinecraft.level;
         VoxelShape shape = blockContext.getBlockShape(state, shapeLevel, blockPos);
         ClientLevel interactionLevel = ClientAccess.cnclientMinecraft.level;
         Vec3 blockStart = blockContext.getStart();
         Vec3 blockEnd = blockContext.getEnd();
         return interactionLevel.clipWithInteractionOverride(blockStart, blockEnd, blockPos, shape, state);
      };
      Function<BlockRaycastContext, BlockHitResult> onMiss = missContext -> {
         Vec3 missStart = missContext.getStart();
         Vec3 missEnd = missContext.getEnd();
         Vec3 difference = missStart.subtract(missEnd);
         Vec3 missLocation = missContext.getStart();
         double directionZ = difference.z;
         double directionY = difference.y;
         double directionX = difference.x;
         Direction direction = Direction.getApproximateNearest(directionX, directionY, directionZ);
         Vec3 containingPosition = missContext.getEnd();
         BlockPos missPos = BlockPos.containing(containingPosition);
         return BlockHitResult.miss(missLocation, direction, missPos);
      };
      return BlockGetter.traverseBlocks(start, end, context, clipBlock, onMiss);
   }

   public static HitResult raycastFromRotation(
      Vec3 origin, float yaw, float pitch, float range
   ) {
      float scaledPitch = pitch * MathConstants.RADIANS_PER_DEGREE;
      float scaledNegatedYaw = -yaw * MathConstants.RADIANS_PER_DEGREE;
      float yawCosine = Mth.cos(scaledNegatedYaw);
      float yawSine = Mth.sin(scaledNegatedYaw);
      float pitchCosine = Mth.cos(scaledPitch);
      float pitchSine = Mth.sin(scaledPitch);
      Vec3 direction = new Vec3(yawSine * pitchCosine, -pitchSine, yawCosine * pitchCosine);
      double scaledDirectionX = direction.x * range;
      double scaledDirectionY = direction.y * range;
      double offsetZ = direction.z * range;
      Vec3 end = origin.add(scaledDirectionX, scaledDirectionY, offsetZ);
      ClientLevel level = ClientAccess.cnclientMinecraft.level;
      if (level == null) {
         return BlockHitResult.miss(origin, Direction.UP, BlockPos.containing(end));
      }
      ClipContext clipContext = new ClipContext(
         origin,
         end,
         net.minecraft.world.level.ClipContext.Block.OUTLINE,
         Fluid.NONE,
         ClientAccess.cnclientMinecraft.player
      );

      return level.clip(clipContext);
   }

   public static HitResult raycastWithEntityTrace(LocalPlayer player) {
      if (player == null) {
         return null;
      }
      ReachModule.setNoEntityTraceSuppressed(true);
      try {
         float partialTick = RenderUtils.getPartialTick();
         Entity cameraEntity = ClientAccess.cnclientMinecraft.getCameraEntity();
         return player.raycastHitResult(partialTick, cameraEntity);
      } finally {
         // A failed raycast must not leave entity tracing suppressed for the
         // whole session.
         ReachModule.setNoEntityTraceSuppressed(false);
      }
   }

   public static int getGroundDistance() {
      ClientLevel level = ClientAccess.cnclientMinecraft.level;
      if (level == null || ClientAccess.cnclientMinecraft.player == null) {
         return 0;
      }
      ClipContext clipContext = new ClipContext(
         groundTraceOrigin(),
         new Vec3(ClientAccess.cnclientMinecraft.player.getX(), groundTraceMinimumY(), ClientAccess.cnclientMinecraft.player.getZ()),
         net.minecraft.world.level.ClipContext.Block.COLLIDER,
         Fluid.NONE,
         ClientAccess.cnclientMinecraft.player
      );
      BlockHitResult groundHit = level.clip(clipContext);

      double playerY = ClientAccess.cnclientMinecraft.player.getY();
      double verticalDifference = playerY - groundHit.getLocation().y;
      return (int)Math.round(verticalDifference);
   }

   private static Vec3 groundTraceOrigin() {
      return ClientAccess.cnclientMinecraft.player.position();
   }

   private static double groundTraceMinimumY() {
      return ClientAccess.cnclientMinecraft.level.getMinY();
   }

   public static int getCollisionBlockYOffset() {
      if (ClientAccess.cnclientMinecraft.level == null || ClientAccess.cnclientMinecraft.player == null) {
         return 0;
      }
      double playerY = ClientAccess.cnclientMinecraft.player.getY();
      int roundedBaseY = (int)Math.round(playerY) + 1;
      ClientLevel level = ClientAccess.cnclientMinecraft.level;
      ClipContext clipContext = new ClipContext(
         ClientAccess.cnclientMinecraft.player.position(),
         new Vec3(ClientAccess.cnclientMinecraft.player.getX(), WorldUtils.getTopY(), ClientAccess.cnclientMinecraft.player.getZ()),
         net.minecraft.world.level.ClipContext.Block.COLLIDER,
         Fluid.NONE,
         ClientAccess.cnclientMinecraft.player
      );
      BlockHitResult collisionHit = level.clip(clipContext);
      BlockPos hitBlockPos = collisionHit.getBlockPos();
      return hitBlockPos.getY() - roundedBaseY - 1;
   }

   public static boolean hasVisibleEntitySample(Entity entity) {
      if (entity == null || ClientAccess.cnclientMinecraft.player == null) {
         return false;
      }
      AABB bounds = entity.getBoundingBox();
      float heightFraction = 0.0F;
      while (true) {
         if (!(heightFraction <= 1.0F)) {
            return false;
         }

         double sampleY = bounds.minY + (bounds.maxY - bounds.minY) * heightFraction;
         List samplePoints = BoundingBoxUtils.getCornersByDistance(bounds, sampleY);
         for (int pointIndex = 0; pointIndex < samplePoints.size(); pointIndex++) {
            Vec3 eyePosition = ClientAccess.cnclientMinecraft.player.getEyePosition();
            Vec3 endPoint = (Vec3)samplePoints.get(pointIndex);
            if (isLineVisible(eyePosition, endPoint)) {
               return true;
            }
         }

         heightFraction += 0.5F;
      }
   }

   public static boolean isLineVisible(Vec3 startPoint, Vec3 endPoint) {
      ClientLevel level = ClientAccess.cnclientMinecraft.level;
      if (level == null) {
         return false;
      }
      ClipContext clipContext = new ClipContext(
         startPoint,
         endPoint,
         net.minecraft.world.level.ClipContext.Block.COLLIDER,
         Fluid.NONE,
         ClientAccess.cnclientMinecraft.player
      );

      BlockHitResult clipResult = level.clip(clipContext);
      return clipResult.getType() == Type.MISS;
   }
}
