 
















package grim.modules.movement;

import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.MathUtil;
import grim.util.RotationUtil;
import grim.util.Timer;

public final class BowBoost extends Module {
    
    private final SliderSetting targetPitch = new SliderSetting("Target Pitch", 75.0, 0.0, 90.0, 1.0);
    private final GroupSetting rotations = new GroupSetting("Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.rotations, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.rotations, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.rotations, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.rotations, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.rotations, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.rotations, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.rotations, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.rotations, "Movement Correction", "Silent", "None", "Focused", "Silent");

    private final Timer boostTimer = new Timer();
    private boolean drawing;
    private int drawTicks;
    private float originalPitch;
    private boolean hasOriginalPitch;
    private float lastYaw;
    private int previousSlot = -1;

    public BowBoost() {
        super("Bow Boost", "Automatically performs a bow boost", Category.MOVEMENT);
        registerSettings(targetPitch, rotations, rotationMode, horizontalSpeed, resetThreshold, considerInventory,
                resetAfterTicks, smoothMode, verticalSpeed, movementCorrection);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        drawing = false;
        drawTicks = 0;
        hasOriginalPitch = false;
        previousSlot = -1;
        boostTimer.reset();
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null) {
            lastYaw = player.getYaw();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restorePitch();
        restoreSlot();
        drawing = false;
        drawTicks = 0;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restorePitch();
        restoreSlot();
        drawing = false;
        drawTicks = 0;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        if (considerInventory.get() && !isHoldingBow(player)) {
            int slot = player.getInventory().findHotbarSlot("bow");
            if (slot >= 0 && slot != player.getInventory().getSelectedSlot()) {
                if (previousSlot < 0) {
                    previousSlot = player.getInventory().getSelectedSlot();
                }
                player.getInventory().setSelectedSlot(slot);
            }
        }
        if (!isHoldingBow(player) || !hasArrow(player)) {
            resetDraw();
            return;
        }
        if (!drawing) {
            drawing = true;
            drawTicks = 0;
            originalPitch = player.getPitch();
            hasOriginalPitch = true;
            lastYaw = player.getYaw();
            InteractionManager.getInstance().useItem(player.getMainHandStack(),
                    player.getInventory().getSelectedSlot());
        }
        drawTicks++;
        if (!movementCorrection.is("None")) {
            aim(player);
        }
        if (Math.abs(MathUtil.wrapDegrees(player.getYaw() - lastYaw)) > resetThreshold.get()) {
            drawTicks = 0;
            boostTimer.reset();
        }
        lastYaw = player.getYaw();
        if (drawTicks >= Math.max(1, resetAfterTicks.getInt()) && boostTimer.hasElapsed(500)) {
            applyBoost(player);
            drawTicks = 0;
        }
    }

    private void aim(PlayerEntity player) {
        float desired = targetPitch.getFloat();
        float pitch = smoothPitch(player.getPitch(), desired);
        if (rotationMode.is("Client")) {
            player.setRotation(player.getYaw(), pitch);
        } else {
            MinecraftClient.getInstance().setRotation(player.getYaw(), pitch);
        }
        if (movementCorrection.is("Focused")) {
            Vec3d velocity = player.getVelocity();
            player.setVelocity(new Vec3d(velocity.x * 0.6, velocity.y, velocity.z * 0.6));
        }
    }

    private void applyBoost(PlayerEntity player) {
        float aimPitch = movementCorrection.is("None") ? player.getPitch() : targetPitch.getFloat();
        Vec3d look = RotationUtil.lookVector(player.getYaw(), aimPitch);
        Vec3d velocity = player.getVelocity();
        double horizontal = Math.min(0.8, Math.max(horizontalSpeed.getLow(), horizontalSpeed.getHigh()) / 100.0);
        double vertical = Math.min(1.2, Math.max(verticalSpeed.getLow(), verticalSpeed.getHigh()) / 100.0);
        double boostX = velocity.x - look.x * horizontal;
        double boostY = Math.max(velocity.y, -look.y * vertical);
        double boostZ = velocity.z - look.z * horizontal;
        player.setVelocity(new Vec3d(boostX, boostY, boostZ));
        player.setFallDistance(0.0);
        boostTimer.reset();
    }

    private float smoothPitch(float current, float target) {
        return switch (smoothMode.get()) {
            case "Smooth" -> current + (target - current) * 0.5f;
            case "Eased" -> current + (target - current) * 0.3f;
            case "Orbit" -> target + (float) (Math.sin(System.currentTimeMillis() / 250.0) * 2.0);
            case "Latch" -> Math.abs(current - target) < 0.5f ? target : current;
            case "Learned" -> (current + target) * 0.5f;
            default -> target;
        };
    }

    private boolean isHoldingBow(PlayerEntity player) {
        ItemStack held = player.getMainHandStack();
        return !held.isEmpty() && held.isBow();
    }

    private boolean hasArrow(PlayerEntity player) {
        return player.getInventory().hasItem("arrow")
                || player.getInventory().hasItem("spectral_arrow")
                || player.getInventory().hasItem("tipped_arrow");
    }

    private void resetDraw() {
        restorePitch();
        drawing = false;
        drawTicks = 0;
    }

    private void restorePitch() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && hasOriginalPitch) {
            player.setRotation(player.getYaw(), originalPitch);
        }
        hasOriginalPitch = false;
    }

    private void restoreSlot() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && previousSlot >= 0) {
            player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
    }
}
