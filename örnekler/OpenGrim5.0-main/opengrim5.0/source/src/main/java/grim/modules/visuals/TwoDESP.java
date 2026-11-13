 








package grim.modules.visuals;

import grim.game.Entity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.ScreenPos;
import grim.settings.*;
import grim.util.VisualFilter;

import java.awt.Color;

public final class TwoDESP extends Module {
    
    private final ActionSetting editESP = new ActionSetting("Edit ESP");
    private final LabelSetting espProfiles = new LabelSetting(this.editESP, "ESP Profiles");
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

    public TwoDESP() {
        super("2D ESP", "Draws 2D boxes around entities", Category.VISUALS);
        registerSettings(editESP, espProfiles, filters, showForSelf, filterMode, onlyForTarget, filterRange, range,
                showForEntities, conditions, showFor, onlyForSelf);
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
            ScreenPos top = context.worldToScreen(entity.getPos().add(0.0, entity.getBox(tickDelta).sizeY(), 0.0));
            ScreenPos bottom = context.worldToScreen(entity.getPos());
            if (!top.visible() || !bottom.visible()) {
                continue;
            }
            float width = Math.max(8.0f, Math.abs(top.y() - bottom.y()) * 0.55f);
            float x = top.x() - width / 2.0f;
            float y = top.y();
            float h = Math.max(8.0f, bottom.y() - top.y());
            context.draw2DOutline(x, y, width, h, new Color(151, 71, 255, 255), 1.5f);
            context.draw2DRect(x, y, width, h, new Color(151, 71, 255, 40));
        }
    }
}
