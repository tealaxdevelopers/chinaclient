 













package grim.modules.combat;

import grim.event.PacketEvent;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.ModeSetting;
import grim.settings.RangeSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class WTap extends Module {
    
    private final RangeSetting tapStart = new RangeSetting("Tap Start", 0.0, 1000.0, 5.0);
    private final RangeSetting tapStop = new RangeSetting("Tap Stop", 1.0, 1000.0, 5.0);
    private final SliderSetting tapDelay = new SliderSetting("Tap Delay", 0.0, 0.0, 2500.0, 10.0);
    private final ModeSetting mode = new ModeSetting("Mode", "WTap", "WTap", "STap", "SneakTap");
    private final BoolSetting onlyOnGround = new BoolSetting("Only On Ground", false);

    private final Timer triggerTimer = new Timer();
    private long attackAt = -1L;
    private long startOffset;
    private long stopOffset;
    private boolean tapping;
    private boolean wasSprinting;
    private double previousCooldown = 1.0;

    public WTap() {
        super("W-Tap", "Automatically performs W-Taps", Category.COMBAT);
        registerSettings(tapStart, tapStop, tapDelay, mode, onlyOnGround);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        attackAt = -1L;
        tapping = false;
        previousCooldown = MinecraftClient.getInstance().getAttackCooldown();
        triggerTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        cancelTap();
        attackAt = -1L;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        cancelTap();
        attackAt = -1L;
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || event.isCancelled() || !event.isOutgoing()) {
            return;
        }
        if (isAttackPacket(event.getPacketName()) && triggerTimer.hasElapsed(80)) {
            scheduleTap();
            triggerTimer.reset();
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        if (self == null) {
            cancelTap();
            attackAt = -1L;
            previousCooldown = 1.0;
            return;
        }
        double cooldown = client.getAttackCooldown();
        boolean attackReset = (previousCooldown < 0.35 && cooldown >= 0.9)
                || (cooldown + 0.4 < previousCooldown);
        if (attackReset && attackAt < 0L && triggerTimer.hasElapsed(120)) {
            scheduleTap();
            triggerTimer.reset();
        }
        previousCooldown = cooldown;
        if (attackAt < 0L) {
            return;
        }
        if (onlyOnGround.get() && !self.isOnGround()) {
            cancelTap();
            attackAt = -1L;
            return;
        }
        long elapsed = System.currentTimeMillis() - attackAt;
        if (!tapping && elapsed >= startOffset && elapsed <= stopOffset) {
            beginTap(self);
        }
        if (tapping && elapsed >= stopOffset) {
            endTap(self);
            attackAt = -1L;
        }
        if (elapsed > stopOffset + 750L) {
            cancelTap();
            attackAt = -1L;
        }
    }

    private void scheduleTap() {
        long start = randomBetween(tapStart);
        long stop = randomBetween(tapStop);
        startOffset = Math.max(0L, (long) tapDelay.get()) + start;
        stopOffset = Math.max(0L, (long) tapDelay.get()) + Math.max(stop, start + 50L);
        attackAt = System.currentTimeMillis();
    }

    private void beginTap(PlayerEntity self) {
        tapping = true;
        wasSprinting = self.isSprinting();
        self.setSprinting(false);
        switch (mode.get()) {
            case "STap" -> {
                Vec3d velocity = self.getVelocity();
                self.setVelocity(new Vec3d(-velocity.x * 0.45, velocity.y, -velocity.z * 0.45));
            }
            case "SneakTap" -> self.setSneaking(true);
            default -> {
            }
        }
    }

    private void endTap(PlayerEntity self) {
        if (!tapping) {
            return;
        }
        tapping = false;
        if (mode.is("SneakTap")) {
            self.setSneaking(false);
        }
        if (wasSprinting && self.getSpeed() > 0.03) {
            self.setSprinting(true);
        }
        wasSprinting = false;
    }

    private void cancelTap() {
        if (!tapping) {
            return;
        }
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null) {
            endTap(self);
        } else {
            tapping = false;
        }
    }

    private boolean isAttackPacket(String packetName) {
        String name = packetName == null ? "" : packetName.toLowerCase(Locale.ROOT);
        return name.contains("interactentity") || name.contains("attackentity")
                || (name.contains("attack") && !name.contains("attackcooldown"));
    }

    private long randomBetween(RangeSetting setting) {
        double low = Math.max(0.0, setting.getLow());
        double high = Math.max(low, setting.getHigh());
        return (long) (low + ThreadLocalRandom.current().nextDouble() * (high - low));
    }
}
