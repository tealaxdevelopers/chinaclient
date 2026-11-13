 











package grim.modules.player;

import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.PlayerInventory;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.BoolSetting;
import grim.settings.ModeSetting;

public final class MouseTweaks extends Module {
    
    private final ModeSetting scrollItemScaling = new ModeSetting("Scroll Item Scaling", "Proportional", "Proportional", "Always One");
    private final ModeSetting wheelScrollDirection = new ModeSetting("Wheel Scroll Direction", "Normal", "Normal", "Inverted", "Position Aware", "Position Aware Inverted");
    private final BoolSetting lmbTweakWithItem = new BoolSetting("LMB Tweak With Item", true);
    private final BoolSetting rmbTweak = new BoolSetting("RMB Tweak", true);
    private final ModeSetting wheelSearchOrder = new ModeSetting("Wheel Search Order", "Last To First", "First To Last", "Last To First");
    private final BoolSetting wheelTweak = new BoolSetting("Wheel Tweak", true);
    private final BoolSetting lmbTweakWithoutItem = new BoolSetting("LMB Tweak Without Item", true);

    private ItemStack carried = ItemStack.EMPTY;
    private boolean wasScreenOpen;

    public MouseTweaks() {
        super("Mouse Tweaks", "Improves mouse-based inventory management", Category.PLAYER);
        registerSettings(scrollItemScaling, wheelScrollDirection, lmbTweakWithItem, rmbTweak, wheelSearchOrder, wheelTweak, lmbTweakWithoutItem);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        unload();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        unload();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            unload();
            return;
        }
        boolean open = MinecraftClient.getInstance().getCurrentScreen() != null;
        if (wasScreenOpen && !open && !carried.isEmpty()) {
            returnCarried();
        }
        wasScreenOpen = open;
    }

     
    public boolean handleScroll(double delta, int hoveredSlot) {
        if (!isEnabled() || !wheelTweak.get() || delta == 0.0) {
            return false;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return false;
        }
        PlayerInventory inventory = player.getInventory();
        int slot = hoveredSlot >= 0 && hoveredSlot < inventory.getMain().size()
                ? hoveredSlot : inventory.getSelectedSlot();
        ItemStack source = inventory.getStack(slot);
        if (source.isEmpty()) {
            return false;
        }
        boolean positive = delta > 0.0;
        boolean towardMain = switch (wheelScrollDirection.get()) {
            case "Inverted" -> !positive;
            case "Position Aware" -> slot < 9 ? positive : !positive;
            case "Position Aware Inverted" -> slot < 9 ? !positive : positive;
            default -> positive;
        };
        if ((slot >= 9) == towardMain) {
            towardMain = !towardMain;
        }
        int target = findTargetSlot(inventory, source, towardMain);
        if (target < 0 || target == slot) {
            return false;
        }
        int amount = scrollItemScaling.is("Always One") ? 1
                : Math.max(1, Math.min(source.getCount(),
                (int) Math.round(source.getCount() * Math.min(1.0, Math.abs(delta)))));
        return moveStack(inventory, slot, target, amount);
    }

     
    public boolean handleLeftClick(int slot, boolean shift) {
        if (!isEnabled() || slot < 0) {
            return false;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return false;
        }
        PlayerInventory inventory = player.getInventory();
        if (shift && lmbTweakWithItem.get() && carried.isEmpty()) {
            ItemStack source = inventory.getStack(slot);
            int target = findTargetSlot(inventory, source, slot < 9);
            return target >= 0 && moveStack(inventory, slot, target, source.getCount());
        }
        if (!carried.isEmpty()) {
            return lmbTweakWithoutItem.get() && place(inventory, slot, Integer.MAX_VALUE);
        }
        if (!lmbTweakWithItem.get()) {
            return false;
        }
        ItemStack stack = inventory.getStack(slot);
        if (stack.isEmpty()) {
            return false;
        }
        carried = stack;
        inventory.setStack(slot, ItemStack.EMPTY);
        return true;
    }

     
    public boolean handleRightClick(int slot) {
        if (!isEnabled() || !rmbTweak.get() || slot < 0) {
            return false;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return false;
        }
        PlayerInventory inventory = player.getInventory();
        if (!carried.isEmpty()) {
            return place(inventory, slot, 1);
        }
        ItemStack stack = inventory.getStack(slot);
        if (stack.isEmpty()) {
            return false;
        }
        int take = Math.max(1, (stack.getCount() + 1) / 2);
        carried = copy(stack, take);
        inventory.setStack(slot, stack.getCount() == take ? ItemStack.EMPTY : copy(stack, stack.getCount() - take));
        return true;
    }

     
    public boolean handleRelease(int slot) {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        return isEnabled() && player != null && !carried.isEmpty()
                && place(player.getInventory(), slot, Integer.MAX_VALUE);
    }

    private int findTargetSlot(PlayerInventory inventory, ItemStack source, boolean towardMain) {
        int size = inventory.getMain().size();
        int start = towardMain ? Math.min(9, size) : 0;
        int end = towardMain ? size : Math.min(9, size);
        if (start >= end) {
            return towardMain ? size : -1;
        }
        boolean reverse = wheelSearchOrder.is("Last To First");
        for (int index = 0; index < end - start; index++) {
            int slot = reverse ? end - 1 - index : start + index;
            ItemStack candidate = inventory.getStack(slot);
            if (candidate.isEmpty() || (sameItem(candidate, source) && candidate.getCount() < candidate.getMaxCount())) {
                return slot;
            }
        }
        return towardMain ? size : -1;
    }

    private boolean moveStack(PlayerInventory inventory, int from, int to, int amount) {
        ItemStack source = inventory.getStack(from);
        if (from == to || amount <= 0 || source.isEmpty()) {
            return false;
        }
        ItemStack destination = inventory.getStack(to);
        int moved = Math.min(amount, source.getCount());
        if (!destination.isEmpty()) {
            if (!sameItem(destination, source)) {
                return false;
            }
            moved = Math.min(moved, destination.getMaxCount() - destination.getCount());
            if (moved <= 0) {
                return false;
            }
            inventory.setStack(to, copy(destination, destination.getCount() + moved));
        } else {
            inventory.setStack(to, copy(source, moved));
        }
        int left = source.getCount() - moved;
        inventory.setStack(from, left <= 0 ? ItemStack.EMPTY : copy(source, left));
        return true;
    }

    private boolean place(PlayerInventory inventory, int slot, int amount) {
        if (slot < 0 || carried.isEmpty()) {
            return false;
        }
        ItemStack destination = inventory.getStack(slot);
        if (destination.isEmpty()) {
            int moved = Math.min(amount, carried.getCount());
            inventory.setStack(slot, copy(carried, moved));
            reduceCarried(moved);
            return true;
        }
        if (sameItem(destination, carried)) {
            int moved = Math.min(amount, destination.getMaxCount() - destination.getCount());
            if (moved <= 0) {
                return false;
            }
            inventory.setStack(slot, copy(destination, destination.getCount() + moved));
            reduceCarried(moved);
            return true;
        }
        if (amount < carried.getCount()) {
            return false;
        }
        inventory.setStack(slot, carried);
        carried = destination;
        return true;
    }

    private void returnCarried() {
        if (carried.isEmpty()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            carried = ItemStack.EMPTY;
            return;
        }
        PlayerInventory inventory = player.getInventory();
        int size = inventory.getMain().size();
        for (int slot = 0; slot < size; slot++) {
            if (inventory.getStack(slot).isEmpty()) {
                inventory.setStack(slot, carried);
                carried = ItemStack.EMPTY;
                return;
            }
        }
        inventory.setStack(size, carried);
        carried = ItemStack.EMPTY;
    }

    private void reduceCarried(int amount) {
        int left = carried.getCount() - amount;
        carried = left <= 0 ? ItemStack.EMPTY : copy(carried, left);
    }

    private void unload() {
        returnCarried();
        wasScreenOpen = false;
    }

    private boolean sameItem(ItemStack first, ItemStack second) {
        return !first.isEmpty() && !second.isEmpty()
                && first.getItemId().equals(second.getItemId())
                && first.getDamage() == second.getDamage();
    }

    private ItemStack copy(ItemStack source, int count) {
        if (source.isEmpty() || count <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack result = new ItemStack(source.getItem(), count, source.getMaxDamage());
        result.setDamage(source.getDamage());
        return result;
    }
}
