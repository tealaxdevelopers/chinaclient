package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.modules.render.ShaderModule.TypeChoice;

import dev.tealaxdev.china.client.managers.ConfigurationManager;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.UncheckedExceptions;
import dev.tealaxdev.china.client.modules.render.ShaderModule;
import dev.tealaxdev.china.client.settings.Setting;

import java.awt.Color;
import java.nio.file.Files;
import java.nio.file.Path;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class CustomShaderPass extends PreprocessedShaderPass implements ReloadableShaderPass {

   private static final ShaderModule shaderModule = (ShaderModule)ClientContext.getModule(ShaderModule.class);

   @Override
   public void updateUniforms() {
      super.updateUniforms();

      if (!this.uniforms.isVulkan()) GL13.glActiveTexture(GL13.GL_TEXTURE7);
      int overlayTextureId = PostProcessShaderPass.overlayTextureId;
      if (!this.uniforms.isVulkan()) GL11.glBindTexture(GL11.GL_TEXTURE_2D, overlayTextureId);
      ShaderUniforms capturedProgramForImageEnabled = this.uniforms;

      boolean imageEnabled = (shaderModule.imageSetting.getValue());

      capturedProgramForImageEnabled.set("u_Image", imageEnabled);
      ShaderUniforms capturedProgramForOverlaySampler = this.uniforms;

      capturedProgramForOverlaySampler.set("u_Overlay", 7);
      ShaderUniforms capturedProgramForOverlayAlpha = this.uniforms;

      ShaderModule capturedShaderForOverlayAlpha = shaderModule;
      float overlayAlpha = capturedShaderForOverlayAlpha.getOverlayAlpha();
      capturedProgramForOverlayAlpha.set("u_OverlayAlpha", overlayAlpha);
      ShaderUniforms capturedProgramForLineWidth = this.uniforms;

      ShaderModule capturedShaderForHandOutline = shaderModule;
      int lineWidth;
      if (capturedShaderForHandOutline.shouldSkipHandOutline()) {
         lineWidth = 0;
      } else {
         lineWidth = (shaderModule.lineWidthSetting.getValue());
      }
      capturedProgramForLineWidth.set("u_Width", lineWidth);
      ShaderUniforms capturedProgramForFastLinesEnabled = this.uniforms;

      boolean fastLinesEnabled = (shaderModule.fastLinesSetting.getValue())
         || ClientContext.shaderRegistry.renderingHands;
      capturedProgramForFastLinesEnabled.set("u_FastLines", fastLinesEnabled);
      ShaderUniforms capturedProgramForInnerGlowEnabled = this.uniforms;

      boolean innerGlowEnabled = (shaderModule.innerSetting.getValue());
      capturedProgramForInnerGlowEnabled.set("u_GlowInner", innerGlowEnabled);
      ShaderUniforms capturedProgramForGlowQuality = this.uniforms;

      int glowQuality = (shaderModule.qualitySetting.getValue());
      capturedProgramForGlowQuality.set("u_GlowQuality", glowQuality);
      ShaderUniforms capturedProgramForFillColor = this.uniforms;

      ShaderModule capturedShaderForHandFill = shaderModule;
      Color selectedFillColor;
      if (capturedShaderForHandFill.shouldSkipHandFill()) {
         Setting<Color> outlineColorOption = shaderModule.outlineColorSetting;
         selectedFillColor = ColorUtils.transparent(outlineColorOption.getValue());
      } else {
         ShaderModule capturedShaderForClusterAlpha = shaderModule;
         Color fillColorValue = shaderModule.fillSetting.getValue();

         selectedFillColor = capturedShaderForClusterAlpha.applyClusterAlpha(fillColorValue);
      }

      Color fillColor = selectedFillColor;
      capturedProgramForFillColor.set("u_FillColor", fillColor);
      ShaderUniforms capturedProgramForOutlineColor = this.uniforms;

      Color outlineColor = shaderModule.outlineColorSetting.getValue();
      capturedProgramForOutlineColor.set("u_OutlineColor", outlineColor);
      ShaderUniforms capturedProgramForDecoratorKind = this.uniforms;

      Setting<TypeChoice> decoratorTypeOption = shaderModule.typeSetting;
      ShaderModule.TypeChoice decoratorTypeValue = decoratorTypeOption.getValue();
      int decoratorKind = decoratorTypeValue.ordinal();
      capturedProgramForDecoratorKind.set("u_Dots", decoratorKind);
      ShaderUniforms capturedProgramForDecoratorRadius = this.uniforms;

      Setting<Integer> decoratorRadiusOption = shaderModule.radiusSetting;
      Integer decoratorRadiusValue = decoratorRadiusOption.getValue();
      int decoratorRadius = decoratorRadiusValue;
      capturedProgramForDecoratorRadius.set("u_DotsRadius", decoratorRadius);
      ShaderUniforms capturedProgramForDecoratorAlpha = this.uniforms;

      Setting<Float> decoratorAlphaOption = shaderModule.alphaSetting;
      Float decoratorAlphaValue = decoratorAlphaOption.getValue();

      float decoratorAlpha = decoratorAlphaValue;
      capturedProgramForDecoratorAlpha.set("u_DotsAlpha", decoratorAlpha);
      ShaderUniforms capturedProgramForGlowWeight = this.uniforms;

      Setting<Float> glowWeightOption = shaderModule.weightSetting;
      Float glowWeightValue = glowWeightOption.getValue();
      float glowWeight = glowWeightValue;
      capturedProgramForGlowWeight.set("u_Glow", glowWeight);
      ShaderUniforms capturedProgramForAnimationTime = this.uniforms;

      float elapsedMillis = (float)(System.currentTimeMillis() - START_TIME_MILLIS);

      float animationTime = elapsedMillis / 1000.0F;
      capturedProgramForAnimationTime.set("u_Time", animationTime);
      ShaderUniforms capturedProgramForFadeEnabled = this.uniforms;

      Setting<Float> fadeOption = shaderModule.fadeSetting;

      boolean fadeEnabled = !fadeOption.isAtMaximum();
      capturedProgramForFadeEnabled.set("u_Fade", fadeEnabled);
   }

   @Override
   public CompiledShaderProgram compileProgram() {
      Path shaderDirectory = ConfigurationManager.SHADERS_DIRECTORY;

      Path customFragmentPath = shaderDirectory.resolve("custom.frag");
      String vertexSource = RenderTargetUtils.readShaderSource(
         this.vertexResource
      );
      String fragmentSource = RenderTargetUtils.readShaderSource(
         this.fragmentResource
      );

      String customMainImage;
      try {
         customMainImage = Files.readString(customFragmentPath);
      } catch (Throwable failure) {
         throw UncheckedExceptions.rethrow(failure);
      }
      String templateFragmentSource = fragmentSource;
      fragmentSource = replaceMainImage(templateFragmentSource, customMainImage);

      return CompiledShaderProgram.compile(vertexSource, fragmentSource);
   }

   private static final java.util.regex.Pattern MAIN_IMAGE_START = java.util.regex.Pattern.compile(
      "vec4\\s+mainImage\\s*\\(\\s*bool\\s+outline\\s*\\)\\s*\\{"
   );

   /**
    * Replaces the template's mainImage function with the user's source.
    *
    * <p>A lazy regex stops at the first closing brace, so a custom mainImage
    * containing an if/for block was cut in the middle and the template's
    * remaining body leaked into the compiled shader. Match the signature, then
    * walk the braces to their matching close instead.
    */
   private static String replaceMainImage(String template, String replacement) {
      java.util.regex.Matcher matcher = MAIN_IMAGE_START.matcher(template);
      if (!matcher.find()) {
         return template;
      }
      int depth = 0;
      for (int index = matcher.end() - 1; index < template.length(); index++) {
         char character = template.charAt(index);
         if (character == '{') {
            depth++;
         } else if (character == '}' && --depth == 0) {
            return template.substring(0, matcher.start()) + replacement + template.substring(index + 1);
         }
      }
      return template;
   }

   public CustomShaderPass() {
      super("base.vert", "custom.frag", getCoveragePass());
      this.reload(this);
   }
}
