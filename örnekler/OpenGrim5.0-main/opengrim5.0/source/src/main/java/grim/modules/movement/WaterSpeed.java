 















package grim.modules.movement;

import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.util.RotationUtil;
import grim.util.Timer;

public final class WaterSpeed extends Module {
    private static final double MIN_MOVEMENT = 0.005;
    private static final double MAX_HORIZONTAL = 0.34;
    private static final long BURST_INTERVAL_MS = 650L;

    private final Timer burstTimer = new Timer();
    private boolean burstActive;

    public WaterSpeed() {
        super("Water Speed", "Increases movement speed while swimming", Category.MOVEMENT);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        burstTimer.reset();
        burstActive = false;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        burstActive = false;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        burstActive = false;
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
        boolean inWater = player.isInWater();
        boolean inLava = player.isInLava();
        if (!inWater && !inLava) {
            burstActive = false;
            return;
        }
        Vec3d velocity = player.getVelocity();
        double horizontal = velocity.horizontalLength();
        if (horizontal < MIN_MOVEMENT) {
            return;
        }

        double target = swimTarget(player, inLava);
        double scale = horizontal < target ? Math.min(1.55, target / horizontal) : 1.0;
        Vec3d direction = swimDirection(player, velocity, horizontal);
        double assist = 0.010 * (1.0 - Math.min(horizontal / 0.40, 1.0));
        double burst = nextBurst(player, inWater);
        double nextX = velocity.x * scale + direction.x * (assist + burst);
        double nextZ = velocity.z * scale + direction.z * (assist + burst);
        Vec3d capped = capHorizontal(nextX, velocity.y, nextZ, MAX_HORIZONTAL);
        double nextY = capped.y;
        if (inWater && player.isSprinting() && nextY < 0.05) {
            nextY = burstActive ? 0.055 : 0.04;
        }
        player.setVelocity(new Vec3d(capped.x, nextY, capped.z));
    }

    private double swimTarget(PlayerEntity player, boolean lava) {
        if (lava) {
            return 0.10;
        }
        return player.isSprinting() ? 0.205 : 0.16;
    }

    private Vec3d swimDirection(PlayerEntity player, Vec3d velocity, double horizontal) {
        if (velocity.horizontalLength() > 0.03) {
            return new Vec3d(velocity.x / horizontal, 0.0, velocity.z / horizontal);
        }
        Vec3d look = RotationUtil.lookVector(player.getYaw(), 0.0f);
        return new Vec3d(look.x, 0.0, look.z).normalize();
    }

    private double nextBurst(PlayerEntity player, boolean inWater) {
        if (!inWater || !player.isSprinting()) {
            burstActive = false;
            return 0.0;
        }
        if (burstTimer.hasElapsed(BURST_INTERVAL_MS)) {
            burstTimer.reset();
            burstActive = true;
            return 0.020;
        }
        if (burstActive) {
            burstActive = false;
            return 0.006;
        }
        return 0.0;
    }

    private Vec3d capHorizontal(double x, double y, double z, double cap) {
        double current = Math.sqrt(x * x + z * z);
        if (current <= cap || current < 1.0e-6) {
            return new Vec3d(x, y, z);
        }
        double correction = cap / current;
        return new Vec3d(x * correction, y, z * correction);
    }
}
