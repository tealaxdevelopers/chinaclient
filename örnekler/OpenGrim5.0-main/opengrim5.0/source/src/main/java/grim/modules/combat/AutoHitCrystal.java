 













package grim.modules.combat;

import grim.game.Entity;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.BoolSetting;
import grim.settings.GroupSetting;
import grim.settings.KeybindSetting;
import grim.settings.ModeSetting;
import grim.settings.MultiSelectSetting;
import grim.settings.RangeSetting;
import grim.util.Timer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class AutoHitCrystal extends Module {
    
    private final ModeSetting limitCrystal = new ModeSetting("Limit Crystal", "Infinite", "Single", "Double", "Infinite");
    private final GroupSetting cancelOnUse = new GroupSetting("Cancel On Use");
    private final MultiSelectSetting items = new MultiSelectSetting(this.cancelOnUse, "Items");
    private final ModeSetting mode = new ModeSetting(this.cancelOnUse, "Mode", "All Items", "All Items", "Allow Shielding", "Specific Items");
    private final RangeSetting placeDelay = new RangeSetting("Place Delay", 0.0, 20.0, 1.0);
    private final GroupSetting slotSwap = new GroupSetting("Slot Swap");
    private final RangeSetting switchDelay = new RangeSetting(this.slotSwap, "Switch Delay", 0.0, 1000.0, 50.0);
    private final ModeSetting swapType = new ModeSetting(this.slotSwap, "Swap Type", "Visible", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.slotSwap, "Switch Back", true);
    private final ModeSetting slotSwapMode = new ModeSetting(this.slotSwap, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.slotSwap, "Switch Back Delay", 0.0, 1000.0, 10.0);
    private final MultiSelectSetting workWithItems = new MultiSelectSetting("Work With Items");
    private final KeybindSetting activationKey = new KeybindSetting("Activation Key", "Mouse Right");
    private final BoolSetting simulateMouse = new BoolSetting("Simulate Mouse", false);

    private static final double SCAN_RANGE = 6.0;
    private static final long TICK_MILLIS = 50L;

    private final Timer actionTimer = new Timer();
    private final Timer idleTimer = new Timer();
    private final Timer weaponTimer = new Timer();
    private int previousSlot = -1;
    private boolean firstAction = true;

    public AutoHitCrystal() {
        super("Auto Hit Crystal", "Automatically breaks nearby crystals", Category.COMBAT);
        registerSettings(limitCrystal, cancelOnUse, items, mode, placeDelay, slotSwap, switchDelay, swapType,
                switchBack, slotSwapMode, switchBackDelay, workWithItems, activationKey, simulateMouse);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        firstAction = true;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
        firstAction = true;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        World world = client.getWorld();
        if (player == null || world == null || !isActivationSatisfied()) {
            return;
        }
        if (isCancelled(player) || !worksWithHeldItem(player)) {
            return;
        }
        List<Entity> crystals = findCrystals(player, world);
        if (crystals.isEmpty()) {
            idleTimer.reset();
            if (switchBack.get() && previousSlot >= 0
                    && idleTimer.hasElapsed((long) Math.max(0.0, switchBackDelay.getLow()))) {
                restoreSlot();
            }
            return;
        }
        idleTimer.reset();
        if (!actionTimer.hasElapsed(delayMillis()) && !firstAction) {
            return;
        }
        int limit = limitCount();
        int broken = 0;
        for (Entity crystal : crystals) {
            if (broken >= limit) {
                break;
            }
            if (!crystal.isAlive() || crystal.distanceTo(player) > SCAN_RANGE) {
                continue;
            }
            if (slotSwapMode.is("Auto") && weaponTimer.hasElapsed((long) Math.max(0.0, switchDelay.getLow()))) {
                if (swapToWeapon(player)) {
                    weaponTimer.reset();
                }
            }
            InteractionManager.getInstance().attack(crystal);
            if (simulateMouse.get()) {
                InteractionManager.getInstance().swingHand(true);
            }
            broken++;
        }
        if (broken > 0) {
            actionTimer.reset();
            firstAction = false;
            if (switchBack.get() && !slotSwapMode.is("Manual")) {
                restoreSlot();
            }
        }
    }

    private long delayMillis() {
        double low = Math.max(0.0, placeDelay.getLow());
        double high = Math.max(low, placeDelay.getHigh());
        double ticks = low + ThreadLocalRandom.current().nextDouble(high - low + 1.0);
        return (long) (ticks * TICK_MILLIS);
    }

    private int limitCount() {
        return switch (limitCrystal.get()) {
            case "Single" -> 1;
            case "Double" -> 2;
            default -> Integer.MAX_VALUE;
        };
    }

    private List<Entity> findCrystals(PlayerEntity player, World world) {
        List<Entity> result = new ArrayList<>();
        for (Entity entity : world.getEntitiesInRange(player.getPos(), SCAN_RANGE)) {
            if (entity == null || entity.equals(player) || !entity.isAlive()) {
                continue;
            }
            if (isCrystal(entity)) {
                result.add(entity);
            }
        }
        result.sort(Comparator.comparingDouble(entity -> entity.squaredDistanceTo(player)));
        return result;
    }

    private boolean isCrystal(Entity entity) {
        String name = entity.getDisplayName().toLowerCase(Locale.ROOT);
        return name.contains("end_crystal") || name.contains("end crystal") || name.equals("crystal");
    }

    private boolean isCancelled(PlayerEntity player) {
        ItemStack held = player.getMainHandStack();
        if (held.isEmpty()) {
            return false;
        }
        if (mode.is("All Items")) {
            return true;
        }
        if (mode.is("Allow Shielding") && player.isShielded()) {
            return true;
        }
        return mode.is("Specific Items") && items.isEnabled(held.getItemId().toString());
    }

    private boolean isActivationSatisfied() {
        return !"Unbound".equalsIgnoreCase(activationKey.get());
    }

    private boolean worksWithHeldItem(PlayerEntity player) {
        if (workWithItems.getSelected().isEmpty()) {
            return true;
        }
        return workWithItems.isEnabled(player.getMainHandStack().getItemId().toString());
    }

    private boolean swapToWeapon(PlayerEntity player) {
        int slot = findWeaponSlot(player);
        if (slot < 0 || slot == player.getInventory().getSelectedSlot()) {
            return false;
        }
        if (previousSlot < 0) {
            previousSlot = player.getInventory().getSelectedSlot();
        }
        if (swapType.is("Silent")) {
            InteractionManager.getInstance().setSelectedSlot(slot);
        } else {
            player.getInventory().setSelectedSlot(slot);
        }
        return true;
    }

    private int findWeaponSlot(PlayerEntity player) {
        int best = -1;
        int bestScore = 0;
        int hotbar = Math.min(9, player.getInventory().getMain().size());
        for (int slot = 0; slot < hotbar; slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (stack.isEmpty()) {
                continue;
            }
            int score = stack.isSword() ? 4 : stack.isAxe() ? 3 : stack.isPickaxe() ? 2 : 0;
            if (score > bestScore) {
                bestScore = score;
                best = slot;
            }
        }
        return best;
    }

    private void restoreSlot() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && previousSlot >= 0) {
            player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
    }
}
