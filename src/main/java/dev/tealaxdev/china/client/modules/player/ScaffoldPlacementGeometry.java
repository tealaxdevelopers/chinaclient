package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.ClientAccess;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public record ScaffoldPlacementGeometry(
   Direction supportDirection,
   Vec3 aimPosition,
   VoxelShape supportShape
) implements ClientAccess {
   public static ScaffoldPlacementGeometry fromTarget(
      ScaffoldPlacementTarget target, boolean closestToPlayer
   ) {
      if (target.airPlace()) {
         AABB airTargetBounds = new AABB(target.position());
         Vec3 airCenter = target.position().getCenter();
         return new ScaffoldPlacementGeometry(null, airCenter, Shapes.create(airTargetBounds));
      }

      Direction supportDirection = target.side();
      Vec3 aimPositionResult;
      if (closestToPlayer) {
         BlockPos supportPosition = target.position().relative(supportDirection);
         aimPositionResult = closestPointAtBlockBase(supportPosition);
      } else {
         aimPositionResult = target.position().relative(supportDirection).getCenter();
      }

      ClientLevel level = ClientAccess.mc().level;
      BlockPos supportBlockPosition = target.position().relative(supportDirection);
      var supportState = level.getBlockState(supportBlockPosition);
      ClientLevel shapeLevel = ClientAccess.mc().level;
      VoxelShape supportShape = supportState.getCollisionShape(shapeLevel, supportBlockPosition);
      return new ScaffoldPlacementGeometry(supportDirection, aimPositionResult, supportShape);
   }

   private static Vec3 closestPointAtBlockBase(BlockPos position) {
      return new Vec3(closestX(position), position.getY(), closestZ(position));
   }

   /**
    * Y offset from the support block's base to the point aimed at on the
    * clicked face. The clicked face is opposite the support direction, so a
    * DOWN support is clicked on its top face and an UP support on its bottom
    * face.
    *
    * @param playerFraction Fractional player height above the block base
    * @return Offset from {@code aimPosition}'s base Y
    */
   public double aimOffsetY(double playerFraction) {
      boolean emptyShape = this.supportShape.isEmpty();
      double minimumY = emptyShape ? 0.0D : this.supportShape.bounds().minY;
      double maximumY = emptyShape ? 1.0D : this.supportShape.bounds().maxY;
      if (this.supportDirection == null) {
         return 0.5D;
      }
      return switch (this.supportDirection) {
         case DOWN -> maximumY;
         case UP -> Math.min(minimumY + 0.01D, maximumY);
         default -> emptyShape
            ? 0.5D
            : Mth.clamp(Math.max(maximumY, playerFraction) - 0.05D, minimumY, maximumY);
      };
   }

   private static double closestX(BlockPos position) {
      double playerX = ClientAccess.mc().player.getX();
      double minimumX = position.getX();
      double maximumX = position.getX() + 1;
      return Mth.clamp(playerX, minimumX, maximumX);
   }

   private static double closestZ(BlockPos position) {
      double playerZ = ClientAccess.mc().player.getZ();
      double minimumZ = position.getZ();
      double maximumZ = position.getZ() + 1;
      return Mth.clamp(playerZ, minimumZ, maximumZ);
   }

}
