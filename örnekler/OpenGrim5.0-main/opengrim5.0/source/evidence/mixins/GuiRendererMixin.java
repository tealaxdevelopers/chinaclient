 

















package grim.mixins;

import a.C0l;
import com.google.common.collect.ImmutableMap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import grim.mixin.Mixin;
import grim.modules.visuals.ShieldStatus;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.fabricmc.fabric.impl.client.rendering.PictureInPictureRendererPool;
import net.fabricmc.fabric.mixin.client.rendering.GuiRendererDrawAccessor;
import net.fabricmc.fabric.mixin.client.rendering.StagedVertexBufferDrawAccessor;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.OversizedItemRenderer;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.OversizedItemRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(target = "net.minecraft.client.gui.render.GuiRenderer")
public abstract class GuiRendererMixin {
    
    
    
    private void onCloseRendererPools(CallbackInfo callbackInfo) {
        this.pipRendererPools.values().forEach(PictureInPictureRendererPool::close);
    }

    
    
    private void onPostPrepareSpecialElements(CallbackInfo callbackInfo) {
        this.pipRendererPools.values().forEach(PictureInPictureRendererPool::cleanUpUnusedRenderers);
    }

    
    
    private void wrapFixNonQuadIndexing(RenderPass renderPass, GpuBuffer gpuBuffer, IndexType indexType, Operation operation, GuiRendererDrawAccessor guiRendererDrawAccessor) {
        RenderPipeline renderPipeline = guiRendererDrawAccessor.fabric$pipeline();
        if (renderPipeline.usePipelineDrawModeForGui() && renderPipeline.getPrimitiveTopology() != PrimitiveTopology.QUADS) {
            RenderSystem.AutoStorageIndexBuffer autoStorageIndexBuffer = RenderSystem.getSequentialBuffer((PrimitiveTopology)renderPipeline.getPrimitiveTopology());
            gpuBuffer = autoStorageIndexBuffer.getBuffer(((StagedVertexBufferDrawAccessor)guiRendererDrawAccessor.fabric$Draw()).fabric$indexCount());
            indexType = autoStorageIndexBuffer.type();
        }
        operation.call(new Object[]{renderPass, gpuBuffer, indexType});
    }

    
    
    private void onMutableSpecialElementRenderers(GuiRenderState guiRenderState, FeatureRenderDispatcher featureRenderDispatcher, List list, CallbackInfo callbackInfo) {
        this.pictureInPictureRenderers = new IdentityHashMap(this.pictureInPictureRenderers);
    }

    
    
    private void onPrePrepareSpecialElements(CallbackInfo callbackInfo) {
        this.pipRendererPools.values().forEach(PictureInPictureRendererPool::newFrame);
    }

    
    
    private boolean modifyUploadPrimitivesIndividually(boolean bl, RenderPipeline renderPipeline) {
        return bl || renderPipeline.getPrimitiveTopology().connectedPrimitives;
    }

    
    
