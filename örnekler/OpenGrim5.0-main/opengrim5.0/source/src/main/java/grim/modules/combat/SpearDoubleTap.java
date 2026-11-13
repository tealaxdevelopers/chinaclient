 















package grim.modules.combat;

import grim.game.BlockHit;
import grim.game.FriendManager;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.FilterGroupSetting;
import grim.settings.GroupSetting;
import grim.settings.ModeSetting;
import grim.settings.RangeSetting;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.ArrayList;
import java.util.List;

public final class SpearDoubleTap extends Module {
    
    private final GroupSetting slotSwap = new GroupSetting("Slot Swap");
    private final RangeSetting switchDelay = new RangeSetting(this.slotSwap, "Switch Delay", 0.0, 1000.0, 50.0);
    private final ModeSetting swapType = new ModeSetting(this.slotSwap, "Swap Type", "Visible", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.slotSwap, "Switch Back", true);
    private final ModeSetting mode = new ModeSetting(this.slotSwap, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.slotSwap, "Switch Back Delay", 0.0, 1000.0, 10.0);
    private final FilterGroupSetting priority = new FilterGroupSetting("Priority");
    private final RangeSetting fallDistance = new RangeSetting(this.priority, "Fall Distance", 0.0, 10.0, 0.1);
    private final RangeSetting priorityFallDistance = new RangeSetting(this.priority, "Fall Distance", 0.0, 10.0, 0.1);
    private final RangeSetting priorityFallDistance2 = new RangeSetting(this.priority, "Fall Distance", 0.0, 10.0, 0.1);
    private final RangeSetting priorityFallDistance3 = new RangeSetting(this.priority, "Fall Distance", 0.0, 10.0, 0.1);
    private final ModeSetting armorChangeTiming = new ModeSetting("Armor Change Timing", "After Spear Hit", "After Spear Hit", "Before Mace Hit");
    private final BoolSetting changeArmor = new BoolSetting("Change Armor", false);

    private static final double ATTACK_RANGE = 4.5;
    private static final long STAGE_TIMEOUT_MS = 1500L;

    private enum Stage {
        IDLE,
        SPEAR,
        MACE
    }

    private final Timer cycleTimer = new Timer();
    private Stage stage = Stage.IDLE;
    private long stageAt;
    private PlayerEntity target;
    private int previousSlot = -1;
    private int spearSlot = -1;
    private int maceSlot = -1;
    private ItemStack savedChest = ItemStack.EMPTY;
    private int savedChestSlot = -1;
    private boolean armorChanged;
    private List<ItemStack> inventorySnapshot;
    private boolean restorePending;
    private long restoreAt;

