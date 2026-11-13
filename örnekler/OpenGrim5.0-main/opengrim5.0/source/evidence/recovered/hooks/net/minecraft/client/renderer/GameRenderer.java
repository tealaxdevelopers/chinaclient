 
















package net.minecraft.client.renderer;

import a.Dr;
import a.ER;
import a.Jn;
import a.Ki;
import a.Li;
import a.V3;
import a.Y_;
import a._P;
import a.cB;
import a.uU;
import a.uf;
import b.b;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.MainTarget;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.MessageBox;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.shaders.ShaderSource;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.lang.runtime.SwitchBootstraps;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import net.caffeinemc.mods.sodium.client.compatibility.workarounds.Workarounds;
import net.caffeinemc.mods.sodium.client.gui.console.ConsoleHooks;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import net.caffeinemc.mods.sodium.client.util.FogStorage;
import net.caffeinemc.mods.sodium.client.util.GameRendererStorage;
import net.caffeinemc.mods.sodium.mixin.core.render.frustum.GameRendererAccessor;
import net.fabricmc.fabric.impl.client.rendering.GuiRendererExtensions;
import net.fabricmc.fabric.impl.client.rendering.LevelRendererExtensions;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.client.Screenshot;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.pip.GuiBannerResultRenderer;
import net.minecraft.client.gui.render.pip.GuiBookModelRenderer;
import net.minecraft.client.gui.render.pip.GuiEntityRenderer;
import net.minecraft.client.gui.render.pip.GuiProfilerChartRenderer;
import net.minecraft.client.gui.render.pip.GuiSkinRenderer;
import net.minecraft.client.main.SilentInitException;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.OptionsRenderState;
import net.minecraft.client.renderer.state.WindowRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.util.CommonLinks;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.waypoints.TrackedWaypoint;
import org.apache.commons.io.IOUtils;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4fc;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.MemoryStack;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class GameRenderer
implements AutoCloseable,
TrackedWaypoint.Projector,
GameRendererAccessor,
GameRendererStorage {
    private static final Identifier BLUR_POST_CHAIN_ID = Identifier.withDefaultNamespace((String)"blur");
    public static final int MAX_BLUR_RADIUS = 10;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final float PROJECTION_3D_HUD_Z_FAR = 100.0f;
    private static final float PORTAL_SPINNING_SPEED = 20.0f;
    private static final float NAUSEA_SPINNING_SPEED = 7.0f;
    private final Minecraft minecraft;
    private final GameRenderState gameRenderState;
    private final RandomSource random;
    public final ItemInHandRenderer itemInHandRenderer;
    private final ScreenEffectRenderer screenEffectRenderer;
    private final DebugCrosshairRenderer debugCrosshairRenderer;
    private final RenderBuffers renderBuffers;
    public RenderTarget mainRenderTarget;
    private float spinningEffectTime;
    private float spinningEffectSpeed;
    private float bossOverlayWorldDarkening;
    private float bossOverlayWorldDarkeningO;
    private boolean renderBlockOutline = true;
    private long lastScreenshotAttempt;
    private boolean hasWorldScreenshot;
    private final Lightmap lightmap;
    private final LightmapRenderStateExtractor lightmapRenderStateExtractor;
    private final UiLightmap uiLightmap;
    private boolean useUiLightmap;
    private final OverlayTexture overlayTexture;
    protected final Panorama panorama;
    private final CrossFrameResourcePool resourcePool;
    private final FogRenderer fogRenderer;
    public GuiRenderer guiRenderer;
    private final FeatureRenderDispatcher featureRenderDispatcher;
    private final SubmitNodeStorage handAndScreenSubmitNodeStorage;
    private Identifier postEffectId;
    private boolean effectActive;
    private final Camera mainCamera;
    public Projection hudProjection;
    private final Lighting lighting;
    private final GlobalSettingsUniform globalSettingsUniform;
    private final ProjectionMatrixBuffer levelProjectionMatrixBuffer;
    private final ProjectionMatrixBuffer hud3dProjectionMatrixBuffer;
    private final Matrix4f projection = new Matrix4f();
    private static boolean HAS_RENDERED_OVERLAY_ONCE = false;
    private final boolean sodium$redirectWindowMinimizedState = Workarounds.isWorkaroundEnabled((Workarounds.Reference)Workarounds.Reference.INTEL_FRAMEBUFFER_BLIT_CRASH_WHEN_UNFOCUSED);

    public GameRenderer(Minecraft minecraft, ItemInHandRenderer itemInHandRenderer, ModelManager modelManager) {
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
        this.handler$zph000$fabric-rendering-v1$guiRendererReady(minecraft, itemInHandRenderer, modelManager, null);
    }

    public void update(DeltaTracker deltaTracker) {
        uU uU2;
        b b2 = new b(false);
        ER eR = _P.n();
        if (eR != null) {
            eR.H(deltaTracker.getGameTimeDeltaPartialTick(false));
        }
        if ((uU2 = (uU)_P.H(uU.class)) != null && uU2.L()) {
            this.minecraft.options.fov().set(uU2.r().c());
        }
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("camera");
        this.mainCamera.update(deltaTracker);
        profilerFiller.pop();
    }

    public void extract(DeltaTracker deltaTracker, boolean bl) {
        b b2 = new b(false);
        Dr.s();
        cB.W();
        this.handler$zph000$fabric-rendering-v1$beforeExtract(deltaTracker, bl, null);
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

    @Override
    public void close() {
        this.debugCrosshairRenderer.close();
        this.globalSettingsUniform.close();
        this.lightmap.close();
        this.overlayTexture.close();
        this.uiLightmap.close();
        this.resourcePool.close();
        this.guiRenderer.close();
        this.levelProjectionMatrixBuffer.close();
        this.hud3dProjectionMatrixBuffer.close();
        this.lighting.close();
        this.fogRenderer.close();
        this.featureRenderDispatcher.close();
        this.mainRenderTarget.destroyBuffers();
        this.renderBuffers.close();
    }

    public void resize(int n, int n2) {
        this.resourcePool.clear();
        this.mainRenderTarget.resize(n, n2);
        this.minecraft.levelRenderer.resize(n, n2);
    }

    public void tick() {
        this.lightmapRenderStateExtractor.tick();
        LocalPlayer localPlayer = this.minecraft.player;
        if (this.mainCamera.entity() == null) {
            this.mainCamera.setEntity((Entity)((Object)localPlayer));
        }
        this.mainCamera.tick();
        this.itemInHandRenderer.tick();
        float f = localPlayer.portalEffectIntensity;
        float f2 = localPlayer.getEffectBlendFactor(MobEffects.NAUSEA, 1.0f);
        if (f > 0.0f || f2 > 0.0f) {
            this.spinningEffectSpeed = (f * 20.0f + f2 * 7.0f) / (f + f2);
            this.spinningEffectTime += this.spinningEffectSpeed;
        } else {
            this.spinningEffectSpeed = 0.0f;
        }
        if (!this.minecraft.level.tickRateManager().runsNormally()) {
            return;
        }
        this.bossOverlayWorldDarkeningO = this.bossOverlayWorldDarkening;
        if (this.minecraft.gui.hud.getBossOverlay().shouldDarkenScreen()) {
            this.bossOverlayWorldDarkening += 0.05f;
            if (this.bossOverlayWorldDarkening > 1.0f) {
                this.bossOverlayWorldDarkening = 1.0f;
            }
        } else if (this.bossOverlayWorldDarkening > 0.0f) {
            this.bossOverlayWorldDarkening -= 0.0125f;
        }
        this.screenEffectRenderer.tick();
    }

    public void setLevel(ClientLevel clientLevel) {
        if (clientLevel != null) {
            this.lighting.updateLevel(clientLevel.dimensionType().cardinalLightType());
        }
        this.mainCamera.setLevel(clientLevel);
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
        this.handler$bfn000$sodium$onRender(deltaTracker, bl, null);
        b b2 = new b(false);
        Li.e(V3.p);
        this.guiRenderer.render();
        this.guiRenderer.endFrame();
        b b3 = new b(false);
        Li.k(this.minecraft, deltaTracker);
        Li.v(this.minecraft, deltaTracker);
        Li.Z(this.minecraft, deltaTracker);
        profilerFiller.pop();
        this.useUiLightmap = false;
        b b4 = new b(false);
        Ki.E();
        this.renderBuffers.endFrame();
        this.resourcePool.endFrame();
        profilerFiller.pop();
    }

    private void extractOptions() {
        OptionsRenderState optionsRenderState = this.gameRenderState.optionsRenderState;
        Options options = this.minecraft.options;
        optionsRenderState.cloudRange = (Integer)options.cloudRange().get();
        optionsRenderState.cutoutLeaves = (Boolean)options.cutoutLeaves().get();
        optionsRenderState.improvedTransparency = (Boolean)options.improvedTransparency().get();
        optionsRenderState.ambientOcclusion = (Boolean)options.ambientOcclusion().get();
        optionsRenderState.menuBackgroundBlurriness = options.getMenuBackgroundBlurriness();
        optionsRenderState.panoramaSpeed = (Double)options.panoramaSpeed().get();
        optionsRenderState.maxAnisotropyValue = options.maxAnisotropyValue();
        optionsRenderState.textureFiltering = (TextureFilteringMethod)options.textureFiltering().get();
        optionsRenderState.bobView = (Boolean)options.bobView().get();
        optionsRenderState.screenEffectScale = ((Double)options.screenEffectScale().get()).floatValue();
        optionsRenderState.glintSpeed = (Double)options.glintSpeed().get();
        optionsRenderState.glintStrength = (Double)options.glintStrength().get();
        optionsRenderState.damageTiltStrength = (Double)options.damageTiltStrength().get();
        optionsRenderState.backgroundForChatOnly = (Boolean)options.backgroundForChatOnly().get();
        optionsRenderState.textBackgroundOpacity = ((Double)options.textBackgroundOpacity().get()).floatValue();
        optionsRenderState.cloudStatus = options.getCloudStatus();
        optionsRenderState.cameraType = options.getCameraType();
        optionsRenderState.renderDistance = options.getEffectiveRenderDistance();
        optionsRenderState.chunkSectionFadeInTime = (Double)options.chunkSectionFadeInTime().get();
        optionsRenderState.prioritizeChunkUpdates = (PrioritizeChunkUpdates)options.prioritizeChunkUpdates().get();
        optionsRenderState.fov = (Integer)options.fov().get();
    }

    public GpuTextureView lightmap() {
        return this.useUiLightmap ? this.uiLightmap.getTextureView() : this.lightmap.getTextureView();
    }

    public final void bobView(CameraRenderState cameraRenderState, PoseStack poseStack) {
        if (!cameraRenderState.entityRenderState.isPlayer) {
            return;
        }
        float f = cameraRenderState.entityRenderState.backwardsInterpolatedWalkDistance;
        float f2 = cameraRenderState.entityRenderState.bob;
        poseStack.translate(Mth.sin((double)(f * (float)Math.PI)) * f2 * 0.5f, -Math.abs(Mth.cos((double)(f * (float)Math.PI)) * f2), 0.0f);
        poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees(Mth.sin((double)(f * (float)Math.PI)) * f2 * 3.0f));
        poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(Math.abs(Mth.cos((double)(f * (float)Math.PI - 0.2f)) * f2) * 5.0f));
    }

    public Panorama panorama() {
        return this.panorama;
    }

    
    private void handler$zph000$fabric-rendering-v1$guiRendererReady(Minecraft minecraft, ItemInHandRenderer itemInHandRenderer, ModelManager modelManager, CallbackInfo callbackInfo) {
        GuiRendererExtensions guiRendererExtensions = this.guiRenderer;
        guiRendererExtensions.fabric_onReady();
    }

    
    private void handler$zph000$fabric-rendering-v1$beforeExtract(DeltaTracker deltaTracker, boolean bl, CallbackInfo callbackInfo) {
        ((LevelRendererExtensions)this.minecraft.levelExtractor).fabric_prepareLevelExtractionContext(deltaTracker);
    }

    
    private boolean redirect$bhl000$sodium$redirectWindowMinimized(Window window) {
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
        RenderSystem.setProjectionMatrix((GpuBufferSlice)this.wrapOperation$bfd000$sodium$setProjection(projectionMatrixBuffer, matrix4f3, objectArray -> {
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
        b b2 = new b(true);
        Y_ y_ = new Y_(deltaTracker.getGameTimeDeltaPartialTick(true));
        Li.X((Jn)y_);
        if (y_.w()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
    }

    public void setRenderBlockOutline(boolean bl) {
        this.renderBlockOutline = bl;
    }

    public GameRenderState gameRenderState() {
        return this.gameRenderState;
    }

    public void registerPanoramaTextures(TextureManager textureManager) {
        this.guiRenderer.registerPanoramaTextures(textureManager);
    }

    public RenderTarget mainRenderTarget() {
        return this.mainRenderTarget;
    }

    public void preloadUiShader(ResourceProvider resourceProvider) {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        ShaderSource shaderSource = (identifier, shaderType) -> {
            String string;
            block8: {
                Identifier identifier2 = shaderType.idConverter().idToFile(identifier);
                BufferedReader bufferedReader = resourceProvider.getResourceOrThrow(identifier2).openAsReader();
                try {
                    string = IOUtils.toString((Reader)bufferedReader);
                    if (bufferedReader == null) break block8;
                }
                catch (Throwable throwable) {
                    try {
                        if (bufferedReader != null) {
                            try {
                                ((Reader)bufferedReader).close();
                            }
                            catch (Throwable throwable2) {
                                throwable.addSuppressed(throwable2);
                            }
                        }
                        throw throwable;
                    }
                    catch (IOException iOException) {
                        LOGGER.error("Coudln't preload {} shader {}: {}", new Object[]{shaderType, identifier, iOException});
                        return null;
                    }
                }
                ((Reader)bufferedReader).close();
            }
            return string;
        };
        gpuDevice.precompilePipeline(RenderPipelines.GUI, shaderSource);
        gpuDevice.precompilePipeline(RenderPipelines.GUI_TEXTURED, shaderSource);
        if (TracyClient.isAvailable()) {
            gpuDevice.precompilePipeline(RenderPipelines.TRACY_BLIT, shaderSource);
        }
    }

    public Identifier currentPostEffect() {
        return this.postEffectId;
    }

    public void clearPostEffect() {
        this.postEffectId = null;
        this.effectActive = false;
    }

    public void togglePostEffect() {
        this.effectActive = !this.effectActive;
    }

    public void checkEntityPostEffect(Entity entity) {
        Entity entity2 = entity;
        int n = 0;
        switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{Creeper.class, Spider.class, EnderMan.class}, (Entity)entity2, n)) {
            case 0: {
                Creeper creeper = (Creeper)entity2;
                this.setPostEffect(Identifier.withDefaultNamespace((String)"creeper"));
                break;
            }
            case 1: {
                Spider spider = (Spider)entity2;
                this.setPostEffect(Identifier.withDefaultNamespace((String)"spider"));
                break;
            }
            case 2: {
                EnderMan enderMan = (EnderMan)entity2;
                this.setPostEffect(Identifier.withDefaultNamespace((String)"invert"));
                break;
            }
            default: {
                this.clearPostEffect();
            }
        }
    }

    public OverlayTexture overlayTexture() {
        return this.overlayTexture;
    }

    public Lighting lighting() {
        return this.lighting;
    }

    public RenderBuffers renderBuffers() {
        return this.renderBuffers;
    }

    public float bossOverlayWorldDarkening(float f) {
        return Mth.lerp((float)f, (float)this.bossOverlayWorldDarkeningO, (float)this.bossOverlayWorldDarkening);
    }

    private boolean shouldRenderBlockOutline() {
        boolean bl;
        if (!this.renderBlockOutline) {
            return false;
        }
        Entity entity = this.minecraft.getCameraEntity();
        boolean bl2 = bl = entity instanceof Player && !this.minecraft.gui.hud.isHidden();
        if (bl && !((Player)((Object)entity)).getAbilities().mayBuild) {
            ItemStack itemStack = ((LivingEntity)entity).getMainHandItem();
            HitResult hitResult = this.minecraft.hitResult;
            if (hitResult != null && hitResult.getType() == HitResult.Type.BLOCK) {
                BlockPos blockPos = ((BlockHitResult)hitResult).getBlockPos();
                BlockState blockState = this.minecraft.level.getBlockState(blockPos);
                if (this.minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR) {
                    bl = blockState.getMenuProvider((Level)this.minecraft.level, blockPos) != null;
                } else {
                    BlockInWorld blockInWorld = new BlockInWorld((LevelReader)this.minecraft.level, blockPos, false);
                    Registry registry = this.minecraft.level.registryAccess().lookupOrThrow(Registries.BLOCK);
                    bl = !itemStack.isEmpty() && (itemStack.canBreakBlockInAdventureMode(blockInWorld) || itemStack.canPlaceOnBlockInAdventureMode(blockInWorld));
                }
            }
        }
        return bl;
    }

    private void tryTakeScreenshotIfNeeded() {
        if (this.hasWorldScreenshot || !this.minecraft.isLocalServer()) {
            return;
        }
        long l = Util.getMillis();
        if (l - this.lastScreenshotAttempt < 1000L) {
            return;
        }
        this.lastScreenshotAttempt = l;
        IntegratedServer integratedServer = this.minecraft.getSingleplayerServer();
        if (integratedServer == null || integratedServer.isStopped()) {
            return;
        }
        integratedServer.getWorldScreenshotFile().ifPresent(path -> {
            if (Files.isRegularFile(path, new LinkOption[0])) {
                this.hasWorldScreenshot = true;
            } else {
                this.takeAutoScreenshot((Path)path);
            }
        });
    }

    private void setPostEffect(Identifier identifier) {
        this.postEffectId = identifier;
        this.effectActive = true;
    }

    public void processBlurEffect() {
        PostChain postChain = this.minecraft.getShaderManager().getPostChain(BLUR_POST_CHAIN_ID, LevelTargetBundle.MAIN_TARGETS);
        if (postChain != null) {
            postChain.process(this.mainRenderTarget, (GraphicsResourceAllocator)this.resourcePool);
        }
    }

    private void extractCamera(DeltaTracker deltaTracker, float f, float f2) {
        CameraRenderState cameraRenderState = this.gameRenderState.levelRenderState.cameraRenderState;
        this.mainCamera.extractRenderState(cameraRenderState, f2);
        cameraRenderState.fogType = this.mainCamera.getFluidInCamera();
        cameraRenderState.fogData = this.fogRenderer.setupFog(this.mainCamera, this.minecraft.options.getEffectiveRenderDistance(), deltaTracker, this.bossOverlayWorldDarkening(f), this.minecraft.level);
        b b2 = new b(false);
        uf uf2 = (uf)_P.H(uf.class);
        if (uf2 != null && uf2.L()) {
            CameraRenderState cameraRenderState2 = this.minecraft.gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
            cameraRenderState2.projectionMatrix.m00(cameraRenderState2.projectionMatrix.m11() / uf2.q());
        }
        if (b2.a()) {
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
        windowRenderState.isMinimized = this.redirect$bhl000$sodium$redirectWindowMinimized(window2);
    }

    public Vec3 projectPointToScreen(Vec3 vec3) {
        Matrix4f matrix4f = this.mainCamera.getViewRotationProjectionMatrix(new Matrix4f());
        Vec3 vec32 = this.mainCamera.position();
        Vec3 vec33 = vec3.subtract(vec32);
        Vector3f vector3f = matrix4f.transformProject(vec33.toVector3f());
        return new Vec3((Vector3fc)vector3f);
    }

    public double projectHorizonToScreen() {
        float f = this.mainCamera.xRot();
        if (f <= -90.0f) {
            return Double.NEGATIVE_INFINITY;
        }
        if (f >= 90.0f) {
            return Double.POSITIVE_INFINITY;
        }
        float f2 = this.mainCamera.getFov();
        return Math.tan(f * ((float)Math.PI / 180)) / Math.tan(f2 / 2.0f * ((float)Math.PI / 180));
    }

    public GpuTextureView levelLightmap() {
        return this.lightmap.getTextureView();
    }

    private void renderItemInHand(CameraRenderState cameraRenderState, float f, Matrix4fc matrix4fc) {
        b b2 = new b(true);
        if (Li.r(f, matrix4fc)) {
            b2.c(true);
        }
        if (b2.a()) {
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

    public FogParameters sodium$getFogParameters() {
        return ((FogStorage)this.fogRenderer).sodium$getFogParameters();
    }

    public FeatureRenderDispatcher featureRenderDispatcher() {
        return this.featureRenderDispatcher;
    }

    public static float nightVisionScale(LivingEntity livingEntity, float f) {
        MobEffectInstance mobEffectInstance = livingEntity.getEffect((Holder<MobEffect>)MobEffects.NIGHT_VISION);
        if (!mobEffectInstance.endsWithin(200)) {
            return 1.0f;
        }
        return 0.7f + Mth.sin((double)(((float)mobEffectInstance.getDuration() - f) * (float)Math.PI * 0.2f)) * 0.3f;
    }

    private void takeAutoScreenshot(Path path) {
        if (this.minecraft.levelExtractor.countRenderedSections() > 10 && this.minecraft.levelRenderer.hasRenderedAllSections()) {
            Screenshot.takeScreenshot((RenderTarget)this.mainRenderTarget, nativeImage -> Util.ioPool().execute(() -> {
                int n = nativeImage.getWidth();
                int n2 = nativeImage.getHeight();
                int n3 = 0;
                int n4 = 0;
                if (n > n2) {
                    n3 = (n - n2) / 2;
                    n = n2;
                } else {
                    n4 = (n2 - n) / 2;
                    n2 = n;
                }
                try (NativeImage nativeImage2 = new NativeImage(64, 64, false);){
                    nativeImage.resizeSubRectTo(n3, n4, n, n2, nativeImage2);
                    nativeImage2.writeToFile(path);
                }
                catch (IOException iOException) {
                    LOGGER.warn("Couldn't save auto screenshot", (Throwable)iOException);
                }
                finally {
                    nativeImage.close();
                }
            }));
        }
    }

    public Matrix4fc sodium$getProjectionMatrix() {
        return this.projection;
    }

    public float getSpinningEffectSpeed() {
        return this.spinningEffectSpeed;
    }

    public float getSpinningEffectTime() {
        return this.spinningEffectTime;
    }

    public void displayItemActivation(ItemStack itemStack) {
        this.screenEffectRenderer.displayItemActivation(itemStack, this.random);
    }

    public Camera mainCamera() {
        return this.mainCamera;
    }

    public void resetData() {
        this.screenEffectRenderer.resetItemActivation();
        this.minecraft.getMapTextureManager().resetData();
        this.mainCamera.reset();
        this.hasWorldScreenshot = false;
    }

    
    private void handler$bfn000$sodium$onRender(DeltaTracker deltaTracker, boolean bl, CallbackInfo callbackInfo) {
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

    
    private GpuBufferSlice wrapOperation$bfd000$sodium$setProjection(ProjectionMatrixBuffer projectionMatrixBuffer, Matrix4f matrix4f, Operation operation) {
        this.projection.set((Matrix4fc)matrix4f);
        return (GpuBufferSlice)operation.call(new Object[]{projectionMatrixBuffer, matrix4f});
    }

    public final void bobHurt(CameraRenderState cameraRenderState, PoseStack poseStack) {
        if (cameraRenderState.entityRenderState.isLiving) {
            float f;
            float f2 = cameraRenderState.entityRenderState.hurtTime;
            if (cameraRenderState.entityRenderState.isDeadOrDying) {
                f = Math.min(cameraRenderState.entityRenderState.deathTime, 20.0f);
                poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees(40.0f - 8000.0f / (f + 200.0f)));
            }
            if (f2 < 0.0f) {
                return;
            }
            f2 /= (float)cameraRenderState.entityRenderState.hurtDuration;
            f2 = Mth.sin((double)(f2 * f2 * f2 * f2 * (float)Math.PI));
            f = cameraRenderState.entityRenderState.hurtDir;
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(-f));
            float f3 = (float)((double)(-f2) * 14.0 * this.gameRenderState.optionsRenderState.damageTiltStrength);
            poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees(f3));
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(f));
        }
    }
}