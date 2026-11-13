package me.itsmahir.traceware.client.modules.impl.miscellaneous;

import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.WhitelistSetting;

@RegisterModule(name = "SoundBlocker", description = "Cancels the specified sounds from playing.",
    category = Module.Category.MISCELLANEOUS)
public class SoundBlockerModule extends Module {

    public WhitelistSetting sounds = new WhitelistSetting("Sounds", "The sounds that will be cancelled from playing.", WhitelistSetting.Type.SOUNDS);
}