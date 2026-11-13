 













package grim.modules.combat;

import grim.event.PacketEvent;
import grim.game.Entity;
import grim.game.InteractionManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.Locale;

public final class CrystalOptimizer extends Module {
    private final Timer attackTimer = new Timer();

    public CrystalOptimizer() {
        super("Crystal Optimizer", "Optimizes crystal explosion handling", Category.COMBAT);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        Entity current = TargetManager.current();
        if (current != null && isCrystal(current) && current.isRemoved()) {
            TargetManager.setCurrent(null);
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        World world = client.getWorld();
        if (self == null || world == null) {
            return;
        }
        cleanup(world);
        Entity current = TargetManager.current();
        if (current != null && (!current.isAlive() || current.isRemoved())) {
            TargetManager.setCurrent(null);
        }
        Entity target = findCrystal(self, world);
        if (target == null || client.getAttackCooldown() < 0.95 || !attackTimer.hasElapsed(180)) {
            return;
        }
        if (InteractionManager.getInstance().attack(target)) {
            attackTimer.reset();
            target.setAlive(false);
            TargetManager.setCurrent(target);
            cleanup(world);
        }
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !event.isIncoming()) {
            return;
        }
        String name = event.getPacketName().toLowerCase(Locale.ROOT);
        if (name.contains("explosion") || name.contains("entitystatus") || name.contains("particle")) {
            World world = MinecraftClient.getInstance().getWorld();
            if (world != null) {
                cleanup(world);
            }
        }
    }

    private void cleanup(World world) {
        world.getEntities().removeIf(entity -> isCrystal(entity) && (!entity.isAlive() || entity.isRemoved()));
    }

    private Entity findCrystal(PlayerEntity self, World world) {
        Entity best = null;
        double bestDistance = 4.5 * 4.5;
        Vec3d look = RotationUtil.lookVector(self.getYaw(), self.getPitch());
        for (Entity entity : world.getEntitiesInRange(self.getPos(), 4.5)) {
            if (!isCrystal(entity) || !entity.isAlive() || entity.isRemoved()) {
                continue;
            }
            Vec3d toEntity = entity.getPos().add(0.0, 0.5, 0.0).subtract(self.getEyePos()).normalize();
            if (look.dot(toEntity) < 0.9) {
                continue;
            }
            double distance = entity.getPos().squaredDistanceTo(self.getPos());
            if (distance <= bestDistance) {
                bestDistance = distance;
                best = entity;
            }
        }
        return best;
    }

    private static boolean isCrystal(Entity entity) {
        if (entity == null) {
            return false;
        }
        String name = entity.getName() == null ? "" : entity.getName().toLowerCase(Locale.ROOT);
        return name.contains("end_crystal") || name.contains("end crystal")
                || name.contains("crystal");
    }
}
