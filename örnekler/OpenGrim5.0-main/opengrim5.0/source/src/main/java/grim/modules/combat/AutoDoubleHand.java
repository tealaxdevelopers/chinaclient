 












package grim.modules.combat;

import grim.game.BlockPos;
import grim.game.Blocks;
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
import grim.settings.BoolSetting;
import grim.settings.MultiKeybindSetting;
import grim.settings.MultiSelectSetting;
import grim.settings.SliderSetting;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.List;

public final class AutoDoubleHand extends Module {
    
    private final MultiSelectSetting totemItem = new MultiSelectSetting("Totem Item", "minecraft:totem_of_undying");
    private final BoolSetting totemOnInventory = new BoolSetting("Totem On Inventory", false);
    private final MultiKeybindSetting reactOn = new MultiKeybindSetting("React On", "After Pop", "Crystals", "Anchors", "Sword Pop", "Pearls");
    private final SliderSetting threatDistance = new SliderSetting("Threat Distance", 5.0, 2.0, 10.0, 0.1);
    private final BoolSetting checkPlayersLook = new BoolSetting("Check Players Look", true);
    private final SliderSetting totemSlot = new SliderSetting("Totem Slot", 1.0, 1.0, 9.0, 1.0);

    private final Timer reactTimer = new Timer();
    private float lastHealth = 20.0f;
    private int lastHurtTime;

    public AutoDoubleHand() {
        super("Auto Double Hand", "Automatically performs double hand", Category.COMBAT);
        registerSettings(totemItem, totemOnInventory, reactOn, threatDistance, checkPlayersLook, totemSlot);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        reactTimer.reset();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getPlayer() != null) {
            lastHealth = client.getPlayer().getHealth();
            lastHurtTime = client.getPlayer().getHurtTime();
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        World world = client.getWorld();
        if (player == null || world == null) {
            return;
        }
        float health = player.getHealth();
        int hurtTime = player.getHurtTime();
        boolean popped = lastHealth - health >= 4.0f || hurtTime > lastHurtTime;
        if (player.getOffHandStack().isTotem()) {
            lastHealth = health;
            lastHurtTime = hurtTime;
            return;
        }
        if (!reactTimer.hasElapsed(150)) {
            return;
        }
        lastHealth = health;
        lastHurtTime = hurtTime;
        reactTimer.reset();
        if (!shouldReact(player, world, popped)) {
            return;
        }
        if (!totemItem.isEnabled("minecraft:totem_of_undying")) {
            return;
        }
        int slot = findTotemSlot(player);
        if (slot < 0) {
            return;
        }
        int staging = Math.max(0, Math.min(8, (int) Math.round(totemSlot.get()) - 1));
        ItemStack totem = player.getInventory().getStack(slot);
        if (slot != staging) {
            ItemStack staged = player.getInventory().getStack(staging);
            player.getInventory().setStack(staging, totem);
            player.getInventory().setStack(slot, staged);
            slot = staging;
            totem = player.getInventory().getStack(staging);
        }
        if (totem.isEmpty()) {
            return;
        }
        ItemStack oldOffhand = player.getOffHandStack();
        player.setOffHandStack(totem);
        player.getInventory().setStack(slot, oldOffhand.isEmpty() ? ItemStack.EMPTY : oldOffhand);
    }

    private boolean shouldReact(PlayerEntity player, World world, boolean popped) {
        if (reactOn.isEnabled("After Pop") && popped) {
            return true;
        }
        if (reactOn.isEnabled("Crystals") && hasCrystalNearby(world, player)) {
            return true;
        }
        if (reactOn.isEnabled("Anchors") && hasAnchorNearby(world, player)) {
            return true;
        }
        if (reactOn.isEnabled("Pearls") && hasPearlNearby(world, player)) {
            return true;
        }
        return reactOn.isEnabled("Sword Pop") && hasSwordThreat(player, world);
    }

    private boolean hasCrystalNearby(World world, PlayerEntity player) {
        for (Entity entity : world.getEntitiesInRange(player.getPos(), threatDistance.get())) {
            String name = entity.getName() == null ? "" : entity.getName().toLowerCase();
            if (entity.isAlive() && (name.contains("end_crystal") || name.contains("crystal"))) {
                return true;
            }
        }
        return false;
    }

    private boolean hasAnchorNearby(World world, PlayerEntity player) {
        int px = (int) Math.floor(player.getPos().x);
        int py = (int) Math.floor(player.getPos().y);
        int pz = (int) Math.floor(player.getPos().z);
        int radius = (int) Math.ceil(threatDistance.get());
        for (int x = -radius; x <= radius; x++) {
            for (int y = -3; y <= 3; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos pos = new BlockPos(px + x, py + y, pz + z);
                    if (world.getBlockState(pos).isOf(Blocks.RESPAWN_ANCHOR)
                            && player.getPos().squaredDistanceTo(pos.center()) <= threatDistance.get() * threatDistance.get()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean hasPearlNearby(World world, PlayerEntity player) {
        for (Entity entity : world.getEntitiesInRange(player.getPos(), threatDistance.get())) {
            String name = entity.getName() == null ? "" : entity.getName().toLowerCase();
            if (entity.isAlive() && name.contains("ender_pearl")) {
                return true;
            }
        }
        return false;
    }

    private boolean hasSwordThreat(PlayerEntity player, World world) {
        for (PlayerEntity other : world.getPlayersInRange(player.getPos(), threatDistance.get())) {
            if (other == player || !other.isAlive()
                    || FriendManager.isFriend(other) || TeamManager.isTeammate(other)) {
                continue;
            }
            ItemStack held = other.getHeldItem();
            if (held.isEmpty() || !(held.isSword() || held.isAxe() || held.isMace())) {
                continue;
            }
            if (!checkPlayersLook.get() || isLookingAt(other, player)) {
                return true;
            }
        }
        return false;
    }

    private boolean isLookingAt(PlayerEntity viewer, PlayerEntity target) {
        Vec3d toTarget = target.getEyePos().subtract(viewer.getEyePos());
        double length = toTarget.length();
        if (length < 1.0e-4) {
            return true;
        }
        Vec3d look = RotationUtil.lookVector(viewer.getYaw(), viewer.getPitch()).normalize();
        return look.dot(toTarget.multiply(1.0 / length)) > 0.55;
    }

    private int findTotemSlot(PlayerEntity player) {
        List<ItemStack> main = player.getInventory().getMain();
        int end = totemOnInventory.get() ? main.size() : Math.min(9, main.size());
        for (int i = 0; i < end; i++) {
            ItemStack stack = main.get(i);
            if (!stack.isEmpty() && stack.isTotem()) {
                return i;
            }
        }
        return -1;
    }
}
