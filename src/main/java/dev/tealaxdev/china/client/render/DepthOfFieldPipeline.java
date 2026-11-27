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
//#if MC_1_21_11
   private static final AmbienceModule ambience;

   static {
      ambience = ClientContext.getModule(AmbienceModule.class);
//#else
   private static AmbienceModule getAmbience() {
      AmbienceModule instance = AmbienceModule.getInstance();
      return instance != null ? instance : ClientContext.getModule(AmbienceModule.class);
//#endif
   }

   public DepthOfFieldPipeline() {
      super(ClientAccess.cnclientMinecraft.getMainRenderTarget());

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

//#if MC_1_21_11
         GL13.glActiveTexture(33998);
         AmbienceModule capturedAmbience = DepthOfFieldPipeline.ambience;
//#else
         AmbienceModule capturedAmbience = getAmbience();
         if (capturedAmbience == null) {
            return;
         }
//#endif

         RenderTarget depthTarget = capturedAmbience.getDepthRenderTarget();
//#if MC_1_21_11
//#else
         if (depthTarget == null) {
            return;
         }

         GL13.glActiveTexture(33998);
//#endif
         GpuTexture depthTexture = depthTarget.getDepthTexture();
//#if MC_1_21_11
         GlTexture glTexture = (GlTexture)depthTexture;
         int depthTextureId = glTexture.glId();

         GL11.glBindTexture(3553, depthTextureId);
//#else
         if (depthTexture instanceof GlTexture glTexture) {
            int depthTextureId = glTexture.glId();
            GL11.glBindTexture(3553, depthTextureId);
         }
//#endif
         ShaderUniforms capturedDepthUniforms = this.uniforms;

         capturedDepthUniforms.set("DepthSampler", 14);
         ShaderUniforms capturedFocusUniforms = this.uniforms;

         float focusDistance = 0.998F;

         capturedFocusUniforms.set("FocusDistance", focusDistance);
         ShaderUniforms capturedStrengthUniforms = this.uniforms;

//#if MC_1_21_11
         Setting<Float> strengthOption = DepthOfFieldPipeline.ambience.strengthSetting;
         Float strengthValue = strengthOption.getValue();
         float rawStrength = strengthValue;
//#else
         Setting<Float> strengthOption = capturedAmbience.strengthSetting;
         Float strengthValue = strengthOption != null ? strengthOption.getValue() : 1.0F;
         float rawStrength = strengthValue != null ? strengthValue : 1.0F;
//#endif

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

