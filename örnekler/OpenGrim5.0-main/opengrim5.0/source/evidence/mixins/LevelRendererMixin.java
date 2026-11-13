 

















package grim.mixins;

import a.C02;
import a.GE;
import a.NW;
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
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.PoseStack;
import grim.mixin.Mixin;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.util.GameRendererStorage;
import net.caffeinemc.mods.sodium.client.util.IgnoringSectionRenderDispatcher;
import net.caffeinemc.mods.sodium.client.util.IgnoringViewArea;
import net.caffeinemc.mods.sodium.client.util.SodiumChunkSection;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableMesh;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelTerrainRenderContext;
import net.minecraft.client.Camera;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.SectionPos;
import net.minecraft.gizmos.SimpleGizmoCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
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

@Mixin(target = "net.minecraft.client.renderer.LevelRenderer")
public abstract class LevelRendererMixin {
    
    private Identifier fabric$id;

    
    
    
    private void onAfterCollectSubmits(CallbackInfo callbackInfo) {
        ((LevelRenderEvents.CollectSubmits)LevelRenderEvents.COLLECT_SUBMITS.invoker()).collectSubmits((LevelRenderContext)this.renderContext);
    }

    
    
    private void onBeforeCollectGizmos(CallbackInfo callbackInfo) {
        ((LevelRenderEvents.BeforeGizmos)LevelRenderEvents.BEFORE_GIZMOS.invoker()).beforeGizmos((LevelRenderContext)this.renderContext);
    }

    
    
    private void onBeforeCreateRandom(CallbackInfo callbackInfo, LocalRef localRef) {
        localRef.set((Object)Renderer.get().mutableMesh());
    }

    
    
    private void onEndMainRender(CallbackInfo callbackInfo) {
        ((LevelRenderEvents.EndMain)LevelRenderEvents.END_MAIN.invoker()).endMain((LevelRenderContext)this.renderContext);
    }

    
    
    private void onBeforeRender(GraphicsResourceAllocator graphicsResourceAllocator, DeltaTracker deltaTracker, boolean bl, CameraRenderState cameraRenderState, Matrix4fc matrix4fc, GpuBufferSlice gpuBufferSlice, Vector4f vector4f, boolean bl2, CallbackInfo callbackInfo) {
        this.renderContext.prepare(Minecraft.getInstance().gameRenderer, this, this.levelRenderState, (SubmitNodeCollector)this.submitNodeStorage);
    }

    
    
    private void onTerrainUpdateScheduled(CallbackInfo callbackInfo) {
        this.renderer.scheduleTerrainUpdate();
    }

    
    
    private void redirectCancelCollectParts(BlockStateModel blockStateModel, RandomSource randomSource, List list) {
    }

    
    
    private int redirectNullifyBuiltChunkStorage(Options options) {
        return 0;
    }

    
    
    private void onPrepareChunkRenders(CallbackInfoReturnable callbackInfoReturnable) {
        this.renderContext.setSectionsToRender((ChunkSectionsToRender)callbackInfoReturnable.getReturnValue());
    }

    
    
    private void wrapRenderOpaqueTerrain(ChunkSectionsToRender chunkSectionsToRender, ChunkSectionLayerGroup chunkSectionLayerGroup, GpuSampler gpuSampler, Operation operation) {
        ((LevelRenderEvents.StartMain)LevelRenderEvents.START_MAIN.invoker()).startMain((LevelTerrainRenderContext)this.renderContext);
        operation.call(new Object[]{chunkSectionsToRender, chunkSectionLayerGroup, gpuSampler});
        ((LevelRenderEvents.AfterOpaqueTerrain)LevelRenderEvents.AFTER_OPAQUE_TERRAIN.invoker()).afterOpaqueTerrain((LevelTerrainRenderContext)this.renderContext);
    }

    
    
    private void onBeforeRenderBlockOutline(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, LevelRenderState levelRenderState, CallbackInfo callbackInfo) {
        if (!((LevelRenderEvents.BeforeBlockOutline)LevelRenderEvents.BEFORE_BLOCK_OUTLINE.invoker()).beforeBlockOutline((LevelRenderContext)this.renderContext, this.renderContext.levelState().blockOutlineRenderState)) {
            callbackInfo.cancel();
        }
    }

    
    
