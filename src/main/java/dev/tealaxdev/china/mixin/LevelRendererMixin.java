//#if MC_1_21_8
//#if MC_1_21_5
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.BlockOutlineRenderEvent;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.managers.RenderTargetRegistry;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
import dev.tealaxdev.china.client.modules.render.ChamsModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.SkyboxModule;
import dev.tealaxdev.china.client.render.IrisShaderBridge;
import dev.tealaxdev.china.client.render.LevelRendererFramebufferAccess;
import dev.tealaxdev.china.client.render.RenderUtils;
import it.unimi.dsi.fastutil.Stack;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogParameters;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * MC 1.21.5 variant. The frame graph still exists but the lambdas the newer
 * variants hook have different (unmappable) names, so this version hooks the
 * named methods renderEntities / renderBlockOutline / addWeatherPass instead.
 * Sky background/sky color/dark disc overrides are not available here.
 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin implements LevelRendererFramebufferAccess {
   private static final AmbienceModule ambienceModule = ClientContext.getModule(AmbienceModule.class);
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static final FreecamModule freecam = ClientContext.getModule(FreecamModule.class);
   private static final SkyboxModule skyboxModule = ClientContext.getModule(SkyboxModule.class);
   private static final ChamsModule chamsModule = ClientContext.getModule(ChamsModule.class);
   @Unique private PoseStack worldPoseStack;
   @Unique private AtomicBoolean savedHideGui;
   @Shadow @Nullable private ClientLevel level;
   @Shadow @Nullable private RenderTarget entityOutlineTarget;
   @Shadow @Final private LevelTargetBundle targets;
   @Shadow private Frustum cullingFrustum;
   @Unique private Stack<RenderTarget> entityOutlineTargetStack;
   @Unique private Stack<ResourceHandle<RenderTarget>> entityOutlineHandleStack;

   @Inject(method = "renderLevel", at = @At("RETURN"))
   private void renderWorldEvents(
      GraphicsResourceAllocator allocator, DeltaTracker deltaTracker, boolean renderFlag, Camera camera,
      GameRenderer gameRenderer, Matrix4f inputMatrix1, Matrix4f inputMatrix2, CallbackInfo callback
   ) {
      PoseStack poses = new PoseStack();
      float partialTick = RenderUtils.getPartialTick();
      FogParameters previousFog = RenderSystem.getShaderFog();
      RenderSystem.setShaderFog(FogParameters.NO_FOG);
      poses.pushPose();
      RenderUtils.applyCameraRotation(poses);
      ClientAccess.eventBus.post(WorldRenderEvent.BeforeDepthClear.create(poses, partialTick));
      RenderUtils.clearDepth(ClientAccess.mc().getMainRenderTarget());
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
      ClientAccess.eventBus.post(WorldRenderEvent.Main.create(poses, partialTick));
      RenderUtils.clearDepth(ClientAccess.mc().getMainRenderTarget());
      ClientAccess.eventBus.post(WorldRenderEvent.Overlay.create(poses, partialTick));
      poses.popPose();
      RenderSystem.setShaderFog(previousFog);
   }

   @Inject(method = "renderEntities", at = @At("HEAD"))
   private void postBeforeBufferSourceEvent(
      PoseStack poses, BufferSource bufferSource, Camera camera, DeltaTracker deltaTracker, List<Entity> entities, CallbackInfo callback
   ) {
      ClientAccess.eventBus.post(WorldRenderEvent.BeforeBufferSource.create(poses, RenderUtils.getPartialTick()));
   }

   @Inject(
      method = "renderLevel",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;addMainPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/renderer/culling/Frustum;Lnet/minecraft/client/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/FogParameters;ZZLnet/minecraft/client/DeltaTracker;Lnet/minecraft/util/profiling/ProfilerFiller;)V", shift = Shift.BEFORE),
      require = 0
   )
   private void addSkyShaderPass(
      GraphicsResourceAllocator allocator, DeltaTracker deltaTracker, boolean renderFlag, Camera camera,
      GameRenderer gameRenderer, Matrix4f inputMatrix1, Matrix4f inputMatrix2, CallbackInfo callback, @Local FrameGraphBuilder frameGraph
   ) {
      if (skyboxModule.isToggled() && skyboxModule.shaderSetting.getValue()) {
         FramePass skyFramePass = frameGraph.addPass("sky_cnclient");
         this.targets.main = skyFramePass.readsAndWrites(this.targets.main);
         skyFramePass.executes(() -> {
            if (ClientContext.shaderRegistry != null) {
               ClientContext.shaderRegistry.render("sky", skyboxModule::drawShaderQuad);
            }
            RenderUtils.INSTANCE.fillRect(this.worldPoseStack, 0.0F, 0.0F, 1.0F, 1.0F, 0);
         });
      }
   }

   @Inject(method = "renderBlockOutline", at = @At("HEAD"), cancellable = true)
   private void shouldRenderBlockOutline(Camera camera, BufferSource bufferSource, PoseStack poseStack, boolean translucent, CallbackInfo callback) {
      if (!(ClientAccess.mc().hitResult instanceof BlockHitResult hitResult)) return;
      BlockPos blockPos = hitResult.getBlockPos();
      BlockOutlineRenderEvent event = new BlockOutlineRenderEvent(
         poseStack, null, blockPos, ClientAccess.mc().level.getBlockState(blockPos)
      );
      ClientAccess.eventBus.post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @Inject(method = "addWeatherPass", at = @At("HEAD"), cancellable = true)
   private void beginWeatherPass(FrameGraphBuilder frameGraph, Vec3 cameraPosition, float partialTick, FogParameters fog, CallbackInfo callback) {
      if (ambienceModule.isToggled() && ambienceModule.worldWeatherSetting.getValue()
         && ambienceModule.weatherSetting.getValue() == AmbienceModule.WeatherChoice.CLEAR) {
         callback.cancel();
         return;
      }
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 0.25F);
   }

   @Inject(method = "addWeatherPass", at = @At("TAIL"))
   private void resetWeatherPassColor(FrameGraphBuilder frameGraph, Vec3 cameraPosition, float partialTick, FogParameters fog, CallbackInfo callback) {
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   @Inject(method = "doesMobEffectBlockSky", at = @At("HEAD"), cancellable = true)
   private void suppressSkyBlindness(Camera camera, CallbackInfoReturnable<Boolean> callback) {
      if (noRenderModule.isToggled() && noRenderModule.blindnessSetting.getValue()) callback.setReturnValue(false);
   }

   @Inject(method = "renderLevel", at = @At("HEAD"))
   private void captureWorldRenderState(
      GraphicsResourceAllocator allocator, DeltaTracker deltaTracker, boolean renderFlag, Camera camera,
      GameRenderer gameRenderer, Matrix4f inputMatrix1, Matrix4f inputMatrix2, CallbackInfo callback
   ) {
      RenderUtils.setPartialTick(deltaTracker.getGameTimeDeltaPartialTick(false));
      this.worldPoseStack = new PoseStack();
   }

   @WrapWithCondition(
      method = "renderEntities",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;renderEntity(Lnet/minecraft/world/entity/Entity;DDDFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V")
   )
   private boolean shouldRenderVisibleEntity(
      LevelRenderer renderer, Entity entity, double x, double y, double z, float partialTick,
      PoseStack poses, MultiBufferSource buffers
   ) {
      return (!noRenderModule.entitiesSetting.getValue() || !noRenderModule.shouldHideEntity(entity))
         && !chamsModule.shouldRenderThroughWalls(entity);
   }

   @Inject(method = "resize", at = @At("HEAD"))
   private void resizeClientRenderTargets(int width, int height, CallbackInfo callback) {
      RenderTargetRegistry.resizeRenderTargets(width, height);
   }

   @ModifyExpressionValue(method = "collectVisibleEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;isDetached()Z"))
   private boolean applyFreecamDetachedCamera(boolean originalDetached) {
      return freecam.isToggled() || originalDetached;
   }

   @ModifyVariable(method = "addCloudsPass", at = @At("HEAD"), argsOnly = true, ordinal = 1)
   private float applyCloudHeight(float originalHeight) {
      return skyboxModule.getCloudHeight(originalHeight);
   }

   @ModifyVariable(method = "addCloudsPass", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private int applyCloudColor(int originalColor) {
      return skyboxModule.isToggled() && skyboxModule.cloudsSetting.getValue()
         ? skyboxModule.cloudsColorSetting.getValue().hashCode() : originalColor;
   }

   @Inject(method = "renderLevel", at = @At("HEAD"))
   private void hideGuiForFreecamHands(
      GraphicsResourceAllocator allocator, DeltaTracker deltaTracker, boolean renderFlag, Camera camera,
      GameRenderer gameRenderer, Matrix4f inputMatrix1, Matrix4f inputMatrix2, CallbackInfo callback
   ) {
      if (freecam.shouldHideHands() && IrisShaderBridge.isHandRendererAvailable()) {
         this.savedHideGui = new AtomicBoolean();
         this.savedHideGui.setPlain(ClientAccess.mc().options.hideGui);
         //#if MC_26_2
         if (!ClientAccess.mc().gui.hud.isHidden()) {
            ClientAccess.mc().gui.hud.toggle();
         }
         //#else
         ClientAccess.mc().options.hideGui = true;
         //#endif
      }
   }

   @Inject(method = "renderLevel", at = @At("RETURN"))
   private void restoreGuiAfterFreecamHands(
      GraphicsResourceAllocator allocator, DeltaTracker deltaTracker, boolean renderFlag, Camera camera,
      GameRenderer gameRenderer, Matrix4f inputMatrix1, Matrix4f inputMatrix2, CallbackInfo callback
   ) {
      // Restore whenever a value was captured at HEAD; the freecam toggle may
      // have changed mid-frame and must not strand hideGui = true.
      if (this.savedHideGui != null) {
         //#if MC_26_2
         if (ClientAccess.mc().gui.hud.isHidden() != this.savedHideGui.getPlain()) {
            ClientAccess.mc().gui.hud.toggle();
         }
         //#else
         ClientAccess.mc().options.hideGui = this.savedHideGui.getPlain();
         //#endif
         this.savedHideGui = null;
      }
   }

   // 1.21.5 has no prepareCullFrustum; the culling frustum is already up to date
   // when setupRender runs.
   @Inject(method = "setupRender", at = @At("HEAD"))
   private void captureCullFrustum(
      Camera camera, net.minecraft.client.renderer.culling.Frustum frustum, boolean renderFlag1, boolean renderFlag2, CallbackInfo callback
   ) {
      RotationManager.setFrustum(this.cullingFrustum);
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void initializeFramebufferStacks(CallbackInfo callback) {
      this.entityOutlineTargetStack = new ObjectArrayList<>();
      this.entityOutlineHandleStack = new ObjectArrayList<>();
   }

   @Override
   public void cnclient$pushFramebuffer(RenderTarget renderTarget) {
      this.entityOutlineTargetStack.push(this.entityOutlineTarget);
      this.entityOutlineTarget = renderTarget;
      this.entityOutlineHandleStack.push(this.targets.entityOutline);
      this.targets.entityOutline = () -> renderTarget;
   }

   @Override
   public void cnclient$popFramebuffer() {
      this.entityOutlineTarget = this.entityOutlineTargetStack.pop();
      this.targets.entityOutline = this.entityOutlineHandleStack.pop();
   }
}
//#else
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.BlockOutlineRenderEvent;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.managers.RenderTargetRegistry;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
import dev.tealaxdev.china.client.modules.render.ChamsModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.SkyboxModule;
import dev.tealaxdev.china.client.modules.render.ViewClipModule;
import dev.tealaxdev.china.client.render.IrisShaderBridge;
import dev.tealaxdev.china.client.render.LevelRendererFramebufferAccess;
import dev.tealaxdev.china.client.render.RenderUtils;
import it.unimi.dsi.fastutil.Stack;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.fog.FogRenderer.FogMode;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin implements LevelRendererFramebufferAccess {
   private static final ViewClipModule viewClip = ClientContext.getModule(ViewClipModule.class);
   private static final AmbienceModule ambienceModule = ClientContext.getModule(AmbienceModule.class);
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static final FreecamModule freecam = ClientContext.getModule(FreecamModule.class);
   private static final SkyboxModule skyboxModule = ClientContext.getModule(SkyboxModule.class);
   private static final ChamsModule chamsModule = ClientContext.getModule(ChamsModule.class);
   @Unique private PoseStack worldPoseStack;
   @Unique private AtomicBoolean savedHideGui;
   @Shadow @Nullable private ClientLevel level;
   @Shadow @Nullable private RenderTarget entityOutlineTarget;
   @Shadow @Final private LevelTargetBundle targets;
   @Shadow private Frustum cullingFrustum;
   @Unique private Stack<RenderTarget> entityOutlineTargetStack;
   @Unique private Stack<ResourceHandle<RenderTarget>> entityOutlineHandleStack;

   @Inject(method = "renderLevel", at = @At("RETURN"))
   private void renderWorldEvents(
      GraphicsResourceAllocator allocator, DeltaTracker deltaTracker, boolean renderFlag1, Camera camera,
      Matrix4f inputMatrix1, Matrix4f inputMatrix2, GpuBufferSlice inputBuffer, Vector4f inputColor,
      boolean renderFlag2, CallbackInfo callback
   ) {
      PoseStack poses = new PoseStack();
      float partialTick = RenderUtils.getPartialTick();
      GpuBufferSlice previousFog = RenderSystem.getShaderFog();
      RenderSystem.setShaderFog(ClientAccess.mc().gameRenderer.fogRenderer.getBuffer(FogMode.NONE));
      poses.pushPose();
      RenderUtils.applyCameraRotation(poses);
      ClientAccess.eventBus.post(WorldRenderEvent.BeforeDepthClear.create(poses, partialTick));
      RenderUtils.clearDepth(ClientAccess.mc().getMainRenderTarget());
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
      ClientAccess.eventBus.post(WorldRenderEvent.Main.create(poses, partialTick));
      RenderUtils.clearDepth(ClientAccess.mc().getMainRenderTarget());
      ClientAccess.eventBus.post(WorldRenderEvent.Overlay.create(poses, partialTick));
      poses.popPose();
      RenderSystem.setShaderFog(previousFog);
   }

   @Inject(
      method = "method_62214(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/client/Camera;Lnet/minecraft/util/profiling/ProfilerFiller;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;ZLnet/minecraft/client/renderer/culling/Frustum;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderBuffers;bufferSource()Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;", shift = Shift.BEFORE)
   )
   private void postBeforeBufferSourceEvent(
      GpuBufferSlice inputBuffer, DeltaTracker deltaTracker, Camera camera, ProfilerFiller profiler,
      Matrix4f inputMatrix, ResourceHandle firstTarget, ResourceHandle secondTarget, boolean renderFlag,
      Frustum frustum, ResourceHandle thirdTarget, ResourceHandle fourthTarget, CallbackInfo callback,
      @Local PoseStack poses
   ) {
      ClientAccess.eventBus.post(WorldRenderEvent.BeforeBufferSource.create(poses, RenderUtils.getPartialTick()));
   }

   @Inject(
      method = "renderLevel",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;addMainPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/renderer/culling/Frustum;Lnet/minecraft/client/Camera;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;ZZLnet/minecraft/client/DeltaTracker;Lnet/minecraft/util/profiling/ProfilerFiller;)V", shift = Shift.BEFORE)
   )
   private void addSkyShaderPass(
      GraphicsResourceAllocator allocator, DeltaTracker deltaTracker, boolean renderFlag1, Camera camera,
      Matrix4f inputMatrix1, Matrix4f inputMatrix2, GpuBufferSlice inputBuffer, Vector4f inputColor,
      boolean renderFlag2, CallbackInfo callback, @Local FrameGraphBuilder frameGraph
   ) {
      if (skyboxModule.isToggled() && skyboxModule.shaderSetting.getValue()) {
         FramePass skyFramePass = frameGraph.addPass("sky_cnclient");
         this.targets.main = skyFramePass.readsAndWrites(this.targets.main);
         skyFramePass.executes(() -> {
            if (ClientContext.shaderRegistry != null) {
               ClientContext.shaderRegistry.render("sky", skyboxModule::drawShaderQuad);
            }
            RenderUtils.INSTANCE.fillRect(this.worldPoseStack, 0.0F, 0.0F, 1.0F, 1.0F, 0);
         });
      }
   }

   @WrapWithCondition(
      method = "method_62214(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/client/Camera;Lnet/minecraft/util/profiling/ProfilerFiller;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;ZLnet/minecraft/client/renderer/culling/Frustum;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;renderBlockOutline(Lnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lcom/mojang/blaze3d/vertex/PoseStack;Z)V")
   )
   private boolean shouldRenderBlockOutline(
      LevelRenderer renderer, Camera camera, BufferSource bufferSource, PoseStack poseStack, boolean translucent
   ) {
      if (!(ClientAccess.mc().hitResult instanceof BlockHitResult hitResult)) return true;
      BlockPos blockPos = hitResult.getBlockPos();
      BlockOutlineRenderEvent event = new BlockOutlineRenderEvent(
         poseStack, null, blockPos, ClientAccess.mc().level.getBlockState(blockPos)
      );
      ClientAccess.eventBus.post(event);
      return !event.isCancelled();
   }

   @WrapWithCondition(
      method = "method_62216(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;FLnet/minecraft/world/phys/Vec3;IF)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/WeatherEffectRenderer;render(Lnet/minecraft/world/level/Level;Lnet/minecraft/client/renderer/MultiBufferSource;IFLnet/minecraft/world/phys/Vec3;)V")
   )
   private boolean shouldRenderWeather(
      WeatherEffectRenderer weatherRenderer, Level world, MultiBufferSource buffers, int packedLight,
      float partialTick, Vec3 cameraPosition
   ) {
      return !ambienceModule.isToggled() || !ambienceModule.worldWeatherSetting.getValue()
         || ambienceModule.weatherSetting.getValue() != AmbienceModule.WeatherChoice.CLEAR;
   }

   @Inject(method = "doesMobEffectBlockSky", at = @At("HEAD"), cancellable = true)
   private void suppressSkyBlindness(Camera camera, CallbackInfoReturnable<Boolean> callback) {
      if (noRenderModule.isToggled() && noRenderModule.blindnessSetting.getValue()) callback.setReturnValue(false);
   }

   @Inject(method = "renderLevel", at = @At("HEAD"))
   private void captureWorldRenderState(
      GraphicsResourceAllocator allocator, DeltaTracker deltaTracker, boolean renderFlag1, Camera camera,
      Matrix4f inputMatrix1, Matrix4f inputMatrix2, GpuBufferSlice inputBuffer, Vector4f inputColor,
      boolean renderFlag2, CallbackInfo callback
   ) {
      RenderUtils.setPartialTick(deltaTracker.getGameTimeDeltaPartialTick(false));
      this.worldPoseStack = new PoseStack();
   }

   @ModifyExpressionValue(method = "method_62218(Lorg/joml/Vector4f;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;colorFromFloat(FFFF)I"))
   private int applySkyboxBackgroundColor(int originalColor) {
      return skyboxModule.isToggled() && skyboxModule.isCurrentDimensionEnabled()
         ? ARGB.color(0, skyboxModule.backgroundSetting.getValue().hashCode()) : originalColor;
   }

   @ModifyExpressionValue(
      method = "addSkyPass",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/DimensionSpecialEffects;skyType()Lnet/minecraft/client/renderer/DimensionSpecialEffects$SkyType;"),
      require = 0
   )
   private net.minecraft.client.renderer.DimensionSpecialEffects.SkyType overrideLegacySkyType(
      net.minecraft.client.renderer.DimensionSpecialEffects.SkyType originalSkyType
   ) {
      if (!skyboxModule.isToggled() || !skyboxModule.isCurrentDimensionEnabled()) return originalSkyType;
      return switch (skyboxModule.typeSetting.getValue()) {
         case NONE -> net.minecraft.client.renderer.DimensionSpecialEffects.SkyType.NONE;
         case OVERWORLD -> net.minecraft.client.renderer.DimensionSpecialEffects.SkyType.OVERWORLD;
         case FLAT -> net.minecraft.client.renderer.DimensionSpecialEffects.SkyType.NONE;
         case END -> net.minecraft.client.renderer.DimensionSpecialEffects.SkyType.END;
      };
   }

   @ModifyExpressionValue(
      method = "method_62215(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/client/renderer/DimensionSpecialEffects$SkyType;FLnet/minecraft/client/renderer/DimensionSpecialEffects;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getSkyColor(Lnet/minecraft/world/phys/Vec3;F)I")
   )
   private int overrideLegacySkyColor(int originalColor) {
      return skyboxModule.isToggled() && skyboxModule.isCurrentDimensionEnabled()
         ? skyboxModule.skySetting.getValue().hashCode() : originalColor;
   }

   @WrapWithCondition(
      method = "method_62215(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/client/renderer/DimensionSpecialEffects$SkyType;FLnet/minecraft/client/renderer/DimensionSpecialEffects;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SkyRenderer;renderDarkDisc()V")
   )
   private boolean shouldRenderLegacyDarkDisc(net.minecraft.client.renderer.SkyRenderer renderer) {
      return !(skyboxModule.isToggled()
         && skyboxModule.isCurrentDimensionEnabled()
         && skyboxModule.typeSetting.getValue() == SkyboxModule.SkyType.FLAT);
   }

   @ModifyArgs(
      method = "method_62215(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/client/renderer/DimensionSpecialEffects$SkyType;FLnet/minecraft/client/renderer/DimensionSpecialEffects;)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderFog(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V")
   )
   private static void applySkyFogSlice(Args arguments) {
      if (skyboxModule.isToggled() && skyboxModule.splitFogSetting.getValue() && skyboxModule.isCurrentDimensionEnabled()) {
         arguments.set(0, skyboxModule.getSkySlice());
      }
   }

   @WrapWithCondition(
      method = "renderEntities",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;renderEntity(Lnet/minecraft/world/entity/Entity;DDDFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V")
   )
   private boolean shouldRenderVisibleEntity(
      LevelRenderer renderer, Entity entity, double x, double y, double z, float partialTick,
      PoseStack poses, MultiBufferSource buffers
   ) {
      return (!noRenderModule.entitiesSetting.getValue() || !noRenderModule.shouldHideEntity(entity))
         && !chamsModule.shouldRenderThroughWalls(entity);
   }

   @Inject(method = "resize", at = @At("HEAD"))
   private void resizeClientRenderTargets(int width, int height, CallbackInfo callback) {
      RenderTargetRegistry.resizeRenderTargets(width, height);
   }

   @ModifyExpressionValue(method = "collectVisibleEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;isDetached()Z"))
   private boolean applyFreecamDetachedCamera(boolean originalDetached) {
      return freecam.isToggled() || originalDetached;
   }

   @Inject(method = "addWeatherPass", at = @At("HEAD"))
   private void beginWeatherPassColor(FrameGraphBuilder frameGraph, Vec3 cameraPosition, float partialTick, GpuBufferSlice fogBuffer, CallbackInfo callback) {
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 0.25F);
   }

   @Inject(method = "addWeatherPass", at = @At("TAIL"))
   private void resetWeatherPassColor(FrameGraphBuilder frameGraph, Vec3 cameraPosition, float partialTick, GpuBufferSlice fogBuffer, CallbackInfo callback) {
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   @ModifyArg(
      method = "method_62205(ILnet/minecraft/client/CloudStatus;FLnet/minecraft/world/phys/Vec3;F)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/CloudRenderer;render(ILnet/minecraft/client/CloudStatus;FLnet/minecraft/world/phys/Vec3;F)V"), index = 2
   )
   private float applyCloudHeight(float originalHeight) {
      return skyboxModule.getCloudHeight(originalHeight);
   }

   @ModifyArg(
      method = "method_62205(ILnet/minecraft/client/CloudStatus;FLnet/minecraft/world/phys/Vec3;F)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/CloudRenderer;render(ILnet/minecraft/client/CloudStatus;FLnet/minecraft/world/phys/Vec3;F)V"), index = 0
   )
   private int applyCloudColor(int originalColor) {
      return skyboxModule.isToggled() && skyboxModule.cloudsSetting.getValue()
         ? skyboxModule.cloudsColorSetting.getValue().hashCode() : originalColor;
   }

   @Inject(method = "renderLevel", at = @At("HEAD"))
   private void hideGuiForFreecamHands(
      GraphicsResourceAllocator allocator, DeltaTracker deltaTracker, boolean renderFlag1, Camera camera,
      Matrix4f inputMatrix1, Matrix4f inputMatrix2, GpuBufferSlice inputBuffer, Vector4f inputColor,
      boolean renderFlag2, CallbackInfo callback
   ) {
      if (freecam.shouldHideHands() && IrisShaderBridge.isHandRendererAvailable()) {
         this.savedHideGui = new AtomicBoolean();
         this.savedHideGui.setPlain(ClientAccess.mc().options.hideGui);
         //#if MC_26_2
         if (!ClientAccess.mc().gui.hud.isHidden()) {
            ClientAccess.mc().gui.hud.toggle();
         }
         //#else
         ClientAccess.mc().options.hideGui = true;
         //#endif
      }
   }

   @Inject(method = "renderLevel", at = @At("RETURN"))
   private void restoreGuiAfterFreecamHands(
      GraphicsResourceAllocator allocator, DeltaTracker deltaTracker, boolean renderFlag1, Camera camera,
      Matrix4f inputMatrix1, Matrix4f inputMatrix2, GpuBufferSlice inputBuffer, Vector4f inputColor,
      boolean renderFlag2, CallbackInfo callback
   ) {
      // Restore whenever a value was captured at HEAD; the freecam toggle may
      // have changed mid-frame and must not strand hideGui = true.
      if (this.savedHideGui != null) {
         //#if MC_26_2
         if (ClientAccess.mc().gui.hud.isHidden() != this.savedHideGui.getPlain()) {
            ClientAccess.mc().gui.hud.toggle();
         }
         //#else
         ClientAccess.mc().options.hideGui = this.savedHideGui.getPlain();
         //#endif
         this.savedHideGui = null;
      }
   }

   // prepareCullFrustum is not called from renderLevel on 1.21.8; hook the method itself.
   @Inject(method = "prepareCullFrustum", at = @At("RETURN"))
   private void captureCullFrustum(
      net.minecraft.world.phys.Vec3 cameraPosition, Matrix4f modelViewMatrix, Matrix4f projectionMatrix, CallbackInfo callback
   ) {
      RotationManager.setFrustum(this.cullingFrustum);
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void initializeFramebufferStacks(CallbackInfo callback) {
      this.entityOutlineTargetStack = new ObjectArrayList<>();
      this.entityOutlineHandleStack = new ObjectArrayList<>();
   }

   @Override
   public void cnclient$pushFramebuffer(RenderTarget renderTarget) {
      this.entityOutlineTargetStack.push(this.entityOutlineTarget);
      this.entityOutlineTarget = renderTarget;
      this.entityOutlineHandleStack.push(this.targets.entityOutline);
      this.targets.entityOutline = () -> renderTarget;
   }

   @Override
   public void cnclient$popFramebuffer() {
      this.entityOutlineTarget = this.entityOutlineTargetStack.pop();
      this.targets.entityOutline = this.entityOutlineHandleStack.pop();
   }
}
//#endif
//#else
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
import dev.tealaxdev.china.client.modules.render.ChamsModule;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.LevelRendererFramebufferAccess;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.managers.RenderTargetRegistry;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.IrisShaderBridge;
import dev.tealaxdev.china.client.render.EntityRenderStateAccess;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.events.BlockOutlineRenderEvent;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.SkyboxModule;
import dev.tealaxdev.china.client.modules.render.ViewClipModule;
import it.unimi.dsi.fastutil.Stack;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.WeatherEffectRenderer;
//#if MC_1_21_11
//#else
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
//#endif
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.fog.FogRenderer.FogMode;
//#if MC_1_21_11
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.state.LevelRenderState;
import net.minecraft.client.renderer.state.WeatherRenderState;
//#else
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
//#endif
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
//#if MC_1_21_11
import org.joml.Matrix4f;
//#else
import org.joml.Matrix4fc;
//#endif
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin implements LevelRendererFramebufferAccess {
//#if MC_1_21_11
   private static final ViewClipModule viewClip = ClientContext.getModule(ViewClipModule.class);
   private static final AmbienceModule ambienceModule = ClientContext.getModule(AmbienceModule.class);
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static final FreecamModule freecam = ClientContext.getModule(FreecamModule.class);
   private static final SkyboxModule skyboxModule = ClientContext.getModule(SkyboxModule.class);
   private static final ChamsModule chamsModule = ClientContext.getModule(ChamsModule.class);
//#else
   @Unique
   private static ViewClipModule getViewClip() {
      return ClientContext.getModule(ViewClipModule.class);
   }

   @Unique
   private static AmbienceModule getAmbience() {
      AmbienceModule instance = AmbienceModule.getInstance();
      return instance != null ? instance : ClientContext.getModule(AmbienceModule.class);
   }

   @Unique
   private static NoRenderModule getNoRender() {
      return ClientContext.getModule(NoRenderModule.class);
   }

   @Unique
   private static FreecamModule getFreecam() {
      return ClientContext.getModule(FreecamModule.class);
   }

   @Unique
   private static SkyboxModule getSkybox() {
      return ClientContext.getModule(SkyboxModule.class);
   }

   @Unique
   private static ChamsModule getChams() {
      return ClientContext.getModule(ChamsModule.class);
   }

//#endif
   @Unique
   private PoseStack worldPoseStack;
   @Unique
   private AtomicBoolean savedHideGui;
//#if MC_26_2
//#else
   @Shadow
   @Nullable
   private ClientLevel level;
//#endif
   // Final since 26.2; pushFramebuffer swaps it, so Mixin has to strip the flag.
   @org.spongepowered.asm.mixin.Mutable
   @Shadow
   @Nullable
   private RenderTarget entityOutlineTarget;
   @Shadow
   @Final
   private LevelTargetBundle targets;
   @Unique
   private Stack<RenderTarget> entityOutlineTargetStack;
   @Unique
   private Stack<ResourceHandle<RenderTarget>> entityOutlineHandleStack;

//#if MC_1_21_11
   // Mojang leaves the weather render pass lambda unnamed.
//#else
   // The weather render pass executor is the lambda body registered on addWeatherPass.
//#endif
   @WrapWithCondition(
//#if MC_1_21_11
      method = "method_62216(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;IF)V",
//#else
      method = "lambda$addWeatherPass$0(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;I)V",
//#endif
      at = @At(
         value = "INVOKE",
//#if MC_1_21_11
         target = "Lnet/minecraft/client/renderer/WeatherEffectRenderer;render(Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/state/WeatherRenderState;)V"
//#else
         target = "Lnet/minecraft/client/renderer/WeatherEffectRenderer;render(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/state/level/WeatherRenderState;)V"
//#endif
      )
   )
   private boolean shouldRenderWeather(
//#if MC_1_21_11
      WeatherEffectRenderer weatherRenderer, MultiBufferSource buffers, Vec3 cameraPosition, WeatherRenderState weatherState
//#else
      WeatherEffectRenderer weatherRenderer, Vec3 cameraPosition, WeatherRenderState weatherState
//#endif
   ) {
//#if MC_1_21_11
      return !ambienceModule.isToggled()
         || !ambienceModule.worldWeatherSetting.getValue()
         || ambienceModule.weatherSetting.getValue()
//#else
      AmbienceModule ambience = getAmbience();
      return ambience == null
         || !ambience.isToggled()
         || ambience.worldWeatherSetting == null
         || !ambience.worldWeatherSetting.getValue()
         || ambience.weatherSetting == null
         || ambience.weatherSetting.getValue()
//#endif
            != AmbienceModule.WeatherChoice.CLEAR;
   }

//#if MC_26_2
   @Inject(method = "render", at = @At("RETURN"))
//#else
   @Inject(method = "renderLevel", at = @At("RETURN"))
//#endif
   private void renderWorldEvents(
      GraphicsResourceAllocator allocator,
      DeltaTracker deltaTracker,
      boolean renderFlag1,
//#if MC_1_21_11
      Camera camera,
      Matrix4f inputMatrix1,
      Matrix4f inputMatrix2,
      Matrix4f inputMatrix3,
//#else
      CameraRenderState cameraState,
      Matrix4fc inputMatrix,
//#endif
      GpuBufferSlice inputBuffer,
      Vector4f inputColor,
      boolean renderFlag2,
//#if MC_1_21_11
//#else
//#if MC_26_2
//#else
      ChunkSectionsToRender chunkSections,
//#endif
//#endif
      CallbackInfo callback
   ) {
      PoseStack poses = new PoseStack();
      float partialTick = RenderUtils.getPartialTick();
      GpuBufferSlice previousFog = RenderSystem.getShaderFog();
      RenderSystem.setShaderFog(
         ClientAccess.mc().gameRenderer
            .fogRenderer
            .getBuffer(FogMode.NONE)
      );
      poses.pushPose();
      RenderUtils.applyCameraRotation(poses);
      WorldRenderEvent.BeforeDepthClear beforeDepthEvent = WorldRenderEvent.BeforeDepthClear.create(
         poses, partialTick
      );
      ClientAccess.eventBus.post(
         beforeDepthEvent
      );
      RenderUtils.clearDepth(
         ClientAccess.mc().getMainRenderTarget()
      );
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
      WorldRenderEvent.Main mainEvent = WorldRenderEvent.Main.create(
         poses, partialTick
      );
      ClientAccess.eventBus.post(
         mainEvent
      );
      RenderUtils.clearDepth(
         ClientAccess.mc().getMainRenderTarget()
      );
      WorldRenderEvent.Overlay overlayEvent = WorldRenderEvent.Overlay.create(
         poses, partialTick
      );
      ClientAccess.eventBus.post(
         overlayEvent
      );
      poses.popPose();
      RenderSystem.setShaderFog(previousFog);
   }

//#if MC_1_21_11
   // Mojang leaves the world render pass lambda unnamed.
//#else
   // The world render pass executor is the lambda body registered on addMainPass.
//#endif
//#if MC_26_2
   // 26.2 restructured the main-pass lambda and removed RenderBuffers.bufferSource().
//#else
   @Inject(
//#if MC_1_21_11
      method = "method_62214(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/client/renderer/state/LevelRenderState;Lnet/minecraft/util/profiling/ProfilerFiller;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;ZLcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;)V",
//#else
      method = "lambda$addMainPass$0(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/client/renderer/state/level/LevelRenderState;Lnet/minecraft/util/profiling/ProfilerFiller;Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;ZLorg/joml/Matrix4fc;)V",
//#endif
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderBuffers;bufferSource()Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;", shift = Shift.BEFORE)
   )
//#endif
   private void postBeforeBufferSourceEvent(
      GpuBufferSlice inputBuffer,
      LevelRenderState renderState,
      ProfilerFiller profiler,
//#if MC_1_21_11
      Matrix4f inputMatrix,
//#else
//#if MC_26_2
//#else
      ChunkSectionsToRender chunkSections,
//#endif
//#endif
      ResourceHandle firstTarget,
      ResourceHandle secondTarget,
//#if MC_1_21_11
      boolean renderFlag,
//#else
//#endif
      ResourceHandle thirdTarget,
      ResourceHandle fourthTarget,
//#if MC_1_21_11
//#else
      ResourceHandle fifthTarget,
      boolean renderFlag,
      Matrix4fc inputMatrix,
//#endif
      CallbackInfo callback,
      @Local PoseStack poses
   ) {
      WorldRenderEvent.BeforeBufferSource event = WorldRenderEvent.BeforeBufferSource.create(
         poses, RenderUtils.getPartialTick()
      );
      ClientAccess.eventBus.post(
         event
      );
   }

//#if MC_26_2
   @Inject(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/LevelRenderer;addMainPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/client/renderer/state/level/LevelRenderState;Lnet/minecraft/util/profiling/ProfilerFiller;Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;)V",
         shift = Shift.BEFORE
      )
   )
