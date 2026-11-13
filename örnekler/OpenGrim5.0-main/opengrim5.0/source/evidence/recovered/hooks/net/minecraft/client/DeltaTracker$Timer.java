 
















package net.minecraft.client;

import a.aD;
import b.b;
import it.unimi.dsi.fastutil.floats.FloatUnaryOperator;

public class DeltaTracker$Timer
implements DeltaTracker {
    private float deltaTicks;
    private float deltaTickResidual;
    private float realtimeDeltaTicks;
    private float pausedDeltaTickResidual;
    private long lastMs;
    private long lastUiMs;
    private final float msPerTick;
    private final FloatUnaryOperator targetMsptProvider;
    private boolean paused;
    private boolean frozen;

    public DeltaTracker$Timer(float f, long l, FloatUnaryOperator floatUnaryOperator) {
        this.msPerTick = 1000.0f / f;
        this.lastUiMs = this.lastMs = l;
        this.targetMsptProvider = floatUnaryOperator;
    }

    private void pause() {
        if (!this.paused) {
            this.pausedDeltaTickResidual = this.deltaTickResidual;
        }
        this.paused = true;
    }

    public int advanceGameTime(long l) {
        this.deltaTicks = (float)(l - this.lastMs) / this.targetMsptProvider.apply(this.msPerTick);
        b b2 = new b(false);
        float f = aD.g();
        if (f > 0.0f) {
            this.deltaTicks *= f;
        }
        this.lastMs = l;
        b2 = new b(false);
        f = aD.g();
        if (f > 0.0f) {
            this.deltaTicks *= f;
        }
        this.deltaTickResidual += this.deltaTicks;
        int n = (int)this.deltaTickResidual;
        this.deltaTickResidual -= (float)n;
        return n;
    }

    public void updateFrozenState(boolean bl) {
        this.frozen = bl;
    }

    public void advanceRealTime(long l) {
        this.realtimeDeltaTicks = (float)(l - this.lastUiMs) / this.msPerTick;
        this.lastUiMs = l;
    }

    public void updatePauseState(boolean bl) {
        if (bl) {
            this.pause();
        } else {
            this.unPause();
        }
    }

    public float getGameTimeDeltaPartialTick(boolean bl) {
        if (!bl && this.frozen) {
            return 1.0f;
        }
        return this.paused ? this.pausedDeltaTickResidual : this.deltaTickResidual;
    }

    private void unPause() {
        if (this.paused) {
            this.deltaTickResidual = this.pausedDeltaTickResidual;
        }
        this.paused = false;
    }

    public float getGameTimeDeltaTicks() {
        return this.deltaTicks;
    }

    public float getRealtimeDeltaTicks() {
        if (this.realtimeDeltaTicks > 7.0f) {
            return 0.5f;
        }
        return this.realtimeDeltaTicks;
    }
}
