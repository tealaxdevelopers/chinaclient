 














package grim.modules.combat;

import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class ElytraSwapper extends Module {
    
    private final KeybindSetting activationKey = new KeybindSetting("Activation Key", "Unbound");
    private final BoolSetting autoFly = new BoolSetting("Auto Fly", false);
    private final RangeSetting clickDelay = new RangeSetting("Click Delay", 0.0, 500.0, 5.0);
    private final BoolSetting activateFirework = new BoolSetting("Activate Firework", false);
    private final BoolSetting requireHover = new BoolSetting("Require Hover", false);
    private final MultiKeybindSetting takeFrom = new MultiKeybindSetting("Take From", "From Inventory");
    private final GroupSetting mouseSimulation = new GroupSetting("Mouse Simulation");
    private final ModeSetting mouseMovement = new ModeSetting(this.mouseSimulation, "Mouse Movement", "Natural", "Natural", "Straight");
    private final RangeSetting mouseSpeed = new RangeSetting(this.mouseSimulation, "Mouse Speed", 10.0, 3000.0, 10.0);
    private final BoolSetting overshoot = new BoolSetting(this.mouseSimulation, "Overshoot", false);
    private final SliderSetting overshootChance = new SliderSetting(this.mouseSimulation, "Overshoot Chance", 15.0, 0.0, 100.0, 1.0);
    private final BoolSetting swapBackAfterLanding = new BoolSetting("Swap Back After Landing", false);
    private final ModeSetting hoverMode = new ModeSetting("Hover Mode", "Hover Manually", "Hover Manually", "Simulate Mouse");
    private final BoolSetting swapFirework = new BoolSetting("Swap Firework", false);
    private final BoolSetting allowHotbarQuickSwap = new BoolSetting("Allow Hotbar Quick Swap", false);
    private final ModeSetting inventoryMode = new ModeSetting("Inventory Mode", "Silent", "Client", "Silent");
    private final GroupSetting clientBehavior = new GroupSetting("Client Behavior");
    private final BoolSetting autoOpenInventory = new BoolSetting(this.clientBehavior, "Auto Open Inventory", true);
    private final RangeSetting openDelay = new RangeSetting(this.clientBehavior, "Open Delay", 0.0, 2000.0, 10.0);
    private final BoolSetting autoCloseInventory = new BoolSetting(this.clientBehavior, "Auto Close Inventory", true);
    private final RangeSetting closeDelay = new RangeSetting(this.clientBehavior, "Close Delay", 0.0, 2000.0, 10.0);
    private final GroupSetting silentBehavior = new GroupSetting("Silent Behavior");
    private final RangeSetting reactionDelay = new RangeSetting(this.silentBehavior, "Reaction Delay", 0.0, 2000.0, 10.0);
    private final MultiKeybindSetting waitWhile = new MultiKeybindSetting(this.silentBehavior, "Wait While", "Attacking", "Using Item", "Breaking Block");

    
    private static final int CHEST_SLOT = 2;

    private final Timer clickTimer = new Timer();
    private final Timer reactionTimer = new Timer();
    private final Timer fireworkTimer = new Timer();
    private final Random random = new Random();
    private ItemStack previousChest = ItemStack.EMPTY;
    private int elytraOriginSlot = -1;
    private boolean equippedByModule;

    public ElytraSwapper() {
        super("Elytra Swapper", "Swaps your chestplate with an elytra", Category.COMBAT);
        registerSettings(activationKey, autoFly, clickDelay, activateFirework, requireHover, takeFrom, mouseSimulation, mouseMovement, mouseSpeed, overshoot, overshootChance, swapBackAfterLanding, hoverMode, swapFirework, allowHotbarQuickSwap, inventoryMode, clientBehavior, autoOpenInventory, openDelay, autoCloseInventory, closeDelay, silentBehavior, reactionDelay, waitWhile);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        previousChest = ItemStack.EMPTY;
        elytraOriginSlot = -1;
        equippedByModule = false;
        clickTimer.reset();
        reactionTimer.reset();
        fireworkTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (equippedByModule) {
            PlayerEntity self = MinecraftClient.getInstance().getPlayer();
            if (self != null) {
                swapBack(self);
            }
        }
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        equippedByModule = false;
        previousChest = ItemStack.EMPTY;
        elytraOriginSlot = -1;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null) {
            return;
        }
        if (!reactionTimer.hasElapsed(reactionDelayMillis())) {
            return;
        }
        if (self.isUsingItem() && waitWhile.isEnabled("Using Item")) {
            return;
        }
        if (requireHover.get() && self.isOnGround()) {
            return;
        }
        if (inventoryMode.is("Client") && autoOpenInventory.get() && !reactionTimer.hasElapsed(openDelayMillis())) {
            return;
        }
        if (!clickTimer.hasElapsed(clickDelayMillis())) {
            return;
        }
        if (overshoot.get() && random.nextDouble() * 100.0 < overshootChance.get()) {
            clickTimer.reset();
            return;
        }
        ItemStack chest = self.getArmorItems()[CHEST_SLOT];
        if (chest.isElytra()) {
            if (autoFly.get() && !self.isOnGround()) {
                glide(self);
            }
            if (activateFirework.get() && !self.isOnGround() && fireworkTimer.hasElapsed(1000L)) {
                if (useFirework(self)) {
                    fireworkTimer.reset();
                }
            }
            if (swapBackAfterLanding.get() && self.isOnGround()) {
                swapBack(self);
            }
        } else {
            if (swapBackAfterLanding.get() && self.isOnGround()) {
                return;
            }
            int elytraSlot = findElytraSlot(self);
            if (elytraSlot >= 0 && canTakeFrom(elytraSlot)) {
                equipElytra(self, elytraSlot);
            }
        }
        if (inventoryMode.is("Client") && autoCloseInventory.get() && closeDelay.getLow() > 0.0) {
            clickTimer.reset();
        }
    }

    private void equipElytra(PlayerEntity self, int slot) {
        ItemStack[] armor = self.getArmorItems();
        ItemStack elytra = self.getInventory().getStack(slot);
        if (!elytra.isElytra()) {
            return;
        }
        previousChest = armor[CHEST_SLOT];
        elytraOriginSlot = slot;
        armor[CHEST_SLOT] = elytra;
        self.getInventory().setStack(slot, previousChest.isEmpty() ? ItemStack.EMPTY : previousChest);
        equippedByModule = true;
        clickTimer.reset();
    }

    private void swapBack(PlayerEntity self) {
        ItemStack chest = self.getArmorItems()[CHEST_SLOT];
        if (!chest.isElytra()) {
            equippedByModule = false;
            return;
        }
        ItemStack replacement = previousChest;
        if (replacement.isEmpty() || !isChestplate(replacement)) {
            replacement = findChestplateStack(self);
        }
        if (replacement.isEmpty()) {
            return;
        }
        int target = elytraOriginSlot;
        if (target < 0 || !self.getInventory().getStack(target).isEmpty()) {
            target = findEmptySlot(self);
        }
        if (target < 0) {
            return;
        }
        self.getArmorItems()[CHEST_SLOT] = replacement;
        self.getInventory().setStack(target, chest);
        previousChest = ItemStack.EMPTY;
        elytraOriginSlot = -1;
        equippedByModule = false;
        clickTimer.reset();
    }

    private void glide(PlayerEntity self) {
        Vec3d velocity = self.getVelocity();
        if (velocity.y > -0.3 || velocity.horizontalLength() < 0.05) {
            return;
        }
        Vec3d look = RotationUtil.lookVector(self.getYaw(), 0.0f);
        double speed = Math.max(0.35, velocity.horizontalLength());
        self.setVelocity(new Vec3d(look.x * speed, -0.35, look.z * speed));
    }

    private boolean useFirework(PlayerEntity self) {
        int slot = findItemSlot(self, "firework_rocket");
        if (slot < 0) {
            return false;
        }
        ItemStack firework = self.getInventory().getStack(slot);
        if (firework.isEmpty()) {
            return false;
        }
        if (swapFirework.get()) {
            ItemStack offhand = self.getOffHandStack();
            self.setOffHandStack(firework);
            self.getInventory().setStack(slot, offhand.isEmpty() ? ItemStack.EMPTY : offhand);
            return InteractionManager.getInstance().useItem(firework, -1);
        }
        if (slot < 9) {
            self.getInventory().setSelectedSlot(slot);
        }
        return InteractionManager.getInstance().useItem(firework, slot);
    }

    private int findElytraSlot(PlayerEntity self) {
        List<ItemStack> main = self.getInventory().getMain();
        int start = canTakeFromHotbar() ? 0 : 9;
        for (int i = start; i < main.size() && i < 41; i++) {
            if (main.get(i).isElytra()) {
                return i;
            }
        }
        return -1;
    }

    private int findChestplate(PlayerEntity self) {
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 0; i < main.size() && i < 41; i++) {
            if (isChestplate(main.get(i))) {
                return i;
            }
        }
        return -1;
    }

    private int findEmptySlot(PlayerEntity self) {
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 9; i < main.size() && i < 36; i++) {
            if (main.get(i).isEmpty()) {
                return i;
            }
        }
        for (int i = 0; i < 9; i++) {
            if (main.get(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    private ItemStack findChestplateStack(PlayerEntity self) {
        int slot = findChestplate(self);
        return slot < 0 ? ItemStack.EMPTY : self.getInventory().getStack(slot);
    }

    private boolean isChestplate(ItemStack stack) {
        if (stack.isEmpty() || stack.isElytra() || !stack.isArmor()) {
            return false;
        }
        String path = stack.getItemId().path().toLowerCase(Locale.ROOT);
        return path.contains("chestplate");
    }

    private int findItemSlot(PlayerEntity self, String suffix) {
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 0; i < main.size() && i < 41; i++) {
            ItemStack stack = main.get(i);
            if (!stack.isEmpty() && stack.getItemId().path().toLowerCase(Locale.ROOT).endsWith(suffix)) {
                return i;
            }
        }
        return -1;
    }

    private boolean canTakeFrom(int slot) {
        if (slot < 9) {
            return allowHotbarQuickSwap.get() || takeFrom.isEnabled("From Hotbar");
        }
        return takeFrom.isEnabled("From Inventory");
    }

    private boolean canTakeFromHotbar() {
        return allowHotbarQuickSwap.get() || takeFrom.isEnabled("From Hotbar");
    }

    private long clickDelayMillis() {
        return Math.max(50L, Math.round(clickDelay.getHigh()));
    }

    private long reactionDelayMillis() {
        return Math.max(0L, Math.round(reactionDelay.getLow()));
    }

    private long openDelayMillis() {
        if (!inventoryMode.is("Client") || !autoOpenInventory.get()) {
            return 0L;
        }
        return Math.max(0L, Math.round(openDelay.getLow()));
    }
}
