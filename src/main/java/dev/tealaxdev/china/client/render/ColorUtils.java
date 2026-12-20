package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.modules.client.UIModule;
import dev.tealaxdev.china.client.utils.math.MathUtils;

import java.awt.Color;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class ColorUtils {
   public static final Color TRANSPARENT = new Color(0, 0, 0, 0);

   // ARGB.color overloads that exist on every supported version; 1.21.5 lacks the
   // (float alpha, int rgb) form, so shared code goes through these.
   public static int argb(float alpha, int rgb) {
      return ARGB.color(Mth.floor(alpha * 255.0F), rgb);
   }

   public static int argb(int alpha, int rgb) {
      return ARGB.color(alpha, rgb);
   }

   public static int argb(int alpha, int red, int green, int blue) {
      return ARGB.color(alpha, red, green, blue);
   }

   public static int argb(int red, int green, int blue) {
      return ARGB.color(red, green, blue);
   }

   public static int scaleAlpha(int color, float factor) {
      return ARGB.color(
         (int)(ARGB.alpha(color) * factor), ARGB.red(color), ARGB.green(color), ARGB.blue(color)
      );
   }

   public static Color getLatencyColor(int latency) {
      float progress = MathUtils.rangeProgress(latency, 30.0F, 150.0F);
      return progress <= 0.5F ? new Color(progress * 2.0F, 1.0F, 0.0F) : new Color(0.8F, 1.0F - (progress - 0.5F) * 2.0F, 0.0F);
   }

   public static int getHealthColor(double healthRatio) {
      float progress = (float)Mth.clamp(healthRatio - 0.20000000298023224D, 0.0D, 1.0D);
      float brightness = 1.0F;
      if (healthRatio <= 0.20000000298023224D) {
         brightness = (float)Mth.clamp(healthRatio / 0.20000000298023224D, 0.5D, 1.0D);
      }
      float red = Mth.clamp(2.0F * (1.0F - progress), 0.3F, 1.0F) * brightness;
      float green = Math.min(2.0F * progress, 1.0F) * brightness;
      float blue = 0.3F * brightness;
      return ARGB.colorFromFloat(1.0F, red, green, blue);
   }

   public static int modulateWithShaderColor(int argb) {
      return modulateArgb(
         argb, RenderUtils.getRenderColor()
      );
   }

   public static Color fromArgb(int argb) {
      return new Color(argb, true);
   }

   public static Color getThemeColor() {
      return UIModule.INSTANCE.colorSetting.getValue();
   }

   public static Color parseHexColor(String text) {
      if (text.startsWith("#")) {
         text = text.substring(1);
      }

      int length = text.length();
      if (length == 3) {
         char[] characters = text.toCharArray();
         text = ""
            + characters[0]
            + characters[0]
            + characters[1]
            + characters[1]
            + characters[2]
            + characters[2];
         length = 6;
      }

      if (length != 6 && length != 8) {
         throw new IllegalArgumentException();
      }

      boolean hasAlpha = length == 8;
      int[] channels = new int[hasAlpha ? 4 : 3];
      for (int index = 0; index < (hasAlpha ? 4 : 3); index++) {
         channels[index] = Integer.parseInt(text.substring(index * 2, (index + 1) * 2), 16);
      }

      int channelOffset = hasAlpha ? 1 : 0;
      return new Color(
         channels[channelOffset],
         channels[1 + channelOffset],
         channels[2 + channelOffset],
         hasAlpha ? channels[0] : 255
      );
   }

   private ColorUtils() {
   }

   public static Vec3 toRgbVector(Color color) {
      return new Vec3(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F);
   }

   public static Color darken(Color color, float factor) {
      return new Color(
         Math.max((int)(color.getRed() * factor), 0), Math.max((int)(color.getGreen() * factor), 0), Math.max((int)(color.getBlue() * factor), 0), color.getAlpha()
      );
   }

   private static String toHexComponent(int channel) {
      return (channel < 16 ? "0" : "") + Integer.toHexString(channel);
   }

   public static String formatRgb(Color color, boolean includeAlpha) {
      if (!includeAlpha) {
         return "rgb(%d, %d, %d)".formatted(color.getRed(), color.getGreen(), color.getBlue());
      } else {
         return "rgba(%d, %d, %d, %d)".formatted(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
      }
   }

   public static Color pulse(
      Color firstColor, Color secondColor, double period, double offset
   ) {
      double phase = (System.currentTimeMillis() + offset) % period / period;
      return phase > MathConstants.HALF
         ? blend(
            secondColor,
            firstColor,
            (float)((phase - MathConstants.HALF) * 2.0)
         )
         : blend(firstColor, secondColor, (float)(phase * 2.0));
   }

   public static Color rainbow(
      int offset, float saturation, float brightness, int alpha
   ) {
      return rainbow(
         MathConstants.FULL_TURN_DEGREES, offset, saturation, brightness, alpha
      );
   }

   public static int modulateArgb(
      int argb, int redMultiplier, int greenMultiplier, int blueMultiplier, int alphaMultiplier
   ) {
      int alpha = (argb >>> 24 & 255) * alphaMultiplier >> 8;
      int red = (argb >>> 16 & 255) * redMultiplier >> 8;
      int green = (argb >>> 8 & 255) * greenMultiplier >> 8;
      int blue = (argb & 255) * blueMultiplier >> 8;
      return alpha << 24 | red << 16 | green << 8 | blue;
   }

   public static int modulateArgb(int argb, int[] multipliers) {
      return modulateArgb(
         argb,
         multipliers[0],
         multipliers[1],
         multipliers[2],
         multipliers[3]
      );
   }

   public static Color rainbow(
      int period, int offset, float saturation, float brightness, int alpha
   ) {
      double phase = Math.ceil((System.currentTimeMillis() + offset) / 20.0);
      phase %= period;
      Color color = Color.getHSBColor((float)(phase / period), saturation, brightness);
      return withAlpha(color, alpha);
   }

   public static int packArgb(
      int red, int green, int blue, int alpha
   ) {
      return (alpha & 255) << 24 | (red & 255) << 16 | (green & 255) << 8 | blue & 255;
   }

   public static Color blend(Color firstColor, Color secondColor, float firstWeight) {
      // Clamp instead of catching: an out-of-range weight used to throw from
      // the Color constructor and get swallowed with a stack-trace print.
      float weight = Float.isNaN(firstWeight) ? 0.0F : Mth.clamp(firstWeight, 0.0F, 1.0F);
      return new Color(
         (int)(firstColor.getRed() * weight + secondColor.getRed() * (1.0F - weight)),
         (int)(firstColor.getGreen() * weight + secondColor.getGreen() * (1.0F - weight)),
         (int)(firstColor.getBlue() * weight + secondColor.getBlue() * (1.0F - weight)),
         (int)(firstColor.getAlpha() * weight + secondColor.getAlpha() * (1.0F - weight))
      );
   }

   public static Color withAlpha(Color color, float alpha) {
      // Round without clamping let alpha > 1 overflow past 255 and the Color
      // constructor throw; the int overload clamps, so this one must too.
      return withAlpha(color, Mth.clamp(Math.round(alpha * 255.0F), 0, 255));
   }

   public static int packArgb(
      float red, float green, float blue, float alpha
   ) {
      // Truncate then clamp: an event handler handing back 1.2F for a channel
      // used to wrap through & 255 (a bright glow became a dark, wrong hue).
      // Clamping keeps the exact old result for every in-range value.
      int packedAlpha = Mth.clamp((int)(alpha * 255.0F), 0, 255);
      int packedRed = Mth.clamp((int)(red * 255.0F), 0, 255);
      int packedGreen = Mth.clamp((int)(green * 255.0F), 0, 255);
      int packedBlue = Mth.clamp((int)(blue * 255.0F), 0, 255);
      return packedAlpha << 24 | packedRed << 16 | packedGreen << 8 | packedBlue;
   }

   public static Color brighten(Color color, float factor) {
      // factor == 1 makes 1/(1-factor) +Infinity -> (int) Integer.MAX_VALUE;
      // factor <= 0 / > 1 produce negative or NaN channels. None of these
      // brighten, so keep the original color instead of a corrupt one.
      if (!(factor > 0.0F && factor < 1.0F)) {
         return color;
      }
      int red = color.getRed();
      int green = color.getGreen();
      int blue = color.getBlue();
      int alpha = color.getAlpha();
      int minimumChannel = (int)(1.0 / (1.0 - factor));
      if (red == 0 && green == 0 && blue == 0) {
         return new Color(minimumChannel, minimumChannel, minimumChannel, alpha);
      }

      if (red > 0 && red < minimumChannel) {
         red = minimumChannel;
      }

      if (green > 0 && green < minimumChannel) {
         green = minimumChannel;
      }

      if (blue > 0 && blue < minimumChannel) {
         blue = minimumChannel;
      }

      return new Color(
         Math.min((int)(red / factor), 255),
         Math.min((int)(green / factor), 255),
         Math.min((int)(blue / factor), 255),
         alpha
      );
   }

   public static Color redToGreen(float progress) {
      return new Color(Math.min((1.0F - progress) * 2.0F, 1.0F), Math.min(progress * 2.0F, 1.0F), 0.0F);
   }

   public static String toHex(Color color, boolean includeHash) {
      StringBuilder hex = new StringBuilder();
      hex.append(toHexComponent(color.getAlpha()));
      hex.append(toHexComponent(color.getRed()));
      hex.append(toHexComponent(color.getGreen()));
      hex.append(toHexComponent(color.getBlue()));
      return (includeHash ? "#" : "") + hex;
   }

   public static Color withAlpha(Color color, int alpha) {
      return new Color(
         color.getRed(),
         color.getGreen(),
         color.getBlue(),
         Mth.clamp(alpha, 0, 255)
      );
   }

   public static int toArgb(Color color, float alpha) {
      // A negative alpha used to survive as -1 and get masked to 255 by
      // packArgb, turning a fully transparent request fully opaque. Clamp
      // both ends before the int conversion.
      int packedAlpha = Mth.clamp(Math.round(alpha * 255.0F), 0, 255);
      return packArgb(
         color.getRed(), color.getGreen(), color.getBlue(), packedAlpha
      );
   }

   public static int modulateRgb(
      int argb, int redMultiplier, int greenMultiplier, int blueMultiplier
   ) {
      int alpha = argb >>> 24 & 255;
      int red = (argb >>> 16 & 255) * redMultiplier >> 8;
      int green = (argb >>> 8 & 255) * greenMultiplier >> 8;
      int blue = (argb & 255) * blueMultiplier >> 8;
      return alpha << 24 | red << 16 | green << 8 | blue;
   }

   public static Color transparent(Color color) {
      return withAlpha(color, 0);
   }

   public static Color multiplyAlpha(Color color, float factor) {
      return withAlpha(color, (int)(color.getAlpha() * factor));
   }

   public static int toArgb(Color color, int alpha) {
      return packArgb(
         color.getRed(), color.getGreen(), color.getBlue(), alpha
      );
   }

}
