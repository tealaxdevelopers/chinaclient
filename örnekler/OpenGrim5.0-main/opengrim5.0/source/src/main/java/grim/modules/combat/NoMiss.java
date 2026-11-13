 












package grim.modules.combat;

import grim.event.PacketEvent;
import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.MathUtil;
import grim.util.RotationUtil;

import java.util.Locale;

public final class NoMiss extends Module {
    
    private final GroupSetting itemsToUse = new GroupSetting("Items To Use");
    private final MultiSelectIntSetting slots = new MultiSelectIntSetting(this.itemsToUse, "Slots");
    private final MultiSelectSetting items = new MultiSelectSetting(this.itemsToUse, "Items");
    private final ModeSetting mode = new ModeSetting(this.itemsToUse, "Mode", "All", "All", "Weapons", "Specified Slots", "Specified Items");
    private final BoolSetting ignoreFriends = new BoolSetting("Ignore Friends", false);

    public NoMiss() {
        super("No Miss", "Cancels attacks that would miss", Category.COMBAT);
        registerSettings(itemsToUse, slots, items, mode, ignoreFriends);
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !event.isOutgoing()) {
            return;
        }
        String name = event.getPacketName();
        if (name == null) {
            return;
        }
        String lower = name.toLowerCase(Locale.ROOT);
        if (!lower.contains("interact") && !lower.contains("attack") && !lower.contains("useentity")) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        World world = client.getWorld();
        if (self == null || world == null) {
            return;
        }
        if (!isHoldingAllowedItem(self)) {
            return;
        }
        Entity lookedAt = findLookedAtEntity(self, world);
        if (lookedAt == null) {
            event.cancel();
            return;
        }
        if (ignoreFriends.get() && lookedAt instanceof PlayerEntity player
                && (FriendManager.isFriend(player) || TeamManager.isTeammate(player))) {
            event.cancel();
        }
    }

    private Entity findLookedAtEntity(PlayerEntity self, World world) {
        Vec3d eye = self.getEyePos();
        Vec3d look = RotationUtil.lookVector(self.getYaw(), self.getPitch());
        Entity best = null;
        double bestScore = Double.MAX_VALUE;
        int examined = 0;
        for (PlayerEntity player : world.getPlayersInRange(self.getPos(), 6.0)) {
            if (++examined > 64) {
                break;
            }
            if (player == self) {
                continue;
            }
            double score = lookScore(self, eye, look, player);
            if (score < bestScore) {
                bestScore = score;
                best = player;
            }
        }
        if (best != null) {
            return best;
        }
        examined = 0;
        for (Entity entity : world.getEntitiesInRange(self.getPos(), 6.0)) {
            if (++examined > 64) {
                break;
            }
            if (entity == self || entity instanceof PlayerEntity) {
                continue;
            }
            double score = lookScore(self, eye, look, entity);
            if (score < bestScore) {
                bestScore = score;
                best = entity;
            }
        }
        return best;
    }

    private double lookScore(PlayerEntity self, Vec3d eye, Vec3d look, Entity entity) {
        if (!entity.isAlive()) {
            return Double.MAX_VALUE;
        }
        Vec3d center = entity.getPos().add(0.0, Math.max(0.45, entity.getBox().sizeY() * 0.5), 0.0);
        Vec3d delta = center.subtract(eye);
        double distance = delta.length();
        if (distance < 0.1 || distance > 6.0) {
            return Double.MAX_VALUE;
        }
        double dot = delta.normalize().dot(look);
        if (dot < 0.86) {
            return Double.MAX_VALUE;
        }
        float yawDelta = Math.abs(MathUtil.wrapDegrees(RotationUtil.yawTo(eye, center) - self.getYaw()));
        float pitchDelta = Math.abs(RotationUtil.pitchTo(eye, center) - self.getPitch());
        return distance + yawDelta * 0.05 + pitchDelta * 0.05;
    }

    private boolean isHoldingAllowedItem(PlayerEntity self) {
        ItemStack held = self.getMainHandStack();
        if (held.isEmpty()) {
            return false;
        }
        return switch (mode.get()) {
            case "Weapons" -> held.isSword() || held.isAxe() || held.isMace()
                    || held.isSpear() || held.isTrident() || held.isBow() || held.isCrossbow();
            case "Specified Items" -> matchesSelection(held);
            case "Specified Slots" -> true;
            default -> true;
        };
    }

    private boolean matchesSelection(ItemStack held) {
        String id = held.getItemId().toString().toLowerCase(Locale.ROOT);
        String path = held.getItemId().path().toLowerCase(Locale.ROOT);
        for (String selected : items.getSelected()) {
            String value = selected.toLowerCase(Locale.ROOT);
            if (value.equals(id) || value.equals(path) || value.endsWith(":" + path)) {
                return true;
            }
        }
        return false;
    }
}
