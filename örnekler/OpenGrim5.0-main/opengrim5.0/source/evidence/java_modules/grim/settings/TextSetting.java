package grim.settings;

public class TextSetting extends Setting {
    private final String defaultValue;
    private String value;

    public TextSetting(String label, String def) {
        this(null, label, def);
    }

    public TextSetting(Setting parent, String label, String def) {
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
