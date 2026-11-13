 













package grim.modules.combat;

import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.InteractionManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.MathUtil;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.Locale;

public final class WindChargeDeflect extends Module {
    
    private final BoolSetting ignoreFriends = new BoolSetting("Ignore Friends", true);
    private final BoolSetting onlyAfterPearl = new BoolSetting("Only After Pearl", false);
    private final GroupSetting rotations = new GroupSetting("Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.rotations, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.rotations, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.rotations, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.rotations, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.rotations, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.rotations, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.rotations, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.rotations, "Movement Correction", "Silent", "None", "Focused", "Silent");

    private static final double DEFLECT_RANGE = 8.0;

    private final Timer attackTimer = new Timer();
    private Entity lastCharge;
    private long deflected;

    public WindChargeDeflect() {
        super("Wind Charge Deflect", "Hits enemy wind charges away to stop pearl catches", Category.COMBAT);
        registerSettings(ignoreFriends, onlyAfterPearl, rotations, rotationMode, horizontalSpeed, resetThreshold, considerInventory, resetAfterTicks, smoothMode, verticalSpeed, movementCorrection);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        attackTimer.reset();
        lastCharge = null;
        deflected = 0L;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        lastCharge = null;
        deflected = 0L;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        lastCharge = null;
        deflected = 0L;
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !attackTimer.hasElapsed(80)) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        if (self == null) {
            lastCharge = null;
            return;
        }
        if (onlyAfterPearl.get() && !hasPearlInFlight(self)) {
            lastCharge = null;
            return;
        }
        Entity charge = findWindCharge(self);
        lastCharge = charge;
        if (charge == null) {
            return;
        }
        aim(self, predictedPosition(charge));
        if (InteractionManager.getInstance().attack(charge)) {
            deflected++;
            attackTimer.reset();
        }
    }

    private Entity findWindCharge(PlayerEntity self) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return null;
        }
        Entity best = null;
        double bestDistance = DEFLECT_RANGE * DEFLECT_RANGE;
        for (Entity entity : world.getEntitiesInRange(self.getPos(), DEFLECT_RANGE)) {
            if (entity == self || !entity.isAlive() || !isWindCharge(entity)) {
                continue;
            }
            if (ignoreFriends.get() && ownerLikelyFriend(entity)) {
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

    private boolean isWindCharge(Entity entity) {
        String name = entity.getName() == null ? "" : entity.getName().toLowerCase(Locale.ROOT).replace(' ', '_');
        return name.contains("wind_charge") || name.contains("windcharge");
    }

    private boolean ownerLikelyFriend(Entity charge) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return false;
        }
        for (PlayerEntity player : world.getPlayersInRange(charge.getPos(), 3.0)) {
            if (FriendManager.isFriend(player) || TeamManager.isTeammate(player)) {
                return true;
            }
        }
        return false;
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

    private Vec3d predictedPosition(Entity charge) {
        Vec3d velocity = charge.getVelocity();
        double scale = Math.min(1.0, Math.max(0.0, (double) resetAfterTicks.getInt() / 10.0));
        return charge.getPos().add(velocity.x * scale, velocity.y * scale, velocity.z * scale);
    }

    private void aim(PlayerEntity self, Vec3d point) {
        float targetYaw = RotationUtil.yawTo(self.getEyePos(), point);
        float targetPitch = RotationUtil.pitchTo(self.getEyePos(), point);
        float yaw = smoothYaw(self.getYaw(), targetYaw);
        float pitch = smoothPitch(self.getPitch(), targetPitch);
        if (Math.abs(MathUtil.wrapDegrees(targetYaw - self.getYaw())) > resetThreshold.get()) {
            yaw = targetYaw;
        }
        if (rotationMode.is("Client")) {
            self.setRotation(yaw, pitch);
        } else {
            MinecraftClient.getInstance().setRotation(yaw, pitch);
        }
        if (movementCorrection.is("Focused")) {
            Vec3d velocity = self.getVelocity();
            self.setVelocity(new Vec3d(velocity.x * 0.7, velocity.y, velocity.z * 0.7));
        }
    }

    private float smoothYaw(float current, float target) {
        float step = (float) Math.max(1.0, Math.max(horizontalSpeed.getLow(), horizontalSpeed.getHigh()) * 0.15);
        return current + MathUtil.clamp(MathUtil.wrapDegrees(target - current), -step, step);
    }

    private float smoothPitch(float current, float target) {
        float step = (float) Math.max(1.0, Math.max(verticalSpeed.getLow(), verticalSpeed.getHigh()) * 0.15);
        float delta = MathUtil.clamp(target - current, -step, step);
        return switch (smoothMode.get()) {
            case "Smooth" -> current + delta * 0.5f;
            case "Eased" -> current + delta * 0.3f;
            case "Latch" -> Math.abs(target - current) < step ? target : current;
            default -> current + delta;
        };
    }

    public Entity getLastCharge() {
        return lastCharge;
    }

    public long getDeflected() {
        return deflected;
    }
}
