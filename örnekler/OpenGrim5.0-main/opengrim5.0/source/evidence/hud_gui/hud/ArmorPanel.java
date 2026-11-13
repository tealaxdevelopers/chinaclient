 















package grim.hud;

import grim.gui.HUDWidgetBase;
import grim.gui.ItemRow;
import grim.gui.PlayerSnapshot;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class ArmorPanel
extends HUDWidgetBase<ArmorModel> {

     
    private final List<ItemRow> visibleRows;

     
    private final List<ItemRow> rowCache;

    public ArmorPanel() {
        super(1012, "ArmorPanel", "Armor", false, ArmorModel::new);

        this.visibleRows = new ArrayList<ItemRow>(4);
        this.rowCache = new ArrayList<ItemRow>(4);
    }

    @Override
    protected void update(ArmorModel model, @Nullable PlayerSnapshot player, boolean closing) {
        this.visibleRows.clear();

        if (player != null) {
            List<ItemRow> items = zP.C(player).A();

            
            for (int i = items.size() - 1; i >= 0; --i) {
                int index = items.size() - 1 - i;

                ItemRow cached = index < this.rowCache.size() ? this.rowCache.get(index) : null;
                ItemRow row = cached == null
                        ? ItemRow.of(index, items.get(i), 0.0f)
                        : cached.update(items.get(i), 0.0f);

                if (cached == null) {
                    this.rowCache.add(row);
                } else {
                    this.rowCache.set(index, row);
                }

                if (!row.isEmpty()) {
                    this.visibleRows.add(row);
                }
            }
        }

        model.c.rows(this.visibleRows, ItemRow::key);

        
        
        model.setVisible(!this.visibleRows.isEmpty() || closing);
    }
}
