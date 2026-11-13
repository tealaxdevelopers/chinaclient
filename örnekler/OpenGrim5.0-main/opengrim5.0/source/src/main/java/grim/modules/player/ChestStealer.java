 












package grim.modules.player;

import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.PlayerInventory;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.*;
import grim.util.Timer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class ChestStealer extends Module {
    
    private final TextSetting storageTitle = new TextSetting("Storage Title", "Chest");
    private final ModeSetting stackSizeOrder = new ModeSetting("Stack Size Order", "Largest First", "Largest First", "Smallest First");
    private final ModeSetting withdrawalPattern = new ModeSetting("Withdrawal Pattern", "Slot Order", "Slot Order", "Random", "Stack Size Based", "Priority Based");
    private final ModeSetting hoverMode = new ModeSetting("Hover Mode", "Hover Manually", "Hover Manually", "Simulate Mouse");
    private final RangeSetting startDelay = new RangeSetting("Start Delay", 0.0, 5000.0, 5.0);
    private final GroupSetting mouseSimulation = new GroupSetting("Mouse Simulation");
    private final ModeSetting mouseMovement = new ModeSetting(this.mouseSimulation, "Mouse Movement", "Natural", "Natural", "Straight");
    private final RangeSetting mouseSpeed = new RangeSetting(this.mouseSimulation, "Mouse Speed", 10.0, 3000.0, 10.0);
    private final BoolSetting overshoot = new BoolSetting(this.mouseSimulation, "Overshoot", false);
    private final SliderSetting overshootChance = new SliderSetting(this.mouseSimulation, "Overshoot Chance", 15.0, 0.0, 100.0, 1.0);
    private final ModeSetting itemsToSteal = new ModeSetting("Items To Steal", "All", "All", "Selected");
    private final BoolSetting requireHover = new BoolSetting("Require Hover", false);
    private final MultiSelectSetting priorityItems = new MultiSelectSetting("Priority Items");
    private final RangeSetting withdrawalDelay = new RangeSetting("Withdrawal Delay", 0.0, 5000.0, 5.0);
    private final SliderSetting minimumDurability = new SliderSetting("Minimum Durability", 30.0, 1.0, 100.0, 1.0);
    private final MultiSelectSetting items = new MultiSelectSetting("Items");
    private final BoolSetting checkDurability = new BoolSetting("Check Durability", false);
    private final RangeSetting closeDelay = new RangeSetting("Close Delay", 0.0, 5000.0, 5.0);
    private final BoolSetting autoClose = new BoolSetting("Auto Close", false);
    private final MultiKeybindSetting stealFrom = new MultiKeybindSetting("Steal From", "Chest", "Shulker Box");
    private final ModeSetting checkStorageTitle = new ModeSetting("Check Storage Title", "Disabled", "Disabled", "Equals", "Contains");

    private record ContainerEntry(int slot, ItemStack stack) {
    }

    private final List<ContainerEntry> buffer = new ArrayList<>();
    private final Timer startTimer = new Timer();
    private final Timer actionTimer = new Timer();
    private final Timer closeTimer = new Timer();
    private Object lastScreen;
    private boolean started;
    private boolean closing;
    private int hoveredSlot = -1;

    public ChestStealer() {
        super("Chest Stealer", "Automatically takes loot from containers", Category.PLAYER);
        registerSettings(storageTitle, stackSizeOrder, withdrawalPattern, hoverMode, startDelay, mouseSimulation, mouseMovement, mouseSpeed, overshoot, overshootChance, itemsToSteal, requireHover, priorityItems, withdrawalDelay, minimumDurability, items, checkDurability, closeDelay, autoClose, stealFrom, checkStorageTitle);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        resetState();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        resetState();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        resetState();
    }

     
    public void offerContainerSlot(int slot, ItemStack stack) {
        if (!isEnabled() || slot < 0 || stack == null || stack.isEmpty() || !matches(stack)) {
            return;
        }
        buffer.removeIf(entry -> entry.slot() == slot);
        if (buffer.size() < 128) {
            buffer.add(new ContainerEntry(slot, stack));
            sortBuffer();
        }
    }

    public void setHoveredSlot(int slot) {
        this.hoveredSlot = slot;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        Object screen = client.getCurrentScreen();
        if (screen == null) {
            resetState();
            return;
        }
        PlayerEntity player = client.getPlayer();
        if (player == null || client.getWorld() == null) {
            return;
        }
        if (screen != lastScreen) {
            lastScreen = screen;
            started = false;
            closing = false;
            startTimer.reset();
            actionTimer.reset();
        }
        String title = String.valueOf(screen);
        if (!storageMatches(title) || !stealFromMatches(title)) {
            return;
        }
        sortBuffer();
        if (!started) {
            if (!startTimer.hasElapsed(delay(startDelay))) {
                return;
            }
            started = true;
            actionTimer.reset();
        }
        if (buffer.isEmpty()) {
            if (!autoClose.get()) {
                return;
            }
            if (!closing) {
                closing = true;
                closeTimer.reset();
            }
            if (closeTimer.hasElapsed(delay(closeDelay))) {
                client.setCurrentScreen(null);
                resetState();
            }
            return;
        }
        if (!actionTimer.hasElapsed(actionDelay())) {
            return;
        }
        actionTimer.reset();
        ContainerEntry entry = selectNext();
        if (entry == null) {
            return;
        }
        if (!matches(entry.stack())) {
            buffer.remove(entry);
            return;
        }
        PlayerInventory inventory = player.getInventory();
        int destination = findDestination(inventory);
        if (destination >= 0) {
            inventory.setStack(destination, entry.stack());
            buffer.remove(entry);
            closing = false;
        }
    }

    private void resetState() {
        buffer.clear();
        lastScreen = null;
        started = false;
        closing = false;
        hoveredSlot = -1;
    }

    private ContainerEntry selectNext() {
        if (!requireHover.get() || hoverMode.is("Simulate Mouse")) {
            return buffer.isEmpty() ? null : buffer.get(0);
        }
        for (ContainerEntry entry : buffer) {
            if (entry.slot() == hoveredSlot) {
                return entry;
            }
        }
        return null;
    }

    private int findDestination(PlayerInventory inventory) {
        List<ItemStack> main = inventory.getMain();
        for (int i = 0; i < main.size(); i++) {
            if (main.get(i).isEmpty()) {
                return i;
            }
        }
        return main.size() < 36 ? main.size() : -1;
    }

    private boolean matches(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        String path = stack.getItemId().path();
        if (itemsToSteal.is("Selected") && !selectedContains(items, path)) {
            return false;
        }
        if (checkDurability.get() && stack.isDamageable() && stack.getMaxDamage() > 0) {
            double durability = 100.0 * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
            return durability >= minimumDurability.get();
        }
        return true;
    }

    private boolean selectedContains(MultiSelectSetting setting, String path) {
        for (String option : setting.getSelected()) {
            if (normalize(option).equals(path)) {
                return true;
            }
        }
        return false;
    }

    private boolean isPriority(ItemStack stack) {
        return stack != null && !stack.isEmpty() && selectedContains(priorityItems, stack.getItemId().path());
    }

    private boolean storageMatches(String title) {
        if (checkStorageTitle.is("Disabled")) {
            return true;
        }
        String expected = storageTitle.get() == null ? "" : storageTitle.get().trim();
        if (expected.isEmpty()) {
            return true;
        }
        return checkStorageTitle.is("Equals")
                ? title.equalsIgnoreCase(expected)
                : title.toLowerCase(Locale.ROOT).contains(expected.toLowerCase(Locale.ROOT));
    }

    private boolean stealFromMatches(String title) {
        String lower = title.toLowerCase(Locale.ROOT);
        if (lower.contains("shulker")) {
            return stealFrom.isEnabled("Shulker Box");
        }
        if (lower.contains("chest") || lower.contains("barrel") || lower.contains("container")) {
            return stealFrom.isEnabled("Chest");
        }
        return stealFrom.isEnabled("Chest") || stealFrom.isEnabled("Shulker Box");
    }

    private void sortBuffer() {
        if (withdrawalPattern.is("Random")) {
            for (int i = buffer.size() - 1; i > 0; i--) {
                int j = ThreadLocalRandom.current().nextInt(i + 1);
                ContainerEntry entry = buffer.get(i);
                buffer.set(i, buffer.get(j));
                buffer.set(j, entry);
            }
            return;
        }
        if (withdrawalPattern.is("Stack Size Based")) {
            Comparator<ContainerEntry> comparator = Comparator.comparingInt(entry -> entry.stack().getCount());
            if (stackSizeOrder.is("Largest First")) {
                comparator = comparator.reversed();
            }
            buffer.sort(comparator.thenComparingInt(ContainerEntry::slot));
            return;
        }
        if (withdrawalPattern.is("Priority Based")) {
            buffer.sort(Comparator.comparing((ContainerEntry entry) -> !isPriority(entry.stack()))
                    .thenComparingInt(ContainerEntry::slot));
            return;
        }
        buffer.sort(Comparator.comparingInt(ContainerEntry::slot));
    }

    private long actionDelay() {
        long delay = delay(withdrawalDelay);
        if (mouseMovement.is("Natural")) {
            delay += Math.round(ThreadLocalRandom.current().nextDouble(0.0, Math.max(1.0, delay(mouseSpeed)) / 20.0));
        }
        if (overshoot.get() && ThreadLocalRandom.current().nextDouble(100.0) < overshootChance.get()) {
            delay += 50L;
        }
        return Math.max(0L, delay);
    }

    private long delay(RangeSetting setting) {
        double low = Math.max(0.0, setting.getLow());
        double high = Math.max(low, setting.getHigh());
        double value = high > low ? ThreadLocalRandom.current().nextDouble(low, high) : low;
        return Math.round(value);
    }

    private String normalize(String option) {
        String normalized = option == null ? "" : option.trim().toLowerCase(Locale.ROOT);
        int colon = normalized.indexOf(':');
        return colon >= 0 ? normalized.substring(colon + 1) : normalized;
    }
}
