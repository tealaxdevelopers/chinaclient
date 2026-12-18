package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.managers.RenderStateManager;
import dev.tealaxdev.china.client.managers.RenderTargetRegistry;
import dev.tealaxdev.china.client.managers.ShaderRegistry;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;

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
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.glfw.GLFW;

public class PostProcessShaderPass extends BaseShaderPass {
   private static final Identifier OVERLAY_TEXTURE;
   public static final RenderTarget POST_TARGET;
   protected static int overlayTextureId;

   @Override
   public void updateUniforms() {
      ShaderUniforms projectionUniforms = this.uniforms;
      Matrix4f projectionMatrix = RenderUtils.WORLD_PROJECTION_MATRIX;
      projectionUniforms.set("u_Proj", projectionMatrix);
      ShaderUniforms modelViewUniforms = this.uniforms;
      Matrix4fStack modelViewMatrix = RenderSystem.getModelViewStack();
      modelViewUniforms.set("u_ModelView", modelViewMatrix);
      ShaderUniforms sizeUniforms = this.uniforms;
      // gl_FragCoord is in the pixels of the target the quad is drawn into,
      // so the size must follow the active render target, not the window;
      // render-scale mods can make them differ.
      float capturedWidth = RenderTargetUtils.getRenderWidth();
      float height = RenderTargetUtils.getRenderHeight();
      sizeUniforms.set("u_Size", capturedWidth, height);
      this.uniforms.set("u_Texture", 15);
      this.uniforms.set("u_Time", (float)GLFW.glfwGetTime());
   }

   public PostProcessShaderPass(String vertexResource, String fragmentResource) {
      super(vertexResource, fragmentResource);
   }

   static {
      String overlayPath = "textures/overlay.png";
      String overlayNamespace = "cnclient-mount";
      OVERLAY_TEXTURE = Identifier.fromNamespaceAndPath(overlayNamespace, overlayPath);
      POST_TARGET = RenderTargetRegistry.createRenderTarget("post");
      overlayTextureId = -1;

   }

   @Override
   public void render(Runnable draw) {
      // A pass whose shader failed to compile has no program/uniforms; every frame would NPE.
      if (this.program == null || this.uniforms == null) {
         return;
      }
      if (RenderUtils.isVulkan()) {
         // Real backend on 1.21.11/26.1.2; on versions without one this is a
         // no-op that also avoids the raw GL calls below.
         renderVulkan(draw);
         return;
      }
      TextureManager capturedTextureManager = ClientAccess.mc().getTextureManager();
      Identifier overlayResource = OVERLAY_TEXTURE;
      AbstractTexture overlayTexture = capturedTextureManager.getTexture(overlayResource);
      GlTexture overlayGlTexture = (GlTexture)overlayTexture.getTexture();
      overlayTextureId = overlayGlTexture.glId();
      ColorOutlineBufferSource buffers = ShaderRegistry.getBufferSource();
      RenderUtils.clearColor(
         POST_TARGET
      );
      RenderUtils.clearDepth(
         POST_TARGET
      );

      this.renderToTarget(draw);
      if (buffers.hasColor()) {
//#if MC_1_21_11
         // A throw here used to skip RenderStateManager.reset(), leaving
         // ShaderPassRenderState registered; GlCommandEncoderMixin then applied
         // the post-process program/texture to every later draw (black GUI).
         try {
            buffers.reset();
            this.prepareOutput();
            GlTexture postGlTexture = (GlTexture)POST_TARGET.getColorTexture();
            int postTextureId = postGlTexture.glId();
            ShaderPassRenderState renderState = ShaderPassRenderState.INSTANCE;
            renderState.configure(this, postTextureId);
            RenderStateManager.addStates(
               ShaderPassRenderState.INSTANCE
            );
//#else
         try {
            buffers.reset();
            this.prepareOutput();
            GlTexture postGlTexture = (GlTexture)POST_TARGET.getColorTexture();
            int postTextureId = postGlTexture.glId();
            ShaderPassRenderState renderState = ShaderPassRenderState.INSTANCE;
            renderState.configure(this, postTextureId);
            RenderStateManager.addStates(
               ShaderPassRenderState.INSTANCE
            );
//#endif

//#if MC_1_21_11
            PostProcessShaderPass passForQuad = this;
            passForQuad.drawFullscreenQuad();
         } finally {
            RenderStateManager.reset();
         }
//#else
            PostProcessShaderPass passForQuad = this;
            passForQuad.drawFullscreenQuad();
         } finally {
            RenderStateManager.reset();
         }
//#endif
      }
   }

   protected void prepareOutput() {
   }

   private void renderVulkan(Runnable draw) {
      if (!VulkanShaderProgram.supported() || this.program == null || this.program.programId() >= 0) {
         return;
      }
      ColorOutlineBufferSource buffers = ShaderRegistry.getBufferSource();
      VulkanShaderProgram.clear(POST_TARGET);
      this.renderToTarget(draw);
      if (buffers.hasColor()) {
         buffers.reset();
         this.prepareOutput();
         this.updateUniforms();
         VulkanShaderProgram vulkan = VulkanShaderProgram.byId(this.program.programId());
         if (vulkan != null) {
            vulkan.drawFullscreen(POST_TARGET, null, true);
         }
      }
   }

   protected void renderToTarget(Runnable draw) {
      ColorOutlineBufferSource buffers = ShaderRegistry.getBufferSource();
      RenderTargetUtils.overrideRenderTargets(
         POST_TARGET
      );
      ClientContext.shaderRegistry.renderingIntoTarget = true;
//#if MC_1_21_11
      // Without finally an exception left POST_TARGET bound as the main
      // framebuffer and renderingIntoTarget stuck true for the rest of the
      // session, which blanks world and GUI rendering on 1.21.11.
      try {
         draw.run();
      } finally {
         try {
            buffers.endBatchAndClean();
         } finally {
            ClientContext.shaderRegistry.renderingIntoTarget = false;
            RenderTargetUtils.restoreRenderTargets();
         }
      }
//#else
      try {
         draw.run();
      } finally {
         try {
            buffers.endBatchAndClean();
         } finally {
            ClientContext.shaderRegistry.renderingIntoTarget = false;
            RenderTargetUtils.restoreRenderTargets();
         }
      }
//#endif
   }

   private void drawFullscreenQuad() {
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

}

