package me.itsmahir.traceware.api.utils.color;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.client.modules.impl.client.manager.ManagerModule;
import me.itsmahir.traceware.client.modules.impl.client.manager.components.ColorComponent;
import me.itsmahir.traceware.api.settings.impl.ColorSetting;
import net.minecraft.util.Formatting;

import java.awt.*;

public class ColorUtils {

    public static ColorSetting.Color getDefaultColor() {
        return new ColorSetting.Color(new Color(130, 202, 255), true, false);
    }

    public static ColorSetting.Color getDefaultFillColor() {
        return new ColorSetting.Color(new Color(130, 202, 255, 40), true, false);
    }

    public static ColorSetting.Color getDefaultOutlineColor() {
        return new ColorSetting.Color(new Color(130, 202, 255, 120), true, false);
    }

    public static Color getGlobalColor() {
        return getGlobalColor(0L);
    }

    public static Color getGlobalColor(long offset) {
        ColorComponent comp = TraceWare.MODULE_MANAGER.getModule(ManagerModule.class).getColorComponent();
        String mode = comp.colorMode.getValue();

        if (mode.equalsIgnoreCase("Rainbow")) {
            return getOffsetRainbow(255, offset);
        } else if (mode.equalsIgnoreCase("Wave")) {
            Color c1 = comp.waveColor1.getValue().getColor();
            Color c2 = comp.waveColor2.getValue().getColor();
            float sat = comp.rainbowSaturation.getValue().floatValue() / 100.0f;
            float bri = comp.rainbowBrightness.getValue().floatValue() / 100.0f;
            return getWaveColor(new Color[]{c1, c2}, comp.rainbowSpeed.getValue().longValue(), sat, bri, 255, offset);
        } else if (mode.equalsIgnoreCase("TriWave")) {
            Color c1 = comp.triWaveColor1.getValue().getColor();
            Color c2 = comp.triWaveColor2.getValue().getColor();
            Color c3 = comp.triWaveColor3.getValue().getColor();
            float sat = comp.rainbowSaturation.getValue().floatValue() / 100.0f;
            float bri = comp.rainbowBrightness.getValue().floatValue() / 100.0f;
            return getWaveColor(new Color[]{c1, c2, c3}, comp.rainbowSpeed.getValue().longValue(), sat, bri, 255, offset);
        }

        return comp.color.getValue().getColor();
    }

    public static Color getGlobalColor(int alpha) {
        return getColor(getGlobalColor(0L), alpha);
    }

