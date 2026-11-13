 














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
import grim.settings.RangeSetting;
import grim.util.RotationUtil;
import grim.util.Timer;

public final class Parkour extends Module {
    
    private final BoolSetting onlyIfWPressed = new BoolSetting("Only If W Pressed", false);
    private final RangeSetting edgeDistance = new RangeSetting("Edge Distance", 0.001, 0.1, 0.001);

    private static final double JUMP_IMPULSE = 0.42;
    private static final double MIN_MOVEMENT = 0.035;

    private final Timer jumpTimer = new Timer();

    public Parkour() {
        super("Parkour", "Automatically jumps at block edges", Category.MOVEMENT);
        registerSettings(onlyIfWPressed, edgeDistance);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        jumpTimer.reset();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        World world = MinecraftClient.getInstance().getWorld();
        if (player == null || world == null) {
            return;
        }
        if (!player.isOnGround() || player.isInWater() || player.isInLava()) {
            return;
        }
        Vec3d velocity = player.getVelocity();
        double speed = horizontalSpeed(velocity);
        if (speed < MIN_MOVEMENT || !jumpTimer.hasElapsed(180)) {
            return;
        }
        Vec3d direction = new Vec3d(velocity.x / speed, 0.0, velocity.z / speed);
        if (onlyIfWPressed.get() && !isMovingForward(player, direction)) {
            return;
        }
        if (!hasEdgeAhead(world, player, direction)) {
            return;
        }

        player.setVelocity(new Vec3d(velocity.x, JUMP_IMPULSE, velocity.z));
        player.setOnGround(false);
        player.setFallDistance(0.0);
        jumpTimer.reset();
    }

    private boolean hasEdgeAhead(World world, PlayerEntity player, Vec3d direction) {
        double reach = 0.30 + Math.max(0.0, edgeDistance.getHigh());
        Vec3d pos = player.getPos();
        double baseY = pos.y;
        for (double distance = 0.20; distance <= reach + 0.001; distance += 0.10) {
            double x = pos.x + direction.x * distance;
            double z = pos.z + direction.z * distance;
            BlockPos feet = new BlockPos((int) Math.floor(x), (int) Math.floor(baseY + 0.001), (int) Math.floor(z));
            BlockState feetState = world.getBlockState(feet);
            if (feetState.isSolid()) {
                return false;
            }
            BlockPos below = new BlockPos(feet.x(), feet.y() - 1, feet.z());
            if (!world.getBlockState(below).isSolid()) {
                return true;
            }
        }
        return false;
    }

    private boolean isMovingForward(PlayerEntity player, Vec3d direction) {
        Vec3d look = RotationUtil.lookVector(player.getYaw(), 0.0f);
        Vec3d horizontalLook = new Vec3d(look.x, 0.0, look.z).normalize();
        return horizontalLook.dot(direction) > 0.45;
    }

    private double horizontalSpeed(Vec3d velocity) {
        return Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
    }
}
