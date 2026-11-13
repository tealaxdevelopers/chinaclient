package me.itsmahir.traceware.client.modules.impl.player.silentuse.components;

import me.itsmahir.traceware.api.settings.impl.BindSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.client.modules.impl.player.silentuse.SilentUseModule;

public abstract class SilentUseComponent {

    protected final SilentUseModule module;
    protected final CategorySetting category;
    protected final BindSetting bind;

    public SilentUseComponent(SilentUseModule module, String name, String desc, int defaultBind) {
        this.module = module;
        this.category = new CategorySetting(name, desc);
        this.bind = new BindSetting(name + " Bind", "Bind", "The keybind to trigger " + name + ".", new CategorySetting.Visibility(category), defaultBind);
        module.addSetting(category);
        module.addSetting(bind);
    }

    public int getBind() {
        return bind.getValue();
    }

    public void trigger() {}
}