 

















package grim.mixins;

import com.mojang.blaze3d.vertex.QuadInstance;
import grim.mixin.Mixin;
import net.caffeinemc.mods.sodium.api.texture.SpriteUtil;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockTintsFactory;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(target = "net.minecraft.client.renderer.block.ModelBlockRenderer")
public abstract class ModelBlockRendererMixin {
    
    
    
    private void onPreRenderQuad(BlockQuadOutput blockQuadOutput, float f, float f2, float f3, BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos, BakedQuad bakedQuad, CallbackInfo callbackInfo) {
        if (bakedQuad.materialInfo().sprite() != null) {
            SpriteUtil.INSTANCE.markSpriteActive(bakedQuad.materialInfo().sprite());
        }
    }

    
    
    private void onInjectFactoryTintCacheLoading(BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos, int n, CallbackInfoReturnable callbackInfoReturnable) {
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

    
    
    public static boolean forceOpaque(boolean bl, BlockState blockState) {
        boolean bl2 = !bl && blockState.getBlock() instanceof LeavesBlock;
        return HookBridge.k(bl2, blockState);
    }

    
    private void putQuadWithTint(BlockQuadOutput blockQuadOutput, float f, float f2, float f3, BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos, BakedQuad bakedQuad) {
        this.onPreRenderQuad(blockQuadOutput, f, f2, f3, blockAndTintGetter, blockState, blockPos, bakedQuad, null);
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
        Object[] objectArray = new Object[]{blockQuadOutput2, Float.valueOf(f6), Float.valueOf(f5), Float.valueOf(f4), HookBridge.I(blockState, bakedQuad2, quadInstance), quadInstance};
        ((BlockQuadOutput)objectArray[0]).put(((Float)objectArray[1]).floatValue(), ((Float)objectArray[2]).floatValue(), ((Float)objectArray[3]).floatValue(), (BakedQuad)objectArray[4], (QuadInstance)objectArray[5]);
    }

    
    private int computeTintColor(BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos, int n) {
        if (!this.tintSourcesInitialized) {
            this.configureTintCache(blockState);
            this.tintSourcesInitialized = true;
            this.onInjectFactoryTintCacheLoading(blockAndTintGetter, blockState, blockPos, n, null);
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

}
