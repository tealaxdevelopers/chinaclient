 





















package grim.modules.combat;

import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.BoolSetting;
import grim.settings.FilterGroupSetting;
import grim.settings.GroupSetting;
import grim.settings.KeybindSetting;
import grim.settings.ModeSetting;
import grim.settings.MultiKeybindSetting;
import grim.settings.MultiSelectIntSetting;
import grim.settings.MultiSelectSetting;
import grim.settings.RangeSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class Refill extends Module {
    
    private final MultiKeybindSetting activateOn = new MultiKeybindSetting("Activate On", "Always");
    private final SliderSetting minimalHealth = new SliderSetting("Minimal Health %", 50.0, 0.0, 100.0, 1.0);
    private final BoolSetting requireHover = new BoolSetting("Require Hover", false);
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
    private final ModeSetting refillOrder = new ModeSetting("Refill Order", "Closest To Mouse", "Closest To Mouse", "Random");
    private final FilterGroupSetting items = new FilterGroupSetting("Items");
    private final MultiSelectIntSetting slotsToRefill = new MultiSelectIntSetting(this.items, "Slots To Refill", 0, 1, 2, 3, 4, 5, 6, 7, 8);
    private final BoolSetting replaceCurrentItem = new BoolSetting(this.items, "Replace Current Item", false);
    private final MultiSelectSetting item = new MultiSelectSetting(this.items, "Item", "minecraft:tnt_minecart");
    private final MultiSelectIntSetting itemsSlotsToRefill = new MultiSelectIntSetting(this.items, "Slots To Refill", 0, 1, 2, 3, 4, 5, 6, 7, 8);
    private final BoolSetting itemsReplaceCurrentItem = new BoolSetting(this.items, "Replace Current Item", false);
    private final MultiSelectSetting itemsItem = new MultiSelectSetting(this.items, "Item", "minecraft:splash_potion");
    private final GroupSetting silentBehavior = new GroupSetting("Silent Behavior");
    private final RangeSetting reactionDelay = new RangeSetting(this.silentBehavior, "Reaction Delay", 0.0, 2000.0, 10.0);
    private final MultiKeybindSetting waitWhile = new MultiKeybindSetting(this.silentBehavior, "Wait While", "Attacking", "Using Item", "Breaking Block");

    private final Timer actionTimer = new Timer();
    private long nextActionAt;
    private long openAt;
    private long closeAt;

    public Refill() {
        super("Refill", "Automatically refills selected hotbar items", Category.COMBAT);
        registerSettings(activateOn, minimalHealth, requireHover, mouseSimulation, mouseMovement, mouseSpeed,
                overshoot, overshootChance, activationKey, hoverMode, inventoryMode, clientBehavior,
                autoOpenInventory, openDelay, autoCloseInventory, closeDelay, refillOrder, items, slotsToRefill,
                replaceCurrentItem, item, itemsSlotsToRefill, itemsReplaceCurrentItem, itemsItem, silentBehavior,
                reactionDelay, waitWhile);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        actionTimer.reset();
        openAt = 0L;
        nextActionAt = 0L;
        closeAt = 0L;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        nextActionAt = 0L;
        openAt = 0L;
        closeAt = 0L;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        nextActionAt = 0L;
        openAt = 0L;
        closeAt = 0L;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        if (self == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now < nextActionAt || (closeAt > 0L && now < closeAt)) {
            return;
        }
        if (!shouldActivate(self) || shouldWait(self)) {
            return;
        }
        if (!isActivationDown()) {
            return;
        }
        if (requireHover.get() && hoverMode.is("Hover Manually")) {
            return;
        }
        if (autoOpenInventory.get() && now < openAt) {
            return;
        }
        if (!actionTimer.hasElapsed(reactionDelayMs())) {
            return;
        }
        actionTimer.reset();
        List<Integer> destinations = destinations(self);
        Set<String> desired = desiredItems();
        boolean replace = replaceCurrentItem.get() || itemsReplaceCurrentItem.get();
        for (int destination : destinations) {
            ItemStack current = self.getInventory().getStack(destination);
            if (!needsRefill(current, desired, replace)) {
                continue;
            }
            int source = findSource(self, desired, destination);
            if (source < 0) {
                continue;
            }
            moveStack(self, source, destination);
            openAt = System.currentTimeMillis() + randomBetween(openDelay);
            if (inventoryMode.is("Client")) {
                InteractionManager.getInstance().clickSlot(destination, 0, false);
            }
            if (autoCloseInventory.get()) {
                closeAt = System.currentTimeMillis() + randomBetween(closeDelay);
            }
            return;
        }
        nextActionAt = System.currentTimeMillis() + Math.max(25L, randomBetween(reactionDelay));
    }

    private boolean shouldActivate(PlayerEntity self) {
        if (activateOn.isEnabled("Always")) {
            return true;
        }
        return self.getHealthPercentage() * 100.0 <= minimalHealth.get();
    }

    private boolean shouldWait(PlayerEntity self) {
        if (waitWhile.isEnabled("Using Item") && self.isUsingItem()) {
            return true;
        }
        if (waitWhile.isEnabled("Attacking") && TargetManager.current() != null
                && TargetManager.current().isAlive()) {
            return true;
        }
        return false;
    }

    private List<Integer> destinations(PlayerEntity self) {
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            slots.add(i);
        }
        if (refillOrder.is("Random")) {
            java.util.Collections.shuffle(slots);
        } else {
            int selected = self.getInventory().getSelectedSlot();
            slots.sort(Comparator.comparingInt(slot -> Math.abs(slot - selected)));
        }
        return slots;
    }

    private Set<String> desiredItems() {
        Set<String> desired = new LinkedHashSet<>();
        for (String path : item.getSelected()) {
            desired.add(normalize(path));
        }
        for (String path : itemsItem.getSelected()) {
            desired.add(normalize(path));
        }
        return desired;
    }

    private boolean needsRefill(ItemStack current, Set<String> desired, boolean replace) {
        if (desired.isEmpty()) {
            return false;
        }
        if (current.isEmpty()) {
            return true;
        }
        if (matches(current, desired)) {
            return false;
        }
        return replace;
    }

    private boolean matches(ItemStack stack, Set<String> desired) {
        if (stack.isEmpty()) {
            return false;
        }
        return desired.contains(normalize(stack.getItemId().path()));
    }

    private int findSource(PlayerEntity self, Set<String> desired, int destination) {
        List<ItemStack> main = self.getInventory().getMain();
        int best = -1;
        int bestCount = -1;
        for (int i = 9; i < main.size(); i++) {
            if (i == destination) {
                continue;
            }
            ItemStack stack = main.get(i);
            if (!matches(stack, desired)) {
                continue;
            }
            if (stack.getCount() > bestCount) {
                bestCount = stack.getCount();
                best = i;
            }
        }
        return best;
    }

    private void moveStack(PlayerEntity self, int source, int destination) {
        ItemStack from = self.getInventory().getStack(source);
        ItemStack to = self.getInventory().getStack(destination);
        if (from.isEmpty()) {
            return;
        }
        if (!to.isEmpty() && to.getItemId().equals(from.getItemId())
                && to.getCount() + from.getCount() <= from.getMaxCount()) {
            self.getInventory().setStack(destination,
                    new ItemStack(to.getItem(), to.getCount() + from.getCount(), to.getMaxDamage()));
            self.getInventory().setStack(source, ItemStack.EMPTY);
            return;
        }
        self.getInventory().setStack(destination, from);
        self.getInventory().setStack(source, to);
    }

    private boolean isActivationDown() {
        String key = activationKey.get();
        if (key == null || key.isBlank() || key.equalsIgnoreCase("Unbound")) {
            return true;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        String normalized = key.trim().toUpperCase(java.util.Locale.ROOT);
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
            default -> false;
        };
    }

    private long reactionDelayMs() {
        long base = randomBetween(reactionDelay);
        if (mouseMovement.is("Natural")) {
            base += (long) (Math.random() * Math.max(0.0, mouseSpeed.getLow()) * 0.02);
        }
        if (overshoot.get() && Math.random() * 100.0 < overshootChance.get()) {
            base += (long) Math.max(0.0, mouseSpeed.getLow() * 0.05);
        }
        return Math.max(25L, base);
    }

    private long randomBetween(RangeSetting setting) {
        double low = Math.max(0.0, setting.getLow());
        double high = Math.max(low, setting.getHigh());
        return (long) (low + Math.random() * (high - low));
    }

    private static String normalize(String value) {
        String normalized = value.toLowerCase(java.util.Locale.ROOT);
        int colon = normalized.indexOf(':');
        return colon >= 0 ? normalized.substring(colon + 1) : normalized;
    }
}

