package grim.settings;

public class KeybindSetting extends Setting {
    private final String defaultValue;
    private String value;

    public KeybindSetting(String label, String def) {
        this(null, label, def);
    }

    public KeybindSetting(Setting parent, String label, String def) {
        super(parent, label);
        this.defaultValue = def;
        this.value = def;
    }

    public String get() {
        return value;
    }

    public void set(String value) {
        this.value = value;
    }

    public String getDefault() {
        return defaultValue;
    }
}
