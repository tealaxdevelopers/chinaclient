 















package grim.modules.movement;

import grim.game.LivingEntity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;

public final class AirStuck extends Module {
    private static final double TELEPORT_RESET_DISTANCE = 8.0;

    private Vec3d anchor;

    public AirStuck() {
        super("Air Stuck", "Freezes the player's current movement", Category.MOVEMENT);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        captureAnchor();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        anchor = null;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        anchor = null;
    }

    @Override
    public void onEntityDeath(LivingEntity entity) {
        if (entity == MinecraftClient.getInstance().getPlayer()) {
            anchor = null;
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            anchor = null;
            return;
        }
        if (player.isOnGround()) {
            
            anchor = player.getPos();
            return;
        }
        if (shouldReanchor(player)) {
            anchor = player.getPos();
        }
        freezeMotion(player);
    }

    private void freezeMotion(PlayerEntity player) {
        player.setVelocity(new Vec3d(0.0, 0.0, 0.0));
        player.setFallDistance(0.0);
        player.setSprinting(false);
        player.setPos(anchor);
    }

    private boolean shouldReanchor(PlayerEntity player) {
        return anchor == null
                || !player.isAlive()
                || anchor.distanceTo(player.getPos()) > TELEPORT_RESET_DISTANCE;
    }

    private void captureAnchor() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        anchor = player == null ? null : player.getPos();
    }
}
