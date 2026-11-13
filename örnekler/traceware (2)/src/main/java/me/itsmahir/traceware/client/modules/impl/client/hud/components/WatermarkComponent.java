package me.itsmahir.traceware.client.modules.impl.client.hud.components;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.impl.render.RenderOverlayEvent;
import me.itsmahir.traceware.api.utils.text.FormattingUtils;
import me.itsmahir.traceware.client.modules.impl.client.hud.HUDModule;
import me.itsmahir.traceware.client.modules.impl.client.hud.IHudComponent;
import net.minecraft.util.Formatting;

import java.awt.*;

import static me.itsmahir.traceware.api.utils.IMinecraft.mc;

public class WatermarkComponent implements IHudComponent {

    @Override
    public void onTick(HUDModule hud) {}

    @Override
    public void onRender(HUDModule hud, RenderOverlayEvent event) {
        if (mc.player == null) return;

        if (hud.watermark.getValue()) {
            String text = hud.watermarkText.getValue() + (hud.watermarkVersion.getValue() ? (hud.watermarkSync.getValue() ? "" : hud.inversion.getValue() ? Formatting.GRAY : Formatting.WHITE) + " v" + TraceWare.MOD_VERSION + (hud.watermarkMinecraftVersion.getValue() ? "-mc" + TraceWare.MINECRAFT_VERSION : "") + (hud.watermarkRevision.getValue() ? "+" + TraceWare.GIT_REVISION + "." + TraceWare.GIT_HASH : "") : "");
            hud.drawText(event.getContext(), text, 2, 2);
        }

        if (hud.uptime.getValue()) {
            String[] hms = FormattingUtils.formatSeconds((System.currentTimeMillis() - TraceWare.UPTIME) / 1000);
            hud.drawText(event.getContext(), "Uptime " + Formatting.WHITE + hms[0] + ":" + hms[1] + ":" + hms[2], 2, 2 + (hud.watermark.getValue() ? TraceWare.FONT_MANAGER.getHeight() : 0), hud.informationSync.getValue() ? null : new Color(170, 170, 170));
        }

        if (hud.welcomer.getValue()) {
            String text = hud.welcomerText.getValue().replace("[username]", (hud.welcomerSync.getValue() ? "" : hud.inversion.getValue() ? Formatting.GRAY : Formatting.WHITE) + mc.player.getName().getString() + Formatting.RESET);
            hud.drawText(event.getContext(), text, mc.getWindow().getScaledWidth() / 2.0f - TraceWare.FONT_MANAGER.getWidth(text) / 2.0f, 6);
        }
    }
}