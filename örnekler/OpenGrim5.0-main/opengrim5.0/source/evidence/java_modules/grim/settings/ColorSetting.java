package grim.settings;

import java.awt.Color;

public class ColorSetting extends Setting {
    private final Color defaultValue;
    private Color value;

    public ColorSetting(String label, Color color) {
        this(null, label, color);
    }

    public ColorSetting(Setting parent, String label, Color color) {
        super(parent, label);
        this.defaultValue = color;
        this.value = color;
    }

    public Color get() {
        return value;
    }

    public void set(Color value) {
        this.value = value;
    }

    public Color getDefault() {
        return defaultValue;
    }
}
