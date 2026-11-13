package grim.game;

import java.util.ArrayList;
import java.util.List;

public class PlayerInventory {
    private final List<ItemStack> main = new ArrayList<>();
    private int selectedSlot;

    public List<ItemStack> getMain() {
        return main;
    }

    public int getSelectedSlot() {
        return selectedSlot;
    }

    public void setSelectedSlot(int selectedSlot) {
        this.selectedSlot = selectedSlot;
    }

    public ItemStack getStack(int slot) {
        return slot >= 0 && slot < main.size() ? main.get(slot) : ItemStack.EMPTY;
    }

    public void setStack(int slot, ItemStack stack) {
        if (slot < 0) {
            return;
        }
        while (main.size() <= slot) {
            main.add(ItemStack.EMPTY);
        }
        main.set(slot, stack == null ? ItemStack.EMPTY : stack);
    }

    public List<ItemStack> getHotbar() {
        int size = Math.min(9, main.size());
        return main.subList(0, size);
    }

    public int findSlot(String itemPath) {
        for (int i = 0; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (!stack.isEmpty() && (itemPath == null || stack.is(itemPath))) {
                return i;
            }
        }
        return -1;
    }

    public int findHotbarSlot(String itemPath) {
        int end = Math.min(9, main.size());
        for (int i = 0; i < end; i++) {
            ItemStack stack = main.get(i);
            if (!stack.isEmpty() && (itemPath == null || stack.is(itemPath))) {
                return i;
            }
        }
        return -1;
    }

    public boolean hasItem(String itemPath) {
        return findSlot(itemPath) >= 0;
    }

    public int count(String itemPath) {
        int total = 0;
        for (ItemStack stack : main) {
            if (!stack.isEmpty() && (itemPath == null || stack.is(itemPath))) {
                total += stack.getCount();
            }
        }
        return total;
    }
}
