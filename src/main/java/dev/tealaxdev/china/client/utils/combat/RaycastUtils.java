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
      return raycast(ClientAccess.mc().level, context);
   }

   /**
    * Raycasts against an explicit block view instead of the live level.
    *
    * @param blockView Block source, typically a copied snapshot
    * @param context Ray parameters
    * @return Hit result in the same shape the live raycast produces
    */
   public static BlockHitResult raycast(BlockGetter blockView, BlockRaycastContext context) {
      Vec3 start = context.getStart();
      Vec3 end = context.getEnd();
      if (blockView == null) {
         return BlockHitResult.miss(start, Direction.UP, BlockPos.containing(end));
      }
      BiFunction<BlockRaycastContext, BlockPos, BlockHitResult> clipBlock = (blockContext, blockPos) -> {
         BlockState state = blockView.getBlockState(blockPos);
         BlockRaycastClassifier classifier = blockContext.getClassifier();

         BlockRaycastOverride override = classifier.test(blockPos, state);
         if (override == BlockRaycastOverride.IGNORE) {
            state = Blocks.AIR.defaultBlockState();
         } else if (override == BlockRaycastOverride.SOLID) {
            state = Blocks.BEDROCK.defaultBlockState();
         }

         Vec3 blockStart = blockContext.getStart();
         Vec3 blockEnd = blockContext.getEnd();
         VoxelShape shape = blockContext.getBlockShape(state, blockView, blockPos);
         BlockHitResult blockHit = blockView.clipWithInteractionOverride(blockStart, blockEnd, blockPos, shape, state);
         // Vanilla ClipContext also clips the fluid shape and keeps the closer
         // hit; without this the fluid mode configured on the context was dead.
         VoxelShape fluidShape = blockContext.getFluidShape(blockView.getFluidState(blockPos), blockView, blockPos);
         BlockHitResult fluidHit = fluidShape.clip(blockStart, blockEnd, blockPos);
         double blockDistance = blockHit == null ? Double.MAX_VALUE : blockStart.distanceToSqr(blockHit.getLocation());
         double fluidDistance = fluidHit == null ? Double.MAX_VALUE : blockStart.distanceToSqr(fluidHit.getLocation());
         return blockDistance <= fluidDistance ? blockHit : fluidHit;
      };
      Function<BlockRaycastContext, BlockHitResult> onMiss = missContext -> {
         Vec3 missStart = missContext.getStart();
         Vec3 missEnd = missContext.getEnd();
         Vec3 difference = missStart.subtract(missEnd);
         // Vanilla ClipContext reports a miss at the ray end, not the start.
         Vec3 missLocation = missContext.getEnd();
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
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return BlockHitResult.miss(origin, Direction.UP, BlockPos.containing(end));
      }
      ClipContext clipContext = new ClipContext(
         origin,
         end,
         net.minecraft.world.level.ClipContext.Block.OUTLINE,
         Fluid.NONE,
         ClientAccess.mc().player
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
         Entity cameraEntity = ClientAccess.mc().getCameraEntity();
         return player.raycastHitResult(partialTick, cameraEntity);
      } finally {
         // A failed raycast must not leave entity tracing suppressed for the
         // whole session.
         ReachModule.setNoEntityTraceSuppressed(false);
      }
   }

   public static int getGroundDistance() {
      ClientLevel level = ClientAccess.mc().level;
      if (level == null || ClientAccess.mc().player == null) {
         return 0;
      }
      ClipContext clipContext = new ClipContext(
         groundTraceOrigin(),
         new Vec3(ClientAccess.mc().player.getX(), groundTraceMinimumY(), ClientAccess.mc().player.getZ()),
         net.minecraft.world.level.ClipContext.Block.COLLIDER,
         Fluid.NONE,
         ClientAccess.mc().player
      );
      BlockHitResult groundHit = level.clip(clipContext);

      double playerY = ClientAccess.mc().player.getY();
      double verticalDifference = playerY - groundHit.getLocation().y;
      return (int)Math.round(verticalDifference);
   }

   private static Vec3 groundTraceOrigin() {
      return ClientAccess.mc().player.position();
   }

   private static double groundTraceMinimumY() {
      return ClientAccess.mc().level.getMinY();
   }

   public static int getCollisionBlockYOffset() {
      if (ClientAccess.mc().level == null || ClientAccess.mc().player == null) {
         return 0;
      }
      double playerY = ClientAccess.mc().player.getY();
      int roundedBaseY = (int)Math.round(playerY) + 1;
      ClientLevel level = ClientAccess.mc().level;
      ClipContext clipContext = new ClipContext(
         ClientAccess.mc().player.position(),
         new Vec3(ClientAccess.mc().player.getX(), WorldUtils.getTopY(), ClientAccess.mc().player.getZ()),
         net.minecraft.world.level.ClipContext.Block.COLLIDER,
         Fluid.NONE,
         ClientAccess.mc().player
      );
      BlockHitResult collisionHit = level.clip(clipContext);
      BlockPos hitBlockPos = collisionHit.getBlockPos();
      return hitBlockPos.getY() - roundedBaseY - 1;
   }

   public static boolean hasVisibleEntitySample(Entity entity) {
      if (entity == null || ClientAccess.mc().player == null) {
         return false;
      }
      AABB bounds = entity.getBoundingBox();
      float heightFraction = 0.0F;
      while (true) {
         if (!(heightFraction <= 1.0F)) {
            return false;
         }

         double sampleY = bounds.minY + (bounds.maxY - bounds.minY) * heightFraction;
         List<Vec3> samplePoints = BoundingBoxUtils.getCornersByDistance(bounds, sampleY);
         for (int pointIndex = 0; pointIndex < samplePoints.size(); pointIndex++) {
            Vec3 eyePosition = ClientAccess.mc().player.getEyePosition();
            Vec3 endPoint = samplePoints.get(pointIndex);
            if (isLineVisible(eyePosition, endPoint)) {
               return true;
            }
         }

         heightFraction += 0.5F;
      }
   }

   public static boolean isLineVisible(Vec3 startPoint, Vec3 endPoint) {
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return false;
      }
      ClipContext clipContext = new ClipContext(
         startPoint,
         endPoint,
         net.minecraft.world.level.ClipContext.Block.COLLIDER,
         Fluid.NONE,
         ClientAccess.mc().player
      );

      BlockHitResult clipResult = level.clip(clipContext);
      return clipResult.getType() == Type.MISS;
   }
}
