package me.itsmahir.traceware.client.gui;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.utils.IMinecraft;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import me.itsmahir.traceware.client.modules.impl.client.TraceWareGuiModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

import java.awt.*;

public final class Style implements IMinecraft {

    private Style() {}

    public static TraceWareGuiModule gui() {
        return TraceWare.MODULE_MANAGER.getModule(TraceWareGuiModule.class);
    }

    /**
     * The client's accent color applied with the given alpha.
     */
    public static Color getColorWithAlpha(int alpha) {
        return ColorUtils.getColor(gui().color.getColor(), alpha);
    }

    public static Color getColorWithAlpha(Number alpha) {
        return getColorWithAlpha(alpha.intValue());
    }

    public static int buttonColor(boolean enabled, float hoverFactor) {
        if (enabled) {
            int dim = getColorWithAlpha(gui().hoverAlpha.getValue()).getRGB();
            int bright = getColorWithAlpha(gui().alpha.getValue()).getRGB();
            return lerpColor(dim, bright, hoverFactor);
        }
        return lerpColor(0x11555555, -2007673515, hoverFactor);
    }

    public static int lerpColor(int start, int end, float t) {
        float a1 = (start >> 24 & 0xFF) / 255.0f;
        float r1 = (start >> 16 & 0xFF) / 255.0f;
        float g1 = (start >> 8 & 0xFF) / 255.0f;
        float b1 = (start & 0xFF) / 255.0f;
        float a2 = (end >> 24 & 0xFF) / 255.0f;
        float r2 = (end >> 16 & 0xFF) / 255.0f;
        float g2 = (end >> 8 & 0xFF) / 255.0f;
        float b2 = (end & 0xFF) / 255.0f;
        int a = (int) ((a1 + (a2 - a1) * t) * 255.0f);
        int r = (int) ((r1 + (r2 - r1) * t) * 255.0f);
        int g = (int) ((g1 + (g2 - g1) * t) * 255.0f);
        int b = (int) ((b1 + (b2 - b1) * t) * 255.0f);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /**
     * Draws a string on screen with a shadow.
     */
    public static void drawStringWithShadow(DrawContext context, String text, float x, float y, int color) {
        TraceWare.FONT_MANAGER.drawTextWithShadow(context, text, (int) x, (int) y, new Color(color, true));
    }

    /**
     * PHOBOS: mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0f))
     */
    public static void playClickSound() {
        if (gui().sounds.getValue())
            mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
    }
}
