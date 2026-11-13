 













package grim.modules.combat;

import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.KeybindSetting;
import grim.util.Timer;

import java.util.List;
import java.util.Locale;

public final class ShieldBlock extends Module {
    
    private final KeybindSetting activationKey = new KeybindSetting("Activation Key", "Mouse Right");

    private final Timer blockTimer = new Timer();
    private int previousSlot = -1;
    private boolean active;
    private long restoreAt;

    public ShieldBlock() {
        super("Shield Block", "Automatically equips a shield on right click", Category.COMBAT);
        registerSettings(activationKey);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        stopBlocking();
        restoreSlot();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        stopBlocking();
        restoreSlot();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        if (self == null || client.getWorld() == null) {
            stopBlocking();
            restoreSlot();
            return;
        }
        if (client.getCurrentScreen() != null) {
            stopBlocking();
            restoreSlot();
            return;
        }
        if (restoreAt > 0L && System.currentTimeMillis() >= restoreAt) {
            stopBlocking();
            restoreSlot();
        }
        if (!isActivationDown()) {
            if (active) {
                stopBlocking();
                restoreAt = System.currentTimeMillis() + 100L;
            }
            return;
        }
        if (self.getOffHandStack().isShield()) {
            raiseOffhandShield(self);
            return;
        }
        int slot = findShieldSlot(self);
        if (slot < 0) {
            if (active) {
                stopBlocking();
                restoreAt = System.currentTimeMillis() + 100L;
            }
            return;
        }
        if (self.getInventory().getSelectedSlot() != slot) {
            if (!blockTimer.hasElapsed(120)) {
                return;
            }
            if (previousSlot < 0) {
                previousSlot = self.getInventory().getSelectedSlot();
            }
            self.getInventory().setSelectedSlot(slot);
        }
        raiseShield(self, slot);
    }

    private boolean isActivationDown() {
        String key = activationKey.get();
        if (key == null || key.isBlank() || key.equalsIgnoreCase("Unbound")) {
            return false;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        String normalized = key.trim().toUpperCase(Locale.ROOT);
        if (normalized.equals("MOUSE RIGHT")) {
            return client.isMouseDown(1);
        }
        if (normalized.equals("MOUSE LEFT")) {
            return client.isMouseDown(0);
        }
        if (normalized.equals("MOUSE MIDDLE")) {
            return client.isMouseDown(2);
        }
        if (normalized.length() == 1) {
            return client.isKeyDown(Character.toUpperCase(normalized.charAt(0)));
        }
        return switch (normalized) {
            case "SPACE" -> client.isKeyDown(32);
            case "TAB" -> client.isKeyDown(258);
            case "ENTER" -> client.isKeyDown(257);
            case "ESCAPE" -> client.isKeyDown(256);
            case "LEFT SHIFT" -> client.isKeyDown(340);
            case "LEFT CONTROL" -> client.isKeyDown(341);
            case "LEFT ALT" -> client.isKeyDown(342);
            case "RIGHT SHIFT" -> client.isKeyDown(344);
            case "RIGHT CONTROL" -> client.isKeyDown(345);
            default -> false;
        };
    }

    private int findShieldSlot(PlayerEntity self) {
        if (self.getMainHandStack().isShield()) {
            return self.getInventory().getSelectedSlot();
        }
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 0; i < Math.min(9, main.size()); i++) {
            if (main.get(i).isShield()) {
                return i;
            }
        }
        for (int i = 9; i < main.size(); i++) {
            if (!main.get(i).isShield()) {
                continue;
            }
            int hotbar = findEmptyHotbarSlot(self);
            if (hotbar < 0) {
                hotbar = self.getInventory().getSelectedSlot();
            }
            ItemStack displaced = self.getInventory().getStack(hotbar);
            self.getInventory().setStack(hotbar, main.get(i));
            self.getInventory().setStack(i, displaced);
            return hotbar;
        }
        return -1;
    }

    private int findEmptyHotbarSlot(PlayerEntity self) {
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 0; i < Math.min(9, main.size()); i++) {
            if (main.get(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    private void raiseShield(PlayerEntity self, int slot) {
        ItemStack shield = self.getInventory().getStack(slot);
        if (shield.isEmpty() || !shield.isShield()) {
            return;
        }
        if (!blockTimer.hasElapsed(100)) {
            return;
        }
        blockTimer.reset();
        active = true;
        restoreAt = 0L;
        self.setSprinting(false);
        InteractionManager.getInstance().startUsingItem(shield);
        InteractionManager.getInstance().swingHand(true);
    }

    private void raiseOffhandShield(PlayerEntity self) {
        if (!blockTimer.hasElapsed(100)) {
            return;
        }
        blockTimer.reset();
        active = true;
        restoreAt = 0L;
        self.setSprinting(false);
        InteractionManager.getInstance().startUsingItem(self.getOffHandStack());
        InteractionManager.getInstance().swingHand(false);
    }

    private void stopBlocking() {
        if (active) {
            InteractionManager.getInstance().stopUsingItem();
        }
        active = false;
    }

    private void restoreSlot() {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null && previousSlot >= 0 && !active) {
            self.getInventory().setSelectedSlot(previousSlot);
            previousSlot = -1;
        }
        restoreAt = 0L;
    }
}
