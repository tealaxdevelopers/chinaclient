 













package grim.modules.combat;

import grim.game.BlockHit;
import grim.game.BlockPos;
import grim.game.Entity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.SliderSetting;
import grim.util.MathUtil;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.ArrayList;
import java.util.List;

public final class Reach extends Module {
    
    private final SliderSetting entityValue = new SliderSetting("Entity Value", 3.0, 3.0, 6.0, 0.01);
    private final SliderSetting blocksValue = new SliderSetting("Blocks Value", 4.5, 4.5, 6.0, 0.01);

    private static final double VANILLA_ENTITY_REACH = 3.0;
    private static final double MAX_LOOK_ANGLE = 22.0;

    private final Timer scanTimer = new Timer();
    private Entity crosshairEntity;
    private BlockPos crosshairBlock;
    private double crosshairDistance = -1.0;

    public Reach() {
        super("Reach", "Extends the player's attack reach", Category.COMBAT);
        registerSettings(entityValue, blocksValue);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        clear();
        scanTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !scanTimer.hasElapsed(50)) {
            return;
        }
        scanTimer.reset();
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        World world = client.getWorld();
        if (self == null || world == null) {
            clear();
            return;
        }
        crosshairEntity = findCrosshairEntity(self, world);
        crosshairBlock = findCrosshairBlock(self, world);
        crosshairDistance = crosshairEntity == null ? -1.0
                : crosshairEntity.getPos().distanceTo(self.getEyePos());
    }

     
    public double getEntityReach() {
        return entityValue.get();
    }

     
    public double getBlockReach() {
        return blocksValue.get();
    }

    public Entity getCrosshairEntity() {
        return crosshairEntity;
    }

    public BlockPos getCrosshairBlock() {
        return crosshairBlock;
    }

     
    public boolean canReach(Entity entity) {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null || entity == null || !entity.isAlive()) {
            return false;
        }
        return entity.getPos().distanceTo(self.getEyePos()) <= entityValue.get();
    }

     



    public boolean isExtendedAttack() {
        return crosshairEntity != null && crosshairDistance > VANILLA_ENTITY_REACH
                && crosshairDistance <= entityValue.get();
    }

    private Entity findCrosshairEntity(PlayerEntity self, World world) {
        Vec3d eye = self.getEyePos();
        Vec3d look = RotationUtil.lookVector(self.getYaw(), self.getPitch());
        double range = entityValue.get();
        List<Entity> candidates = new ArrayList<>(world.getPlayersInRange(eye, range));
        for (Entity entity : world.getEntitiesInRange(eye, range)) {
            if (!candidates.contains(entity)) {
                candidates.add(entity);
            }
        }
        Entity best = null;
        double bestAngle = MAX_LOOK_ANGLE;
        for (Entity entity : candidates) {
            if (entity == self || !entity.isAlive() || !entity.isLiving()) {
                continue;
            }
            Vec3d center = entity.getPos().add(0.0, entity.getHeight() * 0.5, 0.0);
            Vec3d delta = center.subtract(eye);
            double distance = delta.length();
            if (distance < 1.0e-4 || distance > range) {
                continue;
            }
            double angle = Math.toDegrees(Math.acos(MathUtil.clamp(delta.normalize().dot(look), -1.0, 1.0)));
            if (angle > bestAngle) {
                continue;
            }
            if (!hasLineOfSight(world, eye, center)) {
                continue;
            }
            bestAngle = angle;
            best = entity;
        }
        return best;
    }

    private BlockPos findCrosshairBlock(PlayerEntity self, World world) {
        Vec3d eye = self.getEyePos();
        Vec3d end = eye.add(RotationUtil.lookVector(self.getYaw(), self.getPitch()).multiply(blocksValue.get()));
        BlockHit hit = world.raycast(eye, end, 0.1);
        return hit == null || hit.isEmpty() ? null : hit.pos();
    }

    private boolean hasLineOfSight(World world, Vec3d from, Vec3d to) {
        BlockHit hit = world.raycast(from, to, 0.2);
        return hit == null || hit.isEmpty();
    }

    private void clear() {
        crosshairEntity = null;
        crosshairBlock = null;
        crosshairDistance = -1.0;
    }
}
