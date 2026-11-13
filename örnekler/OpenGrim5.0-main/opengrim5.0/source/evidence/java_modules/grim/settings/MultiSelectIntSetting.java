package grim.settings;

public class MultiSelectIntSetting extends Setting {
    public MultiSelectIntSetting(String label, int... values) { super(label); }

    public MultiSelectIntSetting(Setting parent, String label, int... values) { super(parent, label); }
}
