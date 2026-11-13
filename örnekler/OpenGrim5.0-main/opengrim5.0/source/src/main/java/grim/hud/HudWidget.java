package grim.hud;

import grim.settings.Setting;

public abstract class HudWidget {
    public final String component;
    public final String label;
    public boolean enabled;

    protected HudWidget(String component, String label, boolean enabled) {
        this.component = component;
        this.label = label;
        this.enabled = enabled;
    }

    protected final void registerSettings(Setting... settings) {
    }

    public void render() {
    }

    public void onEnable() {
    }

    public void onDisable() {
    }
}
