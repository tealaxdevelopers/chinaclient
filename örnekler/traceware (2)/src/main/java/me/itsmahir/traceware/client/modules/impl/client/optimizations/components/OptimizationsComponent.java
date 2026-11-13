package me.itsmahir.traceware.client.modules.impl.client.optimizations.components;

import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.client.modules.impl.client.optimizations.OptimizationsModule;

public abstract class OptimizationsComponent {

    protected final OptimizationsModule module;
    protected final CategorySetting category;
    protected final BooleanSetting enabled;

    public OptimizationsComponent(OptimizationsModule module, String name, String desc) {
        this.module = module;
        this.category = new CategorySetting(name, desc);
        this.enabled = new BooleanSetting(name + " Enabled", "Enabled", "Whether the " + name + " optimization component is enabled.", new CategorySetting.Visibility(category), false);
        module.addSetting(category);
        module.addSetting(enabled);
    }

    public boolean isEnabled() {
        return enabled.getValue();
    }

    public void onTick(TickEvent event) {}
    public void onPacketReceive(PacketReceiveEvent event) {}
    public String getMetaData() { return ""; }
}