//#if MC_1_21_8
//#if MC_1_21_5
package dev.tealaxdev.china.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.renderer.FogParameters;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.21.5: sun/moon/star hiding only; the bloom-mask star pipeline needs 1.21.6+ uniforms. */
@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);

   @Inject(method = "renderSun", at = @At("HEAD"), cancellable = true)
   private void hideSun(float brightness, MultiBufferSource buffers, PoseStack poses, CallbackInfo callback) {
      if (noRenderModule.shouldHideCelestialBodies()) {
         callback.cancel();
      }
   }

   @Inject(method = "renderMoon", at = @At("HEAD"), cancellable = true)
   private void hideMoon(int moonPhase, float brightness, MultiBufferSource buffers, PoseStack poses, CallbackInfo callback) {
      if (noRenderModule.shouldHideCelestialBodies()) {
         callback.cancel();
      }
   }

   @Inject(method = "renderStars", at = @At("HEAD"), cancellable = true)
   private void hideStars(FogParameters fog, float brightness, PoseStack poses, CallbackInfo callback) {
      if (noRenderModule.shouldHideStars()) {
         callback.cancel();
      }
   }
}
//#else
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.RenderTargetUtils;
import dev.tealaxdev.china.client.render.MaskShaderRenderer;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.SkyboxModule;
import java.awt.Color;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
   private static final SkyboxModule skyboxModule = ClientContext.getModule(SkyboxModule.class);
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   @Unique
   private static boolean hook = false;


   @Inject(method = "renderSun", at = @At("HEAD"), cancellable = true)
   private void hideSun(
      float brightness, MultiBufferSource buffers, PoseStack poses, CallbackInfo callback
   ) {
      if (noRenderModule.shouldHideCelestialBodies()) {
         callback.cancel();
      }
   }

   @Inject(method = "renderMoon", at = @At("HEAD"), cancellable = true)
   private void hideMoon(
      int moonPhase, float brightness, MultiBufferSource buffers, PoseStack poses, CallbackInfo callback
   ) {
      if (noRenderModule.shouldHideCelestialBodies()) {
         callback.cancel();
      }
   }

   @Inject(method = "renderStars", at = @At("HEAD"), cancellable = true)
   private void hideStars(float brightness, PoseStack poses, CallbackInfo callback) {
      if (noRenderModule.shouldHideStars()) {
         callback.cancel();
      }
   }

   @Inject(method = "renderStars", at = @At("TAIL"))
   private void renderFancyStarBloom(
      float brightness, PoseStack poses, CallbackInfo callback
   ) {
      if (skyboxModule.isToggled()
         && skyboxModule.fancyStarsSetting.getValue()) {
         if (!hook) {
            this.renderStarsToBloomMask(brightness, poses);
         }
      }
   }

   @ModifyArgs(
      method = "renderStars",
      at = @At(
         value = "INVOKE",
//#if MC_1_21_8
         target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4fc;Lorg/joml/Vector4fc;Lorg/joml/Vector3fc;Lorg/joml/Matrix4fc;F)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
//#else
         target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4fc;Lorg/joml/Vector4fc;Lorg/joml/Vector3fc;Lorg/joml/Matrix4fc;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
//#endif
      )
   )
   public void overrideStarTint(Args arguments) {
      if (skyboxModule.isToggled()
         && skyboxModule.fancyStarsSetting.getValue()) {
         Color starColor = skyboxModule.starsColorSetting.getValue();
         float originalAlpha = arguments.<Vector4f>get(1).w();
         arguments.set(1, new Vector4f(starColor.getRed() / 255.0F, starColor.getGreen() / 255.0F, starColor.getBlue() / 255.0F, originalAlpha));
      }
   }

   @Unique
   private void renderStarsToBloomMask(float brightness, PoseStack poses) {
      RenderTarget previousTarget = Minecraft.getInstance().getMainRenderTarget();
      RenderUtils.clearColor(
         MaskShaderRenderer.MASK_TARGET,
         skyboxModule.starsColorSetting.getValue()
      );
      RenderUtils.clearDepth(
         MaskShaderRenderer.MASK_TARGET
      );
      RenderTargetUtils.setMainRenderTarget(
         MaskShaderRenderer.MASK_TARGET
      );
      hook = true;
      // Both branches must restore the render target and the re-entrancy flag
      // even when the nested star draw throws; otherwise every later frame
      // keeps drawing into MASK_TARGET and the world/GUI disappear.
      try {
         this.renderStars(brightness, poses);
      } finally {
         hook = false;
         RenderTargetUtils.setMainRenderTarget(previousTarget);
      }
      MaskShaderRenderer.setParameters(4.0F, 1.5F, 1.0F, 2.0F);
      MaskShaderRenderer.renderEffect("bloom_mask");
   }

   @Shadow
   private void renderStars(float brightness, PoseStack poses) {
   }
}
//#endif
//#else
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.RenderTargetUtils;
import dev.tealaxdev.china.client.render.MaskShaderRenderer;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.SkyboxModule;
import java.awt.Color;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
//#if MC_1_21_11
import net.minecraft.client.renderer.state.SkyRenderState;
//#else
import net.minecraft.client.renderer.state.level.SkyRenderState;
//#endif
import net.minecraft.world.level.MoonPhase;
import net.minecraft.world.level.dimension.DimensionType.Skybox;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
//#if MC_1_21_11
   private static final SkyboxModule skyboxModule = ClientContext.getModule(SkyboxModule.class);
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
//#else
//#endif
   @Unique
   private static boolean hook = false;

   @ModifyExpressionValue(
      method = "extractRenderState",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/dimension/DimensionType;skybox()Lnet/minecraft/world/level/dimension/DimensionType$Skybox;")
   )
   private Skybox overrideDimensionSkybox(Skybox originalSkybox) {
//#if MC_1_21_11
      if (skyboxModule.isToggled()
         && skyboxModule.isCurrentDimensionEnabled()) {
         return switch (skyboxModule.typeSetting.getValue()) {
//#else
      if (cnclient$SkyRendererMixin$getSkyboxModule().isToggled()
         && cnclient$SkyRendererMixin$getSkyboxModule().isCurrentDimensionEnabled()) {
         return switch (cnclient$SkyRendererMixin$getSkyboxModule().typeSetting.getValue()) {
//#endif
            case NONE -> originalSkybox;
            case OVERWORLD -> Skybox.OVERWORLD;
            case FLAT -> Skybox.NONE;
            case END -> Skybox.END;
            default -> throw new MatchException(null, null);
         };
      } else {
         return originalSkybox;
      }
   }

   @Inject(method = "extractRenderState", at = @At("TAIL"))
   private void overrideSkyRenderState(
      ClientLevel level, float partialTick, Camera camera, SkyRenderState renderState, CallbackInfo callback
   ) {
//#if MC_1_21_11
      if (skyboxModule.isToggled()
         && skyboxModule.isCurrentDimensionEnabled()) {
         renderState.skyColor = (skyboxModule.skySetting.getValue())
//#else
      if (cnclient$SkyRendererMixin$getSkyboxModule().isToggled()
         && cnclient$SkyRendererMixin$getSkyboxModule().isCurrentDimensionEnabled()) {
         renderState.skyColor = (cnclient$SkyRendererMixin$getSkyboxModule().skySetting.getValue())
//#endif
            .hashCode();
//#if MC_1_21_11
         if (skyboxModule.typeSetting.getValue()
//#else
         if (cnclient$SkyRendererMixin$getSkyboxModule().typeSetting.getValue()
//#endif
            == SkyboxModule.SkyType.FLAT) {
            renderState.shouldRenderDarkDisc = false;
         }
      }
   }

   @Inject(method = "renderSun", at = @At("HEAD"), cancellable = true)
   private void hideSun(float brightness, PoseStack poses, CallbackInfo callback) {
//#if MC_1_21_11
      if (noRenderModule.shouldHideCelestialBodies()) {
//#else
      if (cnclient$SkyRendererMixin$getNoRenderModule().shouldHideCelestialBodies()) {
//#endif
         callback.cancel();
      }
   }

   @Inject(method = "renderMoon", at = @At("HEAD"), cancellable = true)
   private void hideMoon(MoonPhase phase, float brightness, PoseStack poses, CallbackInfo callback) {
//#if MC_1_21_11
      if (noRenderModule.shouldHideCelestialBodies()) {
//#else
      if (cnclient$SkyRendererMixin$getNoRenderModule().shouldHideCelestialBodies()) {
//#endif
         callback.cancel();
      }
   }

   @Inject(method = "renderStars", at = @At("HEAD"), cancellable = true)
   private void hideStars(float brightness, PoseStack poses, CallbackInfo callback) {
//#if MC_1_21_11
      if (noRenderModule.shouldHideStars()) {
//#else
      if (cnclient$SkyRendererMixin$getNoRenderModule().shouldHideStars()) {
//#endif
         callback.cancel();
      }
   }

   @Inject(method = "renderStars", at = @At("TAIL"))
   private void renderFancyStarBloom(
      float brightness, PoseStack poses, CallbackInfo callback
   ) {
//#if MC_1_21_11
      if (skyboxModule.isToggled()
         && skyboxModule.fancyStarsSetting.getValue()) {
//#else
      if (cnclient$SkyRendererMixin$getSkyboxModule().isToggled()
         && cnclient$SkyRendererMixin$getSkyboxModule().fancyStarsSetting.getValue()) {
//#endif
         if (!hook) {
            this.renderStarsToBloomMask(brightness, poses);
         }
      }
   }

   @ModifyArgs(
      method = "renderStars",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4fc;Lorg/joml/Vector4fc;Lorg/joml/Vector3fc;Lorg/joml/Matrix4fc;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
      )
   )
   public void overrideStarTint(Args arguments) {
//#if MC_1_21_11
      if (skyboxModule.isToggled()
         && skyboxModule.fancyStarsSetting.getValue()) {
         Color starColor = skyboxModule.starsColorSetting.getValue();
//#else
      if (cnclient$SkyRendererMixin$getSkyboxModule().isToggled()
         && cnclient$SkyRendererMixin$getSkyboxModule().fancyStarsSetting.getValue()) {
         Color starColor = cnclient$SkyRendererMixin$getSkyboxModule().starsColorSetting.getValue();
//#endif
         float originalAlpha = arguments.<Vector4f>get(1).w();
         arguments.set(1, new Vector4f(starColor.getRed() / 255.0F, starColor.getGreen() / 255.0F, starColor.getBlue() / 255.0F, originalAlpha));
      }
   }

   @Unique
   private void renderStarsToBloomMask(float brightness, PoseStack poses) {
      RenderTarget previousTarget = Minecraft.getInstance().getMainRenderTarget();
      RenderUtils.clearColor(
         MaskShaderRenderer.MASK_TARGET,
//#if MC_1_21_11
         skyboxModule.starsColorSetting.getValue()
//#else
         cnclient$SkyRendererMixin$getSkyboxModule().starsColorSetting.getValue()
//#endif
      );
      RenderUtils.clearDepth(
         MaskShaderRenderer.MASK_TARGET
      );
      RenderTargetUtils.setMainRenderTarget(
         MaskShaderRenderer.MASK_TARGET
      );
      hook = true;
      // Both branches must restore the render target and the re-entrancy flag
      // even when the nested star draw throws; otherwise every later frame
      // keeps drawing into MASK_TARGET and the world/GUI disappear.
      try {
         this.renderStars(brightness, poses);
      } finally {
         hook = false;
         RenderTargetUtils.setMainRenderTarget(previousTarget);
      }
      MaskShaderRenderer.setParameters(4.0F, 1.5F, 1.0F, 2.0F);
      MaskShaderRenderer.renderEffect("bloom_mask");
   }

   @Shadow
   private void renderStars(float brightness, PoseStack poses) {
   }
//#if MC_1_21_11
//#else
   @Unique
   private static SkyboxModule cnclient$SkyRendererMixin$getSkyboxModule() {
      return ClientContext.getModule(SkyboxModule.class);
   }
   @Unique
   private static NoRenderModule cnclient$SkyRendererMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
//#endif
}
//#endif
