package me.itsmahir.traceware.client.modules.impl.player.silentuse.components;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.utils.minecraft.InventoryUtils;
import me.itsmahir.traceware.api.utils.minecraft.NetworkUtils;
import me.itsmahir.traceware.client.modules.impl.player.silentuse.SilentUseModule;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

import static me.itsmahir.traceware.api.utils.IMinecraft.mc;

public class PearlComponent extends SilentUseComponent {
    public ModeSetting autoSwitch;
    public BooleanSetting rotate;

    public PearlComponent(SilentUseModule module) {
        super(module, "Pearl", "The category containing all settings related to ThrowPearl.", GLFW.GLFW_KEY_UNKNOWN);

        CategorySetting.Visibility vis = new CategorySetting.Visibility(category);
        autoSwitch = new ModeSetting("Pearl Switch", "Switch", "The mode that will be used for automatically switching to necessary items.", vis, "Silent", InventoryUtils.SWITCH_MODES);
        rotate = new BooleanSetting("Pearl Rotate", "Rotate", "Sends a packet rotation right before throwing the pearl.", vis, true);

        module.addSetting(autoSwitch);
        module.addSetting(rotate);
    }

    @Override
    public void trigger() {
        if (mc.player == null || mc.world == null) return;

        if (autoSwitch.getValue().equalsIgnoreCase("None") && mc.player.getMainHandStack().getItem() != Items.ENDER_PEARL) {
            return;
        }

        if (mc.player.getItemCooldownManager().isCoolingDown(new ItemStack(Items.ENDER_PEARL))) {
            return;
        }

        int slot = InventoryUtils.find(Items.ENDER_PEARL, 0, autoSwitch.getValue().equalsIgnoreCase("AltSwap") || autoSwitch.getValue().equalsIgnoreCase("AltPickup") ? 35 : 8);
        int previousSlot = mc.player.getInventory().selectedSlot;

        if (slot == -1) {
            return;
        }

        InventoryUtils.switchSlot(autoSwitch.getValue(), slot, previousSlot);

        if (rotate.getValue()) {
            TraceWare.ROTATION_MANAGER.packetRotate(mc.player.getYaw(), mc.player.getPitch());
        }
        NetworkUtils.sendSequencedPacket(sequence -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, sequence, mc.player.getYaw(), mc.player.getPitch()));
        mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));

        InventoryUtils.switchBack(autoSwitch.getValue(), slot, previousSlot);
    }
}