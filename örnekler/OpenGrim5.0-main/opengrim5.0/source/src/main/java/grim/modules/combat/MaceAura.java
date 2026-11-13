 














package grim.modules.combat;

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

public final class MaceAura extends Module {
    
    private final MultiSelectSetting targets = new MultiSelectSetting("Targets", "minecraft:player");
    private final BoolSetting changeArmor = new BoolSetting("Change Armor", false);
    private final GroupSetting rotations = new GroupSetting("Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.rotations, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.rotations, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.rotations, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.rotations, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.rotations, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.rotations, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.rotations, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.rotations, "Movement Correction", "Silent", "None", "Focused", "Silent");
    private final ModeSetting aimPoint = new ModeSetting("Aim Point", "Best Vector", "Best Vector", "Nearest Vector", "Feet");
    private final MultiKeybindSetting targetOptions = new MultiKeybindSetting("Target Options", "Ignore Friends", "Ignore Naked", "Ignore In Damage Tick");
    private final SliderSetting hitDistance = new SliderSetting("Hit Distance", 3.0, 2.5, 5.0, 0.01);
    private final SliderSetting minFallDistance = new SliderSetting("Min Fall Distance", 4.0, 1.5, 12.0, 0.1);
    private final GroupSetting limitFOV = new GroupSetting("Limit FOV");
    private final SliderSetting pitchLimit = new SliderSetting(this.limitFOV, "Pitch Limit", 45.0, 10.0, 180.0, 1.0);
    private final SliderSetting fov = new SliderSetting(this.limitFOV, "FOV", 90.0, 10.0, 180.0, 1.0);
    private final ModeSetting limitMode = new ModeSetting(this.limitFOV, "Limit Mode", "Single", "Single", "Split");
    private final SliderSetting yawLimit = new SliderSetting(this.limitFOV, "Yaw Limit", 90.0, 10.0, 180.0, 1.0);
    private final ColorSetting drawFOVColor = new ColorSetting(this.limitFOV, "Draw FOV Color", new Color(151, 71, 255, 255));
    private final BoolSetting drawFOV = new BoolSetting(this.limitFOV, "Draw FOV", false);
    private final GroupSetting cancelOnUse = new GroupSetting("Cancel On Use");
    private final MultiSelectSetting items = new MultiSelectSetting(this.cancelOnUse, "Items");
    private final ModeSetting mode = new ModeSetting(this.cancelOnUse, "Mode", "All Items", "All Items", "Allow Shielding", "Specific Items");
    private final ModeSetting targetPriority = new ModeSetting("Target Priority", "Distance", "Distance", "Health", "FOV", "Hurt Tick", "None");

    
    private final Timer attackTimer = new Timer();
    private final Timer armorTimer = new Timer();
    private int idleTicks;
    private float silentYaw;
    private float silentPitch;
    private float storedYaw;
    private float storedPitch;
    private boolean rotationStored;

    public MaceAura() {
        super("Mace Aura", "Automatically attacks nearby targets with a mace", Category.COMBAT);
        registerSettings(targets, changeArmor, rotations, rotationMode, horizontalSpeed, resetThreshold, considerInventory, resetAfterTicks, smoothMode, verticalSpeed, movementCorrection, aimPoint, targetOptions, hitDistance, minFallDistance, limitFOV, pitchLimit, fov, limitMode, yawLimit, drawFOVColor, drawFOV, cancelOnUse, items, mode, targetPriority);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        attackTimer.reset();
        armorTimer.reset();
        idleTicks = 0;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        TargetManager.setCurrent(null);
        restoreRotation();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        TargetManager.setCurrent(null);
        restoreRotation();
    }

    @Override
    public void onEntityDeath(LivingEntity entity) {
        if (entity == TargetManager.current()) {
            TargetManager.setCurrent(null);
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
        if (self == null || world == null || client.getCurrentScreen() != null) {
            return;
        }
        if (shouldCancelOnUse(self)) {
            return;
        }
        Entity current = selectTarget(world, self);
        if (current == null) {
            idleTicks++;
            if (idleTicks > resetAfterTicks.getInt()) {
                TargetManager.setCurrent(null);
                restoreRotation();
            }
            return;
        }
        idleTicks = 0;
        TargetManager.setCurrent(current);
        faceTarget(self, current);
        if (changeArmor.get() && armorTimer.hasElapsed(500L)) {
            equipBestArmor(self);
            armorTimer.reset();
        }
        if (!canSmash(self) || self.getPos().distanceTo(current.getPos()) > hitDistance.get()) {
            return;
        }
        if (!attackTimer.hasElapsed(400L) || client.getAttackCooldown() < 0.85) {
            return;
        }
        if (!ensureMace(self)) {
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
        float reach = hitDistance.getFloat() + 2.0f;
        float yawLimitValue = limitMode.is("Split") ? yawLimit.getFloat() : fov.getFloat();
        Vec3d eye = self.getEyePos();
        for (int sign = -1; sign <= 1; sign += 2) {
            Vec3d direction = RotationUtil.lookVector(self.getYaw() + sign * yawLimitValue, 0.0f);
            context.drawLine(eye, eye.add(direction.multiply(reach)), color, 1.5f);
        }
        context.drawCircle(new Vec3d(self.getPos().x, self.getPos().y + 0.05, self.getPos().z),
                reach, ColorUtil.withAlpha(color, 80), 1.0f);
    }

    private Entity selectTarget(World world, PlayerEntity self) {
        if (!targets.isEnabled("minecraft:player")) {
            return null;
        }
        List<PlayerEntity> candidates = world.getPlayersInRange(self.getPos(), hitDistance.get() + 3.0);
        PlayerEntity best = null;
        double bestScore = Double.MAX_VALUE;
        int examined = 0;
        for (PlayerEntity candidate : candidates) {
            if (++examined > 128) {
                break;
            }
            if (candidate == self || !isValidTarget(self, candidate)) {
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

    private boolean isValidTarget(PlayerEntity self, PlayerEntity candidate) {
        if (!candidate.isAlive() || self.getPos().distanceTo(candidate.getPos()) < 0.1) {
            return false;
        }
        if (FriendManager.isFriend(candidate) || TeamManager.isTeammate(candidate)) {
            return false;
        }
        if (targetOptions.isEnabled("Ignore Naked")) {
            boolean naked = candidate.getMainHandStack().isEmpty() && candidate.getOffHandStack().isEmpty();
            for (ItemStack armor : candidate.getArmorItems()) {
                naked &= armor.isEmpty();
            }
            if (naked) {
                return false;
            }
        }
        if (targetOptions.isEnabled("Ignore In Damage Tick") && candidate.getHurtTime() > 0) {
            return false;
        }
        return isInsideFov(self, candidate);
    }

    private double scoreTarget(PlayerEntity self, PlayerEntity candidate) {
        Vec3d aim = aimPoint(self, candidate);
        return switch (targetPriority.get()) {
            case "Health" -> candidate.getHealth() + candidate.getAbsorption();
            case "FOV" -> Math.abs(MathUtil.wrapDegrees(RotationUtil.yawTo(self.getEyePos(), aim) - self.getYaw()))
                    + Math.abs(RotationUtil.pitchTo(self.getEyePos(), aim) - self.getPitch());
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
        self.setRotation(approach(self.getYaw(), silentYaw, horizontalSpeed.getHighFloat()),
                approach(self.getPitch(), silentPitch, verticalSpeed.getHighFloat()));
    }

    private float approach(float from, float to, float speed) {
        float delta = MathUtil.wrapDegrees(to - from);
        if (Math.abs(delta) <= resetThreshold.getFloat()) {
            return to;
        }
        double normalized = Math.max(0.05, Math.min(1.0, speed / 180.0));
        double ratio = switch (smoothMode.get()) {
            case "Smooth" -> normalized * 0.55;
            case "Eased" -> Math.pow(Math.abs(delta) / 180.0, 0.7);
            case "Orbit" -> normalized * 0.85;
            case "Latch" -> Math.abs(delta) > 20.0 ? normalized * 0.6 : 1.0;
            case "Learned" -> Math.min(1.0, Math.abs(delta) / 90.0 * 0.65);
            default -> normalized * 0.7;
        };
        return from + (float) (delta * Math.min(1.0, ratio));
    }

    private boolean canSmash(PlayerEntity self) {
        return !self.isOnGround() && self.getVelocity().y < 0.0
                && self.getFallDistance() >= minFallDistance.get();
    }

    private boolean ensureMace(PlayerEntity self) {
        int selected = self.getInventory().getSelectedSlot();
        if (self.getInventory().getStack(selected).isMace()) {
            return true;
        }
        for (int i = 0; i < 9; i++) {
            if (self.getInventory().getStack(i).isMace()) {
                self.getInventory().setSelectedSlot(i);
                return true;
            }
        }
        if (!considerInventory.get()) {
            return false;
        }
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 9; i < main.size() && i < 36; i++) {
            if (main.get(i).isMace()) {
                ItemStack mace = main.get(i);
                ItemStack previous = main.get(selected);
                self.getInventory().setStack(selected, mace);
                self.getInventory().setStack(i, previous.isEmpty() ? ItemStack.EMPTY : previous);
                return true;
            }
        }
        return false;
    }

    private void attack(MinecraftClient client, PlayerEntity self, Entity candidate) {
        float savedYaw = self.getYaw();
        float savedPitch = self.getPitch();
        if (rotationMode.is("Silent")) {
            client.setRotation(silentYaw, silentPitch);
        }
        InteractionManager.getInstance().attack(candidate);
        if (rotationMode.is("Silent")) {
            client.setRotation(savedYaw, savedPitch);
        }
        self.setFallDistance(0.0);
        attackTimer.reset();
    }

    private void equipBestArmor(PlayerEntity self) {
        ItemStack[] armor = self.getArmorItems();
        List<ItemStack> main = self.getInventory().getMain();
        int limit = Math.min(main.size(), 36);
        for (int slot = 0; slot < limit; slot++) {
            ItemStack candidate = main.get(slot);
            if (candidate.isEmpty() || !candidate.isArmor() || candidate.isElytra()) {
                continue;
            }
            int armorSlot = armorSlot(candidate);
            if (armorSlot < 0) {
                continue;
            }
            if (armorScore(candidate) <= armorScore(armor[armorSlot])) {
                continue;
            }
            ItemStack previous = armor[armorSlot];
            armor[armorSlot] = candidate;
            main.set(slot, previous.isEmpty() ? ItemStack.EMPTY : previous);
            return;
        }
    }

    private int armorSlot(ItemStack stack) {
        String path = stack.getItemId().path().toLowerCase(Locale.ROOT);
        if (path.endsWith("_boots")) {
            return 0;
        }
        if (path.endsWith("_leggings")) {
            return 1;
        }
        if (path.endsWith("_chestplate")) {
            return 2;
        }
        if (path.endsWith("_helmet") || path.equals("turtle_helmet")) {
            return 3;
        }
        return -1;
    }

    private int armorScore(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        String path = stack.getItemId().path().toLowerCase(Locale.ROOT);
        if (path.startsWith("netherite")) {
            return 6;
        }
        if (path.startsWith("diamond")) {
            return 5;
        }
        if (path.startsWith("iron")) {
            return 4;
        }
        if (path.startsWith("chainmail") || path.startsWith("turtle")) {
            return 3;
        }
        if (path.startsWith("golden")) {
            return 2;
        }
        return 1;
    }

    private boolean shouldCancelOnUse(PlayerEntity self) {
        if (!self.isUsingItem()) {
            return false;
        }
        if (mode.is("Allow Shielding") && self.isShielded()) {
            return false;
        }
        if (mode.is("Specific Items")) {
            String id = self.getMainHandStack().getItemId().toString().toLowerCase(Locale.ROOT);
            String path = self.getMainHandStack().getItemId().path().toLowerCase(Locale.ROOT);
            for (String selected : items.getSelected()) {
                String value = selected.toLowerCase(Locale.ROOT);
                if (value.equals(id) || value.equals(path) || value.endsWith(":" + path)) {
                    return true;
                }
            }
            return false;
        }
        return true;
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
