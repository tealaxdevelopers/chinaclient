package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.RenderTargetRegistry;
import dev.tealaxdev.china.client.modules.render.ShaderModule;
import com.mojang.blaze3d.pipeline.RenderTarget;

public abstract class PreprocessedShaderPass extends PostProcessShaderPass {
   private static ShaderModule shaderModule;
   private static RenderTarget preTarget;
   private static PrePass coveragePass;
   private static PrePass distancePass;
   private final PrePass prePass;

   private static ShaderModule getShaderModule() {
      if (shaderModule == null) {
         shaderModule = ClientContext.getModule(ShaderModule.class);
      }
      return shaderModule;
   }

   private static RenderTarget getPreTarget() {
      if (preTarget == null) {
         preTarget = RenderTargetRegistry.createRenderTarget("cnclient_pre_pass");
      }
      return preTarget;
   }

   protected static PrePass getCoveragePass() {
      if (coveragePass == null) {
         coveragePass = new PrePass("multi/coverage.frag", "u_Coverage", true);
      }
      return coveragePass;
   }

   protected static PrePass getDistancePass() {
      if (distancePass == null) {
         distancePass = new PrePass("multi/distance.frag", "u_Distance", false);
      }
      return distancePass;
   }

   protected PreprocessedShaderPass(String vertexResource, String fragmentResource, PrePass prePass) {
      super(vertexResource, fragmentResource);
      this.prePass = prePass;
   }

   @Override
   protected void prepareOutput() {
      ShaderModule module = getShaderModule();
      if (module != null && !module.shouldSkipHandOutline() && module.lineWidthSetting.getValue() > 0 && this.prePass != null) {
         this.prePass.apply(POST_TARGET);
      }
   }

   @Override
   public void updateUniforms() {
      super.updateUniforms();
      if (this.prePass != null) {
         this.uniforms.set(this.prePass.samplerName, 14, getPreTarget());
      }
   }

   protected static final class PrePass extends RenderTargetShaderStage {
      private final String samplerName;
      private final boolean coverage;

      private PrePass(String fragmentResource, String samplerName, boolean coverage) {
         super("base.vert", fragmentResource, getPreTarget());
         this.samplerName = samplerName;
         this.coverage = coverage;
      }

      @Override
      public void updateUniforms() {
         super.updateUniforms();
         ShaderModule module = getShaderModule();
         if (module == null) {
            return;
         }
         this.uniforms.set("u_Width", module.lineWidthSetting.getValue());
         if (this.coverage) {
            this.uniforms.set("u_Step", module.qualitySetting.getValue());
         }
      }
   }
}
