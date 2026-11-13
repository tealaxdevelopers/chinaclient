package me.itsmahir.traceware.client.modules.impl.miscellaneous;

import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.StringSetting;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;

@RegisterModule(name = "AutoRespawn", description = "Makes it so that you respawn immediately after dying.", category = Module.Category.MISCELLANEOUS)
public class AutoRespawnModule extends Module {

    public BooleanSetting autoKit = new BooleanSetting("AutoKit", "Automatically sends a /kit command after respawn.", false);
    public StringSetting kitName = new StringSetting("Name", "The kit name to request.", new BooleanSetting.Visibility(autoKit, true), "");
}