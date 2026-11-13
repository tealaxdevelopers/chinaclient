 

















package grim.mixins;

import a.WO;
import grim.mixin.Mixin;
import net.caffeinemc.mods.sodium.client.render.frapi.render.ExtendedBlockModelFeatureRenderer;
import net.caffeinemc.mods.sodium.client.render.frapi.render.ExtendedItemFeatureRenderer;
import net.fabricmc.fabric.api.client.renderer.v1.render.submit.ExtendedBlockModelSubmit;
import net.fabricmc.fabric.api.client.renderer.v1.render.submit.ExtendedItemSubmit;
import net.fabricmc.fabric.impl.client.rendering.FeatureRendererRegistryImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(target = "net.minecraft.client.renderer.feature.FeatureRenderDispatcher")
public abstract class FeatureRenderDispatcherMixin {
    
    
    
    private void onRegisterExtendedFeatureRenderers(CallbackInfo callbackInfo) {
        this.featureRenderers.put(ExtendedBlockModelSubmit.TYPE, (FeatureRenderer)new ExtendedBlockModelFeatureRenderer());
        this.featureRenderers.put(ExtendedItemSubmit.TYPE, (FeatureRenderer)new ExtendedItemFeatureRenderer());
    }

    
    
    private void onRegisterExtendedFeatureRenderers2(CallbackInfo callbackInfo) {
        FeatureRendererRegistryImpl.registerRenderers((FeatureRendererMap)this.featureRenderers);
    }

    
    
    private void recovered$init(RenderBuffers renderBuffers, ModelManager modelManager, AtlasManager atlasManager, Font font, GameRenderState gameRenderState) {
        this.modelManager = modelManager;
        this.atlasManager = atlasManager;
        this.font = font;
        this.gameRenderState = gameRenderState;
        this.stagedVertexBuffer = renderBuffers.stagedVertexBuffer();
        this.featureRenderers.put(ShadowFeatureRenderer.TYPE, (FeatureRenderer)new ShadowFeatureRenderer());
        this.featureRenderers.put(FlameFeatureRenderer.TYPE, (FeatureRenderer)new FlameFeatureRenderer());
        this.featureRenderers.put(ModelFeatureRenderer.TYPE, (FeatureRenderer)new ModelFeatureRenderer());
        this.featureRenderers.put(NameTagFeatureRenderer.TYPE, (FeatureRenderer)new NameTagFeatureRenderer());
        this.featureRenderers.put(TextFeatureRenderer.TYPE, (FeatureRenderer)new TextFeatureRenderer());
        this.featureRenderers.put(LeashFeatureRenderer.TYPE, (FeatureRenderer)new LeashFeatureRenderer());
        this.featureRenderers.put(ItemFeatureRenderer.TYPE, (FeatureRenderer)new ItemFeatureRenderer());
        this.featureRenderers.put(CustomFeatureRenderer.TYPE, (FeatureRenderer)new CustomFeatureRenderer());
        this.featureRenderers.put(BlockModelFeatureRenderer.TYPE, (FeatureRenderer)new BlockModelFeatureRenderer());
        this.featureRenderers.put(MovingBlockFeatureRenderer.TYPE, (FeatureRenderer)new MovingBlockFeatureRenderer());
        this.featureRenderers.put(QuadParticleFeatureRenderer.TYPE, (FeatureRenderer)new QuadParticleFeatureRenderer());
        this.featureRenderers.put(ShapeOutlineFeatureRenderer.TYPE, (FeatureRenderer)new ShapeOutlineFeatureRenderer());
        this.featureRenderers.put(GizmoFeatureRenderer.TYPE, (FeatureRenderer)new GizmoFeatureRenderer());
        this.onRegisterExtendedFeatureRenderers2(null);
        this.onRegisterExtendedFeatureRenderers(null);
    }

    
    public PreparedFrame prepareFrame(SubmitNodeStorage submitNodeStorage) {
        PreparedFrame preparedFrame;
        Minecraft minecraft = Minecraft.getInstance();
        Object local6_3 = null;
        SubmitNodeStorage submitNodeStorage2 = submitNodeStorage;
        FeatureFrameContext featureFrameContext = new FeatureFrameContext(this.gameRenderState.optionsRenderState, this.font, this.modelManager.getBlockStateModelSet(), minecraft.getBlockColors(), minecraft.getTextureManager(), this.atlasManager, minecraft.gameRenderer.lightmap(), this.stagedVertexBuffer);
        FeatureRenderDispatcher featureRenderDispatcher = this;
        PreparedFrame preparedFrame2 = this.preparedFrame;
        boolean bl = preparedFrame2.context != null;
        try {
            Object[] objectArray = new Object[]{featureRenderDispatcher, featureFrameContext, submitNodeStorage2};
            preparedFrame = ((FeatureRenderDispatcher)objectArray[0]).prepareFrameWithContext((FeatureFrameContext)objectArray[1], (SubmitNodeStorage)objectArray[2]);
        }
        catch (Throwable throwable) {
            WO.T((AutoCloseable)this.preparedFrame, (boolean)bl, (preparedFrame2.context != null ? 1 : 0) != 0, (Throwable)throwable);
            throw throwable;
        }
        return preparedFrame;
    }

}
