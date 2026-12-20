package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

public class AntiPhaseItemFramePlanner extends AntiPhaseFullBlockPlanner {
   private static final List<AntiPhasePlacementShape> itemFrameShapes;

   @Override
   public AntiPhasePlacement findPlacement(
      Player target
   ) {
      AntiPhasePlacement abovePlacement = this.findAbovePlacement(target);
      return abovePlacement != null ? abovePlacement : super.findPlacement(target);
   }

   @Override
   protected AABB getPlacementBounds(BlockPos position, Direction supportDirection) {
      for (AntiPhasePlacementShape shape : itemFrameShapes) {
         Direction shapeDirection = shape.direction();
         // Shapes are keyed by the direction of the support block (the side the
         // frame's plate rests against), so match the support direction itself.
         if (shapeDirection == supportDirection) {
            AABB shapeBounds = shape.bounds();
            return shapeBounds.move(position);
         }
      }

      return new AABB(position);
   }

   private AntiPhasePlacement findAbovePlacement(Player target) {
      BlockPos targetPosition = PlayerStateUtils.getRoundedBlockPosition((net.minecraft.world.entity.LivingEntity)(target));
      BlockPos abovePosition = targetPosition.above();
      if (WorldUtils.isAir(abovePosition)) {
         if (ClientContext.worldStateManager.isPlacementOccupied(targetPosition)) {
            List<Direction> validDirections = BlockInteractionUtils.getStrictDirections(targetPosition);

            if (BlockInteractionUtils.isStrictDirectionEnabled()
               && !validDirections.contains(Direction.UP)) {
               return null;
            }

            return new AntiPhasePlacement(targetPosition, Direction.UP, this.getPlacementBounds(targetPosition.above(), Direction.DOWN));
         }
      }

      return null;
   }

   static {
      // Pair every direction with the item frame plate on that side: a frame
      // attached to the block at support direction S has its plate against S
      // (vanilla ItemFrame#createBoundingBox moves the plate to the opposite of
      // the frame's facing, and the frame faces away from its support).
      itemFrameShapes = List.of(
         new AntiPhasePlacementShape(Direction.EAST, Block.box(15.0, 2.0D, 2.0D, 16.0D, 14.0D, 14.0D).bounds()),
         new AntiPhasePlacementShape(Direction.WEST, Block.box(0.0, 2.0D, 2.0D, 1.0D, 14.0D, 14.0D).bounds()),
         new AntiPhasePlacementShape(Direction.NORTH, Block.box(2.0D, 2.0D, 0.0, 14.0D, 14.0D, 1.0D).bounds()),
         new AntiPhasePlacementShape(Direction.SOUTH, Block.box(2.0D, 2.0D, 15.0D, 14.0D, 14.0D, 16.0D).bounds()),
         new AntiPhasePlacementShape(Direction.DOWN, Block.box(2.0D, 0.0, 2.0D, 14.0D, 1.0D, 14.0D).bounds()),
         new AntiPhasePlacementShape(Direction.UP, Block.box(2.0D, 15.0D, 2.0D, 14.0D, 16.0D, 14.0D).bounds())
      );
   }
}
