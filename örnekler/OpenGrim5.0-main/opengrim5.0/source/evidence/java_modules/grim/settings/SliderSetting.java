package grim.settings;

public class SliderSetting extends Setting {
    private final double defaultValue;
    private final double min;
    private final double max;
    private final double step;
    private double value;

    public SliderSetting(String label, double def, double min, double max, double step) {
        this(null, label, def, min, max, step);
    }

    public SliderSetting(Setting parent, String label, double def, double min, double max, double step) {
        super(parent, label);
        this.defaultValue = def;
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = def;
    }

    public double get() {
        return value;
    }

    public float getFloat() {
        return (float) value;
    }

    public int getInt() {
        return (int) Math.round(value);
    }

    public void set(double value) {
        this.value = Math.max(min, Math.min(max, value));
    }

    public double getDefault() {
        return defaultValue;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getStep() {
        return step;
    }
}
