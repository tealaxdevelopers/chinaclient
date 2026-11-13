 















package grim.modules.movement;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.Blocks;
import grim.game.Entity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.MultiKeybindSetting;
import grim.settings.SliderSetting;

import java.util.List;

public final class NoPush extends Module {
    
    private final MultiKeybindSetting cancelPush = new MultiKeybindSetting("Cancel Push", "Block Push");
    private final SliderSetting reduction = new SliderSetting("Reduction", 100.0, 0.0, 100.0, 1.0);

    private static final double ENTITY_SCAN_RANGE = 1.6;
    private static final double PUSH_DELTA_EPSILON = 0.0025;

    private Vec3d previousVelocity = new Vec3d(0.0, 0.0, 0.0);
    private boolean tracking;

    public NoPush() {
        super("No Push", "Prevents entities from pushing you", Category.MOVEMENT);
        registerSettings(cancelPush, reduction);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        tracking = false;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        tracking = false;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        tracking = false;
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
        Vec3d velocity = player.getVelocity();
        if (!tracking) {
            previousVelocity = velocity;
            tracking = true;
            return;
        }

        double amount = reduction.get() / 100.0;
        if (amount <= 0.0 || player.getHurtTime() > 0) {
            previousVelocity = velocity;
            return;
        }

        Vec3d delta = velocity.subtract(previousVelocity);
        double horizontalDelta = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        if (horizontalDelta < PUSH_DELTA_EPSILON) {
            previousVelocity = velocity;
            return;
        }

        boolean pushed = hasNearbyEntity(world, player, delta);
        if (!pushed && cancelPush.isEnabled("Block Push")) {
            pushed = hasPushBlock(world, player);
        }
        if (pushed) {
            double keep = 1.0 - amount;
            Vec3d corrected = new Vec3d(
                    previousVelocity.x + delta.x * keep,
                    velocity.y,
                    previousVelocity.z + delta.z * keep);
            player.setVelocity(corrected);
            previousVelocity = corrected;
            return;
        }
        previousVelocity = velocity;
    }

    private boolean hasNearbyEntity(World world, PlayerEntity player, Vec3d delta) {
        List<Entity> entities = world.getEntitiesInRange(player.getPos(), ENTITY_SCAN_RANGE);
        for (Entity entity : entities) {
            if (entity == player || !entity.isAlive() || entity.isRemoved()) {
                continue;
            }
            double dx = entity.getPos().x - player.getPos().x;
            double dy = entity.getPos().y - player.getPos().y;
            double dz = entity.getPos().z - player.getPos().z;
            if (dx * dx + dz * dz > ENTITY_SCAN_RANGE * ENTITY_SCAN_RANGE || Math.abs(dy) > 2.0) {
                continue;
            }
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance < 1.0e-4) {
                continue;
            }
            double awayX = -dx / distance;
            double awayZ = -dz / distance;
            if (delta.x * awayX + delta.z * awayZ > 0.0005) {
                return true;
            }
        }
        return false;
    }

    private boolean hasPushBlock(World world, PlayerEntity player) {
        int px = (int) Math.floor(player.getPos().x);
        int py = (int) Math.floor(player.getPos().y);
        int pz = (int) Math.floor(player.getPos().z);
        for (int x = -2; x <= 2; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -2; z <= 2; z++) {
                    BlockPos pos = new BlockPos(px + x, py + y, pz + z);
                    BlockState state = world.getBlockState(pos);
                    if (state.isOf(Blocks.SLIME_BLOCK) || state.isOf(Blocks.HONEY_BLOCK)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
