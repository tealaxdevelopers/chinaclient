 













package grim.modules.movement;

import grim.event.PacketEvent;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;

import java.util.Locale;

public final class NoFall extends Module {
    private static final double FALL_DISTANCE_THRESHOLD = 2.5;

    private boolean spoofedGround;

    public NoFall() {
        super("No Fall", "Attempts to prevent incoming fall damage", Category.MOVEMENT);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        spoofedGround = false;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        spoofedGround = false;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        spoofedGround = false;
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
        boolean actualGround = player.isOnGround() && !spoofedGround;
        if (actualGround) {
            spoofedGround = false;
            player.setFallDistance(0.0);
            return;
        }
        if (spoofedGround) {
            player.setOnGround(false);
            spoofedGround = false;
        }
        if (shouldSpoof(player)) {
            spoofFall(player);
        }
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !event.isOutgoing() || !isMovementPacket(event.getPacketName())) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        if (shouldSpoof(player)) {
            spoofFall(player);
        }
    }

    private boolean shouldSpoof(PlayerEntity player) {
        Vec3d velocity = player.getVelocity();
        return !player.isInWater() && !player.isInLava()
                && velocity.y < -0.05
                && player.getFallDistance() >= FALL_DISTANCE_THRESHOLD;
    }

    private void spoofFall(PlayerEntity player) {
        player.setFallDistance(0.0);
        player.setOnGround(true);
        spoofedGround = true;
    }

    private boolean isMovementPacket(String packetName) {
        String name = packetName.toLowerCase(Locale.ROOT);
        return name.contains("playermove") || name.contains("playerposition")
                || name.contains("playerlook") || name.contains("lookandonground")
                || name.contains("ongroundonly") || name.contains("playerinput")
                || name.contains("inputpacket");
    }
}
