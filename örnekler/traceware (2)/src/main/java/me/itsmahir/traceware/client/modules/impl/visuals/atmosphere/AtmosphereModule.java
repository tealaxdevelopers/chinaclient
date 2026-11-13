package me.itsmahir.traceware.client.modules.impl.visuals.atmosphere;

import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.ColorSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;

import java.awt.*;

@RegisterModule(name = "Atmosphere", description = "Modifies the world's atmosphere, such as time and sky.", category = Module.Category.VISUALS)
public class AtmosphereModule extends Module {

    public BooleanSetting modifyTime = new BooleanSetting("ModifyTime", "Modifies the world's time.", true);
    public NumberSetting time = new NumberSetting("Time", "The time that the world will be set to.", new BooleanSetting.Visibility(modifyTime, true), 200, -200, 200);
    public BooleanSetting modifySky = new BooleanSetting("ModifySky", "Modifies the sky rendering.", false);
    public ModeSetting skyMode = new ModeSetting("SkyMode", "The sky rendering mode.", new BooleanSetting.Visibility(modifySky, true), "Vanilla", new String[]{"Vanilla", "Custom"});
    public ModeSetting customSkyMode = new ModeSetting("CustomSky", "The custom sky shader to use.", new ModeSetting.Visibility(skyMode, "Custom"), "Nebula", new String[]{"Nebula", "Smoke"});
    public NumberSetting intensity = new NumberSetting("Intensity", "The intensity of the sky shader.", new ModeSetting.Visibility(skyMode, "Custom"), 1.0f, 0.0f, 10.0f);
    public NumberSetting speed = new NumberSetting("Speed", "The speed of the sky shader animation.", new ModeSetting.Visibility(skyMode, "Custom"), 1.0f, 0.0f, 5.0f);
    public ColorSetting skyTint = new ColorSetting("SkyTint", "The tint of the sky shader.", new ModeSetting.Visibility(skyMode, "Custom"), new ColorSetting.Color(new Color(255, 255, 255), false, false));
}