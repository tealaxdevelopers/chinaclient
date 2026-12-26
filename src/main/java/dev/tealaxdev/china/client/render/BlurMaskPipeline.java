package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientAccess;

import com.mojang.blaze3d.pipeline.RenderTarget;

public class BlurMaskPipeline extends ShaderPipeline {

   public BlurMaskPipeline() {
      super(ClientAccess.mc().getMainRenderTarget());

      CompiledShaderProgram program = CompiledShaderProgram.fromResources("base.vert", "multi/blur_mask.frag");
      ShaderStage verticalStage = new BlurMaskPipeline.DirectionalStage(
         program, false, MaskShaderRenderer.VERTICAL_TARGET
      );

      this.addStage(verticalStage);
      ShaderStage horizontalStage = new BlurMaskPipeline.DirectionalStage(
         program, true, MaskShaderRenderer.HORIZONTAL_TARGET
      );

      this.addStage(horizontalStage);
   }

   public static class DirectionalStage extends RenderTargetShaderStage {
      private final int directionX;
      private final int directionY;

      @Override
      public void updateUniforms() {
         super.updateUniforms();
         // Unit 14 stays inside the 16 fragment texture units GL 3.3 guarantees.
         this.uniforms.set("u_Mask", 14, MaskShaderRenderer.MASK_TARGET);
         float blurWidth = MaskShaderRenderer.getBlurWidth();
         // The horizontal stage reads directionX, the vertical stage directionY.
         float axisStrength = this.directionX != 0
            ? MaskShaderRenderer.getDirectionX()
            : MaskShaderRenderer.getDirectionY();
         float axisWidth = blurWidth * axisStrength;
         this.uniforms.set("u_Width", axisWidth);
         // Wider kernels get a wider gaussian so the weights do not collapse
         // into a two-sample box at the largest radius.
         this.uniforms.set("u_Sigma", 1.0F + axisWidth / 1.5F);
         this.uniforms.set("u_Direction", (float)this.directionX, (float)this.directionY);
      }

      public DirectionalStage(CompiledShaderProgram program, boolean horizontal, RenderTarget outputTarget) {
         super(program, outputTarget);
         this.directionX = horizontal ? 1 : 0;
         this.directionY = horizontal ? 0 : 1;
      }

   }
}
