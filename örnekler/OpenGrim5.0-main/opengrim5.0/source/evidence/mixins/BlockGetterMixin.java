 

















package grim.mixins;

import a.FJ;
import a.J6;
import a.Kr;
import a.RI;
import a.pi;
import grim.mixin.Mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

@Mixin(target = "net.minecraft.world.level.BlockGetter")
public abstract class BlockGetterMixin {
    
    
    default public BlockHitResult clipWithInteractionOverride(Vec3 vec3, Vec3 vec32, BlockPos blockPos, VoxelShape voxelShape, BlockState blockState) {
        BlockHitResult blockHitResult;
        CancellableEvent event = new CancellableEvent(true);
        if (!voxelShape.isEmpty()) {
            J6 j6 = new J6(FJ.I((BlockState)blockState), pi.B((BlockPos)blockPos), (Kr)new RI(voxelShape));
            j6.R();
            if (j6.w()) {
                event.setReturnValue(null);
            }
        }
        if (event.isCancelled()) {
            return (BlockHitResult)event.getReturnValue();
        }
        BlockHitResult blockHitResult2 = voxelShape.clip(vec3, vec32, blockPos);
        if (blockHitResult2 != null && (blockHitResult = blockState.getInteractionShape(this, blockPos).clip(vec3, vec32, blockPos)) != null && blockHitResult.getLocation().subtract(vec3).lengthSqr() < blockHitResult2.getLocation().subtract(vec3).lengthSqr()) {
            return blockHitResult2.withDirection(blockHitResult.getDirection());
        }
        return blockHitResult2;
    }

}
