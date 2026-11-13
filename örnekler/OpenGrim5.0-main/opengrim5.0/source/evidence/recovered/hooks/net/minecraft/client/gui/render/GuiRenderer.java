 
















package net.minecraft.client.gui.render;

import a.C0l;
import a.U0;
import a._P;
import b.b;
import com.google.common.collect.ImmutableMap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.fabric.impl.client.rendering.GuiRendererExtensions;
import net.fabricmc.fabric.impl.client.rendering.PictureInPictureRendererPool;
import net.fabricmc.fabric.impl.client.rendering.PictureInPictureRendererRegistryImpl;
import net.fabricmc.fabric.mixin.client.rendering.GuiRendererDrawAccessor;
import net.fabricmc.fabric.mixin.client.rendering.StagedVertexBufferDrawAccessor;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.OversizedItemRenderer;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.state.WindowRenderState;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.OversizedItemRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class GuiRenderer
implements AutoCloseable,
GuiRendererExtensions {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final float MAX_GUI_Z = 10000.0f;
    public static final float MIN_GUI_Z = 0.0f;
    private static final float GUI_Z_NEAR = 1000.0f;
    public static final int GUI_3D_Z_FAR = 1000;
    public static final int GUI_3D_Z_NEAR = -1000;
    public static final int DEFAULT_ITEM_SIZE = 16;
    public static final Vector4fc CLEAR_COLOR = new Vector4f(0.0f);
    private static final Comparator<ScreenRectangle> SCISSOR_COMPARATOR = Comparator.nullsFirst(Comparator.comparing(ScreenRectangle::top).thenComparing(ScreenRectangle::bottom).thenComparing(ScreenRectangle::left).thenComparing(ScreenRectangle::right));
    private static final Comparator<TextureSetup> TEXTURE_COMPARATOR = Comparator.nullsFirst(Comparator.comparing(TextureSetup::getSortKey));
    private static final Comparator<GuiElementRenderState> ELEMENT_SORT_COMPARATOR = Comparator.comparing(GuiElementRenderState::scissorArea, SCISSOR_COMPARATOR).thenComparing(GuiElementRenderState::pipeline, Comparator.comparing(RenderPipeline::getSortKey)).thenComparing(GuiElementRenderState::textureSetup, TEXTURE_COMPARATOR);
    private final Map<Object, OversizedItemRenderer> oversizedItemRenderers;
    public GuiRenderState renderState;
    private final List<Draw> draws;
    private final StagedVertexBuffer vertexBuffer;
    private int firstDrawIndexAfterBlur;
    private final Projection guiProjection;
    private final ProjectionMatrixBuffer guiProjectionMatrixBuffer;
    private final FeatureRenderDispatcher featureRenderDispatcher;
    private Map<Class<? extends PictureInPictureRenderState>, PictureInPictureRenderer<?>> pictureInPictureRenderers;
    private GuiItemAtlas itemAtlas;
    private int cachedGuiScale;
    private final CubeMap cubeMap;
    private ScreenRectangle previousScissorArea = null;
    private RenderPipeline previousPipeline = null;
    private TextureSetup previousTextureSetup = null;
    private StagedVertexBuffer.Draw previousDraw;
    private boolean hasFabricInitialized = false;
    private final Map pipRendererPools = new HashMap();

    public GuiRenderer(GuiRenderState guiRenderState, FeatureRenderDispatcher featureRenderDispatcher, List<PictureInPictureRenderer<?>> list) {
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
        this.handler$zpk000$fabric-rendering-v1$mutableSpecialElementRenderers(guiRenderState, featureRenderDispatcher, list, null);
    }

    @Override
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
        this.handler$zpk000$fabric-rendering-v1$closeRendererPools(null);
    }

    private void prepare() {
        this.preparePictureInPicture();
        this.prepareItemElements();
        this.prepareText();
        this.renderState.sortElements(ELEMENT_SORT_COMPARATOR);
        this.addElementsToMeshes(GuiRenderState.TraverseRange.BEFORE_BLUR);
        this.firstDrawIndexAfterBlur = this.draws.size();
        this.addElementsToMeshes(GuiRenderState.TraverseRange.AFTER_BLUR);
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
        b b2 = new b(false);
        C0l.X();
        this.draw();
        b b3 = new b(false);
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

    public final void draw() {
        if (this.draws.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        WindowRenderState windowRenderState = minecraft.gameRenderer.gameRenderState().windowRenderState;
        this.guiProjection.setupOrtho(1000.0f, 11000.0f, (float)windowRenderState.width / (float)windowRenderState.guiScale, (float)windowRenderState.height / (float)windowRenderState.guiScale, true);
        RenderSystem.setProjectionMatrix((GpuBufferSlice)this.guiProjectionMatrixBuffer.getBuffer(this.guiProjection), (ProjectionType)ProjectionType.ORTHOGRAPHIC);
        RenderTarget renderTarget = minecraft.gameRenderer.mainRenderTarget();
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f().setTranslation(0.0f, 0.0f, -11000.0f));
        if (this.firstDrawIndexAfterBlur > 0) {
            this.executeDrawRange(() -> "GUI before blur", renderTarget, gpuBufferSlice, 0, Math.min(this.firstDrawIndexAfterBlur, this.draws.size()));
        }
        if (this.draws.size() <= this.firstDrawIndexAfterBlur) {
            return;
        }
        RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(renderTarget.getDepthTexture(), 0.0);
        minecraft.gameRenderer.processBlurEffect();
        this.executeDrawRange(() -> "GUI after blur", renderTarget, gpuBufferSlice, this.firstDrawIndexAfterBlur, this.draws.size());
    }

    
    private void handler$zpk000$fabric-rendering-v1$closeRendererPools(CallbackInfo callbackInfo) {
        this.pipRendererPools.values().forEach(PictureInPictureRendererPool::close);
    }

    public void registerPanoramaTextures(TextureManager textureManager) {
        this.cubeMap.registerTextures(textureManager);
    }

    private void prepareText() {
        this.renderState.forEachText(guiTextRenderState -> {
            Matrix3x2fc matrix3x2fc = guiTextRenderState.pose;
            ScreenRectangle screenRectangle = guiTextRenderState.scissor;
            guiTextRenderState.ensurePrepared().visit((Font.GlyphVisitor)new  );
        });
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
        this.wrapOperation$zpk000$fabric-rendering-v1$fixNonQuadIndexing(renderPass2, gpuBuffer, indexType, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[com.mojang.blaze3d.systems.RenderPass, com.mojang.blaze3d.buffers.GpuBuffer, com.mojang.blaze3d.IndexType]");
            Object[] objectArray2 = objectArray;
            ((RenderPass)objectArray[0]).setIndexBuffer((GpuBuffer)objectArray2[1], (IndexType)objectArray2[2]);
            return null;
        }, (GuiRendererDrawAccessor)draw);
        renderPass.drawIndexed(executeInfo.indexCount(), 1, executeInfo.firstIndex(), executeInfo.baseVertex(), 0);
    }

    public void fabric_onReady() {
        PictureInPictureRendererRegistryImpl.onReady((Minecraft)Minecraft.getInstance(), this.pictureInPictureRenderers);
        this.hasFabricInitialized = true;
    }

    public void endFrame() {
        if (this.itemAtlas != null) {
            this.itemAtlas.endFrame();
        }
    }

    
    private void handler$zpk000$fabric-rendering-v1$postPrepareSpecialElements(CallbackInfo callbackInfo) {
        this.pipRendererPools.values().forEach(PictureInPictureRendererPool::cleanUpUnusedRenderers);
    }

    private PictureInPictureRenderer localvar$zpk000$fabric-rendering-v1$substituteSpecialElementRenderer(PictureInPictureRenderer pictureInPictureRenderer, PictureInPictureRenderState pictureInPictureRenderState) {
        if (pictureInPictureRenderer == null || !this.hasFabricInitialized) {
            return pictureInPictureRenderer;
        }
        PictureInPictureRendererPool pictureInPictureRendererPool = this.pipRendererPools.computeIfAbsent(pictureInPictureRenderer.getRenderStateClass(), clazz -> new PictureInPictureRendererPool());
        return pictureInPictureRendererPool.substitute(pictureInPictureRenderer, pictureInPictureRenderState, Minecraft.getInstance());
    }

    
    private void wrapOperation$zpk000$fabric-rendering-v1$fixNonQuadIndexing(RenderPass renderPass, GpuBuffer gpuBuffer, IndexType indexType, Operation operation, GuiRendererDrawAccessor guiRendererDrawAccessor) {
        RenderPipeline renderPipeline = guiRendererDrawAccessor.fabric$pipeline();
        if (renderPipeline.usePipelineDrawModeForGui() && renderPipeline.getPrimitiveTopology() != PrimitiveTopology.QUADS) {
            RenderSystem.AutoStorageIndexBuffer autoStorageIndexBuffer = RenderSystem.getSequentialBuffer((PrimitiveTopology)renderPipeline.getPrimitiveTopology());
            gpuBuffer = autoStorageIndexBuffer.getBuffer(((StagedVertexBufferDrawAccessor)guiRendererDrawAccessor.fabric$Draw()).fabric$indexCount());
            indexType = autoStorageIndexBuffer.type();
        }
        operation.call(new Object[]{renderPass, gpuBuffer, indexType});
    }

    
    private void handler$zpk000$fabric-rendering-v1$mutableSpecialElementRenderers(GuiRenderState guiRenderState, FeatureRenderDispatcher featureRenderDispatcher, List list, CallbackInfo callbackInfo) {
        this.pictureInPictureRenderers = new IdentityHashMap(this.pictureInPictureRenderers);
    }

    
    private void handler$zpk000$fabric-rendering-v1$prePrepareSpecialElements(CallbackInfo callbackInfo) {
        this.pipRendererPools.values().forEach(PictureInPictureRendererPool::newFrame);
    }

    private int getGuiScaleInvalidatingItemAtlasIfChanged() {
        int n = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.guiScale;
        if (n != this.cachedGuiScale) {
            this.invalidateItemAtlas();
            for (OversizedItemRenderer oversizedItemRenderer : this.oversizedItemRenderers.values()) {
                oversizedItemRenderer.invalidateTexture();
            }
            this.cachedGuiScale = n;
        }
        return n;
    }

    private <T extends PictureInPictureRenderState> void preparePictureInPictureState(T t, int n) {
        PictureInPictureRenderer pictureInPictureRenderer = this.pictureInPictureRenderers.get(t.getClass());
        if ((pictureInPictureRenderer = this.localvar$zpk000$fabric-rendering-v1$substituteSpecialElementRenderer(pictureInPictureRenderer, t)) != null) {
            pictureInPictureRenderer.prepare(t, this.renderState, this.featureRenderDispatcher, n);
        }
    }

    private void clearUnusedOversizedItemRenderers() {
        Iterator<Map.Entry<Object, OversizedItemRenderer>> iterator = this.oversizedItemRenderers.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Object, OversizedItemRenderer> entry = iterator.next();
            OversizedItemRenderer oversizedItemRenderer = entry.getValue();
            if (!oversizedItemRenderer.usedOnThisFrame()) {
                oversizedItemRenderer.close();
                iterator.remove();
                continue;
            }
            oversizedItemRenderer.resetUsedOnThisFrame();
        }
    }

    
    private boolean modifyExpressionValue$zpk000$fabric-rendering-v1$uploadPrimitivesIndividually(boolean bl, RenderPipeline renderPipeline) {
        return bl || renderPipeline.getPrimitiveTopology().connectedPrimitives;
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
            b b2 = new b(false);
            U0 u0 = (U0)_P.H(U0.class);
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

    private GuiItemAtlas prepareItemAtlas(Set<Object> set, int n) {
        if (this.itemAtlas != null && this.itemAtlas.tryPrepareFor(set)) {
            return this.itemAtlas;
        }
        int n2 = GuiItemAtlas.computeTextureSizeFor((int)n, (int)set.size());
        if (this.itemAtlas != null && this.itemAtlas.textureSize() == n2) {
            LOGGER.warn("Too many items ({}) in UI, some will be skipped! (Reached maximum texture size {}x{})", new Object[]{set.size(), n2, n2});
            return this.itemAtlas;
        }
        if (this.itemAtlas != null) {
            this.itemAtlas.close();
        }
        this.itemAtlas = new GuiItemAtlas(this.featureRenderDispatcher, n2, n);
        return this.itemAtlas;
    }

    private void invalidateItemAtlas() {
        if (this.itemAtlas != null) {
            this.itemAtlas.close();
            this.itemAtlas = null;
        }
    }

    private void submitBlitFromItemAtlas(GuiItemRenderState guiItemRenderState, GuiItemAtlas.SlotView slotView) {
        this.renderState.addBlitToCurrentLayer(new BlitRenderState(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA, TextureSetup.singleTexture((GpuTextureView)slotView.textureView(), (GpuSampler)RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST)), (Matrix3x2fc)guiItemRenderState.pose(), guiItemRenderState.x(), guiItemRenderState.y(), guiItemRenderState.x() + 16, guiItemRenderState.y() + 16, slotView.u0(), slotView.u1(), slotView.v0(), slotView.v1(), -1, guiItemRenderState.scissorArea(), null));
    }

    private void enableScissor(ScreenRectangle screenRectangle, RenderPass renderPass) {
        WindowRenderState windowRenderState = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState;
        int n = windowRenderState.guiScale;
        double d = screenRectangle.left() * n;
        double d2 = screenRectangle.top() * n;
        double d3 = Math.min(screenRectangle.right() * n, windowRenderState.width);
        double d4 = Math.min(screenRectangle.bottom() * n, windowRenderState.height);
        renderPass.enableScissor((int)d, windowRenderState.height - (int)d4, Math.max(0, (int)(d3 - d)), Math.max(0, (int)(d4 - d2)));
    }

    private void addElementToMesh(GuiElementRenderState guiElementRenderState) {
        RenderPipeline renderPipeline = guiElementRenderState.pipeline();
        TextureSetup textureSetup = guiElementRenderState.textureSetup();
        ScreenRectangle screenRectangle = guiElementRenderState.scissorArea();
        if (this.previousDraw == null || renderPipeline != this.previousPipeline || this.modifyExpressionValue$zpk000$fabric-rendering-v1$uploadPrimitivesIndividually(this.scissorChanged(screenRectangle, this.previousScissorArea), renderPipeline) || !textureSetup.equals((Object)this.previousTextureSetup)) {
            this.previousPipeline = renderPipeline;
            this.previousTextureSetup = textureSetup;
            this.previousScissorArea = screenRectangle;
            this.previousDraw = this.vertexBuffer.appendDraw(renderPipeline.getVertexFormatBinding(0), renderPipeline.getPrimitiveTopology());
            this.draws.add(new Draw(this.previousDraw, renderPipeline, textureSetup, screenRectangle));
        }
        guiElementRenderState.buildVertices(this.vertexBuffer.getVertexBuilder(Objects.requireNonNull(this.previousDraw)));
    }

    private void executeDrawRange(Supplier<String> supplier, RenderTarget renderTarget, GpuBufferSlice gpuBufferSlice, int n, int n2) {
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(supplier, renderTarget.getColorTextureView(), Optional.empty(), renderTarget.useDepth ? renderTarget.getDepthTextureView() : null, OptionalDouble.empty());){
            RenderSystem.bindDefaultUniforms((RenderPass)renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            for (int i = n; i < n2; ++i) {
                Draw draw = this.draws.get(i);
                this.executeDraw(draw, renderPass);
            }
        }
    }

    private void preparePictureInPicture() {
        this.handler$zpk000$fabric-rendering-v1$prePrepareSpecialElements(null);
        int n = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.guiScale;
        this.renderState.forEachPictureInPicture(pictureInPictureRenderState -> this.preparePictureInPictureState(pictureInPictureRenderState, n));
        this.handler$zpk000$fabric-rendering-v1$postPrepareSpecialElements(null);
    }

    private void addElementsToMeshes(GuiRenderState.TraverseRange traverseRange) {
        this.previousScissorArea = null;
        this.previousPipeline = null;
        this.previousTextureSetup = null;
        this.previousDraw = null;
        this.renderState.forEachElement(this::addElementToMesh, traverseRange);
    }

    private boolean scissorChanged(ScreenRectangle screenRectangle, ScreenRectangle screenRectangle2) {
        if (screenRectangle == screenRectangle2) {
            return false;
        }
        if (screenRectangle != null) {
            return !screenRectangle.equals((Object)screenRectangle2);
        }
        return true;
    }
}
