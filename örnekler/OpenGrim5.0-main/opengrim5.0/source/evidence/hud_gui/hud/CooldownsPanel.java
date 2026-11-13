 















package grim.hud;

import grim.gui.HUDWidgetBase;
import grim.gui.ModelRefresher;
import grim.gui.PlayerSnapshot;
import grim.gui.TimerModel;
import grim.gui.TimerRow;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class CooldownsPanel
extends HUDWidgetBase<TimerModel> {

     



    private final ModelRefresher refresher;

    public CooldownsPanel() {
        super(1014, "TimerPanel", "Cooldowns", false,
                (factory, widgetId) -> new TimerModel(factory, widgetId, "Cooldowns", "", false));

        this.refresher = new ModelRefresher(this, true);
    }

    @Override
    protected void update(TimerModel model, @Nullable PlayerSnapshot player, boolean closing) {
        this.refresher.refresh(model);

        List<TimerRow> entries = player == null
                ? List.of()
                : rows(player);

        model.setRows(entries, closing);
    }

     






    private static List<TimerRow> rows(PlayerSnapshot player) {
        List<w5> active = player.F().b();
        ArrayList<TimerRow> rows = new ArrayList<TimerRow>(active.size());

        for (w5 effect : active) {
            CNH potion = CNH.k(effect.jN());

            if (!ia.N().J().N(potion)) {
                continue;
            }

            String name = CFi.Y(potion);
            if (name.isBlank()) {
                continue;
            }

            int seconds = (int)(CFi.v(potion) / aD.T());
            rows.add(TimerRow.forEffect(effect.jN().toString(), name, seconds));
        }

        return rows;
    }
}
