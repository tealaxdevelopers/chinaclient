package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
import dev.tealaxdev.china.client.render.ClientRenderPipelines;
import dev.tealaxdev.china.client.render.RenderUtils;
import java.awt.Color;
import net.minecraft.client.renderer.Lightmap;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Lightmap.class)
public class LightTextureMixin {
   @Unique
   private static AmbienceModule getAmbience() {
      return AmbienceModule.getInstance();
   }

   @Unique
   private static final Vector3f lightmapTint = new Vector3f();

   @ModifyExpressionValue(
      method = "render",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderPipelines;LIGHTMAP:Lcom/mojang/blaze3d/pipeline/RenderPipeline;")
   )
   private RenderPipeline overrideLightmapPipeline(RenderPipeline originalPipeline) {
      if (RenderUtils.isVulkan()) {
         return originalPipeline;
      }
      AmbienceModule ambience = getAmbience();
      if (ambience == null || !ambience.isToggled()) {
         return originalPipeline;
      }
      if (ambience.brightnessSetting.getValue() == AmbienceModule.BrightnessChoice.SCREEN) {
         return ClientRenderPipelines.AMBIENCE;
      }
      if (ambience.occlusionSetting.getValue() && ambience.occlusionSetting.isVisible()) {
         return ClientRenderPipelines.OCCLUSION;
      }
      return originalPipeline;
   }

   @ModifyArgs(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putVec3(Lorg/joml/Vector3fc;)Lcom/mojang/blaze3d/buffers/Std140Builder;",
         ordinal = 1
      )
   )
   private void overrideLightmapTint(Args arguments) {
      if (RenderUtils.isVulkan()) {
         return;
      }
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
         arguments.set(
            0,
            lightmapTint.set(
               tintColor.getRed(), tintColor.getGreen(), tintColor.getBlue()
            ).div(255.0F)
         );
      }
   }
}
