 















package grim.modules.movement;

import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.SliderSetting;
import grim.util.MathUtil;

public final class Strafe extends Module {
    
    private final SliderSetting speed = new SliderSetting("Speed", 0.25, 0.25, 2.0, 0.05);

    private static final double MIN_MOVEMENT = 0.01;
    private static final double MIN_LATERAL = 0.012;
    private static final double MAX_TARGET = 0.45;
    private static final int MAX_RAMP_TICKS = 20;

    private int strafeTicks;
    private double lastStrafeSign;

    public Strafe() {
        super("Strafe", "Improves player strafing movement", Category.MOVEMENT);
        registerSettings(speed);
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
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null || player.isInWater() || player.isInLava()) {
            return;
        }
        Vec3d velocity = player.getVelocity();
        double horizontal = velocity.horizontalLength();
        if (horizontal < MIN_MOVEMENT) {
            resetState();
            return;
        }

        Vec3d forward = lookForward(player);
        Vec3d right = lookRight(player);
        double forwardSpeed = velocity.dot(forward);
        double lateral = velocity.dot(right);
        if (Math.abs(lateral) < MIN_LATERAL) {
            resetState();
            return;
        }

        updateRamp(Math.signum(lateral));
        double target = MathUtil.clamp(speed.get(), 0.08, MAX_TARGET);
        double scale = horizontal < target ? target / horizontal : 1.0;
        scale = Math.min(scale, 1.85);
        double impulse = strafeImpulse(Math.abs(lateral), Math.abs(forwardSpeed), player.isOnGround());

        double nextX = velocity.x * scale + right.x * impulse;
        double nextZ = velocity.z * scale + right.z * impulse;
        double cap = target * 1.25 + 0.05;
        Vec3d capped = capHorizontal(nextX, velocity.y, nextZ, cap);
        player.setVelocity(capped);
    }

    private double strafeImpulse(double lateral, double forward, boolean onGround) {
        double ramp = 1.0 + Math.min(strafeTicks, MAX_RAMP_TICKS) * 0.01;
        double base = (speed.get() - 0.25) * 0.025 + 0.006;
        double groundScale = onGround ? 0.85 : 1.0;
        double directional = Math.min(0.03, (Math.abs(lateral) + forward * 0.25) * 0.20);
        return Math.signum(lastStrafeSign) * Math.min(0.035, (base + directional) * ramp * groundScale);
    }

    private void updateRamp(double sign) {
        if (sign == lastStrafeSign) {
            strafeTicks = Math.min(MAX_RAMP_TICKS, strafeTicks + 1);
        } else {
            strafeTicks = 0;
            lastStrafeSign = sign;
        }
    }

    private Vec3d capHorizontal(double x, double y, double z, double cap) {
        double current = Math.sqrt(x * x + z * z);
        if (current <= cap || current < 1.0e-6) {
            return new Vec3d(x, y, z);
        }
        double correction = cap / current;
        return new Vec3d(x * correction, y, z * correction);
    }

    private Vec3d lookForward(PlayerEntity player) {
        double yaw = Math.toRadians(player.getYaw());
        return new Vec3d(-Math.sin(yaw), 0.0, Math.cos(yaw));
    }

    private Vec3d lookRight(PlayerEntity player) {
        double yaw = Math.toRadians(player.getYaw());
        return new Vec3d(-Math.cos(yaw), 0.0, -Math.sin(yaw));
    }

    private void resetState() {
        strafeTicks = 0;
        lastStrafeSign = 0.0;
    }
}
