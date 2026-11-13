 










package grim.gui;

import grim.settings.BoolSetting;

public abstract class HUDPanelBase<P extends HUDWidgetBase.Model>
extends HUDWidgetBase<P> {

     
    private final BoolSetting background;

     
    private final BoolSetting border;

    protected HUDPanelBase(int id, String component, String label, boolean enabled,
                           ModelFactory<P> modelFactory) {
        super(id, component, label, enabled, modelFactory);

        this.background = new BoolSetting("Background", true);
        this.border = new BoolSetting("Border", true);

        registerSettings(this.background, this.border);
    }

     



    public final void tick() {
        if (!this.background.get()) {
            return;
        }

        double target = this.model() == null ? 0.0 : 50.0 * this.model().openFactor();
        if (this.model() != null && this.model().openFactor() != target) {
            this.model().openFactor(target);
        }
    }

     
    protected final boolean hasBorder() {
        return this.border.get();
    }

     
    protected final boolean hasBackground() {
        return this.background.get();
    }

     
    protected boolean panelVisible() {
        return this.isEnabled();
    }
}
