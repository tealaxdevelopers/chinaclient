 













package grim.modules.combat;

import grim.game.FriendManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.TeamManager;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.MathUtil;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.awt.Color;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class AimAssist extends Module {
    
    private final ModeSetting activation = new ModeSetting("Activation", "Always On", "Assisted", "On Attack", "Always On");
    private final SliderSetting range = new SliderSetting("Range", 6.0, 1.0, 50.0, 0.1);
    private final GroupSetting itemsToUse = new GroupSetting("Items To Use");
    private final MultiSelectIntSetting slots = new MultiSelectIntSetting(this.itemsToUse, "Slots");
    private final MultiSelectSetting items = new MultiSelectSetting(this.itemsToUse, "Items");
    private final ModeSetting mode = new ModeSetting(this.itemsToUse, "Mode", "All", "All", "Weapons", "Specified Slots", "Specified Items");
    private final GroupSetting rotations = new GroupSetting("Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.rotations, "Rotation Mode", "Client", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.rotations, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.rotations, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.rotations, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.rotations, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.rotations, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.rotations, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.rotations, "Movement Correction", "Silent", "None", "Focused", "Silent");
    private final MultiSelectSetting target = new MultiSelectSetting("Target", "minecraft:player");
    private final GroupSetting multipoint = new GroupSetting("Multipoint");
    private final SliderSetting horizontal = new SliderSetting(this.multipoint, "Horizontal", 50.0, 0.0, 100.0, 1.0);
    private final SliderSetting vertical = new SliderSetting(this.multipoint, "Vertical", 50.0, 0.0, 100.0, 1.0);
    private final GroupSetting limitFOV = new GroupSetting("Limit FOV");
    private final SliderSetting pitchLimit = new SliderSetting(this.limitFOV, "Pitch Limit", 45.0, 10.0, 180.0, 1.0);
    private final SliderSetting fov = new SliderSetting(this.limitFOV, "FOV", 90.0, 10.0, 180.0, 1.0);
    private final ModeSetting limitMode = new ModeSetting(this.limitFOV, "Limit Mode", "Single", "Single", "Split");
    private final SliderSetting yawLimit = new SliderSetting(this.limitFOV, "Yaw Limit", 90.0, 10.0, 180.0, 1.0);
    private final ColorSetting drawFOVColor = new ColorSetting(this.limitFOV, "Draw FOV Color", new Color(151, 71, 255, 255));
    private final BoolSetting drawFOV = new BoolSetting(this.limitFOV, "Draw FOV", false);
    private final SliderSetting strength = new SliderSetting("Strength", 100.0, 0.0, 500.0, 1.0);
    private final ModeSetting targetPriority = new ModeSetting("Target Priority", "Distance", "Distance", "Health", "FOV", "Hurt Tick", "None");
    private final BoolSetting randomize = new BoolSetting("Randomize", false);
    private final ModeSetting aimPoint = new ModeSetting("Aim Point", "Best Vector", "Best Vector", "Nearest Vector", "Feet");
    private final MultiKeybindSetting targetOptions = new MultiKeybindSetting("Target Options", "Ignore Friends", "Ignore Naked", "Ignore Walls");

    private final Timer resetTimer = new Timer();
    private PlayerEntity trackedTarget;
    private float restoreYaw;
    private float restorePitch;
    private boolean restoring;

    public AimAssist() {
        super("Aim Assist", "Automatically aims toward entities", Category.COMBAT);
        registerSettings(activation, range, itemsToUse, slots, items, mode, rotations, rotationMode, horizontalSpeed,
                resetThreshold, considerInventory, resetAfterTicks, smoothMode, verticalSpeed, movementCorrection,
                target, multipoint, horizontal, vertical, limitFOV, pitchLimit, fov, limitMode, yawLimit,
                drawFOVColor, drawFOV, strength, targetPriority, randomize, aimPoint, targetOptions);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        restoring = false;
        resetTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreView();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreView();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        if (self == null || client.getWorld() == null) {
            return;
        }
        if (!allowedItem(self)) {
            return;
        }
        PlayerEntity selected = null;
        if (activation.is("On Attack")) {
            if (TargetManager.current() instanceof PlayerEntity current && current.isAlive()) {
                selected = current;
            }
        } else {
            selected = chooseTarget(self);
        }
        if (selected == null || !withinRange(self, selected)) {
            if (trackedTarget != null && resetTimer.hasElapsed((long) (Math.max(1.0, resetAfterTicks.get()) * 50.0))) {
                restoreView();
            }
            return;
        }
        if (!passesFovLimit(self, selected)) {
            return;
        }
        if (activation.is("Assisted") && !alreadyNearTarget(self, selected)) {
            return;
        }
        if (!restoring) {
            restoreYaw = self.getYaw();
            restorePitch = self.getPitch();
            restoring = true;
        }
        Vec3d point = resolveAimPoint(self, selected);
        float desiredYaw = RotationUtil.yawTo(self.getEyePos(), point);
        float desiredPitch = RotationUtil.pitchTo(self.getEyePos(), point);
        rotateToward(self, desiredYaw, desiredPitch);
        trackedTarget = selected;
        TargetManager.setCurrent(selected);
        resetTimer.reset();
    }

    private boolean allowedItem(PlayerEntity self) {
        if (mode.is("All")) {
            return true;
        }
        if (mode.is("Weapons")) {
            return isWeapon(self.getHeldItem());
        }
        if (mode.is("Specified Items")) {
            if (items.getSelected().isEmpty()) {
                return true;
            }
            for (String option : items.getSelected()) {
                if (self.getHeldItem().is(normalizePath(option))) {
                    return true;
                }
            }
            if (considerInventory.get()) {
                for (String option : items.getSelected()) {
                    if (self.getInventory().hasItem(normalizePath(option))) {
                        return true;
                    }
                }
            }
            return false;
        }
        return true;
    }

    private PlayerEntity chooseTarget(PlayerEntity self) {
        List<PlayerEntity> candidates = MinecraftClient.getInstance().getWorld()
                .getPlayersInRange(self.getEyePos(), range.get());
        PlayerEntity best = null;
        double bestScore = Double.MAX_VALUE;
        int inspected = 0;
        for (PlayerEntity candidate : candidates) {
            if (++inspected > 64) {
                break;
            }
            if (candidate == self || !candidate.isAlive() || candidate.isBot()) {
                continue;
            }
            if (targetOptions.isEnabled("Ignore Friends")
                    && (FriendManager.isFriend(candidate) || TeamManager.isTeammate(candidate))) {
                continue;
            }
            if (targetOptions.isEnabled("Ignore Naked") && isNaked(candidate)) {
                continue;
            }
            if (targetOptions.isEnabled("Ignore Walls") && !hasLineOfSight(self, candidate)) {
                continue;
            }
            double score = scoreTarget(self, candidate);
            if (score < bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }

    private double scoreTarget(PlayerEntity self, PlayerEntity candidate) {
        return switch (targetPriority.get()) {
            case "Health" -> candidate.getHealth();
            case "FOV" -> angleDistance(self, candidate);
            case "Hurt Tick" -> -candidate.getHurtTime();
            case "None" -> 0.0;
            default -> self.getPos().squaredDistanceTo(candidate.getPos());
        };
    }

    private double angleDistance(PlayerEntity self, PlayerEntity candidate) {
        Vec3d point = candidate.getEyePos();
        float yaw = RotationUtil.yawTo(self.getEyePos(), point);
        float pitch = RotationUtil.pitchTo(self.getEyePos(), point);
        double deltaYaw = MathUtil.wrapDegrees(yaw - self.getYaw());
        double deltaPitch = pitch - self.getPitch();
        return deltaYaw * deltaYaw + deltaPitch * deltaPitch;
    }

    private boolean withinRange(PlayerEntity self, PlayerEntity candidate) {
        return self.getEyePos().squaredDistanceTo(candidate.getPos()) <= range.get() * range.get();
    }

    private boolean alreadyNearTarget(PlayerEntity self, PlayerEntity candidate) {
        Vec3d point = candidate.getEyePos();
        float yaw = RotationUtil.yawTo(self.getEyePos(), point);
        float pitch = RotationUtil.pitchTo(self.getEyePos(), point);
        double deltaYaw = Math.abs(MathUtil.wrapDegrees(yaw - self.getYaw()));
        double deltaPitch = Math.abs(pitch - self.getPitch());
        return deltaYaw <= Math.max(25.0, fov.get() / 2.0)
                && deltaPitch <= Math.max(25.0, pitchLimit.get() / 2.0);
    }

    private boolean isNaked(PlayerEntity player) {
        if (!player.getHeldItem().isEmpty() || !player.getOffHandStack().isEmpty()) {
            return false;
        }
        for (var stack : player.getArmorItems()) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private boolean hasLineOfSight(PlayerEntity self, PlayerEntity candidate) {
        Vec3d start = self.getEyePos();
        Vec3d end = candidate.getEyePos();
        var hit = MinecraftClient.getInstance().getWorld().raycast(start, end, 0.2);
        if (hit.isEmpty()) {
            return true;
        }
        return hit.hitPos().squaredDistanceTo(end) < 0.5;
    }

    private boolean passesFovLimit(PlayerEntity self, PlayerEntity candidate) {
        double yawHalf = limitMode.is("Split") ? yawLimit.get() / 2.0 : fov.get() / 2.0;
        double pitchHalf = limitMode.is("Split") ? pitchLimit.get() / 2.0 : fov.get() / 2.0;
        Vec3d point = candidate.getEyePos();
        float targetYaw = RotationUtil.yawTo(self.getEyePos(), point);
        float targetPitch = RotationUtil.pitchTo(self.getEyePos(), point);
        double deltaYaw = Math.abs(MathUtil.wrapDegrees(targetYaw - self.getYaw()));
        double deltaPitch = Math.abs(targetPitch - self.getPitch());
        return deltaYaw <= yawHalf && deltaPitch <= pitchHalf;
    }

    private Vec3d resolveAimPoint(PlayerEntity self, PlayerEntity targetPlayer) {
        if (aimPoint.is("Feet")) {
            return targetPlayer.getPos();
        }
        if (aimPoint.is("Nearest Vector")) {
            Vec3d eye = self.getEyePos();
            var box = targetPlayer.getBox();
            return new Vec3d(
                    MathUtil.clamp(eye.x, box.minX, box.maxX),
                    MathUtil.clamp(eye.y, box.minY, box.maxY),
                    MathUtil.clamp(eye.z, box.minZ, box.maxZ));
        }
        var box = targetPlayer.getBox();
        double y = box.minY + box.sizeY() * MathUtil.clamp(vertical.get() / 100.0, 0.0, 1.0);
        Vec3d center = new Vec3d(targetPlayer.getPos().x, y, targetPlayer.getPos().z);
        Vec3d direction = center.subtract(self.getEyePos()).withY(0.0);
        if (direction.horizontalLength() < 1.0e-4) {
            return center;
        }
        direction = direction.normalize();
        Vec3d side = new Vec3d(-direction.z, 0.0, direction.x);
        double lateral = (MathUtil.clamp(horizontal.get() / 100.0, 0.0, 1.0) - 0.5) * box.sizeX();
        return center.add(side.multiply(lateral));
    }

    private void rotateToward(PlayerEntity self, float desiredYaw, float desiredPitch) {
        double deltaYaw = MathUtil.wrapDegrees(desiredYaw - self.getYaw());
        double deltaPitch = desiredPitch - self.getPitch();
        double factor = applySmoothMode(deltaYaw, deltaPitch);
        double maxYaw = Math.max(0.25, horizontalSpeed.getHigh() * 0.12 * strength.get() / 100.0);
        double maxPitch = Math.max(0.25, verticalSpeed.getHigh() * 0.12 * strength.get() / 100.0);
        if (randomize.get()) {
            maxYaw *= 0.85 + ThreadLocalRandom.current().nextDouble() * 0.3;
            maxPitch *= 0.85 + ThreadLocalRandom.current().nextDouble() * 0.3;
        }
        double stepYaw = MathUtil.clamp(deltaYaw * factor, -maxYaw, maxYaw);
        double stepPitch = MathUtil.clamp(deltaPitch * factor, -maxPitch, maxPitch);
        if (smoothMode.is("Latch") && Math.abs(deltaYaw) + Math.abs(deltaPitch) <= resetThreshold.get()) {
            stepYaw = deltaYaw;
            stepPitch = deltaPitch;
        }
        if (smoothMode.is("Orbit")) {
            double orbit = Math.sin(System.currentTimeMillis() / 220.0) * Math.min(maxYaw, 1.5);
            stepYaw = MathUtil.clamp(stepYaw + orbit, -maxYaw, maxYaw);
        }
        float nextYaw = self.getYaw() + (float) stepYaw;
        float nextPitch = MathUtil.clamp(self.getPitch() + (float) stepPitch, -90.0f, 90.0f);
        if (rotationMode.is("Client")) {
            MinecraftClient.getInstance().setRotation(nextYaw, nextPitch);
        } else {
            self.setRotation(nextYaw, nextPitch);
        }
    }

    private double applySmoothMode(double deltaYaw, double deltaPitch) {
        double magnitude = Math.abs(deltaYaw) + Math.abs(deltaPitch);
        return switch (smoothMode.get()) {
            case "Smooth" -> MathUtil.clamp(0.25 + magnitude / 180.0, 0.25, 0.85);
            case "Eased" -> MathUtil.clamp(0.15 + Math.sqrt(magnitude) / 30.0, 0.15, 0.9);
            case "Learned" -> MathUtil.clamp(0.2 + magnitude / 120.0, 0.2, 0.95);
            case "Latch" -> 0.65;
            case "Orbit" -> 0.4;
            default -> 1.0;
        };
    }

    private void restoreView() {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null && restoring) {
            self.setRotation(restoreYaw, restorePitch);
        }
        restoring = false;
        trackedTarget = null;
    }

    private static boolean isWeapon(grim.game.ItemStack stack) {
        return !stack.isEmpty() && (stack.isSword() || stack.isAxe() || stack.isMace()
                || stack.isTrident() || stack.isSpear());
    }

    private static String normalizePath(String value) {
        String normalized = value.toLowerCase();
        int colon = normalized.indexOf(':');
        return colon >= 0 ? normalized.substring(colon + 1) : normalized;
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled() || !drawFOV.get() || context == null) {
            return;
        }
        Color color = drawFOVColor.get();
        float width = context.screenWidth();
        float height = context.screenHeight();
        float yawHalf = (float) (limitMode.is("Split") ? yawLimit.get() / 2.0 : fov.get() / 2.0);
        float pitchHalf = (float) (limitMode.is("Split") ? pitchLimit.get() / 2.0 : fov.get() / 2.0);
        float boxWidth = Math.min(width * 0.9f, width * yawHalf / 90.0f);
        float boxHeight = Math.min(height * 0.9f, height * pitchHalf / 90.0f);
        context.draw2DOutline((width - boxWidth) / 2.0f, (height - boxHeight) / 2.0f,
                boxWidth, boxHeight, color, 1.0f);
        context.draw2DLine(width / 2.0f, height / 2.0f - boxHeight / 2.0f,
                width / 2.0f, height / 2.0f + boxHeight / 2.0f, color, 1.0f);
    }
}