//#else
   @Inject(
      method = "renderLevel",
      at = @At(
         value = "INVOKE",
//#if MC_1_21_11
         target = "Lnet/minecraft/client/renderer/LevelRenderer;addMainPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/renderer/culling/Frustum;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;ZLnet/minecraft/client/renderer/state/LevelRenderState;Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
//#else
         target = "Lnet/minecraft/client/renderer/LevelRenderer;addMainPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/renderer/culling/Frustum;Lorg/joml/Matrix4fc;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;ZLnet/minecraft/client/renderer/state/level/LevelRenderState;Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/util/profiling/ProfilerFiller;Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;)V",
//#endif
         shift = Shift.BEFORE
      )
   )
//#endif
   private void addSkyShaderPass(
      GraphicsResourceAllocator allocator,
      DeltaTracker deltaTracker,
      boolean renderFlag1,
//#if MC_1_21_11
      Camera camera,
      Matrix4f inputMatrix1,
      Matrix4f inputMatrix2,
      Matrix4f inputMatrix3,
//#else
      CameraRenderState cameraState,
      Matrix4fc inputMatrix,
//#endif
      GpuBufferSlice inputBuffer,
      Vector4f inputColor,
      boolean renderFlag2,
//#if MC_1_21_11
//#else
//#if MC_26_2
//#else
      ChunkSectionsToRender chunkSections,
//#endif
//#endif
      CallbackInfo callback,
      @Local FrameGraphBuilder frameGraph
   ) {
//#if MC_1_21_11
      if (skyboxModule.isToggled()
         && skyboxModule.shaderSetting.getValue()) {
         FramePass skyFramePass = frameGraph.addPass("sky_cnclient");
//#else
      SkyboxModule skybox = getSkybox();
      if (skybox != null
         && skybox.isToggled()
         && skybox.shaderSetting != null
         && skybox.shaderSetting.getValue()) {
         FramePass skyFramePass = frameGraph.addPass("sky_zio");
//#endif
         this.targets.main = skyFramePass.readsAndWrites(this.targets.main);
         skyFramePass.executes(
            () -> {
//#if MC_1_21_11
               if (ClientContext.shaderRegistry != null) {
                  ClientContext.shaderRegistry.render("sky", skyboxModule::drawShaderQuad);
               }
//#else
               if (ClientContext.shaderRegistry != null) {
                  ClientContext.shaderRegistry.render("sky", skybox::drawShaderQuad);
               }
//#endif
               RenderUtils.INSTANCE
                  .fillRect(
                     this.worldPoseStack, 0.0F, 0.0F, 1.0F, 1.0F, 0
                  );
            }
         );
      }
   }

//#if MC_1_21_11
   // Mojang leaves the world render pass lambda unnamed.
//#else
   // The world render pass executor is the lambda body registered on addMainPass.
//#endif
//#if MC_26_2
   // 26.2 removed LevelRenderer.renderBlockOutline.
//#else
   @WrapWithCondition(
//#if MC_1_21_11
      method = "method_62214(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/client/renderer/state/LevelRenderState;Lnet/minecraft/util/profiling/ProfilerFiller;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;ZLcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;)V",
//#else
      method = "lambda$addMainPass$0(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/client/renderer/state/level/LevelRenderState;Lnet/minecraft/util/profiling/ProfilerFiller;Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;ZLorg/joml/Matrix4fc;)V",
//#endif
      at = @At(
         value = "INVOKE",
//#if MC_1_21_11
         target = "Lnet/minecraft/client/renderer/LevelRenderer;renderBlockOutline(Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lcom/mojang/blaze3d/vertex/PoseStack;ZLnet/minecraft/client/renderer/state/LevelRenderState;)V"
//#else
         target = "Lnet/minecraft/client/renderer/LevelRenderer;renderBlockOutline(Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lcom/mojang/blaze3d/vertex/PoseStack;ZLnet/minecraft/client/renderer/state/level/LevelRenderState;)V"
//#endif
      )
   )
//#endif
   private boolean shouldRenderBlockOutline(
      LevelRenderer renderer, BufferSource bufferSource, PoseStack poseStack, boolean translucent, LevelRenderState renderState
   ) {
      if (!(ClientAccess.mc().hitResult instanceof BlockHitResult)) {
         return true;
      }

      BlockPos blockPos = ((BlockHitResult)ClientAccess.mc().hitResult)
         .getBlockPos();
      BlockOutlineRenderEvent event = new BlockOutlineRenderEvent(
         poseStack, null, blockPos, ClientAccess.mc().level.getBlockState(blockPos)
      );
      ClientAccess.eventBus.post(
         event
      );
      return !event.isCancelled();
   }

//#if MC_1_21_11
   @Inject(method = "doesMobEffectBlockSky", at = @At("HEAD"), cancellable = true)
   private void suppressSkyBlindness(
      Camera camera, CallbackInfoReturnable<Boolean> callback
   ) {
      if (noRenderModule.isToggled()
         && noRenderModule.blindnessSetting.getValue()) {
         // doesMobEffectBlockSky(Camera) returns a primitive boolean; a null
         // Boolean is unboxed by Mixin and throws every frame while active.
         callback.setReturnValue(false);
      }
   }
//#else
//#endif

//#if MC_1_21_11
   @ModifyExpressionValue(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z"))
//#else
   // 26.1.2: la instruccion LocalPlayer.isSpectator()Z ya no ocurre en renderLevel;
   // el cuerpo migro a update(Camera) que decide el culling de terreno.
//#if MC_26_2
   // 26.2 removed LevelRenderer.update; the spectator check moved out of the renderer.
//#else
   @ModifyExpressionValue(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z"))
//#endif
//#endif
   private boolean applyCameraSpectatorOverride(boolean originalSpectator) {
//#if MC_1_21_11
      return freecam.isToggled()
         || (viewClip.isToggled() && ClientAccess.mc().gameRenderer.getMainCamera().isDetached())
         || originalSpectator;
//#else
      FreecamModule freecam = getFreecam();
      ViewClipModule viewClip = getViewClip();
      boolean freecamActive = freecam != null && freecam.isToggled();
      boolean viewClipActive = viewClip != null && viewClip.isToggled()
         && ClientAccess.mc().gameRenderer != null
         && ClientAccess.mc().gameRenderer.getMainCamera() != null
         && ClientAccess.mc().gameRenderer.getMainCamera().isDetached();
      return freecamActive || viewClipActive || originalSpectator;
//#endif
   }

//#if MC_26_2
   @Inject(
      method = "lambda$addMainPass$0",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;executeSolid()V")
   )
   private void cnclient$postBeforeBufferSource(CallbackInfo callback) {
      RenderUtils.keepWorldDepth = true;
      try {
         ClientAccess.eventBus.post(
            WorldRenderEvent.BeforeBufferSource.create(new PoseStack(), RenderUtils.getPartialTick())
         );
      } finally {
         RenderUtils.keepWorldDepth = false;
      }
   }

   @Inject(method = "submitBlockOutline", at = @At("HEAD"), cancellable = true)
   private void cnclient$postBlockOutline(
      PoseStack poses,
      net.minecraft.client.renderer.SubmitNodeCollector collector,
      LevelRenderState renderState,
      CallbackInfo callback
   ) {
      if (!this.shouldRenderBlockOutline(null, null, poses, false, renderState)) {
         callback.cancel();
      }
   }

   @org.spongepowered.asm.mixin.injection.ModifyArg(
      method = "lambda$render$0",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/CommandEncoder;clearColorAndDepthTextures(Lcom/mojang/blaze3d/textures/GpuTexture;Lorg/joml/Vector4fc;Lcom/mojang/blaze3d/textures/GpuTexture;D)V"),
      index = 1
   )
   private org.joml.Vector4fc cnclient$skyboxClearColor(org.joml.Vector4fc original) {
      int color = ARGB.colorFromFloat(original.w(), original.x(), original.y(), original.z());
      int replaced = this.applySkyboxBackgroundColor(color);
      return replaced == color ? original : ARGB.vector4fFromARGB32(replaced);
   }

   @ModifyArgs(
      method = "lambda$addSkyPass$0",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderFog(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V")
   )
   private void cnclient$skyFogSlice(Args arguments) {
      applySkyFogSlice(arguments);
   }
//#endif

//#if MC_26_2
   @Inject(method = "render", at = @At("HEAD"))
//#else
   @Inject(method = "renderLevel", at = @At("HEAD"))
//#endif
   private void captureWorldRenderState(
      GraphicsResourceAllocator allocator,
      DeltaTracker deltaTracker,
      boolean renderFlag1,
//#if MC_1_21_11
      Camera camera,
      Matrix4f inputMatrix1,
      Matrix4f inputMatrix2,
      Matrix4f inputMatrix3,
//#else
      CameraRenderState cameraState,
      Matrix4fc inputMatrix,
//#endif
      GpuBufferSlice inputBuffer,
      Vector4f inputColor,
      boolean renderFlag2,
//#if MC_1_21_11
//#else
//#if MC_26_2
//#else
      ChunkSectionsToRender chunkSections,
//#endif
//#endif
      CallbackInfo callback
   ) {
      RenderUtils.setPartialTick(deltaTracker.getGameTimeDeltaPartialTick(false));
      this.worldPoseStack = new PoseStack();
   }

//#if MC_1_21_11
   // Mojang leaves the background color render pass lambda unnamed.
   @ModifyExpressionValue(method = "method_62218(Lorg/joml/Vector4f;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;colorFromFloat(FFFF)I"))
//#else
   // The clear background render pass executor is the lambda body registered in renderLevel.
//#if MC_26_2
   // 26.2 renamed the render lambda; its body no longer calls ARGB.colorFromFloat.
//#else
   @ModifyExpressionValue(method = "lambda$renderLevel$0(Lorg/joml/Vector4f;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;colorFromFloat(FFFF)I"))
//#endif
//#endif
   private int applySkyboxBackgroundColor(int originalColor) {
//#if MC_1_21_11
      return skyboxModule.isToggled()
            && skyboxModule.isCurrentDimensionEnabled()
//#else
      SkyboxModule skybox = getSkybox();
      return skybox != null
            && skybox.isToggled()
            && skybox.isCurrentDimensionEnabled()
            && skybox.backgroundSetting != null
//#endif
         ? ARGB.color(
            0,
//#if MC_1_21_11
            (skyboxModule.backgroundSetting.getValue())
//#else
            (skybox.backgroundSetting.getValue())
//#endif
               .hashCode()
         )
         : originalColor;
   }

//#if MC_1_21_11
   // Mojang leaves the sky render pass lambda unnamed.
//#else
   // The sky render pass executor is the lambda body registered on addSkyPass.
//#endif
//#if MC_26_2
   // 26.2 changed the sky pass lambda signature.
//#else
   @ModifyArgs(
//#if MC_1_21_11
      method = "method_62215(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/client/renderer/state/SkyRenderState;Lnet/minecraft/client/renderer/SkyRenderer;)V",
//#else
      method = "lambda$addSkyPass$0(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lnet/minecraft/client/renderer/state/level/SkyRenderState;Lnet/minecraft/client/renderer/SkyRenderer;)V",
//#endif
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderFog(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V")
   )
//#endif
   private static void applySkyFogSlice(Args arguments) {
//#if MC_1_21_11
      if (skyboxModule.isToggled()
         && skyboxModule.splitFogSetting.getValue()
         && skyboxModule.isCurrentDimensionEnabled()) {
//#else
      SkyboxModule skybox = getSkybox();
      if (skybox != null
         && skybox.isToggled()
         && skybox.splitFogSetting != null
         && skybox.splitFogSetting.getValue()
         && skybox.isCurrentDimensionEnabled()) {
//#endif
         arguments.set(
            0,
//#if MC_1_21_11
            skyboxModule.getSkySlice()
//#else
            skybox.getSkySlice()
//#endif
         );
      }
   }

   @WrapWithCondition(
      method = "submitEntities",
      at = @At(
         value = "INVOKE",
//#if MC_1_21_11
         target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/client/renderer/state/CameraRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V"
//#else
         target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/client/renderer/state/level/CameraRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V"
//#endif
      )
   )
   private boolean shouldSubmitVisibleEntity(
      EntityRenderDispatcher dispatcher, EntityRenderState renderState, CameraRenderState cameraState, double x, double y, double z, PoseStack poses, SubmitNodeCollector collector
   ) {
      Entity entity = EntityRenderStateAccess.getEntity(renderState);
//#if MC_1_21_11
      return (
            !noRenderModule.entitiesSetting.getValue()
               || entity == null
               || !noRenderModule.shouldHideEntity(entity)
         )
         && (entity == null || !chamsModule.shouldRenderThroughWalls(
            entity
         ));
//#else
      NoRenderModule noRender = getNoRender();
      ChamsModule chams = getChams();
      boolean hide = noRender != null && entity != null && noRender.entitiesSetting != null && noRender.entitiesSetting.getValue() && noRender.shouldHideEntity(entity);
      boolean chamsWall = chams != null && entity != null && chams.shouldRenderThroughWalls(entity);
      return !hide && !chamsWall;
//#endif
   }

   @Inject(method = "resize", at = @At("HEAD"))
   private void resizeClientRenderTargets(int width, int height, CallbackInfo callback) {
      RenderTargetRegistry.resizeRenderTargets(width, height);
   }

//#if MC_26_2
   // 26.2 renamed extractVisibleEntities (entities are submitted from render).
//#else
   @ModifyExpressionValue(method = "extractVisibleEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;isDetached()Z"))
//#endif
   private boolean applyFreecamDetachedCamera(boolean originalDetached) {
//#if MC_1_21_11
      return freecam.isToggled() || originalDetached;
//#else
      FreecamModule freecam = getFreecam();
      return (freecam != null && freecam.isToggled()) || originalDetached;
//#endif
   }

   @Inject(method = "addWeatherPass", at = @At("HEAD"))
   private void beginWeatherPassColor(
      FrameGraphBuilder frameGraph, GpuBufferSlice fogBuffer, CallbackInfo callback
   ) {
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 0.25F);
   }

   @Inject(method = "addWeatherPass", at = @At("TAIL"))
   private void resetWeatherPassColor(
      FrameGraphBuilder frameGraph, GpuBufferSlice fogBuffer, CallbackInfo callback
   ) {
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

//#if MC_1_21_11
//#else
   // 26.1.2: las lecturas de EnvironmentAttributeProbe.getValue migraron de renderLevel
   // a extractLevel (CLOUD_COLOR ordinal 0, CLOUD_HEIGHT ordinal 1).
//#endif
//#if MC_26_2
   // 26.2 removed LevelRenderer.extractLevel.
//#else
   @ModifyExpressionValue(
//#if MC_1_21_11
      method = "renderLevel",
//#else
      method = "extractLevel",
//#endif
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/EnvironmentAttributeProbe;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;F)Ljava/lang/Object;", ordinal = 1)
   )
//#endif
   private Object applyCloudHeight(Object originalHeight) {
//#if MC_1_21_11
      return skyboxModule.getCloudHeight((Float)originalHeight);
//#else
      SkyboxModule skybox = getSkybox();
      return skybox != null ? skybox.getCloudHeight((Float)originalHeight) : originalHeight;
//#endif
   }

//#if MC_26_2
   // 26.2 removed LevelRenderer.extractLevel.
//#else
   @ModifyExpressionValue(
//#if MC_1_21_11
      method = "renderLevel",
//#else
      method = "extractLevel",
//#endif
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/EnvironmentAttributeProbe;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;F)Ljava/lang/Object;", ordinal = 0)
   )
//#endif
   private Object applyCloudColor(Object originalColor) {
//#if MC_1_21_11
      return skyboxModule.isToggled()
            && skyboxModule.cloudsSetting.getValue()
         ? (skyboxModule.cloudsColorSetting.getValue())
//#else
      SkyboxModule skybox = getSkybox();
      return skybox != null
            && skybox.isToggled()
            && skybox.cloudsSetting != null
            && skybox.cloudsSetting.getValue()
            && skybox.cloudsColorSetting != null
         ? (skybox.cloudsColorSetting.getValue())
//#endif
            .hashCode()
         : originalColor;
   }

//#if MC_26_2
   @Inject(method = "render", at = @At("HEAD"))
//#else
   @Inject(method = "renderLevel", at = @At("HEAD"))
//#endif
   private void hideGuiForFreecamHands(
      GraphicsResourceAllocator allocator,
      DeltaTracker deltaTracker,
      boolean renderFlag1,
//#if MC_1_21_11
      Camera camera,
      Matrix4f inputMatrix1,
      Matrix4f inputMatrix2,
      Matrix4f inputMatrix3,
//#else
      CameraRenderState cameraState,
      Matrix4fc inputMatrix,
//#endif
      GpuBufferSlice inputBuffer,
      Vector4f inputColor,
      boolean renderFlag2,
//#if MC_1_21_11
//#else
//#if MC_26_2
//#else
      ChunkSectionsToRender chunkSections,
//#endif
//#endif
      CallbackInfo callback
   ) {
//#if MC_1_21_11
      if (freecam.shouldHideHands()
//#else
      FreecamModule freecam = getFreecam();
      if (freecam != null
         && freecam.shouldHideHands()
//#endif
         && IrisShaderBridge.isHandRendererAvailable()) {
         this.savedHideGui = new AtomicBoolean();
         this.savedHideGui
            .setPlain(ClientAccess.mc().options.hideGui);
         //#if MC_26_2
         if (!ClientAccess.mc().gui.hud.isHidden()) {
            ClientAccess.mc().gui.hud.toggle();
         }
         //#else
         ClientAccess.mc().options.hideGui = true;
         //#endif
      }
   }

//#if MC_26_2
   @Inject(method = "render", at = @At("RETURN"))
//#else
   @Inject(method = "renderLevel", at = @At("RETURN"))
//#endif
   private void restoreGuiAfterFreecamHands(
      GraphicsResourceAllocator allocator,
      DeltaTracker deltaTracker,
      boolean renderFlag1,
//#if MC_1_21_11
      Camera camera,
      Matrix4f inputMatrix1,
      Matrix4f inputMatrix2,
      Matrix4f inputMatrix3,
//#else
      CameraRenderState cameraState,
      Matrix4fc inputMatrix,
//#endif
      GpuBufferSlice inputBuffer,
      Vector4f inputColor,
      boolean renderFlag2,
//#if MC_1_21_11
//#else
//#if MC_26_2
//#else
      ChunkSectionsToRender chunkSections,
//#endif
//#endif
      CallbackInfo callback
   ) {
      // Restore whenever a value was captured at HEAD; the freecam toggle may
      // have changed mid-frame and must not strand hideGui = true.
      if (this.savedHideGui != null) {
         //#if MC_26_2
         if (ClientAccess.mc().gui.hud.isHidden() != this.savedHideGui.getPlain()) {
            ClientAccess.mc().gui.hud.toggle();
         }
         //#else
         ClientAccess.mc().options.hideGui = this.savedHideGui
            .getPlain();
         //#endif
         this.savedHideGui = null;
      }
   }

//#if MC_26_2
   @Inject(method = "render", at = @At("HEAD"))
//#else
   @Inject(
      method = "renderLevel",
//#if MC_1_21_11
      at = @At(
         value = "INVOKE_ASSIGN",
         target = "Lnet/minecraft/client/renderer/LevelRenderer;prepareCullFrustum(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/client/renderer/culling/Frustum;"
      )
//#else
      at = @At("HEAD")
//#endif
   )
//#endif
   private void captureCullFrustum(
      GraphicsResourceAllocator allocator,
      DeltaTracker deltaTracker,
      boolean renderFlag1,
//#if MC_1_21_11
      Camera camera,
      Matrix4f inputMatrix1,
      Matrix4f inputMatrix2,
      Matrix4f inputMatrix3,
//#else
      CameraRenderState cameraState,
      Matrix4fc inputMatrix,
//#endif
      GpuBufferSlice inputBuffer,
      Vector4f inputColor,
      boolean renderFlag2,
//#if MC_1_21_11
      CallbackInfo callback,
      @Local Frustum frustum
//#else
//#if MC_26_2
//#else
      ChunkSectionsToRender chunkSections,
//#endif
      CallbackInfo callback
//#endif
   ) {
//#if MC_1_21_11
      RotationManager.setFrustum(frustum);
//#else
      if (cameraState.cullFrustum != null) {
         RotationManager.setFrustum(cameraState.cullFrustum);
      }
//#endif
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void initializeFramebufferStacks(CallbackInfo callback) {
      this.entityOutlineTargetStack = new ObjectArrayList<>();
      this.entityOutlineHandleStack = new ObjectArrayList<>();
   }

   @Override
   public void cnclient$pushFramebuffer(RenderTarget renderTarget) {
      this.entityOutlineTargetStack.push(this.entityOutlineTarget);
      this.entityOutlineTarget = renderTarget;
      this.entityOutlineHandleStack.push(this.targets.entityOutline);
      this.targets.entityOutline = () -> renderTarget;
   }

   @Override
   public void cnclient$popFramebuffer() {
      this.entityOutlineTarget = this.entityOutlineTargetStack.pop();
      this.targets.entityOutline = this.entityOutlineHandleStack.pop();
   }
}
//#endif
