package grim.settings;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

public class MultiSelectIntSetting extends Setting {
    private final Set<Integer> selected = new LinkedHashSet<>();

    public MultiSelectIntSetting(String label, int... values) {
        this(null, label, values);
    }

    public MultiSelectIntSetting(Setting parent, String label, int... values) {
        super(parent, label);
        for (int value : values) {
            selected.add(value);
        }
    }

    public boolean isEnabled(int value) {
        return selected.contains(value);
    }

    public void set(int value, boolean enabled) {
        if (enabled) {
            selected.add(value);
        } else {
            selected.remove(value);
        }
    }

    public Collection<Integer> getSelected() {
        return selected;
    }
}
