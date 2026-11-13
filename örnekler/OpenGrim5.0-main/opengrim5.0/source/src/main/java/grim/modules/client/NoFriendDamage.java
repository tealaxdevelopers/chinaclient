 













package grim.modules.client;

import grim.event.PacketEvent;
import grim.game.FriendManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.util.Timer;

import java.util.Locale;

public final class NoFriendDamage extends Module {
    private static final long SCAN_INTERVAL_MS = 50L;
    private static final double MAX_REACH = 4.5;
    private static final double MIN_DOT = 0.92;

    private final Timer scanTimer = new Timer();
    private PlayerEntity aimedFriend;
    private long blockedAttacks;

    public NoFriendDamage() {
        super("No Friend Damage", "Cancels attacks against marked friends", Category.CLIENT);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        aimedFriend = null;
        blockedAttacks = 0;
        scanTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        aimedFriend = null;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        aimedFriend = null;
        blockedAttacks = 0;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            aimedFriend = null;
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
            aimedFriend = null;
            return;
        }
        PlayerEntity target = findLookedAtPlayer(self, world);
        aimedFriend = target != null && FriendManager.isFriend(target) ? target : null;
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || event.isCancelled() || !event.isOutgoing() || aimedFriend == null) {
            return;
        }
        if (!FriendManager.isFriend(aimedFriend)) {
            aimedFriend = null;
            return;
        }
        String name = event.getPacketName().toLowerCase(Locale.ROOT);
        if (name.contains("interact") || name.contains("useentity") || name.contains("attack")) {
            event.cancel();
            blockedAttacks++;
        }
    }

     
    public boolean shouldAttack(PlayerEntity player) {
        return player != null && (!isEnabled() || !FriendManager.isFriend(player));
    }

    public boolean isProtected(PlayerEntity player) {
        return isEnabled() && player != null && FriendManager.isFriend(player);
    }

    public PlayerEntity getAimedFriend() {
        return aimedFriend;
    }

    public long getBlockedAttacks() {
        return blockedAttacks;
    }

    private PlayerEntity findLookedAtPlayer(PlayerEntity self, World world) {
        Vec3d eye = self.getEyePos();
        Vec3d look = lookVector(self);
        PlayerEntity best = null;
        double bestDot = MIN_DOT;
        double bestDistance = MAX_REACH;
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
            if (dot > bestDot || (Math.abs(dot - bestDot) < 1.0e-4 && distance < bestDistance)) {
                bestDot = dot;
                bestDistance = distance;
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
}
