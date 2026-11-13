package me.itsmahir.traceware.client.modules.impl.client;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import net.minecraft.util.Identifier;

@RegisterModule(name = "Capes", description = "Applies the TraceWare cape to yourself and to other users.", category = Module.Category.CLIENT, toggled = true, drawn = false)
public class CapesModule extends Module {

    public ModeSetting cape = new ModeSetting("Cape", "The cape texture to use.", "Void", new String[]{"Void", "Vex", "Heart"});

    public CapesModule() {
        addSetting(cape);
    }

    public Identifier getCapeTexture() {
        return Identifier.of(TraceWare.MOD_ID, "textures/capes/" + cape.getValue().toLowerCase() + ".png");
    }
}