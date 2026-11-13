 
















package net.minecraft.client.gui.components;

import a.Li;
import a.TV;
import a.UR;
import a._P;
import a.ia;
import b.b;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.BossEvent;

public class BossHealthOverlay {
    private static final int BAR_WIDTH = 182;
    private static final int BAR_HEIGHT = 5;
    private static final Identifier[] BAR_BACKGROUND_SPRITES = new Identifier[]{Identifier.withDefaultNamespace((String)"boss_bar/pink_background"), Identifier.withDefaultNamespace((String)"boss_bar/blue_background"), Identifier.withDefaultNamespace((String)"boss_bar/red_background"), Identifier.withDefaultNamespace((String)"boss_bar/green_background"), Identifier.withDefaultNamespace((String)"boss_bar/yellow_background"), Identifier.withDefaultNamespace((String)"boss_bar/purple_background"), Identifier.withDefaultNamespace((String)"boss_bar/white_background")};
    private static final Identifier[] BAR_PROGRESS_SPRITES = new Identifier[]{Identifier.withDefaultNamespace((String)"boss_bar/pink_progress"), Identifier.withDefaultNamespace((String)"boss_bar/blue_progress"), Identifier.withDefaultNamespace((String)"boss_bar/red_progress"), Identifier.withDefaultNamespace((String)"boss_bar/green_progress"), Identifier.withDefaultNamespace((String)"boss_bar/yellow_progress"), Identifier.withDefaultNamespace((String)"boss_bar/purple_progress"), Identifier.withDefaultNamespace((String)"boss_bar/white_progress")};
    private static final Identifier[] OVERLAY_BACKGROUND_SPRITES = new Identifier[]{Identifier.withDefaultNamespace((String)"boss_bar/notched_6_background"), Identifier.withDefaultNamespace((String)"boss_bar/notched_10_background"), Identifier.withDefaultNamespace((String)"boss_bar/notched_12_background"), Identifier.withDefaultNamespace((String)"boss_bar/notched_20_background")};
    private static final Identifier[] OVERLAY_PROGRESS_SPRITES = new Identifier[]{Identifier.withDefaultNamespace((String)"boss_bar/notched_6_progress"), Identifier.withDefaultNamespace((String)"boss_bar/notched_10_progress"), Identifier.withDefaultNamespace((String)"boss_bar/notched_12_progress"), Identifier.withDefaultNamespace((String)"boss_bar/notched_20_progress")};
    private final Minecraft minecraft;
    private final Map<UUID, LerpingBossEvent> events = Maps.newLinkedHashMap();

    public BossHealthOverlay(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void reset() {
        this.events.clear();
    }

    public void update(ClientboundBossEventPacket clientboundBossEventPacket) {
        clientboundBossEventPacket.dispatch((ClientboundBossEventPacket.Handler)new  );
    }

    public boolean shouldPlayMusic() {
        if (!this.events.isEmpty()) {
            for (BossEvent bossEvent : this.events.values()) {
                if (!bossEvent.shouldPlayBossMusic()) continue;
                return true;
            }
        }
        return false;
    }

    public void extractRenderState(GuiGraphicsExtractor guiGraphicsExtractor) {
        int n;
        float f;
        b b2 = new b(true);
        boolean bl = false;
        for (LerpingBossEvent lerpingBossEvent : this.events.values()) {
            if (!TV.B((String)lerpingBossEvent.getName().getString())) continue;
            bl = true;
            break;
        }
        UR uR = Li.L();
        if (bl && uR != null && uR.M()) {
            b2.c(true);
        }
        if (b2.a()) {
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
        UR uR2 = Li.L();
        float f2 = f = uR2 == null ? 0.0f : uR2.P();
        if (f <= 0.0f) {
            n = n3;
        } else {
            float f3 = (float)ia.N().J().s() / _P.x().h();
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

    public boolean shouldDarkenScreen() {
        if (!this.events.isEmpty()) {
            for (BossEvent bossEvent : this.events.values()) {
                if (!bossEvent.shouldDarkenScreen()) continue;
                return true;
            }
        }
        return false;
    }

    public boolean shouldCreateWorldFog() {
        if (!this.events.isEmpty()) {
            for (BossEvent bossEvent : this.events.values()) {
                if (!bossEvent.shouldCreateWorldFog()) continue;
                return true;
            }
        }
        return false;
    }

    private void extractBar(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, BossEvent bossEvent, int n3, Identifier[] identifierArray, Identifier[] identifierArray2) {
        guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, identifierArray[bossEvent.getColor().ordinal()], 182, 5, 0, 0, n, n2, n3, 5);
        if (bossEvent.getOverlay() != BossEvent.BossBarOverlay.PROGRESS) {
            guiGraphicsExtractor.blitSprite(RenderPipelines.GUI_TEXTURED, identifierArray2[bossEvent.getOverlay().ordinal() - 1], 182, 5, 0, 0, n, n2, n3, 5);
        }
    }

    private void extractBar(GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, BossEvent bossEvent) {
        this.extractBar(guiGraphicsExtractor, n, n2, bossEvent, 182, BAR_BACKGROUND_SPRITES, OVERLAY_BACKGROUND_SPRITES);
        int n3 = Mth.lerpDiscrete((float)bossEvent.getProgress(), (int)0, (int)182);
        if (n3 > 0) {
            this.extractBar(guiGraphicsExtractor, n, n2, bossEvent, n3, BAR_PROGRESS_SPRITES, OVERLAY_PROGRESS_SPRITES);
        }
    }
}
