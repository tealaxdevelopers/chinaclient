 














package grim.gui;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public abstract class HUDInfoPillBase
extends HUDWidgetBase<InfoPillModel> {

     
    protected final OptionGroup container;

     
    private final List<HudInfoRowRender> rows;

     
    private int nextRowIndex;

     
    protected static final AnimationConfig ANIMATION_STEP = AnimationConfig.DEFAULT;

    protected HUDInfoPillBase(int id, String component, String label, boolean enabled,
                              boolean headerHidden) {
        super(id, component, label, enabled, (factory, widgetId) -> new InfoPillModel(
                factory, widgetId, headerHidden ? "" : label.toLowerCase().replace('_', ' ')));

        this.container = new OptionGroup(this, "Pill").capacity(1).visible(true);
        this.rows = new ArrayList<HudInfoRowRender>();
    }

     
    protected HudInfoRow row(String label) {
        return row(label, "");
    }

     
    protected HudInfoRow row(String label, String value) {
        return new HudInfoRow(this.container, new Text(label), value, this.nextRowIndex++);
    }

     
    protected abstract void fill(PlayerSnapshot player);

    @Override
    protected void update(InfoPillModel model, @Nullable PlayerSnapshot player, boolean closing) {
        if (player != null) {
            this.fill(player);
        }

        this.rows.clear();

        for (OptionRow option : this.container.rows()) {
            if (!option.visible() || !(option instanceof HudInfoRow)) {
                continue;
            }

            HudInfoRow row = (HudInfoRow)option;

            boolean visible = model.F.H() || this.rows.isEmpty();
            this.rows.add(new HudInfoRowRender(row.label(), row.value(), row.label(), visible));
        }

        model.p.rows(this.rows, HudInfoRowRender::key);
        model.setVisible(true);
    }
}
