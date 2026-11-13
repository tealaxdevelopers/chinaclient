 

















package grim.mixins;

import a.TV;
import a.UR;
import a.ia;
import grim.mixin.Mixin;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.BossEvent;

@Mixin(target = "net.minecraft.client.gui.components.BossHealthOverlay")
public abstract class BossHealthOverlayMixin {
    
    
    public void extractRenderState(GuiGraphicsExtractor guiGraphicsExtractor) {
        int n;
        float f;
        CancellableEvent event = new CancellableEvent(true);
        boolean bl = false;
        for (LerpingBossEvent lerpingBossEvent : this.events.values()) {
            if (!TV.B((String)lerpingBossEvent.getName().getString())) continue;
            bl = true;
            break;
        }
        UR uR = HookBridge.L();
        if (bl && uR != null && uR.M()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        if (this.events.isEmpty()) {
            return;
        }
        guiGraphicsExtractor.nextStratum();
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("bossHealth");
        int n2 = guiGraphicsExtractor.guiWidth();
        int n3 = 12;
        UR uR2 = HookBridge.L();
        float f2 = f = uR2 == null ? 0.0f : uR2.P();
        if (f <= 0.0f) {
            n = n3;
        } else {
            float f3 = (float)ia.N().J().s() / GrimBridge.x().h();
            float f4 = (float)guiGraphicsExtractor.guiWidth() / f3;
            n = n3 + (int)Math.ceil(f * f4);
        }
        int n4 = n;
        for (LerpingBossEvent lerpingBossEvent : this.events.values()) {
            int n5 = n2 / 2 - 91;
            int n6 = n4;
            this.extractBar(guiGraphicsExtractor, n5, n6, (BossEvent)lerpingBossEvent);
            Component component = lerpingBossEvent.getName();
            int n7 = this.minecraft.font.width((FormattedText)component);
            int n8 = n2 / 2 - n7 / 2;
            int n9 = n6 - 9;
            guiGraphicsExtractor.text(this.minecraft.font, component, n8, n9, -1);
            Objects.requireNonNull(this.minecraft.font);
            if ((n4 += 10 + 9) < guiGraphicsExtractor.guiHeight() / 3) continue;
            break;
        }
        profilerFiller.pop();
    }

}
