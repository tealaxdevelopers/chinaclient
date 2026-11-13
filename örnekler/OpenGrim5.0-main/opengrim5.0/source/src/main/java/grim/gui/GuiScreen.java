package grim.gui;

import grim.settings.Setting;

public abstract class GuiScreen {
    public final String title;

    protected GuiScreen(String title) {
        this.title = title;
    }

    public void render() {
    }

    public void tick() {
    }
}
