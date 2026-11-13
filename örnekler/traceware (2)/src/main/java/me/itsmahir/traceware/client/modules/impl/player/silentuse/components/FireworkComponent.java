package me.itsmahir.traceware.client.modules.impl.player.silentuse.components;

import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.utils.minecraft.InventoryUtils;
import me.itsmahir.traceware.api.utils.minecraft.NetworkUtils;
import me.itsmahir.traceware.client.modules.impl.player.silentuse.SilentUseModule;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

import static me.itsmahir.traceware.api.utils.IMinecraft.mc;

public class FireworkComponent extends SilentUseComponent {
    public ModeSetting autoSwitch;

    public FireworkComponent(SilentUseModule module) {
        super(module, "Firework", "The category containing all settings related to ThrowFirework.", GLFW.GLFW_KEY_UNKNOWN);

        CategorySetting.Visibility vis = new CategorySetting.Visibility(category);
        autoSwitch = new ModeSetting("Firework Switch", "Switch", "The mode that will be used for automatically switching to necessary items.", vis, "Silent", InventoryUtils.SWITCH_MODES);

        module.addSetting(autoSwitch);
    }

    @Override
    public void trigger() {
        if (mc.player == null || mc.world == null) return;

        if (autoSwitch.getValue().equalsIgnoreCase("None") && mc.player.getMainHandStack().getItem() != Items.FIREWORK_ROCKET) {
            return;
        }

        if (mc.player.getItemCooldownManager().isCoolingDown(new ItemStack(Items.FIREWORK_ROCKET))) {
            return;
        }

        int slot = InventoryUtils.find(Items.FIREWORK_ROCKET, 0, autoSwitch.getValue().equalsIgnoreCase("AltSwap") || autoSwitch.getValue().equalsIgnoreCase("AltPickup") ? 35 : 8);
        int previousSlot = mc.player.getInventory().selectedSlot;

        if (slot == -1) {
            return;
        }

        InventoryUtils.switchSlot(autoSwitch.getValue(), slot, previousSlot);
        NetworkUtils.sendSequencedPacket(sequence -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, sequence, mc.player.getYaw(), mc.player.getPitch()));
        InventoryUtils.switchBack(autoSwitch.getValue(), slot, previousSlot);
    }
}