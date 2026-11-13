 








package grim.modules.visuals;

import grim.game.Entity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.settings.*;
import grim.util.ColorUtil;
import grim.util.VisualFilter;

import java.awt.Color;

public final class CircleESP extends Module {
    
    private final ModeSetting circleTexture = new ModeSetting("Circle Texture", "Default", "Default", "Custom");
    private final SliderSetting speed = new SliderSetting("Speed", 20.0, 10.0, 40.0, 1.0);
    private final ModeSetting circleStyle = new ModeSetting("Circle Style", "Solid", "Textured", "Solid");
    private final ColorSetting color = new ColorSetting("Color", new Color(151, 71, 255, 255));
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
    private final BoolSetting animated = new BoolSetting("Animated", true);
    private final SliderSetting circleScale = new SliderSetting("Circle Scale", 1.0, 0.5, 5.0, 0.1);
    private final TextSetting textureURL = new TextSetting("Texture URL", "");

    public CircleESP() {
        super("Circle ESP", "Draws circles around entities", Category.VISUALS);
        registerSettings(circleTexture, speed, circleStyle, color, filters, showForSelf, filterMode, onlyForTarget,
                filterRange, range, showForEntities, conditions, showFor, onlyForSelf, animated, circleScale, textureURL);
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        for (Entity entity : context.world().getEntities()) {
            if (!VisualFilter.test(entity, showForSelf.get(), onlyForTarget.get(), filterRange.get(),
                    range.get(), onlyForSelf.get())) {
                continue;
            }
            float radius = (float) (0.65 * circleScale.get());
            float alpha = animated.get()
                    ? 0.65f + 0.25f * (float) Math.sin((System.currentTimeMillis() % 2000L) / 2000.0 * Math.PI * 2.0)
                    : 0.85f;
            Color drawColor = ColorUtil.multiplyAlpha(color.get(), alpha);
            context.drawCircle(entity.getPos(), radius, drawColor, 2.0f);
            if (circleStyle.is("Textured")) {
                context.drawCircle(entity.getPos(), radius * 0.75f, ColorUtil.multiplyAlpha(drawColor, 0.5f), 1.0f);
            }
        }
    }
}
