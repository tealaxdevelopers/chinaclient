//#if MC_1_21_8
//#if MC_1_21_5
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.utils.math.Vec3Utils;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.events.HudRenderEvent;
import dev.tealaxdev.china.client.render.GuiProjectionUtils;
import dev.tealaxdev.china.client.utils.LockUtils;
import dev.tealaxdev.china.client.modules.render.FreeLookModule;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.modules.player.NameProtectModule;
import dev.tealaxdev.china.client.modules.render.NoBobModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.ShaderModule;
import dev.tealaxdev.china.client.modules.render.ViewModelModule;
import dev.tealaxdev.china.client.modules.render.ZoomModule;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
   private static ZoomModule zoom = ClientContext.getModule(ZoomModule.class);
   private static NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static ShaderModule shader = ClientContext.getModule(ShaderModule.class);
   private static FreecamModule freecam = ClientContext.getModule(FreecamModule.class);
   private static FreeLookModule freelook = ClientContext.getModule(FreeLookModule.class);
   private static ViewModelModule viewmodel = ClientContext.getModule(ViewModelModule.class);
   private static NoBobModule noBob = ClientContext.getModule(NoBobModule.class);
   private static HUDModule hud = ClientContext.getModule(HUDModule.class);
   @Final
   @Shadow
   private Minecraft minecraft;
   private boolean pickingFromFreecam = false;

   @Shadow
   public abstract void pick(float partialTick);

   @ModifyExpressionValue(method = "bobView", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;sin(F)F"))
   private float invertViewBobSine(float originalSine) {
      return RenderUtils.isInverseViewBobbing() ? -originalSine : originalSine;
   }

   @ModifyExpressionValue(method = "bobView", at = @At(value = "INVOKE", target = "Ljava/lang/Math;abs(F)F"))
   private float invertViewBobMagnitude(float originalMagnitude) {
      return RenderUtils.isInverseViewBobbing() ? -originalMagnitude : originalMagnitude;
   }

   @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
   private void suppressHurtCamera(PoseStack poses, float partialTick, CallbackInfo callback) {
      if (noRenderModule.isToggled() && noRenderModule.hurtCamSetting.getValue()) {
         callback.cancel();
      }
   }

   @Inject(method = "displayItemActivation", at = @At("HEAD"), cancellable = true)
   private void suppressTotemActivation(ItemStack stack, CallbackInfo callback) {
      if (stack.getItem() == Items.TOTEM_OF_UNDYING && noRenderModule.isToggled() && noRenderModule.totemOverlaySetting.getValue()) {
         callback.cancel();
      }
   }

   @WrapOperation(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(FFF)F"), require = 0)
   private float suppressBlindnessInterpolation(float fraction, float start, float end, Operation<Float> original) {
      return noRenderModule.isToggled() && noRenderModule.blindnessSetting.getValue() ? 0.0F : Mth.lerp(fraction, start, end);
   }

   @WrapOperation(method = "renderLevel", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;setProjectionMatrix(Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/ProjectionType;)V"), require = 0)
   private void captureWorldProjectionMatrix(Matrix4f projectionMatrix, ProjectionType type, Operation<Void> original) {
      RenderUtils.WORLD_PROJECTION_MATRIX.set(projectionMatrix);
      original.call(projectionMatrix, type);
   }

   @WrapWithCondition(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;renderItemInHand(Lnet/minecraft/client/Camera;FLorg/joml/Matrix4f;)V"), require = 0)
   private boolean shouldRenderHands(GameRenderer renderer, Camera camera, float partialTick, Matrix4f matrix) {
      return !shader.isToggled() || !shader.handsSetting.getValue();
   }

   // bobView applies the walk bob through PoseStack.translate on every 1.21.x
   // version and has only two rotationDegrees calls (verified with javap).
   @WrapWithCondition(method = "bobView", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
   private boolean applyNoBobTranslation(PoseStack poseStack, float x, float y, float z) {
      if (!noBob.isToggled()) {
         return true;
      }

      float multiplier = noBob.multiplierSetting.getValue();
      if (multiplier == 0.0F) {
         return true;
      }

      poseStack.translate(x * multiplier, y * multiplier, z * multiplier);
      return false;
   }

   @ModifyReturnValue(method = "getFov", at = @At(value = "RETURN", ordinal = 1))
   private float applyZoomAndViewModelFov(float originalFov, @Local(argsOnly = true) boolean useFovSetting) {
      if (useFovSetting) {
         return originalFov;
      }
      float zoomScale = 1.0F - zoom.getZoomBlend();
      return viewmodel.isToggled() && viewmodel.viewModelFovSetting.getValue()
         ? (viewmodel.fovAmountSetting.getValue()).intValue() * zoomScale
         : originalFov * zoomScale;
   }

   @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
   private void prepareHandRendering(Camera camera, float partialTick, Matrix4f projectionMatrix, CallbackInfo callback, @Share("backupMatrix") LocalRef backupMatrix) {
      backupMatrix.set(new Matrix4f(projectionMatrix));
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, noRenderModule.getHandOpacity());
      if (viewmodel.isToggled() && viewmodel.lighterSetting.getValue()) {
         float handYaw = -95.0F;
         float handPitch = 45.0F;
         Quaternionf handRotation = new Quaternionf().rotationYXZ((float)Math.toRadians(180.0F - handYaw), (float)Math.toRadians(-handPitch), 0.0F).conjugate();
         projectionMatrix.set(new Matrix4f().rotation(handRotation));
      }
      if (freecam.shouldHideHands()) {
         callback.cancel();
      }
   }

   @Inject(method = "renderItemInHand", at = @At("RETURN"))
   private void restoreHandRendering(Camera camera, float partialTick, Matrix4f projectionMatrix, CallbackInfo callback, @Share("backupMatrix") LocalRef backupMatrix) {
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
      if (viewmodel.isToggled() && viewmodel.lighterSetting.getValue()) {
         projectionMatrix.set((Matrix4fc)backupMatrix.get());
      }
   }

   @ModifyExpressionValue(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;getPackedLightCoords(Lnet/minecraft/world/entity/Entity;F)I"))
   private int applyViewModelHandLight(int originalLight) {
      return viewmodel.isToggled() && viewmodel.lighterSetting.getValue() ? 15728864 : originalLight;
   }

   @Inject(method = "pick(F)V", at = @At("HEAD"), cancellable = true)
   private void applyCameraPicking(float partialTick, CallbackInfo callback) {
      if (freecam.isToggled() && this.minecraft.getCameraEntity() != null && !this.pickingFromFreecam) {
         callback.cancel();
         Entity cameraEntity = this.minecraft.getCameraEntity();
         double savedX = cameraEntity.getX();
         double savedY = cameraEntity.getY();
         double savedZ = cameraEntity.getZ();
         double savedPreviousX = cameraEntity.xo;
         double savedPreviousY = cameraEntity.yo;
         double savedPreviousZ = cameraEntity.zo;
         float savedYaw = cameraEntity.getYRot();
         float savedPitch = cameraEntity.getXRot();
         float savedPreviousYaw = cameraEntity.yRotO;
         float savedPreviousPitch = cameraEntity.xRotO;
         cameraEntity.xo = freecam.previousCameraPosition.x;
         cameraEntity.yo = freecam.previousCameraPosition.y - cameraEntity.getEyeHeight(cameraEntity.getPose());
         cameraEntity.zo = freecam.previousCameraPosition.z;
         cameraEntity.setYRot(freecam.cameraYaw);
         cameraEntity.setYHeadRot(freecam.cameraYaw);
         cameraEntity.setXRot(freecam.cameraPitch);
         cameraEntity.yRotO = freecam.previousCameraYaw;
         cameraEntity.xRotO = freecam.previousCameraPitch;
         this.pickingFromFreecam = true;
         try {
            LockUtils.runWithSharedLock(() -> {
               Vec3Utils.setComponents(
                  cameraEntity.position(),
                  freecam.cameraPosition.x,
                  freecam.cameraPosition.y - cameraEntity.getEyeHeight(cameraEntity.getPose()),
                  freecam.cameraPosition.z
               );
               this.pick(partialTick);
            });
         } finally {
            // A throw inside pick() must not leave the camera entity relocated
            // or pickingFromFreecam stuck true (which would disable freecam
            // picking for the rest of the session).
            this.pickingFromFreecam = false;
            Vec3Utils.setComponents(cameraEntity.position(), savedX, savedY, savedZ);
            cameraEntity.xo = savedPreviousX;
            cameraEntity.yo = savedPreviousY;
            cameraEntity.zo = savedPreviousZ;
            cameraEntity.setYRot(savedYaw);
            cameraEntity.setXRot(savedPitch);
            cameraEntity.yRotO = savedPreviousYaw;
            cameraEntity.xRotO = savedPreviousPitch;
         }
      }
      if (freelook.isToggled() && !freecam.isToggled()) {
         callback.cancel();
      }
   }

   // 1.21.5 renders the GUI immediately: the HUD events are posted straight into
   // the vanilla GuiGraphics, with no GuiRenderer / projection buffer swap.
   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", shift = Shift.BEFORE), require = 0)
   private void beforeVanillaHud(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callback, @Local GuiGraphics graphics) {
      PoseStack poses = GuiProjectionUtils.toPoseStack(graphics);
      if (ClientAccess.mc().level != null
         && !ClientAccess.mc().options.hideGui
         && !ClientAccess.mc().getDebugOverlay().showDebugScreen()) {
         HudRenderEvent.Before event = HudRenderEvent.Before.create(poses, graphics, RenderUtils.getPartialTick());
         ClientAccess.eventBus.post(event);
         GuiDrawUtils.flush();
      }
   }

   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;renderWithTooltip(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", shift = Shift.BEFORE), require = 0)
   private void beforeScreenRendering(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callback, @Local GuiGraphics graphics) {
      NameProtectModule.replacementBypassed = true;
      boolean drawHud;
      if (this.minecraft.screen instanceof ClientScreen clientScreen) {
         if (clientScreen.hasMenuParent()) {
            clientScreen.getParentScreen().renderWithTooltip(graphics, -99, -99, RenderUtils.getPartialTick());
         }
         drawHud = true;
      } else {
         drawHud = this.minecraft.screen != null;
      }
      if (drawHud) {
         RenderUtils.clearDepth(this.minecraft.getMainRenderTarget());
         this.renderClientHud(graphics);
      }
   }

   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;renderWithTooltip(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", shift = Shift.AFTER), require = 0)
   private void afterScreenRendering(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callback) {
      NameProtectModule.replacementBypassed = false;
   }

   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderSavingIndicator(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", shift = Shift.BEFORE), require = 0)
   private void renderHudWithoutScreen(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callback, @Local GuiGraphics graphics) {
      if (this.minecraft.screen == null) {
         RenderUtils.clearDepth(this.minecraft.getMainRenderTarget());
         this.renderClientHud(graphics);
      }
   }

   @Inject(method = "render", at = @At("HEAD"))
   private void updateFrameTimingAndChatHeight(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callback) {
      AmbienceModule.applyGammaOverrideFromRender();
      hud.updateChatInputHeight(ClientAccess.mc().screen instanceof ChatScreen ? 12.0F : 0.0F);
      if (ClientContext.frameTiming != null) {
         ClientContext.frameTiming.recordFrame();
      }
   }

   @Unique
   public void renderClientHud(GuiGraphics graphics) {
      if (ClientAccess.mc().level == null) {
         return;
      }
      // A screen (ClickGUI / HUD editor) that threw or closed mid-fade can leave the global
      // render alpha below 1, which RenderTypeColorMixin applies to every draw: the whole
      // HUD then looks washed out until a screen resets it. Always start from opaque white.
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
      boolean nameReplacementWasBypassed = NameProtectModule.replacementBypassed;
      if (nameReplacementWasBypassed) {
         NameProtectModule.replacementBypassed = false;
      }
      PoseStack poses = GuiProjectionUtils.toPoseStack(graphics);
      if (!ClientAccess.mc().options.hideGui
         && !ClientAccess.mc().getDebugOverlay().showDebugScreen()) {
         ClientAccess.eventBus.post(HudRenderEvent.create(poses, graphics, RenderUtils.getPartialTick()));
      }
      ClientAccess.eventBus.post(HudRenderEvent.Unconditional.create(poses, graphics, RenderUtils.getPartialTick()));
      GuiDrawUtils.flush();
      if (nameReplacementWasBypassed) {
         NameProtectModule.replacementBypassed = true;
      }
   }

   @Inject(
      method = "pick(Lnet/minecraft/world/entity/Entity;DDF)Lnet/minecraft/world/phys/HitResult;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;"
      ),
      cancellable = true
   )
   private void useBlockHitWhenEntityTraceIgnored(Entity entity, double blockRange, double entityRange, float partialTick, CallbackInfoReturnable<net.minecraft.world.phys.HitResult> callback, @Local net.minecraft.world.phys.HitResult blockHit) {
      if (ClientContext.getModule(dev.tealaxdev.china.client.modules.exploit.ReachModule.class).shouldIgnoreEntityTrace()) {
         callback.setReturnValue(blockHit);
      }
   }
}
//#else
package dev.tealaxdev.china.mixin;


import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.utils.math.Vec3Utils;
import dev.tealaxdev.china.client.managers.ShaderRegistry;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.events.HudRenderEvent;
import dev.tealaxdev.china.client.render.GuiProjectionUtils;
import dev.tealaxdev.china.client.utils.LockUtils;
import dev.tealaxdev.china.client.modules.render.FreeLookModule;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.modules.player.NameProtectModule;
import dev.tealaxdev.china.client.modules.render.NoBobModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.ShaderModule;
import dev.tealaxdev.china.client.modules.render.ViewModelModule;
import dev.tealaxdev.china.client.modules.render.ZoomModule;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.FogRenderer.FogMode;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
   private static ZoomModule zoom = ClientContext.getModule(ZoomModule.class);
   private static NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static ShaderModule shader = ClientContext.getModule(ShaderModule.class);
   private static FreecamModule freecam = ClientContext.getModule(FreecamModule.class);
   private static FreeLookModule freelook = ClientContext.getModule(FreeLookModule.class);
   private static ViewModelModule viewmodel = ClientContext.getModule(ViewModelModule.class);
   private static NoBobModule noBob = ClientContext.getModule(NoBobModule.class);
   private static HUDModule hud = ClientContext.getModule(HUDModule.class);
   @Unique
   private GuiGraphics hudGraphics;
   @Final
   @Shadow
   private Minecraft minecraft;
   @Shadow
   @Final
   public GuiRenderer guiRenderer;
   @Shadow
   @Final
   public FogRenderer fogRenderer;
   private boolean pickingFromFreecam = false;

   @Shadow
   public abstract void pick(float partialTick);

   @ModifyExpressionValue(method = "bobView", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;sin(F)F"))
   private float invertViewBobSine(float originalSine) {
      return RenderUtils.isInverseViewBobbing() ? -originalSine : originalSine;
   }

   @ModifyExpressionValue(method = "bobView", at = @At(value = "INVOKE", target = "Ljava/lang/Math;abs(F)F"))
   private float invertViewBobMagnitude(float originalMagnitude) {
      return RenderUtils.isInverseViewBobbing() ? -originalMagnitude : originalMagnitude;
   }

   @Inject(method = "<init>", at = @At("RETURN"))
   public void initializeShaderRegistry(
      Minecraft client, ItemInHandRenderer handRenderer, RenderBuffers renderBuffers, CallbackInfo callback
   ) {
      ClientContext.shaderRegistry = new ShaderRegistry();
   }

   @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
   private void suppressHurtCamera(
      PoseStack poses, float partialTick, CallbackInfo callback
   ) {
      if (noRenderModule.isToggled() && noRenderModule.hurtCamSetting.getValue()) {
         callback.cancel();
      }
   }

   @Inject(method = "displayItemActivation", at = @At("HEAD"), cancellable = true)
   private void suppressTotemActivation(ItemStack stack, CallbackInfo callback) {
      if (stack.getItem() == Items.TOTEM_OF_UNDYING && noRenderModule.isToggled() && noRenderModule.totemOverlaySetting.getValue()) {
         callback.cancel();
      }
   }

   @WrapOperation(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(FFF)F"), require = 0)
   private float suppressBlindnessInterpolation(
      float fraction, float start, float end, Operation original
   ) {
      return noRenderModule.isToggled() && noRenderModule.blindnessSetting.getValue() ? 0.0F : Mth.lerp(fraction, start, end);
   }

   // 1.21.5: the "level" popPush lives in GameRenderer.render(DeltaTracker, boolean),
   // which calls renderLevel(DeltaTracker) - not inside renderLevel itself, so the
   // former @Inject here never matched. The projection matrix is already captured
   // by the WrapOperation on RenderSystem.setProjectionMatrix above, which does
   // fire inside renderLevel (verified against 1.21.5 bytecode).

   @WrapWithCondition(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;renderItemInHand(FZLorg/joml/Matrix4f;)V"))
   private boolean shouldRenderHands(
      GameRenderer renderer, float partialTick, boolean ignoredHandFlag, Matrix4f projectionMatrix
   ) {
      return !shader.isToggled() || !shader.handsSetting.getValue();
   }

   // bobView applies the walk bob through PoseStack.translate on every 1.21.x
   // version and has only two rotationDegrees calls (verified with javap).
   @WrapWithCondition(method = "bobView", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
   private boolean applyNoBobTranslation(PoseStack poseStack, float x, float y, float z) {
      if (!noBob.isToggled()) {
         return true;
      }

      float multiplier = noBob.multiplierSetting.getValue();
      if (multiplier == 0.0F) {
         return true;
      }

      poseStack.translate(x * multiplier, y * multiplier, z * multiplier);
      return false;
   }

   @ModifyReturnValue(method = "getFov", at = @At(value = "RETURN", ordinal = 1))
   private float applyZoomAndViewModelFov(
      float originalFov, @Local(argsOnly = true) boolean useFovSetting
   ) {
      if (useFovSetting) {
         return originalFov;
      }

      float zoomScale = 1.0F - zoom.getZoomBlend();
      return viewmodel.isToggled() && viewmodel.viewModelFovSetting.getValue()
         ? (viewmodel.fovAmountSetting.getValue()).intValue() * zoomScale
         : originalFov * zoomScale;
   }

   @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
   private void prepareHandRendering(
      float partialTick, boolean ignoredHandFlag, Matrix4f projectionMatrix, CallbackInfo callback, @Share("backupMatrix") LocalRef backupMatrix
   ) {
      backupMatrix.set(new Matrix4f(projectionMatrix));
      RenderUtils.setRenderColor(
         1.0F,
         1.0F,
         1.0F,
         noRenderModule.getHandOpacity()
      );
      if (viewmodel.isToggled() && viewmodel.lighterSetting.getValue()) {
         float handYaw = -95.0F;
         float handPitch = 45.0F;
         Quaternionf handRotation = new Quaternionf().rotationYXZ((float)Math.toRadians(180.0F - handYaw), (float)Math.toRadians(-handPitch), 0.0F).conjugate();
         projectionMatrix.set(new Matrix4f().rotation(handRotation));
      }

      if (freecam.shouldHideHands()) {
         callback.cancel();
      }
   }

   @Inject(method = "renderItemInHand", at = @At("RETURN"))
   private void restoreHandRendering(
      float partialTick, boolean ignoredHandFlag, Matrix4f projectionMatrix, CallbackInfo callback, @Share("backupMatrix") LocalRef backupMatrix
   ) {
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
      if (viewmodel.isToggled() && viewmodel.lighterSetting.getValue()) {
         projectionMatrix.set((Matrix4fc)backupMatrix.get());
      }
   }

   @ModifyExpressionValue(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;getPackedLightCoords(Lnet/minecraft/world/entity/Entity;F)I"))
   private int applyViewModelHandLight(int originalLight) {
      return viewmodel.isToggled() && viewmodel.lighterSetting.getValue()
         ? 15728864
         : originalLight;
   }

   @WrapWithCondition(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderScreenEffect(ZF)V"))
   private boolean shouldRenderScreenEffects(
       ScreenEffectRenderer renderer, boolean ignoredEffectFlag, float partialTick
   ) {
      return ClientContext.shaderRegistry == null || !ClientContext.shaderRegistry.renderingIntoTarget;
   }

   @Inject(method = "pick", at = @At("HEAD"), cancellable = true)
   private void applyCameraPicking(float partialTick, CallbackInfo callback) {
      if (freecam.isToggled()
         && this.minecraft.getCameraEntity() != null
         && !this.pickingFromFreecam) {
         callback.cancel();
         Entity cameraEntity = this.minecraft.getCameraEntity();
         double savedX = cameraEntity.getX();
         double savedY = cameraEntity.getY();
         double savedZ = cameraEntity.getZ();
         double savedPreviousX = cameraEntity.xo;
         double savedPreviousY = cameraEntity.yo;
         double savedPreviousZ = cameraEntity.zo;
         float savedYaw = cameraEntity.getYRot();
         float savedPitch = cameraEntity.getXRot();
         float savedPreviousYaw = cameraEntity.yRotO;
         float savedPreviousPitch = cameraEntity.xRotO;
         cameraEntity.xo = freecam.previousCameraPosition.x;
         cameraEntity.yo = freecam.previousCameraPosition.y
            - cameraEntity.getEyeHeight(cameraEntity.getPose());
         cameraEntity.zo = freecam.previousCameraPosition.z;
         cameraEntity.setYRot(freecam.cameraYaw);
         cameraEntity.setYHeadRot(freecam.cameraYaw);
         cameraEntity.setXRot(freecam.cameraPitch);
         cameraEntity.yRotO = freecam.previousCameraYaw;
         cameraEntity.xRotO = freecam.previousCameraPitch;
         this.pickingFromFreecam = true;
         try {
            LockUtils.runWithSharedLock(
               () -> {
                  Vec3Utils.setComponents(
                     cameraEntity.position(),
                     freecam.cameraPosition.x,
                     freecam.cameraPosition.y
                        - cameraEntity.getEyeHeight(cameraEntity.getPose()),
                     freecam.cameraPosition.z
                  );
                  this.pick(partialTick);
               });
         } finally {
            // A throw inside pick() must not leave the camera entity relocated
            // or pickingFromFreecam stuck true (which would disable freecam
            // picking for the rest of the session).
            this.pickingFromFreecam = false;
            Vec3Utils.setComponents(
               cameraEntity.position(), savedX, savedY, savedZ
            );
            cameraEntity.xo = savedPreviousX;
            cameraEntity.yo = savedPreviousY;
            cameraEntity.zo = savedPreviousZ;
            cameraEntity.setYRot(savedYaw);
            cameraEntity.setXRot(savedPitch);
            cameraEntity.yRotO = savedPreviousYaw;
            cameraEntity.xRotO = savedPreviousPitch;
         }
      }

      if (freelook.isToggled() && !freecam.isToggled()) {
         callback.cancel();
      }
   }

   @Inject(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;renderWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", shift = Shift.BEFORE)
   )
   private void beforeScreenRendering(
      DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callback, @Local GuiGraphics graphics
   ) {
      NameProtectModule.replacementBypassed = true;
      boolean manageProjection;
      if (this.minecraft.screen instanceof ClientScreen clientScreen) {
         if (clientScreen.hasMenuParent()) {
            clientScreen.getParentScreen()
               .renderWithTooltipAndSubtitles(
                  graphics,
                  -99,
                  -99,
                  RenderUtils.getPartialTick()
               );
         }
         manageProjection = false;
      } else if (this.minecraft.screen != null) {
         manageProjection = true;
      } else {
         return;
      }
      this.guiRenderer.render(this.fogRenderer.getBuffer(FogMode.NONE));
      this.guiRenderer.incrementFrameNumber();
      RenderUtils.clearDepth(this.minecraft.getMainRenderTarget());
      if (!manageProjection) {
         GuiProjectionUtils.beginGuiProjection();
      }
      this.renderClientHud(graphics, manageProjection);
   }

   @Inject(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;renderWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", shift = Shift.AFTER)
   )
   private void afterScreenRendering(
      DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callback
   ) {
      NameProtectModule.replacementBypassed = false;
      if (this.minecraft.screen instanceof ClientScreen) {
         GuiProjectionUtils.restoreProjection();
      }
   }

   @ModifyExpressionValue(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getOverlay()Lnet/minecraft/client/gui/screens/Overlay;", ordinal = 0)
   )
   private Overlay captureHudGraphics(
      Overlay overlay, @Local GuiGraphics graphics
   ) {
      this.hudGraphics = graphics;
      PoseStack poses = GuiProjectionUtils.toPoseStack(graphics);
      if (ClientAccess.mc().level != null
         && !ClientAccess.mc().options.hideGui
         && !ClientAccess.mc().debugEntries.isOverlayVisible()) {
         GuiProjectionUtils.beginGuiProjection();
         HudRenderEvent.Before event = HudRenderEvent.Before.create(
            poses, graphics, RenderUtils.getPartialTick()
         );
         ClientAccess.eventBus.post(event);
         GuiDrawUtils.flush();
         GuiProjectionUtils.restoreProjection();
      }
      return overlay;
   }

   // 1.21.11: GuiRenderer.render(GpuBufferSlice) drains GuiRenderState and calls
   // renderState.reset() before returning. Anchoring the HUD at incrementFrameNumber
   // (which runs AFTER that call) put every queued HUD quad/glyph into a state that
   // was reset on the next frame, so the in-game HUD never reached the screen.
   // Draw BEFORE GuiRenderer.render instead, same stage as vanilla GUI submission.
   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V", shift = Shift.BEFORE))
   private void renderHudWithoutScreen(
      DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callback
   ) {
      if (this.minecraft.screen == null) {
         RenderUtils.clearDepth(this.minecraft.getMainRenderTarget());
         this.renderClientHud(
            this.hudGraphics, true
         );
      }
   }

   @Inject(method = "render", at = @At("HEAD"))
   private void updateFrameTimingAndChatHeight(
      DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callback
   ) {
      // Ambience fullbright is normally driven by the local player tick. When
      // the window loses focus that tick can stall (pause / dynamic_fps) while
      // rendering continues, leaving the lightmap gamma stale for a frame and
      // producing the periodic red flash on the Vulkan instance. Re-apply the
      // override here, once per rendered frame; it is an idempotent field write.
      AmbienceModule.applyGammaOverrideFromRender();
      hud.updateChatInputHeight(
         ClientAccess.mc().screen instanceof ChatScreen
            ? 12.0F
            : 0.0F
      );
      if (ClientContext.frameTiming != null) {
         ClientContext.frameTiming.recordFrame();
      }
   }

   @Unique
   public void renderClientHud(GuiGraphics graphics, boolean manageProjection) {
      if (ClientAccess.mc().level == null) {
         return;
      }
      // A screen (ClickGUI / HUD editor) that threw or closed mid-fade can leave the global
      // render alpha below 1, which RenderTypeColorMixin applies to every draw: the whole
      // HUD then looks washed out until a screen resets it. Always start from opaque white.
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
      boolean nameReplacementWasBypassed = NameProtectModule.replacementBypassed;
      if (nameReplacementWasBypassed) {
         NameProtectModule.replacementBypassed = false;
      }

      if (manageProjection) {
         GuiProjectionUtils.beginGuiProjection();
      }

      PoseStack poses = GuiProjectionUtils.toPoseStack(graphics);
      if (!ClientAccess.mc().options.hideGui
         && !ClientAccess.mc().debugEntries.isOverlayVisible()) {
         HudRenderEvent hudEvent = HudRenderEvent.create(
            poses, graphics, RenderUtils.getPartialTick()
         );
         ClientAccess.eventBus
            .post(hudEvent);
      }

      HudRenderEvent.Unconditional unconditionalEvent = HudRenderEvent.Unconditional.create(
         poses, graphics, RenderUtils.getPartialTick()
      );
      ClientAccess.eventBus
         .post(unconditionalEvent);
      GuiDrawUtils.flush();
      if (manageProjection) {
         GuiProjectionUtils.restoreProjection();
      }

      if (nameReplacementWasBypassed) {
         NameProtectModule.replacementBypassed = true;
      }
   }

   @org.spongepowered.asm.mixin.injection.Inject(
      method = "pick(Lnet/minecraft/world/entity/Entity;DDF)Lnet/minecraft/world/phys/HitResult;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;"
      ),
      cancellable = true
   )
   private void useBlockHitWhenEntityTraceIgnored(
      net.minecraft.world.entity.Entity entity, double blockRange, double entityRange, float partialTick, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.world.phys.HitResult> callback, @Local net.minecraft.world.phys.HitResult blockHit
   ) {
      if (ClientContext.getModule(dev.tealaxdev.china.client.modules.exploit.ReachModule.class).shouldIgnoreEntityTrace()) {
         callback.setReturnValue(blockHit);
      }
   }
}
//#endif
//#else
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.PoseStack;
//#if MC_1_21_11
//#else
import com.mojang.blaze3d.buffers.GpuBufferSlice;
//#endif
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.render.GuiDeferredDraws;
//#endif
import dev.tealaxdev.china.client.utils.math.Vec3Utils;
import dev.tealaxdev.china.client.managers.ShaderRegistry;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.events.HudRenderEvent;
import dev.tealaxdev.china.client.render.GuiProjectionUtils;
import dev.tealaxdev.china.client.utils.LockUtils;
import dev.tealaxdev.china.client.modules.render.FreeLookModule;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.modules.player.NameProtectModule;
import dev.tealaxdev.china.client.modules.render.NoBobModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.ShaderModule;
import dev.tealaxdev.china.client.modules.render.ViewModelModule;
import dev.tealaxdev.china.client.modules.render.ZoomModule;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.renderer.GameRenderer;
//#if MC_1_21_11
//#else
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.ModelManager;
//#endif
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
//#if MC_1_21_11
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
//#else
//#endif
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.FogRenderer.FogMode;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
//#if MC_26_2
public abstract class GameRendererMixin implements dev.tealaxdev.china.client.render.ClientHudHooks {
//#else
public abstract class GameRendererMixin {
//#endif
//#if MC_1_21_11
   private static ZoomModule zoom = ClientContext.getModule(ZoomModule.class);
   private static NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static ShaderModule shader = ClientContext.getModule(ShaderModule.class);
   private static FreecamModule freecam = ClientContext.getModule(FreecamModule.class);
   private static FreeLookModule freelook = ClientContext.getModule(FreeLookModule.class);
   private static ViewModelModule viewmodel = ClientContext.getModule(ViewModelModule.class);
   private static NoBobModule noBob = ClientContext.getModule(NoBobModule.class);
   private static HUDModule hud = ClientContext.getModule(HUDModule.class);
//#else
//#endif
   @Unique
//#if MC_1_21_11
   private GuiGraphics hudGraphics;
//#else
   private GuiGraphicsExtractor hudGraphics;
//#endif
   @Final
   @Shadow
   private Minecraft minecraft;
   @Shadow
   @Final
//#if MC_1_21_11
   public GuiRenderer guiRenderer;
//#else
   private GuiRenderer guiRenderer;
//#endif
   @Shadow
   @Final
//#if MC_1_21_11
   public FogRenderer fogRenderer;
//#else
   private FogRenderer fogRenderer;
//#endif
   @Unique
   private boolean pickingFromFreecam = false;

//#if MC_1_21_11
   @Shadow
   public abstract void pick(float partialTick);
//#else
   /**
    * MC 26.1.2: GameRenderer.pick(F) ya no existe; el picking se movio a
    * Minecraft.pick(F) y el hook (applyCameraPicking, con pickingFromFreecam)
    * se migro a MinecraftMixin.
    */
//#endif

   @ModifyExpressionValue(method = "bobView", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;sin(D)F"))
   private float invertViewBobSine(float originalSine) {
      return RenderUtils.isInverseViewBobbing() ? -originalSine : originalSine;
   }

   @ModifyExpressionValue(method = "bobView", at = @At(value = "INVOKE", target = "Ljava/lang/Math;abs(F)F"))
   private float invertViewBobMagnitude(float originalMagnitude) {
      return RenderUtils.isInverseViewBobbing() ? -originalMagnitude : originalMagnitude;
   }

//#if MC_26_2
   // 26.2: Minecraft.gameRenderer is still null while this constructor runs, and
   // the shader passes read it. MinecraftMixin creates the registry instead.
//#else
   @Inject(method = "<init>", at = @At("RETURN"))
   public void initializeShaderRegistry(CallbackInfo callback) {
      ClientContext.shaderRegistry = new ShaderRegistry();
   }
//#endif

   @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
   private void suppressHurtCamera(
//#if MC_1_21_11
      PoseStack poses, float partialTick, CallbackInfo callback
//#else
      CameraRenderState ignoredCameraState, PoseStack ignoredPoses, CallbackInfo callback
//#endif
   ) {
//#if MC_1_21_11
      if (noRenderModule.isToggled() && noRenderModule.hurtCamSetting.getValue()) {
//#else
      if (cnclient$GameRendererMixin$getNoRenderModule().isToggled() && cnclient$GameRendererMixin$getNoRenderModule().hurtCamSetting.getValue()) {
//#endif
         callback.cancel();
      }
   }

   @Inject(method = "displayItemActivation", at = @At("HEAD"), cancellable = true)
   private void suppressTotemActivation(ItemStack stack, CallbackInfo callback) {
//#if MC_1_21_11
      if (stack.getItem() == Items.TOTEM_OF_UNDYING && noRenderModule.isToggled() && noRenderModule.totemOverlaySetting.getValue()) {
//#else
      if (stack.getItem() == Items.TOTEM_OF_UNDYING && cnclient$GameRendererMixin$getNoRenderModule().isToggled() && cnclient$GameRendererMixin$getNoRenderModule().totemOverlaySetting.getValue()) {
//#endif
         callback.cancel();
      }
   }

   @WrapOperation(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(FFF)F"), require = 0)
   private float suppressBlindnessInterpolation(
//#if MC_1_21_11
      float fraction, float start, float end, Operation original
//#else
      float fraction, float start, float end, Operation<Float> original
//#endif
   ) {
//#if MC_1_21_11
      return noRenderModule.isToggled() && noRenderModule.blindnessSetting.getValue() ? 0.0F : Mth.lerp(fraction, start, end);
//#else
      return cnclient$GameRendererMixin$getNoRenderModule().isToggled() && cnclient$GameRendererMixin$getNoRenderModule().blindnessSetting.getValue() ? 0.0F : Mth.lerp(fraction, start, end);
//#endif
   }

//#if MC_1_21_11
   @Inject(
//#else
   // MC 26.1.2: renderLevel ya no tiene la ventana "matrices" con los mismos
   // locals. La matriz de proyeccion con view rotation aplicada es ahora el
   // argumento de ProjectionMatrixBuffer.getBuffer(Matrix4f) (unico overload
   // de ese tipo en renderLevel); capturarla ahi equivale al hook viejo que
   // tomaba el local 0 en el popPush "level".
   @WrapOperation(
//#endif
      method = "renderLevel",
//#if MC_1_21_11
      at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", args = "ldc=level")
//#else
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ProjectionMatrixBuffer;getBuffer(Lorg/joml/Matrix4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
      )
//#endif
   )
//#if MC_1_21_11
   private void captureWorldProjectionMatrix(
      DeltaTracker deltaTracker,
      CallbackInfo callback,
      @Local(ordinal = 0) Matrix4f projectionMatrix,
      @Local(ordinal = 1) Matrix4f unusedSecondMatrix,
      @Local(ordinal = 1) float unusedRenderFloat,
      @Local PoseStack poses
//#else
   private GpuBufferSlice captureWorldProjectionMatrix(
      ProjectionMatrixBuffer buffer, Matrix4f projectionMatrix, Operation<GpuBufferSlice> original
//#endif
   ) {
      RenderUtils.WORLD_PROJECTION_MATRIX.set(projectionMatrix);
//#if MC_1_21_11
//#else
      return original.call(buffer, projectionMatrix);
//#endif
   }

//#if MC_1_21_11
   @WrapWithCondition(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;renderItemInHand(FZLorg/joml/Matrix4f;)V"))
//#else
   @WrapWithCondition(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;renderItemInHand(Lnet/minecraft/client/renderer/state/level/CameraRenderState;FLorg/joml/Matrix4fc;)V"))
//#endif
   private boolean shouldRenderHands(
//#if MC_1_21_11
      GameRenderer renderer, float partialTick, boolean ignoredHandFlag, Matrix4f projectionMatrix
//#else
      GameRenderer renderer, CameraRenderState ignoredCameraState, float ignoredPartialTick, Matrix4fc ignoredProjectionMatrix
//#endif
   ) {
//#if MC_1_21_11
      return !shader.isToggled() || !shader.handsSetting.getValue();
//#else
      return !cnclient$GameRendererMixin$getShader().isToggled() || !cnclient$GameRendererMixin$getShader().handsSetting.getValue();
//#endif
   }

   @WrapWithCondition(method = "bobView", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
   private boolean applyNoBobTranslation(
      PoseStack poseStack, float x, float y, float z
   ) {
//#if MC_1_21_11
      NoBobModule module = noBob;
//#else
      NoBobModule module = cnclient$GameRendererMixin$getNoBob();
//#endif
      if (!module.isToggled()) {
         return true;
      }

      float multiplier = module.multiplierSetting.getValue();
      if (multiplier == 0.0F) {
         return true;
      }

      poseStack.translate(x * multiplier, y * multiplier, z * multiplier);
      return false;
   }

//#if MC_1_21_11
   @ModifyReturnValue(method = "getFov", at = @At(value = "RETURN", ordinal = 1))
   private float applyZoomAndViewModelFov(
      float originalFov, @Local(argsOnly = true) boolean useFovSetting
   ) {
      if (useFovSetting) {
         return originalFov;
      }
//#else
   /**
    * MC 26.1.2: GameRenderer.getFov(Camera, F, Z) ya no existe. El FOV fue
    * dividido en Camera.fov (mundo) y Camera.hudFov (manos/HUD 3D, calculado
    * por Camera.calculateHudFov). El antiguo call-site useFovSetting=false
    * (proyeccion de manos) es ahora Camera.hudFov, asi que el hook se migro
    * a CameraMixin sobre calculateHudFov.
    */
//#endif

//#if MC_1_21_11
      float zoomScale = 1.0F - zoom.getZoomBlend();
      return viewmodel.isToggled() && viewmodel.viewModelFovSetting.getValue()
         ? (viewmodel.fovAmountSetting.getValue()).intValue() * zoomScale
         : originalFov * zoomScale;
   }

//#else
//#endif
   @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
   private void prepareHandRendering(
//#if MC_1_21_11
      float partialTick, boolean ignoredHandFlag, Matrix4f projectionMatrix, CallbackInfo callback, @Share("backupMatrix") LocalRef backupMatrix
//#else
      CameraRenderState ignoredCameraState, float ignoredPartialTick, Matrix4fc projectionMatrixBase, CallbackInfo callback, @Share("backupMatrix") LocalRef backupMatrix
//#endif
   ) {
//#if MC_1_21_11
//#else
      if (cnclient$GameRendererMixin$getFreecam().shouldHideHands()) {
         callback.cancel();
         return;
      }

      Matrix4f projectionMatrix = (Matrix4f)(Object)projectionMatrixBase;
//#endif
      backupMatrix.set(new Matrix4f(projectionMatrix));
      RenderUtils.setRenderColor(
         1.0F,
         1.0F,
         1.0F,
//#if MC_1_21_11
         noRenderModule.getHandOpacity()
//#else
         cnclient$GameRendererMixin$getNoRenderModule().getHandOpacity()
//#endif
      );
//#if MC_1_21_11
      if (viewmodel.isToggled() && viewmodel.lighterSetting.getValue()) {
//#else
      if (cnclient$GameRendererMixin$getViewmodel().isToggled() && cnclient$GameRendererMixin$getViewmodel().lighterSetting.getValue()) {
//#endif
         float handYaw = -95.0F;
         float handPitch = 45.0F;
         Quaternionf handRotation = new Quaternionf().rotationYXZ((float)Math.toRadians(180.0F - handYaw), (float)Math.toRadians(-handPitch), 0.0F).conjugate();
         projectionMatrix.set(new Matrix4f().rotation(handRotation));
      }
//#if MC_1_21_11

      if (freecam.shouldHideHands()) {
         callback.cancel();
      }
//#else
//#endif
   }

   @Inject(method = "renderItemInHand", at = @At("RETURN"))
   private void restoreHandRendering(
//#if MC_1_21_11
      float partialTick, boolean ignoredHandFlag, Matrix4f projectionMatrix, CallbackInfo callback, @Share("backupMatrix") LocalRef backupMatrix
//#else
      CameraRenderState ignoredCameraState, float ignoredPartialTick, Matrix4fc projectionMatrixBase, CallbackInfo callback, @Share("backupMatrix") LocalRef backupMatrix
//#endif
   ) {
//#if MC_1_21_11
//#else
      // prepareHandRendering cancels before storing the backup when freecam hides hands.
      if (backupMatrix.get() == null) {
         return;
      }
      Matrix4f projectionMatrix = (Matrix4f)(Object)projectionMatrixBase;
//#endif
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
//#if MC_1_21_11
      if (viewmodel.isToggled() && viewmodel.lighterSetting.getValue()) {
//#else
      if (cnclient$GameRendererMixin$getViewmodel().isToggled() && cnclient$GameRendererMixin$getViewmodel().lighterSetting.getValue()) {
//#endif
         projectionMatrix.set((Matrix4fc)backupMatrix.get());
      }
   }

   @ModifyExpressionValue(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;getPackedLightCoords(Lnet/minecraft/world/entity/Entity;F)I"))
   private int applyViewModelHandLight(int originalLight) {
//#if MC_1_21_11
      return viewmodel.isToggled() && viewmodel.lighterSetting.getValue()
//#else
      return cnclient$GameRendererMixin$getViewmodel().isToggled() && cnclient$GameRendererMixin$getViewmodel().lighterSetting.getValue()
//#endif
         ? 15728864
         : originalLight;
   }

//#if MC_1_21_11
   @WrapWithCondition(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderScreenEffect(ZFLnet/minecraft/client/renderer/SubmitNodeCollector;)V"))
//#else
//#if MC_26_2
   @WrapWithCondition(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;submit(ZZFLnet/minecraft/client/renderer/SubmitNodeCollector;Z)V"))
//#else
   @WrapWithCondition(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderScreenEffect(ZZFLnet/minecraft/client/renderer/SubmitNodeCollector;Z)V"))
//#endif
//#endif
   private boolean shouldRenderScreenEffects(
//#if MC_1_21_11
      ScreenEffectRenderer renderer, boolean ignoredEffectFlag, float partialTick, SubmitNodeCollector collector
//#else
      ScreenEffectRenderer renderer, boolean ignoredExtraFlag, boolean ignoredViewFlag, float ignoredPartialTick, SubmitNodeCollector collector, boolean ignoredDepthFlag
//#endif
   ) {
      return ClientContext.shaderRegistry == null || !ClientContext.shaderRegistry.renderingIntoTarget;
   }

//#if MC_1_21_11
   @Inject(method = "pick", at = @At("HEAD"), cancellable = true)
   private void applyCameraPicking(float partialTick, CallbackInfo callback) {
      if (freecam.isToggled()
         && this.minecraft.getCameraEntity() != null
         && !this.pickingFromFreecam) {
         callback.cancel();
         Entity cameraEntity = this.minecraft.getCameraEntity();
         double savedX = cameraEntity.getX();
         double savedY = cameraEntity.getY();
         double savedZ = cameraEntity.getZ();
         double savedPreviousX = cameraEntity.xo;
         double savedPreviousY = cameraEntity.yo;
         double savedPreviousZ = cameraEntity.zo;
         float savedYaw = cameraEntity.getYRot();
         float savedPitch = cameraEntity.getXRot();
         float savedPreviousYaw = cameraEntity.yRotO;
         float savedPreviousPitch = cameraEntity.xRotO;
         cameraEntity.xo = freecam.previousCameraPosition.x;
         cameraEntity.yo = freecam.previousCameraPosition.y
            - cameraEntity.getEyeHeight(cameraEntity.getPose());
         cameraEntity.zo = freecam.previousCameraPosition.z;
         cameraEntity.setYRot(freecam.cameraYaw);
         cameraEntity.setYHeadRot(freecam.cameraYaw);
         cameraEntity.setXRot(freecam.cameraPitch);
         cameraEntity.yRotO = freecam.previousCameraYaw;
         cameraEntity.xRotO = freecam.previousCameraPitch;
         this.pickingFromFreecam = true;
         try {
            LockUtils.runWithSharedLock(
               () -> {
                  Vec3Utils.setComponents(
                     cameraEntity.position(),
                     freecam.cameraPosition.x,
                     freecam.cameraPosition.y
                        - cameraEntity.getEyeHeight(cameraEntity.getPose()),
                     freecam.cameraPosition.z
                  );
                  this.pick(partialTick);
               });
         } finally {
            // A throw inside pick() must not leave the camera entity relocated
            // or pickingFromFreecam stuck true (which would disable freecam
            // picking for the rest of the session).
            this.pickingFromFreecam = false;
            Vec3Utils.setComponents(
               cameraEntity.position(), savedX, savedY, savedZ
            );
            cameraEntity.xo = savedPreviousX;
            cameraEntity.yo = savedPreviousY;
            cameraEntity.zo = savedPreviousZ;
            cameraEntity.setYRot(savedYaw);
            cameraEntity.setXRot(savedPitch);
            cameraEntity.yRotO = savedPreviousYaw;
            cameraEntity.xRotO = savedPreviousPitch;
         }
      }
//#else
   /**
    * MC 26.1.2: hook de pick migrado a MinecraftMixin (GameRenderer.pick se
    * convirtio en Minecraft.pick). Bloque historico conservado:
    *
    * @Inject(method = "pick", at = @At("HEAD"), cancellable = true)
    * private void applyCameraPicking(float partialTick, CallbackInfo callback) { ... }
    */

//#if MC_26_2
   // 26.2 moved GUI extraction from GameRenderer to
   // Gui.extractRenderState(DeltaTracker, boolean, boolean).
//#else
   @Inject(
      method = "extractGui(Lnet/minecraft/client/DeltaTracker;ZZ)V",
      at = @At("HEAD")
   )
//#endif
   private void beginClientGuiExtraction(
      DeltaTracker deltaTracker, boolean ignoredWindowFlag, boolean ignoredSecondWindowFlag, CallbackInfo callback
   ) {
      GuiDeferredDraws.deferEnabled = true;
   }
//#endif

//#if MC_1_21_11
      if (freelook.isToggled() && !freecam.isToggled()) {
         callback.cancel();
      }
//#else
//#if MC_26_2
//#else
   @Inject(
      method = "extractGui(Lnet/minecraft/client/DeltaTracker;ZZ)V",
      at = @At("TAIL")
   )
//#endif
   private void endClientGuiExtraction(
      DeltaTracker deltaTracker, boolean ignoredWindowFlag, boolean ignoredSecondWindowFlag, CallbackInfo callback
   ) {
      GuiDeferredDraws.deferEnabled = false;
//#endif
   }

//#if MC_26_2
   // 26.2: GameRenderer.extractGui is gone; screens are extracted by
   // Gui.extractRenderState. Without this window every client draw ran during
   // extraction and was wiped by the main target clear (black ClickGUI).
   @WrapOperation(
      method = "extract",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;extractRenderState(Lnet/minecraft/client/DeltaTracker;ZZ)V")
   )
   private void deferClientDrawsDuringGuiExtraction(
      net.minecraft.client.gui.Gui gui, DeltaTracker deltaTracker, boolean first, boolean second, Operation<Void> original
   ) {
      GuiDeferredDraws.deferEnabled = true;
      try {
         original.call(gui, deltaTracker, first, second);
      } finally {
         GuiDeferredDraws.deferEnabled = false;
      }
   }
//#endif

//#if MC_26_2
//#else
   @Inject(
//#if MC_1_21_11
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;renderWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", shift = Shift.BEFORE)
//#else
      method = "extractGui(Lnet/minecraft/client/DeltaTracker;ZZ)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V", shift = Shift.BEFORE)
//#endif
   )
//#endif
   private void beforeScreenRendering(
//#if MC_1_21_11
      DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callback, @Local GuiGraphics graphics
//#else
      DeltaTracker deltaTracker, boolean ignoredWindowFlag, boolean ignoredSecondWindowFlag, CallbackInfo callback, @Local GuiGraphicsExtractor graphics
//#endif
   ) {
      NameProtectModule.replacementBypassed = true;
      boolean manageProjection;
      if (this.minecraft.screen instanceof ClientScreen clientScreen) {
         if (clientScreen.hasMenuParent()) {
            clientScreen.getParentScreen()
//#if MC_1_21_11
               .renderWithTooltipAndSubtitles(
//#else
               .extractRenderStateWithTooltipAndSubtitles(
//#endif
                  graphics,
                  -99,
                  -99,
                  RenderUtils.getPartialTick()
               );
         }
         manageProjection = false;
      } else if (this.minecraft.screen != null) {
         manageProjection = true;
      } else {
         return;
      }
//#if MC_1_21_11
      this.guiRenderer.render(this.fogRenderer.getBuffer(FogMode.NONE));
      this.guiRenderer.incrementFrameNumber();
      RenderUtils.clearDepth(this.minecraft.getMainRenderTarget());
      if (!manageProjection) {
         GuiProjectionUtils.beginGuiProjection();
//#else
      GuiProjectionUtils.beginGuiProjection();
      // Always lay the HUD out from the vanilla HUD extractor. Using the
      // screen's extractor made the HUD inherit the ClickGUI/GUI-scale pose
      // and the watermark jumped when the screen closed.
      GuiGraphicsExtractor hudSource = this.hudGraphics != null ? this.hudGraphics : graphics;
      this.renderClientHud(hudSource, manageProjection);
      if (manageProjection) {
         GuiProjectionUtils.restoreProjection();
//#endif
      }
//#if MC_1_21_11
      this.renderClientHud(graphics, manageProjection);
//#else
//#endif
   }

//#if MC_26_2
//#else
   @Inject(
//#if MC_1_21_11
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;renderWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", shift = Shift.AFTER)
//#else
      method = "extractGui(Lnet/minecraft/client/DeltaTracker;ZZ)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V", shift = Shift.AFTER)
//#endif
   )
//#endif
   private void afterScreenRendering(
//#if MC_1_21_11
      DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callback
//#else
      DeltaTracker deltaTracker, boolean ignoredWindowFlag, boolean ignoredSecondWindowFlag, CallbackInfo callback
//#endif
   ) {
      NameProtectModule.replacementBypassed = false;
      if (this.minecraft.screen instanceof ClientScreen) {
         GuiProjectionUtils.restoreProjection();
      }
   }

//#if MC_26_2
//#else
   @ModifyExpressionValue(
//#if MC_1_21_11
      method = "render",
//#else
      method = "extractGui(Lnet/minecraft/client/DeltaTracker;ZZ)V",
//#endif
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getOverlay()Lnet/minecraft/client/gui/screens/Overlay;", ordinal = 0)
   )
//#endif
   private Overlay captureHudGraphics(
//#if MC_1_21_11
      Overlay overlay, @Local GuiGraphics graphics
//#else
      Overlay overlay, @Local GuiGraphicsExtractor graphics
//#endif
   ) {
      this.hudGraphics = graphics;
      PoseStack poses = GuiProjectionUtils.toPoseStack(graphics);
      if (ClientAccess.mc().level != null
         && !ClientAccess.mc().options.hideGui
//#if MC_1_21_11
         && !ClientAccess.mc().debugEntries.isOverlayVisible()) {
//#else
         && !ClientAccess.mc().debugEntries.isOverlayVisible()
         && !(this.minecraft.screen != null
            && !(this.minecraft.screen instanceof ClientScreen))) {
//#endif
         GuiProjectionUtils.beginGuiProjection();
         try {
            HudRenderEvent.Before event = HudRenderEvent.Before.create(
               poses, graphics, RenderUtils.getPartialTick()
            );
            ClientAccess.eventBus.post(event);
            GuiDrawUtils.flush();
         } finally {
            // A throwing HUD listener or batch flush must not leave the saved
            // projection on the stack; the next GUI phase would restore it
            // twice (or never).
            GuiProjectionUtils.restoreProjection();
         }
      }
      return overlay;
   }

//#if MC_1_21_11
   // 1.21.11: GuiRenderer.render(GpuBufferSlice) drains GuiRenderState and calls
   // renderState.reset() before returning. Anchoring the HUD at incrementFrameNumber
   // (which runs AFTER that call) put every queued HUD quad/glyph into a state that
   // was reset on the next frame, so the in-game HUD never reached the screen.
   // Draw BEFORE GuiRenderer.render instead, same stage as vanilla GUI submission.
//#if MC_26_2
   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderBuffers;endFrame()V", shift = Shift.AFTER))
   private void cnclient$endClientFeatureFrame(CallbackInfo callback) {
      dev.tealaxdev.china.client.render.ClientFeatureRendering.endFrame();
   }
//#endif

   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V", shift = Shift.BEFORE))
//#else
//#if MC_26_2
   // 26.2 moved GUI extraction to Gui.extractRenderState.
//#else
   // MC 26.1.2: el ancla incrementFrameNumber en GameRenderer.render ya no
   // existe; renderHudWithoutScreen se re-ancla al TAIL de extractGui donde el
   // estado de gui completo (cnclient$GameRendererMixin$getHud() + overlay + screen) ya fue extraido.
   @Inject(method = "extractGui(Lnet/minecraft/client/DeltaTracker;ZZ)V", at = @At("TAIL"))
//#endif
//#endif
   private void renderHudWithoutScreen(
//#if MC_1_21_11
      DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callback
//#else
      DeltaTracker deltaTracker, boolean ignoredWindowFlag, boolean ignoredSecondWindowFlag, CallbackInfo callback
//#endif
   ) {
      if (this.minecraft.screen == null) {
//#if MC_1_21_11
         RenderUtils.clearDepth(this.minecraft.getMainRenderTarget());
         this.renderClientHud(
            this.hudGraphics, true
         );
//#else
         // 26.1.2: este TAIL corre DESPUES de endClientGuiExtraction, que ya
         // cerro deferEnabled; sin ventana abierta todo el flush del HUD
         // (texto/quads/tasks de HudRenderEvent.Unconditional, ChatInput,
         // Blur, flushEntities...) dibujaba inmediato en la fase extract,
         // que GameRenderer.render borra con el clear inicial del main
         // target (verificado por javap del oraculo: CO26/GR26 993-1004).
         // Forzar la ventana igual que la ruta con pantalla
         // (beforeScreenRendering corre a mitad de extract con defer on y
         // por eso el HUD si se ve en pausa/inventario/clickgui). El dren
         // en el ancla GuiRenderer.endFrame ejecuta la cola mas tarde,
         // despues del pase gui, y sobrevive al clear.
         GuiDeferredDraws.deferEnabled = true;
         try {
            this.renderClientHud(
               this.hudGraphics, true
            );
         } finally {
            GuiDeferredDraws.deferEnabled = false;
         }
//#endif
      }
   }

//#if MC_1_21_11
//#else
   /**
    * MC 26.1.2: extractGui solo construye estado; los submits diferidos de
    * cnclient (GuiDeferredDraws, alimentados por MeshDrawContext durante la fase
    * extract) se someten aqui, dentro de GameRenderer.render justo despues
    * del pase vanilla GuiRenderer.render y antes de endFrame. Equivalente
    * del hook 1.21.11 anclado a GuiRenderer.render TAIL: clearDepth del
    * main target + proyeccion gui propia (ortho 1000..11000 + translate
    * -11000) y submit de quads/lineas/glyphs/z-buffers acumulados.
    */
   @Inject(
      method = "render",
//#if MC_26_2
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render()V", shift = Shift.BEFORE)
//#else
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V", shift = Shift.BEFORE)
//#endif
   )
   private void drawPreGuiClientGraphics(
      DeltaTracker deltaTracker, boolean ignoredRenderLevel, CallbackInfo callback
   ) {
      if (!GuiDeferredDraws.hasPreGuiPending()) {
         return;
      }
      // World-only post effects (background blur) sample the main target here,
      // before GuiRenderer draws the hotbar and screens on top.
      GuiProjectionUtils.beginGuiProjection();
      try {
         GuiDeferredDraws.drawPreGui();
      } finally {
         // A queued effect that throws must not leave the GUI ortho matrix
         // bound for the rest of the frame.
         GuiProjectionUtils.restoreProjection();
      }
   }

   @Inject(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;endFrame()V", shift = Shift.BEFORE)
   )
   private void drawDeferredClientGraphics(
      DeltaTracker deltaTracker, boolean ignoredRenderLevel, CallbackInfo callback
   ) {
      boolean anythingPending = GuiDeferredDraws.hasPending();
      boolean shouldManageProjection = this.minecraft.screen instanceof ClientScreen;
//#if MC_26_2
      // 26.2 has no shared vanilla buffer source; our submit-backed one must be
      // flushed at the same anchor where GuiRenderer.endFrame used to flush it.
      boolean pendingEntityBuffers = BufferSourceUtils.hasPending();
      if (!anythingPending && !shouldManageProjection && !pendingEntityBuffers) {
//#else
      if (!anythingPending && !shouldManageProjection) {
//#endif
         return;
      }
      RenderUtils.clearDepth(this.minecraft.getMainRenderTarget());
      GuiProjectionUtils.beginGuiProjection();
      try {
         if (anythingPending) {
            GuiDeferredDraws.drawAll();
         }
//#if MC_26_2
         if (pendingEntityBuffers) {
            BufferSourceUtils.getEntityBuffers().endBatch();
         }
//#endif
      } finally {
         // A throwing queued draw must not leave the saved projection behind;
         // every later GUI draw would inherit the wrong ortho matrix.
         GuiProjectionUtils.restoreProjection();
      }
   }
//#endif

//#if MC_26_2
   @Override
   public void cnclient$afterVanillaHud(GuiGraphicsExtractor graphics) {
      this.captureHudGraphics(null, graphics);
   }

   @Override
   public void cnclient$beforeScreen(DeltaTracker deltaTracker, GuiGraphicsExtractor graphics) {
      this.beforeScreenRendering(deltaTracker, false, false, null, graphics);
   }

   @Override
   public void cnclient$afterScreen(DeltaTracker deltaTracker) {
      this.afterScreenRendering(deltaTracker, false, false, null);
   }

   @Override
   public void cnclient$endGuiExtraction(DeltaTracker deltaTracker) {
      this.renderHudWithoutScreen(deltaTracker, false, false, null);
   }
//#endif

   @Inject(method = "render", at = @At("HEAD"))
   private void updateFrameTimingAndChatHeight(
      DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callback
   ) {
      // Ambience fullbright is normally driven by the local player tick. When
      // the window loses focus that tick can stall (pause / dynamic_fps) while
      // rendering continues, leaving the lightmap gamma stale for a frame and
      // producing the periodic red flash on the Vulkan instance. Re-apply the
      // override here, once per rendered frame; it is an idempotent field write.
      AmbienceModule.applyGammaOverrideFromRender();
//#if MC_1_21_11
      hud.updateChatInputHeight(
//#else
      cnclient$GameRendererMixin$getHud().updateChatInputHeight(
//#endif
         ClientAccess.mc().screen instanceof ChatScreen
            ? 12.0F
            : 0.0F
      );
      if (ClientContext.frameTiming != null) {
         ClientContext.frameTiming.recordFrame();
      }
//#if MC_26_2
      // The 26.2 staged vertex pools are fenced per frame; recycle the buffers
      // of the previous frame once per rendered frame.
      dev.tealaxdev.china.client.render.MeshDrawContext.endFrame();
//#endif
   }

   @Unique
//#if MC_1_21_11
   public void renderClientHud(GuiGraphics graphics, boolean manageProjection) {
//#else
   public void renderClientHud(GuiGraphicsExtractor graphics, boolean manageProjection) {
//#endif
      if (ClientAccess.mc().level == null) {
         return;
      }
      // A screen (ClickGUI / HUD editor) that threw or closed mid-fade can leave the global
      // render alpha below 1, which RenderTypeColorMixin applies to every draw: the whole
      // HUD then looks washed out until a screen resets it. Always start from opaque white.
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
      boolean nameReplacementWasBypassed = NameProtectModule.replacementBypassed;
      if (nameReplacementWasBypassed) {
         NameProtectModule.replacementBypassed = false;
      }
//#if MC_1_21_11
//#else
      try {
         if (manageProjection) {
            GuiProjectionUtils.beginGuiProjection();
         }
//#endif

//#if MC_1_21_11
      if (manageProjection) {
         GuiProjectionUtils.beginGuiProjection();
      }

//#else
//#endif
      PoseStack poses = GuiProjectionUtils.toPoseStack(graphics);
//#if MC_1_21_11
      if (!ClientAccess.mc().options.hideGui
//#else
      boolean hudHiddenByScreen = ClientAccess.mc().screen != null
         && !(ClientAccess.mc().screen instanceof ClientScreen);
      if (!hudHiddenByScreen
         && !ClientAccess.mc().options.hideGui
//#endif
         && !ClientAccess.mc().debugEntries.isOverlayVisible()) {
         HudRenderEvent hudEvent = HudRenderEvent.create(
            poses, graphics, RenderUtils.getPartialTick()
         );
         ClientAccess.eventBus
            .post(hudEvent);
      }

//#if MC_1_21_11
//#else
      // Unconditional stays active so GUI background blur and chat input
      // overlays keep working; only the widget/HUD layer is hidden in
      // container screens.
//#endif
      HudRenderEvent.Unconditional unconditionalEvent = HudRenderEvent.Unconditional.create(
         poses, graphics, RenderUtils.getPartialTick()
      );
      ClientAccess.eventBus
         .post(unconditionalEvent);
      GuiDrawUtils.flush();
//#if MC_1_21_11
      if (manageProjection) {
         GuiProjectionUtils.restoreProjection();
      }

      if (nameReplacementWasBypassed) {
         NameProtectModule.replacementBypassed = true;
//#else
      } finally {
         // A throwing HUD listener or batch flush must not leave the saved
         // projection behind: the next GUI phase would restore it twice.
         if (manageProjection) {
            GuiProjectionUtils.restoreProjection();
         }
         if (nameReplacementWasBypassed) {
            NameProtectModule.replacementBypassed = true;
         }
//#endif
      }
   }
//#if MC_1_21_11
//#else
   @Unique
   private static ZoomModule cnclient$GameRendererMixin$getZoom() {
      return ClientContext.getModule(ZoomModule.class);
   }
   @Unique
   private static NoRenderModule cnclient$GameRendererMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
   @Unique
   private static ShaderModule cnclient$GameRendererMixin$getShader() {
      return ClientContext.getModule(ShaderModule.class);
   }
   @Unique
   private static FreecamModule cnclient$GameRendererMixin$getFreecam() {
      return ClientContext.getModule(FreecamModule.class);
   }
   @Unique
   private static FreeLookModule cnclient$GameRendererMixin$getFreelook() {
      return ClientContext.getModule(FreeLookModule.class);
   }
   @Unique
   private static ViewModelModule cnclient$GameRendererMixin$getViewmodel() {
      return ClientContext.getModule(ViewModelModule.class);
   }
   @Unique
   private static NoBobModule cnclient$GameRendererMixin$getNoBob() {
      return ClientContext.getModule(NoBobModule.class);
   }
   @Unique
   private static HUDModule cnclient$GameRendererMixin$getHud() {
      return ClientContext.getModule(HUDModule.class);
   }
//#endif
}
//#endif
