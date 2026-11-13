 









package grim.modules.visuals;

import grim.game.Entity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.ColorUtil;
import grim.util.VisualFilter;

import java.awt.Color;

public final class HealthIndicators extends Module {
    
    private final SliderSetting heartsPerRow = new SliderSetting("Hearts Per Row", 10.0, 1.0, 30.0, 1.0);
    private final GroupSetting filters = new GroupSetting("Filters");
    private final BoolSetting showForSelf = new BoolSetting(this.filters, "Show For Self", false);
    private final ModeSetting filterMode = new ModeSetting(this.filters, "Filter Mode", "Simple", "Simple", "Complex");
    private final BoolSetting onlyForTarget = new BoolSetting(this.filters, "Only For Target", false);
    private final BoolSetting filterRange = new BoolSetting(this.filters, "Filter Range", false);
    private final SliderSetting range = new SliderSetting(this.filters, "Range", 128.0, 1.0, 512.0, 1.0);
    private final MultiSelectSetting showForEntities = new MultiSelectSetting(this.filters, "Show For Entities", "minecraft:player");
    private final MultiKeybindSetting conditions = new MultiKeybindSetting(this.filters, "Conditions", "Not Invisible");
    private final MultiKeybindSetting showFor = new MultiKeybindSetting(this.filters, "Show For", "Players");
    private final BoolSetting onlyForSelf = new BoolSetting(this.filters, "Only For Self", false);
    private final BoolSetting ignoreWalls = new BoolSetting("Ignore Walls", false);

    public HealthIndicators() {
        super("Health Indicators", "Displays player health above their heads", Category.VISUALS);
        registerSettings(heartsPerRow, filters, showForSelf, filterMode, onlyForTarget, filterRange, range,
                showForEntities, conditions, showFor, onlyForSelf, ignoreWalls);
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled() || MinecraftClient.getInstance().getOptions().isDebugHud()) {
            return;
        }
        for (Entity entity : context.world().getEntities()) {
            if (!(entity instanceof PlayerEntity player)) {
                continue;
            }
            if (!VisualFilter.test(player, showForSelf.get(), onlyForTarget.get(), filterRange.get(),
                    range.get(), onlyForSelf.get())) {
                continue;
            }
            renderHealth(context, player, tickDelta);
        }
    }

    private void renderHealth(RenderContext context, PlayerEntity player, float tickDelta) {
        float health = player.getHealth();
        int maxHearts = Math.max(1, (int) Math.ceil(player.getMaxHealth() / 2.0f));
        int rowLength = Math.max(1, heartsPerRow.getInt());
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < maxHearts; i++) {
            if (i > 0 && i % rowLength == 0) {
                text.append('\n');
            }
            text.append(i < Math.ceil(health / 2.0f) ? '\u2665' : '\u2661');
        }
        Vec3d pos = player.getPos().add(0.0, player.getBox(tickDelta).sizeY() + 0.55, 0.0);
        context.drawText(text.toString(), pos, ColorUtil.health(player.getHealthPercentage()), 0.65f,
                true, ignoreWalls.get());
    }
}
