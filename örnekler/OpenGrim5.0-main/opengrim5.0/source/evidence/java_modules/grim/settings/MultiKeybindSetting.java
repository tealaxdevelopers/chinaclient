package grim.settings;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class MultiKeybindSetting extends Setting {
    private final List<String> options;
    private final Set<String> selected = new LinkedHashSet<>();

    public MultiKeybindSetting(String label, String... options) {
        this(null, label, options);
    }

    public MultiKeybindSetting(Setting parent, String label, String... options) {
        super(parent, label);
        this.options = List.of(options);
        this.selected.addAll(this.options);
    }

    public boolean isEnabled(String option) {
        return selected.contains(option);
    }

    public void set(String option, boolean enabled) {
        if (enabled) {
            selected.add(option);
        } else {
            selected.remove(option);
        }
    }

    public Collection<String> getSelected() {
        return selected;
    }

    public List<String> getOptions() {
        return options;
    }
}
