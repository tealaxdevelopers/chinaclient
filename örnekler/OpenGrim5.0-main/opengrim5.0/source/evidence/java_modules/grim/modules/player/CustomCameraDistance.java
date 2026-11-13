 








package grim.modules.player;

import grim.modules.Category;
import grim.modules.Module;
import grim.settings.BoolSetting;
import grim.settings.SliderSetting;

public final class CustomCameraDistance extends Module {
    
    private final SliderSetting distance = new SliderSetting("Distance", 4.0, 4.0, 100.0, 1.0);
    private final BoolSetting noClip = new BoolSetting("No Clip", false);

    public CustomCameraDistance() {
        super("Custom Camera Distance", "Changes the camera distance from player", Category.PLAYER);
        registerSettings(distance, noClip);
    }

    public double getDistance() {
        return distance.get();
    }

    public boolean isNoClip() {
        return noClip.get();
    }
}
