 












package grim.modules.player;

import grim.game.Entity;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.PlayerInventory;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.KeybindSetting;
import grim.settings.ModeSetting;
import grim.settings.SliderSetting;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.List;

public final class ElytraTarget extends Module {
    
    private final KeybindSetting fireworkKey = new KeybindSetting("Firework Key", "Unbound");
    private final SliderSetting followDistance = new SliderSetting("Follow Distance", 10.0, 0.0, 100.0, 1.0);
    private final ModeSetting fireworkUseMode = new ModeSetting("Firework Use Mode", "Auto", "None", "On Bind", "Auto");
    private final SliderSetting fireworkCooldown = new SliderSetting("Firework Cooldown", 2.0, 0.0, 60.0, 1.0);
    private final SliderSetting overshootValue = new SliderSetting("Overshoot Value", 3.0, 0.0, 5.0, 0.01);
    private final BoolSetting elytraBounce = new BoolSetting("Elytra Bounce", false);
    private final BoolSetting overshoot = new BoolSetting("Overshoot", false);

    private final Timer fireworkTimer = new Timer();
    private boolean fireworkKeyDown;

    public ElytraTarget() {
        super("Elytra Target", "Automatically uses fireworks toward targets", Category.PLAYER);
        registerSettings(fireworkKey, followDistance, fireworkUseMode, fireworkCooldown, overshootValue, elytraBounce, overshoot);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        fireworkKeyDown = false;
        fireworkTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        fireworkKeyDown = false;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        fireworkKeyDown = false;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        if (player == null || client.getWorld() == null || !wearingElytra(player)) {
            return;
        }
        PlayerEntity target = findTarget(player);
        if (target == null) {
            return;
        }
        Vec3d eye = player.getEyePos();
        Vec3d aim = target.getPos().add(0.0, Math.max(0.5, target.getHeight() * 0.5), 0.0);
        if (overshoot.get()) {
            aim = aim.add(target.getVelocity().multiply(overshootValue.get()));
        }
        float yaw = RotationUtil.yawTo(eye, aim);
        float pitch = RotationUtil.pitchTo(eye, aim);
        if (elytraBounce.get() && nearGround(player)) {
            pitch = Math.min(pitch, -25.0f);
        }
        player.setRotation(yaw, pitch);
        if (shouldUseFirework(player, target, eye)) {
            useFirework(player);
        }
    }

     
    public void setFireworkKeyDown(boolean down) {
        this.fireworkKeyDown = down;
    }

    private PlayerEntity findTarget(PlayerEntity player) {
        double range = Math.max(1.0, followDistance.get());
        List<PlayerEntity> players = MinecraftClient.getInstance().getWorld()
                .getPlayersInRange(player.getPos(), range);
        PlayerEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (PlayerEntity candidate : players) {
            if (candidate == null || candidate == player || !candidate.isAlive()) {
                continue;
            }
            double distance = candidate.getPos().squaredDistanceTo(player.getPos());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private boolean shouldUseFirework(PlayerEntity player, PlayerEntity target, Vec3d eye) {
        if (fireworkUseMode.is("None") || !fireworkTimer.hasElapsed(cooldownMillis())) {
            return false;
        }
        if (fireworkUseMode.is("On Bind") && !fireworkKeyDown) {
            return false;
        }
        if (fireworkUseMode.is("Auto")) {
            double distance = eye.distanceTo(target.getEyePos());
            if (distance < 6.0 && player.getSpeed() > 0.45) {
                return false;
            }
        }
        return findFireworkSlot(player) >= 0;
    }

    private void useFirework(PlayerEntity player) {
        PlayerInventory inventory = player.getInventory();
        int slot = findFireworkSlot(player);
        if (slot < 0) {
            return;
        }
        inventory.setSelectedSlot(slot);
        ItemStack firework = inventory.getStack(slot);
        if (!firework.isEmpty()) {
            grim.game.InteractionManager.getInstance().useItem(firework, slot);
            grim.game.InteractionManager.getInstance().swingHand(true);
        }
        fireworkTimer.reset();
        fireworkKeyDown = false;
    }

    private int findFireworkSlot(PlayerEntity player) {
        PlayerInventory inventory = player.getInventory();
        int hotbar = inventory.findHotbarSlot("firework_rocket");
        return hotbar >= 0 ? hotbar : inventory.findSlot("firework_rocket");
    }

    private boolean wearingElytra(PlayerEntity player) {
        ItemStack[] armor = player.getArmorItems();
        if (armor == null) {
            return false;
        }
        for (ItemStack stack : armor) {
            if (stack != null && !stack.isEmpty() && stack.isElytra()) {
                return true;
            }
        }
        return false;
    }

    private boolean nearGround(PlayerEntity player) {
        for (int down = 1; down <= 3; down++) {
            if (MinecraftClient.getInstance().getWorld()
                    .getBlockState(player.getBlockPos().add(0, -down, 0)).isSolid()) {
                return true;
            }
        }
        return false;
    }

    private long cooldownMillis() {
        return Math.max(200L, Math.round(fireworkCooldown.get() * 1000.0));
    }
}
