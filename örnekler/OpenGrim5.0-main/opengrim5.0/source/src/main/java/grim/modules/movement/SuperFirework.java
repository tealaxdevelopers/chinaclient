 















package grim.modules.movement;

import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.SliderSetting;
import grim.util.RotationUtil;
import grim.util.Timer;

public final class SuperFirework extends Module {
    
    private final SliderSetting boostValue = new SliderSetting("Boost Value", 1.5, 1.5, 3.0, 0.01);

    private static final long BOOST_WINDOW_MS = 900L;

    private final Timer boostTimer = new Timer();
    private int lastFireworkCount = -1;
    private boolean windowActive;

    public SuperFirework() {
        super("Super Firework", "Increases speed after using fireworks", Category.MOVEMENT);
        registerSettings(boostValue);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        lastFireworkCount = -1;
        windowActive = false;
        boostTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        lastFireworkCount = -1;
        windowActive = false;
        boostTimer.reset();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        lastFireworkCount = -1;
        windowActive = false;
        boostTimer.reset();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        int count = countFireworks(player);
        if (lastFireworkCount < 0) {
            lastFireworkCount = count;
            return;
        }
        if (count < lastFireworkCount) {
            boostTimer.reset();
            windowActive = true;
        }
        lastFireworkCount = count;

        if (!windowActive || !boostTimer.hasElapsed(BOOST_WINDOW_MS) || player.isOnGround()
                || player.isInWater() || player.isInLava()
                || (!isElytraEquipped(player) && !holdingFirework(player))) {
            if (windowActive && boostTimer.hasElapsed(BOOST_WINDOW_MS)) {
                windowActive = false;
            }
            return;
        }

        Vec3d look = RotationUtil.lookVector(player.getYaw(), player.getPitch());
        Vec3d velocity = player.getVelocity();
        double boost = boostValue.get();
        Vec3d next = new Vec3d(
                velocity.x + look.x * 0.1 + (look.x * boost - velocity.x) * 0.5,
                velocity.y + look.y * 0.1 + (look.y * boost - velocity.y) * 0.5,
                velocity.z + look.z * 0.1 + (look.z * boost - velocity.z) * 0.5);

        double maxSpeed = Math.max(0.6, boost * 0.8);
        double speed = next.length();
        if (speed > maxSpeed) {
            next = next.multiply(maxSpeed / speed);
        }
        player.setVelocity(next);
        player.setFallDistance(0.0);
    }

    private int countFireworks(PlayerEntity player) {
        int inventory = player.getInventory().count("firework_rocket");
        ItemStack main = player.getMainHandStack();
        ItemStack off = player.getOffHandStack();
        int held = (main != null && main.isFirework() ? main.getCount() : 0)
                + (off != null && off.isFirework() ? off.getCount() : 0);
        return Math.max(inventory, held);
    }

    private boolean holdingFirework(PlayerEntity player) {
        ItemStack main = player.getMainHandStack();
        ItemStack off = player.getOffHandStack();
        return (main != null && main.isFirework()) || (off != null && off.isFirework());
    }

    private boolean isElytraEquipped(PlayerEntity player) {
        ItemStack[] armor = player.getArmorItems();
        return armor != null && armor.length > 2 && armor[2] != null && armor[2].isElytra();
    }
}
