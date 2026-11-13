 










package grim.modules.player;

import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.BoolSetting;
import grim.settings.ModeSetting;
import grim.settings.SliderSetting;

public final class FullBright extends Module {
    
    private final SliderSetting radius = new SliderSetting("Radius", 7.5, 4.0, 12.0, 0.5);
    private final BoolSetting onlyInCave = new BoolSetting("Only In Cave", false);
    private final ModeSetting mode = new ModeSetting("Mode", "Gamma", "Gamma", "Effect", "Dynamic");
    private final SliderSetting light = new SliderSetting("Light", 15.0, 8.0, 15.0, 1.0);

    private float previousGamma = 1.0f;

    public FullBright() {
        super("Full Bright", "Increases the game's brightness level", Category.PLAYER);
        registerSettings(radius, onlyInCave, mode, light);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        previousGamma = MinecraftClient.getInstance().getOptions().getGamma();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        MinecraftClient.getInstance().getOptions().setGamma(previousGamma);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        switch (mode.get()) {
            case "Gamma" -> MinecraftClient.getInstance().getOptions().setGamma(light.getFloat());
            case "Dynamic" -> {
                boolean dark = !onlyInCave.get() || player.getPos().y < 56.0;
                MinecraftClient.getInstance().getOptions().setGamma(dark ? light.getFloat() : previousGamma);
            }
            default -> {
                
            }
        }
    }

    public boolean shouldApplyNightVision() {
        return isEnabled() && mode.is("Effect");
    }

    public double getRadius() {
        return radius.get();
    }
}
