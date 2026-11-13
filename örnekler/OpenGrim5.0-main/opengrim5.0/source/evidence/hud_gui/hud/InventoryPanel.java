 















package grim.hud;

import grim.gui.HUDWidgetBase;
import grim.gui.ItemRow;
import grim.gui.ItemStack;
import grim.gui.PlayerSnapshot;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class InventoryPanel
extends HUDWidgetBase<InventoryModel> {

     
    public static final int SLOT_COUNT = 27;

     
    private static final int FIRST_SLOT = 9;

     
    private final List<ItemRow> rows;

    public InventoryPanel() {
        super(1016, "InventoryPanel", "Inventory", false, InventoryModel::new);

        this.rows = new ArrayList<ItemRow>(SLOT_COUNT);
    }

    @Override
    protected void update(InventoryModel model, @Nullable PlayerSnapshot player, boolean closing) {
        List<ItemStack> slots = player == null ? List.of() : player.j().t();
        float scale = ia.N().M().x(true);

        this.rows.clear();

        for (int i = 0; i < SLOT_COUNT; ++i) {
            ItemStack stack = FIRST_SLOT + i < slots.size()
                    ? slots.get(FIRST_SLOT + i)
                    : ItemStack.EMPTY;

            float durability = stack.W() || player == null
                    ? 0.0f
                    : player.F().Z(stack, scale);

            ItemRow cached = i < model.u.size() ? model.u.get(i) : null;
            ItemRow row = cached == null
                    ? ItemRow.of(i, stack, durability)
                    : cached.update(stack, durability);

            this.rows.add(row);
        }

        model.u.rows(this.rows, ItemRow::key);
        model.setVisible(true);
    }

     
    public static void staticTable(String[] values) {
    }

     
    public static String[] staticTable() {
        return null;
    }
}
