package grim.settings;

public class BoolSetting extends Setting {
    private final boolean defaultValue;
    private boolean value;

    public BoolSetting(String label, boolean def) {
        this(null, label, def);
    }

    public BoolSetting(Setting parent, String label, boolean def) {
        super(parent, label);
        this.defaultValue = def;
        this.value = def;
    }

    public boolean get() {
        return value;
    }

    public void set(boolean value) {
        this.value = value;
    }

    public boolean getDefault() {
        return defaultValue;
    }
}
