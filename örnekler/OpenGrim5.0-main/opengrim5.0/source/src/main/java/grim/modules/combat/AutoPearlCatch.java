 














package grim.modules.combat;

import grim.game.Entity;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.GroupSetting;
import grim.settings.KeybindSetting;
import grim.settings.ModeSetting;
import grim.settings.RangeSetting;
import grim.settings.SliderSetting;
import grim.util.MathUtil;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.concurrent.ThreadLocalRandom;

public final class AutoPearlCatch extends Module {
    
    private final BoolSetting restoreOffhand = new BoolSetting("Restore Offhand", true);
    private final KeybindSetting simultaneousUpwardCatch = new KeybindSetting("Simultaneous Upward Catch", "Unbound");
    private final KeybindSetting quickCatch = new KeybindSetting("Quick Catch", "Unbound");
    private final SliderSetting predictionRange = new SliderSetting("Prediction Range", 60.0, 20.0, 100.0, 1.0);
    private final KeybindSetting upwardCatch = new KeybindSetting("Upward Catch", "Unbound");
    private final KeybindSetting delayedCatch = new KeybindSetting("Delayed Catch", "Unbound");
    private final BoolSetting autoAim = new BoolSetting("Auto Aim", true);
    private final RangeSetting catchDelay = new RangeSetting("Catch Delay", 0.0, 10.0, 1.0);
    private final GroupSetting slotSwap = new GroupSetting("Slot Swap");
    private final RangeSetting switchDelay = new RangeSetting(this.slotSwap, "Switch Delay", 0.0, 1000.0, 50.0);
    private final ModeSetting swapType = new ModeSetting(this.slotSwap, "Swap Type", "Visible", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.slotSwap, "Switch Back", true);
    private final ModeSetting mode = new ModeSetting(this.slotSwap, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.slotSwap, "Switch Back Delay", 0.0, 1000.0, 10.0);
    private final SliderSetting upwardCatchDelay = new SliderSetting("Upward Catch Delay", 2.0, 0.0, 6.0, 1.0);
    private final BoolSetting autoJump = new BoolSetting("Auto Jump", true);
    private final KeybindSetting simultaneousCatch = new KeybindSetting("Simultaneous Catch", "Unbound");
    private final GroupSetting rotations = new GroupSetting("Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.rotations, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.rotations, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.rotations, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.rotations, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.rotations, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.rotations, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.rotations, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.rotations, "Movement Correction", "Silent", "None", "Focused", "Silent");

    private static final double CATCH_RADIUS = 2.6;
    private static final double GRAVITY = 0.03;
    private static final double DRAG = 0.99;
    private static final double JUMP_IMPULSE = 0.42;

    private final Timer catchTimer = new Timer();
    private final Timer swapTimer = new Timer();
    private final Timer idleTimer = new Timer();
    private int previousSlot = -1;
    private boolean rotationActive;
    private float originalYaw;
    private float originalPitch;
    private int idleTicks;
    private boolean firstAction = true;
    private int catches;

    public AutoPearlCatch() {
        super("Auto Pearl Catch", "Catches airborne pearls using wind charges", Category.COMBAT);
        registerSettings(restoreOffhand, simultaneousUpwardCatch, quickCatch, predictionRange, upwardCatch,
                delayedCatch, autoAim, catchDelay, slotSwap, switchDelay, swapType, switchBack, mode,
                switchBackDelay, upwardCatchDelay, autoJump, simultaneousCatch, rotations, rotationMode,
                horizontalSpeed, resetThreshold, considerInventory, resetAfterTicks, smoothMode, verticalSpeed,
                movementCorrection);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        firstAction = true;
        previousSlot = -1;
        rotationActive = false;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
        previousSlot = -1;
        rotationActive = false;
        firstAction = true;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
        previousSlot = -1;
        rotationActive = false;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        World world = client.getWorld();
        if (player == null || world == null) {
            return;
        }
        Intercept intercept = findIntercept(player, world);
        if (intercept == null) {
            idleTimer.reset();
            if (switchBack.get() && previousSlot >= 0
                    && idleTimer.hasElapsed((long) Math.max(0.0, switchBackDelay.getLow()))) {
                restoreSlot();
            }
            resetRotation(player);
            return;
        }
        idleTimer.reset();
        if (autoAim.get() && !movementCorrection.is("None")) {
            aim(player, intercept.point());
        }
        if (!catchTimer.hasElapsed(catchDelayMillis()) && !firstAction) {
            return;
        }
        int slot = findWindChargeSlot(player);
        if (slot < 0) {
            return;
        }
        if (autoJump.get() && player.isOnGround()) {
            player.setVelocity(player.getVelocity().withY(JUMP_IMPULSE));
            player.setOnGround(false);
        }
        if (slot >= 9) {
            return;
        }
        if (mode.is("Auto") && swapTimer.hasElapsed((long) Math.max(0.0, switchDelay.getLow()))) {
            if (previousSlot < 0) {
                previousSlot = player.getInventory().getSelectedSlot();
            }
            if (swapType.is("Silent")) {
                InteractionManager.getInstance().setSelectedSlot(slot);
            } else {
                player.getInventory().setSelectedSlot(slot);
            }
            swapTimer.reset();
        } else if (mode.is("Manual") && slot != player.getInventory().getSelectedSlot()) {
            return;
        }
        ItemStack charge = player.getInventory().getStack(slot);
        player.setUsingItem(true);
        InteractionManager.getInstance().useItem(charge, slot);
        player.setUsingItem(false);
        catchTimer.reset();
        firstAction = false;
        catches++;
        if (switchBack.get() && restoreOffhand.get()) {
            restoreSlot();
        }
    }

    private Intercept findIntercept(PlayerEntity player, World world) {
        Intercept best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity entity : world.getEntitiesInRange(player.getPos(), predictionRange.get())) {
            if (entity == null || entity.equals(player) || !entity.isAlive() || !isPearl(entity)) {
                continue;
            }
            Intercept candidate = simulate(player, entity);
            if (candidate == null) {
                continue;
            }
            if (candidate.distance() < bestDistance) {
                bestDistance = candidate.distance();
                best = candidate;
            }
        }
        if (best == null || best.distance() > CATCH_RADIUS) {
            return null;
        }
        return best;
    }

