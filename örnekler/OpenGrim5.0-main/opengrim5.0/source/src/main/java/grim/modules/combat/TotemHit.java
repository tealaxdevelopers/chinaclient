 













package grim.modules.combat;

import grim.event.PacketEvent;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.MultiSelectSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

import java.util.Locale;

public final class TotemHit extends Module {
    
    private final MultiSelectSetting totemItem = new MultiSelectSetting("Totem Item", "minecraft:totem_of_undying");
    private final SliderSetting targetSlot = new SliderSetting("Target Slot", 1.0, 1.0, 9.0, 1.0);

    private final Timer switchTimer = new Timer();
    private double previousCooldown = 1.0;
    private int lastSlot = -1;

    public TotemHit() {
        super("Totem Hit", "Switches to given slot after hitting with totem", Category.COMBAT);
        registerSettings(totemItem, targetSlot);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        switchTimer.reset();
        previousCooldown = MinecraftClient.getInstance().getAttackCooldown();
        lastSlot = -1;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        previousCooldown = 1.0;
        lastSlot = -1;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        previousCooldown = 1.0;
        lastSlot = -1;
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !event.isOutgoing() || event.isCancelled()) {
            return;
        }
        if (!isAttackPacket(event.getPacketName())) {
            return;
        }
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null || !holdingTotem(self) || !switchTimer.hasElapsed(150)) {
            return;
        }
        switchToTargetSlot(self);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        if (self == null) {
            previousCooldown = 1.0;
            return;
        }
        double cooldown = client.getAttackCooldown();
        boolean attackReset = (previousCooldown < 0.35 && cooldown >= 0.9)
                || (cooldown + 0.4 < previousCooldown);
        previousCooldown = cooldown;
        if (attackReset && holdingTotem(self) && switchTimer.hasElapsed(150)) {
            switchToTargetSlot(self);
        }
    }

    private void switchToTargetSlot(PlayerEntity self) {
        int slot = Math.max(0, Math.min(8, (int) Math.round(targetSlot.get()) - 1));
        if (self.getInventory().getSelectedSlot() != slot) {
            self.getInventory().setSelectedSlot(slot);
            lastSlot = slot;
        }
        switchTimer.reset();
    }

    private boolean holdingTotem(PlayerEntity self) {
        return matchesTotem(self.getMainHandStack()) || matchesTotem(self.getOffHandStack());
    }

    private boolean matchesTotem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        String path = stack.getItemId().path().toLowerCase(Locale.ROOT);
        String full = stack.getItemId().toString().toLowerCase(Locale.ROOT);
        for (String selected : totemItem.getSelected()) {
            String normalized = selected.toLowerCase(Locale.ROOT).trim();
            if (normalized.isEmpty()) {
                continue;
            }
            int colon = normalized.indexOf(':');
            String shortName = colon >= 0 ? normalized.substring(colon + 1) : normalized;
            if (shortName.equals(path) || normalized.equals(full)) {
                return true;
            }
        }
        return false;
    }

    private boolean isAttackPacket(String packetName) {
        String name = packetName == null ? "" : packetName.toLowerCase(Locale.ROOT);
        return name.contains("playerinteractentity") || name.contains("attack")
                || name.contains("interactentity");
    }

    public int getLastSlot() {
        return lastSlot;
    }
}
