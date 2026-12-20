package dev.tealaxdev.china.client.modules.render;

import dev.tealaxdev.china.client.ClientAccess;

import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import net.minecraft.client.player.LocalPlayer;

public class NoBobModule extends Module {
    public final Setting<Float> multiplierSetting;

    public NoBobModule() {
        super("NoBob", "Modifies the bobbing animation.", ModuleCategory.RENDER, new String[0]);
        multiplierSetting = add(new NumberSetting<>("Multiplier", 0.0F, 0.0F, 1.0F));
    }

    @EventHandler
    private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
        if (isWorldUnavailable()) return;

        Float multiplier = multiplierSetting.getValue();
        if (multiplier <= 0.0F) {
            LocalPlayer player = ClientAccess.mc().player;
//#if MC_1_21_8
            // 26.1.2 moved the walk distance into the avatar render state;
            // 1.21.8/1.21.5 keep it on AbstractClientPlayer. Zero both values
            // so the bob delta (walkDist - walkDistO) does not spike.
            player.walkDist = 0.0F;
            player.walkDistO = 0.0F;
//#else
            // ClientAvatarState.tick() copies walkDist into walkDistO, and the
            // camera bob reads (walkDist - walkDistO): zeroing only walkDist
            // left walkDistO to leak back in as a one-frame offset.
            player.avatarState().walkDist = 0.0F;
            player.avatarState().walkDistO = 0.0F;
//#endif
        }
    }
}