    public static Color getColor(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    public static Color getRainbow() {
        return getRainbow(255);
    }

    public static Color getOffsetRainbow(long index) {
        return getOffsetRainbow(255, index);
    }

    public static Color getRainbow(int alpha) {
        ColorComponent comp = TraceWare.MODULE_MANAGER.getModule(ManagerModule.class).getColorComponent();
        return getRainbow(comp.rainbowSpeed.getValue().longValue(), comp.rainbowSaturation.getValue().floatValue() / 100.0f, comp.rainbowBrightness.getValue().floatValue() / 100.0f, alpha);
    }

    public static Color getOffsetRainbow(int alpha, long index) {
        ColorComponent comp = TraceWare.MODULE_MANAGER.getModule(ManagerModule.class).getColorComponent();
        return getRainbow(comp.rainbowSpeed.getValue().longValue(), comp.rainbowSaturation.getValue().floatValue() / 100.0f, comp.rainbowBrightness.getValue().floatValue() / 100.0f, alpha, index);
    }

    public static Color getRainbow(long speed, float saturation, float brightness, int alpha) {
        return getRainbow(speed, saturation, brightness, alpha, 0);
    }

    public static Color getRainbow(long speed, float saturation, float brightness, int alpha, long index) {
        speed = Math.clamp(speed, 1, 20);

        float hue = ((System.currentTimeMillis() + index) % (10500 - (500 * speed))) / (10500.0f - (500.0f * (float) speed));
        Color color = new Color(Color.HSBtoRGB(Math.clamp(hue, 0.0f, 1.0f), Math.clamp(saturation, 0.0f, 1.0f), Math.clamp(brightness, 0.0f, 1.0f)));

        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    public static Color getWaveColor(Color[] colors, long speed, float saturation, float brightness, int alpha, long offset) {
        if (colors.length == 0) return Color.WHITE;
        if (colors.length == 1) return getColor(colors[0], alpha);

        speed = Math.clamp(speed, 1, 20);
        long cycle = (long) (10500.0f - (500.0f * speed));

        long timeMod = ((System.currentTimeMillis() + offset) % cycle + cycle) % cycle;
        float progress = (float) timeMod / cycle;
        float scaled = progress * colors.length;

        int idx1 = (int) Math.floor(scaled) % colors.length;
        int idx2 = (idx1 + 1) % colors.length;
        float blend = scaled - (int) Math.floor(scaled);

        Color c1 = colors[idx1];
        Color c2 = colors[idx2];

        float[] hsb1 = Color.RGBtoHSB(c1.getRed(), c1.getGreen(), c1.getBlue(), null);
        float[] hsb2 = Color.RGBtoHSB(c2.getRed(), c2.getGreen(), c2.getBlue(), null);

        float hue1 = hsb1[0];
        float hue2 = hsb2[0];
        float delta = hue2 - hue1;

        if (delta > 0.5f) hue1 += 1.0f;
        else if (delta < -0.5f) hue2 += 1.0f;

        float h = (hue1 + (hue2 - hue1) * blend) % 1.0f;

        float globalSat = Math.clamp(saturation, 0.0f, 1.0f);
        float globalBri = Math.clamp(brightness, 0.0f, 1.0f);
        float s = (hsb1[1] + (hsb2[1] - hsb1[1]) * blend) * globalSat;
        float b = (hsb1[2] + (hsb2[2] - hsb1[2]) * blend) * globalBri;

        Color result = new Color(Color.HSBtoRGB(h, s, b));
        return new Color(result.getRed(), result.getGreen(), result.getBlue(), alpha);
    }

    public static Color getOffsetWave(Color color, long index) {
        return getWave(color, TraceWare.MODULE_MANAGER.getModule(ManagerModule.class).getColorComponent().rainbowSpeed.getValue().longValue(), 255, index);
    }

    public static Color getWave(Color color, long speed, int alpha, long index) {
        speed = Math.max(1, Math.min(speed, 20));

        float[] hsb = new float[3];
        Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), hsb);

        float cycle = ((System.currentTimeMillis() + index) % (10500 - (500 * speed))) / (10500.0f - (500.0f * (float) speed));
        float adjustedBrightness = Math.abs((cycle * 2.0f) % 2.0f - 1.0f);
        hsb[2] = 0.5F + 0.5F * adjustedBrightness;

        Color resultColor = new Color(Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]));
        return new Color(resultColor.getRed(), resultColor.getGreen(), resultColor.getBlue(), alpha);
    }

    public static Color getPulse(Color color) {
        return getPulse(color, 15);
    }

    public static Color getPulse(Color color, long speed) {
        speed = Math.max(1, Math.min(speed, 20));

        double sin = Math.sin(2 * Math.PI * (speed/20f) * ((System.currentTimeMillis() - TraceWare.UPTIME)/1000f));
        double scale = (sin + 1)/2f;
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (color.getAlpha() * scale));
    }

    public static Color getHashColor(String text) {
        int hash = text.hashCode();
        return new Color((hash & 0xFF0000) >> 16, (hash & 0x00FF00) >> 8, (hash & 0x0000FF));
    }

    public static boolean isValidColorCode(String code) {
        if (code.startsWith("#")) code = code.substring(1);
        if (!(code.length() == 3 || code.length() == 6)) return false;

        for (int i = 0; i < code.length(); i++) {
            if (!((code.charAt(i) >= '0' && code.charAt(i) <= 9) || (code.charAt(i) >= 'a' && code.charAt(i) <= 'f') || (code.charAt(i) >= 'A' || code.charAt(i) <= 'F'))) {
                return false;
            }
        }

        return true;
    }

    public static Formatting getHealthColor(double health) {
        if (health > 18.0) return Formatting.GREEN;
        else if (health > 16.0) return Formatting.DARK_GREEN;
        else if (health > 12.0) return Formatting.YELLOW;
        else if (health > 8.0) return Formatting.GOLD;
        else if (health > 5.0) return Formatting.RED;

        return Formatting.DARK_RED;
    }

    public static Formatting getTotemColor(int pops) {
        if (pops == 1) return Formatting.GREEN;
        else if (pops == 2) return Formatting.DARK_GREEN;
        else if (pops == 3) return Formatting.YELLOW;
        else if (pops == 4) return Formatting.GOLD;
        else if (pops == 5) return Formatting.RED;

        return Formatting.DARK_RED;
    }
}