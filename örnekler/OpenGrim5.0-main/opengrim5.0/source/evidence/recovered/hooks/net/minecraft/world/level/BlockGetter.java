 
















package net.minecraft.world.level;

import a.FJ;
import a.J6;
import a.Kr;
import a.RI;
import a.pi;
import b.b;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.blockgetter.v2.FabricBlockGetter;
import net.fabricmc.fabric.mixin.blockgetter.BlockGetterMixin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface BlockGetter
extends LevelHeightAccessor,
FabricBlockGetter,
BlockGetterMixin {
    default public BlockHitResult clipWithInteractionOverride(Vec3 vec3, Vec3 vec32, BlockPos blockPos, VoxelShape voxelShape, BlockState blockState) {
        BlockHitResult blockHitResult;
        b b2 = new b(true);
        if (!voxelShape.isEmpty()) {
            J6 j6 = new J6(FJ.I((BlockState)blockState), pi.B((BlockPos)blockPos), (Kr)new RI(voxelShape));
            j6.R();
            if (j6.w()) {
                b2.d(null);
            }
        }
        if (b2.a()) {
            return (BlockHitResult)b2.b();
        }
        BlockHitResult blockHitResult2 = voxelShape.clip(vec3, vec32, blockPos);
        if (blockHitResult2 != null && (blockHitResult = blockState.getInteractionShape(this, blockPos).clip(vec3, vec32, blockPos)) != null && blockHitResult.getLocation().subtract(vec3).lengthSqr() < blockHitResult2.getLocation().subtract(vec3).lengthSqr()) {
            return blockHitResult2.withDirection(blockHitResult.getDirection());
        }
        return blockHitResult2;
    }

    public static boolean forEachBlockIntersectedBetween(Vec3 vec3, Vec3 vec32, AABB aABB, BlockStepVisitor blockStepVisitor) {
        Vec3 vec33 = vec32.subtract(vec3);
        if (vec33.lengthSqr() < (double)Mth.square((float)1.0E-5f)) {
            for (BlockPos blockPos : BlockPos.betweenClosed((AABB)aABB)) {
                if (blockStepVisitor.visit(blockPos, 0)) continue;
                return false;
            }
            return true;
        }
        LongOpenHashSet longOpenHashSet = new LongOpenHashSet();
        for (Object object : BlockPos.betweenCornersInDirection((AABB)aABB.move(vec33.scale(-1.0)), (Vec3)vec33)) {
            if (!blockStepVisitor.visit((BlockPos)object, 0)) {
                return false;
            }
            longOpenHashSet.add(object.asLong());
        }
        int n = BlockGetter.addCollisionsAlongTravel((LongSet)longOpenHashSet, vec33, aABB, blockStepVisitor);
        if (n < 0) {
            return false;
        }
        for (BlockPos blockPos : BlockPos.betweenCornersInDirection((AABB)aABB, (Vec3)vec33)) {
            if (!longOpenHashSet.add(blockPos.asLong()) || blockStepVisitor.visit(blockPos, n + 1)) continue;
            return false;
        }
        return true;
    }

    private static int addCollisionsAlongTravel(LongSet longSet, Vec3 vec3, AABB aABB, BlockStepVisitor blockStepVisitor) {
        double d = aABB.getXsize();
        double d2 = aABB.getYsize();
        double d3 = aABB.getZsize();
        Vec3i vec3i = BlockGetter.getFurthestCorner(vec3);
        Vec3 vec32 = aABB.getCenter();
        Vec3 vec33 = new Vec3(vec32.x() + d * 0.5 * (double)vec3i.getX(), vec32.y() + d2 * 0.5 * (double)vec3i.getY(), vec32.z() + d3 * 0.5 * (double)vec3i.getZ());
        Vec3 vec34 = vec33.subtract(vec3);
        int n = Mth.floor((double)vec34.x);
        int n2 = Mth.floor((double)vec34.y);
        int n3 = Mth.floor((double)vec34.z);
        int n4 = Mth.sign((double)vec3.x);
        int n5 = Mth.sign((double)vec3.y);
        int n6 = Mth.sign((double)vec3.z);
        double d4 = n4 == 0 ? Double.MAX_VALUE : (double)n4 / vec3.x;
        double d5 = n5 == 0 ? Double.MAX_VALUE : (double)n5 / vec3.y;
        double d6 = n6 == 0 ? Double.MAX_VALUE : (double)n6 / vec3.z;
        double d7 = d4 * (n4 > 0 ? 1.0 - Mth.frac((double)vec34.x) : Mth.frac((double)vec34.x));
        double d8 = d5 * (n5 > 0 ? 1.0 - Mth.frac((double)vec34.y) : Mth.frac((double)vec34.y));
        double d9 = d6 * (n6 > 0 ? 1.0 - Mth.frac((double)vec34.z) : Mth.frac((double)vec34.z));
        int n7 = 0;
        while (d7 <= 1.0 || d8 <= 1.0 || d9 <= 1.0) {
            if (d7 < d8) {
                if (d7 < d9) {
                    n += n4;
                    d7 += d4;
                } else {
                    n3 += n6;
                    d9 += d6;
                }
            } else if (d8 < d9) {
                n2 += n5;
                d8 += d5;
            } else {
                n3 += n6;
                d9 += d6;
            }
            Optional optional = AABB.clip((double)n, (double)n2, (double)n3, (double)(n + 1), (double)(n2 + 1), (double)(n3 + 1), (Vec3)vec34, (Vec3)vec33);
            if (optional.isEmpty()) continue;
            Vec3 vec35 = (Vec3)optional.get();
            double d10 = Mth.clamp((double)vec35.x, (double)((double)n + (double)1.0E-5f), (double)((double)n + 1.0 - (double)1.0E-5f));
            double d11 = Mth.clamp((double)vec35.y, (double)((double)n2 + (double)1.0E-5f), (double)((double)n2 + 1.0 - (double)1.0E-5f));
            double d12 = Mth.clamp((double)vec35.z, (double)((double)n3 + (double)1.0E-5f), (double)((double)n3 + 1.0 - (double)1.0E-5f));
            int n8 = Mth.floor((double)(d10 - d * (double)vec3i.getX()));
            int n9 = Mth.floor((double)(d11 - d2 * (double)vec3i.getY()));
            int n10 = Mth.floor((double)(d12 - d3 * (double)vec3i.getZ()));
            int n11 = ++n7;
            for (BlockPos blockPos : BlockPos.betweenCornersInDirection((int)n, (int)n2, (int)n3, (int)n8, (int)n9, (int)n10, (Vec3)vec3)) {
                if (!longSet.add(blockPos.asLong()) || blockStepVisitor.visit(blockPos, n11)) continue;
                return -1;
            }
        }
        return n7;
    }

    private static Vec3i getFurthestCorner(Vec3 vec3) {
        int n;
        double d = Math.abs(Vec3.X_AXIS.dot(vec3));
        double d2 = Math.abs(Vec3.Y_AXIS.dot(vec3));
        double d3 = Math.abs(Vec3.Z_AXIS.dot(vec3));
        int n2 = vec3.x >= 0.0 ? 1 : -1;
        int n3 = vec3.y >= 0.0 ? 1 : -1;
        int n4 = n = vec3.z >= 0.0 ? 1 : -1;
        if (d <= d2 && d <= d3) {
            return new Vec3i(-n2, -n, n3);
        }
        if (d2 <= d3) {
            return new Vec3i(n, -n3, -n2);
        }
        return new Vec3i(-n3, n2, -n);
    }

    default public double getBlockFloorHeight(VoxelShape voxelShape, Supplier<VoxelShape> supplier) {
        if (!voxelShape.isEmpty()) {
            return voxelShape.max(Direction.Axis.Y);
        }
        double d = supplier.get().max(Direction.Axis.Y);
        if (d >= 1.0) {
            return d - 1.0;
        }
        return Double.NEGATIVE_INFINITY;
    }

    default public double getBlockFloorHeight(BlockPos blockPos) {
        return this.getBlockFloorHeight(this.getBlockState(blockPos).getCollisionShape(this, blockPos), () -> {
            BlockPos blockPos2 = blockPos.below();
            return this.getBlockState(blockPos2).getCollisionShape(this, blockPos2);
        });
    }

    public static <T, C> T traverseBlocks(Vec3 vec3, Vec3 vec32, C c, BiFunction<C, BlockPos, T> biFunction, Function<C, T> function) {
        int n;
        int n2;
        if (vec3.equals((Object)vec32)) {
            return function.apply(c);
        }
        double d = Mth.lerp((double)-1.0E-7, (double)vec32.x, (double)vec3.x);
        double d2 = Mth.lerp((double)-1.0E-7, (double)vec32.y, (double)vec3.y);
        double d3 = Mth.lerp((double)-1.0E-7, (double)vec32.z, (double)vec3.z);
        double d4 = Mth.lerp((double)-1.0E-7, (double)vec3.x, (double)vec32.x);
        double d5 = Mth.lerp((double)-1.0E-7, (double)vec3.y, (double)vec32.y);
        double d6 = Mth.lerp((double)-1.0E-7, (double)vec3.z, (double)vec32.z);
        int n3 = Mth.floor((double)d4);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(n3, n2 = Mth.floor((double)d5), n = Mth.floor((double)d6));
        T t = biFunction.apply(c, (BlockPos)mutableBlockPos);
        if (t != null) {
            return t;
        }
        double d7 = d - d4;
        double d8 = d2 - d5;
        double d9 = d3 - d6;
        int n4 = Mth.sign((double)d7);
        int n5 = Mth.sign((double)d8);
        int n6 = Mth.sign((double)d9);
        double d10 = n4 == 0 ? Double.MAX_VALUE : (double)n4 / d7;
        double d11 = n5 == 0 ? Double.MAX_VALUE : (double)n5 / d8;
        double d12 = n6 == 0 ? Double.MAX_VALUE : (double)n6 / d9;
        double d13 = d10 * (n4 > 0 ? 1.0 - Mth.frac((double)d4) : Mth.frac((double)d4));
        double d14 = d11 * (n5 > 0 ? 1.0 - Mth.frac((double)d5) : Mth.frac((double)d5));
        double d15 = d12 * (n6 > 0 ? 1.0 - Mth.frac((double)d6) : Mth.frac((double)d6));
        while (d13 <= 1.0 || d14 <= 1.0 || d15 <= 1.0) {
            T t2;
            if (d13 < d14) {
                if (d13 < d15) {
                    n3 += n4;
                    d13 += d10;
                } else {
                    n += n6;
                    d15 += d12;
                }
            } else if (d14 < d15) {
                n2 += n5;
                d14 += d11;
            } else {
                n += n6;
                d15 += d12;
            }
            if ((t2 = biFunction.apply(c, (BlockPos)mutableBlockPos.set(n3, n2, n))) == null) continue;
            return t2;
        }
        return function.apply(c);
    }

    default public BlockHitResult isBlockInLine(ClipBlockStateContext clipBlockStateContext2) {
        return BlockGetter.traverseBlocks(clipBlockStateContext2.getFrom(), clipBlockStateContext2.getTo(), clipBlockStateContext2, (clipBlockStateContext, blockPos) -> {
            BlockState blockState = this.getBlockState((BlockPos)blockPos);
            Vec3 vec3 = clipBlockStateContext.getFrom().subtract(clipBlockStateContext.getTo());
            return clipBlockStateContext.isTargetBlock().test(blockState) ? new BlockHitResult(clipBlockStateContext.getTo(), Direction.getApproximateNearest(vec3.x, vec3.y, vec3.z), BlockPos.containing((Position)clipBlockStateContext.getTo()), false) : null;
        }, clipBlockStateContext -> {
            Vec3 vec3 = clipBlockStateContext.getFrom().subtract(clipBlockStateContext.getTo());
            return BlockHitResult.miss((Vec3)clipBlockStateContext.getTo(), (Direction)Direction.getApproximateNearest(vec3.x, vec3.y, vec3.z), (BlockPos)BlockPos.containing((Position)clipBlockStateContext.getTo()));
        });
    }

    public BlockState getBlockState(BlockPos var1);

    public FluidState getFluidState(BlockPos var1);

    public BlockEntity getBlockEntity(BlockPos var1);

    default public <T extends BlockEntity> Optional<T> getBlockEntity(BlockPos blockPos, BlockEntityType<T> blockEntityType) {
        BlockEntity blockEntity = this.getBlockEntity(blockPos);
        if (blockEntity == null || blockEntity.getType() != blockEntityType) {
            return Optional.empty();
        }
        return Optional.of(blockEntity);
    }

    default public int getLightEmission(BlockPos blockPos) {
        return this.getBlockState(blockPos).getLightEmission();
    }

    default public Stream<BlockState> getBlockStates(AABB aABB) {
        return BlockPos.betweenClosedStream((AABB)aABB).map(this::getBlockState);
    }

    default public BlockHitResult clip(ClipContext clipContext2) {
        return BlockGetter.traverseBlocks(clipContext2.getFrom(), clipContext2.getTo(), clipContext2, (clipContext, blockPos) -> {
            BlockState blockState = this.getBlockState((BlockPos)blockPos);
            FluidState fluidState = this.getFluidState((BlockPos)blockPos);
            Vec3 vec3 = clipContext.getFrom();
            Vec3 vec32 = clipContext.getTo();
            VoxelShape voxelShape = clipContext.getBlockShape(blockState, this, blockPos);
            BlockHitResult blockHitResult = this.clipWithInteractionOverride(vec3, vec32, (BlockPos)blockPos, voxelShape, blockState);
            VoxelShape voxelShape2 = clipContext.getFluidShape(fluidState, this, blockPos);
            BlockHitResult blockHitResult2 = voxelShape2.clip(vec3, vec32, blockPos);
            double d = blockHitResult == null ? Double.MAX_VALUE : clipContext.getFrom().distanceToSqr(blockHitResult.getLocation());
            double d2 = blockHitResult2 == null ? Double.MAX_VALUE : clipContext.getFrom().distanceToSqr(blockHitResult2.getLocation());
            return d <= d2 ? blockHitResult : blockHitResult2;
        }, clipContext -> {
            Vec3 vec3 = clipContext.getFrom().subtract(clipContext.getTo());
            return BlockHitResult.miss((Vec3)clipContext.getTo(), (Direction)Direction.getApproximateNearest(vec3.x, vec3.y, vec3.z), (BlockPos)BlockPos.containing((Position)clipContext.getTo()));
        });
    }
}
