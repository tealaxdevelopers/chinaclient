 














package grim.modules.combat;

import grim.game.Entity;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.BoolSetting;
import grim.settings.GroupSetting;
import grim.settings.ModeSetting;
import grim.settings.MultiSelectSetting;
import grim.settings.RangeSetting;
import grim.util.Timer;

import java.util.List;
import java.util.Locale;

public final class SpearReach extends Module {
    
    private final MultiSelectSetting allowedItems = new MultiSelectSetting("Allowed Items");
    private final GroupSetting slotSwap = new GroupSetting("Slot Swap");
    private final ModeSetting swapType = new ModeSetting(this.slotSwap, "Swap Type", "Visible", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.slotSwap, "Switch Back", true);
    private final ModeSetting mode = new ModeSetting(this.slotSwap, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.slotSwap, "Switch Back Delay", 0.0, 1000.0, 10.0);

    private static final double SPEAR_REACH = 5.5;
    private static final double VANILLA_REACH = 3.0;

    private final Timer restoreTimer = new Timer();
    private int previousSlot = -1;
    private int silentSlot = -1;
    private int silentSource = -1;
    private ItemStack silentOriginal = ItemStack.EMPTY;
    private Entity attackTarget;
    private boolean swapped;

    public SpearReach() {
        super("Spear Reach", "Extends reach through spear attribute swapping", Category.COMBAT);
        registerSettings(allowedItems, slotSwap, swapType, switchBack, mode, switchBackDelay);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
    }

    @Override
    public void onAttack(Entity entity) {
        if (!isEnabled() || mode.is("Manual") || !(entity instanceof PlayerEntity target)) {
            return;
        }
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null || !target.isAlive()) {
            return;
        }
        double distance = target.getPos().distanceTo(self.getEyePos());
        if (distance <= VANILLA_REACH || distance > SPEAR_REACH) {
            return;
        }
        if (isAllowedSpear(self.getMainHandStack())) {
            return;
        }
        int slot = findSpearSlot(self);
        if (slot < 0 || slot == self.getInventory().getSelectedSlot()) {
            return;
        }
        applySwap(self, slot);
        attackTarget = target;
        swapped = true;
        restoreTimer.reset();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        if (!swapped) {
            return;
        }
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null) {
            return;
        }
        if (!switchBack.get()) {
            return;
        }
        if (attackTarget == null || !attackTarget.isAlive()
                || attackTarget.getPos().distanceTo(self.getEyePos()) > SPEAR_REACH
                || restoreTimer.hasElapsed(restoreDelay())) {
            restoreSlot();
        }
    }

    private void applySwap(PlayerEntity self, int slot) {
        if (swapType.is("Silent")) {
            int hotbar = self.getInventory().getSelectedSlot();
            silentOriginal = self.getInventory().getStack(hotbar);
            silentSlot = hotbar;
            silentSource = slot;
            self.getInventory().setStack(hotbar, self.getInventory().getStack(slot));
            self.getInventory().setStack(slot, silentOriginal);
            return;
        }
        if (previousSlot < 0) {
            previousSlot = self.getInventory().getSelectedSlot();
        }
        self.getInventory().setSelectedSlot(slot);
    }

    private int findSpearSlot(PlayerEntity self) {
        List<ItemStack> main = self.getInventory().getMain();
        int bestSlot = -1;
        double bestScore = -1.0;
        for (int i = 0; i < Math.min(9, main.size()); i++) {
            double score = spearScore(main.get(i));
            if (score > bestScore) {
                bestScore = score;
                bestSlot = i;
            }
        }
        if (bestSlot >= 0) {
            return bestSlot;
        }
        for (int i = 9; i < main.size(); i++) {
            if (spearScore(main.get(i)) < 0.0) {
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

    private double spearScore(ItemStack stack) {
        if (!isAllowedSpear(stack)) {
            return -1.0;
        }
        String path = normalize(stack.getItemId().path());
        if (path.contains("netherite")) {
            return 6.0;
        }
        if (path.contains("diamond")) {
            return 5.0;
        }
        if (path.contains("iron")) {
            return 4.0;
        }
        if (path.contains("golden")) {
            return 3.0;
        }
        if (path.contains("stone")) {
            return 2.0;
        }
        if (path.contains("wooden")) {
            return 1.0;
        }
        return 0.5;
    }

    private boolean isAllowedSpear(ItemStack stack) {
        if (stack.isEmpty() || !stack.isSpear()) {
            return false;
        }
        if (allowedItems.getSelected().isEmpty()) {
            return true;
        }
        String path = normalize(stack.getItemId().path());
        for (String selected : allowedItems.getSelected()) {
            String normalized = normalize(selected);
            if (normalized.equals(path) || normalized.equals("spear")) {
                return true;
            }
        }
        return false;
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

    private long restoreDelay() {
        double low = Math.max(0.0, switchBackDelay.getLow());
        double high = Math.max(low, switchBackDelay.getHigh());
        return (long) (low + Math.random() * (high - low));
    }

    private void restoreSlot() {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null) {
            if (silentSlot >= 0 && silentSource >= 0) {
                ItemStack spear = self.getInventory().getStack(silentSlot);
                self.getInventory().setStack(silentSlot, silentOriginal);
                self.getInventory().setStack(silentSource, spear);
            } else if (previousSlot >= 0) {
                self.getInventory().setSelectedSlot(previousSlot);
            }
        }
        previousSlot = -1;
        silentSlot = -1;
        silentSource = -1;
        silentOriginal = ItemStack.EMPTY;
        attackTarget = null;
        swapped = false;
        restoreTimer.reset();
    }

    private static String normalize(String value) {
        String normalized = value.toLowerCase(Locale.ROOT);
        int colon = normalized.indexOf(':');
        return colon >= 0 ? normalized.substring(colon + 1) : normalized;
    }
}
