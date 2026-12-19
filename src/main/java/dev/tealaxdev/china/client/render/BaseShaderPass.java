package dev.tealaxdev.china.client.render;

import org.lwjgl.opengl.GL20;

public class BaseShaderPass implements ShaderPass {
   protected final String vertexResource;
   protected final String fragmentResource;
   protected CompiledShaderProgram program;
   protected ShaderUniforms uniforms;
   private boolean missingProgramLogged;

   @Override
   public CompiledShaderProgram getProgram() {
      return this.program;
   }

   @Override
   public void updateUniforms() {
   }

   protected void initializeProgram() {
      String vertexSource = RenderTargetUtils.readShaderSource(
         this.vertexResource
      );
      String fragmentSource = RenderTargetUtils.readShaderSource(
         this.fragmentResource
      );

      this.program = CompiledShaderProgram.compile(vertexSource, fragmentSource);
      this.uniforms = new ShaderUniforms(this.program.programId());
   }

   public BaseShaderPass(String vertexResource, String fragmentResource) {
      this.vertexResource = vertexResource;
      this.fragmentResource = fragmentResource;
   }

   @Override
   public void render(Runnable draw) {
      CompiledShaderProgram capturedProgram = this.program;
      // A failed compilation (or a shader that has not been initialized yet)
      // must not crash the render loop with an NPE on every frame.
      if (capturedProgram == null) {
         if (!this.missingProgramLogged) {
            this.missingProgramLogged = true;
            ShaderDiagnostics.logError("Shader program is not available: " + getClass().getSimpleName());
         }
         return;
      }

      int programId = capturedProgram.programId();
      // Negative ids are blaze3d shader-bridge programs (Vulkan): there is no
      // GL program object to bind, and the draw sets up its own pipeline.
      // Calling glUseProgram with a negative id on a Vulkan backend is at best
      // a GL error and at worst a crash.
      if (programId >= 0) {
         GL20.glUseProgram(programId);
      }
      draw.run();
   }

}
