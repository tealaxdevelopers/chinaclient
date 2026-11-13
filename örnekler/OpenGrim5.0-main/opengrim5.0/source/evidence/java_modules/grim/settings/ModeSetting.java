package grim.settings;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting {
    private final String defaultValue;
    private final List<String> options;
    private String value;

    public ModeSetting(String label, String def, String... options) {
        this(null, label, def, options);
    }

    public ModeSetting(Setting parent, String label, String def, String... options) {
        super(parent, label);
        this.defaultValue = def;
        this.options = List.copyOf(Arrays.asList(options));
        this.value = def;
    }

    public String get() {
        return value;
    }

    public boolean is(String option) {
        return value.equalsIgnoreCase(option);
    }

    public void set(String value) {
        if (options.isEmpty() || options.contains(value)) {
            this.value = value;
        }
    }

    public List<String> getOptions() {
        return options;
    }

    public String getDefault() {
        return defaultValue;
    }
}
