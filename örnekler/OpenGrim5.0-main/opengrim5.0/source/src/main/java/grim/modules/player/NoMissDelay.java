 











package grim.modules.player;

import grim.game.BlockHit;
import grim.game.Entity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.util.RotationUtil;
import grim.util.Timer;

public final class NoMissDelay extends Module {
    private static final double TARGET_RANGE = 3.2;
    private static final double MISS_COOLDOWN = 0.55;

    private final Timer checkTimer = new Timer();
    private int restoredCooldowns;

    public NoMissDelay() {
        super("No Miss Delay", "Removes the delay after missed attacks", Category.PLAYER);
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoredCooldowns = 0;
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !checkTimer.hasElapsed(50)) {
            return;
        }
        checkTimer.reset();
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        World world = client.getWorld();
        if (player == null || world == null) {
            return;
        }
        Entity target = findTarget(player, world);
        if (target != null) {
            return;
        }
        double cooldown = client.getAttackCooldown();
        if (cooldown >= MISS_COOLDOWN) {
            return;
        }
        client.setAttackCooldown(1.0);
        restoredCooldowns++;
    }

     
    public boolean shouldResetAfterMiss(boolean connected) {
        return isEnabled() && !connected
                && MinecraftClient.getInstance().getAttackCooldown() < MISS_COOLDOWN;
    }

    public int getRestoredCooldowns() {
        return restoredCooldowns;
    }

    private Entity findTarget(PlayerEntity player, World world) {
        Vec3d eye = player.getEyePos();
        Vec3d look = RotationUtil.lookVector(player.getYaw(), player.getPitch()).normalize();
        Entity closest = null;
        double best = TARGET_RANGE * TARGET_RANGE;
        for (Entity entity : world.getEntities()) {
            if (entity == player || !entity.isAlive() || !entity.isLiving()) {
                continue;
            }
            double distance = entity.getPos().squaredDistanceTo(player.getPos());
            if (distance > best) {
                continue;
            }
            Vec3d toEntity = entity.getEyePos().subtract(eye);
            if (toEntity.length() < 0.01 || look.dot(toEntity.normalize()) < 0.55) {
                continue;
            }
            if (!hasLineOfSight(world, eye, entity)) {
                continue;
            }
            best = distance;
            closest = entity;
        }
        return closest;
    }

    private boolean hasLineOfSight(World world, Vec3d eye, Entity entity) {
        BlockHit hit = world.raycast(eye, entity.getEyePos(), 0.2);
        if (hit.isEmpty()) {
            return true;
        }
        return hit.pos().squaredDistanceTo(entity.getBlockPos()) <= 2.0;
    }
}
