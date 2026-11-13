 













package grim.modules.combat;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.Blocks;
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
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.MathUtil;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class AnchorMacro extends Module {
    
    private final MultiKeybindSetting onlyFor = new MultiKeybindSetting("Only For", "Own", "Friends");
    private final SliderSetting detonateItem = new SliderSetting("Detonate Item", 1.0, 1.0, 9.0, 1.0);
    private final ModeSetting mode = new ModeSetting("Mode", "Press", "Press", "Hold");
    private final RangeSetting chargeDelay = new RangeSetting("Charge Delay", 0.0, 10.0, 1.0);
    private final GroupSetting cancelOnUse = new GroupSetting("Cancel On Use");
    private final MultiSelectSetting items = new MultiSelectSetting(this.cancelOnUse, "Items");
    private final ModeSetting cancelOnUseMode = new ModeSetting(this.cancelOnUse, "Mode", "All Items", "All Items", "Allow Shielding", "Specific Items");
    private final BoolSetting chargeAnchors = new BoolSetting("Charge Anchors", true);
    private final GroupSetting safeAnchor = new GroupSetting("Safe Anchor");
    private final BoolSetting onHold = new BoolSetting(this.safeAnchor, "On Hold", false);
    private final KeybindSetting holdKey = new KeybindSetting(this.safeAnchor, "Hold Key", "Unbound");
    private final MultiSelectSetting safeAnchorBlocks = new MultiSelectSetting(this.safeAnchor, "Safe Anchor Blocks", "minecraft:obsidian", "minecraft:glowstone");
    private final ModeSetting when = new ModeSetting(this.safeAnchor, "When", "Before Charge", "Before Charge", "After Charge");
    private final BoolSetting diagonal = new BoolSetting(this.safeAnchor, "Diagonal", true);
    private final ModeSetting activation = new ModeSetting(this.safeAnchor, "Activation", "Always", "Always", "Below Health");
    private final SliderSetting health = new SliderSetting(this.safeAnchor, "Health", 60.0, 1.0, 100.0, 0.1);
    private final BoolSetting rotateBack = new BoolSetting(this.safeAnchor, "Rotate Back", true);
    private final GroupSetting rotations = new GroupSetting(this.safeAnchor, "Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.safeAnchor, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.safeAnchor, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.safeAnchor, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.safeAnchor, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.safeAnchor, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.safeAnchor, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.safeAnchor, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.safeAnchor, "Movement Correction", "Silent", "None", "Focused", "Silent");
    private final RangeSetting anchorDelay = new RangeSetting("Anchor Delay", 0.0, 10.0, 1.0);
    private final RangeSetting switchDelay = new RangeSetting("Switch Delay", 0.0, 10.0, 1.0);
    private final RangeSetting detonateDelay = new RangeSetting("Detonate Delay", 0.0, 10.0, 1.0);
    private final BoolSetting detonateAnchors = new BoolSetting("Detonate Anchors", true);

    private final Timer actionTimer = new Timer();
    private final Timer phaseTimer = new Timer();
    private final Timer switchTimer = new Timer();
    private final Timer scanTimer = new Timer();
    private BlockPos anchorPos;
    private BlockPos lastAnchor;
    private int phase;
    private float savedYaw;
    private float savedPitch;
    private boolean rotated;
    private int previousSlot = -1;

    public AnchorMacro() {
        super("Anchor Macro", "Automatically charges and explodes anchors", Category.COMBAT);
        registerSettings(onlyFor, detonateItem, mode, chargeDelay, cancelOnUse, items, cancelOnUseMode,
                chargeAnchors, safeAnchor, onHold, holdKey, safeAnchorBlocks, when, diagonal, activation,
                health, rotateBack, rotations, rotationMode, horizontalSpeed, resetThreshold, considerInventory,
                resetAfterTicks, smoothMode, verticalSpeed, movementCorrection, anchorDelay, switchDelay,
                detonateDelay, detonateAnchors);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
        rotateBack();
        resetCycle();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
        resetCycle();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        if (player == null || client.getWorld() == null) {
            return;
        }
        if (previousSlot >= 0 && switchTimer.hasElapsed(delayMs(switchDelay))) {
            restoreSlot();
        }
        if (cancelledByUse(player)) {
            return;
        }
        if (mode.is("Press") && lastAnchor != null && !actionTimer.hasElapsed(delayMs(anchorDelay))) {
            return;
        }
        if (phase == 0) {
            if (!scanTimer.hasElapsed(100)) {
                return;
            }
            scanTimer.reset();
            BlockPos found = findAnchor(player);
            if (found == null) {
                if (actionTimer.hasElapsed(delayMs(anchorDelay))) {
                    placeSafeAnchor(player);
                }
                return;
            }
            if (!allowedFor(player, found)) {
                return;
            }
            if (lastAnchor != null && found.equals(lastAnchor) && mode.is("Press")
                    && !actionTimer.hasElapsed(delayMs(anchorDelay))) {
                return;
            }
            anchorPos = found;
            rotateTo(found.center());
            phase = chargeAnchors.get() ? 1 : 2;
            phaseTimer.reset();
            actionTimer.reset();
            return;
        }
        if (anchorPos == null || !MinecraftClient.getInstance().getWorld().getBlockState(anchorPos).isOf(Blocks.RESPAWN_ANCHOR)) {
            resetCycle();
            return;
        }
        if (phase == 1) {
            if (!chargeAnchors.get()) {
                phase = 2;
                phaseTimer.reset();
                return;
            }
            if (phaseTimer.hasElapsed(delayMs(chargeDelay, 1.0))) {
                if (chargeAnchor(player, anchorPos)) {
                    phase = 2;
                    phaseTimer.reset();
                }
            }
            return;
        }
        if (phase == 2) {
            if (!detonateAnchors.get()) {
                completeCycle();
                return;
            }
            if (phaseTimer.hasElapsed(delayMs(detonateDelay, 1.0))) {
                if (detonateAnchor(player, anchorPos)) {
                    completeCycle();
                }
            }
        }
    }

    private BlockPos findAnchor(PlayerEntity player) {
        World world = MinecraftClient.getInstance().getWorld();
        int px = (int) Math.floor(player.getPos().x);
        int py = (int) Math.floor(player.getPos().y);
        int pz = (int) Math.floor(player.getPos().z);
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        Vec3d focus = TargetManager.current() != null ? TargetManager.current().getPos() : player.getPos();
        for (int x = -5; x <= 5; x++) {
            for (int y = -4; y <= 4; y++) {
                for (int z = -5; z <= 5; z++) {
                    BlockPos pos = new BlockPos(px + x, py + y, pz + z);
                    BlockState state = world.getBlockState(pos);
                    if (!state.isOf(Blocks.RESPAWN_ANCHOR)) {
                        continue;
                    }
                    double score = focus.squaredDistanceTo(pos.center());
                    if (score < bestScore) {
                        bestScore = score;
                        best = pos;
                    }
                }
            }
        }
        return best;
    }

    private boolean allowedFor(PlayerEntity player, BlockPos pos) {
        boolean own = onlyFor.isEnabled("Own");
        boolean friends = onlyFor.isEnabled("Friends");
        if (!own && !friends) {
            return true;
        }
        if (own && player.getPos().squaredDistanceTo(pos.center()) <= 36.0) {
            return true;
        }
        if (friends) {
            for (PlayerEntity other : MinecraftClient.getInstance().getWorld().getPlayers()) {
                if (other == player) {
                    continue;
                }
                if ((FriendManager.isFriend(other) || TeamManager.isTeammate(other))
                        && other.getPos().squaredDistanceTo(pos.center()) <= 64.0) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean chargeAnchor(PlayerEntity player, BlockPos pos) {
        int slot = findItem(player, "glowstone");
        if (slot < 0) {
            return false;
        }
        ItemStack stack = player.getInventory().getStack(slot);
        if (stack.isEmpty()) {
            return false;
        }
        if (previousSlot < 0) {
            previousSlot = player.getInventory().getSelectedSlot();
        }
        player.getInventory().setSelectedSlot(slot);
        switchTimer.reset();
        return InteractionManager.getInstance().useItemOnBlock(pos, stack, slot);
    }

    private boolean detonateAnchor(PlayerEntity player, BlockPos pos) {
        int slot = MathUtil.clamp((int) Math.round(detonateItem.get()) - 1, 0, 8);
        ItemStack stack = player.getInventory().getStack(slot);
        if (stack.isEmpty()) {
            slot = findDetonateItem(player);
            stack = player.getInventory().getStack(slot);
        }
        if (slot < 0 || stack.isEmpty()) {
            return false;
        }
        if (previousSlot < 0) {
            previousSlot = player.getInventory().getSelectedSlot();
        }
        player.getInventory().setSelectedSlot(slot);
        switchTimer.reset();
        return InteractionManager.getInstance().useItemOnBlock(pos, stack, slot);
    }

    private int findDetonateItem(PlayerEntity player) {
        List<ItemStack> main = player.getInventory().getMain();
        for (int i = 0; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (!stack.isEmpty() && (stack.is("flint_and_steel") || stack.is("fire_charge"))) {
                return i;
            }
        }
        return -1;
    }

    private void placeSafeAnchor(PlayerEntity player) {
        if (activation.is("Below Health")
                && player.getHealthPercentage() * 100.0 > health.get()) {
            return;
        }
        if (onHold.get() && "Unbound".equalsIgnoreCase(holdKey.get())) {
            return;
        }
        int anchorSlot = findItem(player, "respawn_anchor");
        int blockSlot = findSafeBlockSlot(player);
        if (anchorSlot < 0 || blockSlot < 0) {
            return;
        }
        BlockPos support = findSafeSupport(player);
        if (support == null) {
            return;
        }
        BlockPos safePos = support.up();
        BlockPos anchorPlacement = safePos.up();
        rotateTo(safePos.center());
        if (previousSlot < 0) {
            previousSlot = player.getInventory().getSelectedSlot();
        }
        player.getInventory().setSelectedSlot(blockSlot);
        InteractionManager.getInstance().placeBlock(safePos, blockSlot);
        player.getInventory().setSelectedSlot(anchorSlot);
        InteractionManager.getInstance().placeBlock(anchorPlacement, anchorSlot);
        restoreSlot();
        phaseTimer.reset();
        actionTimer.reset();
        if (when.is("Before Charge")) {
            lastAnchor = anchorPlacement;
        }
    }

    private BlockPos findSafeSupport(PlayerEntity player) {
        World world = MinecraftClient.getInstance().getWorld();
        int px = (int) Math.floor(player.getPos().x);
        int py = (int) Math.floor(player.getPos().y);
        int pz = (int) Math.floor(player.getPos().z);
        for (int radius = 3; radius <= 5; radius++) {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (diagonal.get() && Math.abs(x) != Math.abs(z)) {
                        continue;
                    }
                    int y = 0;
                    BlockPos support = new BlockPos(px + x, py + y - 1, pz + z);
                    if (!world.getBlockState(support).isSolid()) {
                        continue;
                    }
                    BlockPos safe = support.up();
                    BlockPos anchor = safe.up();
                    if (!world.getBlockState(safe).isAir() || !world.getBlockState(anchor).isAir()) {
                        continue;
                    }
                    if (player.getPos().squaredDistanceTo(safe.center()) < 4.0) {
                        continue;
                    }
                    if (nearFriend(safe)) {
                        continue;
                    }
                    return support;
                }
            }
        }
        return null;
    }

    private boolean nearFriend(BlockPos pos) {
        for (PlayerEntity other : MinecraftClient.getInstance().getWorld().getPlayers()) {
            if ((FriendManager.isFriend(other) || TeamManager.isTeammate(other))
                    && other.getPos().squaredDistanceTo(pos.center()) <= 16.0) {
                return true;
            }
        }
        return false;
    }

    private int findSafeBlockSlot(PlayerEntity player) {
        List<ItemStack> main = player.getInventory().getMain();
        for (int i = 0; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            String path = stack.getItemId().path();
            for (String selected : safeAnchorBlocks.getSelected()) {
                if (normalize(selected).equals(path)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private void completeCycle() {
        lastAnchor = anchorPos;
        resetCycle();
        rotateBack();
        actionTimer.reset();
    }

    private void resetCycle() {
        phase = 0;
        anchorPos = null;
        phaseTimer.reset();
    }

    private boolean cancelledByUse(PlayerEntity player) {
        if (!player.isUsingItem()) {
            return false;
        }
        if (cancelOnUseMode.is("All Items")) {
            return true;
        }
        if (cancelOnUseMode.is("Allow Shielding")) {
            return !player.isBlocking();
        }
        if (cancelOnUseMode.is("Specific Items")) {
            for (String option : items.getSelected()) {
                if (player.getHeldItem().is(normalize(option))) {
                    return true;
                }
            }
        }
        return false;
    }

    private void rotateTo(Vec3d point) {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        if (!rotated) {
            savedYaw = player.getYaw();
            savedPitch = player.getPitch();
            rotated = true;
        }
        float yaw = RotationUtil.yawTo(player.getEyePos(), point);
        float pitch = RotationUtil.pitchTo(player.getEyePos(), point);
        double deltaYaw = MathUtil.wrapDegrees(yaw - player.getYaw());
        double deltaPitch = pitch - player.getPitch();
        double maxYaw = Math.max(0.5, horizontalSpeed.getHigh() * 0.15);
        double maxPitch = Math.max(0.5, verticalSpeed.getHigh() * 0.15);
        if (Math.abs(deltaYaw) + Math.abs(deltaPitch) <= resetThreshold.get()) {
            maxYaw = Math.abs(deltaYaw);
            maxPitch = Math.abs(deltaPitch);
        }
        float nextYaw = player.getYaw() + (float) MathUtil.clamp(deltaYaw, -maxYaw, maxYaw);
        float nextPitch = MathUtil.clamp(player.getPitch() + (float) MathUtil.clamp(deltaPitch, -maxPitch, maxPitch), -90.0f, 90.0f);
        if (rotationMode.is("Client")) {
            MinecraftClient.getInstance().setRotation(nextYaw, nextPitch);
        } else {
            player.setRotation(nextYaw, nextPitch);
        }
    }

    private void rotateBack() {
        if (!rotateBack.get() || !rotated) {
            rotated = false;
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null) {
            player.setRotation(savedYaw, savedPitch);
        }
        rotated = false;
    }

    private int findItem(PlayerEntity player, String path) {
        List<ItemStack> main = player.getInventory().getMain();
        for (int i = 0; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (!stack.isEmpty() && stack.is(path)) {
                return i;
            }
        }
        return -1;
    }

    private long delayMs(RangeSetting setting) {
        return delayMs(setting, 0.0);
    }

    private long delayMs(RangeSetting setting, double minimumTicks) {
        double ticks = setting.getLow() + ThreadLocalRandom.current()
                .nextDouble(Math.max(0.0, setting.getHigh() - setting.getLow()));
        return (long) Math.max(minimumTicks, ticks) * 50L;
    }

    private void restoreSlot() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && previousSlot >= 0) {
            player.getInventory().setSelectedSlot(previousSlot);
            previousSlot = -1;
        }
    }

    private static String normalize(String value) {
        String normalized = value.toLowerCase();
        int colon = normalized.indexOf(':');
        return colon >= 0 ? normalized.substring(colon + 1) : normalized;
    }
}
