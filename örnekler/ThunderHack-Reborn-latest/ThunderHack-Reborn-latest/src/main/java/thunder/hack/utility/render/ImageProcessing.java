package thunder.hack.utility.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;

public class ImageProcessing {

    private static final HashMap<Identifier, Identifier> cache = new HashMap<>();

    public static Identifier getCleanedTexture(Identifier original) {
        return getCleanedTexture(original, 0);
    }

    public static Identifier getCleanedTexture(Identifier original, int threshold) {
        Identifier cached = cache.get(original);
        if (cached != null) return cached;
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            var resource = mc.getResourceManager().getResource(original).orElse(null);
            if (resource == null) return original;
            NativeImage image;
            try (InputStream in = resource.getInputStream()) {
                image = NativeImage.read(in);
            }
            if (image == null) return original;
            NativeImage cleaned = removeBackground(image, 0xFF000000, threshold);
            image.close();
            String path = "imgproc/" + original.getPath().replace('/', '_');
            Identifier id = Identifier.of(original.getNamespace(), path);
            mc.getTextureManager().registerTexture(id, new NativeImageBackedTexture(() -> path, cleaned));
            cache.put(original, id);
            return id;
        } catch (Exception e) {
            return original;
        }
    }

    public static NativeImage removeBackground(NativeImage image, int targetColor, int tolerance) {
        int w = image.getWidth();
        int h = image.getHeight();
        NativeImage result = new NativeImage(NativeImage.Format.RGBA, w, h, false);

        int tR = (targetColor >> 16) & 0xFF;
        int tG = (targetColor >> 8) & 0xFF;
        int tB = targetColor & 0xFF;

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int abgr = image.getColorArgb(x, y);
                int a = (abgr >> 24) & 0xFF;
                int b = (abgr >> 16) & 0xFF;
                int g = (abgr >> 8) & 0xFF;
                int r = abgr & 0xFF;

                int dist = Math.max(Math.abs(r - tR), Math.max(Math.abs(g - tG), Math.abs(b - tB)));
                if (dist <= tolerance || a == 0) {
                    result.setColor(x, y, 0);
                } else {
                    result.setColor(x, y, abgr);
                }
            }
        }
        return result;
    }

    public static NativeImage removeBlackBackground(NativeImage image, int threshold) {
        return removeBackground(image, 0xFF000000, threshold);
    }

    public static NativeImage removeBlackBackground(NativeImage image) {
        return removeBackground(image, 0xFF000000, 0);
    }

    public static BufferedImage removeBlackBackground(BufferedImage image, int threshold) {
        int w = image.getWidth();
        int h = image.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int rgb = image.getRGB(x, y);
                int a = (rgb >> 24) & 0xFF;
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                int dist = Math.max(Math.abs(r), Math.max(Math.abs(g), Math.abs(b)));
                if (dist <= threshold || a == 0) {
                    result.setRGB(x, y, 0);
                } else {
                    result.setRGB(x, y, rgb);
                }
            }
        }
        return result;
    }

    public static BufferedImage removeBlackBackground(BufferedImage image) {
        return removeBlackBackground(image, 0);
    }

    public static NativeImage removeColorBackground(NativeImage image, int color, int tolerance) {
        return removeBackground(image, color, tolerance);
    }

    public static NativeImage featherEdges(NativeImage image, int radius) {
        int w = image.getWidth();
        int h = image.getHeight();
        NativeImage result = new NativeImage(NativeImage.Format.RGBA, w, h, false);

        int[] srcPixels = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                srcPixels[y * w + x] = image.getColorArgb(x, y);
            }
        }

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int idx = y * w + x;
                int abgr = srcPixels[idx];
                int a = (abgr >> 24) & 0xFF;

                if (a == 0) {
                    result.setColor(x, y, 0);
                    continue;
                }

                float minAlpha = 1.0f;
                for (int dy = -radius; dy <= radius; dy++) {
                    for (int dx = -radius; dx <= radius; dx++) {
                        int nx = x + dx;
                        int ny = y + dy;
                        if (nx < 0 || nx >= w || ny < 0 || ny >= h) continue;
                        int neighborA = (srcPixels[ny * w + nx] >> 24) & 0xFF;
                        if (neighborA == 0) {
                            float dist = (float) Math.sqrt(dx * dx + dy * dy);
                            float factor = 1.0f - dist / (radius + 1);
                            if (factor < minAlpha) minAlpha = factor;
                        }
                    }
                }

                int newAlpha = Math.min(a, (int) (a * minAlpha));
                int resultAbgr = (newAlpha << 24) | (abgr & 0x00FFFFFF);
                result.setColor(x, y, resultAbgr);
            }
        }
        return result;
    }

    public static NativeImage removeBackgroundWithFeather(NativeImage image, int targetColor, int tolerance, int featherRadius) {
        NativeImage cleaned = removeBackground(image, targetColor, tolerance);
        if (featherRadius <= 0) return cleaned;
        NativeImage feathered = featherEdges(cleaned, featherRadius);
        cleaned.close();
        return feathered;
    }

    public static void clearCache() {
        cache.clear();
    }
}
