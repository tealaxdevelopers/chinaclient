package grim.util;

public class Timer {
    private long lastReset = System.currentTimeMillis();

    public void reset() {
        lastReset = System.currentTimeMillis();
    }

    public long elapsed() {
        return System.currentTimeMillis() - lastReset;
    }

    public boolean hasElapsed(long milliseconds) {
        return elapsed() >= milliseconds;
    }
}
