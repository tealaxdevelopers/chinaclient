package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientContext;

/**
 * Collects the ClickGUI panel rectangles for the liquid glass pass and runs
 * the "liquid_glass" shader after the blur pass.
 */
public final class LiquidGlassRenderer {
   public static final int MAX_PANELS = 16;
   private static final float[] panelMins = new float[MAX_PANELS * 2];
   private static final float[] panelMaxs = new float[MAX_PANELS * 2];
   private static int panelCount;
   private static float opacity = 1.0F;

   private static float[] activeMins = new float[MAX_PANELS * 2];
   private static float[] activeMaxs = new float[MAX_PANELS * 2];
   private static int activeCount;
   private static float activeOpacity = 1.0F;

   private LiquidGlassRenderer() {
   }

   public static void reset() {
      panelCount = 0;
      opacity = 1.0F;
   }

   public static void setOpacity(float value) {
      opacity = value;
   }

   public static void addPanel(float u0, float v0, float u1, float v1) {
      if (panelCount >= MAX_PANELS) {
         return;
      }
      int index = panelCount * 2;
      panelMins[index] = u0;
      panelMins[index + 1] = v0;
      panelMaxs[index] = u1;
      panelMaxs[index + 1] = v1;
      panelCount++;
   }

   public static boolean hasPanels() {
      return panelCount > 0;
   }

   public static int getActiveCount() {
      return activeCount;
   }

   public static float[] getActiveMins() {
      return activeMins;
   }

   public static float[] getActiveMaxs() {
      return activeMaxs;
   }

   public static float getActiveOpacity() {
      return activeOpacity;
   }

   public static void render() {
      final float[] mins = panelMins.clone();
      final float[] maxs = panelMaxs.clone();
      final int count = panelCount;
      final float capturedOpacity = opacity;
      Runnable task = () -> {
         activeMins = mins;
         activeMaxs = maxs;
         activeCount = count;
         activeOpacity = capturedOpacity;
         ClientContext.shaderRegistry.render("liquid_glass", () -> {
         });
      };
      //#if MC_1_21_11
      task.run();
      //#else
      GuiDeferredDraws.submitTask(task);
      //#endif
   }
}
