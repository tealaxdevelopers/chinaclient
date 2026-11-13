 














package grim.gui;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

record ScreenRenderTask(MinecraftScreenAdapter UF, GuiGraphicsExtractor aH, int oj, int of, DeltaTracker jQ)
implements Runnable {

    @Override
    public void run() {
        this.UF.extractRenderState(this.aH, this.oj, this.of,
                this.jQ.getGameTimeDeltaPartialTick(true));
    }
}

 




