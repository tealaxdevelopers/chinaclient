 








package grim.modules.visuals;

import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.ColorSetting;
import grim.util.RotationUtil;

import java.awt.Color;

public final class Trajectories extends Module {
    
    private final BoolSetting filledBox = new BoolSetting("Filled Box", true);
    private final ColorSetting boxFillColor = new ColorSetting("Box Fill Color", new Color(151, 71, 255, 128));
    private final ColorSetting boxOutlineColor = new ColorSetting("Box Outline Color", new Color(151, 71, 255, 255));
    private final ColorSetting lineColor = new ColorSetting("Line Color", new Color(151, 71, 255, 255));

    public Trajectories() {
        super("Trajectories", "Displays projectile trajectories", Category.VISUALS);
        registerSettings(filledBox, boxFillColor, boxOutlineColor, lineColor);
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        String item = player.getMainHandStack().getItemId().path();
        double speed;
        double gravity;
        if (item.equals("bow") || item.equals("crossbow")) {
            speed = 3.0;
            gravity = 0.05;
        } else if (item.equals("trident")) {
            speed = 2.5;
            gravity = 0.05;
        } else if (item.equals("ender_pearl") || item.equals("snowball") || item.equals("egg")
                || item.equals("splash_potion") || item.equals("lingering_potion")) {
            speed = 1.5;
            gravity = 0.03;
        } else if (item.equals("fishing_rod")) {
            speed = 1.2;
            gravity = 0.04;
        } else {
            return;
        }
        Vec3d position = player.getPos().add(0.0, 1.52, 0.0);
        Vec3d velocity = RotationUtil.lookVector(player.getYaw(), player.getPitch()).multiply(speed);
        Vec3d last = position;
        for (int i = 0; i < 120; i++) {
            Vec3d next = last.add(velocity);
            if (context.world().getBlockState((int) Math.floor(next.x), (int) Math.floor(next.y),
                    (int) Math.floor(next.z)).isSolid()) {
                Box impact = new Box(next.x - 0.25, next.y - 0.25, next.z - 0.25,
                        next.x + 0.25, next.y + 0.25, next.z + 0.25);
                context.drawBox(impact, boxOutlineColor.get(), boxFillColor.get(), true, filledBox.get());
                break;
            }
            context.drawLine(last, next, lineColor.get(), 2.0f);
            last = next;
            velocity = new Vec3d(velocity.x * 0.99, velocity.y * 0.99 - gravity, velocity.z * 0.99);
        }
    }
}
