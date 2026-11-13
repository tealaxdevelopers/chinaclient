 














package grim.modules.combat;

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
import grim.settings.BoolSetting;
import grim.settings.GroupSetting;
import grim.settings.ModeSetting;
import grim.settings.RangeSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

import java.util.concurrent.ThreadLocalRandom;

public final class AutoStunSlam extends Module {
    
    private final SliderSetting chance = new SliderSetting("Chance", 100.0, 1.0, 100.0, 1.0);
    private final ModeSetting trigger = new ModeSetting("Trigger", "Auto", "Auto", "On Attack");
    private final SliderSetting minFallDistance = new SliderSetting("Min Fall Distance", 1.5, 0.0, 12.0, 0.1);
    private final BoolSetting changeArmor = new BoolSetting("Change Armor", false);
    private final GroupSetting slotSwap = new GroupSetting("Slot Swap");
    private final ModeSetting swapType = new ModeSetting(this.slotSwap, "Swap Type", "Visible", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.slotSwap, "Switch Back", true);
    private final ModeSetting mode = new ModeSetting(this.slotSwap, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.slotSwap, "Switch Back Delay", 0.0, 1000.0, 10.0);
    private final RangeSetting maceDelay = new RangeSetting("Mace Delay", 1.0, 4.0, 1.0);

    private static final double TARGET_RANGE = 5.0;
    private static final double JUMP_IMPULSE = 0.42;

    private final Timer phaseTimer = new Timer();
    private final Timer idleTimer = new Timer();
    private final Timer slamTimer = new Timer();
    private int previousSlot = -1;
    private ItemStack previousBoots = ItemStack.EMPTY;
    private boolean armorSwapped;
    private boolean stunned;
    private double trackedFallDistance;
    private boolean firstAction = true;
    private boolean slamPrimed;

    public AutoStunSlam() {
        super("Auto Stun Slam", "Breaks shields then performs a mace slam", Category.COMBAT);
        registerSettings(chance, trigger, minFallDistance, changeArmor, slotSwap, swapType, switchBack, mode,
                switchBackDelay, maceDelay);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        firstAction = true;
        slamPrimed = false;
        stunned = false;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
        restoreArmor();
        stunned = false;
        trackedFallDistance = 0.0;
        firstAction = true;
        slamPrimed = false;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
        restoreArmor();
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
        if (player == null || world == null) {
            return;
        }
        if (trigger.is("On Attack") && client.getAttackCooldown() < 1.0) {
            return;
        }
        PlayerEntity target = findTarget(player, world);
        TargetManager.setCurrent(target);
        if (target == null) {
            idleTimer.reset();
            stunned = false;
            if (switchBack.get() && previousSlot >= 0
                    && idleTimer.hasElapsed((long) Math.max(0.0, switchBackDelay.getLow()))) {
                restoreSlot();
            }
            return;
        }
        idleTimer.reset();
        if (target.isShielded() && !stunned) {
            stun(player, target);
            return;
        }
        if (!target.isShielded()) {
            stunned = true;
        }
        slam(player, target);
    }

    private void stun(PlayerEntity player, PlayerEntity target) {
        if (!phaseTimer.hasElapsed(350) && !firstAction) {
            return;
        }
        if (ThreadLocalRandom.current().nextDouble(100.0) >= chance.get()) {
            phaseTimer.reset();
            firstAction = false;
            return;
        }
        if (mode.is("Auto")) {
            swapTo(player, "axe");
        }
        InteractionManager.getInstance().attack(target);
        stunned = true;
        phaseTimer.reset();
        slamPrimed = true;
        firstAction = false;
        slamTimer.reset();
    }

    private void slam(PlayerEntity player, PlayerEntity target) {
        if (!slamTimer.hasElapsed(slamDelayMillis()) && !slamPrimed) {
            return;
        }
        if (changeArmor.get() && !player.isOnGround() && !armorSwapped) {
            equipBestBoots(player);
        }
        if (player.isOnGround() && player.getFallDistance() < minFallDistance.get()) {
            player.setVelocity(player.getVelocity().withY(JUMP_IMPULSE));
            player.setOnGround(false);
            slamTimer.reset();
            return;
        }
        if (effectiveFallDistance(player) < minFallDistance.get() && player.getVelocity().y > -0.1) {
            return;
        }
        if (mode.is("Auto")) {
            swapTo(player, "mace");
        }
        InteractionManager.getInstance().attack(target);
        slamTimer.reset();
        slamPrimed = false;
        if (switchBack.get() && mode.is("Auto")) {
            restoreSlot();
        }
        if (armorSwapped) {
            restoreArmor();
        }
        stunned = false;
    }

    private long slamDelayMillis() {
        double low = Math.max(1.0, maceDelay.getLow());
        double high = Math.max(low, maceDelay.getHigh());
        double seconds = low + ThreadLocalRandom.current().nextDouble(high - low + 1.0);
        return (long) (seconds * 100.0);
    }

    private double effectiveFallDistance(PlayerEntity player) {
        if (player.isOnGround()) {
            trackedFallDistance = 0.0;
        } else if (player.getVelocity().y < 0.0) {
            trackedFallDistance += -player.getVelocity().y;
        }
        return Math.max(player.getFallDistance(), trackedFallDistance);
    }

    private PlayerEntity findTarget(PlayerEntity self, World world) {
        PlayerEntity closest = null;
        double best = TARGET_RANGE * TARGET_RANGE;
        for (PlayerEntity candidate : world.getPlayersInRange(self.getPos(), TARGET_RANGE)) {
            if (candidate == null || candidate.equals(self) || !candidate.isAlive()) {
                continue;
            }
            if (FriendManager.isFriend(candidate) || TeamManager.isTeammate(candidate)) {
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

    private void swapTo(PlayerEntity player, String kind) {
        int slot = findSlot(player, kind);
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

    private int findSlot(PlayerEntity player, String kind) {
        int best = -1;
        int bestTier = 0;
        int hotbar = Math.min(9, player.getInventory().getMain().size());
        for (int slot = 0; slot < hotbar; slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (stack.isEmpty()) {
                continue;
            }
            boolean matches = kind.equals("mace") ? stack.isMace() : stack.isAxe();
            if (!matches) {
                continue;
            }
            int tier = kind.equals("mace") ? 100 : materialTier(stack);
            if (tier > bestTier) {
                bestTier = tier;
                best = slot;
            }
        }
        return best;
    }

    private int materialTier(ItemStack stack) {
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

    private void equipBestBoots(PlayerEntity player) {
        ItemStack[] armor = player.getArmorItems();
        int bootsSlot = 3;
        ItemStack current = armor[bootsSlot];
        int bestTier = current.isEmpty() ? 0 : materialTier(current);
        int inventorySlot = -1;
        for (int slot = 0; slot < player.getInventory().getMain().size(); slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (stack.isEmpty() || !isBoots(stack)) {
                continue;
            }
            int tier = materialTier(stack);
            if (tier > bestTier) {
                bestTier = tier;
                inventorySlot = slot;
            }
        }
        if (inventorySlot < 0) {
            return;
        }
        previousBoots = current;
        armor[bootsSlot] = player.getInventory().getStack(inventorySlot);
        armorSwapped = true;
    }

    private boolean isBoots(ItemStack stack) {
        String path = stack.getItemId().path();
        return path.endsWith("_boots");
    }

    private void restoreArmor() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && armorSwapped) {
            player.getArmorItems()[3] = previousBoots;
        }
        armorSwapped = false;
        previousBoots = ItemStack.EMPTY;
    }

    private void restoreSlot() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && previousSlot >= 0) {
            player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
    }
}
