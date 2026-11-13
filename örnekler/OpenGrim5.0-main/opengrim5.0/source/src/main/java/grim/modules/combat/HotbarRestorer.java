 















package grim.modules.combat;

import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.*;
import grim.util.Timer;

import java.util.List;
import java.util.Random;

public final class HotbarRestorer extends Module {
    
    private final KeybindSetting loadKey = new KeybindSetting("Load Key", "Unbound");
    private final BoolSetting requireHover = new BoolSetting("Require Hover", false);
    private final MultiKeybindSetting takeFrom = new MultiKeybindSetting("Take From", "From Inventory", "From Hotbar");
    private final GroupSetting mouseSimulation = new GroupSetting("Mouse Simulation");
    private final ModeSetting mouseMovement = new ModeSetting(this.mouseSimulation, "Mouse Movement", "Natural", "Natural", "Straight");
    private final RangeSetting mouseSpeed = new RangeSetting(this.mouseSimulation, "Mouse Speed", 10.0, 3000.0, 10.0);
    private final BoolSetting overshoot = new BoolSetting(this.mouseSimulation, "Overshoot", false);
    private final SliderSetting overshootChance = new SliderSetting(this.mouseSimulation, "Overshoot Chance", 15.0, 0.0, 100.0, 1.0);
    private final KeybindSetting saveKey = new KeybindSetting("Save Key", "Unbound");
    private final ModeSetting hoverMode = new ModeSetting("Hover Mode", "Hover Manually", "Hover Manually", "Simulate Mouse");
    private final BoolSetting restoreReplacement = new BoolSetting("Restore Replacement", false);
    private final ModeSetting inventoryMode = new ModeSetting("Inventory Mode", "Silent", "Client", "Silent");
    private final GroupSetting clientBehavior = new GroupSetting("Client Behavior");
    private final BoolSetting autoOpenInventory = new BoolSetting(this.clientBehavior, "Auto Open Inventory", true);
    private final RangeSetting openDelay = new RangeSetting(this.clientBehavior, "Open Delay", 0.0, 2000.0, 10.0);
    private final BoolSetting autoCloseInventory = new BoolSetting(this.clientBehavior, "Auto Close Inventory", true);
    private final RangeSetting closeDelay = new RangeSetting(this.clientBehavior, "Close Delay", 0.0, 2000.0, 10.0);
    private final GroupSetting silentBehavior = new GroupSetting("Silent Behavior");
    private final RangeSetting reactionDelay = new RangeSetting(this.silentBehavior, "Reaction Delay", 0.0, 2000.0, 10.0);
    private final MultiKeybindSetting waitWhile = new MultiKeybindSetting(this.silentBehavior, "Wait While", "Attacking", "Using Item", "Breaking Block");

    
    private final ItemStack[] saved = new ItemStack[9];
    private final Timer actionTimer = new Timer();
    private final Timer openTimer = new Timer();
    private final Random random = new Random();
    private boolean snapshotTaken;

    public HotbarRestorer() {
        super("Hotbar Restorer", "Restores the hotbar to a saved state", Category.COMBAT);
        registerSettings(loadKey, requireHover, takeFrom, mouseSimulation, mouseMovement, mouseSpeed, overshoot, overshootChance, saveKey, hoverMode, restoreReplacement, inventoryMode, clientBehavior, autoOpenInventory, openDelay, autoCloseInventory, closeDelay, silentBehavior, reactionDelay, waitWhile);
        for (int i = 0; i < saved.length; i++) {
            saved[i] = ItemStack.EMPTY;
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        snapshotTaken = false;
        captureSnapshot();
        actionTimer.reset();
        openTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null && snapshotTaken) {
            restoreSnapshot(self);
        }
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        for (int i = 0; i < saved.length; i++) {
            saved[i] = ItemStack.EMPTY;
        }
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
        if (!snapshotTaken) {
            captureSnapshot();
        }
        if (requireHover.get() && client.getCurrentScreen() == null) {
            return;
        }
        if (self.isUsingItem() && waitWhile.isEnabled("Using Item")) {
            return;
        }
        if (!openTimer.hasElapsed(openDelayMillis())) {
            return;
        }
        if (!actionTimer.hasElapsed(actionDelayMillis())) {
            return;
        }
        if (overshoot.get() && random.nextDouble() * 100.0 < overshootChance.get()) {
            actionTimer.reset();
            return;
        }
        if (ensureHotbar(self)) {
            actionTimer.reset();
        }
    }

