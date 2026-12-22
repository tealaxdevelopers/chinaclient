package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.managers.RenderStateManager;

import dev.tealaxdev.china.client.ClientAccess;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.joml.Matrix4fStack;
import org.lwjgl.glfw.GLFW;

public class RenderTargetShaderStage implements ClientAccess, ShaderStage {
   // The output target is cleared before the fullscreen shader writes it. It
   // must be transparent, never white: a skipped or partial shader draw is
   // then blitted to the main target as nothing instead of as a white screen.
   private static final java.awt.Color CLEAR_TRANSPARENT = new java.awt.Color(0, 0, 0, 0);
   protected final CompiledShaderProgram program;
   protected final ShaderUniforms uniforms;
   protected final RenderTarget outputTarget;

   @Override
   public CompiledShaderProgram getProgram() {
      return this.program;
   }

   @Override
   public void updateUniforms() {
      this.uniforms.set("u_Proj", RenderUtils.WORLD_PROJECTION_MATRIX);
      ShaderUniforms modelViewUniforms = this.uniforms;
      Matrix4fStack modelViewMatrix = RenderSystem.getModelViewStack();
      modelViewUniforms.set("u_ModelView", modelViewMatrix);
      ShaderUniforms sizeUniforms = this.uniforms;

      sizeUniforms.set("u_Size", (float)this.outputTarget.width, (float)this.outputTarget.height);
      this.uniforms.set("u_Texture", 15);
      this.uniforms.set("u_Time", (float)GLFW.glfwGetTime());
   }

   @Override
   public RenderTarget getOutputTarget() {
      return this.outputTarget;
   }

   protected void drawFullscreenQuad() {
      Tesselator capturedTesselator = Tesselator.getInstance();
      VertexFormat vertexFormat = DefaultVertexFormat.POSITION;
      Mode quadMode = Mode.QUADS;

      BufferBuilder vertices = capturedTesselator.begin(quadMode, vertexFormat);

      vertices.addVertex(-1.0F, -1.0F, 0.0F);

      vertices.addVertex(-1.0F, 1.0F, 0.0F);

      vertices.addVertex(1.0F, 1.0F, 0.0F);

      vertices.addVertex(1.0F, -1.0F, 0.0F);
      RenderType renderType = ClientRenderTypes.entityShader();
      MeshData mesh = vertices.buildOrThrow();

      //#if MC_26_2
      MeshDrawContext.draw(renderType, mesh);
      //#else
      renderType.draw(mesh);
      //#endif
   }

   public RenderTargetShaderStage(String vertexResource, String fragmentResource, RenderTarget outputTarget) {
      this(
         CompiledShaderProgram.compile(
            RenderTargetUtils.readShaderSource(vertexResource),
            RenderTargetUtils.readShaderSource(fragmentResource)
         ),
         outputTarget
      );
   }

   public RenderTargetShaderStage(CompiledShaderProgram program, RenderTarget outputTarget) {
      this.program = program;
      this.uniforms = new ShaderUniforms(this.program.programId());
      this.outputTarget = outputTarget;
   }

   @Override
   public void apply(RenderTarget inputTarget) {
      if (this.program.programId() < 0) {
         VulkanShaderProgram vulkan = VulkanShaderProgram.byId(this.program.programId());
         if (vulkan != null) {
            VulkanShaderProgram.clear(this.outputTarget);
            this.updateUniforms();
            vulkan.drawFullscreen(inputTarget, this.outputTarget, false);
         }
         return;
      }
      // Clear to transparent, not white: the blur pipeline copies its result
      // back with no blending, so a pixel the shader does not cover must not
      // turn the whole screen white.
      RenderUtils.clearColor(
         this.outputTarget, CLEAR_TRANSPARENT
      );
      RenderUtils.clearDepth(
         this.outputTarget
      );
      RenderTargetUtils.overrideRenderTargets(
         this.outputTarget
      );
      // The target swap must be undone even when the GL texture cast,
      // uniform setup or the fullscreen draw throws. Without finally the
      // savedTargets deque and the levelRenderer framebuffer stack stay
      // unbalanced and every later draw keeps rendering into outputTarget.
      // PostProcessShaderPass.renderToTarget already follows this contract.
      try {
         int inputTextureId = ((GlTexture)inputTarget.getColorTexture()).glId();
         ShaderStageRenderState state = ShaderStageRenderState.INSTANCE;
         state.configure(this, inputTextureId);
//#if MC_1_21_5
         // 1.21.5 has no RenderType scissor state; the transparent clear above
         // is enough to keep an unwritten pixel from showing white.
         RenderStateManager.runWithStates(
            this::drawFullscreenQuad,
            ShaderStageRenderState.INSTANCE
         );
//#else
         // A leftover GUI scissor would clip the fullscreen quad and leave the
         // cleared (unwritten) pixels visible through the final blit.
         com.mojang.blaze3d.systems.ScissorState scissor =
            RenderSystem.getScissorStateForRenderTypeDraws();
         boolean scissorEnabled = scissor.enabled();
         int scissorX = scissor.x();
         int scissorY = scissor.y();
         int scissorWidth = scissor.width();
         int scissorHeight = scissor.height();
         scissor.disable();
         try {
            RenderStateManager.runWithStates(
               this::drawFullscreenQuad,
               ShaderStageRenderState.INSTANCE
            );
         } finally {
            if (scissorEnabled) {
               scissor.enable(scissorX, scissorY, scissorWidth, scissorHeight);
            } else {
               scissor.disable();
            }
         }
//#endif
      } finally {
         RenderTargetUtils.restoreRenderTargets();
      }
   }
}
