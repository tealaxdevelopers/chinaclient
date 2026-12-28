package dev.tealaxdev.china.client.gui;

import dev.tealaxdev.china.client.modules.client.UIModule;
import java.awt.Color;

/**
 * Visual values copied from water.wtf (DropdownGui, GuiTheme, Theme,
 * HudOverlay) so that the "Full Liquid" style matches the water.wtf GUI 1:1:
 * column size, row size, padding, corner radius, colors, toggles, sliders and
 * the liquid glass tint.
 */
public final class FullLiquidStyle {
   private FullLiquidStyle() {
   }

   // water.wtf DropdownGui: W = 122, HEADER = 20, ROW = 20, SLIDER_ROW = 26,
   // PAD = 3, RADIUS = 9; columns start at x = 12, gap W + 8. The search bar
   // now sits at the bottom, so the columns default to the top of the screen.
   public static final int PANEL_WIDTH = 122;
   public static final int PANEL_GAP = 8;
   public static final int START_X = 12;
   public static final int START_Y = 5;
   public static final int HEADER_HEIGHT = 20;
   public static final int ROW_HEIGHT = 20;
   public static final int ROW_GAP = 2;
   public static final int SLIDER_ROW_HEIGHT = 26;
   public static final float CORNER_RADIUS = 9.0F;

   // water Theme.DEFAULT_ACCENT = 0xB8DDB0
   public static final Color ACCENT = new Color(0xB8, 0xDD, 0xB0, 255);
   // HudOverlay: tint follows the accent, lightened 35% toward white
   public static final Color GLASS_TINT = new Color(208, 236, 196, 255);

   // Text and control colors from DropdownGui
   public static final Color TEXT_OFF = new Color(0xDA, 0xDC, 0xE2, 255);
   public static final Color TEXT_ON = new Color(255, 255, 255, 255);
   public static final Color TEXT_TITLE = new Color(255, 255, 255, 255);
   public static final Color TEXT_SETTING = new Color(0xD0, 0xD3, 0xDA, 255);
   public static final Color TEXT_CHEVRON = new Color(0xB8, 0xBC, 0xC6, 255);
   public static final Color BIND_TEXT = new Color(0xE2, 0xE4, 0xEA, 255);

   // 0xFF101216 at 0.35 alpha (column background over the glass)
   public static final Color ROW_BODY = new Color(16, 18, 22, 89);
   // 0xFFFFFFFF at 0.08 alpha (row hover)
   public static final Color ROW_HOVER = new Color(255, 255, 255, 20);
   // 0xFF000000 at 0.18 alpha (setting row box)
   public static final Color SETTING_BOX = new Color(0, 0, 0, 46);
   // 0xFF000000 at 0.30 alpha (bind pill)
   public static final Color BIND_BG = new Color(0, 0, 0, 77);
   // 0xFF3A3D45 (toggle off / slider track)
   public static final Color TOGGLE_OFF = new Color(0x3A, 0x3D, 0x45, 255);
   // 0xFF2C2F36 at 0.85 alpha (mode pill)
   public static final Color CONTROL_BG = new Color(0x2C, 0x2F, 0x36, 217);

   /** Full Liquid accent: follows the single UI "Color" setting. */
   public static Color accent() {
      UIModule ui = UIModule.INSTANCE;
      return ui == null ? ACCENT : ui.colorSetting.getValue();
   }

   /** Glass tint: accent lightened 35% toward white (water HudOverlay). */
   public static Color glassTint() {
      Color base = accent();
      return new Color(
         Math.round(base.getRed() + (255 - base.getRed()) * 0.35F),
         Math.round(base.getGreen() + (255 - base.getGreen()) * 0.35F),
         Math.round(base.getBlue() + (255 - base.getBlue()) * 0.35F),
         255
      );
   }

   /** water.wtf DropdownGui approach(): per-frame 0.3 lerp with 0.002 snap. */
   public static float approach(float value, float target) {
      value += (target - value) * 0.3F;
      if (Math.abs(target - value) < 0.002F) {
         value = target;
      }
      return value;
   }

   /** ARGB int of a color with its alpha scaled by {@code mult}. */
   public static int argb(Color color, float mult) {
      int alpha = Math.max(0, Math.min(255, Math.round(color.getAlpha() * mult)));
      return (alpha << 24) | (color.getRGB() & 0x00FFFFFF);
   }

   public static Color lerp(Color from, Color to, float t) {
      if (t <= 0.0F) {
         return from;
      }
      if (t >= 1.0F) {
         return to;
      }
      int a = Math.round(from.getAlpha() + (to.getAlpha() - from.getAlpha()) * t);
      int r = Math.round(from.getRed() + (to.getRed() - from.getRed()) * t);
      int g = Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * t);
      int b = Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * t);
      return new Color(r, g, b, a);
   }
}
