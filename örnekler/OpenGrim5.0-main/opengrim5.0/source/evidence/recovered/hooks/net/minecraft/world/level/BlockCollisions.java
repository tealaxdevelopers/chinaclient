 
















package net.minecraft.world.level;

import a.Li;
import com.google.common.collect.AbstractIterator;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Cursor3D;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockCollisions<T>
extends AbstractIterator<T> {
    private final AABB box;
    private final CollisionContext context;
    private final Cursor3D cursor;
    private final BlockPos.MutableBlockPos pos;
    private final VoxelShape entityShape;
    private final CollisionGetter collisionGetter;
    private final boolean onlySuffocatingBlocks;
    private BlockGetter cachedBlockGetter;
    private long cachedBlockGetterPos;
    private final BiFunction<BlockPos.MutableBlockPos, VoxelShape, T> resultProvider;

    public BlockCollisions(CollisionGetter collisionGetter, Entity entity, AABB aABB, boolean bl, BiFunction<BlockPos.MutableBlockPos, VoxelShape, T> biFunction) {
        this(collisionGetter, entity == null ? CollisionContext.empty() : CollisionContext.of((Entity)entity), aABB, bl, biFunction);
    }

    public BlockCollisions(CollisionGetter collisionGetter, CollisionContext collisionContext, AABB aABB, boolean bl, BiFunction<BlockPos.MutableBlockPos, VoxelShape, T> biFunction) {
        this.context = collisionContext;
        this.pos = new BlockPos.MutableBlockPos();
        this.entityShape = Shapes.create((AABB)aABB);
        this.collisionGetter = collisionGetter;
        this.box = aABB;
        this.onlySuffocatingBlocks = bl;
        this.resultProvider = biFunction;
        int n = Mth.floor((double)(aABB.minX - 1.0E-7)) - 1;
        int n2 = Mth.floor((double)(aABB.maxX + 1.0E-7)) + 1;
        int n3 = Mth.floor((double)(aABB.minY - 1.0E-7)) - 1;
        int n4 = Mth.floor((double)(aABB.maxY + 1.0E-7)) + 1;
        int n5 = Mth.floor((double)(aABB.minZ - 1.0E-7)) - 1;
        int n6 = Mth.floor((double)(aABB.maxZ + 1.0E-7)) + 1;
        this.cursor = new Cursor3D(n, n3, n5, n2, n4, n6);
    }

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
            BlockState blockState = Li.J(blockGetter2, (BlockPos)mutableBlockPos);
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

    private BlockGetter getChunk(int n, int n2) {
        BlockGetter blockGetter;
        int n3 = SectionPos.blockToSectionCoord((int)n);
        int n4 = SectionPos.blockToSectionCoord((int)n2);
        long l = ChunkPos.pack((int)n3, (int)n4);
        if (this.cachedBlockGetter != null && this.cachedBlockGetterPos == l) {
            return this.cachedBlockGetter;
        }
        this.cachedBlockGetter = blockGetter = this.collisionGetter.getChunkForCollisions(n3, n4);
        this.cachedBlockGetterPos = l;
        return blockGetter;
    }
}
