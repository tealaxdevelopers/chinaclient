package me.itsmahir.traceware.client.modules.impl.client.manager.components;

import me.itsmahir.traceware.api.events.impl.input.MouseInputEvent;
import me.itsmahir.traceware.api.events.impl.misc.SettingChangeEvent;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.client.modules.impl.client.manager.ManagerModule;

public abstract class ManagerComponent {

    protected final ManagerModule module;
    protected final CategorySetting category;

    public ManagerComponent(ManagerModule module, String name, String desc) {
        this.module = module;
        this.category = new CategorySetting(name, desc);
        module.addSetting(category);
    }

    public void onSettingChange(SettingChangeEvent event) {}
    public void onMouseInput(MouseInputEvent event) {}
}