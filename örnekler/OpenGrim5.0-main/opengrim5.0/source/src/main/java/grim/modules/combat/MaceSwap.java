 














package grim.modules.combat;

import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.*;
import grim.util.Timer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MaceSwap extends Module {
    
    private final GroupSetting slotSwap = new GroupSetting("Slot Swap");
    private final ModeSetting swapType = new ModeSetting(this.slotSwap, "Swap Type", "Visible", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.slotSwap, "Switch Back", true);
    private final ModeSetting mode = new ModeSetting(this.slotSwap, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.slotSwap, "Switch Back Delay", 0.0, 1000.0, 10.0);
    private final FilterGroupSetting priority = new FilterGroupSetting("Priority");
    private final RangeSetting fallDistance = new RangeSetting(this.priority, "Fall Distance", 0.0, 10.0, 0.1);
    private final RangeSetting priorityFallDistance = new RangeSetting(this.priority, "Fall Distance", 0.0, 10.0, 0.1);
    private final RangeSetting priorityFallDistance2 = new RangeSetting(this.priority, "Fall Distance", 0.0, 10.0, 0.1);
    private final RangeSetting priorityFallDistance3 = new RangeSetting(this.priority, "Fall Distance", 0.0, 10.0, 0.1);
    private final MultiSelectSetting allowedItems = new MultiSelectSetting("Allowed Items");

    
    private final Timer switchTimer = new Timer();
    private final Timer restoreTimer = new Timer();
    private int previousSlot = -1;
    private int pulledSource = -1;
    private int pulledHotbar = -1;
    private boolean swapped;

    public MaceSwap() {
        super("Mace Swap", "Automatically performs breach and windburst swaps", Category.COMBAT);
        registerSettings(slotSwap, swapType, switchBack, mode, switchBackDelay, priority, fallDistance, priorityFallDistance, priorityFallDistance2, priorityFallDistance3, allowedItems);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        previousSlot = -1;
        pulledSource = -1;
        pulledHotbar = -1;
        swapped = false;
        switchTimer.reset();
        restoreTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        previousSlot = -1;
        pulledSource = -1;
        pulledHotbar = -1;
        swapped = false;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null) {
            return;
        }
        if (self.isOnGround() || self.getFallDistance() < 0.1) {
            if (swapped && switchBack.get() && restoreTimer.hasElapsed(switchBackMillis())) {
                restoreSlot();
            }
            return;
        }
        int wantedPriority = selectPriority(self.getFallDistance());
        if (wantedPriority < 0) {
            if (swapped && switchBack.get() && restoreTimer.hasElapsed(switchBackMillis())) {
                restoreSlot();
            }
            return;
        }
        List<Integer> candidates = findMaceSlots(self);
        if (candidates.isEmpty()) {
            return;
        }
        int chosen = candidates.get(wantedPriority % candidates.size());
        int selected = self.getInventory().getSelectedSlot();
        if (chosen == selected) {
            return;
        }
        if (!switchTimer.hasElapsed(150L)) {
            return;
        }
        if (chosen >= 9) {
            chosen = moveToHotbar(self, chosen, selected);
            if (chosen < 0) {
                return;
            }
        }
        if (!swapped) {
            previousSlot = selected;
            swapped = true;
        }
        self.getInventory().setSelectedSlot(chosen);
        switchTimer.reset();
        restoreTimer.reset();
    }

    private int selectPriority(double distance) {
        if (mode.is("Manual")) {
            return within(fallDistance, distance) ? 0 : -1;
        }
        if (within(fallDistance, distance)) {
            return 0;
        }
        if (within(priorityFallDistance, distance)) {
            return 1;
        }
        if (within(priorityFallDistance2, distance)) {
            return 2;
        }
        if (within(priorityFallDistance3, distance)) {
            return 3;
        }
        return -1;
    }

    private boolean within(RangeSetting range, double value) {
        return value >= range.getLow() && value <= range.getHigh();
    }

    private List<Integer> findMaceSlots(PlayerEntity self) {
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            ItemStack stack = self.getInventory().getStack(i);
            if (isAllowedMace(stack)) {
                slots.add(i);
            }
        }
        for (int i = 9; i < self.getInventory().getMain().size() && i < 36; i++) {
            ItemStack stack = self.getInventory().getStack(i);
            if (isAllowedMace(stack)) {
                slots.add(i);
            }
        }
        return slots;
    }

    private boolean isAllowedMace(ItemStack stack) {
        if (stack.isEmpty() || !stack.isMace()) {
            return false;
        }
        if (allowedItems.getSelected().isEmpty()) {
            return true;
        }
        String id = stack.getItemId().toString().toLowerCase(Locale.ROOT);
        String path = stack.getItemId().path().toLowerCase(Locale.ROOT);
        for (String selected : allowedItems.getSelected()) {
            String value = selected.toLowerCase(Locale.ROOT);
            if (value.equals(id) || value.equals(path) || value.endsWith(":" + path)) {
                return true;
            }
        }
        return false;
    }

    private int moveToHotbar(PlayerEntity self, int source, int hotbarSlot) {
        if (source < 0 || hotbarSlot < 0 || hotbarSlot > 8) {
            return -1;
        }
        ItemStack mace = self.getInventory().getStack(source);
        ItemStack previous = self.getInventory().getStack(hotbarSlot);
        self.getInventory().setStack(hotbarSlot, mace);
        self.getInventory().setStack(source, previous.isEmpty() ? ItemStack.EMPTY : previous);
        pulledSource = source;
        pulledHotbar = hotbarSlot;
        return hotbarSlot;
    }

    private void restoreSlot() {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null) {
            if (pulledSource >= 0 && pulledHotbar >= 0) {
                ItemStack mace = self.getInventory().getStack(pulledHotbar);
                if (mace.isMace()) {
                    ItemStack previous = self.getInventory().getStack(pulledSource);
                    self.getInventory().setStack(pulledSource, mace);
                    self.getInventory().setStack(pulledHotbar, previous.isEmpty() ? ItemStack.EMPTY : previous);
                }
            }
            if (previousSlot >= 0) {
                self.getInventory().setSelectedSlot(previousSlot);
            }
        }
        previousSlot = -1;
        pulledSource = -1;
        pulledHotbar = -1;
        swapped = false;
    }

    private long switchBackMillis() {
        return Math.max(0L, Math.round(switchBackDelay.getLow()));
    }
}
