package grim.game;

public class GameOptions {
    private boolean hideGui;
    private boolean debugHud;
    private float gamma = 1.0f;
    private int fov = 70;

    public boolean isHideGui() {
        return hideGui;
    }

    public void setHideGui(boolean hideGui) {
        this.hideGui = hideGui;
    }

    public boolean isDebugHud() {
        return debugHud;
    }

    public void setDebugHud(boolean debugHud) {
        this.debugHud = debugHud;
    }

    public float getGamma() {
        return gamma;
    }

    public void setGamma(float gamma) {
        this.gamma = gamma;
    }

    public int getFov() {
        return fov;
    }

    public void setFov(int fov) {
        this.fov = fov;
    }
}
