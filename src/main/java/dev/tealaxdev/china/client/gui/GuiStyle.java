package dev.tealaxdev.china.client.gui;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;

import dev.tealaxdev.china.client.modules.client.UIModule;
import dev.tealaxdev.china.client.modules.client.UIModule.StyleChoice;
import java.awt.Color;

/**
 * ClickGUI style presets.
 *
 * Plain and Slim use the user colors from the UI module. The two extra styles
 * port the look of other clients and use their own colors:
 *
 * - Exeter (sophimoo/Exeter-Addon): purple accent, dark translucent body,
 *   centered module names, active module bar on the left, panel outline.
 * - Future+ (XSelimyN/futureplus): dark rows, red accent, left accent bar on
 *   setting rows, module separator lines, hover glow, panel side edge.
 */
public final class GuiStyle {
   public static final Color EXETER_ACCENT = new Color(145, 61, 226, 255);
   public static final Color EXETER_FILL = new Color(145, 61, 226, 150);
   private static final Color EXETER_BACKGROUND = new Color(20, 20, 20, 200);
   public static final Color EXETER_HOVER = new Color(60, 60, 60, 255);
   public static final Color EXETER_ACTIVE = new Color(70, 70, 70, 255);
   private static final Color EXETER_BACKDROP = new Color(10, 10, 12, 120);

   public static final Color FUTURE_ACCENT = new Color(216, 52, 58, 255);
   public static final Color FUTURE_FILL = new Color(216, 52, 58, 150);
   private static final Color FUTURE_HEADER = new Color(12, 20, 28, 235);
   private static final Color FUTURE_BACKGROUND = new Color(10, 14, 18, 205);
   public static final Color FUTURE_ACTIVE = new Color(126, 26, 32, 255);
   public static final Color FUTURE_SUB = new Color(10, 13, 17, 200);
   private static final Color FUTURE_BACKDROP = new Color(6, 8, 12, 155);

   private GuiStyle() {
   }

   public static StyleChoice style() {
      UIModule ui = UIModule.INSTANCE;
      return ui == null ? StyleChoice.PLAIN : ui.styleSetting.getValue();
   }

   public static boolean isExeter() {
      return style() == StyleChoice.EXETER;
   }

   public static boolean isFuturePlus() {
      return style() == StyleChoice.FUTUREPLUS;
   }

   public static boolean isFullLiquid() {
      return style() == StyleChoice.FULLLIQUID;
   }

   public static boolean isStyled() {
      return isExeter() || isFuturePlus();
   }

   /** Solid accent color for headers, indicators and outlines. */
   public static Color accentSolid() {
      if (isFullLiquid()) {
         return UIModule.INSTANCE.colorSetting.getValue();
      }
      if (isExeter()) {
         return EXETER_ACCENT;
      }
      if (isFuturePlus()) {
         return FUTURE_ACCENT;
      }
      return UIModule.INSTANCE.colorSetting.getValue();
   }

   /** Translucent accent for setting fills (sliders, toggles, selected rows). */
   public static Color accentFill() {
      if (isFullLiquid()) {
         return UIModule.INSTANCE.colorSetting.getValue();
      }
      if (isExeter()) {
         return EXETER_FILL;
      }
      if (isFuturePlus()) {
         return FUTURE_FILL;
      }
      return UIModule.INSTANCE.colorSetting.getValue();
   }

   public static Color panelHeader() {
      if (isFullLiquid()) {
         return UIModule.INSTANCE.colorSetting.getValue();
      }
      if (isExeter()) {
         return EXETER_ACCENT;
      }
      if (isFuturePlus()) {
         return FUTURE_HEADER;
      }
      return UIModule.INSTANCE.colorSetting.getValue();
   }

   public static Color panelBackground() {
      if (isFullLiquid()) {
         return new Color(0, 0, 0, 0);
      }
      if (isExeter()) {
         return EXETER_BACKGROUND;
      }
      if (isFuturePlus()) {
         return FUTURE_BACKGROUND;
      }
      return UIModule.INSTANCE.backgroundSetting.getValue();
   }

   public static Color backdropTint() {
      if (isFullLiquid()) {
         return new Color(0, 0, 0, 0);
      }
      if (isExeter()) {
         return EXETER_BACKDROP;
      }
      if (isFuturePlus()) {
         return FUTURE_BACKDROP;
      }
      return UIModule.INSTANCE.tintSetting.getValue();
   }

   public static Color backdropGradient() {
      if (isFullLiquid()) {
         return new Color(0, 0, 0, 0);
      }
      if (isExeter() || isFuturePlus()) {
         return new Color(0, 0, 0, 0);
      }
      return UIModule.INSTANCE.gradientColorSetting.getValue();
   }
}
