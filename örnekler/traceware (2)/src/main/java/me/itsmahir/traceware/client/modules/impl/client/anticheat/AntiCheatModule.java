package me.itsmahir.traceware.client.modules.impl.client.anticheat;

import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;

@RegisterModule(name = "AntiCheat", description = "Syncs range and rotation settings across all modules.", category = Module.Category.CLIENT, persistent = true, drawn = false)
public class AntiCheatModule extends Module {

    public CategorySetting rangeCategory = new CategorySetting("Range", "Settings for global range configuration.");
    public NumberSetting range = new NumberSetting("Range", "The global range for all modules.", new CategorySetting.Visibility(rangeCategory), 5.0, 0.0, 12.0);
    public NumberSetting wallsRange = new NumberSetting("WallsRange", "The global walls range for all modules.", new CategorySetting.Visibility(rangeCategory), 4.5, 0.0, 12.0);

    public CategorySetting rotationCategory = new CategorySetting("Rotation", "Settings for the rotation system.");
    public BooleanSetting movementFix = new BooleanSetting("MovementFix", "Makes your movement in accordance with your yaw.", new CategorySetting.Visibility(rotationCategory), false);
    public ModeSetting movementFixMode = new ModeSetting("Mode", "Movement fix implementation mode.", new CategorySetting.Visibility(rotationCategory), "Motion", new String[]{"Motion", "Silent"});
    public BooleanSetting packetRewrite = new BooleanSetting("PacketRewrite", "Rewrites movement packets instead of sending new ones (more anticheat-friendly).", new CategorySetting.Visibility(rotationCategory), true);
    public BooleanSetting snapBack = new BooleanSetting("SnapBack", "Reverts rotations to previous values after rotating.", new CategorySetting.Visibility(rotationCategory), false);
    public NumberSetting keepTicks = new NumberSetting("KeepTicks", "How long in ticks the rotations will stay active.", new CategorySetting.Visibility(rotationCategory), 2.0, 1.0, 20.0);
    public NumberSetting animationTime = new NumberSetting("AnimationTime", "How long in ms the rotation animation will take.", new CategorySetting.Visibility(rotationCategory), 500.0, 0.0, 1000.0);
}
