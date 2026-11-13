 

















package grim.mixins;

import a.Dr;
import a.ER;
import a.Jn;
import a.Ki;
import a.Y_;
import a.cB;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.MainTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.MessageBox;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import grim.mixin.Mixin;
import grim.modules.player.CustomFOV;
import grim.modules.visuals.AspectRatio;
import java.nio.IntBuffer;
import java.util.List;
import net.caffeinemc.mods.sodium.client.compatibility.workarounds.Workarounds;
import net.caffeinemc.mods.sodium.client.gui.console.ConsoleHooks;
import net.fabricmc.fabric.impl.client.rendering.GuiRendererExtensions;
import net.fabricmc.fabric.impl.client.rendering.LevelRendererExtensions;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.pip.GuiBannerResultRenderer;
import net.minecraft.client.gui.render.pip.GuiBookModelRenderer;
import net.minecraft.client.gui.render.pip.GuiEntityRenderer;
import net.minecraft.client.gui.render.pip.GuiProfilerChartRenderer;
import net.minecraft.client.gui.render.pip.GuiSkinRenderer;
import net.minecraft.client.main.SilentInitException;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.OptionsRenderState;
import net.minecraft.client.renderer.state.WindowRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.util.CommonLinks;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4fc;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.MemoryStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(target = "net.minecraft.client.renderer.GameRenderer")
public abstract class GameRendererMixin {
    
    private final boolean sodium$redirectWindowMinimizedState = Workarounds.isWorkaroundEnabled((Workarounds.Reference)Workarounds.Reference.INTEL_FRAMEBUFFER_BLIT_CRASH_WHEN_UNFOCUSED);

    
    
    
    private void onGuiRendererReady(Minecraft minecraft, ItemInHandRenderer itemInHandRenderer, ModelManager modelManager, CallbackInfo callbackInfo) {
        GuiRendererExtensions guiRendererExtensions = this.guiRenderer;
        guiRendererExtensions.fabric_onReady();
    }

    
    
    private void onBeforeExtract(DeltaTracker deltaTracker, boolean bl, CallbackInfo callbackInfo) {
        ((LevelRendererExtensions)this.minecraft.levelExtractor).fabric_prepareLevelExtractionContext(deltaTracker);
    }

    
    
    private boolean redirectWindowMinimized(Window window) {
        if (!this.sodium$redirectWindowMinimizedState) {
            return window.isMinimized();
        }
        try (MemoryStack memoryStack = MemoryStack.stackPush();){
            IntBuffer intBuffer = memoryStack.callocInt(1);
            IntBuffer intBuffer2 = memoryStack.callocInt(1);
            GLFW.glfwGetFramebufferSize((long)window.handle(), (IntBuffer)intBuffer, (IntBuffer)intBuffer2);
            boolean bl = intBuffer.get(0) == 0 || intBuffer2.get(0) == 0;
            return bl;
        }
    }

    
    
    private void onRender(DeltaTracker deltaTracker, boolean bl, CallbackInfo callbackInfo) {
        if (Minecraft.getInstance().gui.overlay() != null && !HAS_RENDERED_OVERLAY_ONCE) {
            return;
        }
        Profiler.get().push("sodium_console_overlay");
        int n = (int)this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
        int n2 = (int)this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
        GuiGraphicsExtractor guiGraphicsExtractor = new GuiGraphicsExtractor(this.minecraft, this.gameRenderState.guiRenderState, n, n2);
        ConsoleHooks.render((GuiGraphicsExtractor)guiGraphicsExtractor, (double)GLFW.glfwGetTime());
        Profiler.get().pop();
        HAS_RENDERED_OVERLAY_ONCE = true;
    }

    
    
    private GpuBufferSlice wrapSetProjection(ProjectionMatrixBuffer projectionMatrixBuffer, Matrix4f matrix4f, Operation operation) {
        this.projection.set((Matrix4fc)matrix4f);
        return (GpuBufferSlice)operation.call(new Object[]{projectionMatrixBuffer, matrix4f});
    }

    
    
