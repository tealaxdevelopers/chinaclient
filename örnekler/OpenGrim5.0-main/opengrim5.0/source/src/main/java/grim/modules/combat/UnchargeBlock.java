 












package grim.modules.combat;

import grim.event.PacketEvent;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.*;
import grim.util.Timer;

import java.util.Locale;

public final class UnchargeBlock extends Module {
    
    private final RangeSetting threshold = new RangeSetting("Threshold", 0.25, 1.0, 0.01);
    private final GroupSetting itemsToUse = new GroupSetting("Items To Use");
    private final MultiSelectIntSetting slots = new MultiSelectIntSetting(this.itemsToUse, "Slots");
    private final MultiSelectSetting items = new MultiSelectSetting(this.itemsToUse, "Items");
    private final ModeSetting mode = new ModeSetting(this.itemsToUse, "Mode", "All", "All", "Weapons", "Specified Slots", "Specified Items");

    private final Timer guardTimer = new Timer();
    private long blockedAttacks;

    public UnchargeBlock() {
        super("Uncharge Block", "Prevents attacks below the set threshold", Category.COMBAT);
        registerSettings(threshold, itemsToUse, slots, items, mode);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        guardTimer.reset();
        blockedAttacks = 0L;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        blockedAttacks = 0L;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        blockedAttacks = 0L;
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || event.isCancelled() || !event.isOutgoing()) {
            return;
        }
        if (!isAttackPacket(event.getPacketName()) || !guardTimer.hasElapsed(40)) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        if (self == null || !itemAllowed(self)) {
            return;
        }
        double minimum = Math.max(0.0, Math.min(threshold.getLow(), threshold.getHigh()));
        if (client.getAttackCooldown() >= minimum) {
            return;
        }
        event.cancel();
        guardTimer.reset();
        blockedAttacks++;
    }

    private boolean isAttackPacket(String packetName) {
        String name = packetName == null ? "" : packetName.toLowerCase(Locale.ROOT);
        return name.contains("interactentity") || name.contains("attackentity")
                || (name.contains("attack") && !name.contains("attackcooldown"));
    }

    private boolean itemAllowed(PlayerEntity self) {
        if (mode.is("All")) {
            return true;
        }
        if (mode.is("Weapons")) {
            ItemStack held = self.getMainHandStack();
            return !held.isEmpty() && (held.isSword() || held.isAxe() || held.isSpear()
                    || held.isMace() || held.isTrident());
        }
        if (mode.is("Specified Slots")) {
            int slot = self.getInventory().getSelectedSlot();
            return slot >= 0 && slot < 9;
        }
        for (String selected : items.getSelected()) {
            if (matches(self.getMainHandStack(), selected) || matches(self.getOffHandStack(), selected)) {
                return true;
            }
        }
        return false;
    }

    private boolean matches(ItemStack stack, String selected) {
        if (stack == null || stack.isEmpty() || selected == null || selected.isBlank()) {
            return false;
        }
        String normalized = selected.toLowerCase(Locale.ROOT);
        int colon = normalized.indexOf(':');
        String path = colon >= 0 ? normalized.substring(colon + 1) : normalized;
        return stack.getItemId().path().equals(path) || stack.getItemId().toString().equals(normalized);
    }

    public long getBlockedAttacks() {
        return blockedAttacks;
    }
}
