 













package grim.modules.combat;

import grim.game.BlockHit;
import grim.game.BlockPos;
import grim.game.BlockState;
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
import grim.render.Box;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class StunWeb extends Module {
    
    private final SliderSetting placeDelay = new SliderSetting("Place Delay", 0.0, 0.0, 10.0, 1.0);
    private final ColorSetting outlineColor = new ColorSetting("Outline Color", new Color(151, 71, 255, 255));
    private final GroupSetting slotSwap = new GroupSetting("Slot Swap");
    private final RangeSetting switchDelay = new RangeSetting(this.slotSwap, "Switch Delay", 0.0, 1000.0, 50.0);
    private final ModeSetting swapType = new ModeSetting(this.slotSwap, "Swap Type", "Visible", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.slotSwap, "Switch Back", true);
    private final ModeSetting mode = new ModeSetting(this.slotSwap, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.slotSwap, "Switch Back Delay", 0.0, 1000.0, 10.0);
    private final ModeSetting handToUse = new ModeSetting("Hand To Use", "Main Hand", "Main Hand", "Off Hand");
    private final BoolSetting filled = new BoolSetting("Filled", false);
    private final MultiKeybindSetting targetOptions = new MultiKeybindSetting("Target Options", "Include Invisibles", "Ignore Friends", "Ignore Moving");
    private final ColorSetting fillColor = new ColorSetting("Fill Color", new Color(151, 71, 255, 128));
    private final ModeSetting mode2 = new ModeSetting("Mode", "Blatant", "Blatant", "Legit");
    private final SliderSetting range = new SliderSetting("Range", 4.5, 2.0, 6.0, 0.01);
    private final BoolSetting afterShieldStun = new BoolSetting("After Shield Stun", true);
    private final BoolSetting predictKnockback = new BoolSetting("Predict Knockback", true);
    private final ModeSetting placeOrder = new ModeSetting("Place Order", "Closest", "Closest", "Furthest");
    private final BoolSetting cancelInScreens = new BoolSetting("Cancel In Screens", true);
    private final ModeSetting interactMode = new ModeSetting("Interact Mode", "Walls", "Walls", "Legit", "Air");
    private final BoolSetting showPossiblePlacements = new BoolSetting("Show Possible Placements", false);
    private final GroupSetting rotations = new GroupSetting("Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.rotations, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.rotations, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.rotations, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.rotations, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.rotations, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.rotations, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.rotations, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.rotations, "Movement Correction", "Silent", "None", "Focused", "Silent");
    private final ModeSetting placeHitPoint = new ModeSetting("Place Hit Point", "Closest", "Closest", "Random");

    private final Timer actionTimer = new Timer();
    private final Timer swapTimer = new Timer();
    private final List<BlockPos> preview = new ArrayList<>();
    private int previousSlot = -1;
    private long restoreAt;
    private float lastYaw;

    public StunWeb() {
        super("Stun Web", "Places a web at an enemy's feet right after you hit them", Category.COMBAT);
        registerSettings(placeDelay, outlineColor, slotSwap, switchDelay, swapType, switchBack, mode, switchBackDelay, handToUse, filled, targetOptions, fillColor, mode2, range, afterShieldStun, predictKnockback, placeOrder, cancelInScreens, interactMode, showPossiblePlacements, rotations, rotationMode, horizontalSpeed, resetThreshold, considerInventory, resetAfterTicks, smoothMode, verticalSpeed, movementCorrection, placeHitPoint);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null) {
            lastYaw = self.getYaw();
        }
        actionTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
        preview.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
        preview.clear();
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
        if (restoreAt > 0L && System.currentTimeMillis() >= restoreAt) {
            restoreSlot();
        }
        if (cancelInScreens.get() && client.getCurrentScreen() != null) {
            return;
        }
        if (!actionTimer.hasElapsed(placeDelayMs())) {
            return;
        }
        PlayerEntity target = findTarget(self);
        if (target == null || !wasRecentlyHit(target)) {
            preview.clear();
            return;
        }
        Vec3d predicted = predictPosition(target);
        List<BlockPos> positions = webPositions(self, predicted);
        preview.clear();
        for (BlockPos pos : positions) {
            if (isValidPlacement(self, pos)) {
                preview.add(pos);
            }
        }
        if (preview.isEmpty()) {
            return;
        }
        boolean offHand = handToUse.is("Off Hand") && isWeb(self.getOffHandStack());
        int slot;
        if (offHand) {
            slot = self.getInventory().getSelectedSlot();
        } else {
            if (mode.is("Manual")) {
                slot = isWeb(self.getMainHandStack()) ? self.getInventory().getSelectedSlot() : -1;
            } else {
                slot = findWebSlot(self);
            }
            if (slot < 0 || !selectSlot(self, slot)) {
                return;
            }
        }
        BlockPos hit = preview.get(0);
        rotateTo(self, hit);
        if (placeWeb(self, hit, slot, offHand)) {
            actionTimer.reset();
            if (switchBack.get() || swapType.is("Silent")) {
                restoreAt = System.currentTimeMillis()
                        + (swapType.is("Silent") ? 0L : randomBetween(switchBackDelay));
            }
        }
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled() || !showPossiblePlacements.get()) {
            return;
        }
        Color outline = outlineColor.get();
        Color fill = fillColor.get();
        for (BlockPos pos : preview) {
            Box box = new Box(pos.x(), pos.y(), pos.z(), pos.x() + 1.0, pos.y() + 1.0, pos.z() + 1.0);
            context.drawBox(box, outline, fill, true, filled.get());
        }
    }

    private PlayerEntity findTarget(PlayerEntity self) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return null;
        }
        if (TargetManager.current() instanceof PlayerEntity current && accepts(self, current)) {
            return current;
        }
        PlayerEntity best = null;
        double bestDistance = range.get() * range.get();
        for (PlayerEntity candidate : world.getPlayersInRange(self.getPos(), range.get())) {
            if (!accepts(self, candidate)) {
                continue;
            }
            double distance = candidate.getPos().squaredDistanceTo(self.getPos());
            if (distance <= bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private boolean accepts(PlayerEntity self, PlayerEntity target) {
        if (target == self || !target.isAlive() || target.isBot()) {
            return false;
        }
        if (!targetOptions.isEnabled("Include Invisibles") && target.isInvisible()) {
            return false;
        }
        if (targetOptions.isEnabled("Ignore Friends")
                && (FriendManager.isFriend(target) || TeamManager.isTeammate(target))) {
            return false;
        }
        if (targetOptions.isEnabled("Ignore Moving") && target.getSpeed() > 0.08) {
            return false;
        }
        return target.getPos().distanceTo(self.getPos()) <= range.get();
    }

    private boolean wasRecentlyHit(PlayerEntity target) {
        if (target.getHurtTime() <= 0) {
            return false;
        }
        return !target.isBlocking() || afterShieldStun.get();
    }

    private Vec3d predictPosition(PlayerEntity target) {
        Vec3d predicted = target.getPos();
        if (predictKnockback.get()) {
            Vec3d motion = target.getVelocity();
            double length = motion.horizontalLength();
            double scale = length > 0.6 ? 0.6 / length : 1.0;
            predicted = predicted.add(motion.x * scale * 2.0, 0.0, motion.z * scale * 2.0);
        }
        return predicted;
    }

    private List<BlockPos> webPositions(PlayerEntity self, Vec3d predicted) {
        BlockPos base = new BlockPos((int) Math.floor(predicted.x), (int) Math.floor(predicted.y),
                (int) Math.floor(predicted.z));
        List<BlockPos> positions = new ArrayList<>();
        positions.add(base);
        positions.add(base.up());
        positions.add(base.down());
        positions.add(base.north());
        positions.add(base.south());
        positions.add(base.east());
        positions.add(base.west());
        positions.sort(Comparator.comparingDouble(pos -> pos.distanceTo(self.getPos())));
        if (placeOrder.is("Furthest")) {
            Collections.reverse(positions);
        }
        if (placeHitPoint.is("Random")) {
            Collections.shuffle(positions, ThreadLocalRandom.current());
        }
        return positions;
    }

    private boolean isValidPlacement(PlayerEntity self, BlockPos pos) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return false;
        }
        BlockState state = world.getBlockState(pos);
        if (!state.isReplaceable()) {
            return false;
        }
        Box blockBox = new Box(pos.x(), pos.y(), pos.z(), pos.x() + 1.0, pos.y() + 1.0, pos.z() + 1.0);
        if (blockBox.intersects(self.getBox())) {
            return false;
        }
        if (interactMode.is("Air") && !state.isAir()) {
            return false;
        }
        if (interactMode.is("Legit") || mode2.is("Legit")) {
            return hasLineOfSight(self, pos);
        }
        return true;
    }

    private boolean hasLineOfSight(PlayerEntity self, BlockPos pos) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return true;
        }
        BlockHit hit = world.raycast(self.getEyePos(), pos.center(), 0.2);
        return hit == null || hit.pos() == null || hit.pos().equals(pos);
    }

    private int findWebSlot(PlayerEntity self) {
        if (isWeb(self.getMainHandStack())) {
            return self.getInventory().getSelectedSlot();
        }
        for (int i = 0; i < Math.min(9, self.getInventory().getMain().size()); i++) {
            if (isWeb(self.getInventory().getStack(i))) {
                return i;
            }
        }
        if (!considerInventory.get()) {
            return -1;
        }
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 9; i < main.size(); i++) {
            if (!isWeb(main.get(i))) {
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

    private boolean isWeb(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        String path = stack.getItemId().path().toLowerCase(Locale.ROOT);
        return path.equals("cobweb") || path.endsWith("_web");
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

    private boolean placeWeb(PlayerEntity self, BlockPos pos, int slot, boolean offHand) {
        ItemStack stack = offHand ? self.getOffHandStack() : self.getInventory().getStack(slot);
        if (stack.isEmpty()) {
            return false;
        }
        return InteractionManager.getInstance().useItemOnBlock(pos, stack, offHand ? -1 : slot);
    }

    private void rotateTo(PlayerEntity self, BlockPos pos) {
        float yaw = RotationUtil.yawTo(self.getEyePos(), pos.center());
        float pitch = RotationUtil.pitchTo(self.getEyePos(), pos.center());
        float yawStep = (float) Math.max(1.0, horizontalSpeed.getHigh() * 0.2);
        float pitchStep = (float) Math.max(1.0, verticalSpeed.getHigh() * 0.2);
        float deltaYaw = Math.abs(grim.util.MathUtil.wrapDegrees(yaw - self.getYaw()));
        float nextYaw = deltaYaw > resetThreshold.get() ? yaw : smooth(lastYaw, yaw, yawStep);
        float nextPitch = smooth(self.getPitch(), pitch, pitchStep);
        if (rotationMode.is("Client")) {
            self.setRotation(nextYaw, nextPitch);
        } else {
            MinecraftClient.getInstance().setRotation(nextYaw, nextPitch);
        }
        lastYaw = yaw;
    }

    private float smooth(float current, float target, float step) {
        return switch (smoothMode.get()) {
            case "Smooth" -> current + (target - current) * 0.5f;
            case "Eased" -> current + (target - current) * 0.3f;
            case "Orbit" -> target + (float) Math.sin(System.currentTimeMillis() / 200.0) * 1.5f;
            case "Latch" -> Math.abs(target - current) < step ? target : current;
            case "Learned" -> (current + target) * 0.5f;
            default -> target;
        };
    }

    private void restoreSlot() {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null && previousSlot >= 0) {
            self.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
        restoreAt = 0L;
    }

    private long placeDelayMs() {
        return Math.max(50L, (long) (placeDelay.get() * 100.0));
    }

    private long randomBetween(RangeSetting setting) {
        double low = Math.max(0.0, setting.getLow());
        double high = Math.max(low, setting.getHigh());
        return (long) (low + ThreadLocalRandom.current().nextDouble() * (high - low));
    }
}
