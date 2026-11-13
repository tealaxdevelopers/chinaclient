package me.itsmahir.traceware.client.modules.impl.miscellaneous;

import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.StringSetting;

@RegisterModule(name = "NameHider", description = "Hides your current in game name.", category = Module.Category.MISCELLANEOUS)
public class NameHiderModule extends Module {

    public StringSetting name = new StringSetting("Name", "The name to use as a replacement.", "TraceWare");
}