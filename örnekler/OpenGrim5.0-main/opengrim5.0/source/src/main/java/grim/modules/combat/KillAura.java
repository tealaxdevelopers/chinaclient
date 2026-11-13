 














package grim.modules.combat;

import grim.game.BlockHit;
import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.LivingEntity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.ColorUtil;
import grim.util.MathUtil;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.awt.Color;
import java.util.List;
import java.util.Locale;

public final class KillAura extends Module {
    
    private final ModeSetting sprintMode = new ModeSetting("Sprint Mode", "Legit", "None", "Legit", "Force Disable");
    private final ModeSetting aimMode = new ModeSetting("Aim Mode", "Normal", "Normal", "Snap");
    private final ModeSetting aimPoint = new ModeSetting("Aim Point", "Best Vector", "Best Vector", "Nearest Vector", "Feet");
    private final ModeSetting targetPriority = new ModeSetting("Target Priority", "Distance", "Distance", "Health", "FOV", "Hurt Tick", "None");
    private final SliderSetting searchDistance = new SliderSetting("Search Distance", 6.0, 2.5, 50.0, 0.1);
    private final SliderSetting attackDistance = new SliderSetting("Attack Distance", 3.0, 2.5, 5.0, 0.01);
    private final RangeSetting cooldown = new RangeSetting("Cooldown", 0.0, 1.0, 0.01);
    private final RangeSetting timer = new RangeSetting("Timer", 0.0, 1000.0, 1.0);
    private final GroupSetting limitFOV = new GroupSetting("Limit FOV");
    private final SliderSetting pitchLimit = new SliderSetting(this.limitFOV, "Pitch Limit", 45.0, 10.0, 180.0, 1.0);
    private final SliderSetting fov = new SliderSetting(this.limitFOV, "FOV", 90.0, 10.0, 180.0, 1.0);
    private final ModeSetting limitMode = new ModeSetting(this.limitFOV, "Limit Mode", "Single", "Single", "Split");
    private final SliderSetting yawLimit = new SliderSetting(this.limitFOV, "Yaw Limit", 90.0, 10.0, 180.0, 1.0);
    private final ColorSetting drawFOVColor = new ColorSetting(this.limitFOV, "Draw FOV Color", new Color(151, 71, 255, 255));
    private final BoolSetting drawFOV = new BoolSetting(this.limitFOV, "Draw FOV", false);
    private final MultiSelectSetting targets = new MultiSelectSetting("Targets", "minecraft:player");
    private final GroupSetting cancelOnUse = new GroupSetting("Cancel On Use");
    private final MultiSelectSetting items = new MultiSelectSetting(this.cancelOnUse, "Items");
    private final ModeSetting mode = new ModeSetting(this.cancelOnUse, "Mode", "All Items", "All Items", "Allow Shielding", "Specific Items");
    private final ModeSetting hitDelayMode = new ModeSetting("Hit Delay Mode", "Item Cooldown", "Item Cooldown", "Timer");
    private final BoolSetting cancelInScreens = new BoolSetting("Cancel In Screens", true);
    private final MultiKeybindSetting targetOptions = new MultiKeybindSetting("Target Options", "Ignore Walls", "Ignore Friends", "Ignore Naked", "Ignore In Damage Tick", "Ignore When Shielding");
    private final ModeSetting criticalMode = new ModeSetting("Critical Mode", "Prioritize Crits", "None", "Prioritize Crits", "Only Crits");
    private final MultiKeybindSetting attackOptions = new MultiKeybindSetting("Attack Options", "Break Shield", "Un Press Shield", "Simulate Mouse");
    private final GroupSetting itemsToUse = new GroupSetting("Items To Use");
    private final MultiSelectIntSetting slots = new MultiSelectIntSetting(this.itemsToUse, "Slots");
    private final MultiSelectSetting itemsToUseItems = new MultiSelectSetting(this.itemsToUse, "Items");
    private final ModeSetting itemsToUseMode = new ModeSetting(this.itemsToUse, "Mode", "All", "All", "Weapons", "Specified Slots", "Specified Items");
    private final ModeSetting targetMode = new ModeSetting("Target Mode", "Locked", "Switch", "Locked");
    private final GroupSetting rotations = new GroupSetting("Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.rotations, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.rotations, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.rotations, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.rotations, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.rotations, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.rotations, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.rotations, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.rotations, "Movement Correction", "Silent", "None", "Focused", "Silent");

    
    private final Timer attackTimer = new Timer();
    private Entity target;
    private int idleTicks;
    private float silentYaw;
    private float silentPitch;
    private float storedYaw;
    private float storedPitch;
    private boolean rotationStored;

    public KillAura() {
        super("Kill Aura", "Automatically attacks nearby entities", Category.COMBAT);
        registerSettings(sprintMode, aimMode, aimPoint, targetPriority, searchDistance, attackDistance, cooldown, timer, limitFOV, pitchLimit, fov, limitMode, yawLimit, drawFOVColor, drawFOV, targets, cancelOnUse, items, mode, hitDelayMode, cancelInScreens, targetOptions, criticalMode, attackOptions, itemsToUse, slots, itemsToUseItems, itemsToUseMode, targetMode, rotations, rotationMode, horizontalSpeed, resetThreshold, considerInventory, resetAfterTicks, smoothMode, verticalSpeed, movementCorrection);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        attackTimer.reset();
        clearTarget();
        idleTicks = 0;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        clearTarget();
        restoreRotation();
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null) {
            self.setSprinting(false);
        }
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        clearTarget();
        restoreRotation();
    }

