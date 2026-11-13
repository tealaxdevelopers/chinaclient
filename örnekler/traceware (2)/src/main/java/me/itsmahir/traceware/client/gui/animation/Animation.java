package me.itsmahir.traceware.client.gui.animation;

public class Animation {

    private final Easing easing;
    private float length;
    private long last;
    private boolean state;

    public Animation(float length) {
        this(false, length);
    }

    public Animation(boolean initial, float length) {
        this(initial, length, Easing.LINEAR);
    }

    public Animation(boolean initial, float length, Easing easing) {
        this.length = length;
        this.state = initial;
        this.easing = easing;
        if (initial) this.last = System.currentTimeMillis();
    }

    public void setState(boolean state) {
        last = (long) (!state
                ? System.currentTimeMillis() - ((1 - getLinearFactor()) * length)
                : System.currentTimeMillis() - (getLinearFactor() * length));
        this.state = state;
    }

    public boolean getState() {
        return state;
    }

    public double getFactor() {
        return easing.ease(getLinearFactor());
    }

    public double getLinearFactor() {
        return state
                ? clamp((System.currentTimeMillis() - last) / length)
                : clamp(1 - (System.currentTimeMillis() - last) / length);
    }

    private double clamp(double in) {
        return in < 0 ? 0 : Math.min(in, 1);
    }

    public double getLength() {
        return length;
    }

    public void setLength(float length) {
        this.length = length;
    }

    public boolean isFinished() {
        return (!getState() && getFactor() == 0.0) || (getState() && getFactor() == 1.0);
    }

    public void reset() {
        last = System.currentTimeMillis();
    }
}
