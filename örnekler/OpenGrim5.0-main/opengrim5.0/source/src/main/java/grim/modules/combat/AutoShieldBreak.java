 














package grim.modules.combat;

import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.GroupSetting;
import grim.settings.ModeSetting;
import grim.settings.MultiSelectSetting;
import grim.settings.RangeSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

import java.util.concurrent.ThreadLocalRandom;

public final class AutoShieldBreak extends Module {
    
    private final ModeSetting disableMode = new ModeSetting("Disable Mode", "Stun", "Single", "Stun", "Spam");
    private final BoolSetting ignoreFriends = new BoolSetting("Ignore Friends", true);
    private final RangeSetting range = new RangeSetting("Range", 1.0, 6.0, 0.1);
    private final BoolSetting ignoreWalls = new BoolSetting("Ignore Walls", false);
    private final SliderSetting stunChance = new SliderSetting("Stun Chance", 100.0, 1.0, 100.0, 1.0);
    private final GroupSetting slotSwap = new GroupSetting("Slot Swap");
    private final RangeSetting switchDelay = new RangeSetting(this.slotSwap, "Switch Delay", 0.0, 1000.0, 50.0);
    private final ModeSetting swapType = new ModeSetting(this.slotSwap, "Swap Type", "Visible", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.slotSwap, "Switch Back", true);
    private final ModeSetting mode = new ModeSetting(this.slotSwap, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.slotSwap, "Switch Back Delay", 0.0, 1000.0, 10.0);
    private final GroupSetting cancelOnUse = new GroupSetting("Cancel On Use");
    private final MultiSelectSetting items = new MultiSelectSetting(this.cancelOnUse, "Items");
    private final ModeSetting cancelOnUseMode = new ModeSetting(this.cancelOnUse, "Mode", "All Items", "All Items", "Allow Shielding", "Specific Items");
    private final ModeSetting attackMode = new ModeSetting("Attack Mode", "Auto", "Auto", "Manual");
    private final RangeSetting spamCPS = new RangeSetting("Spam CPS", 1.0, 20.0, 1.0);
    private final BoolSetting simulateMouse = new BoolSetting("Simulate Mouse", false);

    private final Timer attackTimer = new Timer();
    private final Timer idleTimer = new Timer();
    private final Timer swapTimer = new Timer();
    private final Timer stunTimer = new Timer();
    private int previousSlot = -1;
    private Entity lastTarget;
    private boolean stunned;
    private boolean firstAction = true;

    public AutoShieldBreak() {
        super("Auto Shield Break", "Automatically breaks enemy shields", Category.COMBAT);
        registerSettings(disableMode, ignoreFriends, range, ignoreWalls, stunChance, slotSwap, switchDelay,
                swapType, switchBack, mode, switchBackDelay, cancelOnUse, items, cancelOnUseMode, attackMode,
                spamCPS, simulateMouse);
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
        lastTarget = null;
        stunned = false;
        firstAction = true;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
        lastTarget = null;
        stunned = false;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        World world = client.getWorld();
        if (player == null || world == null || isCancelled(player)) {
            return;
        }
        PlayerEntity target = findTarget(player, world);
        TargetManager.setCurrent(target);
        if (target == null) {
            idleTimer.reset();
            lastTarget = null;
            stunned = false;
            if (switchBack.get() && previousSlot >= 0
                    && idleTimer.hasElapsed((long) Math.max(0.0, switchBackDelay.getLow()))) {
                restoreSlot();
            }
            return;
        }
        idleTimer.reset();
        if (lastTarget != target) {
            lastTarget = target;
            stunned = false;
        }
        if (!target.isShielded()) {
            stunned = false;
            return;
        }
        if (disableMode.is("Stun") && stunned && stunTimer.hasElapsed(800)) {
            stunned = false;
        }
        if (disableMode.is("Single") && stunned) {
            return;
        }
        if (!attackTimer.hasElapsed(nextDelay())) {
            if (!firstAction) {
                return;
            }
        }
        if (mode.is("Auto") && swapTimer.hasElapsed((long) Math.max(0.0, switchDelay.getLow()))) {
            swapToAxe(player);
            swapTimer.reset();
        }
        if (attackMode.is("Manual") && client.getAttackCooldown() < 1.0) {
            return;
        }
        if (disableMode.is("Stun")
                && ThreadLocalRandom.current().nextDouble(100.0) >= stunChance.get()) {
            attackTimer.reset();
            firstAction = false;
            return;
        }
        InteractionManager.getInstance().attack(target);
        if (simulateMouse.get()) {
            InteractionManager.getInstance().swingHand(true);
        }
        attackTimer.reset();
        firstAction = false;
        if (disableMode.is("Single") || disableMode.is("Stun")) {
            stunned = true;
            stunTimer.reset();
        }
    }

