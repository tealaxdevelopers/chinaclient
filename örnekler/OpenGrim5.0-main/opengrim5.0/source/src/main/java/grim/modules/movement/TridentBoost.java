 















package grim.modules.movement;

import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.SliderSetting;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.Locale;

public final class TridentBoost extends Module {
    
    private final SliderSetting boostCooldown = new SliderSetting("Boost Cooldown", 10.0, 0.0, 20.0, 1.0);
    private final BoolSetting allowOutsideWaterOrRain = new BoolSetting("Allow Outside Water Or Rain", false);

    private final Timer boostTimer = new Timer();

    public TridentBoost() {
        super("Trident Boost", "Allows trident boosting without water or rain", Category.MOVEMENT);
        registerSettings(boostCooldown, allowOutsideWaterOrRain);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        boostTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        boostTimer.reset();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        World world = MinecraftClient.getInstance().getWorld();
        if (player == null || world == null) {
            return;
        }
        ItemStack trident = heldTrident(player);
        if (trident == null) {
            return;
        }
        boolean inFluid = player.isInWater() || player.isInLava();
        boolean raining = isRaining(world);
        if (!inFluid && !raining && !allowOutsideWaterOrRain.get()) {
            return;
        }
        long cooldownMs = Math.max(0L, Math.round(boostCooldown.get() * 50.0));
        if (!boostTimer.hasElapsed(cooldownMs)) {
            return;
        }

        if (!player.isUsingItem()) {
            int slot = findTridentSlot(player);
            if (slot >= 0) {
                InteractionManager.getInstance().useItem(trident, slot);
            }
        }

        Vec3d look = RotationUtil.lookVector(player.getYaw(), player.getPitch());
        Vec3d velocity = player.getVelocity();
        double strength = inFluid ? 0.34 : 0.26;
        player.setVelocity(new Vec3d(
                velocity.x + look.x * strength,
                velocity.y + Math.max(0.06, look.y * 0.18),
                velocity.z + look.z * strength));
        player.setFallDistance(0.0);
        boostTimer.reset();
    }

    private ItemStack heldTrident(PlayerEntity player) {
        ItemStack main = player.getMainHandStack();
        if (main != null && main.isTrident()) {
            return main;
        }
        ItemStack off = player.getOffHandStack();
        return off != null && off.isTrident() ? off : null;
    }

    private int findTridentSlot(PlayerEntity player) {
        if (player.getMainHandStack() != null && player.getMainHandStack().isTrident()) {
            return player.getInventory().getSelectedSlot();
        }
        int slot = player.getInventory().findHotbarSlot("trident");
        return slot >= 0 ? slot : player.getInventory().getSelectedSlot();
    }

    private boolean isRaining(World world) {
        String weather = world.getWeather();
        if (weather == null) {
            return false;
        }
        String normalized = weather.toLowerCase(Locale.ROOT);
        return normalized.contains("rain") || normalized.contains("storm") || normalized.contains("thunder");
    }
}
