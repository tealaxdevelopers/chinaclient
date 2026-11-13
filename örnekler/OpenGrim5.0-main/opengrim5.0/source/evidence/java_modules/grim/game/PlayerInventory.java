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
}
