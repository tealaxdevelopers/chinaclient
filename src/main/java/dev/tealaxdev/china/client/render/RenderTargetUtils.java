package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientAccess;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
//#if MC_26_2
import dev.tealaxdev.china.mixin.GameRendererAccessor;
//#else
import dev.tealaxdev.china.mixin.MinecraftAccessor;
//#endif
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import org.apache.commons.io.IOUtils;

public final class RenderTargetUtils implements ClientAccess {
   private static final Deque<TargetState> savedTargets = new ArrayDeque<>();

   public static void popFramebuffer() {
      ((LevelRendererFramebufferAccess)ClientAccess.mc().levelRenderer).cnclient$popFramebuffer();
   }

   public static void restoreRenderTargets() {
      // overrideRenderTargets can fail before it pushes a state (the
      // levelrenderer framebuffer push happens first). Callers restore from a
      // finally block, so an empty deque must be a no-op instead of throwing
      // NoSuchElementException and masking the original failure.
      if (savedTargets.isEmpty()) {
         return;
      }
      // Peek and only consume the entry once the framebuffer pop succeeded:
      // popping first left the framebuffer stack and the saved state off by
      // one forever when the pop threw.
      TargetState previous = savedTargets.peek();
      popFramebuffer();
      savedTargets.pop();
      setMainRenderTarget(previous.mainTarget());
//#if MC_1_21_5
//#else
      RenderSystem.outputColorTextureOverride = previous.colorOverride();
      RenderSystem.outputDepthTextureOverride = previous.depthOverride();
//#endif
   }

   private RenderTargetUtils() {
      throw new AssertionError();
   }

   public static void pushFramebuffer(RenderTarget target) {
      ((LevelRendererFramebufferAccess)ClientAccess.mc().levelRenderer)
         .cnclient$pushFramebuffer(target);
   }

   public static void overrideRenderTargets(RenderTarget target) {
      TargetState previous = new TargetState(
//#if MC_1_21_5
         ClientAccess.mc().getMainRenderTarget(), null, null
//#else
         ClientAccess.mc().getMainRenderTarget(),
         RenderSystem.outputColorTextureOverride,
         RenderSystem.outputDepthTextureOverride
//#endif
      );
      pushFramebuffer(target);
      savedTargets.push(previous);
      setMainRenderTarget(target);
      // RenderType prefers these overrides over its render target.
//#if MC_1_21_5
//#else
      RenderSystem.outputColorTextureOverride = null;
      RenderSystem.outputDepthTextureOverride = null;
//#endif
   }

   private record TargetState(RenderTarget mainTarget, GpuTextureView colorOverride, GpuTextureView depthOverride) {}

   public static void setMainRenderTarget(RenderTarget target) {
      // 26.2 moved Minecraft.mainRenderTarget onto GameRenderer.
//#if MC_26_2
      ((GameRendererAccessor)ClientAccess.mc().gameRenderer).cnclient$setMainRenderTarget(target);
//#else
      ((MinecraftAccessor)ClientAccess.mc()).cnclient$setFramebuffer(target);
//#endif
   }

   /**
    * Width of the target being rendered into. GUI/render code must use this
    * instead of the window size: mods such as RenderScale change the render
    * resolution independently of the window.
    */
   public static int getRenderWidth() {
      RenderTarget target = ClientAccess.mc().getMainRenderTarget();
      if (target != null && target.width > 0) {
         return target.width;
      }
      return ClientAccess.mc().getWindow().getScreenWidth();
   }

   public static int getRenderHeight() {
      RenderTarget target = ClientAccess.mc().getMainRenderTarget();
      if (target != null && target.height > 0) {
         return target.height;
      }
      return ClientAccess.mc().getWindow().getScreenHeight();
   }

   public static String readShaderSource(String resourcePath) {
      // getResourceAsStream returns null for a missing shader. The old assert
      // was compiled out at runtime, so that path threw an uncaught NPE and
      // the stream was never closed on any path.
      try (InputStream stream = BaseShaderPass.class.getResourceAsStream("/assets/cnclient/shaders/" + resourcePath)) {
         if (stream == null) {
            // An empty source compiles into an unrelated shader error; name
            // the real cause in the log.
            logger.warn("Missing shader source {}", resourcePath);
            return "";
         }
         return IOUtils.toString(stream, StandardCharsets.UTF_8);
      } catch (IOException failure) {
         logger.warn("Could not read shader source {}", resourcePath, failure);
         return "";
      }
   }
}
