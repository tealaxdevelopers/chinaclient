 















package grim.modules.combat;

import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.BoolSetting;
import grim.settings.GroupSetting;
import grim.settings.KeybindSetting;
import grim.settings.ModeSetting;
import grim.settings.MultiKeybindSetting;
import grim.settings.MultiSelectSetting;
import grim.settings.RangeSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class AutoTotem extends Module {
    
    private final MultiKeybindSetting activateOn = new MultiKeybindSetting("Activate On", "Always");
    private final SliderSetting minimalHealth = new SliderSetting("Minimal Health %", 50.0, 0.0, 100.0, 1.0);
    private final BoolSetting requireHover = new BoolSetting("Require Hover", false);
    private final MultiKeybindSetting takeFrom = new MultiKeybindSetting("Take From", "From Inventory");
    private final BoolSetting returnOriginalSlot = new BoolSetting("Return Original Slot", false);
    private final ModeSetting totemToPick = new ModeSetting("Totem To Pick", "Closest To Mouse", "Closest To Mouse", "Random");
    private final MultiSelectSetting totemItem = new MultiSelectSetting("Totem Item", "minecraft:totem_of_undying");
    private final GroupSetting mouseSimulation = new GroupSetting("Mouse Simulation");
    private final ModeSetting mouseMovement = new ModeSetting(this.mouseSimulation, "Mouse Movement", "Natural", "Natural", "Straight");
    private final RangeSetting mouseSpeed = new RangeSetting(this.mouseSimulation, "Mouse Speed", 10.0, 3000.0, 10.0);
    private final BoolSetting overshoot = new BoolSetting(this.mouseSimulation, "Overshoot", false);
    private final SliderSetting overshootChance = new SliderSetting(this.mouseSimulation, "Overshoot Chance", 15.0, 0.0, 100.0, 1.0);
    private final KeybindSetting activationKey = new KeybindSetting("Activation Key", "Unbound");
    private final ModeSetting hoverMode = new ModeSetting("Hover Mode", "Hover Manually", "Hover Manually", "Simulate Mouse");
    private final ModeSetting inventoryMode = new ModeSetting("Inventory Mode", "Silent", "Client", "Silent");
    private final GroupSetting clientBehavior = new GroupSetting("Client Behavior");
    private final BoolSetting autoOpenInventory = new BoolSetting(this.clientBehavior, "Auto Open Inventory", true);
    private final RangeSetting openDelay = new RangeSetting(this.clientBehavior, "Open Delay", 0.0, 2000.0, 10.0);
    private final BoolSetting autoCloseInventory = new BoolSetting(this.clientBehavior, "Auto Close Inventory", true);
    private final RangeSetting closeDelay = new RangeSetting(this.clientBehavior, "Close Delay", 0.0, 2000.0, 10.0);
    private final GroupSetting silentBehavior = new GroupSetting("Silent Behavior");
    private final RangeSetting reactionDelay = new RangeSetting(this.silentBehavior, "Reaction Delay", 0.0, 2000.0, 10.0);
    private final MultiKeybindSetting waitWhile = new MultiKeybindSetting(this.silentBehavior, "Wait While", "Attacking", "Using Item", "Breaking Block");

    private final Timer reactionTimer = new Timer();
    private final Timer closeTimer = new Timer();
    private ItemStack previousOffhand = ItemStack.EMPTY;
    private boolean swapped;
    private boolean closing;
    private boolean firstAction = true;

    public AutoTotem() {
        super("Auto Totem", "Automatically manages your offhand totem", Category.COMBAT);
        registerSettings(activateOn, minimalHealth, requireHover, takeFrom, returnOriginalSlot, totemToPick,
                totemItem, mouseSimulation, mouseMovement, mouseSpeed, overshoot, overshootChance, activationKey,
                hoverMode, inventoryMode, clientBehavior, autoOpenInventory, openDelay, autoCloseInventory,
                closeDelay, silentBehavior, reactionDelay, waitWhile);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        reactionTimer.reset();
        swapped = false;
        closing = false;
        previousOffhand = ItemStack.EMPTY;
        firstAction = true;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreOffhand();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreOffhand();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        if (player == null) {
            return;
        }
        if (waiting(player)) {
            return;
        }
        if (closing) {
            finishClose(client);
            return;
        }
        if (!activationSatisfied(player)) {
            tryReturnOffhand(player);
            return;
        }
        if (requireHover.get() && hoverMode.is("Hover Manually") && client.getCurrentScreen() == null) {
            return;
        }
        if (inventoryMode.is("Client") && client.getCurrentScreen() == null) {
            return;
        }
        if (isTotem(player.getOffHandStack())) {
            if (returnOriginalSlot.get() && swapped && healthPercent(player) > minimalHealth.get()) {
                restoreOffhand();
            }
            return;
        }
        long delay = reactionDelayMillis();
        if (inventoryMode.is("Client") && autoOpenInventory.get()) {
            delay += (long) Math.max(0.0, openDelay.getLow());
        }
        if (!reactionTimer.hasElapsed(delay) && !firstAction) {
            return;
        }
        int slot = findTotemSlot(player);
        if (slot < 0) {
            return;
        }
        ItemStack totem = player.getInventory().getStack(slot);
        if (totem.isEmpty()) {
            return;
        }
        previousOffhand = player.getOffHandStack();
        player.setOffHandStack(totem);
        player.getInventory().setStack(slot, ItemStack.EMPTY);
        swapped = true;
        reactionTimer.reset();
        firstAction = false;
        if (inventoryMode.is("Client")) {
            closing = autoCloseInventory.get();
            closeTimer.reset();
        }
    }

    private boolean waiting(PlayerEntity player) {
        if (waitWhile.isEnabled("Using Item") && player.isUsingItem()) {
            return true;
        }
        return waitWhile.isEnabled("Attacking")
                && MinecraftClient.getInstance().getAttackCooldown() < 0.95;
    }

    private boolean activationSatisfied(PlayerEntity player) {
        if (!"Unbound".equalsIgnoreCase(activationKey.get()) && !player.isSneaking()) {
            return false;
        }
        if (activateOn.isEnabled("Always")) {
            return true;
        }
        return healthPercent(player) <= minimalHealth.get();
    }

    private void tryReturnOffhand(PlayerEntity player) {
        if (returnOriginalSlot.get() && swapped && healthPercent(player) > minimalHealth.get()) {
            restoreOffhand();
        }
    }

    private void finishClose(MinecraftClient client) {
        if (client.getCurrentScreen() == null) {
            closing = false;
            return;
        }
        if (closeTimer.hasElapsed((long) Math.max(0.0, closeDelay.getLow()))) {
            client.setCurrentScreen(null);
            closing = false;
        }
    }

    private long reactionDelayMillis() {
        double base = Math.max(0.0, reactionDelay.getLow());
        if (!mouseMovement.is("Natural")) {
            return (long) base;
        }
        double speedLow = Math.max(10.0, mouseSpeed.getLow());
        double speedHigh = Math.max(speedLow, Math.min(mouseSpeed.getHigh(), 400.0));
        double jitter = speedLow + ThreadLocalRandom.current().nextDouble(speedHigh - speedLow + 1.0);
        double delay = base + jitter * 0.05;
        if (overshoot.get() && ThreadLocalRandom.current().nextDouble(100.0) < overshootChance.get()) {
            delay += 60.0 + ThreadLocalRandom.current().nextDouble(80.0);
        }
        return (long) Math.max(base, delay);
    }

    private int findTotemSlot(PlayerEntity player) {
        int size = player.getInventory().getMain().size();
        int start = takeFrom.isEnabled("From Inventory") ? Math.min(9, size) : 0;
        java.util.List<Integer> matches = new java.util.ArrayList<>();
        for (int pass = 0; pass < 2 && matches.isEmpty(); pass++) {
            int from = pass == 0 ? start : 0;
            int to = pass == 0 ? size : start;
            for (int slot = Math.max(0, from); slot < Math.min(to, size); slot++) {
                if (isTotem(player.getInventory().getStack(slot))) {
                    matches.add(slot);
                }
            }
        }
        if (matches.isEmpty()) {
            return -1;
        }
        if (totemToPick.is("Random")) {
            return matches.get(ThreadLocalRandom.current().nextInt(matches.size()));
        }
        return matches.get(0);
    }

    private boolean isTotem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        String id = stack.getItemId().toString().toLowerCase(Locale.ROOT);
        for (String selected : totemItem.getSelected()) {
            String normalized = selected.toLowerCase(Locale.ROOT);
            int colon = normalized.indexOf(':');
            if (colon >= 0) {
                normalized = normalized.substring(colon + 1);
            }
            if (id.equals(normalized) || id.endsWith(":" + normalized) || stack.getItemId().path().equals(normalized)) {
                return true;
            }
        }
        return stack.isTotem();
    }

    private double healthPercent(PlayerEntity player) {
        return player.getMaxHealth() <= 0.0f ? 0.0
                : player.getHealth() / (double) player.getMaxHealth() * 100.0;
    }

    private void restoreOffhand() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && swapped) {
            player.setOffHandStack(previousOffhand);
        }
        swapped = false;
        previousOffhand = ItemStack.EMPTY;
    }
}
