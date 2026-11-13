package me.itsmahir.traceware.client.modules.impl.visuals;

import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;

@RegisterModule(name = "Aspect", description = "Modifies the game's aspect ratio.", category = Module.Category.VISUALS)
public class AspectModule extends Module {

    public NumberSetting ratio = new NumberSetting("Ratio", "The aspect ratio that will be applied to the game's rendering.", 1.78f, 0.0f, 5.0f);

    @Override
    public String getMetaData() {
        return String.valueOf(ratio.getValue().floatValue());
    }
}