 













package grim.modules.combat;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.FriendManager;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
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
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class AutoTrap extends Module {
    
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
    private final ModeSetting placeMode = new ModeSetting("Place Mode", "Single", "Single", "Multi");
    private final MultiSelectSetting alternativeBlock = new MultiSelectSetting("Alternative Block", "minecraft:oak_planks");
    private final MultiSelectSetting blocks = new MultiSelectSetting("Blocks", "minecraft:obsidian");
    private final MultiKeybindSetting doublePlace = new MultiKeybindSetting("Double Place", "Above", "Below");
    private final ModeSetting trapMode = new ModeSetting("Trap Mode", "Box", "Box", "Head", "Legs");
    private final SliderSetting blocksPerTick = new SliderSetting("Blocks Per Tick", 8.0, 2.0, 12.0, 1.0);
    private final BoolSetting alternativeBlockThroughWalls = new BoolSetting("Alternative Block Through Walls", false);
    private final SliderSetting range = new SliderSetting("Range", 4.5, 2.0, 6.0, 0.01);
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

    public AutoTrap() {
        super("Auto Trap", "Automatically traps nearby enemies", Category.COMBAT);
        registerSettings(placeDelay, outlineColor, slotSwap, switchDelay, swapType, switchBack, mode, switchBackDelay,
                handToUse, filled, targetOptions, fillColor, mode2, placeMode, alternativeBlock, blocks, doublePlace,
                trapMode, blocksPerTick, alternativeBlockThroughWalls, range, placeOrder, cancelInScreens, interactMode,
                showPossiblePlacements, rotations, rotationMode, horizontalSpeed, resetThreshold, considerInventory,
                resetAfterTicks, smoothMode, verticalSpeed, movementCorrection, placeHitPoint);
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
        if (self == null || client.getWorld() == null) {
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
        if (target == null) {
            preview.clear();
            return;
        }
        preview.clear();
        for (BlockPos pos : trapPositions(self, target)) {
            if (isValidPlacement(self, target, pos)) {
                preview.add(pos);
            }
        }
        if (preview.isEmpty()) {
            return;
        }
        int slot = findBlockSlot(self);
        if (slot < 0) {
            return;
        }
        if (!selectSlot(self, slot)) {
            return;
        }
        BlockPos hit = preview.get(0);
        rotateTo(self, hit);
        int limit = placeMode.is("Single") ? 1 : Math.max(2, blocksPerTick.getInt());
        int placed = 0;
        for (BlockPos pos : preview) {
            if (placed >= limit) {
                break;
            }
            if (!isValidPlacement(self, target, pos)) {
                continue;
            }
            if (placeBlock(self, pos, slot)) {
                placed++;
            }
        }
        if (placed > 0) {
            actionTimer.reset();
            if (switchBack.get()) {
                restoreAt = System.currentTimeMillis() + randomBetween(switchBackDelay);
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
                && (FriendManager.isFriend(target) || grim.game.TeamManager.isTeammate(target))) {
            return false;
        }
        if (targetOptions.isEnabled("Ignore Moving") && target.getSpeed() > 0.08) {
            return false;
        }
        return target.getPos().distanceTo(self.getPos()) <= range.get();
    }

    private List<BlockPos> trapPositions(PlayerEntity self, PlayerEntity target) {
        BlockPos base = target.getBlockPos();
        List<BlockPos> positions = new ArrayList<>();
        switch (trapMode.get()) {
            case "Head" -> {
                addSides(positions, base.up());
                positions.add(base.up(2));
            }
            case "Legs" -> addSides(positions, base);
            default -> {
                addSides(positions, base);
                addSides(positions, base.up());
                positions.add(base.up(2));
            }
        }
        if (doublePlace.isEnabled("Above")) {
            positions.add(base.up(trapMode.is("Box") ? 3 : 2));
        }
        if (doublePlace.isEnabled("Below")) {
            positions.add(base.down());
        }
        positions.removeIf(pos -> pos.equals(base) || pos.equals(base.up()));
        positions = new ArrayList<>(new java.util.LinkedHashSet<>(positions));
        positions.sort(Comparator.comparingDouble(pos -> pos.distanceTo(self.getPos())));
        if (placeOrder.is("Furthest")) {
            java.util.Collections.reverse(positions);
        }
        if (placeHitPoint.is("Random")) {
            java.util.Collections.shuffle(positions, java.util.concurrent.ThreadLocalRandom.current());
        }
        return positions;
    }

    private static void addSides(List<BlockPos> positions, BlockPos base) {
        positions.add(base.north());
        positions.add(base.south());
        positions.add(base.east());
        positions.add(base.west());
    }

    private boolean isValidPlacement(PlayerEntity self, PlayerEntity target, BlockPos pos) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return false;
        }
        BlockState state = world.getBlockState(pos);
        if (!state.isReplaceable()) {
            return false;
        }
        Box blockBox = new Box(pos.x(), pos.y(), pos.z(), pos.x() + 1.0, pos.y() + 1.0, pos.z() + 1.0);
        if (blockBox.intersects(target.getBox()) || blockBox.intersects(self.getBox())) {
            return false;
        }
        if (interactMode.is("Air") && !state.isAir()) {
            return false;
        }
        if (interactMode.is("Legit") && !hasLineOfSight(self, pos)) {
            return false;
        }
        return true;
    }

    private boolean hasLineOfSight(PlayerEntity self, BlockPos pos) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return true;
        }
        grim.game.BlockHit hit = world.raycast(self.getEyePos(), pos.center(), 0.2);
        return hit == null || hit.pos() == null || hit.pos().equals(pos);
    }

    private int findBlockSlot(PlayerEntity self) {
        if (handToUse.is("Off Hand") && isTrapItem(self.getOffHandStack())) {
            return self.getInventory().getSelectedSlot();
        }
        ItemStack held = self.getMainHandStack();
        if (isTrapItem(held)) {
            return self.getInventory().getSelectedSlot();
        }
        for (int i = 0; i < Math.min(9, self.getInventory().getMain().size()); i++) {
            if (isTrapItem(self.getInventory().getStack(i))) {
                return i;
            }
        }
        if (!considerInventory.get()) {
            return -1;
        }
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 9; i < main.size(); i++) {
            if (!isTrapItem(main.get(i))) {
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

    private boolean isTrapItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        String path = stack.getItemId().path().toLowerCase(Locale.ROOT);
        for (String selected : blocks.getSelected()) {
            if (normalize(selected).equals(path)) {
                return true;
            }
        }
        for (String selected : alternativeBlock.getSelected()) {
            if (normalize(selected).equals(path)) {
                return true;
            }
        }
        return false;
    }

    private boolean selectSlot(PlayerEntity self, int slot) {
        if (self.getInventory().getSelectedSlot() == slot) {
            return true;
        }
        if (!swapTimer.hasElapsed(randomBetween(switchDelay))) {
            return false;
        }
        if (previousSlot < 0) {
            previousSlot = self.getInventory().getSelectedSlot();
        }
        self.getInventory().setSelectedSlot(slot);
        swapTimer.reset();
        return true;
    }

    private boolean placeBlock(PlayerEntity self, BlockPos pos, int slot) {
        if (!alternativeBlockThroughWalls.get() && isAlternativeHeld(self, slot)
                && interactMode.is("Walls") && !hasLineOfSight(self, pos)) {
            return false;
        }
        if (handToUse.is("Off Hand")) {
            return InteractionManager.getInstance().useItemOnBlock(pos, self.getOffHandStack(), -1);
        }
        return InteractionManager.getInstance().placeBlock(pos, slot);
    }

    private boolean isAlternativeHeld(PlayerEntity self, int slot) {
        ItemStack stack = self.getInventory().getStack(slot);
        if (stack.isEmpty()) {
            return false;
        }
        String path = stack.getItemId().path();
        for (String selected : alternativeBlock.getSelected()) {
            if (normalize(selected).equals(path)) {
                return true;
            }
        }
        return false;
    }

    private void rotateTo(PlayerEntity self, BlockPos pos) {
        float yaw = RotationUtil.yawTo(self.getEyePos(), pos.center());
        float pitch = RotationUtil.pitchTo(self.getEyePos(), pos.center());
        if (rotationMode.is("Client")) {
            self.setRotation(yaw, pitch);
        } else {
            MinecraftClient.getInstance().setRotation(yaw, pitch);
        }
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
        return (long) (low + Math.random() * (high - low));
    }

    private static String normalize(String value) {
        String normalized = value.toLowerCase(Locale.ROOT);
        int colon = normalized.indexOf(':');
        return colon >= 0 ? normalized.substring(colon + 1) : normalized;
    }
}
