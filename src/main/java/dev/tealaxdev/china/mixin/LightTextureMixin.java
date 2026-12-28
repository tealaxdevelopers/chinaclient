package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
//#if MC_1_21_11
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
//#else
//#endif
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
//#if MC_1_21_11
import dev.tealaxdev.china.client.ClientContext;
//#else
//#endif
import dev.tealaxdev.china.client.render.ClientRenderPipelines;
import dev.tealaxdev.china.client.render.RenderUtils;
import java.awt.Color;
//#if MC_1_21_11
import net.minecraft.client.renderer.LightTexture;
//#else
import net.minecraft.client.renderer.Lightmap;
//#endif
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

//#if MC_1_21_11
@Mixin(LightTexture.class)
//#else
@Mixin(Lightmap.class)
//#endif
public class LightTextureMixin {
//#if MC_1_21_11
   private static final AmbienceModule ambienceModule = ClientContext.getModule(AmbienceModule.class);
//#else
   @Unique
   private static AmbienceModule getAmbience() {
      return AmbienceModule.getInstance();
   }

//#endif
   @Unique
   private static final Vector3f lightmapTint = new Vector3f();

   @ModifyExpressionValue(
//#if MC_1_21_11
      method = "updateLightTexture",
//#else
      method = "render",
//#endif
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderPipelines;LIGHTMAP:Lcom/mojang/blaze3d/pipeline/RenderPipeline;")
   )
   private RenderPipeline overrideLightmapPipeline(RenderPipeline originalPipeline) {
      if (RenderUtils.isVulkan()) {
         return originalPipeline;
      }
//#if MC_1_21_11
      if (ambienceModule.isToggled()
         && ambienceModule.brightnessSetting.getValue()
            == AmbienceModule.BrightnessChoice.SCREEN) {
//#else
      AmbienceModule ambience = getAmbience();
      if (ambience == null || !ambience.isToggled()) {
         return originalPipeline;
      }
      if (ambience.brightnessSetting.getValue() == AmbienceModule.BrightnessChoice.SCREEN) {
//#endif
         return ClientRenderPipelines.AMBIENCE;
//#if MC_1_21_11
      } else {
         return ambienceModule.isToggled()
               && ambienceModule.occlusionSetting.getValue()
               && ambienceModule.occlusionSetting
                  .isVisible()
            ? ClientRenderPipelines.OCCLUSION
            : originalPipeline;
//#else
      }
      if (ambience.occlusionSetting.getValue() && ambience.occlusionSetting.isVisible()) {
         return ClientRenderPipelines.OCCLUSION;
//#endif
      }
//#if MC_1_21_11
//#else
      return originalPipeline;
//#endif
   }

//#if MC_1_21_5
   // 1.21.5 sets the lightmap through shader uniforms, not Std140Builder.
//#else
   @ModifyArgs(
//#if MC_1_21_11
      method = "updateLightTexture",
//#else
      method = "render",
//#endif
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putVec3(Lorg/joml/Vector3fc;)Lcom/mojang/blaze3d/buffers/Std140Builder;",
//#if MC_1_21_8
         ordinal = 0
//#else
         ordinal = 1
//#endif
      )
   )
   private void overrideLightmapTint(Args arguments) {
      if (RenderUtils.isVulkan()) {
         return;
      }
//#if MC_1_21_11
      boolean tintEnabled = ambienceModule.brightnessSetting.getValue()
            == AmbienceModule.BrightnessChoice.SCREEN
         || ambienceModule.occlusionSetting.getValue()
            && ambienceModule.occlusionSetting
               .isVisible();
      Color tintColor = ambienceModule.brightnessSetting.getValue()
            == AmbienceModule.BrightnessChoice.SCREEN
         ? ambienceModule.colorSetting.getValue()
         : ambienceModule.occlusionColorSetting.getValue();
      if (ambienceModule.isToggled() && tintEnabled && tintColor != null) {
//#else
      AmbienceModule ambience = getAmbience();
      if (ambience == null || !ambience.isToggled()) {
         return;
      }
      boolean tintEnabled = ambience.brightnessSetting.getValue() == AmbienceModule.BrightnessChoice.SCREEN
         || (ambience.occlusionSetting.getValue() && ambience.occlusionSetting.isVisible());
      if (!tintEnabled) {
         return;
      }
      Color tintColor = ambience.brightnessSetting.getValue() == AmbienceModule.BrightnessChoice.SCREEN
         ? ambience.colorSetting.getValue()
         : ambience.occlusionColorSetting.getValue();
      if (tintColor != null) {
//#endif
         arguments.set(
            0,
            lightmapTint.set(
//#if MC_1_21_11
                  tintColor.getRed(), tintColor.getGreen(), tintColor.getBlue()
               )
               .div(255.0F)
//#else
               tintColor.getRed(), tintColor.getGreen(), tintColor.getBlue()
            ).div(255.0F)
//#endif
         );
      }
   }
//#endif
//#if MC_1_21_11

   @ModifyReturnValue(method = "pack", at = @At("RETURN"))
   private static int overridePackedLight(int originalLight) {
      if (RenderUtils.isVulkan()) {
         return originalLight;
      }
      if (ambienceModule.isToggled()
         && ambienceModule.brightnessSetting.getValue()
            == AmbienceModule.BrightnessChoice.SCREEN) {
         return 0;
      } else {
         return ambienceModule.isToggled()
               && ambienceModule.occlusionSetting
                  .isVisible()
               && ambienceModule.occlusionSetting.getValue()
               && originalLight == 15728880
            ? 15728864
            : originalLight;
      }
   }
//#else
//#endif
}

