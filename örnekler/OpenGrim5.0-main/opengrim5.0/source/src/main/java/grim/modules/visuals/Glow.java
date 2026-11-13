 








package grim.modules.visuals;

import grim.game.Entity;
import grim.game.MinecraftClient;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.*;
import grim.util.VisualFilter;

public final class Glow extends Module {
    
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

    public Glow() {
        super("Glow", "Adds a glowing effect to entities", Category.VISUALS);
        registerSettings(filters, showForSelf, filterMode, onlyForTarget, filterRange, range, showForEntities, conditions, showFor, onlyForSelf);
    }

     



    public boolean shouldGlow(Entity entity) {
        return entity != null && passesFilter(entity);
    }

    public boolean shouldGlow(int entityId) {
        return shouldGlow(MinecraftClient.getInstance().getWorld().getEntityById(entityId));
    }

    private boolean passesFilter(Entity entity) {
        return VisualFilter.test(entity, showForSelf.get(), onlyForTarget.get(), filterRange.get(),
                range.get(), onlyForSelf.get());
    }
}
