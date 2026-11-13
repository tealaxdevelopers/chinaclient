 









package grim.modules.visuals;

import grim.game.Entity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.SkeletonRenderer;
import grim.settings.*;
import grim.util.VisualFilter;

import java.awt.Color;

public final class SkeletonESP extends Module {
    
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
    private final ColorSetting color = new ColorSetting("Color", new Color(151, 71, 255, 255));
    private final SliderSetting lineWidth = new SliderSetting("Line Width", 1.0, 0.1, 3.0, 0.1);

    public SkeletonESP() {
        super("Skeleton ESP", "Renders skeleton overlays on player models", Category.VISUALS);
        registerSettings(filters, showForSelf, filterMode, onlyForTarget, filterRange, range, showForEntities,
                conditions, showFor, onlyForSelf, color, lineWidth);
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
            SkeletonRenderer.render(context, entity, tickDelta, color.get(), lineWidth.getFloat());
        }
    }
}
