 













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
import grim.settings.ModeSetting;
import grim.settings.MultiKeybindSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class AutoClicker extends Module {
    
    private final BoolSetting randomizeSpeed = new BoolSetting("Randomize Speed", true);
    private final MultiKeybindSetting conditions = new MultiKeybindSetting("Conditions", "Holding Weapon", "Not Using Item");
    private final BoolSetting simulateExhaust = new BoolSetting("Simulate Exhaust", false);
    private final BoolSetting inventory = new BoolSetting("Inventory", false);
    private final ModeSetting clickPattern = new ModeSetting("Click Pattern", "Jitter", "Jitter", "Stabilized", "Butterfly");
    private final MultiKeybindSetting mouseButtons = new MultiKeybindSetting("Mouse Buttons", "Left Click", "Right Click");
    private final BoolSetting randomize = new BoolSetting("Randomize", true);
    private final SliderSetting leftCPS = new SliderSetting("Left CPS", 12.0, 1.0, 20.0, 1.0);
    private final BoolSetting allowBreakingBlocks = new BoolSetting("Allow Breaking Blocks", true);
    private final SliderSetting rightCPS = new SliderSetting("Right CPS", 12.0, 1.0, 20.0, 1.0);

    private final Timer leftTimer = new Timer();
    private final Timer rightTimer = new Timer();
    private int leftClicks;
    private int rightClicks;
    private boolean butterflyToggle;

    public AutoClicker() {
        super("Auto Clicker", "Automatically clicks while holding the attack key", Category.COMBAT);
        registerSettings(randomizeSpeed, conditions, simulateExhaust, inventory, clickPattern, mouseButtons,
                randomize, leftCPS, allowBreakingBlocks, rightCPS);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        leftTimer.reset();
        rightTimer.reset();
        leftClicks = 0;
        rightClicks = 0;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        if (player == null || client.getWorld() == null) {
            return;
        }
        if (client.getCurrentScreen() != null && !inventory.get()) {
            return;
        }
        if (conditions.isEnabled("Holding Weapon") && !isWeapon(player.getHeldItem())) {
            return;
        }
        if (conditions.isEnabled("Not Using Item") && player.isUsingItem()) {
            return;
        }
        if (mouseButtons.isEnabled("Left Click") && leftTimer.hasElapsed(leftIntervalMs())) {
            handleLeftClick(player, client.getWorld());
            leftTimer.reset();
        }
        if (mouseButtons.isEnabled("Right Click") && rightTimer.hasElapsed(rightIntervalMs())) {
            handleRightClick(player);
            rightTimer.reset();
        }
    }

    private void handleLeftClick(PlayerEntity player, World world) {
        leftClicks++;
        PlayerEntity target = resolveTarget(player, world);
        if (target != null) {
            TargetManager.setCurrent(target);
            InteractionManager.getInstance().attack(target);
            InteractionManager.getInstance().swingHand(true);
            return;
        }
        if (allowBreakingBlocks.get()) {
            InteractionManager.getInstance().swingHand(true);
        }
    }

    private void handleRightClick(PlayerEntity player) {
        rightClicks++;
        ItemStack held = player.getHeldItem();
        if (!held.isEmpty()) {
            InteractionManager.getInstance().useItem(held, player.getInventory().getSelectedSlot());
        }
    }

    private PlayerEntity resolveTarget(PlayerEntity player, World world) {
        if (TargetManager.current() instanceof PlayerEntity current && validTarget(player, current)) {
            return current;
        }
        List<PlayerEntity> players = world.getPlayersInRange(player.getEyePos(), 4.2);
        PlayerEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        int inspected = 0;
        for (PlayerEntity candidate : players) {
            if (++inspected > 32) {
                break;
            }
            if (!validTarget(player, candidate)) {
                continue;
            }
            double distance = player.getPos().squaredDistanceTo(candidate.getPos());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private boolean validTarget(PlayerEntity self, PlayerEntity candidate) {
        if (candidate == self || !candidate.isAlive() || candidate.isBot()) {
            return false;
        }
        if (FriendManager.isFriend(candidate) || TeamManager.isTeammate(candidate)) {
            return false;
        }
        return self.getEyePos().squaredDistanceTo(candidate.getPos()) <= 4.2 * 4.2;
    }

    private long leftIntervalMs() {
        double cps = Math.max(1.0, leftCPS.get());
        double interval = 1000.0 / cps;
        interval = applyPattern(interval, leftClicks);
        if (simulateExhaust.get() && leftClicks > 0 && leftClicks % 100 == 0) {
            interval *= 1.15;
        }
        return Math.max(20L, (long) interval);
    }

    private long rightIntervalMs() {
        double cps = Math.max(1.0, rightCPS.get());
        double interval = 1000.0 / cps;
        interval = applyPattern(interval, rightClicks);
        if (simulateExhaust.get() && rightClicks > 0 && rightClicks % 100 == 0) {
            interval *= 1.15;
        }
        return Math.max(20L, (long) interval);
    }

    private double applyPattern(double interval, int clicks) {
        if (clickPattern.is("Butterfly")) {
            butterflyToggle = !butterflyToggle;
            if (butterflyToggle) {
                interval *= 0.5;
            }
        }
        if (clickPattern.is("Jitter") || randomizeSpeed.get() || randomize.get()) {
            interval *= 0.85 + ThreadLocalRandom.current().nextDouble() * 0.3;
        }
        return interval;
    }

    private static boolean isWeapon(ItemStack stack) {
        return !stack.isEmpty() && (stack.isSword() || stack.isAxe() || stack.isMace()
                || stack.isTrident() || stack.isSpear());
    }
}
