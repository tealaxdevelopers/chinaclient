 













package grim.modules.combat;

import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.Timer;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class WindHop extends Module {
    
    private final KeybindSetting activationKey = new KeybindSetting("Activation Key", "Unbound");
    private final BoolSetting autoAim = new BoolSetting("Auto Aim", true);
    private final GroupSetting slotSwap = new GroupSetting("Slot Swap");
    private final RangeSetting switchDelay = new RangeSetting(this.slotSwap, "Switch Delay", 0.0, 1000.0, 50.0);
    private final ModeSetting swapType = new ModeSetting(this.slotSwap, "Swap Type", "Visible", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.slotSwap, "Switch Back", true);
    private final ModeSetting mode = new ModeSetting(this.slotSwap, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.slotSwap, "Switch Back Delay", 0.0, 1000.0, 10.0);
    private final GroupSetting rotations = new GroupSetting("Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.rotations, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.rotations, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.rotations, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.rotations, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.rotations, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.rotations, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.rotations, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.rotations, "Movement Correction", "Silent", "None", "Focused", "Silent");
    private final BoolSetting autoJump = new BoolSetting("Auto Jump", true);

    private final Timer throwTimer = new Timer();
    private final Timer swapTimer = new Timer();
    private int previousSlot = -1;
    private long restoreAt;
    private boolean requested;
    private boolean usedThisFall;
    private float lastYaw;
    private int used;

    public WindHop() {
        super("Wind Hop", "Throws a wind charge beneath the player", Category.COMBAT);
        registerSettings(activationKey, autoAim, slotSwap, switchDelay, swapType, switchBack, mode, switchBackDelay, rotations, rotationMode, horizontalSpeed, resetThreshold, considerInventory, resetAfterTicks, smoothMode, verticalSpeed, movementCorrection, autoJump);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        throwTimer.reset();
        swapTimer.reset();
        requested = false;
        usedThisFall = false;
        restoreAt = 0L;
        used = 0;
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null) {
            lastYaw = self.getYaw();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
        requested = false;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
        requested = false;
    }

     
    public void activate() {
        requested = true;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        if (self == null) {
            requested = false;
            return;
        }
        if (restoreAt > 0L && System.currentTimeMillis() >= restoreAt) {
            restoreSlot();
        }
        if (self.isOnGround()) {
            usedThisFall = false;
        }
        boolean falling = !self.isOnGround() && self.getVelocity().y < -0.05;
        if ((!falling && !requested) || (usedThisFall && !requested) || !throwTimer.hasElapsed(400)) {
            return;
        }
        int slot = mode.is("Manual")
                ? (isWindCharge(self.getMainHandStack()) ? self.getInventory().getSelectedSlot() : -1)
                : findWindChargeSlot(self);
        if (slot < 0) {
            requested = false;
            return;
        }
        if (!selectSlot(self, slot)) {
            return;
        }
        if (autoAim.get()) {
            aimDown(self);
        } else {
            lastYaw = self.getYaw();
        }
        ItemStack stack = self.getInventory().getStack(slot);
        boolean usedItem = InteractionManager.getInstance().useItem(stack, slot);
        if (usedItem) {
            applyHop(self);
            usedThisFall = true;
            used++;
            throwTimer.reset();
            if (switchBack.get() || swapType.is("Silent")) {
                restoreAt = System.currentTimeMillis()
                        + (swapType.is("Silent") ? 0L : randomBetween(switchBackDelay));
            }
        }
        requested = false;
    }

    private void applyHop(PlayerEntity self) {
        if (!autoJump.get()) {
            return;
        }
        Vec3d velocity = self.getVelocity();
        double vertical = self.isOnGround() ? 0.42 : Math.max(velocity.y, 0.45);
        self.setVelocity(new Vec3d(velocity.x, vertical, velocity.z));
        self.setOnGround(false);
    }

    private void aimDown(PlayerEntity self) {
        float targetYaw = nearestTargetYaw(self);
        float yaw = smoothYaw(lastYaw, targetYaw);
        float pitch = smoothPitch(self.getPitch(), 89.0f);
        if (rotationMode.is("Client")) {
            self.setRotation(yaw, pitch);
        } else {
            MinecraftClient.getInstance().setRotation(yaw, pitch);
        }
        lastYaw = targetYaw;
    }

    private float nearestTargetYaw(PlayerEntity self) {
        if (grim.game.TargetManager.current() != null) {
            return grim.util.RotationUtil.yawTo(self.getEyePos(), grim.game.TargetManager.current().getPos());
        }
        return self.getYaw();
    }

    private float smoothYaw(float current, float target) {
        float step = (float) Math.max(1.0, Math.max(horizontalSpeed.getLow(), horizontalSpeed.getHigh()) * 0.15);
        return current + grim.util.MathUtil.clamp(grim.util.MathUtil.wrapDegrees(target - current), -step, step);
    }

    private float smoothPitch(float current, float target) {
        float step = (float) Math.max(1.0, Math.max(verticalSpeed.getLow(), verticalSpeed.getHigh()) * 0.15);
        float delta = grim.util.MathUtil.clamp(target - current, -step, step);
        return switch (smoothMode.get()) {
            case "Smooth" -> current + delta * 0.5f;
            case "Eased" -> current + delta * 0.3f;
            case "Latch" -> Math.abs(target - current) < step ? target : current;
            default -> current + delta;
        };
    }

    private int findWindChargeSlot(PlayerEntity self) {
        for (int i = 0; i < Math.min(9, self.getInventory().getMain().size()); i++) {
            if (isWindCharge(self.getInventory().getStack(i))) {
                return i;
            }
        }
        if (!considerInventory.get()) {
            return -1;
        }
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 9; i < main.size(); i++) {
            if (!isWindCharge(main.get(i))) {
                continue;
            }
            int hotbar = self.getInventory().getSelectedSlot();
            ItemStack displaced = self.getInventory().getStack(hotbar);
            self.getInventory().setStack(hotbar, main.get(i));
            self.getInventory().setStack(i, displaced);
            return hotbar;
        }
        return -1;
    }

    private boolean isWindCharge(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        String path = stack.getItemId().path().toLowerCase(Locale.ROOT);
        return path.equals("wind_charge") || path.contains("wind_charge");
    }

    private boolean selectSlot(PlayerEntity self, int slot) {
        if (self.getInventory().getSelectedSlot() == slot) {
            return true;
        }
        if (!swapTimer.hasElapsed(Math.max(0L, randomBetween(switchDelay)))) {
            return false;
        }
        if (previousSlot < 0) {
            previousSlot = self.getInventory().getSelectedSlot();
        }
        self.getInventory().setSelectedSlot(slot);
        swapTimer.reset();
        return true;
    }

    private void restoreSlot() {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null && previousSlot >= 0) {
            self.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
        restoreAt = 0L;
    }

    private long randomBetween(RangeSetting setting) {
        double low = Math.max(0.0, setting.getLow());
        double high = Math.max(low, setting.getHigh());
        return (long) (low + ThreadLocalRandom.current().nextDouble() * (high - low));
    }

    public int getUsed() {
        return used;
    }
}
