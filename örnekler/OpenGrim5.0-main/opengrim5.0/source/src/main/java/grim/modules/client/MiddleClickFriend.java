 













package grim.modules.client;

import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.util.Timer;

public final class MiddleClickFriend extends Module {
    private static final long SCAN_INTERVAL_MS = 50L;
    private static final double MAX_REACH = 4.5;
    private static final double MIN_DOT = 0.92;

    private final Timer scanTimer = new Timer();
    private PlayerEntity hovered;
    private String lastAction = "";

    public MiddleClickFriend() {
        super("Middle Click Friend", "Adds players as friends with middle click", Category.CLIENT);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        hovered = null;
        lastAction = "";
        scanTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        hovered = null;
        lastAction = "";
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        hovered = null;
        lastAction = "";
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            hovered = null;
            return;
        }
        if (!scanTimer.hasElapsed(SCAN_INTERVAL_MS)) {
            return;
        }
        scanTimer.reset();
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        World world = client.getWorld();
        if (self == null || world == null) {
            hovered = null;
            return;
        }
        hovered = findLookedAtPlayer(self, world);
    }

    @Override
    public void onEntityRemove(Entity entity) {
        if (hovered != null && entity != null && hovered.getUuid().equals(entity.getUuid())) {
            hovered = null;
        }
    }

     



    public boolean onMiddleClick() {
        if (!isEnabled() || hovered == null || !hovered.isAlive()) {
            return false;
        }
        PlayerEntity target = hovered;
        boolean friend = FriendManager.isFriend(target);
        if (friend) {
            FriendManager.remove(target);
            target.setFriend(false);
            lastAction = "Removed " + displayName(target) + " from friends";
        } else {
            FriendManager.add(target);
            target.setFriend(true);
            lastAction = "Added " + displayName(target) + " to friends";
        }
        return true;
    }

    public PlayerEntity getHoveredPlayer() {
        return hovered;
    }

    public String getLastAction() {
        return lastAction;
    }

    private PlayerEntity findLookedAtPlayer(PlayerEntity self, World world) {
        Vec3d eye = self.getEyePos();
        Vec3d look = lookVector(self);
        PlayerEntity best = null;
        double bestDot = MIN_DOT;
        for (PlayerEntity player : world.getPlayers()) {
            if (player == self || !player.isAlive()) {
                continue;
            }
            Vec3d delta = player.getEyePos().subtract(eye);
            double distance = delta.length();
            if (distance < 0.1 || distance > MAX_REACH) {
                continue;
            }
            double dot = delta.normalize().dot(look);
            if (dot > bestDot || (Math.abs(dot - bestDot) < 1.0e-4 && best != null
                    && distance < best.getPos().distanceTo(self.getPos()))) {
                bestDot = dot;
                best = player;
            }
        }
        return best;
    }

    private Vec3d lookVector(PlayerEntity player) {
        double yaw = Math.toRadians(player.getYaw());
        double pitch = Math.toRadians(player.getPitch());
        double horizontal = Math.cos(pitch);
        return new Vec3d(-Math.sin(yaw) * horizontal, -Math.sin(pitch), Math.cos(yaw) * horizontal).normalize();
    }

    private String displayName(PlayerEntity player) {
        String name = player.getDisplayName();
        return name == null || name.isEmpty() ? player.getName() : name;
    }
}
