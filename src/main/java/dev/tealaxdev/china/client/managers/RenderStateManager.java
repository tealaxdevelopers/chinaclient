package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.render.RenderState;
import dev.tealaxdev.china.client.render.RenderUtils;

import com.mojang.blaze3d.opengl.GlStateManager;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Arrays;
import java.util.List;
import org.lwjgl.opengl.GL20C;
import org.lwjgl.opengl.GL32C;

public final class RenderStateManager {
   private static final List<RenderState> registeredStates = new ObjectArrayList<>();
   public static final RenderState BLENDED_SMOOTH_LINES = entering -> {
      if (entering) {
         GlStateManager._enableBlend();
         if (!RenderUtils.isVulkan()) {
            GL32C.glEnable(GL32C.GL_LINE_SMOOTH);
         }
      } else {
         if (!RenderUtils.isVulkan()) {
            GL32C.glDisable(GL32C.GL_LINE_SMOOTH);
         }
         GlStateManager._disableBlend();
      }
   };
   public static final RenderState THROUGH_WALLS = entering -> {
      if (entering) {
         GlStateManager._depthMask(false);
         GlStateManager._disableDepthTest();
         if (!RenderUtils.isVulkan()) {
            GL20C.glDepthRange(0.0, 0.1);
         }
      } else {
         GlStateManager._depthMask(true);
         GlStateManager._enableDepthTest();
         if (!RenderUtils.isVulkan()) {
            GL20C.glDepthRange(0.0, 1.0);
         }
      }
   };
   public static final RenderState POLYGON_OFFSET = entering -> {
      if (entering) {
         GlStateManager._enablePolygonOffset();
         GlStateManager._polygonOffset(1.0F,-5e+05F);
         GlStateManager._enableBlend();
         GlStateManager._disableCull();
      } else {
         // Restore the GL defaults, not the enter value negated: the cached
         // factors survive the disable in GlStateManager and would be applied
         // by any later enable that does not set its own values first.
         GlStateManager._polygonOffset(0.0F, 0.0F);
         GlStateManager._disableBlend();
         GlStateManager._enableCull();
         GlStateManager._disablePolygonOffset();
      }
   };
   public static final RenderState POLYGON_OFFSET_THROUGH_WALLS = RenderStateManager.POLYGON_OFFSET
      .then(
         THROUGH_WALLS
      );
   private static boolean active;

   public static void reset() {
      try {
//#if MC_1_21_11
//#else
         if (active) {
            applyRegistered(false);
         }
//#endif
      } finally {
         registeredStates.clear();
         active = false;
      }
   }

   public static void runWithStates(
      Runnable draw, RenderState... states
   ) {
      addStates(states);
      // reset() must run even when the draw throws. Otherwise active stays true,
      // registeredStates keeps the state, and GlCommandEncoderMixin applies it
      // to every later draw (the leaked-post-process-state black screen path).
      try {
         draw.run();
      }
//#if MC_1_21_11
      catch (RuntimeException | Error failure) {
         // A TAIL inject never runs when the draw throws; this branch's reset()
         // only clears the registry, so restore here to keep the saved program
         // and texture binding from leaking into every later draw.
         applyRegistered(false);
         throw failure;
      }
//#else
//#endif
      finally {
         reset();
      }
   }

   public static void addStates(RenderState... states) {
//#if MC_1_21_11
      registeredStates.addAll(Arrays.asList(states));
//#else
      for (RenderState state : states) {
         if (!registeredStates.contains(state)) {
            registeredStates.add(state);
         }
      }
//#endif
      active = true;
   }

   public static void applyRegistered(boolean entering) {
      if (active) {
         for (RenderState state : registeredStates) {
            state.apply(entering);
         }
      }
   }

   public static boolean isActive() {
      return active;
   }
}

