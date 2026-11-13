 








package grim.modules.visuals;

import grim.modules.Category;
import grim.modules.Module;
import grim.settings.ModeSetting;
import grim.settings.SliderSetting;

public final class AspectRatio extends Module {
    
    private final SliderSetting ratio = new SliderSetting("Ratio", 1.778, 0.1, 5.0, 0.001);
    private final ModeSetting preset = new ModeSetting("Preset", "Custom", "Custom", "9", "10", "3");

    private static final float RATIO_16_9 = 16.0f / 9.0f;
    private static final float RATIO_16_10 = 16.0f / 10.0f;
    private static final float RATIO_4_3 = 4.0f / 3.0f;

    public AspectRatio() {
        super("Aspect Ratio", "Changes the game's display aspect ratio", Category.VISUALS);
        registerSettings(ratio, preset);
    }

     
    public float getAspectRatio() {
        if (!isEnabled()) {
            return RATIO_16_9;
        }
        return switch (preset.get()) {
            case "9" -> RATIO_16_9;
            case "10" -> RATIO_16_10;
            case "3" -> RATIO_4_3;
            default -> ratio.getFloat();
        };
    }

    public float getCustomRatio() {
        return ratio.getFloat();
    }
}
