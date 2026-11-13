package me.itsmahir.traceware.client.gui;

import me.itsmahir.traceware.api.utils.graphics.Renderer2D;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

public final class RenderUtil {

    private RenderUtil() {}

    /**
     * PHOBOS: RenderUtil.drawRect(x, y, right, bottom, color) -- (left, top, right, bottom)
     */
    public static void drawRect(DrawContext context, float x, float y, float right, float bottom, int color) {
        Renderer2D.renderQuad(context.getMatrices(), x, y, right, bottom, new Color(color, true));
    }

    /**
     * PHOBOS: RenderUtil.drawGradientRect(x, y, width, height, topColor, bottomColor) -- (left, top, width, height)
     */
    public static void drawGradientRect(DrawContext context, float x, float y, float width, float height, int startColor, int endColor) {
        Renderer2D.renderGradient(context.getMatrices(), x, y, x + width, y + height,
                new Color(startColor, true), new Color(endColor, true));
    }
}
