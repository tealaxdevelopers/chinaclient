 










package grim.modules.visuals;

import grim.modules.Category;
import grim.modules.Module;
import grim.settings.MultiKeybindSetting;
import grim.settings.SliderSetting;

public final class AntiBlind extends Module {
    
    private final SliderSetting lowShield = new SliderSetting("Low Shield", 0.0, 0.0, 0.7, 0.01);
    private final MultiKeybindSetting disable = new MultiKeybindSetting("Disable",
            "Fire", "Pumpkin Blur", "Freezing", "Nausea", "Blindness", "Darkness",
            "Suffocation Overlay", "Water Overlay", "Rod Bobber");

    public AntiBlind() {
        super("Anti Blind", "Disables selected screen visual effects", Category.VISUALS);
        registerSettings(lowShield, disable);
    }

    public boolean shouldDisable(String effect) {
        return isEnabled() && disable.isEnabled(effect);
    }

    public boolean disablesDarkness() {
        return shouldDisable("Darkness");
    }

    public float getLowShield() {
        return lowShield.getFloat();
    }
}