    @Override
    public void onEntityDeath(LivingEntity entity) {
        if (entity == target) {
            clearTarget();
            restoreRotation();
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
        if (cancelInScreens.get() && client.getCurrentScreen() != null) {
            return;
        }
        if (shouldCancelOnUse(self)) {
            return;
        }
        Entity current = selectTarget(client, self);
        if (current == null) {
            idleTicks++;
            if (idleTicks > resetAfterTicks.getInt()) {
                clearTarget();
                restoreRotation();
            }
            return;
        }
        idleTicks = 0;
        target = current;
        TargetManager.setCurrent(current);
        applySprint(self, current);
        double distance = self.getPos().distanceTo(current.getPos());
        if (distance > attackDistance.get()) {
            faceTarget(self, current);
            return;
        }
        faceTarget(self, current);
        if (!canAttack(client, self, current)) {
            return;
        }
        attack(client, self, current);
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled() || !drawFOV.get()) {
            return;
        }
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null) {
            return;
        }
        Color color = drawFOVColor.get();
        float reach = searchDistance.getFloat();
        float yawLimitValue = limitMode.is("Split") ? yawLimit.getFloat() : fov.getFloat();
        Vec3d eye = self.getEyePos();
        for (int sign = -1; sign <= 1; sign += 2) {
            Vec3d direction = RotationUtil.lookVector(self.getYaw() + sign * yawLimitValue, 0.0f);
            context.drawLine(eye, eye.add(direction.multiply(reach)), color, 1.5f);
        }
        context.drawCircle(new Vec3d(self.getPos().x, self.getPos().y + 0.05, self.getPos().z),
                reach, ColorUtil.withAlpha(color, 80), 1.0f);
    }

    private Entity selectTarget(MinecraftClient client, PlayerEntity self) {
        if (targetMode.is("Locked") && target != null && isValidTarget(client, self, target, false)) {
            return target;
        }
        if (!targets.isEnabled("minecraft:player")) {
            return null;
        }
        World world = client.getWorld();
        List<PlayerEntity> candidates = world.getPlayersInRange(self.getPos(), searchDistance.get());
        PlayerEntity best = null;
        double bestScore = Double.MAX_VALUE;
        int examined = 0;
        for (PlayerEntity candidate : candidates) {
            if (++examined > 256) {
                break;
            }
            if (candidate == self || !isValidTarget(client, self, candidate, true)) {
                continue;
            }
            double score = scoreTarget(self, candidate);
            if (best == null || score < bestScore) {
                best = candidate;
                bestScore = score;
            }
        }
        return best;
    }

    private boolean isValidTarget(MinecraftClient client, PlayerEntity self, Entity candidate, boolean checkFov) {
        if (candidate == null || candidate == self || !candidate.isAlive() || !candidate.isPlayer()) {
            return false;
        }
        double distance = self.getPos().distanceTo(candidate.getPos());
        if (distance > searchDistance.get() || distance < 0.1) {
            return false;
        }
        PlayerEntity player = (PlayerEntity) candidate;
        if (FriendManager.isFriend(player) || TeamManager.isTeammate(player)) {
            return false;
        }
        if (targetOptions.isEnabled("Ignore Naked") && isNaked(player)) {
            return false;
        }
        if (targetOptions.isEnabled("Ignore In Damage Tick") && player.getHurtTime() > 0) {
            return false;
        }
        if (targetOptions.isEnabled("Ignore When Shielding") && player.isShielded()) {
            return false;
        }
        if (targetOptions.isEnabled("Ignore Walls") && !hasLineOfSight(client.getWorld(), self, candidate)) {
            return false;
        }
        return !checkFov || isInsideFov(self, candidate);
    }

    private boolean isNaked(PlayerEntity player) {
        if (player.getMainHandStack().isSword() || player.getMainHandStack().isAxe()
                || player.getOffHandStack().isShield()) {
            return false;
        }
        for (ItemStack armor : player.getArmorItems()) {
            if (!armor.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private double scoreTarget(PlayerEntity self, PlayerEntity candidate) {
        return switch (targetPriority.get()) {
            case "Health" -> candidate.getHealth() + candidate.getAbsorption();
            case "FOV" -> Math.abs(MathUtil.wrapDegrees(RotationUtil.yawTo(self.getEyePos(), aimPoint(self, candidate)) - self.getYaw()))
                    + Math.abs(RotationUtil.pitchTo(self.getEyePos(), aimPoint(self, candidate)) - self.getPitch());
            case "Hurt Tick" -> -candidate.getHurtTime();
            case "None" -> 0.0;
            default -> self.getPos().squaredDistanceTo(candidate.getPos());
        };
    }

    private boolean isInsideFov(PlayerEntity self, Entity candidate) {
        Vec3d aim = aimPoint(self, candidate);
        float yawDelta = Math.abs(MathUtil.wrapDegrees(RotationUtil.yawTo(self.getEyePos(), aim) - self.getYaw()));
        float pitchDelta = Math.abs(RotationUtil.pitchTo(self.getEyePos(), aim) - self.getPitch());
        float yawLimitValue = limitMode.is("Split") ? yawLimit.getFloat() : fov.getFloat();
        float pitchLimitValue = limitMode.is("Split") ? pitchLimit.getFloat() : fov.getFloat();
        return yawDelta <= yawLimitValue && pitchDelta <= pitchLimitValue;
    }

    private boolean hasLineOfSight(World world, PlayerEntity self, Entity candidate) {
        Vec3d start = self.getEyePos();
        Vec3d end = candidate.getEyePos();
        BlockHit hit = world.raycast(start, end, 0.2);
        return hit.isEmpty() || hit.hitPos().distanceTo(start) >= start.distanceTo(end) - 0.35;
    }

    private Vec3d aimPoint(PlayerEntity self, Entity candidate) {
        double height = Math.max(1.6, candidate.getBox().sizeY());
        double halfWidth = Math.max(0.3, candidate.getBox().sizeX() * 0.5);
        Vec3d base = candidate.getPos();
        return switch (aimPoint.get()) {
            case "Feet" -> base.add(0.0, 0.1, 0.0);
            case "Nearest Vector" -> {
                Vec3d eye = self.getEyePos();
                double x = MathUtil.clamp(eye.x, base.x - halfWidth, base.x + halfWidth);
                double y = MathUtil.clamp(eye.y, base.y, base.y + height);
                double z = MathUtil.clamp(eye.z, base.z - halfWidth, base.z + halfWidth);
                yield new Vec3d(x, y, z);
            }
            default -> base.add(0.0, height * 0.72, 0.0);
        };
    }

    private void faceTarget(PlayerEntity self, Entity candidate) {
        Vec3d aim = aimPoint(self, candidate);
        silentYaw = RotationUtil.yawTo(self.getEyePos(), aim);
        silentPitch = RotationUtil.pitchTo(self.getEyePos(), aim);
        if (!rotationMode.is("Client")) {
            return;
        }
        if (movementCorrection.is("None") && self.getSpeed() > 0.1) {
            return;
        }
        if (!rotationStored) {
            storedYaw = self.getYaw();
            storedPitch = self.getPitch();
            rotationStored = true;
        }
        if (aimMode.is("Snap")) {
            self.setRotation(silentYaw, silentPitch);
            return;
        }
        float yawStep = stepAngle(self.getYaw(), silentYaw, horizontalSpeed.getHighFloat(), smoothMode.get());
        float pitchStep = stepAngle(self.getPitch(), silentPitch, verticalSpeed.getHighFloat(), smoothMode.get());
        self.setRotation(yawStep, pitchStep);
    }

    private float stepAngle(float from, float to, float speed, String smoothing) {
        float delta = MathUtil.wrapDegrees(to - from);
        if (Math.abs(delta) <= resetThreshold.getFloat()) {
            return to;
        }
        double ratio;
        double normalized = Math.min(1.0, speed / 180.0);
        switch (smoothing) {
            case "Smooth" -> ratio = Math.max(0.05, normalized * 0.55);
            case "Eased" -> ratio = Math.max(0.05, Math.pow(Math.abs(delta) / 180.0, 0.7));
            case "Orbit" -> ratio = Math.max(0.05, normalized * 0.85);
            case "Latch" -> ratio = Math.abs(delta) > 20.0 ? Math.max(0.05, normalized * 0.6) : 1.0;
            case "Learned" -> ratio = Math.max(0.05, Math.min(1.0, Math.abs(delta) / 90.0 * 0.65));
            default -> ratio = Math.max(0.05, normalized * 0.7);
        }
        float step = (float) (delta * Math.min(1.0, ratio));
        return from + step;
    }

    private boolean canAttack(MinecraftClient client, PlayerEntity self, Entity candidate) {
        if (!attackTimer.hasElapsed(effectiveTimerMillis())) {
            return false;
        }
        if (hitDelayMode.is("Item Cooldown") && client.getAttackCooldown() + 1.0e-4 < effectiveCooldown()) {
            return false;
        }
        if (!isHoldingAllowedItem(self)) {
            if (!considerInventory.get() || !selectAllowedHotbarItem(self)) {
                return false;
            }
        }
        if (criticalMode.is("Only Crits") && !canCrit(self)) {
            return false;
        }
        if (criticalMode.is("Prioritize Crits") && !canCrit(self) && client.getAttackCooldown() < 0.99) {
            return false;
        }
        return !(candidate instanceof PlayerEntity player) || player.isAlive();
    }

    private boolean canCrit(PlayerEntity self) {
        return !self.isOnGround() && self.getVelocity().y < 0.0 && !self.isInWater() && !self.isInLava();
    }

    private void attack(MinecraftClient client, PlayerEntity self, Entity candidate) {
        float savedYaw = self.getYaw();
        float savedPitch = self.getPitch();
        if (rotationMode.is("Silent") || aimMode.is("Snap")) {
            client.setRotation(silentYaw, silentPitch);
        }
        if (sprintMode.is("Legit") || sprintMode.is("Force Disable")) {
            self.setSprinting(false);
        }
        if (attackOptions.isEnabled("Un Press Shield") && self.isUsingItem()) {
            self.setUsingItem(false);
        }
        int restoreSlot = -1;
        if (attackOptions.isEnabled("Break Shield") && candidate instanceof PlayerEntity player && player.isShielded()) {
            int axeSlot = findAxeSlot(self);
            if (axeSlot >= 0) {
                restoreSlot = self.getInventory().getSelectedSlot();
                self.getInventory().setSelectedSlot(axeSlot);
            }
        }
        InteractionManager.getInstance().attack(candidate);
        if (attackOptions.isEnabled("Simulate Mouse")) {
            InteractionManager.getInstance().swingHand(true);
        }
        if (restoreSlot >= 0) {
            self.getInventory().setSelectedSlot(restoreSlot);
        }
        if (rotationMode.is("Silent") || aimMode.is("Snap")) {
            client.setRotation(savedYaw, savedPitch);
        }
        attackTimer.reset();
    }

    private void applySprint(PlayerEntity self, Entity candidate) {
        double distance = self.getPos().distanceTo(candidate.getPos());
        switch (sprintMode.get()) {
            case "None", "Force Disable" -> self.setSprinting(false);
            case "Legit" -> self.setSprinting(distance > attackDistance.get() + 0.25 && self.isOnGround());
            default -> {
            }
        }
    }

    private boolean isHoldingAllowedItem(PlayerEntity self) {
        return isAllowedItem(self.getMainHandStack());
    }

    private boolean isAllowedItem(ItemStack held) {
        if (held.isEmpty()) {
            return false;
        }
        return switch (itemsToUseMode.get()) {
            case "Weapons" -> held.isSword() || held.isAxe() || held.isMace()
                    || held.isSpear() || held.isTrident();
            case "Specified Items" -> matchesSelection(held, itemsToUseItems);
            case "Specified Slots" -> true;
            default -> true;
        };
    }

    private boolean selectAllowedHotbarItem(PlayerEntity self) {
        for (int i = 0; i < 9; i++) {
            if (isAllowedItem(self.getInventory().getStack(i))) {
                self.getInventory().setSelectedSlot(i);
                return true;
            }
        }
        return false;
    }

    private boolean matchesSelection(ItemStack stack, MultiSelectSetting setting) {
        String id = stack.getItemId().toString().toLowerCase(Locale.ROOT);
        String path = stack.getItemId().path().toLowerCase(Locale.ROOT);
        for (String selected : setting.getSelected()) {
            String value = selected.toLowerCase(Locale.ROOT);
            if (value.equals(id) || value.equals(path) || value.endsWith(":" + path)) {
                return true;
            }
        }
        return false;
    }

    private int findAxeSlot(PlayerEntity self) {
        for (int i = 0; i < 9; i++) {
            if (self.getInventory().getStack(i).isAxe()) {
                return i;
            }
        }
        return -1;
    }

    private boolean shouldCancelOnUse(PlayerEntity self) {
        if (!self.isUsingItem()) {
            return false;
        }
        if (mode.is("Allow Shielding") && self.isShielded()) {
            return false;
        }
        if (mode.is("Specific Items")) {
            return matchesSelection(self.getMainHandStack(), items);
        }
        return true;
    }

    private double effectiveCooldown() {
        double low = cooldown.getLow();
        double high = cooldown.getHigh();
        if (low <= 0.001 && high >= 0.999) {
            return 0.9;
        }
        return MathUtil.clamp((low + high) * 0.5, 0.0, 1.0);
    }

    private long effectiveTimerMillis() {
        double low = timer.getLow();
        double high = timer.getHigh();
        if (low <= 0.001 && high >= 999.0) {
            return 600L;
        }
        return Math.max(0L, Math.round((low + high) * 0.5));
    }

    private void clearTarget() {
        if (target != null) {
            target = null;
            TargetManager.setCurrent(null);
        }
    }

    private void restoreRotation() {
        if (!rotationStored) {
            return;
        }
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null) {
            self.setRotation(storedYaw, storedPitch);
        }
        rotationStored = false;
    }
}
