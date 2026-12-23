package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.textures.GpuTexture;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class DepthOfFieldPipeline extends ShaderPipeline {
   private static AmbienceModule ambience;

   private static AmbienceModule getAmbience() {
      if (ambience == null) {
         AmbienceModule instance = AmbienceModule.getInstance();
         ambience = instance != null ? instance : ClientContext.getModule(AmbienceModule.class);
      }
      return ambience;
   }

   public DepthOfFieldPipeline() {
      super(ClientAccess.mc().getMainRenderTarget());

      CompiledShaderProgram program = CompiledShaderProgram.fromResources(
         "base.vert", "multi/dof.frag"
      );
      ShaderStage verticalStage = new DepthOfFieldPipeline.DirectionalStage(
         program, false, MaskShaderRenderer.VERTICAL_TARGET
      );

      this.addStage(verticalStage);
      ShaderStage horizontalStage = new DepthOfFieldPipeline.DirectionalStage(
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

         AmbienceModule capturedAmbience = getAmbience();
         if (capturedAmbience == null) {
            return;
         }

         RenderTarget depthTarget = capturedAmbience.getDepthRenderTarget();
         if (depthTarget == null) {
            return;
         }

         if (this.uniforms.isVulkan()) {
            this.uniforms.bindDepth("DepthSampler", depthTarget);
            this.uniforms.set("DepthSampler", 14);
         } else {
            GL13.glActiveTexture(GL13.GL_TEXTURE14);
            GpuTexture depthTexture = depthTarget.getDepthTexture();
            if (depthTexture instanceof GlTexture glTexture) {
               int depthTextureId = glTexture.glId();
               GL11.glBindTexture(GL11.GL_TEXTURE_2D, depthTextureId);
               // Without a real depth bind, unit 14 still holds whatever the
               // last pass left there; sampling it as depth would blur by a
               // color texture. Keep the sampler unset in that case.
               this.uniforms.set("DepthSampler", 14);
            }
         }
         ShaderUniforms capturedFocusUniforms = this.uniforms;

         float focusDistance = 0.998F;

         capturedFocusUniforms.set("FocusDistance", focusDistance);
         ShaderUniforms capturedStrengthUniforms = this.uniforms;

         Setting<Float> strengthOption = capturedAmbience.strengthSetting;
         Float strengthValue = strengthOption != null ? strengthOption.getValue() : 1.0F;
         float rawStrength = strengthValue != null ? strengthValue : 1.0F;

         float blurStrength = rawStrength * 10.0F;

         capturedStrengthUniforms.set("BlurStrength", blurStrength);
         ShaderUniforms capturedDirectionUniforms = this.uniforms;

         float capturedXDirection = this.directionX;
         float yDirection = this.directionY;

         capturedDirectionUniforms.set("u_Direction", capturedXDirection, yDirection);
      }

      public DirectionalStage(CompiledShaderProgram program, boolean horizontal, RenderTarget outputTarget) {
         super(program, outputTarget);
         this.directionX = horizontal ? 1 : 0;
         this.directionY = horizontal ? 0 : 1;
      }

   }
}

