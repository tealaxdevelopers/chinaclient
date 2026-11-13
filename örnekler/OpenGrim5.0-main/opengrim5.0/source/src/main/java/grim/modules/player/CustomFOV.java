 











package grim.modules.player;

import grim.game.MinecraftClient;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.SliderSetting;

public final class CustomFOV extends Module {
    
    private final SliderSetting fov = new SliderSetting("FOV", 90.0, 30.0, 150.0, 1.0);

    private int defaultFov = 70;
    private boolean captured;

    public CustomFOV() {
        super("Custom FOV", "Allows setting a custom field of view", Category.PLAYER);
        registerSettings(fov);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        defaultFov = MinecraftClient.getInstance().getOptions().getFov();
        captured = true;
        MinecraftClient.getInstance().getOptions().setFov(fov.getInt());
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreDefaultFov();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        applyConfiguredFov();
    }

    private void applyConfiguredFov() {
        int target = fov.getInt();
        if (MinecraftClient.getInstance().getOptions().getFov() != target) {
            MinecraftClient.getInstance().getOptions().setFov(target);
        }
    }

    private void restoreDefaultFov() {
        if (captured) {
            MinecraftClient.getInstance().getOptions().setFov(defaultFov);
            captured = false;
        }
    }

     
    public SliderSetting getFovSetting() {
        return fov;
    }

     
    public int getDefaultFov() {
        return defaultFov;
    }
}
