package me.itsmahir.traceware.client.modules.impl.combat;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerUpdateEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.minecraft.NetworkUtils;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

@RegisterModule(name = "BowSpam", description = "Automatically releases your bow after a certain amount of time has passed.", category = Module.Category.COMBAT)
public class BowSpamModule extends Module {

    public NumberSetting ticks = new NumberSetting("Ticks", "The number of ticks that have to be waited for before releasing the bow.", 3, 0, 20);

    @SubscribeEvent
    public void onPlayerUpdate(PlayerUpdateEvent event) {
        if (TraceWare.MODULE_MANAGER.getModule(QuiverModule.class).isToggled()) return;
        if ((mc.player.getOffHandStack().getItem() == Items.BOW || mc.player.getMainHandStack().getItem() == Items.BOW) && mc.player.isUsingItem()) {
            if (mc.player.getItemUseTime() >= ticks.getValue().intValue()) {
                mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, mc.player.getHorizontalFacing()));
                NetworkUtils.sendSequencedPacket(id -> new PlayerInteractItemC2SPacket(mc.player.getOffHandStack().getItem() == Items.BOW ? Hand.OFF_HAND : Hand.MAIN_HAND, id, mc.player.getYaw(), mc.player.getPitch()));
                mc.player.stopUsingItem();
            }
        }
    }

    @Override
    public String getMetaData() {
        return String.valueOf(ticks.getValue().intValue());
    }
}