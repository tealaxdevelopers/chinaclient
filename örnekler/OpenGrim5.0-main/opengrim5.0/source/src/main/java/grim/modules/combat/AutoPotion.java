 















package grim.modules.combat;

import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.ModeSetting;
import grim.settings.MultiKeybindSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

public final class AutoPotion extends Module {
    
    private final SliderSetting healThreshold = new SliderSetting("Heal Threshold", 60.0, 1.0, 100.0, 0.1);
    private final SliderSetting requiredAngle = new SliderSetting("Required Angle", 25.0, 1.0, 45.0, 0.1);
    private final SliderSetting regenerationThreshold = new SliderSetting("Regeneration Threshold", 60.0, 1.0, 100.0, 0.1);
    private final ModeSetting mode = new ModeSetting("Mode", "Heal", "Heal", "Buff", "Both");
    private final ModeSetting healUntil = new ModeSetting("Heal Until", "Full Health", "Reaches Threshold", "Full Health");
    private final MultiKeybindSetting buffs = new MultiKeybindSetting("Buffs", "Strength", "Speed", "Fire Resistance");
    private final ModeSetting activation = new ModeSetting("Activation", "Auto", "Auto", "Look");
    private final MultiKeybindSetting healings = new MultiKeybindSetting("Healings", "Instant Healing", "Regeneration");
    private final ModeSetting regenerationTrigger = new ModeSetting("Regeneration Trigger", "No Effect", "No Effect", "Threshold");
    private final SliderSetting potionTypeDelay = new SliderSetting("Potion Type Delay", 250.0, 200.0, 500.0, 10.0);
    private final SliderSetting perPotionDelay = new SliderSetting("Per Potion Delay", 100.0, 0.0, 1500.0, 10.0);
    private final ModeSetting throwAngle = new ModeSetting("Throw Angle", "Down", "Up", "Down");

    private final Timer throwTimer = new Timer();
    private final Timer typeTimer = new Timer();
    private PotionKind lastKind;
    private boolean firstAction = true;

    public AutoPotion() {
        super("Auto Potion", "Automatically uses selected potions", Category.COMBAT);
        registerSettings(healThreshold, requiredAngle, regenerationThreshold, mode, healUntil, buffs, activation,
                healings, regenerationTrigger, potionTypeDelay, perPotionDelay, throwAngle);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        firstAction = true;
        lastKind = null;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        lastKind = null;
        firstAction = true;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        lastKind = null;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        if (player == null || player.isUsingItem()) {
            return;
        }
        PotionKind kind = pickKind(player);
        if (kind == null) {
            return;
        }
        if (!throwTimer.hasElapsed((long) Math.max(0.0, perPotionDelay.get())) && !firstAction) {
            return;
        }
        if (lastKind != kind && !typeTimer.hasElapsed((long) Math.max(0.0, potionTypeDelay.get()))
                && !firstAction) {
            return;
        }
        int slot = findPotionSlot(player, kind);
        if (slot < 0) {
            return;
        }
        float pitch = targetPitch();
        if (activation.is("Look")) {
            float delta = Math.abs(player.getPitch() - pitch);
            if (delta > requiredAngle.get()) {
                return;
            }
        } else {
            player.setPitch(pitch);
            client.setRotation(player.getYaw(), pitch);
        }
        ItemStack stack = player.getInventory().getStack(slot);
        if (stack.isEmpty()) {
            return;
        }
        player.getInventory().setSelectedSlot(slot);
        player.setUsingItem(true);
        InteractionManager.getInstance().useItem(stack, slot);
        player.setUsingItem(false);
        lastKind = kind;
        typeTimer.reset();
        throwTimer.reset();
        firstAction = false;
    }

    private PotionKind pickKind(PlayerEntity player) {
        double percent = healthPercent(player);
        boolean healBranch = !mode.is("Buff") && !healings.getSelected().isEmpty();
        if (healBranch) {
            boolean belowThreshold = percent < healThreshold.get();
            boolean fullHealth = healUntil.is("Reaches Threshold") ? belowThreshold : percent < 100.0;
            if (fullHealth) {
                if (healings.isEnabled("Instant Healing") && belowThreshold) {
                    return PotionKind.HEAL;
                }
                if (healings.isEnabled("Regeneration") && regenerationNeeded(player, percent)) {
                    return PotionKind.REGENERATION;
                }
            }
        }
        boolean buffBranch = !mode.is("Heal") && !buffs.getSelected().isEmpty();
        if (buffBranch && percent >= healThreshold.get()) {
            return PotionKind.BUFF;
        }
        return null;
    }

    private boolean regenerationNeeded(PlayerEntity player, double percent) {
        if (regenerationTrigger.is("Threshold")) {
            return percent <= regenerationThreshold.get();
        }
        return player.getAbsorption() <= 0.0f;
    }

    private int findPotionSlot(PlayerEntity player, PotionKind kind) {
        int hotbar = Math.min(9, player.getInventory().getMain().size());
        int slot = scanPotions(player, 0, hotbar, kind);
        if (slot < 0) {
            slot = scanPotions(player, hotbar, player.getInventory().getMain().size(), kind);
        }
        return slot;
    }

    private int scanPotions(PlayerEntity player, int from, int to, PotionKind kind) {
        for (int slot = Math.max(0, from); slot < Math.min(to, player.getInventory().getMain().size()); slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (!matchesKind(stack, kind)) {
                continue;
            }
            return slot;
        }
        return -1;
    }

    private boolean matchesKind(ItemStack stack, PotionKind kind) {
        if (stack == null || stack.isEmpty() || !stack.isPotion()) {
            return false;
        }
        String path = stack.getItemId().path();
        boolean throwable = path.equals("splash_potion") || path.equals("lingering_potion");
        return switch (kind) {
            case HEAL, REGENERATION -> throwable || path.equals("potion");
            case BUFF -> throwable;
        };
    }

    private float targetPitch() {
        double angle = Math.max(1.0, Math.min(90.0, requiredAngle.get()));
        return throwAngle.is("Up") ? (float) -(angle + 15.0) : (float) (angle + 40.0);
    }

    private double healthPercent(PlayerEntity player) {
        return player.getMaxHealth() <= 0.0f ? 0.0
                : player.getHealth() / (double) player.getMaxHealth() * 100.0;
    }

    private enum PotionKind {
        HEAL,
        REGENERATION,
        BUFF
    }
}