    private void recovered$init(GuiRenderState guiRenderState, FeatureRenderDispatcher featureRenderDispatcher, List<PictureInPictureRenderer<?>> list) {
        this.oversizedItemRenderers = new Object2ObjectOpenHashMap();
        this.draws = new ArrayList<Draw>();
        this.vertexBuffer = new StagedVertexBuffer(() -> "GUI Vertex Buffer", 786432);
        this.firstDrawIndexAfterBlur = Integer.MAX_VALUE;
        this.guiProjection = new Projection();
        this.guiProjectionMatrixBuffer = new ProjectionMatrixBuffer("gui");
        this.cubeMap = new CubeMap(Identifier.withDefaultNamespace((String)"textures/gui/title/background/panorama"));
        this.renderState = guiRenderState;
        this.featureRenderDispatcher = featureRenderDispatcher;
        ImmutableMap.Builder builder = ImmutableMap.builder();
        for (PictureInPictureRenderer<?> pictureInPictureRenderer : list) {
            builder.put((Object)pictureInPictureRenderer.getRenderStateClass(), pictureInPictureRenderer);
        }
        this.pictureInPictureRenderers = builder.buildOrThrow();
        this.onMutableSpecialElementRenderers(guiRenderState, featureRenderDispatcher, list, null);
    }

    
    public void close() {
        this.vertexBuffer.close();
        if (this.itemAtlas != null) {
            this.itemAtlas.close();
            this.itemAtlas = null;
        }
        this.pictureInPictureRenderers.values().forEach(PictureInPictureRenderer::close);
        this.guiProjectionMatrixBuffer.close();
        this.oversizedItemRenderers.values().forEach(PictureInPictureRenderer::close);
        this.cubeMap.close();
        this.onCloseRendererPools(null);
    }

    
    public void render() {
        ProfilerFiller profilerFiller = Profiler.get();
        if (this.renderState.panoramaRenderState != null) {
            this.cubeMap.render(10.0f, this.renderState.panoramaRenderState.spin());
        }
        profilerFiller.push("prepare");
        this.prepare();
        profilerFiller.popPush("upload");
        this.vertexBuffer.upload();
        profilerFiller.popPush("draw");
        CancellableEvent event = new CancellableEvent(false);
        C0l.X();
        this.draw();
        CancellableEvent event2 = new CancellableEvent(false);
        C0l.v();
        profilerFiller.popPush("endFrame");
        this.vertexBuffer.endDraw();
        this.vertexBuffer.endFrame();
        this.draws.clear();
        this.renderState.reset();
        this.firstDrawIndexAfterBlur = Integer.MAX_VALUE;
        this.clearUnusedOversizedItemRenderers();
        if (SharedConstants.DEBUG_SHUFFLE_UI_RENDERING_ORDER) {
            RenderPipeline.updateSortKeySeed();
            TextureSetup.updateSortKeySeed();
        }
        profilerFiller.pop();
    }

    
    private void executeDraw(Draw draw, RenderPass renderPass) {
        StagedVertexBuffer.ExecuteInfo executeInfo = this.vertexBuffer.getExecuteInfo(draw.draw);
        if (executeInfo == null) {
            return;
        }
        RenderPipeline renderPipeline = draw.pipeline();
        renderPass.setPipeline(renderPipeline);
        renderPass.setVertexBuffer(0, executeInfo.vertexBuffer().slice());
        ScreenRectangle screenRectangle = draw.scissorArea();
        if (screenRectangle != null) {
            this.enableScissor(screenRectangle, renderPass);
        } else {
            renderPass.disableScissor();
        }
        if (draw.textureSetup.texure0() != null) {
            renderPass.bindTexture("Sampler0", draw.textureSetup.texure0(), draw.textureSetup.sampler0());
        }
        if (draw.textureSetup.texure1() != null) {
            renderPass.bindTexture("Sampler1", draw.textureSetup.texure1(), draw.textureSetup.sampler1());
        }
        if (draw.textureSetup.texure2() != null) {
            renderPass.bindTexture("Sampler2", draw.textureSetup.texure2(), draw.textureSetup.sampler2());
        }
        IndexType indexType = executeInfo.indexType();
        GpuBuffer gpuBuffer = executeInfo.indexBuffer();
        RenderPass renderPass2 = renderPass;
        this.wrapFixNonQuadIndexing(renderPass2, gpuBuffer, indexType, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[com.mojang.blaze3d.systems.RenderPass, com.mojang.blaze3d.buffers.GpuBuffer, com.mojang.blaze3d.IndexType]");
            Object[] objectArray2 = objectArray;
            ((RenderPass)objectArray[0]).setIndexBuffer((GpuBuffer)objectArray2[1], (IndexType)objectArray2[2]);
            return null;
        }, (GuiRendererDrawAccessor)draw);
        renderPass.drawIndexed(executeInfo.indexCount(), 1, executeInfo.firstIndex(), executeInfo.baseVertex(), 0);
    }

    
    private void prepareItemElements() {
        Set set = this.renderState.getItemModelIdentities();
        if (set.isEmpty()) {
            return;
        }
        int n = this.getGuiScaleInvalidatingItemAtlasIfChanged();
        GuiItemAtlas guiItemAtlas = this.prepareItemAtlas(set, 16 * n);
        MutableBoolean mutableBoolean = new MutableBoolean(false);
        this.renderState.forEachItem(guiItemRenderState -> {
            GuiItemAtlas.SlotView slotView;
            if (guiItemRenderState.oversizedItemBounds() != null) {
                mutableBoolean.setTrue();
                return;
            }
            GuiItemAtlas guiItemAtlas2 = guiItemAtlas;
            TrackingItemStackRenderState trackingItemStackRenderState = guiItemRenderState.itemStackRenderState();
            CancellableEvent event = new CancellableEvent(false);
            ShieldStatus u0 = (ShieldStatus)GrimBridge.H(ShieldStatus.class);
            if (u0 != null && u0.L() && guiItemRenderState.itemStackRenderState().getModelIdentity().toString().contains("shield")) {
                guiItemRenderState.itemStackRenderState().setAnimated();
            }
            if ((slotView = guiItemAtlas2.getOrUpdate(trackingItemStackRenderState)) != null) {
                this.submitBlitFromItemAtlas((GuiItemRenderState)guiItemRenderState, slotView);
            }
        });
        if (mutableBoolean.booleanValue()) {
            this.renderState.forEachItem(guiItemRenderState -> {
                if (guiItemRenderState.oversizedItemBounds() != null) {
                    TrackingItemStackRenderState trackingItemStackRenderState = guiItemRenderState.itemStackRenderState();
                    OversizedItemRenderer oversizedItemRenderer = this.oversizedItemRenderers.computeIfAbsent(trackingItemStackRenderState.getModelIdentity(), object -> new OversizedItemRenderer());
                    ScreenRectangle screenRectangle = guiItemRenderState.oversizedItemBounds();
                    OversizedItemRenderState oversizedItemRenderState = new OversizedItemRenderState(guiItemRenderState, screenRectangle.left(), screenRectangle.top(), screenRectangle.right(), screenRectangle.bottom());
                    oversizedItemRenderer.prepare((PictureInPictureRenderState)oversizedItemRenderState, this.renderState, this.featureRenderDispatcher, n);
                }
            });
        }
    }

    
    private void addElementToMesh(GuiElementRenderState guiElementRenderState) {
        RenderPipeline renderPipeline = guiElementRenderState.pipeline();
        TextureSetup textureSetup = guiElementRenderState.textureSetup();
        ScreenRectangle screenRectangle = guiElementRenderState.scissorArea();
        if (this.previousDraw == null || renderPipeline != this.previousPipeline || this.modifyUploadPrimitivesIndividually(this.scissorChanged(screenRectangle, this.previousScissorArea), renderPipeline) || !textureSetup.equals((Object)this.previousTextureSetup)) {
            this.previousPipeline = renderPipeline;
            this.previousTextureSetup = textureSetup;
            this.previousScissorArea = screenRectangle;
            this.previousDraw = this.vertexBuffer.appendDraw(renderPipeline.getVertexFormatBinding(0), renderPipeline.getPrimitiveTopology());
            this.draws.add(new Draw(this.previousDraw, renderPipeline, textureSetup, screenRectangle));
        }
        guiElementRenderState.buildVertices(this.vertexBuffer.getVertexBuilder(Objects.requireNonNull(this.previousDraw)));
    }

    
    private void preparePictureInPicture() {
        this.onPrePrepareSpecialElements(null);
        int n = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.guiScale;
        this.renderState.forEachPictureInPicture(pictureInPictureRenderState -> this.preparePictureInPictureState(pictureInPictureRenderState, n));
        this.onPostPrepareSpecialElements(null);
    }

}
