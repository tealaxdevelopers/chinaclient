 












package grim.modules.player;

import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.PlayerInventory;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.RangeSetting;
import grim.util.Timer;

import java.util.concurrent.ThreadLocalRandom;

public final class AutoExp extends Module {
    
    private final RangeSetting cooldown = new RangeSetting("Cooldown", 0.0, 10.0, 1.0);

    private final Timer throwTimer = new Timer();
    private int previousSlot = -1;
    private long nextThrowDelay = 50L;

    public AutoExp() {
        super("Auto Exp", "Throws experience bottles faster", Category.PLAYER);
        registerSettings(cooldown);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        throwTimer.reset();
        previousSlot = -1;
        nextThrowDelay = nextDelay();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        previousSlot = -1;
        throwTimer.reset();
        nextThrowDelay = nextDelay();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !throwTimer.hasElapsed(nextThrowDelay)) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        if (player == null || client.getWorld() == null) {
            return;
        }
        int slot = findBottleSlot(player);
        if (slot < 0) {
            return;
        }
        if (slot != player.getInventory().getSelectedSlot()) {
            if (previousSlot < 0) {
                previousSlot = player.getInventory().getSelectedSlot();
            }
            player.getInventory().setSelectedSlot(slot);
        }
        ItemStack bottle = player.getInventory().getStack(slot);
        if (bottle.isEmpty()) {
            return;
        }
        InteractionManager.getInstance().useItem(bottle, slot);
        InteractionManager.getInstance().swingHand(true);
        nextThrowDelay = nextDelay();
        throwTimer.reset();
    }

    private int findBottleSlot(PlayerEntity player) {
        PlayerInventory inventory = player.getInventory();
        ItemStack held = inventory.getStack(inventory.getSelectedSlot());
        if (!held.isEmpty() && held.is("experience_bottle")) {
            return inventory.getSelectedSlot();
        }
        int slot = inventory.findHotbarSlot("experience_bottle");
        if (slot >= 0) {
            return slot;
        }
        return inventory.findSlot("experience_bottle");
    }

    private long nextDelay() {
        double low = Math.max(0.0, cooldown.getLow());
        double high = Math.max(low, cooldown.getHigh());
        double ticks = high > low ? ThreadLocalRandom.current().nextDouble(low, high) : low;
        return Math.max(50L, Math.round(ticks * 50.0));
    }

    private void restoreSlot() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && previousSlot >= 0) {
            player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
    }
}
