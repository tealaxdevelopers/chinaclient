package grim.util;

import java.awt.Color;

public final class ColorUtil {
    private ColorUtil() {
    }

    public static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    public static Color multiplyAlpha(Color color, float factor) {
        return withAlpha(color, Math.max(0, Math.min(255, Math.round(color.getAlpha() * factor))));
    }

    public static Color lerp(Color from, Color to, float delta) {
        float t = Math.max(0.0f, Math.min(1.0f, delta));
        return new Color(
                Math.round(from.getRed() + (to.getRed() - from.getRed()) * t),
                Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * t),
                Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * t),
                Math.round(from.getAlpha() + (to.getAlpha() - from.getAlpha()) * t));
    }

    public static Color health(float percentage) {
        float p = Math.max(0.0f, Math.min(1.0f, percentage));
        return new Color(Math.round(255 * (1.0f - p)), Math.round(255 * p), 0, 255);
    }
}