    private Intercept simulate(PlayerEntity player, Entity pearl) {
        Vec3d position = pearl.getPos();
        Vec3d velocity = pearl.getVelocity();
        if (velocity.length() < 1.0E-4) {
            return null;
        }
        Vec3d eye = player.getEyePos();
        int horizon = (int) Math.min(80.0, Math.max(10.0, predictionRange.get()));
        for (int tick = 1; tick <= horizon; tick++) {
            position = position.add(velocity);
            velocity = velocity.multiply(DRAG).add(0.0, -GRAVITY, 0.0);
            double distance = position.distanceTo(eye);
            if (distance <= CATCH_RADIUS) {
                return new Intercept(position, distance, tick);
            }
        }
        return null;
    }

    private boolean isPearl(Entity entity) {
        String name = entity.getDisplayName().toLowerCase(java.util.Locale.ROOT);
        return name.contains("pearl");
    }

    private long catchDelayMillis() {
        double low = Math.max(0.0, catchDelay.getLow());
        double high = Math.max(low, catchDelay.getHigh());
        double ticks = low + ThreadLocalRandom.current().nextDouble(high - low + 1.0);
        if (upwardCatchBound()) {
            ticks += upwardCatchDelay.get();
        }
        if (quickCatchBound()) {
            ticks = 0.0;
        } else if (delayedCatchBound()) {
            ticks += catchDelay.getHigh();
        }
        return (long) (ticks * 50.0);
    }

    private boolean upwardCatchBound() {
        return !"Unbound".equalsIgnoreCase(upwardCatch.get())
                || !"Unbound".equalsIgnoreCase(simultaneousUpwardCatch.get());
    }

    private boolean quickCatchBound() {
        return !"Unbound".equalsIgnoreCase(quickCatch.get());
    }

    private boolean delayedCatchBound() {
        return !"Unbound".equalsIgnoreCase(delayedCatch.get())
                || !"Unbound".equalsIgnoreCase(simultaneousCatch.get());
    }

    private int findWindChargeSlot(PlayerEntity player) {
        int slot = player.getInventory().findHotbarSlot("wind_charge");
        if (slot >= 0) {
            return slot;
        }
        return considerInventory.get() ? player.getInventory().findSlot("wind_charge") : -1;
    }

    private void aim(PlayerEntity player, Vec3d point) {
        if (!rotationActive) {
            originalYaw = player.getYaw();
            originalPitch = player.getPitch();
            idleTicks = 0;
        }
        float targetYaw = RotationUtil.yawTo(player.getEyePos(), point);
        float targetPitch = RotationUtil.pitchTo(player.getEyePos(), point);
        float smoothing = smoothing();
        float yaw = player.getYaw() + MathUtil.wrapDegrees(targetYaw - player.getYaw()) * smoothing;
        float pitch = player.getPitch() + (targetPitch - player.getPitch()) * smoothing;
        if (rotationMode.is("Silent")) {
            player.setRotation(yaw, pitch);
        } else {
            MinecraftClient.getInstance().setRotation(yaw, pitch);
        }
        rotationActive = true;
    }

    private float smoothing() {
        double speed = Math.max(horizontalSpeed.getLow(), Math.min(horizontalSpeed.getHigh(), 180.0));
        double vertical = Math.max(verticalSpeed.getLow(), Math.min(verticalSpeed.getHigh(), 180.0));
        double combined = Math.max(1.0, (speed + vertical) / 2.0);
        double factor = switch (smoothMode.get()) {
            case "Eased" -> Math.sqrt(combined / 180.0);
            case "Latch" -> Math.min(1.0, combined / 90.0);
            case "Learned", "Orbit" -> combined / 120.0;
            default -> combined / 180.0;
        };
        return (float) MathUtil.clamp(factor, 0.15, 1.0);
    }

    private void resetRotation(PlayerEntity player) {
        if (!rotationActive) {
            return;
        }
        idleTicks++;
        if (idleTicks < (int) Math.max(1.0, resetAfterTicks.get())) {
            return;
        }
        if (resetThreshold.get() > 0.0) {
            player.setRotation(originalYaw, originalPitch);
        }
        rotationActive = false;
        idleTicks = 0;
    }

    private void restoreSlot() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && previousSlot >= 0) {
            player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
    }

    private record Intercept(Vec3d point, double distance, int ticks) {
    }

    public int getCatchCount() {
        return catches;
    }
}
