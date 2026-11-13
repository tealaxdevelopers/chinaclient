 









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

import java.awt.Color;

public final class Predictions extends Module {
    
    private final ModeSetting renderMode = new ModeSetting("Render Mode", "Glow", "Line", "Glow");
    private final GroupSetting bloom = new GroupSetting("Bloom");
    private final ModeSetting bloomMode = new ModeSetting(this.bloom, "Bloom Mode", "Shader", "Texture", "Shader");
    private final SliderSetting bloomSize = new SliderSetting(this.bloom, "Bloom Size", 0.5, 0.05, 1.0, 0.01);
    private final SliderSetting bloomIntensity = new SliderSetting(this.bloom, "Bloom Intensity", 1.2, 0.1, 6.0, 0.1);
    private final SliderSetting bloomDownsample = new SliderSetting(this.bloom, "Bloom Downsample", 1.0, 1.0, 4.0, 1.0);
    private final SliderSetting bloomBloomSize = new SliderSetting(this.bloom, "Bloom Size", 3.0, 1.0, 4.0, 0.01);
    private final SliderSetting bloomAmount = new SliderSetting(this.bloom, "Bloom Amount", 5.0, 1.0, 5.0, 1.0);
    private final ColorSetting bloomColor = new ColorSetting(this.bloom, "Bloom Color", new Color(151, 71, 255, 255));
    private final MultiKeybindSetting showFor = new MultiKeybindSetting("Show For", "Self", "Friends", "Enemies", "Others");
    private final BoolSetting ignoreWalls = new BoolSetting("Ignore Walls", true);
    private final GroupSetting label = new GroupSetting("Label");
    private final MultiKeybindSetting labelInfo = new MultiKeybindSetting(this.label, "Label Info", "Name", "Time", "Owner", "Effects");
    private final ColorSetting color = new ColorSetting("Color", new Color(151, 71, 255, 255));
    private final MultiKeybindSetting entities = new MultiKeybindSetting("Entities",
            "Pearls", "Tridents", "Snowballs", "Arrows", "Potions", "Wind Charges");

    public Predictions() {
        super("Predictions", "Displays throwables trajectories", Category.VISUALS);
        registerSettings(renderMode, bloom, bloomMode, bloomSize, bloomIntensity, bloomDownsample, bloomBloomSize,
                bloomAmount, bloomColor, showFor, ignoreWalls, label, labelInfo, color, entities);
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        for (Entity entity : context.world().getEntities()) {
            if (!isSupported(entity) || !passesShowFor(entity)) {
                continue;
            }
            drawTrajectory(context, entity);
        }
    }

    private boolean isSupported(Entity entity) {
        String name = entity.getClass().getSimpleName().toLowerCase();
        return (entities.isEnabled("Pearls") && name.contains("pearl"))
                || (entities.isEnabled("Tridents") && name.contains("trident"))
                || (entities.isEnabled("Snowballs") && name.contains("snowball"))
                || (entities.isEnabled("Arrows") && name.contains("arrow"))
                || (entities.isEnabled("Potions") && name.contains("potion"))
                || (entities.isEnabled("Wind Charges") && name.contains("wind"));
    }

    private boolean passesShowFor(Entity entity) {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (entity == self) {
            return showFor.isEnabled("Self");
        }
        if (entity instanceof PlayerEntity player) {
            if (player.isFriend()) {
                return showFor.isEnabled("Friends");
            }
        }
        return showFor.isEnabled("Others") || showFor.isEnabled("Enemies");
    }

    private void drawTrajectory(RenderContext context, Entity entity) {
        Vec3d position = entity.getPos();
        Vec3d velocity = entity.getVelocity();
        Color drawColor = color.get();
        int steps = 120;
        for (int i = 0; i < steps; i++) {
            Vec3d next = position.add(velocity);
            if (!ignoreWalls.get() && context.world().getBlockState((int) Math.floor(next.x),
                    (int) Math.floor(next.y), (int) Math.floor(next.z)).isSolid()) {
                break;
            }
            context.drawLine(position, next, drawColor, 1.5f);
            position = next;
            velocity = new Vec3d(velocity.x * 0.99, velocity.y * 0.99 - 0.03, velocity.z * 0.99);
            if (i == 0 && labelInfo.isEnabled("Name")) {
                context.drawText(entity.getName(), next.add(0.0, 0.25, 0.0), ColorUtil.withAlpha(drawColor, 220), 0.5f, true);
            }
        }
    }
}
