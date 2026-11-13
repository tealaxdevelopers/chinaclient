package me.itsmahir.traceware.client.modules.impl.client.optimizations;

import lombok.Getter;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.client.modules.impl.client.optimizations.components.FastLatencyComponent;
import me.itsmahir.traceware.client.modules.impl.client.optimizations.components.MouseFixComponent;
import me.itsmahir.traceware.client.modules.impl.client.optimizations.components.NoSoundLagComponent;
import me.itsmahir.traceware.client.modules.impl.client.optimizations.components.UnfocusedFPSComponent;

@Getter
@RegisterModule(name = "Optimization", description = "Provides various client optimizations.", category = Module.Category.CLIENT, persistent = true, drawn = false)
public class OptimizationsModule extends Module {

    private final FastLatencyComponent fastLatencyComponent;
    private final NoSoundLagComponent noSoundLagComponent;
    private final MouseFixComponent mouseFixComponent;
    private final UnfocusedFPSComponent unfocusedFPSComponent;

    public OptimizationsModule() {
        fastLatencyComponent = new FastLatencyComponent(this);
        noSoundLagComponent = new NoSoundLagComponent(this);
        mouseFixComponent = new MouseFixComponent(this);
        unfocusedFPSComponent = new UnfocusedFPSComponent(this);
    }

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (fastLatencyComponent.isEnabled()) fastLatencyComponent.onTick(event);
    }

    @SubscribeEvent
    public void onPacketReceive(PacketReceiveEvent event) {
        if (fastLatencyComponent.isEnabled()) fastLatencyComponent.onPacketReceive(event);
        if (noSoundLagComponent.isEnabled()) noSoundLagComponent.onPacketReceive(event);
    }

    @Override
    public String getMetaData() {
        if (fastLatencyComponent.isEnabled()) {
            return fastLatencyComponent.getMetaData();
        }
        if (unfocusedFPSComponent.isEnabled()) {
            return unfocusedFPSComponent.getMetaData();
        }
        return "";
    }
}