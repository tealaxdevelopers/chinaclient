package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.GuiStyle;

/**
 * Collects the ClickGUI panel rectangles for the liquid glass pass and runs
 * the "liquid_glass" shader after the blur pass.
 */
public final class LiquidGlassRenderer {
   public static final int MAX_PANELS = 16;
   // Corner radius of the rounded panel card, in panel units. The shader and
   // the GUI panel fills use this same value so the solid panel corners line
   // up with the rounded glass shape at every panel size.
   public static final float CORNER_RADIUS = 8.0F;
   private static final float[] panelMins = new float[MAX_PANELS * 2];
   private static final float[] panelMaxs = new float[MAX_PANELS * 2];
   private static int panelCount;
   private static float opacity = 1.0F;
   private static float frosted = 0.0F;
   private static float cornerRadiusPx = 0.0F;

   private static float[] activeMins = new float[MAX_PANELS * 2];
   private static float[] activeMaxs = new float[MAX_PANELS * 2];
   private static int activeCount;
   private static float activeOpacity = 1.0F;
   private static float activeFrosted = 0.0F;
   private static float activeCornerRadiusPx = 0.0F;

   private LiquidGlassRenderer() {
   }

   /** Corner radius in panel coordinates for a panel of the given size. */
   public static float cornerRadius(float width, float height) {
      float radius = GuiStyle.isFullLiquid() ? FullLiquidStyle.CORNER_RADIUS : CORNER_RADIUS;
      return Math.min(radius, Math.min(width, height) * 0.5F);
   }

   /** Corner radius in physical pixels of the glass render target. */
   public static void setCornerRadiusPx(float value) {
      cornerRadiusPx = value;
   }

   public static void reset() {
      panelCount = 0;
      opacity = 1.0F;
      frosted = 0.0F;
      cornerRadiusPx = 0.0F;
   }

   public static void setOpacity(float value) {
      opacity = value;
   }

   public static void setFrosted(boolean value) {
      frosted = value ? 1.0F : 0.0F;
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

   public static float getActiveFrosted() {
      return activeFrosted;
   }

   public static float getActiveCornerRadiusPx() {
      return activeCornerRadiusPx;
   }

   public static void render() {
      final float[] mins = panelMins.clone();
      final float[] maxs = panelMaxs.clone();
      final int count = panelCount;
      final float capturedOpacity = opacity;
      final float capturedFrosted = frosted;
      final float capturedCornerRadiusPx = cornerRadiusPx;
      Runnable task = () -> {
         activeMins = mins;
         activeMaxs = maxs;
         activeCount = count;
         activeOpacity = capturedOpacity;
         activeFrosted = capturedFrosted;
         activeCornerRadiusPx = capturedCornerRadiusPx;
         String passId = GuiStyle.isFullLiquid()
            ? "full_liquid"
            : "liquid_glass";
         ClientContext.shaderRegistry.render(passId, () -> {
         });
      };
      //#if MC_1_21_11
      task.run();
      //#else
      GuiDeferredDraws.submitTask(task);
      //#endif
   }
}
