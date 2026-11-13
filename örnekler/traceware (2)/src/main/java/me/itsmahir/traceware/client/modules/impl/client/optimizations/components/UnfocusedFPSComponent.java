package me.itsmahir.traceware.client.modules.impl.client.optimizations.components;

import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.client.modules.impl.client.optimizations.OptimizationsModule;

public class UnfocusedFPSComponent extends OptimizationsComponent {

    public NumberSetting limit;

    public UnfocusedFPSComponent(OptimizationsModule module) {
        super(module, "UnfocusedFPS", "The category containing all settings related to UnfocusedFPS.");

        CategorySetting.Visibility vis = new CategorySetting.Visibility(category);

        limit = new NumberSetting("UnfocusedFPS Limit", "Limit", "The FPS limit that will be enforced once the game is out of focus.", vis, 30, 10, 60);

        module.addSetting(limit);
    }

    @Override
    public String getMetaData() {
        return String.valueOf(limit.getValue().intValue());
    }
}