    private void captureSnapshot() {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null) {
            return;
        }
        for (int i = 0; i < saved.length; i++) {
            saved[i] = self.getInventory().getStack(i);
        }
        snapshotTaken = true;
    }

    private boolean ensureHotbar(PlayerEntity self) {
        List<ItemStack> main = self.getInventory().getMain();
        for (int slot = 0; slot < saved.length; slot++) {
            ItemStack wanted = saved[slot];
            if (wanted.isEmpty()) {
                continue;
            }
            ItemStack current = self.getInventory().getStack(slot);
            if (sameItem(current, wanted) && current.getCount() >= wanted.getCount()) {
                continue;
            }
            if (!current.isEmpty() && !restoreReplacement.get()) {
                continue;
            }
            int source = findSource(main, wanted, slot);
            if (source < 0) {
                continue;
            }
            ItemStack sourceStack = self.getInventory().getStack(source);
            self.getInventory().setStack(slot, sourceStack);
            self.getInventory().setStack(source, current.isEmpty() ? ItemStack.EMPTY : current);
            return true;
        }
        return false;
    }

    private void restoreSnapshot(PlayerEntity self) {
        List<ItemStack> main = self.getInventory().getMain();
        for (int slot = 0; slot < saved.length; slot++) {
            ItemStack wanted = saved[slot];
            if (wanted.isEmpty()) {
                continue;
            }
            ItemStack current = self.getInventory().getStack(slot);
            if (sameItem(current, wanted)) {
                continue;
            }
            if (!current.isEmpty() && !restoreReplacement.get()) {
                continue;
            }
            int source = findSource(main, wanted, slot);
            if (source < 0) {
                continue;
            }
            ItemStack sourceStack = self.getInventory().getStack(source);
            self.getInventory().setStack(slot, sourceStack);
            self.getInventory().setStack(source, current.isEmpty() ? ItemStack.EMPTY : current);
        }
    }

    private int findSource(List<ItemStack> main, ItemStack wanted, int skip) {
        boolean fromHotbar = takeFrom.isEnabled("From Hotbar");
        boolean fromInventory = takeFrom.isEnabled("From Inventory");
        int start = fromHotbar ? 0 : 9;
        int end = fromInventory ? main.size() : Math.min(9, main.size());
        if (!fromHotbar && !fromInventory) {
            start = 0;
            end = main.size();
        }
        for (int i = start; i < end; i++) {
            if (i == skip) {
                continue;
            }
            ItemStack candidate = main.get(i);
            if (sameItem(candidate, wanted) && !candidate.isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    private boolean sameItem(ItemStack first, ItemStack second) {
        if (first.isEmpty() || second.isEmpty()) {
            return first.isEmpty() && second.isEmpty();
        }
        return first.getItemId().equals(second.getItemId());
    }

    private long actionDelayMillis() {
        double delay = Math.max(50.0, reactionDelay.getLow());
        delay += Math.max(0.0, mouseSpeed.getLow());
        if (inventoryMode.is("Client")) {
            delay += Math.max(0.0, autoCloseInventory.get() ? closeDelay.getLow() : 0.0);
        }
        return Math.max(50L, Math.round(delay));
    }

    private long openDelayMillis() {
        if (!inventoryMode.is("Client") || !autoOpenInventory.get()) {
            return 0L;
        }
        return Math.max(0L, Math.round(openDelay.getLow()));
    }
}
