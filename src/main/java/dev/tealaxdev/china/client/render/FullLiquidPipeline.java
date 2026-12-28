package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.gui.FullLiquidStyle;
import java.awt.Color;
import dev.tealaxdev.china.client.managers.RenderTargetRegistry;

import com.mojang.blaze3d.pipeline.RenderTarget;

/**
 * Fullscreen stage for the "Full Liquid" UI style. It runs the liquid glass
 * shader ported 1:1 from water.wtf (lg_liquid.frag) over every ClickGUI panel
 * rectangle.
 */
public final class FullLiquidPipeline extends ShaderPipeline {
   public FullLiquidPipeline() {
      super(ClientAccess.mc().getMainRenderTarget());
      RenderTarget output = RenderTargetRegistry.createRenderTarget("cnclient_full_liquid");
      CompiledShaderProgram program = CompiledShaderProgram.fromResources("base.vert", "multi/full_liquid.frag");
      this.addStage(new FullLiquidStage(program, output));
      this.enableOutputBlending();
      this.enableLinearOutputFiltering();
   }

   private static final class FullLiquidStage extends RenderTargetShaderStage {
      private FullLiquidStage(CompiledShaderProgram program, RenderTarget outputTarget) {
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
         // water.wtf GlassRenderer defaults for Mode.LIQUID.
         this.uniforms.set("u_FPower", 3.0F);
         this.uniforms.set("u_Motion", 1.0F);
         this.uniforms.set("u_FlowSpeed", 1.0F);
         this.uniforms.set("u_Noise", 0.03F);
         this.uniforms.set("u_GlowWeight", 0.3F);
         this.uniforms.set("u_GlowBias", 0.0F);
         this.uniforms.set("u_GlowEdge0", 0.06F);
         this.uniforms.set("u_GlowEdge1", 0.0F);
         // water HUD: tint follows the accent, lightened 35% to white.
         Color tint = FullLiquidStyle.glassTint();
         this.uniforms.set("u_TintR", tint.getRed() / 255.0F);
         this.uniforms.set("u_TintG", tint.getGreen() / 255.0F);
         this.uniforms.set("u_TintB", tint.getBlue() / 255.0F);
         this.uniforms.set("u_TintStrength", 0.25F);
         this.uniforms.set("u_Highlight", 1.0F);
      }
   }
}
