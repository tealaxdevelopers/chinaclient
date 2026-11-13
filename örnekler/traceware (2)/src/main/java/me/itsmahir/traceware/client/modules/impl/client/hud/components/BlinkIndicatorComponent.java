package me.itsmahir.traceware.client.modules.impl.client.hud.components;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.impl.render.RenderOverlayEvent;
import me.itsmahir.traceware.client.modules.impl.client.hud.HUDModule;
import me.itsmahir.traceware.client.modules.impl.client.hud.IHudComponent;
import me.itsmahir.traceware.client.modules.impl.movement.BlinkModule;

import static me.itsmahir.traceware.api.utils.IMinecraft.mc;

public class BlinkIndicatorComponent implements IHudComponent {

    @Override
    public void onTick(HUDModule hud) {}

    @Override
    public void onRender(HUDModule hud, RenderOverlayEvent event) {
        if (mc.player == null) return;

        BlinkModule blink = TraceWare.MODULE_MANAGER.getModule(BlinkModule.class);
        if (blink == null || !blink.isToggled() || !hud.blinkIndicator.getValue()) return;

        String text = "Currently Blinked";
        float textWidth = TraceWare.FONT_MANAGER.getWidth(text);
        float x = mc.getWindow().getScaledWidth() / 2.0f - textWidth / 2.0f;
        float y = mc.getWindow().getScaledHeight() / 2.0f - 20;

        hud.drawText(event.getContext(), text, x, y);
    }
}