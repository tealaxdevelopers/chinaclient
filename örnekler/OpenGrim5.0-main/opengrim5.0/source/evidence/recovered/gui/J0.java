 













package a;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

record J0(Q8 UF, GuiGraphicsExtractor aH, int oj, int of, DeltaTracker jQ)
implements Runnable {

    @Override
    public void run() {
        this.UF.extractRenderState(this.aH, this.oj, this.of,
                this.jQ.getGameTimeDeltaPartialTick(true));
    }
}

 




