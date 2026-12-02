package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.managers.RenderTargetRegistry;
import com.mojang.blaze3d.pipeline.RenderTarget;

public final class GlowyShaderPipeline extends ShaderPipeline {
   private static RenderTarget horizontalTarget;
   private static RenderTarget verticalTarget;

   private static RenderTarget getHorizontalTarget() {
      if (horizontalTarget == null) {
         horizontalTarget = RenderTargetRegistry.createRenderTarget("cnclient_glow_horizontal", 2);
      }
      return horizontalTarget;
   }

   private static RenderTarget getVerticalTarget() {
      if (verticalTarget == null) {
         verticalTarget = RenderTargetRegistry.createRenderTarget("cnclient_glow_vertical", 2);
      }
      return verticalTarget;
   }

   public GlowyShaderPipeline() {
      super(MaskShaderRenderer.MASK_TARGET);
      CompiledShaderProgram program = CompiledShaderProgram.fromResources("base.vert", "multi/glowy.frag");
      this.addStage(new GlowStage(program, getVerticalTarget(), 0, true));
      this.addStage(new GlowStage(program, getHorizontalTarget(), 0, false));
      this.addStage(new GlowStage(program, getVerticalTarget(), 1, false));
      this.enableOutputBlending();
      this.enableLinearOutputFiltering();
   }

   private static final class GlowStage extends RenderTargetShaderStage {
      private final int pass;
      private final boolean downsample;

      private GlowStage(CompiledShaderProgram program, RenderTarget outputTarget, int pass, boolean downsample) {
         super(program, outputTarget);
         this.pass = pass;
         this.downsample = downsample;
      }

      @Override
      public void updateUniforms() {
         super.updateUniforms();
         int width = (int)Math.ceil(MaskShaderRenderer.getBlurWidth() * ClientAccess.cnclientMinecraft.getWindow().getGuiScale() * 2.0F / 2.0F);
         this.uniforms.set("u_Pass", this.pass);
         this.uniforms.set("u_Width", this.downsample ? 0 : width);
         this.uniforms.set("u_Sigma", width / 3.0F);
         this.uniforms.set("u_Bloom", MaskShaderRenderer.getBloom());
         this.uniforms.set("u_Opacity", MaskShaderRenderer.getOpacity());
      }
   }
}
