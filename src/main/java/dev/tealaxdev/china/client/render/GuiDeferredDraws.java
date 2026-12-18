//#if MC_26_1_2
package dev.tealaxdev.china.client.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.ScissorState;
import com.mojang.blaze3d.vertex.MeshData;
import dev.tealaxdev.china.client.ClientAccess;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * Deferred client draws.
 */
public final class GuiDeferredDraws {
   private static final class DrawAction {
      private RenderType type;
      private final MeshData mesh;
      private final boolean scissorEnabled;
      private final int scissorX;
      private final int scissorY;
      private final int scissorWidth;
      private final int scissorHeight;

      private DrawAction(RenderType type, MeshData mesh, ScissorState scissor) {
         this.type = type;
         this.mesh = mesh;
         this.scissorEnabled = scissor.enabled();
         this.scissorX = scissor.x();
         this.scissorY = scissor.y();
         this.scissorWidth = scissor.width();
         this.scissorHeight = scissor.height();
      }
   }

   /** Tarea GPU arbitraria (efecto shader, blit) que corre en el drenaje. */
   private record TaskAction(Runnable task) {
   }

   /** Secuencia вариан mascara: quads capturados + setup + effecto. */
   private static final class MaskAction {
      private final List<DrawAction> maskDraws;
      private final Runnable setup;
      private final Runnable effect;

      private MaskAction(List<DrawAction> maskDraws, Runnable setup, Runnable effect) {
         this.maskDraws = maskDraws;
         this.setup = setup;
         this.effect = effect;
      }
   }

   private static final List<Object> QUEUE = new ArrayList<>();
   /** Fullscreen post effects that must sample the world before the GUI pass. */
   private static final List<Object> PRE_GUI_QUEUE = new ArrayList<>();
   /** Capturas de mascara anidadas: la ultima abierta es maskCapture. */
   private static final ArrayDeque<List<DrawAction>> MASK_CAPTURE_STACK = new ArrayDeque<>();
   private static List<DrawAction> maskCapture;
   /** Active mientras GameRendererMixin recorre extractGui. */
   public static boolean deferEnabled;

   private GuiDeferredDraws() {
   }

   public static void submit(RenderType type, MeshData mesh) {
      if (type == null || mesh == null) {
         if (mesh != null) {
            mesh.close();
         }
         return;
      }

      DrawAction action = new DrawAction(type, mesh, RenderSystem.getScissorStateForRenderTypeDraws());
      if (maskCapture != null) {
         maskCapture.add(action);
      } else if (deferEnabled) {
         QUEUE.add(action);
      } else {
         // fase no diferible (mundo/otros): submit inmediato como antes de
         // la deferral 26.1.2.
         //#if MC_26_2
         MeshDrawContext.draw(type, mesh);
         //#else
         type.draw(mesh);
         //#endif
      }
   }

   /**
    * Difiere la tarea cuando el drenaje esta activo barren la fase extract;
    * fuera de esa fase la ejecuta inmediato (rutas de mundo como ChamsModule
    * dependen de orden GPU inmediato).
    */
   public static void submitTask(Runnable task) {
      if (task != null) {
         if (deferEnabled) {
            QUEUE.add(new TaskAction(task));
         } else {
            task.run();
         }
      }
   }

   /** Comienza a capturar quads para una mascara; el caller debe cerrarla. */
   public static void beginMaskCapture() {
      // Anidar capturas (una mascara dibujada dentro de otra) no debe
      // descartar la lista exterior: sus meshes quedarian sin dueno y el
      // end exterior emparejaria con la lista equivocada.
      if (maskCapture != null) {
         MASK_CAPTURE_STACK.addLast(maskCapture);
      }
      maskCapture = new ArrayList<>();
   }

   /**
    * Cierra la captura de mascara y graba la secuencia completa: setup (clear
    * + swap de main target), draw de los quads capturados y effecto final.
    */
   public static void endMaskCapture(Runnable setup, Runnable effect) {
      endMaskCapture(setup, effect, false);
   }

   public static void endMaskCapture(Runnable setup, Runnable effect, boolean beforeGui) {
      List<DrawAction> captured = maskCapture;
      maskCapture = MASK_CAPTURE_STACK.pollLast();
      if (captured == null || captured.isEmpty()) {
         return;
      }

      (beforeGui ? PRE_GUI_QUEUE : QUEUE).add(new MaskAction(captured, setup, effect));
   }

