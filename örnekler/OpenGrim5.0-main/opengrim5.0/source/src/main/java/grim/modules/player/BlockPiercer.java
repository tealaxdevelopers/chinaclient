 












package grim.modules.player;

import grim.event.PacketEvent;
import grim.game.BlockHit;
import grim.game.BlockPos;
import grim.game.Entity;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.Vec3d;
import grim.settings.MultiSelectSetting;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.Collection;
import java.util.Locale;

public final class BlockPiercer extends Module {
    
    private final MultiSelectSetting entities = new MultiSelectSetting("Entities", "minecraft:player");
    private final MultiSelectSetting allowedBlocks = new MultiSelectSetting("Allowed Blocks", "minecraft:cobweb");

    private static final double REACH = 4.5;
    private final Timer placeTimer = new Timer();
    private boolean placementRequested;

    public BlockPiercer() {
        super("Block Piercer", "Allows placing blocks through entity hitboxes", Category.PLAYER);
        registerSettings(entities, allowedBlocks);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        placeTimer.reset();
        placementRequested = false;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        placeTimer.reset();
        placementRequested = false;
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || event == null || !event.isOutgoing()) {
            return;
        }
        String name = event.getPacketName() == null ? "" : event.getPacketName().toLowerCase(Locale.ROOT);
        if (name.contains("interact") || name.contains("useitem") || name.contains("place")) {
            placementRequested = true;
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !placementRequested || !placeTimer.hasElapsed(100L)) {
            return;
        }
        placementRequested = false;
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        if (player == null || client.getWorld() == null) {
            return;
        }
        ItemStack held = heldStack(player);
        if (held.isEmpty() || !held.isBlockItem() || !allowed(held)) {
            return;
        }
        BlockPos target = findPlacement(player);
        if (target == null || !entityIntersects(player, target)) {
            return;
        }
        InteractionManager.getInstance().placeBlock(target, player.getInventory().getSelectedSlot());
        InteractionManager.getInstance().swingHand(true);
        placeTimer.reset();
    }

    private ItemStack heldStack(PlayerEntity player) {
        ItemStack selected = player.getInventory().getStack(player.getInventory().getSelectedSlot());
        return selected.isEmpty() ? player.getMainHandStack() : selected;
    }

    private boolean allowed(ItemStack stack) {
        Collection<String> selected = allowedBlocks.getSelected();
        if (selected.isEmpty()) {
            return true;
        }
        String path = stack.getItemId().path();
        for (String option : selected) {
            String normalized = option.toLowerCase(Locale.ROOT);
            int colon = normalized.indexOf(':');
            if (colon >= 0) {
                normalized = normalized.substring(colon + 1);
            }
            if (normalized.equals(path)) {
                return true;
            }
        }
        return false;
    }

    private BlockPos findPlacement(PlayerEntity player) {
        Vec3d eye = player.getEyePos();
        Vec3d direction = RotationUtil.lookVector(player.getYaw(), player.getPitch());
        Vec3d end = eye.add(direction.multiply(REACH));
        BlockHit hit = MinecraftClient.getInstance().getWorld().raycast(eye, end, 0.05);
        if (hit.isEmpty() || hit.pos() == null || hit.hitPos() == null) {
            return null;
        }
        BlockPos hitPos = hit.pos();
        Vec3d point = hit.hitPos();
        double dx = point.x - (hitPos.x() + 0.5);
        double dy = point.y - (hitPos.y() + 0.5);
        double dz = point.z - (hitPos.z() + 0.5);
        BlockPos candidate;
        if (Math.abs(dx) >= Math.abs(dy) && Math.abs(dx) >= Math.abs(dz)) {
            candidate = hitPos.add(dx >= 0.0 ? 1 : -1, 0, 0);
        } else if (Math.abs(dy) >= Math.abs(dx) && Math.abs(dy) >= Math.abs(dz)) {
            candidate = hitPos.add(0, dy >= 0.0 ? 1 : -1, 0);
        } else {
            candidate = hitPos.add(0, 0, dz >= 0.0 ? 1 : -1);
        }
        if (candidate.center().distanceTo(eye) > REACH) {
            return null;
        }
        if (!MinecraftClient.getInstance().getWorld().getBlockState(candidate).isReplaceable()) {
            return null;
        }
        return candidate;
    }

    private boolean entityIntersects(PlayerEntity player, BlockPos pos) {
        Box placementBox = new Box(pos.x() + 0.01, pos.y() + 0.01, pos.z() + 0.01,
                pos.x() + 0.99, pos.y() + 0.99, pos.z() + 0.99);
        for (Entity entity : MinecraftClient.getInstance().getWorld()
                .getEntitiesInRange(pos.center(), 2.0)) {
            if (entity == null || entity == player || !entity.isAlive() || !matchesEntity(entity)) {
                continue;
            }
            if (entity.getBox().intersects(placementBox)) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesEntity(Entity entity) {
        Collection<String> selected = entities.getSelected();
        if (selected.isEmpty()) {
            return true;
        }
        String name = entity.getName() == null ? "" : entity.getName().toLowerCase(Locale.ROOT);
        for (String option : selected) {
            String normalized = option.toLowerCase(Locale.ROOT);
            int colon = normalized.indexOf(':');
            if (colon >= 0) {
                normalized = normalized.substring(colon + 1);
            }
            if (normalized.equals("player") && entity.isPlayer()) {
                return true;
            }
            if (!normalized.isEmpty() && name.contains(normalized.replace('_', ' '))) {
                return true;
            }
            if (!normalized.isEmpty() && name.contains(normalized)) {
                return true;
            }
        }
        return false;
    }
}