    private void recovered$init(Minecraft minecraft, ItemInHandRenderer itemInHandRenderer, ModelManager modelManager) {
        this.gameRenderState = new GameRenderState();
        this.random = RandomSource.create();
        this.lightmap = new Lightmap();
        this.uiLightmap = new UiLightmap();
        this.overlayTexture = new OverlayTexture();
        this.panorama = new Panorama();
        this.resourcePool = new CrossFrameResourcePool(3);
        this.fogRenderer = new FogRenderer();
        this.handAndScreenSubmitNodeStorage = new SubmitNodeStorage();
        this.mainCamera = new Camera();
        this.hudProjection = new Projection();
        this.lighting = new Lighting();
        this.globalSettingsUniform = new GlobalSettingsUniform();
        this.levelProjectionMatrixBuffer = new ProjectionMatrixBuffer("level");
        this.hud3dProjectionMatrixBuffer = new ProjectionMatrixBuffer("3d hud");
        this.minecraft = minecraft;
        this.itemInHandRenderer = itemInHandRenderer;
        this.lightmapRenderStateExtractor = new LightmapRenderStateExtractor(this, minecraft);
        try {
            int n = Runtime.getRuntime().availableProcessors();
            this.renderBuffers = new RenderBuffers(n);
        }
        catch (OutOfMemoryError outOfMemoryError) {
            MessageBox.error((String)("Oh no! The game was unable to allocate memory off-heap while trying to start. You may try to free some memory by closing other applications on your computer, check that your system meets the minimum requirements, and try again. If the problem persists, please visit: " + String.valueOf(CommonLinks.GENERAL_HELP)));
            throw new SilentInitException("Unable to allocate render buffers", (Throwable)outOfMemoryError);
        }
        AtlasManager atlasManager = minecraft.getAtlasManager();
        this.featureRenderDispatcher = new FeatureRenderDispatcher(this.renderBuffers, modelManager, atlasManager, minecraft.font, this.gameRenderState);
        this.guiRenderer = new GuiRenderer(this.gameRenderState.guiRenderState, this.featureRenderDispatcher, List.of(new GuiEntityRenderer(minecraft.getEntityRenderDispatcher()), new GuiSkinRenderer(), new GuiBookModelRenderer(), new GuiBannerResultRenderer((SpriteGetter)atlasManager), new GuiProfilerChartRenderer()));
        this.screenEffectRenderer = new ScreenEffectRenderer(minecraft, (SpriteGetter)atlasManager);
        this.debugCrosshairRenderer = new DebugCrosshairRenderer();
        this.mainRenderTarget = new MainTarget(minecraft.getWindow().getWidth(), minecraft.getWindow().getHeight());
        this.onGuiRendererReady(minecraft, itemInHandRenderer, modelManager, null);
    }

    
    public void update(DeltaTracker deltaTracker) {
        CustomFOV uU2;
        CancellableEvent event = new CancellableEvent(false);
        ER eR = GrimBridge.n();
        if (eR != null) {
            eR.H(deltaTracker.getGameTimeDeltaPartialTick(false));
        }
        if ((uU2 = (CustomFOV)GrimBridge.H(CustomFOV.class)) != null && uU2.L()) {
            this.minecraft.options.fov().set(uU2.r().c());
        }
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("camera");
        this.mainCamera.update(deltaTracker);
        profilerFiller.pop();
    }

    
    public void extract(DeltaTracker deltaTracker, boolean bl) {
        CancellableEvent event = new CancellableEvent(false);
        Dr.s();
        cB.W();
        this.onBeforeExtract(deltaTracker, bl, null);
        boolean bl2 = this.minecraft.isGameLoadFinished();
        boolean bl3 = bl2 && bl && this.minecraft.level != null;
        float f = deltaTracker.getGameTimeDeltaPartialTick(false);
        this.extractWindow();
        this.extractOptions();
        if (bl3) {
            this.lightmapRenderStateExtractor.extract(this.gameRenderState.lightmapRenderState, 1.0f);
            float f2 = this.mainCamera.getCameraEntityPartialTicks(deltaTracker);
            this.extractCamera(deltaTracker, f, f2);
            this.minecraft.levelExtractor.extract(deltaTracker, this.mainCamera, f);
        }
        this.minecraft.gui.extractRenderState(deltaTracker, bl3, bl2);
        this.minecraft.getMetricsRecorder().sampleDuringExtract();
    }

    
    public void render(DeltaTracker deltaTracker, boolean bl) {
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("render");
        WindowRenderState windowRenderState = this.gameRenderState.windowRenderState;
        if (windowRenderState.width != this.mainRenderTarget.width || windowRenderState.height != this.mainRenderTarget.height) {
            this.resize(windowRenderState.width, windowRenderState.height);
        }
        RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(this.mainRenderTarget.getColorTexture(), (Vector4fc)this.gameRenderState.guiRenderState.clearColorOverride, this.mainRenderTarget.getDepthTexture(), 0.0);
        boolean bl2 = this.minecraft.isGameLoadFinished();
        boolean bl3 = bl2 && bl && this.minecraft.level != null;
        this.globalSettingsUniform.update(windowRenderState.width, windowRenderState.height, this.gameRenderState.optionsRenderState.glintStrength, this.minecraft.level == null ? 0L : this.minecraft.level.getGameTime(), deltaTracker, this.gameRenderState.optionsRenderState.menuBackgroundBlurriness, this.gameRenderState.levelRenderState.cameraRenderState.pos, this.gameRenderState.optionsRenderState.textureFiltering == TextureFilteringMethod.RGSS);
        if (bl3) {
            PostChain postChain;
            this.lightmap.render(this.gameRenderState.lightmapRenderState);
            profilerFiller.push("world");
            this.renderLevel(deltaTracker);
            this.tryTakeScreenshotIfNeeded();
            this.minecraft.levelRenderer.doEntityOutline();
            if (this.postEffectId != null && this.effectActive && (postChain = this.minecraft.getShaderManager().getPostChain(this.postEffectId, LevelTargetBundle.MAIN_TARGETS)) != null) {
                postChain.process(this.mainRenderTarget, (GraphicsResourceAllocator)this.resourcePool);
            }
            profilerFiller.pop();
        }
        this.fogRenderer.endFrame();
        RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(this.mainRenderTarget.getDepthTexture(), 0.0);
        this.lighting().setupFor(Lighting.Entry.ITEMS_3D);
        this.useUiLightmap = true;
        profilerFiller.push("gui");
        this.onRender(deltaTracker, bl, null);
        CancellableEvent event = new CancellableEvent(false);
        HookBridge.e(Minecraft.getInstance());
        this.guiRenderer.render();
        this.guiRenderer.endFrame();
        CancellableEvent event2 = new CancellableEvent(false);
        HookBridge.k(this.minecraft, deltaTracker);
        HookBridge.v(this.minecraft, deltaTracker);
        HookBridge.Z(this.minecraft, deltaTracker);
        profilerFiller.pop();
        this.useUiLightmap = false;
        CancellableEvent event3 = new CancellableEvent(false);
        Ki.E();
        this.renderBuffers.endFrame();
        this.resourcePool.endFrame();
        profilerFiller.pop();
    }

    
    public void renderLevel(DeltaTracker deltaTracker) {
        float f = deltaTracker.getGameTimeDeltaPartialTick(false);
        float f2 = this.mainCamera.getCameraEntityPartialTicks(deltaTracker);
        LocalPlayer localPlayer = this.minecraft.player;
        ProfilerFiller profilerFiller = Profiler.get();
        boolean bl = this.shouldRenderBlockOutline();
        OptionsRenderState optionsRenderState = this.gameRenderState.optionsRenderState;
        CameraRenderState cameraRenderState = this.gameRenderState.levelRenderState.cameraRenderState;
        Matrix4f matrix4f = cameraRenderState.viewRotationMatrix;
        profilerFiller.push("matrices");
        Matrix4f matrix4f2 = new Matrix4f((Matrix4fc)cameraRenderState.projectionMatrix);
        PoseStack poseStack = new PoseStack();
        this.bobHurt(cameraRenderState, poseStack);
        if (optionsRenderState.bobView) {
            this.bobView(cameraRenderState, poseStack);
        }
        matrix4f2.mul((Matrix4fc)poseStack.last().pose());
        float f3 = optionsRenderState.screenEffectScale;
        float f4 = Mth.lerp((float)f, (float)localPlayer.oPortalEffectIntensity, (float)localPlayer.portalEffectIntensity);
        float f5 = localPlayer.getEffectBlendFactor(MobEffects.NAUSEA, f);
        float f6 = Math.max(f4, f5) * (f3 * f3);
        if (f6 > 0.0f) {
            float f7 = 5.0f / (f6 * f6 + 5.0f) - f6 * 0.04f;
            f7 *= f7;
            Vector3f vector3f = new Vector3f(0.0f, Mth.SQRT_OF_TWO / 2.0f, Mth.SQRT_OF_TWO / 2.0f);
            float f8 = (this.spinningEffectTime + f * this.spinningEffectSpeed) * ((float)Math.PI / 180);
            matrix4f2.rotate(f8, (Vector3fc)vector3f);
            matrix4f2.scale(1.0f / f7, 1.0f, 1.0f);
            matrix4f2.rotate(-f8, (Vector3fc)vector3f);
        }
        Matrix4f matrix4f3 = matrix4f2;
        ProjectionMatrixBuffer projectionMatrixBuffer = this.levelProjectionMatrixBuffer;
        RenderSystem.setProjectionMatrix((GpuBufferSlice)this.wrapSetProjection(projectionMatrixBuffer, matrix4f3, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.renderer.ProjectionMatrixBuffer, org.joml.Matrix4f]");
            return ((ProjectionMatrixBuffer)objectArray[0]).getBuffer((Matrix4f)objectArray[1]);
        }), (ProjectionType)ProjectionType.PERSPECTIVE);
        profilerFiller.popPush("fog");
        this.fogRenderer.updateBuffer(cameraRenderState.fogData);
        GpuBufferSlice gpuBufferSlice = this.fogRenderer.getBuffer(FogRenderer.FogMode.WORLD);
        profilerFiller.popPush("level");
        boolean bl2 = this.minecraft.gui.hud.getBossOverlay().shouldCreateWorldFog();
        this.minecraft.levelRenderer.render((GraphicsResourceAllocator)this.resourcePool, deltaTracker, bl, cameraRenderState, (Matrix4fc)matrix4f, gpuBufferSlice, cameraRenderState.fogData.color, !bl2);
        profilerFiller.popPush("hand");
        boolean bl3 = cameraRenderState.entityRenderState.isSleeping;
        this.hudProjection.setupPerspective(0.05f, 100.0f, cameraRenderState.hudFov, (float)this.gameRenderState.windowRenderState.width, (float)this.gameRenderState.windowRenderState.height);
        RenderSystem.setProjectionMatrix((GpuBufferSlice)this.hud3dProjectionMatrixBuffer.getBuffer(this.hudProjection), (ProjectionType)ProjectionType.PERSPECTIVE);
        RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(this.mainRenderTarget.getDepthTexture(), 0.0);
        this.renderItemInHand(cameraRenderState, f2, (Matrix4fc)matrix4f);
        profilerFiller.popPush("screenEffects");
        this.screenEffectRenderer.submit(optionsRenderState.cameraType.isFirstPerson(), bl3, f, (SubmitNodeCollector)this.handAndScreenSubmitNodeStorage, this.gameRenderState.guiRenderState.isHudHidden);
        this.featureRenderDispatcher.renderAllFeatures(this.handAndScreenSubmitNodeStorage);
        profilerFiller.pop();
        RenderSystem.setShaderFog((GpuBufferSlice)this.fogRenderer.getBuffer(FogRenderer.FogMode.NONE));
        if (this.gameRenderState.levelRenderState.render3dCrosshair && optionsRenderState.cameraType.isFirstPerson() && !this.gameRenderState.guiRenderState.isHudHidden) {
            this.debugCrosshairRenderer.render(cameraRenderState, this.gameRenderState.windowRenderState.guiScale);
        }
        CancellableEvent event = new CancellableEvent(true);
        Y_ y_ = new Y_(deltaTracker.getGameTimeDeltaPartialTick(true));
        HookBridge.X((Jn)y_);
        if (y_.w()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
    }

    
    private void extractCamera(DeltaTracker deltaTracker, float f, float f2) {
        CameraRenderState cameraRenderState = this.gameRenderState.levelRenderState.cameraRenderState;
        this.mainCamera.extractRenderState(cameraRenderState, f2);
        cameraRenderState.fogType = this.mainCamera.getFluidInCamera();
        cameraRenderState.fogData = this.fogRenderer.setupFog(this.mainCamera, this.minecraft.options.getEffectiveRenderDistance(), deltaTracker, this.bossOverlayWorldDarkening(f), this.minecraft.level);
        CancellableEvent event = new CancellableEvent(false);
        AspectRatio uf2 = (AspectRatio)GrimBridge.H(AspectRatio.class);
        if (uf2 != null && uf2.L()) {
            CameraRenderState cameraRenderState2 = this.minecraft.gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
            cameraRenderState2.projectionMatrix.m00(cameraRenderState2.projectionMatrix.m11() / uf2.q());
        }
        if (event.isCancelled()) {
            return;
        }
    }

    
    private void extractWindow() {
        WindowRenderState windowRenderState = this.gameRenderState.windowRenderState;
        Window window = this.minecraft.getWindow();
        windowRenderState.width = window.getWidth();
        windowRenderState.height = window.getHeight();
        windowRenderState.guiScale = window.getGuiScale();
        windowRenderState.appropriateLineWidth = window.getAppropriateLineWidth();
        Window window2 = window;
        windowRenderState.isMinimized = this.redirectWindowMinimized(window2);
    }

    
    private void renderItemInHand(CameraRenderState cameraRenderState, float f, Matrix4fc matrix4fc) {
        CancellableEvent event = new CancellableEvent(true);
        if (HookBridge.r(f, matrix4fc)) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        if (cameraRenderState.isPanoramicMode) {
            return;
        }
        if (!this.gameRenderState.optionsRenderState.cameraType.isFirstPerson() || cameraRenderState.entityRenderState.isSleeping || this.gameRenderState.guiRenderState.isHudHidden || this.minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR) {
            return;
        }
        PoseStack poseStack = new PoseStack();
        poseStack.pushPose();
        poseStack.mulPose((Matrix4fc)matrix4fc.invert(new Matrix4f()));
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix().mul(matrix4fc);
        this.bobHurt(cameraRenderState, poseStack);
        if (this.gameRenderState.optionsRenderState.bobView) {
            this.bobView(cameraRenderState, poseStack);
        }
        this.itemInHandRenderer.submitHandsWithItems(f, poseStack, (SubmitNodeCollector)this.handAndScreenSubmitNodeStorage, this.minecraft.player, this.minecraft.getEntityRenderDispatcher().getPackedLightCoords((Entity)((Object)this.minecraft.player), f));
        this.featureRenderDispatcher.renderAllFeatures(this.handAndScreenSubmitNodeStorage);
        matrix4fStack.popMatrix();
        poseStack.popPose();
    }

}
