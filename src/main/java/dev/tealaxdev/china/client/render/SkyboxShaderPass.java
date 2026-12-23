package dev.tealaxdev.china.client.render;

//#if MC_1_21_5
//#else
import com.mojang.blaze3d.buffers.Std140Builder;
//#endif
import com.mojang.blaze3d.pipeline.RenderTarget;
import dev.tealaxdev.china.client.managers.ConfigurationManager;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.RenderStateManager;
import dev.tealaxdev.china.client.utils.UncheckedExceptions;
import dev.tealaxdev.china.client.modules.render.SkyboxModule;

import java.awt.Color;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL15C;
import org.lwjgl.opengl.GL30C;
import org.lwjgl.opengl.GL31C;
import org.lwjgl.opengl.GL32C;
import org.lwjgl.system.MemoryStack;

public class SkyboxShaderPass extends BaseShaderPass implements ReloadableShaderPass {
   private static final SkyboxModule SKYBOX_MODULE;
   private static final int CONFIG_BINDING = 0;
   private static final int CONFIG_SIZE = 48;
   private int configBlock = GL31C.GL_INVALID_INDEX;
   private int configBuffer;

   @Override
   public void reload(BaseShaderPass pass) {
      ReloadableShaderPass.super.reload(pass);
      // Both the custom shader and the bundled template can fail to compile;
      // reload then keeps no program at all. Reading programId() off it would
      // turn a logged shader error into an NPE during construction.
      CompiledShaderProgram currentProgram = this.program;
      if (currentProgram == null) {
         this.configBlock = GL31C.GL_INVALID_INDEX;
         return;
      }
      int programId = currentProgram.programId();
      if (programId < 0) {
         // Vulkan: the Config block is flattened into the shared params
         // block, uniforms are set by name in updateUniforms.
         this.configBlock = GL31C.GL_INVALID_INDEX;
         return;
      }
      this.configBlock = GL31C.glGetUniformBlockIndex(programId, "Config");
      if (this.configBlock != GL31C.GL_INVALID_INDEX) {
         GL31C.glUniformBlockBinding(programId, this.configBlock, CONFIG_BINDING);
      }
   }

   @Override
   public void updateUniforms() {
      Minecraft client = Minecraft.getInstance();
      RenderTarget target = client.getMainRenderTarget();
      // A missing or zero-sized target (minimized window, teardown) would turn
      // the aspect ratio into Infinity and push NaN into the sky geometry.
      if (target == null) {
         return;
      }
      int screenWidth = target.width;
      int screenHeight = Math.max(target.height, 1);
      float aspectRatio = (float)screenWidth / screenHeight;
      Camera camera = client.gameRenderer.getMainCamera();
      if (camera == null) {
         return;
      }
      float parallax = SKYBOX_MODULE.getParallax();
      float mouseX = camera.yRot() / 180.0F * aspectRatio * parallax;
      float mouseY = -camera.xRot() / 90.0F * parallax;
      float elapsedTime = (float)(System.currentTimeMillis() - START_TIME_MILLIS) / 1000.0F;
      Color color = SKYBOX_MODULE.getShaderColor();

      if (this.configBlock == GL31C.GL_INVALID_INDEX) {
         this.uniforms.set("u_Scale", 1.0F);
         this.uniforms.set("u_Mouse", mouseX, mouseY);
         this.uniforms.set("u_Resolution", screenWidth, screenHeight);
         this.uniforms.set("u_Time", elapsedTime);
         this.uniforms.set("u_Color", color);
         return;
      }

      if (this.configBuffer == 0) {
         this.configBuffer = GL15C.glGenBuffers();
      }
      try (MemoryStack stack = MemoryStack.stackPush()) {
//#if MC_1_21_5
         ByteBuffer config = stack.malloc(CONFIG_SIZE);
         config.order(java.nio.ByteOrder.nativeOrder());
         for (int zeroIndex = 0; zeroIndex < CONFIG_SIZE; zeroIndex++) {
            config.put(zeroIndex, (byte)0);
         }
         config.putFloat(0, color.getRed() / 255.0F).putFloat(4, color.getGreen() / 255.0F)
            .putFloat(8, color.getBlue() / 255.0F).putFloat(12, color.getAlpha() / 255.0F)
            .putFloat(16, screenWidth).putFloat(20, screenHeight)
            .putFloat(24, mouseX).putFloat(28, mouseY)
            .putFloat(32, 1.0F).putFloat(36, elapsedTime);
//#else
         ByteBuffer config = Std140Builder.onStack(stack, CONFIG_SIZE)
            .putVec4(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F)
            .putVec2(screenWidth, screenHeight)
            .putVec2(mouseX, mouseY)
            .putFloat(1.0F)
            .putFloat(elapsedTime)
            .align(16)
            .get();
//#endif
         GL15C.glBindBuffer(GL31C.GL_UNIFORM_BUFFER, this.configBuffer);
         GL15C.glBufferData(GL31C.GL_UNIFORM_BUFFER, config, GL15C.GL_STREAM_DRAW);
         GL30C.glBindBufferBase(GL31C.GL_UNIFORM_BUFFER, CONFIG_BINDING, this.configBuffer);
      }
   }

