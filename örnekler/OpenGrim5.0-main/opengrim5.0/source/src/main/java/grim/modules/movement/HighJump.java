 















package grim.modules.movement;

import grim.game.LivingEntity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.ModeSetting;
import grim.settings.SliderSetting;
import grim.util.MathUtil;
import grim.util.Timer;

public final class HighJump extends Module {
    
    private final ModeSetting mode = new ModeSetting("Mode", "Grim Shulker", "Vanilla", "Grim Shulker");
    private final SliderSetting verticalBoost = new SliderSetting("Vertical Boost", 1.0, 0.1, 3.0, 0.01);
    private final SliderSetting jumpHeight = new SliderSetting("Jump Height", 1.6, 1.0, 3.0, 0.01);

    private final Timer cooldown = new Timer();
    private boolean wasOnGround;

    public HighJump() {
        super("High Jump", "Allows the player to jump higher", Category.MOVEMENT);
        registerSettings(mode, verticalBoost, jumpHeight);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        wasOnGround = player == null || player.isOnGround();
        cooldown.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        wasOnGround = true;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        wasOnGround = true;
    }

    @Override
    public void onEntityDeath(LivingEntity entity) {
        if (entity == MinecraftClient.getInstance().getPlayer()) {
            wasOnGround = true;
        }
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
        if (player.isOnGround()) {
            wasOnGround = true;
            return;
        }
        Vec3d velocity = player.getVelocity();
        if (!wasOnGround || velocity.y <= 0.0 || !cooldown.hasElapsed(150)) {
            return;
        }
        wasOnGround = false;
        double upward = jumpImpulse(velocity.y);
        player.setVelocity(new Vec3d(velocity.x, upward, velocity.z));
        player.setFallDistance(0.0);
        cooldown.reset();
    }

    private double jumpImpulse(double currentUpward) {
        double height = jumpHeight.get();
        double base = 0.42 * height;
        if (mode.is("Grim Shulker")) {
            base += 0.12 * Math.max(0.0, height - 1.0) + 0.02;
        }
        return MathUtil.clamp(Math.max(currentUpward, base) * verticalBoost.get(), 0.0, 2.5);
    }
}
