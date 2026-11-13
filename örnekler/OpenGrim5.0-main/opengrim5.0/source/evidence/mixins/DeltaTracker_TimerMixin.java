 

















package grim.mixins;

import a.aD;
import grim.mixin.Mixin;

@Mixin(target = "net.minecraft.client.DeltaTracker$Timer")
public abstract class DeltaTracker_TimerMixin {
    
    
    public int advanceGameTime(long l) {
        this.deltaTicks = (float)(l - this.lastMs) / this.targetMsptProvider.apply(this.msPerTick);
        CancellableEvent event = new CancellableEvent(false);
        float f = aD.g();
        if (f > 0.0f) {
            this.deltaTicks *= f;
        }
        this.lastMs = l;
        event = new CancellableEvent(false);
        f = aD.g();
        if (f > 0.0f) {
            this.deltaTicks *= f;
        }
        this.deltaTickResidual += this.deltaTicks;
        int n = (int)this.deltaTickResidual;
        this.deltaTickResidual -= (float)n;
        return n;
    }

}
