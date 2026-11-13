 












package grim.modules.combat;

import grim.event.PacketEvent;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.FilterGroupSetting;
import grim.settings.ModeSetting;
import grim.settings.RangeSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

import java.util.List;

public final class AttributeSwap extends Module {
    
    private final SliderSetting targetSlot = new SliderSetting("Target Slot", 1.0, 1.0, 9.0, 1.0);
    private final FilterGroupSetting items = new FilterGroupSetting("Items");
    private final ModeSetting swapMode = new ModeSetting("Swap Mode", "Slot", "Slot", "Item");
    private final RangeSetting returnDelay = new RangeSetting("Return Delay", 0.0, 1000.0, 10.0);

    private final Timer returnTimer = new Timer();
    private int previousSlot = -1;
    private int swappedSlot = -1;
    private double lastCooldown = 1.0;

    public AttributeSwap() {
        super("Attribute Swap", "Automatically performs item attribute swaps", Category.COMBAT);
        registerSettings(targetSlot, items, swapMode, returnDelay);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !event.isOutgoing()) {
            return;
        }
        String name = event.getPacketName().toLowerCase();
        if (name.contains("interactentity") || name.contains("useentity") || name.contains("attack")) {
            performSwap();
        }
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
        if (swappedSlot >= 0 && returnTimer.hasElapsed(returnDelayMs())) {
            restoreSlot();
        }
        double cooldown = MinecraftClient.getInstance().getAttackCooldown();
        if (lastCooldown > 0.92 && cooldown < 0.86) {
            performSwap();
        }
        lastCooldown = cooldown;
    }

    private void performSwap() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        if (swappedSlot >= 0) {
            restoreSlot();
        }
        int slot;
        if (swapMode.is("Slot")) {
            slot = Math.max(0, Math.min(8, (int) Math.round(targetSlot.get()) - 1));
        } else {
            slot = findAttributeItem(player);
        }
        if (slot < 0 || slot == player.getInventory().getSelectedSlot()) {
            return;
        }
        ItemStack stack = player.getInventory().getStack(slot);
        if (stack.isEmpty()) {
            return;
        }
        previousSlot = player.getInventory().getSelectedSlot();
        player.getInventory().setSelectedSlot(slot);
        swappedSlot = slot;
        returnTimer.reset();
    }

    private int findAttributeItem(PlayerEntity player) {
        List<ItemStack> main = player.getInventory().getMain();
        int end = Math.min(9, main.size());
        for (int i = 0; i < end; i++) {
            ItemStack stack = main.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.isSword() || stack.isAxe() || stack.isMace()
                    || stack.isTrident() || stack.isSpear() || stack.getDamage() > 0) {
                return i;
            }
        }
        return -1;
    }

    private long returnDelayMs() {
        double value = returnDelay.getLow()
                + Math.random() * Math.max(0.0, returnDelay.getHigh() - returnDelay.getLow());
        return Math.max(10L, (long) value);
    }

    private void restoreSlot() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && previousSlot >= 0) {
            player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
        swappedSlot = -1;
    }
}
