package me.itsmahir.traceware.client.modules.impl.client.optimizations.components;

import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.client.modules.impl.client.optimizations.OptimizationsModule;

public class MouseFixComponent extends OptimizationsComponent {

    public BooleanSetting customDebounce;

    public MouseFixComponent(OptimizationsModule module) {
        super(module, "MouseFix", "The category containing all settings related to MouseFix.");

        CategorySetting.Visibility vis = new CategorySetting.Visibility(category);

        customDebounce = new BooleanSetting("MouseFix CustomDebounce", "CustomDebounce", "Implements a custom debounce timer on mouse inputs.", vis, true);

        module.addSetting(customDebounce);
    }
}