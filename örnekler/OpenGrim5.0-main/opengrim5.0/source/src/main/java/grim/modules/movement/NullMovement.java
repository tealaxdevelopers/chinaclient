 















package grim.modules.movement;

import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;

public final class NullMovement extends Module {
    private static final double MIN_CACHED_SPEED = 0.02;
    private static final int MAX_RESTORE_TICKS = 12;

    private Vec3d cachedMotion = new Vec3d(0.0, 0.0, 0.0);
    private boolean hasCachedMotion;
    private boolean cachedSprinting;
    private int restoreTicks;

    public NullMovement() {
        super("Null Movement", "Prevents actions from blocking movement", Category.MOVEMENT);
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
        if (player == null) {
            return;
        }
        Vec3d velocity = player.getVelocity();
        double speed = horizontalSpeed(velocity);
        boolean blocked = isMovementBlocked(player);

        if (!blocked) {
            restoreTicks = 0;
            if (speed >= MIN_CACHED_SPEED) {
                cachedMotion = new Vec3d(velocity.x, velocity.y, velocity.z);
                cachedSprinting = player.isSprinting();
                hasCachedMotion = true;
            }
            return;
        }

        if (!hasCachedMotion || restoreTicks >= MAX_RESTORE_TICKS) {
            return;
        }
        double cachedSpeed = horizontalSpeed(cachedMotion);
        if (cachedSpeed < MIN_CACHED_SPEED || speed >= cachedSpeed * 0.9) {
            return;
        }

        double decay = Math.pow(0.97, restoreTicks + 1.0);
        player.setVelocity(new Vec3d(cachedMotion.x * decay, velocity.y, cachedMotion.z * decay));
        if (cachedSprinting) {
            player.setSprinting(true);
        }
        restoreTicks++;
    }

    private boolean isMovementBlocked(PlayerEntity player) {
        return player.isUsingItem()
                || player.isBlocking()
                || MinecraftClient.getInstance().getCurrentScreen() != null;
    }

    private double horizontalSpeed(Vec3d velocity) {
        return Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
    }

    private void resetState() {
        cachedMotion = new Vec3d(0.0, 0.0, 0.0);
        hasCachedMotion = false;
        cachedSprinting = false;
        restoreTicks = 0;
    }
}
