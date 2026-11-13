 













package grim.modules.client;

import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.ModeSetting;
import grim.settings.TextSetting;

import java.awt.Color;
import java.util.Locale;

public final class Cape extends Module {
    
    private final ModeSetting preset = new ModeSetting("Preset", "2011", "2011", "2012", "2013", "2015", "2016", "Mojang", "Mojang Studios", "Mojira", "Cobalt", "Spade", "Snowman", "Turtle", "Birthday"); 
    private final BoolSetting waveyCapes = new BoolSetting("Wavey Capes", true); 
    private final TextSetting textureURL = new TextSetting("Texture URL", ""); 
    private final BoolSetting usePresets = new BoolSetting("Use Presets", true); 

    private static final long SWAY_PERIOD = 3800L;

    public Cape() {
        super("Cape", "Allows setting a custom player cape", Category.CLIENT);
        registerSettings(preset, waveyCapes, textureURL, usePresets);
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null || !player.isAlive()) {
            return;
        }
        Color capeColor = resolveColor();
        Vec3d position = player.getPos();
        double yaw = Math.toRadians(player.getYaw());
        Vec3d forward = new Vec3d(-Math.sin(yaw), 0.0, Math.cos(yaw));
        Vec3d right = new Vec3d(Math.cos(yaw), 0.0, Math.sin(yaw));
        Vec3d back = forward.multiply(-1.0);

        Vec3d shoulder = position.add(0.0, 1.42, 0.0).add(back.multiply(0.12));
        double phase = (System.currentTimeMillis() % SWAY_PERIOD) / (double) SWAY_PERIOD * Math.PI * 2.0;
        double speed = Math.min(1.0, player.getSpeed() * 1.5);
        double sway = waveyCapes.get() ? Math.sin(phase) * (0.05 + speed * 0.10) : 0.0;
        double flutter = waveyCapes.get() ? Math.cos(phase * 1.7) * (0.02 + speed * 0.04) : 0.0;

        Vec3d topLeft = shoulder.add(right.multiply(0.28));
        Vec3d topRight = shoulder.add(right.multiply(-0.28));
        Vec3d bottomLeft = shoulder.add(right.multiply(0.34 + sway))
                .add(back.multiply(0.30)).add(0.0, -0.92 + flutter, 0.0);
        Vec3d bottomRight = shoulder.add(right.multiply(-0.34 + sway))
                .add(back.multiply(0.30)).add(0.0, -0.92 - flutter, 0.0);

        context.drawQuad(topLeft, topRight, bottomRight, bottomLeft, withAlpha(capeColor, 220));

        
        Vec3d topMiddle = topLeft.add(topRight).multiply(0.5);
        Vec3d bottomMiddle = bottomLeft.add(bottomRight).multiply(0.5);
        context.drawLine(topMiddle, bottomMiddle, shade(capeColor, 0.62f), 1.2f);
        context.drawLine(topLeft, bottomLeft, shade(capeColor, 0.72f), 1.2f);
        context.drawLine(topRight, bottomRight, shade(capeColor, 0.72f), 1.2f);
    }

    private Color resolveColor() {
        String url = textureURL.get() == null ? "" : textureURL.get().trim().toLowerCase(Locale.ROOT);
        if (!usePresets.get() && !url.isEmpty()) {
            int hash = url.hashCode();
            float hue = Math.floorMod(hash, 360) / 360.0f;
            return Color.getHSBColor(hue, 0.55f, 0.82f);
        }
        return switch (preset.get()) {
            case "2012" -> new Color(46, 94, 196);
            case "2013" -> new Color(70, 166, 92);
            case "2015" -> new Color(150, 68, 196);
            case "2016" -> new Color(238, 182, 54);
            case "Mojang" -> new Color(214, 62, 62);
            case "Mojang Studios" -> new Color(198, 84, 58);
            case "Mojira" -> new Color(76, 140, 214);
            case "Cobalt" -> new Color(42, 86, 214);
            case "Spade" -> new Color(44, 44, 48);
            case "Snowman" -> new Color(236, 242, 255);
            case "Turtle" -> new Color(74, 158, 96);
            case "Birthday" -> new Color(244, 158, 204);
            default -> new Color(198, 54, 54);
        };
    }

    private Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, alpha)));
    }

    private Color shade(Color color, float factor) {
        return new Color(
                Math.round(color.getRed() * factor),
                Math.round(color.getGreen() * factor),
                Math.round(color.getBlue() * factor),
                color.getAlpha());
    }
}
