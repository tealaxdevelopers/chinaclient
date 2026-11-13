 









package grim.modules.visuals;

import grim.game.Entity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.settings.*;
import grim.util.ColorUtil;
import grim.util.VisualFilter;

import java.awt.Color;

public final class Outlines extends Module {
    
    private final SliderSetting brightness = new SliderSetting("Brightness", 2.0, 0.0, 50.0, 0.1);
    private final BoolSetting entityColor = new BoolSetting("Entity Color", false);
    private final SliderSetting glowRadius = new SliderSetting("Glow Radius", 4.3, 1.0, 16.0, 0.1);
    private final GroupSetting filters = new GroupSetting("Filters");
    private final BoolSetting showForSelf = new BoolSetting(this.filters, "Show For Self", false);
    private final ModeSetting filterMode = new ModeSetting(this.filters, "Filter Mode", "Simple", "Simple", "Complex");
    private final BoolSetting onlyForTarget = new BoolSetting(this.filters, "Only For Target", false);
    private final BoolSetting filterRange = new BoolSetting(this.filters, "Filter Range", false);
    private final SliderSetting range = new SliderSetting(this.filters, "Range", 128.0, 1.0, 512.0, 1.0);
    private final MultiSelectSetting showForEntities = new MultiSelectSetting(this.filters, "Show For Entities", "minecraft:player");
    private final MultiKeybindSetting conditions = new MultiKeybindSetting(this.filters, "Conditions", "Not Bot", "Not Friend", "Not Invisible", "Not Naked");
    private final MultiKeybindSetting showFor = new MultiKeybindSetting(this.filters, "Show For", "Players");
    private final BoolSetting onlyForSelf = new BoolSetting(this.filters, "Only For Self", false);
    private final SliderSetting glowAlphaMultiplier = new SliderSetting("Glow Alpha Multiplier", 1.0, 0.0, 4.0, 0.1);
    private final SliderSetting saturation = new SliderSetting("Saturation", 0.7, 0.0, 5.0, 0.1);
    private final SliderSetting fillAlphaMultiplier = new SliderSetting("Fill Alpha Multiplier", 0.3, 0.0, 1.0, 0.01);
    private final SliderSetting animationSpeed = new SliderSetting("Animation Speed", 1.5, 0.0, 3.0, 0.1);
    private final ColorSetting color = new ColorSetting("Color", new Color(151, 71, 255, 255));
    private final ModeSetting colorMode = new ModeSetting("Color Mode", "Zero", "Zero", "One", "Two", "Three");
    private final ColorSetting secondColor = new ColorSetting("Second Color", new Color(151, 71, 255, 255));
    private final ModeSetting style = new ModeSetting("Style", "Outline", "Outline", "Bloom");
    private final SliderSetting bloomSize = new SliderSetting("Bloom Size", 0.5, 0.05, 1.0, 0.01);
    private final SliderSetting bloomIntensity = new SliderSetting("Bloom Intensity", 1.2, 0.1, 6.0, 0.1);
    private final SliderSetting bloomDownsample = new SliderSetting("Bloom Downsample", 1.0, 1.0, 4.0, 1.0);
    private final SliderSetting glowQuality = new SliderSetting("Glow Quality", 2.0, 1.0, 4.0, 1.0);

    public Outlines() {
        super("Outlines", "Draws glowing outlines around entities", Category.VISUALS);
        registerSettings(brightness, entityColor, glowRadius, filters, showForSelf, filterMode, onlyForTarget,
                filterRange, range, showForEntities, conditions, showFor, onlyForSelf, glowAlphaMultiplier,
                saturation, fillAlphaMultiplier, animationSpeed, color, colorMode, secondColor, style, bloomSize,
                bloomIntensity, bloomDownsample, glowQuality);
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        float pulse = 0.75f + 0.25f * (float) Math.sin((System.currentTimeMillis() % 2000L) / 2000.0 * Math.PI * 2.0 * animationSpeed.get());
        Color drawColor = ColorUtil.multiplyAlpha(currentColor(), pulse * glowAlphaMultiplier.getFloat());
        for (Entity entity : context.world().getEntities()) {
            if (!VisualFilter.test(entity, showForSelf.get(), onlyForTarget.get(), filterRange.get(),
                    range.get(), onlyForSelf.get())) {
                continue;
            }
            context.drawBox(entity.getBox(tickDelta).expand(0.02), drawColor, drawColor, true, false);
        }
    }

    private Color currentColor() {
        return switch (colorMode.get()) {
            case "One", "Three" -> secondColor.get();
            case "Two" -> ColorUtil.lerp(color.get(), secondColor.get(), 0.5f);
            default -> color.get();
        };
    }
}
