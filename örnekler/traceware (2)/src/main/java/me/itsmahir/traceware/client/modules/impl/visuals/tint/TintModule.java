package me.itsmahir.traceware.client.modules.impl.visuals.tint;

import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.ColorSetting;

import java.awt.*;

@RegisterModule(name = "Tint", description = "Tints sky and block lighting in the lightmap.", category = Module.Category.VISUALS)
public class TintModule extends Module {

    public ColorSetting tintColor = new ColorSetting("TintColor", "The color to tint the lightmap with.", new ColorSetting.Color(new Color(255, 255, 255), false, false));
}