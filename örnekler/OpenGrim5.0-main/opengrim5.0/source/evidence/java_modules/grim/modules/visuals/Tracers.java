 










package grim.modules.visuals;

import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.VisualFilter;

import java.awt.Color;

public final class Tracers extends Module {
    
    private final ModeSetting mode = new ModeSetting("Mode", "Head", "Head", "Chest", "Legs", "Feet");
    private final ColorSetting color = new ColorSetting("Color", new Color(151, 71, 255, 255));
    private final SliderSetting lineWidth = new SliderSetting("Line Width", 1.0, 1.0, 3.0, 0.1);
    private final ColorSetting friendColor = new ColorSetting("Friend Color", new Color(64, 255, 64, 255));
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

    public Tracers() {
        super("Tracers", "Draws lines toward selected entities", Category.VISUALS);
        registerSettings(mode, color, lineWidth, friendColor, filters, showForSelf, filterMode, onlyForTarget,
                filterRange, range, showForEntities, conditions, showFor, onlyForSelf);
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        Vec3d origin = context.cameraPos();
        Entity target = MinecraftClient.getInstance().getPlayer() == null
                ? null
                : currentTarget();

        for (Entity entity : context.world().getEntities()) {
            if (entity == self && !showForSelf.get()) {
                continue;
            }
            if (onlyForTarget.get() && target != null && entity != target) {
                continue;
            }
            if (!VisualFilter.test(entity, showForSelf.get(), onlyForTarget.get(), filterRange.get(),
                    range.get(), onlyForSelf.get())) {
                continue;
            }
            Vec3d point = anchorPoint(entity, tickDelta);
            Color drawColor = entity instanceof PlayerEntity player && FriendManager.isFriend(player)
                    ? friendColor.get()
                    : color.get();
            context.drawTracer(origin, point, drawColor, lineWidth.getFloat());
        }
    }

    private Entity currentTarget() {
        return GrimTarget.current();
    }

    private Vec3d anchorPoint(Entity entity, float tickDelta) {
        double height = entity.getBox(tickDelta).sizeY();
        return switch (mode.get()) {
            case "Chest" -> entity.getPos().add(0.0, height * 0.65, 0.0);
            case "Legs" -> entity.getPos().add(0.0, height * 0.25, 0.0);
            case "Feet" -> entity.getPos();
            default -> entity.getPos().add(0.0, entity.getBox(tickDelta).maxY, 0.0);
        };
    }

     
    private static final class GrimTarget {
        private static Entity current() {
            return null;
        }
    }
}
