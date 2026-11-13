 













package grim.modules.combat;

import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.BoolSetting;
import grim.settings.ModeSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

import java.util.List;

public final class AutoGApple extends Module {
    
    private final BoolSetting whenPlayerAway = new BoolSetting("When Player Away", false);
    private final BoolSetting eatEnchanted = new BoolSetting("Eat Enchanted", true);
    private final SliderSetting eatBelow = new SliderSetting("Eat Below", 40.0, 1.0, 100.0, 0.1);
    private final SliderSetting eatThreshold = new SliderSetting("Eat Threshold", 60.0, 1.0, 100.0, 0.1);
    private final ModeSetting eatUntil = new ModeSetting("Eat Until", "Reaches Threshold", "Eat One", "Reaches Threshold", "Full Health");
    private final SliderSetting distanceThreshold = new SliderSetting("Distance Threshold", 6.0, 1.0, 30.0, 0.1);

    private final Timer eatTimer = new Timer();
    private int previousSlot = -1;
    private boolean eating;
    private int eaten;

    public AutoGApple() {
        super("Auto GApple", "Automatically eats golden apples when needed", Category.COMBAT);
        registerSettings(whenPlayerAway, eatEnchanted, eatBelow, eatThreshold, eatUntil, distanceThreshold);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        stopEating();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        stopEating();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        if (player == null) {
            return;
        }
        double healthPercent = player.getHealthPercentage() * 100.0;
        if (eating) {
            if (healthPercent >= stopHealth() || findGappleSlot(player) < 0) {
                stopEating();
                return;
            }
            if (eatTimer.hasElapsed(650)) {
                int slot = findGappleSlot(player);
                if (slot < 0) {
                    stopEating();
                    return;
                }
                if (slot != player.getInventory().getSelectedSlot()) {
                    if (previousSlot < 0) {
                        previousSlot = player.getInventory().getSelectedSlot();
                    }
                    player.getInventory().setSelectedSlot(slot);
                }
                ItemStack apple = player.getInventory().getStack(slot);
                InteractionManager.getInstance().useItem(apple, slot);
                player.startUsingItem();
                eaten++;
                eatTimer.reset();
                if (eatUntil.is("Eat One") && eaten >= 1) {
                    stopEating();
                }
            }
            return;
        }
        if (healthPercent > eatBelow.get()) {
            return;
        }
        if (whenPlayerAway.get() && distanceToNearestPlayer(player, client.getWorld()) <= distanceThreshold.get()) {
            return;
        }
        int slot = findGappleSlot(player);
        if (slot < 0) {
            return;
        }
        previousSlot = player.getInventory().getSelectedSlot();
        player.getInventory().setSelectedSlot(slot);
        eating = true;
        eaten = 0;
        eatTimer.reset();
        ItemStack apple = player.getInventory().getStack(slot);
        InteractionManager.getInstance().useItem(apple, slot);
        player.startUsingItem();
        eaten++;
        eatTimer.reset();
        if (eatUntil.is("Eat One")) {
            stopEating();
        }
    }

    private int findGappleSlot(PlayerEntity player) {
        int golden = -1;
        List<ItemStack> main = player.getInventory().getMain();
        for (int i = 0; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (eatEnchanted.get() && stack.is("enchanted_golden_apple")) {
                return i;
            }
            if (stack.is("golden_apple") && golden < 0) {
                golden = i;
            }
        }
        return golden;
    }

    private double stopHealth() {
        return switch (eatUntil.get()) {
            case "Full Health" -> 100.0;
            case "Eat One" -> eatBelow.get() + 1.0;
            default -> Math.max(eatBelow.get(), eatThreshold.get());
        };
    }

    private double distanceToNearestPlayer(PlayerEntity self, World world) {
        if (world == null) {
            return Double.MAX_VALUE;
        }
        double best = Double.MAX_VALUE;
        for (PlayerEntity other : world.getPlayersInRange(self.getPos(), distanceThreshold.get())) {
            if (other != self && other.isAlive()) {
                best = Math.min(best, self.getPos().distanceTo(other.getPos()));
            }
        }
        return best;
    }

    private void stopEating() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null) {
            player.stopUsingItem();
            if (previousSlot >= 0) {
                player.getInventory().setSelectedSlot(previousSlot);
            }
        }
        previousSlot = -1;
        eating = false;
        eaten = 0;
    }
}
