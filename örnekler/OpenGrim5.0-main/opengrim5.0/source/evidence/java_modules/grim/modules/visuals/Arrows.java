 









package grim.modules.visuals;

import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.ScreenPos;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.ColorUtil;
import grim.util.RotationUtil;
import grim.util.VisualFilter;

import java.awt.Color;

public final class Arrows extends Module {
    
    private final ColorSetting friendColor = new ColorSetting("Friend Color", new Color(64, 255, 64, 255));
    private final GroupSetting filters = new GroupSetting("Filters");
    private final BoolSetting showForSelf = new BoolSetting(this.filters, "Show For Self", false);
    private final ModeSetting filterMode = new ModeSetting(this.filters, "Filter Mode", "Simple", "Simple", "Complex");
    private final BoolSetting onlyForTarget = new BoolSetting(this.filters, "Only For Target", false);
    private final BoolSetting filterRange = new BoolSetting(this.filters, "Filter Range", false);
    private final SliderSetting range = new SliderSetting(this.filters, "Range", 128.0, 1.0, 512.0, 1.0);
    private final MultiSelectSetting showForEntities = new MultiSelectSetting(this.filters, "Show For Entities", "minecraft:player");
    private final MultiKeybindSetting conditions = new MultiKeybindSetting(this.filters, "Conditions", "Not Bot");
    private final MultiKeybindSetting showFor = new MultiKeybindSetting(this.filters, "Show For", "Players");
    private final BoolSetting onlyForSelf = new BoolSetting(this.filters, "Only For Self", false);
    private final ColorSetting color = new ColorSetting("Color", new Color(151, 71, 255, 255));
    private final SliderSetting size = new SliderSetting("Size", 3.0, 1.0, 10.0, 0.1);
    private final SliderSetting radius = new SliderSetting("Radius", 100.0, 40.0, 200.0, 1.0);

    public Arrows() {
        super("Arrows", "Draws arrows toward nearby players", Category.VISUALS);
        registerSettings(friendColor, filters, showForSelf, filterMode, onlyForTarget, filterRange, range,
                showForEntities, conditions, showFor, onlyForSelf, color, size, radius);
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null) {
            return;
        }
        float centerX = context.screenWidth() / 2.0f;
        float centerY = context.screenHeight() / 2.0f;
        for (Entity entity : context.world().getEntities()) {
            if (entity == self || !(entity instanceof PlayerEntity)) {
                continue;
            }
            if (!VisualFilter.test(entity, showForSelf.get(), onlyForTarget.get(), filterRange.get(),
                    range.get(), onlyForSelf.get())) {
                continue;
            }
            ScreenPos projected = context.worldToScreen(entity.getPos());
            if (projected.visible() && projected.x() > 0 && projected.x() < context.screenWidth()
                    && projected.y() > 0 && projected.y() < context.screenHeight()) {
                continue;
            }
            float angle = (float) Math.toRadians(RotationUtil.yawTo(self.getPos(), entity.getPos()) - self.getYaw());
            float ring = radius.getFloat();
            float x = centerX + (float) Math.sin(angle) * ring;
            float y = centerY - (float) Math.cos(angle) * ring;
            float head = size.getFloat() * 2.0f;
            Color drawColor = entity instanceof PlayerEntity player && FriendManager.isFriend(player)
                    ? friendColor.get()
                    : color.get();
            float tipX = x + (float) Math.sin(angle) * head;
            float tipY = y - (float) Math.cos(angle) * head;
            float leftX = x + (float) Math.sin(angle + 2.5) * head;
            float leftY = y - (float) Math.cos(angle + 2.5) * head;
            float rightX = x + (float) Math.sin(angle - 2.5) * head;
            float rightY = y - (float) Math.cos(angle - 2.5) * head;
            context.draw2DLine(tipX, tipY, leftX, leftY, drawColor, 2.0f);
            context.draw2DLine(tipX, tipY, rightX, rightY, drawColor, 2.0f);
            context.draw2DLine(leftX, leftY, rightX, rightY, ColorUtil.withAlpha(drawColor, 120), 1.0f);
        }
    }
}
