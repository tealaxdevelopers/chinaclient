package me.itsmahir.traceware.client.modules.impl.visuals.esp;

import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderWorldEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.client.modules.impl.visuals.esp.components.EntityESPComponent;
import me.itsmahir.traceware.client.modules.impl.visuals.esp.components.HoleESPComponent;
import me.itsmahir.traceware.client.modules.impl.visuals.esp.components.PhaseESPComponent;
import me.itsmahir.traceware.client.modules.impl.visuals.esp.components.TextESPComponent;
import me.itsmahir.traceware.client.modules.impl.visuals.esp.components.VoidESPComponent;

@RegisterModule(name = "ESP", description = "Renders ESP on various entities and blocks in the world.", category = Module.Category.VISUALS)
public class ESPModule extends Module {

    private final EntityESPComponent entityComponent;
    private final HoleESPComponent holeComponent;
    private final PhaseESPComponent phaseComponent;
    private final TextESPComponent textComponent;
    private final VoidESPComponent voidComponent;

    public ESPModule() {
        entityComponent = new EntityESPComponent(this);
        holeComponent = new HoleESPComponent(this);
        phaseComponent = new PhaseESPComponent(this);
        textComponent = new TextESPComponent(this);
        voidComponent = new VoidESPComponent(this);
    }

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (mc.world == null) return;

        if (entityComponent.isEnabled()) entityComponent.onTick(event);
        if (holeComponent.isEnabled()) holeComponent.onTick(event);
        if (phaseComponent.isEnabled()) phaseComponent.onTick(event);
        if (textComponent.isEnabled()) textComponent.onTick(event);
        if (voidComponent.isEnabled()) voidComponent.onTick(event);
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null) return;

        if (entityComponent.isEnabled()) entityComponent.onRenderWorld(event);
        if (holeComponent.isEnabled()) holeComponent.onRenderWorld(event);
        if (phaseComponent.isEnabled()) phaseComponent.onRenderWorld(event);
        if (textComponent.isEnabled()) textComponent.onRenderWorld(event);
        if (voidComponent.isEnabled()) voidComponent.onRenderWorld(event);
    }

    @SubscribeEvent
    public void onPacketReceive(PacketReceiveEvent event) {
        if (mc.world == null) return;

        if (textComponent.isEnabled()) textComponent.onPacketReceive(event);
    }

    @Override
    public String getMetaData() {
        int count = 0;
        if (entityComponent.isEnabled()) count += entityComponent.getCount();
        if (holeComponent.isEnabled()) count += holeComponent.getCount();
        if (phaseComponent.isEnabled()) count += phaseComponent.getCount();
        if (voidComponent.isEnabled()) count += voidComponent.getCount();
        return String.valueOf(count);
    }
}