   public static boolean hasPreGuiPending() {
      return !PRE_GUI_QUEUE.isEmpty();
   }

   /** Queue-first-thing each frame drain. */
   public static boolean hasPending() {
      return !QUEUE.isEmpty();
   }

   public static void drawPreGui() {
      List<Object> queue = new ArrayList<>(PRE_GUI_QUEUE);
      PRE_GUI_QUEUE.clear();
      drawQueue(queue);
   }

   public static void drawAll() {
      List<Object> queue = new ArrayList<>(QUEUE);
      QUEUE.clear();
      drawQueue(queue);
   }

   private static void drawQueue(List<Object> queue) {
      ScissorState scissor = RenderSystem.getScissorStateForRenderTypeDraws();
      int i = 0;
      try {
      for (; i < queue.size(); i++) {
         Object action = queue.get(i);
         if (action instanceof DrawAction draw) {
            applyScissor(scissor, draw);
            //#if MC_26_2
            MeshDrawContext.draw(draw.type, draw.mesh);
            //#else
            draw.type.draw(draw.mesh);
            //#endif
            scissor.disable();
         } else if (action instanceof TaskAction task) {
            task.task().run();
         } else if (action instanceof MaskAction mask) {
   RenderTarget savedMain = ClientAccess.mc().getMainRenderTarget();
   int drawIndex = 0;
   boolean drawing = false;
   try {
      if (mask.setup != null) {
         mask.setup.run();
      }
      drawing = true;
      for (; drawIndex < mask.maskDraws.size(); drawIndex++) {
         DrawAction draw = mask.maskDraws.get(drawIndex);
         applyScissor(scissor, draw);
         try {
            //#if MC_26_2
            MeshDrawContext.draw(draw.type, draw.mesh);
            //#else
            draw.type.draw(draw.mesh);
            //#endif
         } finally {
            scissor.disable();
         }
      }
   } catch (RuntimeException | Error failure) {
      // RenderType.draw closes the failing mesh itself; only the draws that
      // were never submitted still own native memory.
      int firstUnowned = drawing ? drawIndex + 1 : drawIndex;
      for (int remaining = firstUnowned; remaining < mask.maskDraws.size(); remaining++) {
         mask.maskDraws.get(remaining).mesh.close();
      }
      throw failure;
   } finally {
      RenderTargetUtils.setMainRenderTarget(savedMain);
      scissor.disable();
   }
            if (mask.effect != null) {
               mask.effect.run();
            }
         }
      }
      } catch (RuntimeException | Error failure) {
         // Meshes behind the failing action own native memory; release them
         // instead of dropping the rest of the queue on the floor.
         if (i + 1 < queue.size()) {
            closeQueued(queue.subList(i + 1, queue.size()));
         }
         throw failure;
      } finally {
         scissor.disable();
      }
   }

   private static void applyScissor(ScissorState scissor, DrawAction draw) {
      if (draw.scissorEnabled) {
         scissor.enable(draw.scissorX, draw.scissorY, draw.scissorWidth, draw.scissorHeight);
      } else {
         scissor.disable();
      }
   }

   public static void clear() {
      // Queued meshes own native memory; dropping them without close() leaks
      // it every time the queue is cleared (screen change, disconnect).
      closeQueued(QUEUE);
      closeQueued(PRE_GUI_QUEUE);
      if (maskCapture != null) {
         closeDraws(maskCapture);
      }
      while (!MASK_CAPTURE_STACK.isEmpty()) {
         closeDraws(MASK_CAPTURE_STACK.removeLast());
      }
      maskCapture = null;
   }

   private static void closeQueued(List<Object> queue) {
      for (Object action : queue) {
         if (action instanceof DrawAction draw) {
            draw.mesh.close();
         } else if (action instanceof MaskAction mask) {
            closeDraws(mask.maskDraws);
         }
      }
      queue.clear();
   }

   private static void closeDraws(List<DrawAction> draws) {
      for (DrawAction draw : draws) {
         draw.mesh.close();
      }
      draws.clear();
   }
}
//#endif
