 















package grim.modules.movement;

import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.util.Timer;

public final class NoJumpDelay extends Module {
    private static final double JUMP_IMPULSE = 0.42;
    private static final int CHAIN_TICKS = 14;
    private static final double MIN_MOVEMENT = 0.035;

    private final Timer jumpTimer = new Timer();

    private boolean wasOnGround;
    private double previousVertical;
    private int airTicks;
    private int chainTicks;

    public NoJumpDelay() {
        super("No Jump Delay", "Removes the delay between jumps", Category.MOVEMENT);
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
        boolean onGround = player.isOnGround();

        if (onGround) {
            airTicks = 0;
            if (wasOnGround && chainTicks > 0 && velocity.y <= 0.0
                    && horizontalSpeed(velocity) >= MIN_MOVEMENT
                    && !player.isInWater() && !player.isInLava()
                    && jumpTimer.hasElapsed(50)) {
                player.setVelocity(new Vec3d(velocity.x, JUMP_IMPULSE, velocity.z));
                player.setOnGround(false);
                player.setFallDistance(0.0);
                jumpTimer.reset();
                chainTicks = CHAIN_TICKS;
            }
        } else {
            airTicks++;
            if (isFreshJump(velocity)) {
                chainTicks = CHAIN_TICKS;
                player.setFallDistance(0.0);
            }
            if (airTicks > CHAIN_TICKS + 10) {
                chainTicks = 0;
            }
        }

        if (chainTicks > 0) {
            chainTicks--;
        }
        wasOnGround = onGround;
        previousVertical = velocity.y;
    }

    private boolean isFreshJump(Vec3d velocity) {
        return airTicks <= 2 && velocity.y > 0.0 && previousVertical <= 0.0;
    }

    private double horizontalSpeed(Vec3d velocity) {
        return Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
    }

    private void resetState() {
        wasOnGround = false;
        previousVertical = 0.0;
        airTicks = 0;
        chainTicks = 0;
        jumpTimer.reset();
    }
}