   @Override
   public void render(Runnable draw) {
      // Both the custom shader and the bundled template can fail to compile;
      // drawing without a program renders the quad with whatever program is
      // currently bound (BaseShaderPass already refuses in this case).
      if (this.program == null) {
         return;
      }
      if (this.program.programId() < 0) {
         VulkanShaderProgram vulkan = VulkanShaderProgram.byId(this.program.programId());
         if (vulkan != null) {
            this.updateUniforms();
            vulkan.drawFullscreen(null, null, true);
         }
         return;
      }
      boolean usesConfig = this.configBlock != GL31C.GL_INVALID_INDEX;
      int previousBuffer = usesConfig ? GL11C.glGetInteger(GL31C.GL_UNIFORM_BUFFER_BINDING) : 0;
      int previousIndexedBuffer = usesConfig ? GL30C.glGetIntegeri(GL31C.GL_UNIFORM_BUFFER_BINDING, CONFIG_BINDING) : 0;
      long previousStart = previousIndexedBuffer != 0 ? GL32C.glGetInteger64i(GL31C.GL_UNIFORM_BUFFER_START, CONFIG_BINDING) : 0;
      long previousSize = previousIndexedBuffer != 0 ? GL32C.glGetInteger64i(GL31C.GL_UNIFORM_BUFFER_SIZE, CONFIG_BINDING) : 0;

      ShaderPassRenderState state = ShaderPassRenderState.INSTANCE;
      state.configure(this);
      RenderStateManager.addStates(state);
      try {
         draw.run();
      } finally {
         RenderStateManager.reset();
         if (usesConfig) {
            if (previousSize > 0) {
               GL30C.glBindBufferRange(GL31C.GL_UNIFORM_BUFFER, CONFIG_BINDING, previousIndexedBuffer, previousStart, previousSize);
            } else {
               GL30C.glBindBufferBase(GL31C.GL_UNIFORM_BUFFER, CONFIG_BINDING, previousIndexedBuffer);
            }
            GL15C.glBindBuffer(GL31C.GL_UNIFORM_BUFFER, previousBuffer);
         }
      }
   }

   @Override
   public CompiledShaderProgram compileProgram() {
      Path shaderDirectory = ConfigurationManager.SHADERS_DIRECTORY;

      Path fragmentPath = shaderDirectory.resolve("sky.frag");
      String fragmentSource;
      try {
         fragmentSource = Files.readString(fragmentPath);
      } catch (Throwable failure) {
         throw UncheckedExceptions.rethrow(failure);
      }
      String vertexSource = RenderTargetUtils.readShaderSource(
         this.vertexResource
      );

      String vertexSourceForCompile = vertexSource;
      return CompiledShaderProgram.compile(vertexSourceForCompile, fragmentSource);
   }

   public SkyboxShaderPass() {
      super("sky/base.vert", "sky/sky.frag");
      this.reload(this);
   }

   static {

      SKYBOX_MODULE = (SkyboxModule)ClientContext.getModule(SkyboxModule.class);
   }

}
