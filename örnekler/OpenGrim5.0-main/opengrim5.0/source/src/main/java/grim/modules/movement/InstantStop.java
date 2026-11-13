 














package grim.modules.movement;

import grim.game.LivingEntity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.util.RotationUtil;
import grim.util.Timer;

public final class InstantStop extends Module {
    private static final double MIN_MOVING_SPEED = 0.09;
    private static final double RELEASE_RATIO = 0.82;
    private static final long BRAKE_COOLDOWN_MS = 120L;

    private final Timer brakeTimer = new Timer();
    private double lastSpeed;
    private double lastForward;

    public InstantStop() {
        super("Instant Stop", "Brakes for one tick when forward movement is released", Category.MOVEMENT);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        resetState();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        resetState();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        resetState();
    }

    @Override
    public void onEntityDeath(LivingEntity entity) {
        if (entity == MinecraftClient.getInstance().getPlayer()) {
            resetState();
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            lastSpeed = 0.0;
            return;
        }
        Vec3d velocity = player.getVelocity();
        double speed = velocity.horizontalLength();
        if (!player.isOnGround() || player.isInWater() || player.isInLava()) {
            lastSpeed = speed;
            lastForward = 0.0;
            return;
        }
        Vec3d forward = RotationUtil.lookVector(player.getYaw(), 0.0f);
        double forwardSpeed = velocity.x * forward.x + velocity.z * forward.z;
        boolean slowed = lastSpeed >= MIN_MOVING_SPEED && speed < lastSpeed * RELEASE_RATIO;
        boolean reversed = lastForward >= 0.06 && forwardSpeed < lastForward * 0.55;
        if ((slowed || reversed) && brakeTimer.hasElapsed(BRAKE_COOLDOWN_MS)) {
            player.setVelocity(new Vec3d(0.0, velocity.y, 0.0));
            player.setSprinting(false);
            resetState();
            brakeTimer.reset();
            return;
        }
        lastSpeed = speed;
        lastForward = Math.max(0.0, forwardSpeed);
    }

    private void resetState() {
        lastSpeed = 0.0;
        lastForward = 0.0;
    }
}
