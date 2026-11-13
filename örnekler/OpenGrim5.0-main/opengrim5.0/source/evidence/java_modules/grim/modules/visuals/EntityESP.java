 












package grim.modules.visuals;

import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.settings.*;
import grim.util.ColorUtil;
import grim.util.VisualFilter;

import java.awt.Color;

public final class EntityESP extends Module {
    
    private final BoolSetting filled = new BoolSetting("Filled", false);
    private final ModeSetting mode = new ModeSetting("Mode", "Hitbox", "Hitbox", "Box");
    private final ColorSetting outlineColor = new ColorSetting("Outline Color", new Color(151, 71, 255, 255));
    private final ColorSetting fillColor = new ColorSetting("Fill Color", new Color(151, 71, 255, 128));
    private final ColorSetting friendOutlineColor = new ColorSetting("Friend Outline Color", new Color(64, 255, 64, 255));
    private final ColorSetting friendFillColor = new ColorSetting("Friend Fill Color", new Color(64, 255, 64, 128));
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

    public EntityESP() {
        super("Entity ESP", "Draws boxes around nearby entities", Category.VISUALS);
        registerSettings(filled, mode, outlineColor, fillColor, friendOutlineColor, friendFillColor, filters,
                showForSelf, filterMode, onlyForTarget, filterRange, range, showForEntities, conditions, showFor,
                onlyForSelf);
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        Entity target = TargetManager.current();
        for (Entity entity : context.world().getEntities()) {
            if (!VisualFilter.test(entity, showForSelf.get(), onlyForTarget.get(), filterRange.get(),
                    range.get(), onlyForSelf.get())) {
                continue;
            }
            boolean friend = entity instanceof PlayerEntity player && FriendManager.isFriend(player);
            Color outline = friend ? friendOutlineColor.get() : outlineColor.get();
            Color fill = friend ? friendFillColor.get() : fillColor.get();

            Box box = entity.getBox(tickDelta);
            if (mode.is("Hitbox") && target == entity) {
                box = box.expand(0.1, 0.0, 0.1);
            }
            context.drawBox(box, outline, fill, true, filled.get());
        }
    }

     
    private static final class TargetManager {
        private static Entity current() {
            return grim.game.TargetManager.current();
        }
    }
}
