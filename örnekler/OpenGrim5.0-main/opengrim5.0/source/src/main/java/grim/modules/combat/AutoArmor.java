 













package grim.modules.combat;

import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.*;
import grim.util.Timer;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class AutoArmor extends Module {
    
    private final MultiKeybindSetting activateOn = new MultiKeybindSetting("Activate On", "Always");
    private final SliderSetting minimalHealth = new SliderSetting("Minimal Health %", 50.0, 0.0, 100.0, 1.0);
    private final BoolSetting requireHover = new BoolSetting("Require Hover", false);
    private final MultiKeybindSetting takeFrom = new MultiKeybindSetting("Take From", "From Inventory");
    private final BoolSetting ignoreElytra = new BoolSetting("Ignore Elytra", false);
    private final SliderSetting minimumDurability = new SliderSetting("Minimum Durability", 15.0, 0.0, 50.0, 1.0);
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

    private final Timer swapTimer = new Timer();
    private int nextArmorSlot;

    public AutoArmor() {
        super("Auto Armor", "Automatically replaces worn armor", Category.COMBAT);
        registerSettings(activateOn, minimalHealth, requireHover, takeFrom, ignoreElytra, minimumDurability,
                mouseSimulation, mouseMovement, mouseSpeed, overshoot, overshootChance, activationKey,
                hoverMode, inventoryMode, clientBehavior, autoOpenInventory, openDelay, autoCloseInventory,
                closeDelay, silentBehavior, reactionDelay, waitWhile);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        swapTimer.reset();
        nextArmorSlot = 0;
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !swapTimer.hasElapsed(reactionDelayMs())) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        if (player == null) {
            return;
        }
        if (!activateOn.isEnabled("Always") && "Unbound".equalsIgnoreCase(activationKey.get())) {
            return;
        }
        if (player.getHealthPercentage() * 100.0 < minimalHealth.get()) {
            return;
        }
        if (requireHover.get() && client.getCurrentScreen() == null) {
            return;
        }
        if (waitWhile.isEnabled("Attacking")
                && (TargetManager.current() != null || player.isSwinging())) {
            return;
        }
        if (waitWhile.isEnabled("Using Item") && player.isUsingItem()) {
            return;
        }
        if (waitWhile.isEnabled("Breaking Block")
                && player.isSwinging() && TargetManager.current() == null) {
            return;
        }
        ItemStack[] armor = player.getArmorItems();
        for (int offset = 0; offset < armor.length; offset++) {
            int slot = (nextArmorSlot + offset) % armor.length;
            if (ignoreElytra.get() && slot == 2 && armor[slot].isElytra()) {
                continue;
            }
            int inventorySlot = findUpgrade(player, slot, armor[slot]);
            if (inventorySlot < 0) {
                continue;
            }
            ItemStack replacement = player.getInventory().getStack(inventorySlot);
            ItemStack previous = armor[slot];
            armor[slot] = replacement;
            player.getInventory().setStack(inventorySlot, previous.isEmpty() ? ItemStack.EMPTY : previous);
            nextArmorSlot = (slot + 1) % armor.length;
            swapTimer.reset();
            return;
        }
        swapTimer.reset();
    }

    private int findUpgrade(PlayerEntity player, int armorSlot, ItemStack current) {
        List<ItemStack> main = player.getInventory().getMain();
        int end = takeFrom.isEnabled("From Hotbar") && !takeFrom.isEnabled("From Inventory")
                ? Math.min(9, main.size()) : main.size();
        double currentScore = score(current);
        int bestSlot = -1;
        double bestScore = currentScore;
        for (int i = 0; i < end; i++) {
            ItemStack stack = main.get(i);
            if (stack.isEmpty() || !fitsSlot(stack, armorSlot)) {
                continue;
            }
            if (stack == current) {
                continue;
            }
            if (ignoreElytra.get() && stack.isElytra()) {
                continue;
            }
            if (!durableEnough(stack)) {
                continue;
            }
            double score = score(stack);
            if (score > bestScore + 0.01) {
                bestScore = score;
                bestSlot = i;
            }
        }
        return bestSlot;
    }

    private boolean fitsSlot(ItemStack stack, int armorSlot) {
        if (!stack.isArmor()) {
            return false;
        }
        String path = stack.getItemId().path();
        return switch (armorSlot) {
            case 0 -> path.endsWith("_boots");
            case 1 -> path.endsWith("_leggings");
            case 2 -> path.endsWith("_chestplate") || path.equals("elytra");
            case 3 -> path.endsWith("_helmet") || path.equals("turtle_helmet");
            default -> false;
        };
    }

    private boolean durableEnough(ItemStack stack) {
        if (!stack.isDamageable()) {
            return true;
        }
        double remaining = 1.0 - (double) stack.getDamage() / Math.max(1, stack.getMaxDamage());
        return remaining * 100.0 >= minimumDurability.get();
    }

    private double score(ItemStack stack) {
        if (stack.isEmpty() || !stack.isArmor()) {
            return 0.0;
        }
        String path = stack.getItemId().path();
        double material = 0.0;
        if (path.contains("netherite")) {
            material = 6.0;
        } else if (path.contains("diamond")) {
            material = 5.0;
        } else if (path.contains("iron")) {
            material = 4.0;
        } else if (path.contains("turtle") || path.equals("elytra")) {
            material = 4.0;
        } else if (path.contains("golden") || path.contains("chainmail")) {
            material = 3.0;
        } else if (path.contains("leather")) {
            material = 2.0;
        }
        double durability = 1.0;
        if (stack.isDamageable()) {
            durability = 1.0 - (double) stack.getDamage() / Math.max(1, stack.getMaxDamage());
        }
        return material * 100.0 + durability * 30.0;
    }

    private long reactionDelayMs() {
        double value = reactionDelay.getLow()
                + ThreadLocalRandom.current().nextDouble(Math.max(0.0, reactionDelay.getHigh() - reactionDelay.getLow()));
        return Math.max(50L, (long) value);
    }
}