    private void redirectSubmitBreakingBlockModelProxy(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, List list, int n, RandomSource randomSource, BlockBreakingRenderState blockBreakingRenderState, BlockStateModel blockStateModel, LocalRef localRef) {
        MutableMesh mutableMesh = (MutableMesh)localRef.get();
        mutableMesh.clear();
        blockStateModel.emitQuads(mutableMesh.emitter(), BlockAndTintGetter.EMPTY, blockBreakingRenderState.blockPos(), blockBreakingRenderState.blockState(), randomSource, direction -> false);
        submitNodeCollector.submitBreakingBlockModel(poseStack, list, mutableMesh.immutableCopy(), n);
    }

    
    
    private void onAfterRenderSolidFeatures(CallbackInfo callbackInfo) {
        ((LevelRenderEvents.AfterSolidFeatures)LevelRenderEvents.AFTER_SOLID_FEATURES.invoker()).afterSolidFeatures((LevelRenderContext)this.renderContext);
    }

    
    
    private void wrapRenderTranslucentTerrain(ChunkSectionsToRender chunkSectionsToRender, ChunkSectionLayerGroup chunkSectionLayerGroup, GpuSampler gpuSampler, Operation operation) {
        ((LevelRenderEvents.BeforeTranslucentTerrain)LevelRenderEvents.BEFORE_TRANSLUCENT_TERRAIN.invoker()).beforeTranslucentTerrain((LevelRenderContext)this.renderContext);
        operation.call(new Object[]{chunkSectionsToRender, chunkSectionLayerGroup, gpuSampler});
        ((LevelRenderEvents.AfterTranslucentTerrain)LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.invoker()).afterTranslucentTerrain((LevelRenderContext)this.renderContext);
    }

    
    
    private void onAfterRenderTranslucentFeatures(CallbackInfo callbackInfo) {
        ((LevelRenderEvents.AfterTranslucentFeatures)LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.invoker()).afterTranslucentFeatures((LevelRenderContext)this.renderContext);
    }

    
    
    private PoseStack modifyOnCreatePoseStack(PoseStack poseStack) {
        this.renderContext.setPoseStack(poseStack);
        return poseStack;
    }

    
    
    private void onReplace(ClientLevel clientLevel, Options options, Camera camera, BlockColors blockColors, CallbackInfo callbackInfo) {
        callbackInfo.cancel();
        this.cloudRenderer.markForRebuild();
        LeavesBlock.setCutoutLeaves((boolean)((Boolean)options.cutoutLeaves().get()));
        this.renderer.reload();
        this.sectionRenderDispatcher = new IgnoringSectionRenderDispatcher(Util.backgroundExecutor(), this.renderBuffers, null, arg_0 -> ((SectionOcclusionGraph)this.sectionOcclusionGraph).schedulePropagationFrom(arg_0));
        this.viewArea = new IgnoringViewArea(this.sectionRenderDispatcher);
        this.sectionOcclusionGraph.waitAndReset(this.viewArea);
        this.clearVisibleSections();
    }

    
    
    private ChunkSectionsToRender wrapGetRenderState(LevelRenderer levelRenderer, Matrix4fc matrix4fc, Operation operation, Vector4f vector4f) {
        Matrix4fc matrix4fc2 = ((GameRendererStorage)Minecraft.getInstance().gameRenderer).sodium$getProjectionMatrix();
        this.matrices = new ChunkRenderMatrices(matrix4fc2, matrix4fc);
        Vec3 vec3 = this.levelRenderState.cameraRenderState.pos;
        ChunkSectionsToRender chunkSectionsToRender = (ChunkSectionsToRender)operation.call(new Object[]{levelRenderer, matrix4fc});
        ((SodiumChunkSection)chunkSectionsToRender).sodium$setRendering(this.renderer, this.matrices, vec3.x, vec3.y, vec3.z);
        this.renderer.updateFogColor(vector4f);
        return chunkSectionsToRender;
    }

    
    
    private void onEndFrame(CallbackInfo callbackInfo) {
        this.renderer.endFrame();
    }

    
    
    private FilterMode redirectSetFilterMode() {
        return SodiumClientMod.options().quality.pixelFilteringMode;
    }

    
    
    private void onInit(EntityRenderDispatcher entityRenderDispatcher, BlockEntityRenderDispatcher blockEntityRenderDispatcher, ModelManager modelManager, TextureManager textureManager, AtlasManager atlasManager, ShaderManager shaderManager, GameRenderer gameRenderer, int n, int n2, CallbackInfo callbackInfo) {
        this.renderer = new SodiumWorldRenderer(Minecraft.getInstance());
    }

    
    
