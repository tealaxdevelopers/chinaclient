package me.itsmahir.traceware.client.modules.impl.player.silentuse.components;

import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.minecraft.InventoryUtils;
import me.itsmahir.traceware.api.utils.minecraft.NetworkUtils;
import me.itsmahir.traceware.client.modules.impl.player.silentuse.SilentUseModule;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

import static me.itsmahir.traceware.api.utils.IMinecraft.mc;

public class XPComponent extends SilentUseComponent {

    public ModeSetting autoSwitch;
    public NumberSetting delay;
    public NumberSetting repeat;
    public ModeSetting antiWaste;
    public BooleanSetting itemDisable;

    private boolean active = false;
    private int ticks = 0;

    public XPComponent(SilentUseModule module) {
        super(module, "XP", "The category containing all settings related to ThrowXP.", GLFW.GLFW_KEY_UNKNOWN);

        CategorySetting.Visibility vis = new CategorySetting.Visibility(category);
        autoSwitch = new ModeSetting("XP Switch", "Switch", "The mode that will be used for automatically switching to necessary items.", vis, "Silent", InventoryUtils.SWITCH_MODES);
        delay = new NumberSetting("XP Delay", "Delay", "The delay in ticks between throwing experience bottles.", vis, 1, 0, 20);
        repeat = new NumberSetting("XP Repeat", "Repeat", "Allows you to throw a lot more XP bottles at once.", vis, 1, 1, 15);
        antiWaste = new ModeSetting("XP AntiWaste", "AntiWaste", "How wasting of experience bottles should be prevented.", vis, "Avoid", new String[]{"None", "Avoid", "Disable"});
        itemDisable = new BooleanSetting("XP ItemDisable", "ItemDisable", "Automatically disables the component when you run out of XP.", vis, true);

        module.addSetting(autoSwitch);
        module.addSetting(delay);
        module.addSetting(repeat);
        module.addSetting(antiWaste);
        module.addSetting(itemDisable);
    }

    public boolean isActive() {
        return active;
    }

    public void toggle() {
        active = !active;
        if (!active) {
            ticks = 0;
        }
    }

    public void reset() {
        active = false;
        ticks = 0;
    }

    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (autoSwitch.getValue().equalsIgnoreCase("None") && mc.player.getMainHandStack().getItem() != Items.EXPERIENCE_BOTTLE) {
            active = false;
            return;
        }

        if (ticks < delay.getValue().intValue()) {
            ticks++;
            return;
        }

        if (!needsExperience() && !antiWaste.getValue().equals("None")) {
            if (antiWaste.getValue().equals("Disable")) active = false;
            return;
        }

        int slot = InventoryUtils.find(Items.EXPERIENCE_BOTTLE, 0, autoSwitch.getValue().equalsIgnoreCase("AltSwap") || autoSwitch.getValue().equalsIgnoreCase("AltPickup") ? 35 : 8);
        int previousSlot = mc.player.getInventory().selectedSlot;

        if (slot == -1) {
            if (itemDisable.getValue()) {
                active = false;
            }
            return;
        }

        InventoryUtils.switchSlot(autoSwitch.getValue(), slot, previousSlot);

        for (int i = 0; i < repeat.getValue().intValue(); i++) {
            NetworkUtils.sendSequencedPacket(sequence -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, sequence, mc.player.getYaw(), mc.player.getPitch()));
        }
        mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));

        InventoryUtils.switchBack(autoSwitch.getValue(), slot, previousSlot);

        ticks = 0;
    }

    private boolean needsExperience() {
        for (ItemStack stack : mc.player.getArmorItems()) {
            if (!stack.isEmpty() && stack.getItem() instanceof ArmorItem && (Math.round(((stack.getMaxDamage() - stack.getDamage()) * 100.0f) / stack.getMaxDamage()) < 100.0f)) {
                return true;
            }
        }
        return false;
    }
}