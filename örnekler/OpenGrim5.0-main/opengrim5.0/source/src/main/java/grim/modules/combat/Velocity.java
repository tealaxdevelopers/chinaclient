 













package grim.modules.combat;

import grim.event.PacketEvent;
import grim.game.Entity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.Timer;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class Velocity extends Module {
    
    private final BoolSetting disableInFluid = new BoolSetting("Disable In Fluid", false);
    private final GroupSetting slotSwap = new GroupSetting("Slot Swap");
    private final ModeSetting swapType = new ModeSetting(this.slotSwap, "Swap Type", "Visible", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.slotSwap, "Switch Back", true);
    private final ModeSetting mode = new ModeSetting(this.slotSwap, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.slotSwap, "Switch Back Delay", 0.0, 1000.0, 10.0);
    private final ModeSetting mode2 = new ModeSetting("Mode", "Normal", "Normal", "Pearl");
    private final GroupSetting rotations = new GroupSetting("Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.rotations, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.rotations, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.rotations, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.rotations, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.rotations, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.rotations, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.rotations, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.rotations, "Movement Correction", "Silent", "None", "Focused", "Silent");
    private final RangeSetting horizontal = new RangeSetting("Horizontal", 0.0, 100.0, 1.0);
    private final RangeSetting vertical = new RangeSetting("Vertical", 0.0, 100.0, 1.0);

    private final Timer packetTimer = new Timer();
    private long reducedPackets;

    public Velocity() {
        super("Velocity", "Modifies the player's received knockback", Category.COMBAT);
        registerSettings(disableInFluid, slotSwap, swapType, switchBack, mode, switchBackDelay, mode2, rotations, rotationMode, horizontalSpeed, resetThreshold, considerInventory, resetAfterTicks, smoothMode, verticalSpeed, movementCorrection, horizontal, vertical);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        packetTimer.reset();
        reducedPackets = 0L;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        reducedPackets = 0L;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        reducedPackets = 0L;
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || event.isCancelled() || !event.isIncoming() || !isVelocityPacket(event.getPacketName())) {
            return;
        }
        if (!packetTimer.hasElapsed(50)) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        if (self == null) {
            return;
        }
        if (disableInFluid.get() && (self.isInWater() || self.isInLava())) {
            return;
        }
        if (mode2.is("Pearl") && !hasPearlInFlight(self)) {
            return;
        }
        double horizontalRetention = retention(horizontal);
        double verticalRetention = retention(vertical);
        if (horizontalRetention >= 1.0 && verticalRetention >= 1.0) {
            return;
        }
        event.cancel();
        applyReducedVelocity(self, horizontalRetention, verticalRetention);
        packetTimer.reset();
        reducedPackets++;
    }

    private boolean isVelocityPacket(String packetName) {
        String name = packetName == null ? "" : packetName.toLowerCase(Locale.ROOT);
        return name.contains("velocity") || name.contains("explosion") || name.contains("knockback");
    }

    private boolean hasPearlInFlight(PlayerEntity self) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return false;
        }
        for (Entity entity : world.getEntitiesInRange(self.getPos(), 32.0)) {
            String name = entity.getName() == null ? "" : entity.getName().toLowerCase(Locale.ROOT);
            if (name.contains("ender_pearl") || name.contains("pearl")) {
                return true;
            }
        }
        return self.getSpeed() > 0.35;
    }

    private void applyReducedVelocity(PlayerEntity self, double horizontalRetention, double verticalRetention) {
        Vec3d velocity = self.getVelocity();
        Vec3d result;
        if (velocity.horizontalLength() > 0.15) {
            result = new Vec3d(velocity.x * horizontalRetention, velocity.y * verticalRetention,
                    velocity.z * horizontalRetention);
        } else {
            Entity attacker = findAttacker(self);
            if (attacker != null) {
                Vec3d away = self.getPos().subtract(attacker.getPos());
                double length = Math.max(0.001, away.horizontalLength());
                double base = 0.42;
                result = new Vec3d(away.x / length * base * horizontalRetention,
                        0.36 * verticalRetention,
                        away.z / length * base * horizontalRetention);
            } else {
                result = new Vec3d(velocity.x * horizontalRetention, velocity.y * verticalRetention,
                        velocity.z * horizontalRetention);
            }
        }
        self.setVelocity(result);
    }

    private Entity findAttacker(PlayerEntity self) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return null;
        }
        Entity closest = null;
        double best = 36.0;
        for (PlayerEntity candidate : world.getPlayers()) {
            if (candidate == self || !candidate.isAlive()) {
                continue;
            }
            double distance = candidate.getPos().squaredDistanceTo(self.getPos());
            if (distance <= best) {
                best = distance;
                closest = candidate;
            }
        }
        return closest;
    }

    private double retention(RangeSetting setting) {
        double low = Math.max(0.0, Math.min(100.0, setting.getLow()));
        double high = Math.max(low, Math.min(100.0, setting.getHigh()));
        double value = low + ThreadLocalRandom.current().nextDouble() * (high - low);
        return value / 100.0;
    }

    public long getReducedPackets() {
        return reducedPackets;
    }
}
