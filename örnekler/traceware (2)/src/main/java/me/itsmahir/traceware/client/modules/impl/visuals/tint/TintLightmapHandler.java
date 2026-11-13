package me.itsmahir.traceware.client.modules.impl.visuals.tint;

import com.mojang.blaze3d.platform.GlStateManager;
import lombok.Getter;
import me.itsmahir.traceware.TraceWare;
import net.minecraft.client.texture.NativeImage;

import java.awt.*;

public class TintLightmapHandler {

    private static int[] originalPixels = new int[256];
    @Getter
    private static boolean tintApplied = false;
    private static int textureId;

    public static void update(int textureId) {
        TintModule tint = TraceWare.MODULE_MANAGER.getModule(TintModule.class);
        if (tint == null || !tint.isToggled()) return;

        Color tintColor = tint.tintColor.getColor();

        if (tintApplied) {
            restoreOriginal();
            tintApplied = false;
        }

        if (tintColor.getRed() == 255 && tintColor.getGreen() == 255 && tintColor.getBlue() == 255) {
            return;
        }

        TintLightmapHandler.textureId = textureId;
        saveOriginal();
        applyTint(tintColor);
        tintApplied = true;
    }

    public static void ensureTintApplied() {
        if (tintApplied || TraceWare.MODULE_MANAGER == null) return;
        TintModule tint = TraceWare.MODULE_MANAGER.getModule(TintModule.class);
        if (tint == null || !tint.isToggled()) return;
        Color tintColor = tint.tintColor.getColor();
        if (tintColor.getRed() == 255 && tintColor.getGreen() == 255 && tintColor.getBlue() == 255) return;
        saveOriginal();
        applyTint(tintColor);
        tintApplied = true;
    }

    public static void restoreTint() {
        if (!tintApplied) return;
        restoreOriginal();
        tintApplied = false;
    }

    private static void saveOriginal() {
        GlStateManager._bindTexture(textureId);
        try (NativeImage image = new NativeImage(16, 16, false)) {
            image.loadFromTextureImage(0, false);
            for (int i = 0; i < 256; i++) {
                originalPixels[i] = image.getColorArgb(i % 16, i / 16);
            }
        }
    }

    private static void applyTint(Color tintColor) {
        float rTint = tintColor.getRed() / 255.0f;
        float gTint = tintColor.getGreen() / 255.0f;
        float bTint = tintColor.getBlue() / 255.0f;

        GlStateManager._bindTexture(textureId);
        try (NativeImage image = new NativeImage(16, 16, false)) {
            image.loadFromTextureImage(0, false);
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    int argb = image.getColorArgb(x, y);
                    int a = (argb >> 24) & 0xFF;
                    int r = (int) Math.min(255, ((argb >> 16) & 0xFF) * rTint);
                    int g = (int) Math.min(255, ((argb >> 8) & 0xFF) * gTint);
                    int b = (int) Math.min(255, (argb & 0xFF) * bTint);
                    image.setColorArgb(x, y, (a << 24) | (r << 16) | (g << 8) | b);
                }
            }
            GlStateManager._bindTexture(textureId);
            image.upload(0, 0, 0, false);
        }
    }

    private static void restoreOriginal() {
        GlStateManager._bindTexture(textureId);
        try (NativeImage image = new NativeImage(16, 16, false)) {
            for (int i = 0; i < 256; i++) {
                image.setColorArgb(i % 16, i / 16, originalPixels[i]);
            }
            GlStateManager._bindTexture(textureId);
            image.upload(0, 0, 0, false);
        }
    }
}