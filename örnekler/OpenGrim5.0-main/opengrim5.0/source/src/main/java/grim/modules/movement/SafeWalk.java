 















package grim.modules.movement;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.util.RotationUtil;

public final class SafeWalk extends Module {
    
    private final BoolSetting releaseOnForward = new BoolSetting("Release On Forward", false);

    private static final double MIN_MOVEMENT = 0.02;
    private static final double PREDICTION_TICKS = 2.5;
    private static final double CORNER = 0.29;

    public SafeWalk() {
        super("Safe Walk", "Prevents walking off block edges", Category.MOVEMENT);
        registerSettings(releaseOnForward);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        World world = MinecraftClient.getInstance().getWorld();
        if (player == null || world == null || !player.isOnGround()) {
            return;
        }
        Vec3d velocity = player.getVelocity();
        double speed = horizontalSpeed(velocity);
        if (speed < MIN_MOVEMENT) {
            return;
        }
        Vec3d direction = new Vec3d(velocity.x / speed, 0.0, velocity.z / speed);
        if (releaseOnForward.get() && isMovingForward(player, direction)) {
            return;
        }

        Vec3d pos = player.getPos();
        double nextX = pos.x + velocity.x * PREDICTION_TICKS;
        double nextZ = pos.z + velocity.z * PREDICTION_TICKS;
        if (hasSupport(world, nextX, pos.y, nextZ)) {
            return;
        }

        double safeX = velocity.x;
        double safeZ = velocity.z;
        if (!hasSupport(world, pos.x + velocity.x * PREDICTION_TICKS, pos.y, pos.z)) {
            safeX = 0.0;
        }
        if (!hasSupport(world, pos.x, pos.y, pos.z + velocity.z * PREDICTION_TICKS)) {
            safeZ = 0.0;
        }
        player.setVelocity(new Vec3d(safeX, velocity.y, safeZ));
    }

    private boolean hasSupport(World world, double x, double y, double z) {
        int groundY = (int) Math.floor(y + 0.001) - 1;
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                BlockPos pos = new BlockPos(
                        (int) Math.floor(x + sx * CORNER),
                        groundY,
                        (int) Math.floor(z + sz * CORNER));
                BlockState state = world.getBlockState(pos);
                if (!state.isSolid()) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isMovingForward(PlayerEntity player, Vec3d direction) {
        Vec3d look = RotationUtil.lookVector(player.getYaw(), 0.0f);
        Vec3d horizontalLook = new Vec3d(look.x, 0.0, look.z).normalize();
        return horizontalLook.dot(direction) > 0.70;
    }

    private double horizontalSpeed(Vec3d velocity) {
        return Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
    }
}
