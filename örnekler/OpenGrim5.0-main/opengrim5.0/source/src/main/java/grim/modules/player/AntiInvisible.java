 










package grim.modules.player;

import grim.game.Entity;
import grim.game.MinecraftClient;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.*;
import grim.util.VisualFilter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class AntiInvisible extends Module {
    
    private final GroupSetting filters = new GroupSetting("Filters");
    private final BoolSetting showForSelf = new BoolSetting(this.filters, "Show For Self", true);
    private final ModeSetting filterMode = new ModeSetting(this.filters, "Filter Mode", "Simple", "Simple", "Complex");
    private final BoolSetting onlyForTarget = new BoolSetting(this.filters, "Only For Target", false);
    private final BoolSetting filterRange = new BoolSetting(this.filters, "Filter Range", false);
    private final SliderSetting range = new SliderSetting(this.filters, "Range", 128.0, 1.0, 512.0, 1.0);
    private final MultiSelectSetting showForEntities = new MultiSelectSetting(this.filters, "Show For Entities", "minecraft:player");
    private final MultiKeybindSetting conditions = new MultiKeybindSetting(this.filters, "Conditions", "Not Bot", "Not Friend", "Not Invisible", "Not Naked");
    private final MultiKeybindSetting showFor = new MultiKeybindSetting(this.filters, "Show For", "Players");
    private final BoolSetting onlyForSelf = new BoolSetting(this.filters, "Only For Self", false);
    private final SliderSetting opacity = new SliderSetting("Opacity", 50.0, 0.0, 100.0, 1.0);

    private final Set<UUID> invisible = new HashSet<>();

    public AntiInvisible() {
        super("Anti Invisible", "Makes invisible entities visible", Category.PLAYER);
        registerSettings(filters, showForSelf, filterMode, onlyForTarget, filterRange, range, showForEntities,
                conditions, showFor, onlyForSelf, opacity);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        invisible.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        invisible.clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            invisible.clear();
            return;
        }
        invisible.clear();
        for (Entity entity : MinecraftClient.getInstance().getWorld().getEntities()) {
            if (entity.isInvisible() && VisualFilter.test(entity, showForSelf.get(), onlyForTarget.get(),
                    filterRange.get(), range.get(), onlyForSelf.get())) {
                invisible.add(entity.getUuid());
            }
        }
    }

     
    public boolean shouldRender(Entity entity) {
        return isEnabled() && entity != null && invisible.contains(entity.getUuid());
    }

     
    public float getOpacity() {
        return opacity.getFloat() / 100.0f;
    }
}
