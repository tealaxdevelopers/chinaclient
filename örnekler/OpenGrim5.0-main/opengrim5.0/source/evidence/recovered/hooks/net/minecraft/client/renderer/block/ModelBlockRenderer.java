 
















package net.minecraft.client.renderer.block;

import a.Li;
import com.mojang.blaze3d.vertex.QuadInstance;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Iterator;
import java.util.List;
import net.caffeinemc.mods.sodium.api.texture.SpriteUtil;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockTintsFactory;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class ModelBlockRenderer {
    private static final Direction[] DIRECTIONS = Direction.values();
    private final BlockModelLighter lighter;
    private final boolean ambientOcclusion;
    private final boolean cull;
    private final BlockColors blockColors;
    private final RandomSource random = RandomSource.createThreadLocalInstance((long)0L);
    private final List<BlockStateModelPart> parts = new ObjectArrayList();
    private final BlockPos.MutableBlockPos scratchPos = new BlockPos.MutableBlockPos();
    private final QuadInstance quadInstance = new QuadInstance();
    private int tintCacheIndex = -1;
    private int tintCacheValue;
    private boolean tintSourcesInitialized;
    private final List<BlockTintSource> tintSources = new ObjectArrayList();
    private final IntList computedTintValues = new IntArrayList();

    public ModelBlockRenderer(boolean bl, boolean bl2, BlockColors blockColors) {
        this.lighter = new BlockModelLighter();
        this.ambientOcclusion = bl;
        this.cull = bl2;
        this.blockColors = blockColors;
    }

    private boolean shouldRenderFace(BlockAndTintGetter blockAndTintGetter, BlockState blockState, Direction direction, BlockPos blockPos) {
        if (!this.cull) {
            return true;
        }
        BlockState blockState2 = blockAndTintGetter.getBlockState(blockPos);
        return Block.shouldRenderFace(blockState, blockState2, direction);
    }

    public static boolean forceOpaque(boolean bl, BlockState blockState) {
        boolean bl2 = !bl && blockState.getBlock() instanceof LeavesBlock;
        return Li.k(bl2, blockState);
    }

    public void tesselateBlock(BlockQuadOutput blockQuadOutput, float f, float f2, float f3, BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, BlockState blockState, BlockStateModel blockStateModel, long l) {
        this.random.setSeed(l);
        blockStateModel.collectParts(this.random, this.parts);
        if (this.parts.isEmpty()) {
            return;
        }
        try {
            Vec3 vec3 = blockState.getOffset(blockPos);
            if (this.ambientOcclusion && blockState.getLightEmission() == 0 && this.parts.getFirst().useAmbientOcclusion()) {
                this.tesselateAmbientOcclusion(blockQuadOutput, f + (float)vec3.x, f2 + (float)vec3.y, f3 + (float)vec3.z, this.parts, blockAndTintGetter, blockState, blockPos);
            } else {
                this.tesselateFlat(blockQuadOutput, f + (float)vec3.x, f2 + (float)vec3.y, f3 + (float)vec3.z, this.parts, blockAndTintGetter, blockState, blockPos);
            }
        }
        finally {
            this.parts.clear();
            this.resetTintCache();
        }
    }

    
    private void handler$bhd000$sodium$preRenderQuad(BlockQuadOutput blockQuadOutput, float f, float f2, float f3, BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos, BakedQuad bakedQuad, CallbackInfo callbackInfo) {
        if (bakedQuad.materialInfo().sprite() != null) {
            SpriteUtil.INSTANCE.markSpriteActive(bakedQuad.materialInfo().sprite());
        }
    }

    private void tesselateAmbientOcclusion(BlockQuadOutput blockQuadOutput, float f, float f2, float f3, List<BlockStateModelPart> list, BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos) {
        int n = 0;
        int n2 = 0;
        for (BlockStateModelPart blockStateModelPart : list) {
            for (Direction direction : DIRECTIONS) {
                List list2;
                boolean bl;
                int n3 = 1 << direction.ordinal();
                boolean bl2 = (n & n3) != 0;
                boolean bl3 = bl = (n2 & n3) != 0;
                if (bl2 && !bl || (list2 = blockStateModelPart.getQuads(direction)).isEmpty()) continue;
                if (!bl2) {
                    bl = this.shouldRenderFace(blockAndTintGetter, blockState, direction, (BlockPos)this.scratchPos.setWithOffset((Vec3i)blockPos, direction));
                    n |= n3;
                    if (bl) {
                        n2 |= n3;
                    }
                }
                if (!bl) continue;
                for (BakedQuad bakedQuad : list2) {
                    this.lighter.prepareQuadAmbientOcclusion(blockAndTintGetter, blockState, blockPos, bakedQuad, this.quadInstance);
                    this.putQuadWithTint(blockQuadOutput, f, f2, f3, blockAndTintGetter, blockState, blockPos, bakedQuad);
                }
            }
            List list3 = blockStateModelPart.getQuads(null);
            Iterator iterator = list3.iterator();
            while (iterator.hasNext()) {
                BakedQuad bakedQuad = (BakedQuad)iterator.next();
                this.lighter.prepareQuadAmbientOcclusion(blockAndTintGetter, blockState, blockPos, bakedQuad, this.quadInstance);
                this.putQuadWithTint(blockQuadOutput, f, f2, f3, blockAndTintGetter, blockState, blockPos, bakedQuad);
            }
        }
    }

    private void tesselateFlat(BlockQuadOutput blockQuadOutput, float f, float f2, float f3, List<BlockStateModelPart> list, BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos) {
        int n = 0;
        int n2 = 0;
        for (BlockStateModelPart blockStateModelPart : list) {
            for (Direction direction : DIRECTIONS) {
                List list2;
                boolean bl;
                int n3 = 1 << direction.ordinal();
                boolean bl2 = (n & n3) != 0;
                boolean bl3 = bl = (n2 & n3) != 0;
                if (bl2 && !bl || (list2 = blockStateModelPart.getQuads(direction)).isEmpty()) continue;
                BlockPos.MutableBlockPos mutableBlockPos = this.scratchPos.setWithOffset((Vec3i)blockPos, direction);
                if (!bl2) {
                    bl = this.shouldRenderFace(blockAndTintGetter, blockState, direction, (BlockPos)mutableBlockPos);
                    n |= n3;
                    if (bl) {
                        n2 |= n3;
                    }
                }
                if (!bl) continue;
                int n4 = this.lighter.getLightCoords(blockState, blockAndTintGetter, (BlockPos)mutableBlockPos);
                for (BakedQuad bakedQuad : list2) {
                    this.lighter.prepareQuadFlat(blockAndTintGetter, blockState, blockPos, n4, bakedQuad, this.quadInstance);
                    this.putQuadWithTint(blockQuadOutput, f, f2, f3, blockAndTintGetter, blockState, blockPos, bakedQuad);
                }
            }
            List list3 = blockStateModelPart.getQuads(null);
            Iterator iterator = list3.iterator();
            while (iterator.hasNext()) {
                BakedQuad bakedQuad = (BakedQuad)iterator.next();
                this.lighter.prepareQuadFlat(blockAndTintGetter, blockState, blockPos, -1, bakedQuad, this.quadInstance);
                this.putQuadWithTint(blockQuadOutput, f, f2, f3, blockAndTintGetter, blockState, blockPos, bakedQuad);
            }
        }
    }

    private int getTintColor(BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos, int n) {
        if (this.tintCacheIndex == n) {
            return this.tintCacheValue;
        }
        int n2 = this.computeTintColor(blockAndTintGetter, blockState, blockPos, n);
        this.tintCacheIndex = n;
        this.tintCacheValue = n2;
        return n2;
    }

    private void putQuadWithTint(BlockQuadOutput blockQuadOutput, float f, float f2, float f3, BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos, BakedQuad bakedQuad) {
        this.handler$bhd000$sodium$preRenderQuad(blockQuadOutput, f, f2, f3, blockAndTintGetter, blockState, blockPos, bakedQuad, null);
        int n = bakedQuad.materialInfo().tintIndex();
        if (n != -1) {
            this.quadInstance.multiplyColor(this.getTintColor(blockAndTintGetter, blockState, blockPos, n));
        }
        Object local16_10 = null;
        QuadInstance quadInstance = this.quadInstance;
        BakedQuad bakedQuad2 = bakedQuad;
        float f4 = f3;
        float f5 = f2;
        float f6 = f;
        BlockQuadOutput blockQuadOutput2 = blockQuadOutput;
        Object[] objectArray = new Object[]{blockQuadOutput2, Float.valueOf(f6), Float.valueOf(f5), Float.valueOf(f4), Li.I(blockState, bakedQuad2, quadInstance), quadInstance};
        ((BlockQuadOutput)objectArray[0]).put(((Float)objectArray[1]).floatValue(), ((Float)objectArray[2]).floatValue(), ((Float)objectArray[3]).floatValue(), (BakedQuad)objectArray[4], (QuadInstance)objectArray[5]);
    }

    private void configureTintCache(BlockState blockState) {
        List list = this.blockColors.getTintSources(blockState);
        int n = list.size();
        if (n > 0) {
            this.tintSources.addAll(list);
            for (int i = 0; i < n; ++i) {
                this.computedTintValues.add(-1);
            }
        }
    }

    private int computeTintColor(BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos, int n) {
        if (!this.tintSourcesInitialized) {
            this.configureTintCache(blockState);
            this.tintSourcesInitialized = true;
            this.handler$bab000$fabric-rendering-v1$injectFactoryTintCacheLoading(blockAndTintGetter, blockState, blockPos, n, null);
        }
        if (n >= this.tintSources.size()) {
            return -1;
        }
        BlockTintSource blockTintSource = this.tintSources.set(n, null);
        if (blockTintSource != null) {
            int n2 = blockTintSource.colorInWorld(blockState, blockAndTintGetter, blockPos);
            this.computedTintValues.set(n, n2);
            return n2;
        }
        return this.computedTintValues.getInt(n);
    }

    private void resetTintCache() {
        this.tintCacheIndex = -1;
        if (this.tintSourcesInitialized) {
            this.tintSources.clear();
            this.computedTintValues.clear();
            this.tintSourcesInitialized = false;
        }
    }

    
    private void handler$bab000$fabric-rendering-v1$injectFactoryTintCacheLoading(BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos, int n, CallbackInfoReturnable callbackInfoReturnable) {
        if (this.tintSources.isEmpty()) {
            BlockTintsFactory blockTintsFactory = BlockColorRegistry.getFactory((BlockState)blockState);
            if (blockTintsFactory != null) {
                blockTintsFactory.collect(blockState, blockAndTintGetter, blockPos, this.computedTintValues);
            }
            if (!this.computedTintValues.isEmpty()) {
                for (int i = 0; i < this.computedTintValues.size(); ++i) {
                    this.tintSources.add(null);
                }
            }
        }
    }
}