    public SpearDoubleTap() {
        super("Spear Double Tap", "Performs spear and mace double taps", Category.COMBAT);
        registerSettings(slotSwap, switchDelay, swapType, switchBack, mode, switchBackDelay, priority, fallDistance,
                priorityFallDistance, priorityFallDistance2, priorityFallDistance3, armorChangeTiming, changeArmor);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        stage = Stage.IDLE;
        cycleTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        abort();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        abort();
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
            abort();
            return;
        }
        if (client.getCurrentScreen() != null) {
            return;
        }
        if (restorePending) {
            if (System.currentTimeMillis() >= restoreAt) {
                performRestore(self);
            }
            return;
        }
        if (stage != Stage.IDLE && (target == null || !isValidTarget(self, target))) {
            abort();
            return;
        }
        switch (stage) {
            case IDLE -> tickIdle(self, world);
            case SPEAR -> tickSpear(self);
            case MACE -> tickMace(self);
        }
    }

    private void tickIdle(PlayerEntity self, World world) {
        if (!cycleTimer.hasElapsed(600)) {
            return;
        }
        if (!allowsFallDistance(self.getFallDistance())) {
            return;
        }
        target = findTarget(self, world);
        if (target == null) {
            return;
        }
        if (swapType.is("Silent") && inventorySnapshot == null) {
            inventorySnapshot = new ArrayList<>(self.getInventory().getMain());
        }
        spearSlot = findItemSlot(self, ItemStack::isSpear);
        maceSlot = findItemSlot(self, ItemStack::isMace);
        if (spearSlot < 0) {
            return;
        }
        if (mode.is("Manual") && !self.getMainHandStack().isSpear()) {
            return;
        }
        if (self.getAttackCooldown() < 0.9) {
            return;
        }
        if (!selectSlot(self, spearSlot)) {
            return;
        }
        stage = Stage.SPEAR;
        stageAt = System.currentTimeMillis() + stageDelay();
    }

    private void tickSpear(PlayerEntity self) {
        if (System.currentTimeMillis() < stageAt) {
            return;
        }
        if (System.currentTimeMillis() > stageAt + STAGE_TIMEOUT_MS) {
            abort();
            return;
        }
        rotateTo(self, target);
        if (self.getAttackCooldown() < 0.9) {
            return;
        }
        InteractionManager.getInstance().swingHand(true);
        InteractionManager.getInstance().attack(target);
        if (changeArmor.get() && armorChangeTiming.is("After Spear Hit")) {
            equipElytra(self);
        }
        if (maceSlot < 0 || !selectSlot(self, maceSlot)) {
            finish(self);
            return;
        }
        stage = Stage.MACE;
        stageAt = System.currentTimeMillis() + stageDelay();
    }

    private void tickMace(PlayerEntity self) {
        if (System.currentTimeMillis() < stageAt) {
            return;
        }
        if (System.currentTimeMillis() > stageAt + STAGE_TIMEOUT_MS) {
            finish(self);
            return;
        }
        if (changeArmor.get() && armorChangeTiming.is("Before Mace Hit")) {
            equipElytra(self);
        }
        rotateTo(self, target);
        if (self.getAttackCooldown() < 0.9) {
            return;
        }
        InteractionManager.getInstance().swingHand(true);
        InteractionManager.getInstance().attack(target);
        finish(self);
    }

    private PlayerEntity findTarget(PlayerEntity self, World world) {
        PlayerEntity best = null;
        double bestDistance = ATTACK_RANGE * ATTACK_RANGE;
        for (PlayerEntity candidate : world.getPlayersInRange(self.getPos(), ATTACK_RANGE)) {
            if (candidate == self || !candidate.isAlive() || candidate.isBot()) {
                continue;
            }
            if (FriendManager.isFriend(candidate) || TeamManager.isTeammate(candidate)) {
                continue;
            }
            if (!hasLineOfSight(self, candidate)) {
                continue;
            }
            double distance = candidate.getPos().squaredDistanceTo(self.getPos());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private boolean isValidTarget(PlayerEntity self, PlayerEntity candidate) {
        return candidate != self && candidate.isAlive() && !candidate.isBot()
                && !FriendManager.isFriend(candidate) && !TeamManager.isTeammate(candidate)
                && candidate.getPos().distanceTo(self.getEyePos()) <= ATTACK_RANGE
                && hasLineOfSight(self, candidate);
    }

    private boolean hasLineOfSight(PlayerEntity self, PlayerEntity candidate) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return true;
        }
        BlockHit hit = world.raycast(self.getEyePos(), candidate.getEyePos(), 0.25);
        return hit == null || hit.isEmpty();
    }

    private boolean allowsFallDistance(double distance) {
        return inRange(fallDistance, distance) || inRange(priorityFallDistance, distance)
                || inRange(priorityFallDistance2, distance) || inRange(priorityFallDistance3, distance);
    }

    private static boolean inRange(RangeSetting setting, double value) {
        return value >= setting.getLow() && value <= setting.getHigh();
    }

    private int findItemSlot(PlayerEntity self, java.util.function.Predicate<ItemStack> predicate) {
        if (predicate.test(self.getMainHandStack())) {
            return self.getInventory().getSelectedSlot();
        }
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 0; i < Math.min(9, main.size()); i++) {
            if (predicate.test(main.get(i))) {
                return i;
            }
        }
        for (int i = 9; i < main.size(); i++) {
            if (!predicate.test(main.get(i))) {
                continue;
            }
            int hotbar = findEmptyHotbarSlot(self);
            if (hotbar < 0) {
                hotbar = self.getInventory().getSelectedSlot();
            }
            ItemStack displaced = self.getInventory().getStack(hotbar);
            self.getInventory().setStack(hotbar, main.get(i));
            self.getInventory().setStack(i, displaced);
            return hotbar;
        }
        return -1;
    }

    private int findEmptyHotbarSlot(PlayerEntity self) {
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 0; i < Math.min(9, main.size()); i++) {
            if (main.get(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    private boolean selectSlot(PlayerEntity self, int slot) {
        if (slot < 0) {
            return false;
        }
        if (swapType.is("Silent")) {
            int hotbar = self.getInventory().getSelectedSlot();
            if (hotbar != slot) {
                if (inventorySnapshot == null) {
                    inventorySnapshot = new ArrayList<>(self.getInventory().getMain());
                }
                self.getInventory().setStack(hotbar, self.getInventory().getStack(slot));
                self.getInventory().setStack(slot, ItemStack.EMPTY);
            }
            return true;
        }
        if (previousSlot < 0) {
            previousSlot = self.getInventory().getSelectedSlot();
        }
        self.getInventory().setSelectedSlot(slot);
        return true;
    }

    private void rotateTo(PlayerEntity self, PlayerEntity aimTarget) {
        if (aimTarget == null) {
            return;
        }
        Vec3d aim = aimTarget.getPos().add(0.0, Math.max(0.9, aimTarget.getHeight() * 0.6), 0.0);
        self.setRotation(RotationUtil.yawTo(self.getEyePos(), aim), RotationUtil.pitchTo(self.getEyePos(), aim));
    }

    private void equipElytra(PlayerEntity self) {
        if (self.getArmorItems()[2].isElytra()) {
            return;
        }
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 0; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (stack.isEmpty() || !stack.isElytra()) {
                continue;
            }
            savedChest = self.getArmorItems()[2];
            savedChestSlot = i;
            self.getArmorItems()[2] = stack;
            self.getInventory().setStack(i, savedChest);
            armorChanged = true;
            return;
        }
    }

    private void restoreArmor(PlayerEntity self) {
        if (!armorChanged) {
            return;
        }
        if (self.getArmorItems()[2].isElytra()) {
            ItemStack elytra = self.getArmorItems()[2];
            self.getArmorItems()[2] = savedChest;
            if (savedChestSlot >= 0) {
                self.getInventory().setStack(savedChestSlot, elytra);
            }
        }
        savedChest = ItemStack.EMPTY;
        savedChestSlot = -1;
        armorChanged = false;
    }

    private void finish(PlayerEntity self) {
        if (changeArmor.get()) {
            restoreArmor(self);
        }
        stage = Stage.IDLE;
        stageAt = 0L;
        target = null;
        spearSlot = -1;
        maceSlot = -1;
        cycleTimer.reset();
        if (switchBack.get() && (previousSlot >= 0 || inventorySnapshot != null)) {
            restorePending = true;
            restoreAt = System.currentTimeMillis() + randomBetween(switchBackDelay);
        } else if (switchBack.get()) {
            performRestore(self);
        } else {
            inventorySnapshot = null;
            previousSlot = -1;
            restorePending = false;
            restoreAt = 0L;
        }
    }

    private void performRestore(PlayerEntity self) {
        if (inventorySnapshot != null) {
            List<ItemStack> main = self.getInventory().getMain();
            main.clear();
            main.addAll(inventorySnapshot);
            inventorySnapshot = null;
        } else if (previousSlot >= 0) {
            self.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
        restorePending = false;
        restoreAt = 0L;
    }

    private void abort() {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null) {
            if (changeArmor.get()) {
                restoreArmor(self);
            }
            performRestore(self);
        }
        previousSlot = -1;
        stage = Stage.IDLE;
        stageAt = 0L;
        target = null;
        spearSlot = -1;
        maceSlot = -1;
        restorePending = false;
        restoreAt = 0L;
        inventorySnapshot = null;
    }

    private long randomBetween(RangeSetting setting) {
        double low = Math.max(0.0, setting.getLow());
        double high = Math.max(low, setting.getHigh());
        return (long) (low + Math.random() * (high - low));
    }

    private long stageDelay() {
        double low = Math.max(50.0, switchDelay.getLow());
        double high = Math.max(low, switchDelay.getHigh());
        return (long) (low + Math.random() * (high - low));
    }
}
