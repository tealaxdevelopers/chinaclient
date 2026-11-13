package me.itsmahir.traceware.client.modules.impl.visuals.esp.components;

import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderWorldEvent;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.client.modules.impl.visuals.esp.ESPModule;
import net.minecraft.client.MinecraftClient;

public abstract class ESPComponent {

    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    protected final ESPModule module;
    protected final CategorySetting category;
    protected final BooleanSetting enabled;

    public ESPComponent(ESPModule module, String categoryName, String categoryDescription) {
        this.module = module;
        this.category = new CategorySetting(categoryName, categoryDescription);
        this.enabled = new BooleanSetting(categoryName + " Enabled", "Enabled", "Whether the " + categoryName + " ESP component is enabled.", new CategorySetting.Visibility(category), false);
        module.addSetting(category);
        module.addSetting(enabled);
    }

    public boolean isEnabled() {
        return enabled.getValue();
    }

    public int getCount() {
        return 0;
    }

    protected boolean getNull() {
        return mc == null || mc.player == null || mc.world == null;
    }

    public void onTick(TickEvent event) {}

    public void onRenderWorld(RenderWorldEvent event) {}

    public void onPacketReceive(PacketReceiveEvent event) {}
}