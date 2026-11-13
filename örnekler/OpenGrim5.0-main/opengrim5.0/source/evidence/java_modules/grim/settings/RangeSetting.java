package grim.settings;

public class RangeSetting extends Setting {
    private final double defaultMin;
    private final double defaultMax;
    private final double min;
    private final double max;
    private final double step;
    private double low;
    private double high;

    public RangeSetting(String label, double min, double max, double step) {
        this(null, label, min, max, step);
    }

    public RangeSetting(Setting parent, String label, double min, double max, double step) {
        super(parent, label);
        this.defaultMin = min;
        this.defaultMax = max;
        this.min = min;
        this.max = max;
        this.step = step;
        this.low = min;
        this.high = max;
    }

    public RangeSetting(String label, double low, double high, double min, double max, double step) {
        this(null, label, low, high, min, max, step);
    }

    public RangeSetting(Setting parent, String label, double low, double high, double min, double max, double step) {
        super(parent, label);
        this.defaultMin = low;
        this.defaultMax = high;
        this.min = min;
        this.max = max;
        this.step = step;
        this.low = low;
        this.high = high;
    }

    public double getLow() {
        return low;
    }

    public double getHigh() {
        return high;
    }

    public float getLowFloat() {
        return (float) low;
    }

    public float getHighFloat() {
        return (float) high;
    }

    public void setLow(double low) {
        this.low = Math.max(min, Math.min(high, low));
    }

    public void setHigh(double high) {
        this.high = Math.max(low, Math.min(max, high));
    }

    public double getDefaultLow() {
        return defaultMin;
    }

    public double getDefaultHigh() {
        return defaultMax;
    }
}
