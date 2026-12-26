package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.managers.RenderTargetRegistry;

import com.mojang.blaze3d.pipeline.RenderTarget;

/**
 * Single fullscreen stage that applies the liquid glass shader to the GUI
 * panels. It samples the blurred blur-stage output as its glass texture.
 */
public final class LiquidGlassPipeline extends ShaderPipeline {
   public LiquidGlassPipeline() {
      super(ClientAccess.mc().getMainRenderTarget());
      RenderTarget output = RenderTargetRegistry.createRenderTarget("cnclient_liquid_glass");
      CompiledShaderProgram program = CompiledShaderProgram.fromResources("base.vert", "multi/liquid_glass.frag");
      this.addStage(new GlassStage(program, output));
      this.enableOutputBlending();
      this.enableLinearOutputFiltering();
   }

   private static final class GlassStage extends RenderTargetShaderStage {
      private GlassStage(CompiledShaderProgram program, RenderTarget outputTarget) {
         super(program, outputTarget);
      }

      @Override
      public void updateUniforms() {
         super.updateUniforms();
         // Unit 14 stays inside the 16 fragment texture units GL 3.3 guarantees.
         this.uniforms.set("u_BlurTex", 14, MaskShaderRenderer.HORIZONTAL_TARGET);
         int count = Math.min(LiquidGlassRenderer.getActiveCount(), LiquidGlassRenderer.MAX_PANELS);
         this.uniforms.set("u_PanelCount", count);
         float[] mins = LiquidGlassRenderer.getActiveMins();
         float[] maxs = LiquidGlassRenderer.getActiveMaxs();
         for (int i = 0; i < count; i++) {
            this.uniforms.set("u_PanelMin[" + i + "]", mins[i * 2], mins[i * 2 + 1]);
            this.uniforms.set("u_PanelMax[" + i + "]", maxs[i * 2], maxs[i * 2 + 1]);
         }
         this.uniforms.set("u_Opacity", LiquidGlassRenderer.getActiveOpacity());
         this.uniforms.set("u_Frosted", LiquidGlassRenderer.getActiveFrosted());
         this.uniforms.set("u_CornerRadiusPx", LiquidGlassRenderer.getActiveCornerRadiusPx());
         this.uniforms.set("u_Noise", 0.02F);
         this.uniforms.set("u_RefractionPower", 0.75F);
         this.uniforms.set("u_RefractionLimit", 0.12F);
         this.uniforms.set("u_GlowWeight", 0.25F);
         this.uniforms.set("u_GlowBias", 0.0F);
         this.uniforms.set("u_GlowEdge0", 0.12F);
         this.uniforms.set("u_GlowEdge1", 0.0F);
      }
   }
}
