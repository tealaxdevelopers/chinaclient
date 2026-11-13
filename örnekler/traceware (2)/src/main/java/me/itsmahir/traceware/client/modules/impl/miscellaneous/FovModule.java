package me.itsmahir.traceware.client.modules.impl.miscellaneous;

import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;

@RegisterModule(name = "Fov", description = "Gives you more customizability for the games FOV.", category = Module.Category.MISCELLANEOUS)
public class FovModule extends Module {

    public NumberSetting fov = new NumberSetting("FOV", "The FOV you want to use.", 120, 50, 150);
    public BooleanSetting items = new BooleanSetting("Items", "Modify items FOV as well.", false);

    @Override
    public String getMetaData() {
        return fov.getValue().intValue() + "";
    }
}