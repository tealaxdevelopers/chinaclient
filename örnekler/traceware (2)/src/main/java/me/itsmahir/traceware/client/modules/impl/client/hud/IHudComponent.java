package me.itsmahir.traceware.client.modules.impl.client.hud;

import me.itsmahir.traceware.api.events.impl.render.RenderOverlayEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;

public interface IHudComponent {

    void onTick(HUDModule hud);
    void onRender(HUDModule hud, RenderOverlayEvent event);
}