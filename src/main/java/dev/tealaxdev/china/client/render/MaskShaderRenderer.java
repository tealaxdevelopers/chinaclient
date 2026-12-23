package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.managers.RenderTargetRegistry;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import net.minecraft.client.Minecraft;

public final class MaskShaderRenderer implements ClientAccess {
   public static final RenderTarget MASK_TARGET = RenderTargetRegistry.createRenderTarget(
      "cnclient_blur"
   );
   public static final RenderTarget HORIZONTAL_TARGET = RenderTargetRegistry.createRenderTarget(
      "cnclient_blur_horizontal"
   );
   public static final RenderTarget VERTICAL_TARGET = RenderTargetRegistry.createRenderTarget(
      "cnclient_blur_vertical"
   );
   private static float blurWidth;
   private static float bloom;
   private static float opacity;
   private static float modulate;

   public static float getBlurWidth() {
      return blurWidth;
   }

   public static float getBloom() {
      return bloom;
   }

   public static float getModulate() {
      return modulate;
   }

   public static void setParameters(
      float width, float bloomStrength, float maskOpacity, float modulation
   ) {
      blurWidth = width;
      bloom = bloomStrength;
      opacity = maskOpacity;
      modulate = modulation;
   }

   public static float getOpacity() {
      return opacity;
   }

   public static void renderBlur(Runnable drawMask, float width) {
//#if MC_1_21_11
//#else
      renderBlur(drawMask, width, false);
   }

   /**
    * Fullscreen background blur. It must sample the main target before the
    * vanilla GUI pass, otherwise the hotbar/HUD already drawn by GuiRenderer is
    * blurred together with the world.
    */
   public static void renderBackgroundBlur(Runnable drawMask, float width) {
      renderBlur(drawMask, width, true);
   }

   private static void renderBlur(Runnable drawMask, float width, boolean beforeGui) {
//#endif
      // A zero kernel only copies the input: skip the mask capture and the
      // two fullscreen passes it would queue.
      if (width <= 0.0F) {
         return;
      }
      if (drawMask == null) {
         // Nothing to mask: the effect would blur whatever a previous frame
         // left in MASK_TARGET.
         return;
      }
      blurWidth = width;
//#if MC_1_21_11
//#else
      if (GuiDeferredDraws.deferEnabled) {
         // MC 26.1.2: mientras la fase extract no pinta al main target, la
         // secuencia mascarar->efecto se graba en la cola diferida (quads de
         // la mascara capturados en una sublista) y GameRendererMixin la
         // ejecuta tras el pase vanilla GuiRenderer.render, con el mismo
         // orden del contrato 1.21.11 (clear mask -> swap -> draw -> restore
         // -> composite).
         GuiDeferredDraws.beginMaskCapture();
         try {
            if (drawMask != null) {
               drawMask.run();
            }
         } finally {
            GuiDeferredDraws.endMaskCapture(
               () -> executeMaskCaptureSetup(null, Color.WHITE),
               () -> renderBlurEffect(width),
               beforeGui
            );
         }
         return;
      }

//#endif
      captureMask(drawMask);
      renderEffect("blur_mask");
   }

//#if MC_1_21_11
//#else
   private static void executeMaskCaptureSetup(Color clearColor, Color fallback) {
      RenderUtils.clearColor(
         MASK_TARGET,
         clearColor == null ? fallback : clearColor
      );
      RenderUtils.clearDepth(
         MASK_TARGET
      );
      RenderTargetUtils.setMainRenderTarget(
         MASK_TARGET
      );
   }

   private static void renderBlurEffect(float width) {
      // The queued effect runs after the whole extract phase; another blur
      // caller may have overwritten the shared blurWidth by then. Re-apply the
      // width captured with this mask so each queued blur keeps its own.
      blurWidth = width;
      ClientContext.shaderRegistry
         .render("blur_mask", () -> {});
   }

//#endif
   public static void captureMask(Runnable drawMask) {
      captureMask(drawMask, Color.WHITE);
   }

   public static void captureMask(Runnable drawMask, Color clearColor) {
      RenderSystem.assertOnRenderThread();
//#if MC_1_21_11
//#else
      if (GuiDeferredDraws.deferEnabled) {
         // grabar: los quads de la mascara van a una sublista y el setup
         // (clear + swap) se ejecuta cuando el drenaje alcanza la tarea.
         GuiDeferredDraws.beginMaskCapture();
         try {
            if (drawMask != null) {
               drawMask.run();
            }
         } finally {
            GuiDeferredDraws.endMaskCapture(
               () -> executeMaskCaptureSetup(clearColor, null),
               null
            );
         }
         return;
      }

//#endif
      RenderTarget mainTarget = Minecraft.getInstance().getMainRenderTarget();
      if (drawMask != null) {
         RenderUtils.clearColor(
            MASK_TARGET, clearColor
         );
         RenderUtils.clearDepth(
            MASK_TARGET
         );
         RenderTargetUtils.setMainRenderTarget(
            MASK_TARGET
         );
         try {
            drawMask.run();
         } finally {
            // Same restore on both branches: a failing mask draw must never
            // leave MASK_TARGET bound as the main framebuffer.
            RenderTargetUtils.setMainRenderTarget(mainTarget);
         }
      }
   }

   public static void renderEffect(String effectId) {
//#if MC_1_21_11
//#else
      // MC 26.1.2: en fase extract el composite difiere con la cola (ver
      // GuiDeferredDraws); fuera de esa fase queda inmediato como en
      // 1.21.11 (rutas de mundo como ChamsModule).
      // The parameters live in shared statics and another mask effect queued
      // later in the same frame overwrites them before the drain runs; keep a
      // snapshot with this task so each queued render keeps its own values.
      float capturedWidth = blurWidth;
      float capturedBloom = bloom;
      float capturedOpacity = opacity;
      float capturedModulate = modulate;
      GuiDeferredDraws.submitTask(() -> {
         setParameters(capturedWidth, capturedBloom, capturedOpacity, capturedModulate);
         renderEffectImmediate(effectId);
      });
   }

   private static void renderEffectImmediate(String effectId) {
//#endif
      ClientContext.shaderRegistry
         .render(effectId, () -> {});
   }

}