    private long nextDelay() {
        if (disableMode.is("Spam")) {
            double low = Math.max(1.0, spamCPS.getLow());
            double high = Math.max(low, spamCPS.getHigh());
            double cps = low + ThreadLocalRandom.current().nextDouble(high - low + 1.0);
            return (long) Math.max(50.0, 1000.0 / cps);
        }
        return disableMode.is("Stun") ? 350L : 500L;
    }

    private PlayerEntity findTarget(PlayerEntity self, World world) {
        PlayerEntity closest = null;
        double best = range.getHigh() * range.getHigh();
        for (PlayerEntity candidate : world.getPlayersInRange(self.getPos(), range.getHigh())) {
            if (!isValidTarget(self, candidate)) {
                continue;
            }
            if (!candidate.isShielded()) {
                continue;
            }
            if (ignoreWalls.get() && !hasLineOfSight(self, candidate)) {
                continue;
            }
            double distance = candidate.getPos().squaredDistanceTo(self.getPos());
            if (distance <= best) {
                best = distance;
                closest = candidate;
            }
        }
        return closest;
    }

    private boolean isValidTarget(PlayerEntity self, PlayerEntity candidate) {
        if (candidate == null || candidate.equals(self) || !candidate.isAlive()) {
            return false;
        }
        return !ignoreFriends.get() || (!FriendManager.isFriend(candidate) && !TeamManager.isTeammate(candidate));
    }

    private boolean hasLineOfSight(PlayerEntity self, PlayerEntity target) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return false;
        }
        Vec3d start = self.getEyePos();
        Vec3d end = target.getEyePos();
        return world.raycast(start, end, 0.25).isEmpty();
    }

    private boolean isCancelled(PlayerEntity player) {
        if (!player.isUsingItem()) {
            return false;
        }
        ItemStack held = player.getActiveItem();
        if (held.isEmpty()) {
            return false;
        }
        if (cancelOnUseMode.is("All Items")) {
            return true;
        }
        if (cancelOnUseMode.is("Allow Shielding") && player.isShielded()) {
            return true;
        }
        return cancelOnUseMode.is("Specific Items") && items.isEnabled(held.getItemId().toString());
    }

    private void swapToAxe(PlayerEntity player) {
        int slot = findAxeSlot(player);
        if (slot < 0 || slot == player.getInventory().getSelectedSlot()) {
            return;
        }
        if (previousSlot < 0) {
            previousSlot = player.getInventory().getSelectedSlot();
        }
        if (swapType.is("Silent")) {
            InteractionManager.getInstance().setSelectedSlot(slot);
        } else {
            player.getInventory().setSelectedSlot(slot);
        }
    }

    private int findAxeSlot(PlayerEntity player) {
        int best = -1;
        int bestTier = 0;
        int hotbar = Math.min(9, player.getInventory().getMain().size());
        for (int slot = 0; slot < hotbar; slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (stack.isEmpty() || !stack.isAxe()) {
                continue;
            }
            int tier = axeTier(stack);
            if (tier > bestTier) {
                bestTier = tier;
                best = slot;
            }
        }
        return best;
    }

    private int axeTier(ItemStack stack) {
        String path = stack.getItemId().path();
        if (path.startsWith("netherite_")) {
            return 6;
        }
        if (path.startsWith("diamond_")) {
            return 5;
        }
        if (path.startsWith("iron_")) {
            return 4;
        }
        if (path.startsWith("golden_")) {
            return 3;
        }
        if (path.startsWith("stone_")) {
            return 2;
        }
        return path.startsWith("wooden_") ? 1 : 0;
    }

    private void restoreSlot() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && previousSlot >= 0) {
            player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
    }
}
