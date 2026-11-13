 














package grim.modules.combat;

import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.ColorSetting;
import grim.settings.GroupSetting;
import grim.settings.ModeSetting;
import grim.settings.MultiKeybindSetting;
import grim.settings.MultiSelectSetting;
import grim.settings.RangeSetting;
import grim.settings.SliderSetting;
import grim.util.MathUtil;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.awt.Color;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class AutoMace extends Module {
    
    private final RangeSetting cps = new RangeSetting("CPS", 1.0, 20.0, 0.5);
    private final BoolSetting simulateMouse = new BoolSetting(this.cps, "Simulate Mouse", false);
    private final ModeSetting aimPoint = new ModeSetting(this.cps, "Aim Point", "Best Vector", "Best Vector", "Nearest Vector", "Feet");
    private final ModeSetting targetPriority = new ModeSetting(this.cps, "Target Priority", "Distance", "Distance", "Health", "FOV", "Hurt Tick", "None");
    private final SliderSetting range = new SliderSetting(this.cps, "Range", 6.0, 1.0, 50.0, 0.1);
    private final GroupSetting limitFOV = new GroupSetting(this.cps, "Limit FOV");
    private final SliderSetting pitchLimit = new SliderSetting(this.cps, "Pitch Limit", 45.0, 10.0, 180.0, 1.0);
    private final SliderSetting fov = new SliderSetting(this.cps, "FOV", 90.0, 10.0, 180.0, 1.0);
    private final ModeSetting limitMode = new ModeSetting(this.cps, "Limit Mode", "Single", "Single", "Split");
    private final SliderSetting yawLimit = new SliderSetting(this.cps, "Yaw Limit", 90.0, 10.0, 180.0, 1.0);
    private final ColorSetting drawFOVColor = new ColorSetting(this.cps, "Draw FOV Color", new Color(151, 71, 255, 255));
    private final BoolSetting drawFOV = new BoolSetting(this.cps, "Draw FOV", false);
    private final SliderSetting multipoint = new SliderSetting(this.cps, "Multipoint", 50.0, 0.0, 100.0, 1.0);
    private final BoolSetting randomize = new BoolSetting(this.cps, "Randomize", false);
    private final BoolSetting workWithMaceSwap = new BoolSetting(this.cps, "Work With Mace Swap", true);
    private final BoolSetting autoAim = new BoolSetting(this.cps, "Auto Aim", false);
    private final BoolSetting cancelWhileGliding = new BoolSetting(this.cps, "Cancel While Gliding", true);
    private final BoolSetting cancelInScreens = new BoolSetting(this.cps, "Cancel In Screens", true);
    private final GroupSetting cancelOnUse = new GroupSetting(this.cps, "Cancel On Use");
    private final MultiSelectSetting items = new MultiSelectSetting(this.cps, "Items");
    private final ModeSetting mode = new ModeSetting(this.cps, "Mode", "All Items", "All Items", "Allow Shielding", "Specific Items");
    private final MultiSelectSetting target = new MultiSelectSetting(this.cps, "Target", "minecraft:player");
    private final MultiKeybindSetting targetOptions = new MultiKeybindSetting(this.cps, "Target Options", "Ignore Friends", "Ignore Naked", "Ignore Walls");
    private final GroupSetting rotations = new GroupSetting(this.cps, "Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.cps, "Rotation Mode", "Client", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.cps, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.cps, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.cps, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.cps, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.cps, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.cps, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.cps, "Movement Correction", "Silent", "None", "Focused", "Silent");
    private final SliderSetting fallDistance = new SliderSetting("Fall Distance", 1.5, 1.5, 9.0, 0.1);

    private final Timer attackTimer = new Timer();
    private final Timer swapTimer = new Timer();
    private final Timer idleTimer = new Timer();
    private float originalYaw;
    private float originalPitch;
    private int idleTicks;
    private boolean rotationActive;
    private double trackedFallDistance;
    private boolean firstAction = true;

    public AutoMace() {
        super("Auto Mace", "Makes fighting with Mace much easier", Category.COMBAT);
        registerSettings(cps, simulateMouse, aimPoint, targetPriority, range, limitFOV, pitchLimit, fov, limitMode,
                yawLimit, drawFOVColor, drawFOV, multipoint, randomize, workWithMaceSwap, autoAim,
                cancelWhileGliding, cancelInScreens, cancelOnUse, items, mode, target, targetOptions, rotations,
                rotationMode, horizontalSpeed, resetThreshold, considerInventory, resetAfterTicks, smoothMode,
                verticalSpeed, movementCorrection, fallDistance);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        firstAction = true;
        idleTicks = 0;
        rotationActive = false;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        rotationActive = false;
        idleTicks = 0;
        trackedFallDistance = 0.0;
        firstAction = true;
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
        if (cancelInScreens.get() && client.getCurrentScreen() != null) {
            return;
        }
        if (cancelWhileGliding.get() && isGliding(player)) {
            return;
        }
        if (isCancelled(player)) {
            return;
        }
        PlayerEntity found = findTarget(player, world);
        TargetManager.setCurrent(found);
        if (found == null) {
            idleTimer.reset();
            resetRotation(player);
            return;
        }
        idleTimer.reset();
        if (autoAim.get() && !movementCorrection.is("None")) {
            aim(player, found);
        }
        if (workWithMaceSwap.get() && !hasMaceInHand(player)) {
            if (swapTimer.hasElapsed((long) Math.max(50.0, 1000.0 / Math.max(1.0, cps.getHigh())))
                    || firstAction) {
                ensureMaceInHand(player);
                swapTimer.reset();
            }
            return;
        }
        if (!attackTimer.hasElapsed(attackDelayMillis()) && !firstAction) {
            return;
        }
        if (effectiveFallDistance(player) < fallDistance.get() || player.isOnGround()) {
            return;
        }
        if (!autoAim.get() && !isAimedAt(player, found)) {
            return;
        }
        InteractionManager.getInstance().attack(found);
        if (simulateMouse.get()) {
            InteractionManager.getInstance().swingHand(true);
        }
        attackTimer.reset();
        firstAction = false;
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled() || !drawFOV.get()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        double radius = Math.max(0.5, Math.min(12.0, range.get() * Math.sin(Math.toRadians(fov.get() / 2.0))));
        context.drawCircle(player.getPos(), (float) radius, drawFOVColor.get(), 1.5f);
    }

    private PlayerEntity findTarget(PlayerEntity self, World world) {
        if (!target.isEnabled("minecraft:player")) {
            return null;
        }
        List<PlayerEntity> candidates = world.getPlayersInRange(self.getPos(), range.get());
        PlayerEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (PlayerEntity candidate : candidates) {
            if (candidate == null || candidate.equals(self) || !candidate.isAlive()) {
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
            if (!insideFov(self, candidate)) {
                continue;
            }
            double score = score(candidate, self);
            if (score < bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }

    private double score(PlayerEntity candidate, PlayerEntity self) {
        return switch (targetPriority.get()) {
            case "Health" -> candidate.getHealth();
            case "FOV" -> Math.abs(MathUtil.wrapDegrees(yawTo(self, candidate) - self.getYaw()));
            case "Hurt Tick" -> -candidate.getHurtTime();
            case "None" -> 0.0;
            default -> candidate.getPos().squaredDistanceTo(self.getPos());
        };
    }

    private boolean isNaked(PlayerEntity player) {
        for (ItemStack stack : player.getArmorItems()) {
            if (stack != null && !stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private boolean hasLineOfSight(PlayerEntity self, PlayerEntity candidate) {
        World world = MinecraftClient.getInstance().getWorld();
        return world != null && world.raycast(self.getEyePos(), candidate.getEyePos(), 0.25).isEmpty();
    }

    private boolean insideFov(PlayerEntity self, PlayerEntity candidate) {
        float yaw = yawTo(self, candidate);
        double delta = Math.abs(MathUtil.wrapDegrees(yaw - self.getYaw()));
        if (limitMode.is("Split")) {
            if (delta > yawLimit.get() / 2.0) {
                return false;
            }
            double pitchDelta = Math.abs(candidate.getPos().y + 1.0 - self.getEyePos().y);
            return pitchDelta <= pitchLimit.get() / 8.0;
        }
        return delta <= fov.get() / 2.0;
    }

    private float yawTo(PlayerEntity self, PlayerEntity target) {
        return RotationUtil.yawTo(self.getEyePos(), aimVector(self, target));
    }

    private Vec3d aimVector(PlayerEntity self, PlayerEntity target) {
        Vec3d base = switch (aimPoint.get()) {
            case "Feet" -> target.getPos();
            case "Nearest Vector" -> target.getPos().add(0.0, target.getHeight() / 2.0, 0.0);
            default -> target.getEyePos();
        };
        double spread = multipoint.get() / 100.0 * Math.max(0.1, target.getWidth() / 2.0);
        if (spread <= 0.0) {
            return base;
        }
        if (randomize.get()) {
            return base.add(ThreadLocalRandom.current().nextDouble(-spread, spread), 0.0,
                    ThreadLocalRandom.current().nextDouble(-spread, spread));
        }
        return base.add(spread, 0.0, 0.0);
    }

    private void aim(PlayerEntity player, PlayerEntity target) {
        if (!rotationActive) {
            originalYaw = player.getYaw();
            originalPitch = player.getPitch();
            rotationActive = true;
            idleTicks = 0;
        }
        Vec3d point = aimVector(player, target);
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
    }

    private float smoothing() {
        double speed = Math.max(horizontalSpeed.getLow(), Math.min(horizontalSpeed.getHigh(), 180.0));
        double vertical = Math.max(verticalSpeed.getLow(), Math.min(verticalSpeed.getHigh(), 180.0));
        double base = Math.max(0.5, (speed + vertical) / 2.0);
        double factor = switch (smoothMode.get()) {
            case "Eased" -> Math.sqrt(base / 180.0);
            case "Latch" -> Math.min(1.0, base / 90.0);
            case "Learned", "Orbit" -> base / 120.0;
            default -> base / 180.0;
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

    private boolean isAimedAt(PlayerEntity player, PlayerEntity target) {
        float yaw = RotationUtil.yawTo(player.getEyePos(), aimVector(player, target));
        double delta = Math.abs(MathUtil.wrapDegrees(yaw - player.getYaw()));
        return delta <= resetThreshold.get();
    }

    private boolean isGliding(PlayerEntity player) {
        ItemStack chest = player.getArmorItems()[2];
        return chest != null && chest.isElytra() && !player.isOnGround();
    }

    private boolean isCancelled(PlayerEntity player) {
        if (!player.isUsingItem()) {
            return false;
        }
        ItemStack held = player.getActiveItem();
        if (held.isEmpty()) {
            return false;
        }
        return switch (mode.get()) {
            case "All Items" -> true;
            case "Allow Shielding" -> player.isShielded();
            case "Specific Items" -> items.isEnabled(held.getItemId().toString());
            default -> false;
        };
    }

    private boolean hasMaceInHand(PlayerEntity player) {
        return player.getMainHandStack().isMace();
    }

    private void ensureMaceInHand(PlayerEntity player) {
        int hotbar = Math.min(9, player.getInventory().getMain().size());
        for (int slot = 0; slot < hotbar; slot++) {
            if (player.getInventory().getStack(slot).isMace()) {
                player.getInventory().setSelectedSlot(slot);
                return;
            }
        }
        if (!considerInventory.get()) {
            return;
        }
        for (int slot = hotbar; slot < player.getInventory().getMain().size(); slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (stack.isMace()) {
                int selected = player.getInventory().getSelectedSlot();
                ItemStack previous = player.getInventory().getStack(selected);
                player.getInventory().setStack(selected, stack);
                player.getInventory().setStack(slot, previous);
                return;
            }
        }
    }

    private long attackDelayMillis() {
        double low = Math.max(1.0, cps.getLow());
        double high = Math.max(low, cps.getHigh());
        double rate = low + ThreadLocalRandom.current().nextDouble(high - low + 1.0);
        return (long) Math.max(50.0, 1000.0 / rate);
    }

    private double effectiveFallDistance(PlayerEntity player) {
        if (player.isOnGround()) {
            trackedFallDistance = 0.0;
        } else if (player.getVelocity().y < 0.0) {
            trackedFallDistance += -player.getVelocity().y;
        }
        return Math.max(player.getFallDistance(), trackedFallDistance);
    }

    public Entity getCurrentTarget() {
        return TargetManager.current();
    }
}
