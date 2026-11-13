 










package grim.modules.movement;

import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.ModeSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

public final class Speed extends Module {
    
    private final SliderSetting onJump = new SliderSetting("On Jump", 1.1, 0.5, 3.0, 0.05);
    private final SliderSetting predict = new SliderSetting("Predict", 5.0, 0.0, 10.0, 1.0);
    private final SliderSetting boostRange = new SliderSetting("Boost Range", 1.0, 0.0, 2.0, 0.1);
    private final SliderSetting power = new SliderSetting("Power", 0.06, 0.01, 0.1, 0.01);
    private final BoolSetting yawOffset = new BoolSetting("Yaw Offset", false);
    private final ModeSetting yawOffsetMode = new ModeSetting("Yaw Offset Mode", "Air", "Ground", "Air", "Constant");
    private final ModeSetting mode = new ModeSetting("Mode", "Collision", "Collision", "Collision Target", "Matrix");
    private final SliderSetting onGround = new SliderSetting("On Ground", 1.1, 0.5, 3.0, 0.05);
    private final SliderSetting distance = new SliderSetting("Distance", 0.3, 0.05, 2.0, 0.05);
    private final SliderSetting onFall = new SliderSetting("On Fall", 1.1, 0.5, 3.0, 0.05);

    private final Timer jumpTimer = new Timer();

    public Speed() {
        super("Speed", "Increases the player's movement speed", Category.MOVEMENT);
        registerSettings(onJump, predict, boostRange, power, yawOffset, yawOffsetMode, mode, onGround, distance, onFall);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        Vec3d velocity = player.getVelocity();
        double horizontal = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
        if (horizontal < 0.005) {
            return;
        }
        double multiplier;
        if (player.isOnGround()) {
            multiplier = onGround.get();
            jumpTimer.reset();
        } else if (velocity.y > 0.0) {
            multiplier = jumpTimer.hasElapsed(50) ? onJump.get() : 1.0;
        } else {
            multiplier = onFall.get();
        }
        double scale = 1.0 + (multiplier - 1.0) * 0.15;
        double impulse = power.get() * (1.0 + Math.min(predict.get(), boostRange.get() * 10.0) / 100.0);
        Vec3d result = new Vec3d(velocity.x * scale, velocity.y, velocity.z * scale);
        if (horizontal > 0.0) {
            result = new Vec3d(result.x + (result.x / horizontal) * impulse, result.y,
                    result.z + (result.z / horizontal) * impulse);
        }
        if (yawOffset.get() && shouldOffset(player)) {
            double angle = Math.toRadians((System.currentTimeMillis() % 2000L) / 2000.0 * 360.0);
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            result = new Vec3d(result.x * cos - result.z * sin, result.y, result.x * sin + result.z * cos);
        }
        player.setVelocity(result);
    }

    private boolean shouldOffset(PlayerEntity player) {
        return switch (yawOffsetMode.get()) {
            case "Ground" -> player.isOnGround();
            case "Air" -> !player.isOnGround();
            default -> true;
        };
    }
}
