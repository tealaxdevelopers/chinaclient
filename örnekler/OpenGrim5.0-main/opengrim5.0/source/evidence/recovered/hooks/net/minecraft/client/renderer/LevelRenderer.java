 

















package net.minecraft.client.renderer;

import a.C02;
import a.GE;
import a.Li;
import a.NW;
import b.b;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalRefImpl;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.blaze3d.resource.ResourceDescriptor;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.util.GameRendererStorage;
import net.caffeinemc.mods.sodium.client.util.IgnoringSectionRenderDispatcher;
import net.caffeinemc.mods.sodium.client.util.IgnoringViewArea;
import net.caffeinemc.mods.sodium.client.util.SodiumChunkSection;
import net.caffeinemc.mods.sodium.client.world.LevelRendererExtension;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableMesh;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelTerrainRenderContext;
import net.fabricmc.fabric.api.resource.v1.reloader.ResourceReloaderKeys;
import net.fabricmc.fabric.impl.client.rendering.level.LevelRenderContextImpl;
import net.fabricmc.fabric.impl.resource.FabricResourceReloader;
import net.minecraft.SharedConstants;
import net.minecraft.client.Camera;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.chunk.TranslucencyPointOfView;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.OptionsRenderState;
import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SectionUpdateRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.DryFoliageColorReloadListener;
import net.minecraft.client.resources.FoliageColorReloadListener;
import net.minecraft.client.resources.GrassColorReloadListener;
import net.minecraft.client.resources.SplashManager;
import net.minecraft.client.resources.WaypointStyleManager;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.gizmos.GizmoCollector;
import net.minecraft.gizmos.GizmoPrimitives;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.SimpleGizmoCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class LevelRenderer
implements AutoCloseable,
FabricResourceReloader,
LevelRendererExtension {
    private static final Identifier TRANSPARENCY_POST_CHAIN_ID = Identifier.withDefaultNamespace((String)"transparency");
    private static final Identifier ENTITY_OUTLINE_POST_CHAIN_ID = Identifier.withDefaultNamespace((String)"entity_outline");
    private static final int MINIMUM_TRANSPARENT_SORT_COUNT = 15;
    private static final float CHUNK_VISIBILITY_THRESHOLD = 0.3f;
    private static final Vector4fc SCREEN_SIZE_TARGET_CLEAR_COLOR = new Vector4f(0.0f);
    private static final Vector4fc ENTITY_OUTLINE_CLEAR_COLOR = new Vector4f(0.0f);
    private final GameRenderer gameRenderer;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private final BlockEntityRenderDispatcher blockEntityRenderDispatcher;
    private final RenderBuffers renderBuffers;
    public FeatureRenderDispatcher featureRenderDispatcher;
    public SubmitNodeStorage submitNodeStorage;
    private final ModelManager modelManager;
    private final TextureManager textureManager;
    private final AtlasManager atlasManager;
    private final ShaderManager shaderManager;
    public LevelRenderState levelRenderState;
    private final OptionsRenderState optionsRenderState;
    private SkyRenderer skyRenderer;
    private final CloudRenderer cloudRenderer;
    private final WorldBorderRenderer worldBorderRenderer;
    private final WeatherEffectRenderer weatherEffectRenderer;
    private final SectionOcclusionGraph sectionOcclusionGraph;
    private final ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections;
    private final ObjectArrayList<SectionRenderDispatcher.RenderSection> nearbyVisibleSections;
    private ViewArea viewArea;
    private final RenderTarget entityOutlineTarget;
    private final LevelTargetBundle targets;
    private SectionRenderDispatcher sectionRenderDispatcher;
    private BlockPos lastTranslucentSortBlockPos;
    private int translucencyResortIterationIndex;
    private GpuSampler chunkLayerSampler;
    private final SimpleGizmoCollector renderThreadGizmos;
    private FinalizedGizmos finalizedGizmos;
    private final LevelRenderContextImpl renderContext = new LevelRenderContextImpl();
    private Identifier fabric$id;
    private static final EnumMap STATIC_MAP = new EnumMap(ChunkSectionLayer.class);
    private SodiumWorldRenderer renderer;
    private ChunkRenderMatrices matrices;

    public LevelRenderer(EntityRenderDispatcher entityRenderDispatcher, BlockEntityRenderDispatcher blockEntityRenderDispatcher, ModelManager modelManager, TextureManager textureManager, AtlasManager atlasManager, ShaderManager shaderManager, GameRenderer gameRenderer, int n, int n2) {
        this.submitNodeStorage = new SubmitNodeStorage();
        this.cloudRenderer = new CloudRenderer();
        this.worldBorderRenderer = new WorldBorderRenderer();
        this.weatherEffectRenderer = new WeatherEffectRenderer();
        this.sectionOcclusionGraph = new SectionOcclusionGraph();
        this.visibleSections = new ObjectArrayList(10000);
        this.nearbyVisibleSections = new ObjectArrayList(50);
        this.targets = new LevelTargetBundle();
        this.renderThreadGizmos = new SimpleGizmoCollector();
        this.finalizedGizmos = new FinalizedGizmos(new DrawableGizmoPrimitives(), new DrawableGizmoPrimitives());
        this.gameRenderer = gameRenderer;
        this.entityRenderDispatcher = entityRenderDispatcher;
        this.blockEntityRenderDispatcher = blockEntityRenderDispatcher;
        this.renderBuffers = gameRenderer.renderBuffers();
        this.featureRenderDispatcher = gameRenderer.featureRenderDispatcher();
        this.modelManager = modelManager;
        this.textureManager = textureManager;
        this.atlasManager = atlasManager;
        this.shaderManager = shaderManager;
        this.levelRenderState = gameRenderer.gameRenderState().levelRenderState;
        this.optionsRenderState = gameRenderer.gameRenderState().optionsRenderState;
        this.entityOutlineTarget = new TextureTarget("Entity Outline", n, n2, true, GpuFormat.RGBA8_UNORM);
        this.handler$bff000$sodium$init(entityRenderDispatcher, blockEntityRenderDispatcher, modelManager, textureManager, atlasManager, shaderManager, gameRenderer, n, n2, null);
    }

    @Override
    public void close() {
        this.resetLevelRenderData();
        this.entityOutlineTarget.destroyBuffers();
        if (this.skyRenderer != null) {
            this.skyRenderer.close();
        }
        if (this.chunkLayerSampler != null) {
            this.chunkLayerSampler.close();
        }
        this.worldBorderRenderer.close();
        this.cloudRenderer.close();
        this.weatherEffectRenderer.close();
    }

    public void resize(int n, int n2) {
        this.sectionOcclusionGraph.invalidate();
        this.entityOutlineTarget.resize(n, n2);
    }

    public void render(GraphicsResourceAllocator graphicsResourceAllocator, DeltaTracker deltaTracker, boolean bl, CameraRenderState cameraRenderState, Matrix4fc matrix4fc, GpuBufferSlice gpuBufferSlice, Vector4f vector4f, boolean bl2) {
        CloudStatus cloudStatus;
        b b2 = new b(false);
        C02.b((Matrix4f)new Matrix4f(matrix4fc), (Matrix4f)cameraRenderState.projectionMatrix, (PoseStack)new PoseStack());
        this.handler$zpp000$fabric-rendering-v1$beforeRender(graphicsResourceAllocator, deltaTracker, bl, cameraRenderState, matrix4fc, gpuBufferSlice, vector4f, bl2, null);
        float f = deltaTracker.getGameTimeDeltaPartialTick(false);
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("repositionCamera");
        this.repositionCamera(cameraRenderState);
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.mul(matrix4fc);
        profilerFiller.popPush("submitFeatures");
        this.submitFeatures(this.levelRenderState, (SubmitNodeCollector)this.submitNodeStorage, bl);
        profilerFiller.popPush("prepareFeatures");
        FeatureRenderDispatcher.PreparedFrame preparedFrame = this.featureRenderDispatcher.prepareFrame(this.submitNodeStorage);
        profilerFiller.popPush("setupFrameGraph");
        FrameGraphBuilder frameGraphBuilder = new FrameGraphBuilder();
        this.targets.main = frameGraphBuilder.importExternal("main", (Object)this.gameRenderer.mainRenderTarget());
        int n = this.gameRenderer.mainRenderTarget().width;
        int n2 = this.gameRenderer.mainRenderTarget().height;
        RenderTargetDescriptor renderTargetDescriptor = new RenderTargetDescriptor(n, n2, true, SCREEN_SIZE_TARGET_CLEAR_COLOR, GpuFormat.RGBA8_UNORM);
        PostChain postChain = this.getTransparencyChain();
        if (postChain != null) {
            this.targets.translucent = frameGraphBuilder.createInternal("translucent", (ResourceDescriptor)renderTargetDescriptor);
            this.targets.itemEntity = frameGraphBuilder.createInternal("item_entity", (ResourceDescriptor)renderTargetDescriptor);
            this.targets.particles = frameGraphBuilder.createInternal("particles", (ResourceDescriptor)renderTargetDescriptor);
            this.targets.weather = frameGraphBuilder.createInternal("weather", (ResourceDescriptor)renderTargetDescriptor);
            this.targets.clouds = frameGraphBuilder.createInternal("clouds", (ResourceDescriptor)renderTargetDescriptor);
        }
        this.targets.entityOutline = frameGraphBuilder.importExternal("entity_outline", (Object)this.entityOutlineTarget);
        FramePass framePass = frameGraphBuilder.addPass("clear");
        this.targets.main = framePass.readsAndWrites(this.targets.main);
        framePass.executes(() -> {
            RenderTarget renderTarget = this.gameRenderer.mainRenderTarget();
            RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(renderTarget.getColorTexture(), (Vector4fc)new Vector4f(vector4f.x, vector4f.y, vector4f.z, 0.0f), renderTarget.getDepthTexture(), 0.0);
        });
        if (bl2) {
            this.addSkyPass(frameGraphBuilder, cameraRenderState, gpuBufferSlice);
        }
        Matrix4f matrix4f = this.levelRenderState.cameraRenderState.viewRotationMatrix;
        LevelRenderer levelRenderer = this;
        Operation operation = objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.renderer.LevelRenderer, org.joml.Matrix4fc]");
            return ((LevelRenderer)objectArray[0]).prepareChunkRenders((Matrix4fc)objectArray[1]);
        };
        LocalRefImpl localRefImpl = new LocalRefImpl();
        localRefImpl.init((Object)vector4f);
        vector4f = (Vector4f)localRefImpl.dispose();
        ChunkSectionsToRender chunkSectionsToRender = this.wrapOperation$bff000$sodium$getRenderState$mixinextras$bridge$86(levelRenderer, (Matrix4fc)matrix4f, operation, (LocalRef)localRefImpl);
        this.addMainPass(frameGraphBuilder, preparedFrame, gpuBufferSlice, this.levelRenderState, profilerFiller, chunkSectionsToRender);
        PostChain postChain2 = this.shaderManager.getPostChain(ENTITY_OUTLINE_POST_CHAIN_ID, LevelTargetBundle.OUTLINE_TARGETS);
        if (preparedFrame.hasAnyOutline() && postChain2 != null) {
            postChain2.addToFrame(frameGraphBuilder, n, n2, (PostChain.TargetBundle)this.targets);
        }
        if ((cloudStatus = this.optionsRenderState.cloudStatus) != CloudStatus.OFF && ARGB.alpha((int)this.levelRenderState.cloudColor) > 0) {
            this.addCloudsPass(frameGraphBuilder, cloudStatus, this.levelRenderState.cameraRenderState.pos, this.levelRenderState.gameTime, f, this.levelRenderState.cloudColor, this.levelRenderState.cloudHeight, this.optionsRenderState.cloudRange);
        }
        this.addWeatherPass(frameGraphBuilder, gpuBufferSlice);
        if (postChain != null) {
            postChain.addToFrame(frameGraphBuilder, n, n2, (PostChain.TargetBundle)this.targets);
        }
        this.addAlwaysOnTopPass(frameGraphBuilder, preparedFrame, gpuBufferSlice);
        profilerFiller.popPush("executeFrameGraph");
        frameGraphBuilder.execute(graphicsResourceAllocator, (FrameGraphBuilder.Inspector)new  );
        profilerFiller.pop();
        this.targets.clear();
        matrix4fStack.popMatrix();
        preparedFrame.close();
        profilerFiller.push("compileSections");
        this.compileSections(cameraRenderState);
        profilerFiller.pop();
        if (this.sectionRenderDispatcher != null) {
            this.sectionRenderDispatcher.lock();
            profilerFiller.push("uploadTerrainBuffers");
            try {
                this.sectionRenderDispatcher.uploadTerrainBuffersToGpu();
            }
            finally {
                this.sectionRenderDispatcher.unlock();
            }
            profilerFiller.pop();
        }
        profilerFiller.push("updateSectionOcclusion");
        this.sectionOcclusionGraph.update(cameraRenderState, this.optionsRenderState.fov, this.levelRenderState.chunkLoadingRenderState);
        profilerFiller.pop();
        Runnable runnable = this.levelRenderState.playerCompiledSectionCallback;
        if (runnable != null && this.isSectionCompiledAndVisible(this.levelRenderState.cameraRenderState.blockPos)) {
            runnable.run();
        }
        b b3 = new b(false);
        Li.W(matrix4fc, cameraRenderState, deltaTracker);
        if (b3.a()) {
            return;
        }
    }

    public ViewArea viewArea() {
        return this.viewArea;
    }

    public RenderTarget cloudsTarget() {
        return this.targets.clouds != null ? (RenderTarget)this.targets.clouds.get() : null;
    }

    public void clearVisibleSections() {
        this.visibleSections.clear();
        this.nearbyVisibleSections.clear();
    }

    public EntityRenderDispatcher entityRenderDispatcher() {
        return this.entityRenderDispatcher;
    }

    public CloudRenderer cloudRenderer() {
        return this.cloudRenderer;
    }

    public RenderTarget itemEntityTarget() {
        return this.targets.itemEntity != null ? (RenderTarget)this.targets.itemEntity.get() : null;
    }

    public RenderTarget weatherTarget() {
        return this.targets.weather != null ? (RenderTarget)this.targets.weather.get() : null;
    }

    public RenderTarget entityOutlineTarget() {
        return this.targets.entityOutline != null ? (RenderTarget)this.targets.entityOutline.get() : null;
    }

    public BlockEntityRenderDispatcher blockEntityRenderDispatcher() {
        return this.blockEntityRenderDispatcher;
    }

    public Gizmos.TemporaryCollection collectPerFrameRenderThreadGizmos() {
        return Gizmos.withCollector((GizmoCollector)this.renderThreadGizmos);
    }

    
    private void handler$zpp000$fabric-rendering-v1$afterCollectSubmits(CallbackInfo callbackInfo) {
        ((LevelRenderEvents.CollectSubmits)LevelRenderEvents.COLLECT_SUBMITS.invoker()).collectSubmits((LevelRenderContext)this.renderContext);
    }

    
    private void handler$zpp000$fabric-rendering-v1$beforeCollectGizmos(CallbackInfo callbackInfo) {
        ((LevelRenderEvents.BeforeGizmos)LevelRenderEvents.BEFORE_GIZMOS.invoker()).beforeGizmos((LevelRenderContext)this.renderContext);
    }

    
    private void handler$zob000$fabric-renderer-api-v1$beforeCreateRandom(CallbackInfo callbackInfo, LocalRef localRef) {
        localRef.set((Object)Renderer.get().mutableMesh());
    }

    
    private void handler$zpp000$fabric-rendering-v1$endMainRender(CallbackInfo callbackInfo) {
        ((LevelRenderEvents.EndMain)LevelRenderEvents.END_MAIN.invoker()).endMain((LevelRenderContext)this.renderContext);
    }

    
    private void handler$zpp000$fabric-rendering-v1$beforeRender(GraphicsResourceAllocator graphicsResourceAllocator, DeltaTracker deltaTracker, boolean bl, CameraRenderState cameraRenderState, Matrix4fc matrix4fc, GpuBufferSlice gpuBufferSlice, Vector4f vector4f, boolean bl2, CallbackInfo callbackInfo) {
        this.renderContext.prepare(Minecraft.getInstance().gameRenderer, this, this.levelRenderState, (SubmitNodeCollector)this.submitNodeStorage);
    }

    
    private void handler$bff000$sodium$onTerrainUpdateScheduled(CallbackInfo callbackInfo) {
        this.renderer.scheduleTerrainUpdate();
    }

    
    private void redirect$zob000$fabric-renderer-api-v1$cancelCollectParts(BlockStateModel blockStateModel, RandomSource randomSource, List list) {
    }

    
    private int redirect$bff000$sodium$nullifyBuiltChunkStorage(Options options) {
        return 0;
    }

    
    private void handler$zpp000$fabric-rendering-v1$prepareChunkRenders(CallbackInfoReturnable callbackInfoReturnable) {
        this.renderContext.setSectionsToRender((ChunkSectionsToRender)callbackInfoReturnable.getReturnValue());
    }

    public boolean hasRenderedAllSections() {
        return this.renderer.isTerrainRenderComplete();
    }

    public void doEntityOutline() {
        if (this.levelRenderState.shouldShowEntityOutlines) {
            this.entityOutlineTarget.blitAndBlendToTexture(this.gameRenderer.mainRenderTarget().getColorTextureView(), this.gameRenderer.mainRenderTarget().getDepthTextureView());
        }
    }

    public void endFrame() {
        this.cloudRenderer.endFrame();
        this.handler$bff000$sodium$endFrame(null);
    }

    
    private void wrapOperation$zpp000$fabric-rendering-v1$wrapRenderOpaqueTerrain(ChunkSectionsToRender chunkSectionsToRender, ChunkSectionLayerGroup chunkSectionLayerGroup, GpuSampler gpuSampler, Operation operation) {
        ((LevelRenderEvents.StartMain)LevelRenderEvents.START_MAIN.invoker()).startMain((LevelTerrainRenderContext)this.renderContext);
        operation.call(new Object[]{chunkSectionsToRender, chunkSectionLayerGroup, gpuSampler});
        ((LevelRenderEvents.AfterOpaqueTerrain)LevelRenderEvents.AFTER_OPAQUE_TERRAIN.invoker()).afterOpaqueTerrain((LevelTerrainRenderContext)this.renderContext);
    }

    
    private void handler$zpp000$fabric-rendering-v1$beforeRenderBlockOutline(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, LevelRenderState levelRenderState, CallbackInfo callbackInfo) {
        if (!((LevelRenderEvents.BeforeBlockOutline)LevelRenderEvents.BEFORE_BLOCK_OUTLINE.invoker()).beforeBlockOutline((LevelRenderContext)this.renderContext, this.renderContext.levelState().blockOutlineRenderState)) {
            callbackInfo.cancel();
        }
    }

    private ChunkSectionsToRender wrapOperation$bff000$sodium$getRenderState$mixinextras$bridge$86(LevelRenderer levelRenderer, Matrix4fc matrix4fc, Operation operation, LocalRef localRef) {
        return this.wrapOperation$bff000$sodium$getRenderState(levelRenderer, matrix4fc, operation, (Vector4f)localRef.get());
    }

    
    private void redirect$zob000$fabric-renderer-api-v1$submitBreakingBlockModelProxy(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, List list, int n, RandomSource randomSource, BlockBreakingRenderState blockBreakingRenderState, BlockStateModel blockStateModel, LocalRef localRef) {
        MutableMesh mutableMesh = (MutableMesh)localRef.get();
        mutableMesh.clear();
        blockStateModel.emitQuads(mutableMesh.emitter(), BlockAndTintGetter.EMPTY, blockBreakingRenderState.blockPos(), blockBreakingRenderState.blockState(), randomSource, direction -> false);
        submitNodeCollector.submitBreakingBlockModel(poseStack, list, mutableMesh.immutableCopy(), n);
    }

    
    private void handler$zpp000$fabric-rendering-v1$afterRenderSolidFeatures(CallbackInfo callbackInfo) {
        ((LevelRenderEvents.AfterSolidFeatures)LevelRenderEvents.AFTER_SOLID_FEATURES.invoker()).afterSolidFeatures((LevelRenderContext)this.renderContext);
    }

    
    private void wrapOperation$zpp000$fabric-rendering-v1$wrapRenderTranslucentTerrain(ChunkSectionsToRender chunkSectionsToRender, ChunkSectionLayerGroup chunkSectionLayerGroup, GpuSampler gpuSampler, Operation operation) {
        ((LevelRenderEvents.BeforeTranslucentTerrain)LevelRenderEvents.BEFORE_TRANSLUCENT_TERRAIN.invoker()).beforeTranslucentTerrain((LevelRenderContext)this.renderContext);
        operation.call(new Object[]{chunkSectionsToRender, chunkSectionLayerGroup, gpuSampler});
        ((LevelRenderEvents.AfterTranslucentTerrain)LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.invoker()).afterTranslucentTerrain((LevelRenderContext)this.renderContext);
    }

    
    private void handler$zpp000$fabric-rendering-v1$afterRenderTranslucentFeatures(CallbackInfo callbackInfo) {
        ((LevelRenderEvents.AfterTranslucentFeatures)LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.invoker()).afterTranslucentFeatures((LevelRenderContext)this.renderContext);
    }

    
    private PoseStack modifyExpressionValue$zpp000$fabric-rendering-v1$onCreatePoseStack(PoseStack poseStack) {
        this.renderContext.setPoseStack(poseStack);
        return poseStack;
    }

    private void submitBlockDestroyAnimation(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, LevelRenderState levelRenderState) {
        LocalRefImpl localRefImpl = new LocalRefImpl();
        localRefImpl.init(null);
        if (levelRenderState.blockBreakingRenderStates.isEmpty()) {
            return;
        }
        Vec3 vec3 = levelRenderState.cameraRenderState.pos;
        double d = vec3.x();
        double d2 = vec3.y();
        double d3 = vec3.z();
        ArrayList arrayList = new ArrayList();
        this.handler$zob000$fabric-renderer-api-v1$beforeCreateRandom(null, (LocalRef)localRefImpl);
        RandomSource randomSource = RandomSource.createThreadLocalInstance();
        for (BlockBreakingRenderState blockBreakingRenderState : levelRenderState.blockBreakingRenderStates) {
            if (blockBreakingRenderState.blockState().getRenderShape() != RenderShape.MODEL) continue;
            BlockPos blockPos = blockBreakingRenderState.blockPos();
            poseStack.pushPose();
            poseStack.translate((double)blockPos.getX() - d, (double)blockPos.getY() - d2, (double)blockPos.getZ() - d3);
            poseStack.translate(blockBreakingRenderState.blockState().getOffset(blockPos));
            BlockStateModel blockStateModel = this.modelManager.getBlockStateModelSet().get(blockBreakingRenderState.blockState());
            randomSource.setSeed(blockBreakingRenderState.blockState().getSeed(blockPos));
            List list = arrayList;
            RandomSource randomSource2 = randomSource;
            BlockStateModel blockStateModel2 = blockStateModel;
            this.redirect$zob000$fabric-renderer-api-v1$cancelCollectParts(blockStateModel2, randomSource2, list);
            int n = blockBreakingRenderState.progress();
            list = List.copyOf(arrayList);
            randomSource2 = poseStack;
            blockStateModel2 = submitNodeCollector;
            LocalRefImpl localRefImpl2 = new LocalRefImpl();
            LocalRefImpl localRefImpl3 = new LocalRefImpl();
            LocalRefImpl localRefImpl4 = new LocalRefImpl();
            localRefImpl2.init((Object)randomSource);
            localRefImpl3.init((Object)blockBreakingRenderState);
            localRefImpl4.init((Object)blockStateModel);
            this.redirect$zob000$fabric-renderer-api-v1$submitBreakingBlockModelProxy$mixinextras$bridge$85((SubmitNodeCollector)blockStateModel2, (PoseStack)randomSource2, list, n, (LocalRef)localRefImpl2, (LocalRef)localRefImpl3, (LocalRef)localRefImpl4, (LocalRef)localRefImpl);
            blockStateModel = (BlockStateModel)localRefImpl4.dispose();
            blockBreakingRenderState = (BlockBreakingRenderState)localRefImpl3.dispose();
            randomSource = (RandomSource)localRefImpl2.dispose();
            arrayList.clear();
            poseStack.popPose();
        }
    }

    public boolean isSectionCompiledAndVisible(BlockPos blockPos) {
        return this.renderer.isSectionReady(blockPos.getX() >> 4, blockPos.getY() >> 4, blockPos.getZ() >> 4);
    }

    private void scheduleTranslucentSectionResort(Vec3 vec3) {
        if (this.visibleSections.isEmpty()) {
            return;
        }
        BlockPos blockPos = BlockPos.containing((Position)vec3);
        boolean bl = !blockPos.equals((Object)this.lastTranslucentSortBlockPos);
        TranslucencyPointOfView translucencyPointOfView = new TranslucencyPointOfView();
        for (SectionRenderDispatcher.RenderSection renderSection : this.nearbyVisibleSections) {
            this.scheduleResort(renderSection, translucencyPointOfView, vec3, bl, true);
        }
        this.translucencyResortIterationIndex %= this.visibleSections.size();
        int n = Math.max(this.visibleSections.size() / 8, 15);
        while (n-- > 0) {
            int n2 = this.translucencyResortIterationIndex++ % this.visibleSections.size();
            this.scheduleResort((SectionRenderDispatcher.RenderSection)this.visibleSections.get(n2), translucencyPointOfView, vec3, bl, false);
        }
        this.lastTranslucentSortBlockPos = blockPos;
    }

    
    private void handler$bff000$sodium$replace(ClientLevel clientLevel, Options options, Camera camera, BlockColors blockColors, CallbackInfo callbackInfo) {
        callbackInfo.cancel();
        this.cloudRenderer.markForRebuild();
        LeavesBlock.setCutoutLeaves((boolean)((Boolean)options.cutoutLeaves().get()));
        this.renderer.reload();
        this.sectionRenderDispatcher = new IgnoringSectionRenderDispatcher(Util.backgroundExecutor(), this.renderBuffers, null, arg_0 -> ((SectionOcclusionGraph)this.sectionOcclusionGraph).schedulePropagationFrom(arg_0));
        this.viewArea = new IgnoringViewArea(this.sectionRenderDispatcher);
        this.sectionOcclusionGraph.waitAndReset(this.viewArea);
        this.clearVisibleSections();
    }

    private static  List lambda$prepareChunkRenders$0(int n) {
        return new ArrayList();
    }

    private static  void lambda$prepareChunkRenders$1(int n, GpuBufferSlice[] gpuBufferSliceArray, RenderPass.UniformUploader uniformUploader) {
        uniformUploader.upload("ChunkSection", gpuBufferSliceArray[n]);
    }

    
    private ChunkSectionsToRender wrapOperation$bff000$sodium$getRenderState(LevelRenderer levelRenderer, Matrix4fc matrix4fc, Operation operation, Vector4f vector4f) {
        Matrix4fc matrix4fc2 = ((GameRendererStorage)Minecraft.getInstance().gameRenderer).sodium$getProjectionMatrix();
        this.matrices = new ChunkRenderMatrices(matrix4fc2, matrix4fc);
        Vec3 vec3 = this.levelRenderState.cameraRenderState.pos;
        ChunkSectionsToRender chunkSectionsToRender = (ChunkSectionsToRender)operation.call(new Object[]{levelRenderer, matrix4fc});
        ((SodiumChunkSection)chunkSectionsToRender).sodium$setRendering(this.renderer, this.matrices, vec3.x, vec3.y, vec3.z);
        this.renderer.updateFogColor(vector4f);
        return chunkSectionsToRender;
    }

    
    private void handler$bff000$sodium$endFrame(CallbackInfo callbackInfo) {
        this.renderer.endFrame();
    }

    
    private FilterMode redirect$bff000$sodium$setFilterMode() {
        return SodiumClientMod.options().quality.pixelFilteringMode;
    }

    private void redirect$zob000$fabric-renderer-api-v1$submitBreakingBlockModelProxy$mixinextras$bridge$85(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, List list, int n, LocalRef localRef, LocalRef localRef2, LocalRef localRef3, LocalRef localRef4) {
        this.redirect$zob000$fabric-renderer-api-v1$submitBreakingBlockModelProxy(submitNodeCollector, poseStack, list, n, (RandomSource)localRef.get(), (BlockBreakingRenderState)localRef2.get(), (BlockStateModel)localRef3.get(), localRef4);
    }

    public Identifier fabric$getId() {
        if (this.fabric$id == null) {
            LevelRenderer levelRenderer = this;
            this.fabric$id = levelRenderer instanceof AtlasManager ? ResourceReloaderKeys.Client.ATLAS : (levelRenderer instanceof ModelManager ? ResourceReloaderKeys.Client.MODELS : (levelRenderer instanceof BlockEntityRenderDispatcher ? ResourceReloaderKeys.Client.BLOCK_ENTITY_RENDER_DISPATCHER : (levelRenderer instanceof CloudRenderer ? ResourceReloaderKeys.Client.CLOUD_RENDERER : (levelRenderer instanceof DryFoliageColorReloadListener ? ResourceReloaderKeys.Client.DRY_FOLIAGE_COLOR : (levelRenderer instanceof EquipmentAssetManager ? ResourceReloaderKeys.Client.EQUIPMENT_ASSETS : (levelRenderer instanceof EntityRenderDispatcher ? ResourceReloaderKeys.Client.ENTITY_RENDER_DISPATCHER : (levelRenderer instanceof FontManager ? ResourceReloaderKeys.Client.FONTS : (levelRenderer instanceof FoliageColorReloadListener ? ResourceReloaderKeys.Client.FOLIAGE_COLOR : (levelRenderer instanceof GrassColorReloadListener ? ResourceReloaderKeys.Client.GRASS_COLOR : (levelRenderer instanceof LanguageManager ? ResourceReloaderKeys.Client.LANGUAGES : (levelRenderer instanceof ParticleResources ? ResourceReloaderKeys.Client.PARTICLES : (levelRenderer instanceof ShaderManager ? ResourceReloaderKeys.Client.SHADERS : (levelRenderer instanceof SplashManager ? ResourceReloaderKeys.Client.SPLASH_TEXTS : (levelRenderer instanceof SoundManager ? ResourceReloaderKeys.Client.SOUNDS : (levelRenderer instanceof TextureManager ? ResourceReloaderKeys.Client.TEXTURES : (levelRenderer instanceof WaypointStyleManager ? ResourceReloaderKeys.Client.WAYPOINT_STYLE : Identifier.withDefaultNamespace((String)("private/" + levelRenderer.getClass().getSimpleName().toLowerCase(Locale.ROOT)))))))))))))))))));
        }
        return this.fabric$id;
    }

    public RenderTarget particlesTarget() {
        return this.targets.particles != null ? (RenderTarget)this.targets.particles.get() : null;
    }

    private void addSkyPass(FrameGraphBuilder frameGraphBuilder, CameraRenderState cameraRenderState, GpuBufferSlice gpuBufferSlice) {
        b b2 = new b(true);
        if (Li.k(frameGraphBuilder, this.targets, gpuBufferSlice)) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        FogType fogType = cameraRenderState.fogType;
        if (fogType == FogType.POWDER_SNOW || fogType == FogType.LAVA || cameraRenderState.entityRenderState.doesMobEffectBlockSky) {
            return;
        }
        if (this.levelRenderState.shouldResetSkyRenderer || this.skyRenderer == null) {
            if (this.skyRenderer != null) {
                this.skyRenderer.close();
            }
            this.skyRenderer = new SkyRenderer(this.textureManager, this.atlasManager, this.gameRenderer.mainRenderTarget());
        }
        SkyRenderState skyRenderState = this.levelRenderState.skyRenderState;
        if (skyRenderState.skybox == DimensionType.Skybox.NONE) {
            return;
        }
        FramePass framePass = frameGraphBuilder.addPass("sky");
        this.targets.main = framePass.readsAndWrites(this.targets.main);
        framePass.executes(() -> {
            RenderSystem.setShaderFog((GpuBufferSlice)gpuBufferSlice);
            if (skyRenderState.skybox == DimensionType.Skybox.END) {
                this.skyRenderer.renderEndSky();
                if (skyRenderState.endFlashIntensity > 1.0E-5f) {
                    PoseStack poseStack = new PoseStack();
                    this.skyRenderer.renderEndFlash(poseStack, skyRenderState.endFlashIntensity, skyRenderState.endFlashXAngle, skyRenderState.endFlashYAngle);
                }
                return;
            }
            PoseStack poseStack = new PoseStack();
            this.skyRenderer.renderSkyDisc(skyRenderState.skyColor);
            this.skyRenderer.renderSunriseAndSunset(poseStack, skyRenderState.sunAngle, skyRenderState.sunriseAndSunsetColor);
            this.skyRenderer.renderSunMoonAndStars(poseStack, skyRenderState.sunAngle, skyRenderState.moonAngle, skyRenderState.starAngle, skyRenderState.moonPhase, skyRenderState.rainBrightness, skyRenderState.starBrightness);
            if (skyRenderState.shouldRenderDarkDisc) {
                this.skyRenderer.renderDarkDisc();
            }
        });
    }

    private void submitBlockEntities(PoseStack poseStack, LevelRenderState levelRenderState, SubmitNodeCollector submitNodeCollector) {
        Vec3 vec3 = levelRenderState.cameraRenderState.pos;
        double d = vec3.x();
        double d2 = vec3.y();
        double d3 = vec3.z();
        for (BlockEntityRenderState blockEntityRenderState : levelRenderState.blockEntityRenderStates) {
            BlockPos blockPos = blockEntityRenderState.blockPos;
            poseStack.pushPose();
            poseStack.translate((double)blockPos.getX() - d, (double)blockPos.getY() - d2, (double)blockPos.getZ() - d3);
            this.blockEntityRenderDispatcher.submit(blockEntityRenderState, poseStack, submitNodeCollector, levelRenderState.cameraRenderState);
            poseStack.popPose();
        }
    }

    private PostChain getTransparencyChain() {
        if (!this.gameRenderer.gameRenderState().useShaderTransparency()) {
            return null;
        }
        return this.shaderManager.getPostChain(TRANSPARENCY_POST_CHAIN_ID, LevelTargetBundle.SORTING_TARGETS);
    }

    public ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections() {
        return this.visibleSections;
    }

    private void addCloudsPass(FrameGraphBuilder frameGraphBuilder, CloudStatus cloudStatus, Vec3 vec3, long l, float f, int n, float f2, int n2) {
        FramePass framePass = frameGraphBuilder.addPass("clouds");
        if (this.targets.clouds != null) {
            this.targets.clouds = framePass.readsAndWrites(this.targets.clouds);
        } else {
            this.targets.main = framePass.readsAndWrites(this.targets.main);
        }
        framePass.executes(() -> this.cloudRenderer.render(n, cloudStatus, f2, n2, vec3, l, f));
    }

    public SectionRenderDispatcher sectionRenderDispatcher() {
        return this.sectionRenderDispatcher;
    }

    public WorldBorderRenderer worldBorderRenderer() {
        return this.worldBorderRenderer;
    }

    public ObjectArrayList<SectionRenderDispatcher.RenderSection> nearbyVisibleSections() {
        return this.nearbyVisibleSections;
    }

    private void addMainPass(FrameGraphBuilder frameGraphBuilder, FeatureRenderDispatcher.PreparedFrame preparedFrame, GpuBufferSlice gpuBufferSlice, LevelRenderState levelRenderState, ProfilerFiller profilerFiller, ChunkSectionsToRender chunkSectionsToRender) {
        FramePass framePass = frameGraphBuilder.addPass("main");
        this.targets.main = framePass.readsAndWrites(this.targets.main);
        if (this.targets.translucent != null) {
            this.targets.translucent = framePass.readsAndWrites(this.targets.translucent);
        }
        if (this.targets.itemEntity != null) {
            this.targets.itemEntity = framePass.readsAndWrites(this.targets.itemEntity);
        }
        if (this.targets.weather != null) {
            this.targets.weather = framePass.readsAndWrites(this.targets.weather);
        }
        if (this.targets.particles != null) {
            this.targets.particles = framePass.readsAndWrites(this.targets.particles);
        }
        if (preparedFrame.hasAnyOutline() && this.targets.entityOutline != null) {
            this.targets.entityOutline = framePass.readsAndWrites(this.targets.entityOutline);
        }
        ResourceHandle resourceHandle = this.targets.main;
        ResourceHandle resourceHandle2 = this.targets.translucent;
        ResourceHandle resourceHandle3 = this.targets.itemEntity;
        ResourceHandle resourceHandle4 = this.targets.entityOutline;
        ResourceHandle resourceHandle5 = this.targets.particles;
        framePass.executes(() -> {
            RenderSystem.setShaderFog((GpuBufferSlice)gpuBufferSlice);
            if (levelRenderState.shouldResetChunkLayerSampler || this.chunkLayerSampler == null) {
                if (this.chunkLayerSampler != null) {
                    this.chunkLayerSampler.close();
                }
                int n = this.optionsRenderState.textureFiltering == TextureFilteringMethod.ANISOTROPIC ? this.optionsRenderState.maxAnisotropyValue : 1;
                this.chunkLayerSampler = RenderSystem.getDevice().createSampler(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, this.redirect$bff000$sodium$setFilterMode(), this.redirect$bff000$sodium$setFilterMode(), n, OptionalDouble.empty());
            }
            profilerFiller.push("solidTerrain");
            GpuSampler gpuSampler = this.chunkLayerSampler;
            ChunkSectionLayerGroup chunkSectionLayerGroup = ChunkSectionLayerGroup.OPAQUE;
            ChunkSectionsToRender chunkSectionsToRender2 = chunkSectionsToRender;
            this.wrapOperation$zpp000$fabric-rendering-v1$wrapRenderOpaqueTerrain(chunkSectionsToRender2, chunkSectionLayerGroup, gpuSampler, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.renderer.chunk.ChunkSectionsToRender, net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup, com.mojang.blaze3d.textures.GpuSampler]");
                Object[] objectArray2 = objectArray;
                ((ChunkSectionsToRender)objectArray[0]).renderGroup((ChunkSectionLayerGroup)objectArray2[1], (GpuSampler)objectArray2[2]);
                return null;
            });
            this.gameRenderer.lighting().setupFor(Lighting.Entry.LEVEL);
            if (levelRenderState.shouldShowEntityOutlines && resourceHandle4 != null) {
                RenderTarget renderTarget = (RenderTarget)resourceHandle4.get();
                RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(renderTarget.getColorTexture(), ENTITY_OUTLINE_CLEAR_COLOR, renderTarget.getDepthTexture(), 0.0);
            }
            profilerFiller.popPush("renderSolidFeatures");
            preparedFrame.executeSolid();
            this.handler$zpp000$fabric-rendering-v1$afterRenderSolidFeatures(null);
            profilerFiller.pop();
            if (resourceHandle2 != null) {
                ((RenderTarget)resourceHandle2.get()).copyDepthFrom((RenderTarget)resourceHandle.get());
            }
            if (resourceHandle3 != null) {
                ((RenderTarget)resourceHandle3.get()).copyDepthFrom((RenderTarget)resourceHandle.get());
            }
            if (resourceHandle5 != null) {
                ((RenderTarget)resourceHandle5.get()).copyDepthFrom((RenderTarget)resourceHandle.get());
            }
            profilerFiller.push("renderTranslucentFeatures");
            preparedFrame.executeTranslucent();
            this.handler$zpp000$fabric-rendering-v1$afterRenderTranslucentFeatures(null);
            profilerFiller.pop();
            preparedFrame.executeOutline();
            profilerFiller.push("translucentTerrain");
            gpuSampler = this.chunkLayerSampler;
            chunkSectionLayerGroup = ChunkSectionLayerGroup.TRANSLUCENT;
            chunkSectionsToRender2 = chunkSectionsToRender;
            this.wrapOperation$zpp000$fabric-rendering-v1$wrapRenderTranslucentTerrain(chunkSectionsToRender2, chunkSectionLayerGroup, gpuSampler, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.renderer.chunk.ChunkSectionsToRender, net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup, com.mojang.blaze3d.textures.GpuSampler]");
                Object[] objectArray2 = objectArray;
                ((ChunkSectionsToRender)objectArray[0]).renderGroup((ChunkSectionLayerGroup)objectArray2[1], (GpuSampler)objectArray2[2]);
                return null;
            });
            profilerFiller.pop();
            preparedFrame.executeTranslucentAfterTerrain();
            this.handler$zpp000$fabric-rendering-v1$endMainRender(null);
        });
    }

    private void compileSections(CameraRenderState cameraRenderState) {
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("populateSectionsToCompile");
        BlockPos blockPos = cameraRenderState.blockPos;
        long l = Mth.floor((double)(this.optionsRenderState.chunkSectionFadeInTime * 1000.0));
        for (SectionUpdateRenderState sectionUpdateRenderState : this.levelRenderState.sectionUpdateRenderStates) {
            BlockPos blockPos2 = SectionPos.of((long)sectionUpdateRenderState.sectionNode()).center();
            double d = blockPos2.distSqr((Vec3i)blockPos);
            boolean bl = d < 768.0;
            boolean bl2 = false;
            if (this.optionsRenderState.prioritizeChunkUpdates == PrioritizeChunkUpdates.NEARBY) {
                bl2 = bl || sectionUpdateRenderState.playerChanged();
            } else if (this.optionsRenderState.prioritizeChunkUpdates == PrioritizeChunkUpdates.PLAYER_AFFECTED) {
                bl2 = sectionUpdateRenderState.playerChanged();
            }
            SectionRenderDispatcher.RenderSection renderSection = this.viewArea.getRenderSection(sectionUpdateRenderState.sectionNode());
            if (bl || renderSection.wasPreviouslyEmpty()) {
                renderSection.setFadeDuration(0L);
            } else {
                renderSection.setFadeDuration(l);
            }
            renderSection.setWasPreviouslyEmpty(false);
            if (bl2) {
                profilerFiller.push("compileSectionSynchronously");
                renderSection.compileSync(sectionUpdateRenderState.region());
                profilerFiller.pop();
                continue;
            }
            renderSection.compileAsync(sectionUpdateRenderState.region());
        }
        profilerFiller.popPush("scheduleTranslucentResort");
        this.scheduleTranslucentSectionResort(cameraRenderState.pos);
        profilerFiller.pop();
    }

    private void submitBlockOutline(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, LevelRenderState levelRenderState) {
        BlockOutlineRenderState blockOutlineRenderState = levelRenderState.blockOutlineRenderState;
        if (blockOutlineRenderState == null) {
            return;
        }
        CameraRenderState cameraRenderState = levelRenderState.cameraRenderState;
        CallbackInfo callbackInfo = new CallbackInfo("submitBlockOutline", true);
        this.handler$zpp000$fabric-rendering-v1$beforeRenderBlockOutline(poseStack, submitNodeCollector, levelRenderState, callbackInfo);
        if (callbackInfo.isCancelled()) {
            return;
        }
        Vec3 vec3 = cameraRenderState.pos;
        BlockPos blockPos = blockOutlineRenderState.pos();
        poseStack.pushPose();
        poseStack.translate((double)blockPos.getX() - vec3.x, (double)blockPos.getY() - vec3.y, (double)blockPos.getZ() - vec3.z);
        if (blockOutlineRenderState.highContrast()) {
            this.submitHitOutline(poseStack, submitNodeCollector, RenderTypes.secondaryBlockOutline(), blockOutlineRenderState, -16777216, 7.0f, blockOutlineRenderState.isTranslucent());
        }
        int n = blockOutlineRenderState.highContrast() ? -11010079 : ARGB.black((int)102);
        this.submitHitOutline(poseStack, submitNodeCollector, RenderTypes.lines(), blockOutlineRenderState, n, this.gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth, blockOutlineRenderState.isTranslucent());
        poseStack.popPose();
    }

    private void finalizeGizmoCollection() {
        DrawableGizmoPrimitives drawableGizmoPrimitives = new DrawableGizmoPrimitives();
        DrawableGizmoPrimitives drawableGizmoPrimitives2 = new DrawableGizmoPrimitives();
        long l = Util.getMillis();
        for (SimpleGizmoCollector.GizmoInstance gizmoInstance : this.renderThreadGizmos.drainGizmos()) {
            gizmoInstance.gizmo().emit((GizmoPrimitives)(gizmoInstance.isAlwaysOnTop() ? drawableGizmoPrimitives2 : drawableGizmoPrimitives), gizmoInstance.getAlphaMultiplier(l));
        }
        this.finalizedGizmos = new FinalizedGizmos(drawableGizmoPrimitives, drawableGizmoPrimitives2);
    }

    
    private void handler$bff000$sodium$init(EntityRenderDispatcher entityRenderDispatcher, BlockEntityRenderDispatcher blockEntityRenderDispatcher, ModelManager modelManager, TextureManager textureManager, AtlasManager atlasManager, ShaderManager shaderManager, GameRenderer gameRenderer, int n, int n2, CallbackInfo callbackInfo) {
        this.renderer = new SodiumWorldRenderer(Minecraft.getInstance());
    }

    private void submitFeatures(LevelRenderState levelRenderState, SubmitNodeCollector submitNodeCollector, boolean bl) {
        b b2 = new b(false);
        GE.b.H(levelRenderState, submitNodeCollector);
        b b3 = new b(false);
        NW.m((List)levelRenderState.entityRenderStates);
        PoseStack poseStack = this.modifyExpressionValue$zpp000$fabric-rendering-v1$onCreatePoseStack(new PoseStack());
        this.submitEntities(poseStack, levelRenderState, submitNodeCollector);
        levelRenderState.entityRenderStates.clear();
        this.submitBlockEntities(poseStack, levelRenderState, submitNodeCollector);
        levelRenderState.blockEntityRenderStates.clear();
        this.submitBlockDestroyAnimation(poseStack, submitNodeCollector, levelRenderState);
        levelRenderState.blockBreakingRenderStates.clear();
        levelRenderState.particlesRenderState.submit(submitNodeCollector, levelRenderState.cameraRenderState);
        if (bl) {
            this.submitBlockOutline(poseStack, (SubmitNodeCollector)this.submitNodeStorage, levelRenderState);
        }
        this.handler$zpp000$fabric-rendering-v1$beforeCollectGizmos(null);
        this.finalizeGizmoCollection();
        this.finalizedGizmos.standardPrimitives().submit(submitNodeCollector, levelRenderState.cameraRenderState, false);
        this.finalizedGizmos.alwaysOnTopPrimitives().submit(submitNodeCollector, levelRenderState.cameraRenderState, true);
        if (!levelRenderState.shouldShowEntityOutlines) {
            for (SubmitNodeCollection submitNodeCollection : this.submitNodeStorage.getSubmitsPerOrder().values()) {
                submitNodeCollection.outline.clear();
            }
        }
        this.checkPoseStack(poseStack);
        this.handler$zpp000$fabric-rendering-v1$afterCollectSubmits(null);
    }

    public SectionOcclusionGraph sectionOcclusionGraph() {
        return this.sectionOcclusionGraph;
    }

    private void addAlwaysOnTopPass(FrameGraphBuilder frameGraphBuilder, FeatureRenderDispatcher.PreparedFrame preparedFrame, GpuBufferSlice gpuBufferSlice) {
        if (!preparedFrame.hasAnyAlwaysOnTop()) {
            return;
        }
        FramePass framePass = frameGraphBuilder.addPass("always_on_top");
        this.targets.main = framePass.readsAndWrites(this.targets.main);
        if (this.targets.itemEntity != null) {
            this.targets.itemEntity = framePass.readsAndWrites(this.targets.itemEntity);
        }
        ResourceHandle resourceHandle = this.targets.main;
        framePass.executes(() -> {
            RenderSystem.setShaderFog((GpuBufferSlice)gpuBufferSlice);
            PoseStack poseStack = new PoseStack();
            RenderTarget renderTarget = (RenderTarget)resourceHandle.get();
            RenderSystem.outputColorTextureOverride = renderTarget.getColorTextureView();
            RenderSystem.outputDepthTextureOverride = renderTarget.getDepthTextureView();
            RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(renderTarget.getDepthTexture(), 0.0);
            preparedFrame.executeAlwaysOnTop();
            RenderSystem.outputColorTextureOverride = null;
            RenderSystem.outputDepthTextureOverride = null;
            this.checkPoseStack(poseStack);
        });
    }

    public WeatherEffectRenderer weatherEffectRenderer() {
        return this.weatherEffectRenderer;
    }

    private void submitEntities(PoseStack poseStack, LevelRenderState levelRenderState, SubmitNodeCollector submitNodeCollector) {
        Vec3 vec3 = levelRenderState.cameraRenderState.pos;
        double d = vec3.x();
        double d2 = vec3.y();
        double d3 = vec3.z();
        for (EntityRenderState entityRenderState : levelRenderState.entityRenderStates) {
            this.entityRenderDispatcher.submit(entityRenderState, levelRenderState.cameraRenderState, entityRenderState.x - d, entityRenderState.y - d2, entityRenderState.z - d3, poseStack, submitNodeCollector);
        }
    }

    public SkyRenderer skyRenderer() {
        return this.skyRenderer;
    }

    private void addWeatherPass(FrameGraphBuilder frameGraphBuilder, GpuBufferSlice gpuBufferSlice) {
        int n = this.optionsRenderState.renderDistance * 16;
        FramePass framePass = frameGraphBuilder.addPass("weather");
        if (this.targets.weather != null) {
            this.targets.weather = framePass.readsAndWrites(this.targets.weather);
        } else {
            this.targets.main = framePass.readsAndWrites(this.targets.main);
        }
        framePass.executes(() -> {
            RenderSystem.setShaderFog((GpuBufferSlice)gpuBufferSlice);
            CameraRenderState cameraRenderState = this.levelRenderState.cameraRenderState;
            this.weatherEffectRenderer.render(cameraRenderState.pos, this.levelRenderState.weatherRenderState);
            this.worldBorderRenderer.render(this.levelRenderState.worldBorderRenderState, cameraRenderState.pos, (double)n, (double)this.levelRenderState.cameraRenderState.depthFar);
        });
    }

    private void checkPoseStack(PoseStack poseStack) {
        if (!poseStack.isEmpty()) {
            throw new IllegalStateException("Pose stack not empty");
        }
    }

    private void repositionCamera(CameraRenderState cameraRenderState) {
        Vec3 vec3 = cameraRenderState.pos;
        SectionPos sectionPos = SectionPos.of((Position)vec3);
        if (this.viewArea.repositionCamera(sectionPos)) {
            this.worldBorderRenderer.invalidate();
        }
        this.sectionRenderDispatcher.setCameraPosition(vec3);
    }

    public RenderTarget translucentTarget() {
        return this.targets.translucent != null ? (RenderTarget)this.targets.translucent.get() : null;
    }

    private void scheduleResort(SectionRenderDispatcher.RenderSection renderSection, TranslucencyPointOfView translucencyPointOfView, Vec3 vec3, boolean bl, boolean bl2) {
        boolean bl3;
        translucencyPointOfView.set(vec3, renderSection.getSectionNode());
        boolean bl4 = renderSection.getSectionMesh().isDifferentPointOfView(translucencyPointOfView);
        boolean bl5 = bl3 = bl && (translucencyPointOfView.isAxisAligned() || bl2);
        if ((bl3 || bl4) && !renderSection.transparencyResortingScheduled() && renderSection.hasTranslucentGeometry()) {
            renderSection.resortTransparency();
        }
    }

    private void submitHitOutline(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, RenderType renderType, BlockOutlineRenderState blockOutlineRenderState, int n, float f, boolean bl) {
        if (SharedConstants.DEBUG_SHAPES) {
            submitNodeCollector.submitShapeOutline(poseStack, blockOutlineRenderState.shape(), renderType, -1, f, bl);
            if (blockOutlineRenderState.collisionShape() != null) {
                submitNodeCollector.submitShapeOutline(poseStack, blockOutlineRenderState.collisionShape(), renderType, ARGB.colorFromFloat((float)0.4f, (float)0.0f, (float)0.0f, (float)0.0f), f, bl);
            }
            if (blockOutlineRenderState.occlusionShape() != null) {
                submitNodeCollector.submitShapeOutline(poseStack, blockOutlineRenderState.occlusionShape(), renderType, ARGB.colorFromFloat((float)0.4f, (float)0.0f, (float)1.0f, (float)0.0f), f, bl);
            }
            if (blockOutlineRenderState.interactionShape() != null) {
                submitNodeCollector.submitShapeOutline(poseStack, blockOutlineRenderState.interactionShape(), renderType, ARGB.colorFromFloat((float)0.4f, (float)0.0f, (float)0.0f, (float)1.0f), f, bl);
            }
        } else {
            submitNodeCollector.submitShapeOutline(poseStack, blockOutlineRenderState.shape(), renderType, n, f, bl);
        }
    }

    public void invalidateCompiledGeometry(ClientLevel clientLevel, Options options, Camera camera, BlockColors blockColors) {
        CallbackInfo callbackInfo = new CallbackInfo("invalidateCompiledGeometry", true);
        this.handler$bff000$sodium$replace(clientLevel, options, camera, blockColors, callbackInfo);
        if (callbackInfo.isCancelled()) {
            return;
        }
        SectionCompiler sectionCompiler = new SectionCompiler(((Boolean)options.ambientOcclusion().get()).booleanValue(), ((Boolean)options.cutoutLeaves().get()).booleanValue(), this.modelManager.getBlockStateModelSet(), this.modelManager.getFluidStateModelSet(), blockColors);
        if (this.sectionRenderDispatcher == null) {
            this.sectionRenderDispatcher = new SectionRenderDispatcher(Util.backgroundExecutor(), this.renderBuffers, sectionCompiler, arg_0 -> ((SectionOcclusionGraph)this.sectionOcclusionGraph).schedulePropagationFrom(arg_0));
        } else {
            this.sectionRenderDispatcher.setCompiler(sectionCompiler);
        }
        this.cloudRenderer().markForRebuild();
        LeavesBlock.setCutoutLeaves((boolean)((Boolean)options.cutoutLeaves().get()));
        if (this.viewArea != null) {
            this.viewArea.releaseAllBuffers();
        }
        this.sectionRenderDispatcher.clearCompileQueue();
        Options options2 = options;
        this.viewArea = new ViewArea(this.sectionRenderDispatcher, clientLevel.getMinY(), clientLevel.getMaxY(), clientLevel.getMinSectionY(), clientLevel.getMaxSectionY(), this.redirect$bff000$sodium$nullifyBuiltChunkStorage(options2), this.sectionOcclusionGraph);
        this.sectionOcclusionGraph().waitAndReset(this.viewArea);
        this.clearVisibleSections();
        SectionPos sectionPos = SectionPos.of((Position)camera.position());
        this.viewArea.repositionCamera(sectionPos);
    }

    public LongCollection expectedChunks() {
        return this.sectionOcclusionGraph.expectedChunks();
    }

    public void addMainThreadGizmos(List<SimpleGizmoCollector.GizmoInstance> list) {
        this.renderThreadGizmos.addTemporaryGizmos(list);
    }

    public void resetLevelRenderData() {
        if (this.viewArea != null) {
            this.viewArea.releaseAllBuffers();
            this.viewArea = null;
        }
        if (this.sectionRenderDispatcher != null) {
            this.sectionRenderDispatcher.dispose();
        }
        this.sectionRenderDispatcher = null;
        this.sectionOcclusionGraph.waitAndReset(null);
        this.clearVisibleSections();
        this.handler$bff000$sodium$onTerrainUpdateScheduled(null);
    }

    public SodiumWorldRenderer sodium$getWorldRenderer() {
        return this.renderer;
    }

    public ChunkRenderMatrices sodium$getMatrices() {
        return this.matrices;
    }

    public ChunkSectionsToRender prepareChunkRenders(Matrix4fc matrix4fc) {
        GpuTextureView gpuTextureView = Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getTextureView();
        ChunkSectionsToRender chunkSectionsToRender = new ChunkSectionsToRender(gpuTextureView, STATIC_MAP, -1, new GpuBufferSlice[0]);
        this.handler$zpp000$fabric-rendering-v1$prepareChunkRenders(new CallbackInfoReturnable("prepareChunkRenders", false, (Object)chunkSectionsToRender));
        return chunkSectionsToRender;
    }

    public void sodium$setMatrices(ChunkRenderMatrices chunkRenderMatrices) {
        this.matrices = chunkRenderMatrices;
    }
}
