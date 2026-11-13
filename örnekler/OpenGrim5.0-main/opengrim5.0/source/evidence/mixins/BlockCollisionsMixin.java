 

















package grim.mixins;

import com.google.common.collect.AbstractIterator;
import grim.mixin.Mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

@Mixin(target = "net.minecraft.world.level.BlockCollisions")
public abstract class BlockCollisionsMixin<T>
extends AbstractIterator<T> {
    
    
    protected T computeNext() {
        while (this.cursor.advance()) {
            BlockGetter blockGetter;
            int n = this.cursor.nextX();
            int n2 = this.cursor.nextY();
            int n3 = this.cursor.nextZ();
            int n4 = this.cursor.getNextType();
            if (n4 == 3 || (blockGetter = this.getChunk(n, n3)) == null) continue;
            this.pos.set(n, n2, n3);
            BlockPos.MutableBlockPos mutableBlockPos = this.pos;
            BlockGetter blockGetter2 = blockGetter;
            BlockState blockState = HookBridge.J(blockGetter2, (BlockPos)mutableBlockPos);
            if (this.onlySuffocatingBlocks && !blockState.isSuffocating(blockGetter, (BlockPos)this.pos) || n4 == 1 && !blockState.hasLargeCollisionShape() || n4 == 2 && !blockState.is((Object)Blocks.MOVING_PISTON)) continue;
            VoxelShape voxelShape = this.context.getCollisionShape(blockState, this.collisionGetter, (BlockPos)this.pos);
            if (voxelShape == Shapes.block()) {
                if (!this.box.intersects((double)n, (double)n2, (double)n3, (double)n + 1.0, (double)n2 + 1.0, (double)n3 + 1.0)) continue;
                return this.resultProvider.apply(this.pos, voxelShape.move((Vec3i)this.pos));
            }
            VoxelShape voxelShape2 = voxelShape.move((Vec3i)this.pos);
            if (voxelShape2.isEmpty() || !Shapes.joinIsNotEmpty((VoxelShape)voxelShape2, (VoxelShape)this.entityShape, (BooleanOp)BooleanOp.AND)) continue;
            return this.resultProvider.apply(this.pos, voxelShape2);
        }
        return (T)this.endOfData();
    }

}
