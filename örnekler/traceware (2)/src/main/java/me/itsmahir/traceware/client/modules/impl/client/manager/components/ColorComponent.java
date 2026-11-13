package me.itsmahir.traceware.client.modules.impl.client.manager.components;

import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.ColorSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.client.modules.impl.client.manager.ManagerModule;

import java.awt.*;

public class ColorComponent extends ManagerComponent {
    
    public ModeSetting colorMode;
    public ColorSetting color;
    public ColorSetting waveColor1;
    public ColorSetting waveColor2;
    public ColorSetting triWaveColor1;
    public ColorSetting triWaveColor2;
    public ColorSetting triWaveColor3;

    public NumberSetting rainbowSpeed;
    public NumberSetting rainbowSaturation;
    public NumberSetting rainbowBrightness;

    public ColorComponent(ManagerModule module) {
        super(module, "Color", "The category containing all settings related to global colors.");

        CategorySetting.Visibility vis = new CategorySetting.Visibility(category);

        colorMode = new ModeSetting("ColorMode", "The mode for the global color.", vis, "Static", new String[]{"Static", "Rainbow", "Wave", "TriWave"});

        color = new ColorSetting("Color", "Color", "The global color that is used in sync and in most of the elements.", new ModeSetting.Visibility(colorMode, "Static"), new ColorSetting.Color(new Color(255, 255, 255), false, false));

        waveColor1 = new ColorSetting("WaveColor1", "Color 1", "The first color for the wave mode.", new ModeSetting.Visibility(colorMode, "Wave"), new ColorSetting.Color(new Color(255, 0, 0), false, false));
        waveColor2 = new ColorSetting("WaveColor2", "Color 2", "The second color for the wave mode.", new ModeSetting.Visibility(colorMode, "Wave"), new ColorSetting.Color(new Color(0, 0, 255), false, false));

        triWaveColor1 = new ColorSetting("TriWaveColor1", "Color 1", "The first color for the tri-wave mode.", new ModeSetting.Visibility(colorMode, "TriWave"), new ColorSetting.Color(new Color(255, 0, 0), false, false));
        triWaveColor2 = new ColorSetting("TriWaveColor2", "Color 2", "The second color for the tri-wave mode.", new ModeSetting.Visibility(colorMode, "TriWave"), new ColorSetting.Color(new Color(0, 255, 0), false, false));
        triWaveColor3 = new ColorSetting("TriWaveColor3", "Color 3", "The third color for the tri-wave mode.", new ModeSetting.Visibility(colorMode, "TriWave"), new ColorSetting.Color(new Color(0, 0, 255), false, false));

        ModeSetting.Visibility rainbowSettingsVis = new ModeSetting.Visibility(colorMode, "Rainbow", "Wave", "TriWave");
        rainbowSpeed = new NumberSetting("Color Rainbow Speed", "Speed", "The speed that rainbow colors will be cycling at.", rainbowSettingsVis, 6L, 1L, 20L);
        rainbowSaturation = new NumberSetting("Color Rainbow Saturation", "Saturation", "The saturation value of the rainbow color.", rainbowSettingsVis, 100.0f, 0.0f, 100.0f);
        rainbowBrightness = new NumberSetting("Color Rainbow Brightness", "Brightness", "The brightness value of the rainbow color.", rainbowSettingsVis, 100.0f, 0.0f, 100.0f);

        module.addSetting(colorMode);
        module.addSetting(color);
        module.addSetting(waveColor1);
        module.addSetting(waveColor2);
        module.addSetting(triWaveColor1);
        module.addSetting(triWaveColor2);
        module.addSetting(triWaveColor3);
        module.addSetting(rainbowSpeed);
        module.addSetting(rainbowSaturation);
        module.addSetting(rainbowBrightness);
    }
}