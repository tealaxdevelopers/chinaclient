 
















package net.minecraft.client.renderer.feature;

import a.WO;
import java.util.List;
import java.util.Map;
import net.caffeinemc.mods.sodium.client.render.frapi.render.ExtendedBlockModelFeatureRenderer;
import net.caffeinemc.mods.sodium.client.render.frapi.render.ExtendedItemFeatureRenderer;
import net.fabricmc.fabric.api.client.renderer.v1.render.submit.ExtendedBlockModelSubmit;
import net.fabricmc.fabric.api.client.renderer.v1.render.submit.ExtendedItemSubmit;
import net.fabricmc.fabric.impl.client.rendering.FeatureRendererRegistryImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class FeatureRenderDispatcher
implements AutoCloseable {
    private final ModelManager modelManager;
    private final AtlasManager atlasManager;
    private final Font font;
    private final GameRenderState gameRenderState;
    private final StagedVertexBuffer stagedVertexBuffer;
    private final FeatureRendererMap featureRenderers = new FeatureRendererMap();
    private final PreparedFrame preparedFrame = new PreparedFrame(this);

    public FeatureRenderDispatcher(RenderBuffers renderBuffers, ModelManager modelManager, AtlasManager atlasManager, Font font, GameRenderState gameRenderState) {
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
        this.handler$zpg000$fabric-rendering-v1$registerExtendedFeatureRenderers(null);
        this.handler$bhm001$sodium$registerExtendedFeatureRenderers(null);
    }

    @Override
    public void close() {
        this.featureRenderers.close();
    }

    
    private void handler$bhm001$sodium$registerExtendedFeatureRenderers(CallbackInfo callbackInfo) {
        this.featureRenderers.put(ExtendedBlockModelSubmit.TYPE, (FeatureRenderer)new ExtendedBlockModelFeatureRenderer());
        this.featureRenderers.put(ExtendedItemSubmit.TYPE, (FeatureRenderer)new ExtendedItemFeatureRenderer());
    }

    public void renderAllFeatures(SubmitNodeStorage submitNodeStorage) {
        try (PreparedFrame preparedFrame = this.prepareFrame(submitNodeStorage);){
            preparedFrame.executeSolid();
            preparedFrame.executeTranslucent();
            preparedFrame.executeTranslucentAfterTerrain();
            preparedFrame.executeAlwaysOnTop();
        }
    }

    
    private void handler$zpg000$fabric-rendering-v1$registerExtendedFeatureRenderers(CallbackInfo callbackInfo) {
        FeatureRendererRegistryImpl.registerRenderers((FeatureRendererMap)this.featureRenderers);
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

    private PreparedFrame prepareFrameWithContext(FeatureFrameContext featureFrameContext, SubmitNodeStorage submitNodeStorage) {
        PreparedFrame preparedFrame = this.preparedFrame.begin(featureFrameContext, submitNodeStorage);
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("sort");
        submitNodeStorage.drainPhases(featureRenderPhase -> featureRenderPhase.sortInto((FeatureRenderPhase.Output)new PhaseSubmitGrouper(preparedFrame, featureRenderPhase)));
        profilerFiller.popPush("beginPrepare");
        for (FeatureRenderer object : this.featureRenderers.values()) {
            object.beginPrepare(featureFrameContext);
        }
        profilerFiller.popPush("prepare");
        for (Map.Entry entry : preparedFrame.groupsByFeature.entrySet()) {
            profilerFiller.push(((FeatureRendererType)entry.getKey()).toString());
            for (PreparedGroup preparedGroup : (List)entry.getValue()) {
                preparedGroup.prepare(featureFrameContext, this.featureRenderers, preparedFrame.allSubmits);
            }
            profilerFiller.pop();
        }
        profilerFiller.popPush("finishPrepare");
        for (FeatureRenderer featureRenderer : this.featureRenderers.values()) {
            featureRenderer.finishPrepare(featureFrameContext);
        }
        profilerFiller.popPush("uploadSharedVertexBuffer");
        this.stagedVertexBuffer.upload();
        profilerFiller.pop();
        return preparedFrame;
    }
}