    private ChunkSectionsToRender bridge86(LevelRenderer levelRenderer, Matrix4fc matrix4fc, Operation operation, LocalRef localRef) {
        return this.wrapGetRenderState(levelRenderer, matrix4fc, operation, (Vector4f)localRef.get());
    }

    
    private void bridge85(SubmitNodeCollector submitNodeCollector, PoseStack poseStack, List list, int n, LocalRef localRef, LocalRef localRef2, LocalRef localRef3, LocalRef localRef4) {
        this.redirectSubmitBreakingBlockModelProxy(submitNodeCollector, poseStack, list, n, (RandomSource)localRef.get(), (BlockBreakingRenderState)localRef2.get(), (BlockStateModel)localRef3.get(), localRef4);
    }

    
    
    private void recovered$init(EntityRenderDispatcher entityRenderDispatcher, BlockEntityRenderDispatcher blockEntityRenderDispatcher, ModelManager modelManager, TextureManager textureManager, AtlasManager atlasManager, ShaderManager shaderManager, GameRenderer gameRenderer, int n, int n2) {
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
        this.onInit(entityRenderDispatcher, blockEntityRenderDispatcher, modelManager, textureManager, atlasManager, shaderManager, gameRenderer, n, n2, null);
    }

    
    public void render(GraphicsResourceAllocator graphicsResourceAllocator, DeltaTracker deltaTracker, boolean bl, CameraRenderState cameraRenderState, Matrix4fc matrix4fc, GpuBufferSlice gpuBufferSlice, Vector4f vector4f, boolean bl2) {
        CloudStatus cloudStatus;
        CancellableEvent event = new CancellableEvent(false);
        C02.b((Matrix4f)new Matrix4f(matrix4fc), (Matrix4f)cameraRenderState.projectionMatrix, (PoseStack)new PoseStack());
        this.onBeforeRender(graphicsResourceAllocator, deltaTracker, bl, cameraRenderState, matrix4fc, gpuBufferSlice, vector4f, bl2, null);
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
        ChunkSectionsToRender chunkSectionsToRender = this.bridge86(levelRenderer, (Matrix4fc)matrix4f, operation, (LocalRef)localRefImpl);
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
        frameGraphBuilder.execute(graphicsResourceAllocator, (FrameGraphBuilder.Inspector)null  );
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
        CancellableEvent event2 = new CancellableEvent(false);
        HookBridge.W(matrix4fc, cameraRenderState, deltaTracker);
        if (event2.isCancelled()) {
            return;
        }
    }

    
    public void endFrame() {
        this.cloudRenderer.endFrame();
        this.onEndFrame(null);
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
        this.onBeforeCreateRandom(null, (LocalRef)localRefImpl);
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
            this.redirectCancelCollectParts(blockStateModel2, randomSource2, list);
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
            this.bridge85((SubmitNodeCollector)blockStateModel2, (PoseStack)randomSource2, list, n, (LocalRef)localRefImpl2, (LocalRef)localRefImpl3, (LocalRef)localRefImpl4, (LocalRef)localRefImpl);
            blockStateModel = (BlockStateModel)localRefImpl4.dispose();
            blockBreakingRenderState = (BlockBreakingRenderState)localRefImpl3.dispose();
            randomSource = (RandomSource)localRefImpl2.dispose();
            arrayList.clear();
            poseStack.popPose();
        }
    }

    
    private void addSkyPass(FrameGraphBuilder frameGraphBuilder, CameraRenderState cameraRenderState, GpuBufferSlice gpuBufferSlice) {
        CancellableEvent event = new CancellableEvent(true);
        if (HookBridge.k(frameGraphBuilder, this.targets, gpuBufferSlice)) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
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
                this.chunkLayerSampler = RenderSystem.getDevice().createSampler(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, this.redirectSetFilterMode(), this.redirectSetFilterMode(), n, OptionalDouble.empty());
            }
            profilerFiller.push("solidTerrain");
            GpuSampler gpuSampler = this.chunkLayerSampler;
            ChunkSectionLayerGroup chunkSectionLayerGroup = ChunkSectionLayerGroup.OPAQUE;
            ChunkSectionsToRender chunkSectionsToRender2 = chunkSectionsToRender;
            this.wrapRenderOpaqueTerrain(chunkSectionsToRender2, chunkSectionLayerGroup, gpuSampler, objectArray -> {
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
            this.onAfterRenderSolidFeatures(null);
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
            this.onAfterRenderTranslucentFeatures(null);
            profilerFiller.pop();
            preparedFrame.executeOutline();
            profilerFiller.push("translucentTerrain");
            gpuSampler = this.chunkLayerSampler;
            chunkSectionLayerGroup = ChunkSectionLayerGroup.TRANSLUCENT;
            chunkSectionsToRender2 = chunkSectionsToRender;
            this.wrapRenderTranslucentTerrain(chunkSectionsToRender2, chunkSectionLayerGroup, gpuSampler, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.renderer.chunk.ChunkSectionsToRender, net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup, com.mojang.blaze3d.textures.GpuSampler]");
                Object[] objectArray2 = objectArray;
                ((ChunkSectionsToRender)objectArray[0]).renderGroup((ChunkSectionLayerGroup)objectArray2[1], (GpuSampler)objectArray2[2]);
                return null;
            });
            profilerFiller.pop();
            preparedFrame.executeTranslucentAfterTerrain();
            this.onEndMainRender(null);
        });
    }

    
    private void submitBlockOutline(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, LevelRenderState levelRenderState) {
        BlockOutlineRenderState blockOutlineRenderState = levelRenderState.blockOutlineRenderState;
        if (blockOutlineRenderState == null) {
            return;
        }
        CameraRenderState cameraRenderState = levelRenderState.cameraRenderState;
        CallbackInfo callbackInfo = new CallbackInfo("submitBlockOutline", true);
        this.onBeforeRenderBlockOutline(poseStack, submitNodeCollector, levelRenderState, callbackInfo);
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

    
    private void submitFeatures(LevelRenderState levelRenderState, SubmitNodeCollector submitNodeCollector, boolean bl) {
        CancellableEvent event = new CancellableEvent(false);
        GE.b.H(levelRenderState, submitNodeCollector);
        CancellableEvent event2 = new CancellableEvent(false);
        NW.m((List)levelRenderState.entityRenderStates);
        PoseStack poseStack = this.modifyOnCreatePoseStack(new PoseStack());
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
        this.onBeforeCollectGizmos(null);
        this.finalizeGizmoCollection();
        this.finalizedGizmos.standardPrimitives().submit(submitNodeCollector, levelRenderState.cameraRenderState, false);
        this.finalizedGizmos.alwaysOnTopPrimitives().submit(submitNodeCollector, levelRenderState.cameraRenderState, true);
        if (!levelRenderState.shouldShowEntityOutlines) {
            for (SubmitNodeCollection submitNodeCollection : this.submitNodeStorage.getSubmitsPerOrder().values()) {
                submitNodeCollection.outline.clear();
            }
        }
        this.checkPoseStack(poseStack);
        this.onAfterCollectSubmits(null);
    }

    
    public void invalidateCompiledGeometry(ClientLevel clientLevel, Options options, Camera camera, BlockColors blockColors) {
        CallbackInfo callbackInfo = new CallbackInfo("invalidateCompiledGeometry", true);
        this.onReplace(clientLevel, options, camera, blockColors, callbackInfo);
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
        this.viewArea = new ViewArea(this.sectionRenderDispatcher, clientLevel.getMinY(), clientLevel.getMaxY(), clientLevel.getMinSectionY(), clientLevel.getMaxSectionY(), this.redirectNullifyBuiltChunkStorage(options2), this.sectionOcclusionGraph);
        this.sectionOcclusionGraph().waitAndReset(this.viewArea);
        this.clearVisibleSections();
        SectionPos sectionPos = SectionPos.of((Position)camera.position());
        this.viewArea.repositionCamera(sectionPos);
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
        this.onTerrainUpdateScheduled(null);
    }

    
    public ChunkSectionsToRender prepareChunkRenders(Matrix4fc matrix4fc) {
        GpuTextureView gpuTextureView = Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getTextureView();
        ChunkSectionsToRender chunkSectionsToRender = new ChunkSectionsToRender(gpuTextureView, STATIC_MAP, -1, new GpuBufferSlice[0]);
        this.onPrepareChunkRenders(new CallbackInfoReturnable("prepareChunkRenders", false, (Object)chunkSectionsToRender));
        return chunkSectionsToRender;
    }

}
