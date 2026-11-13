 












package grim.modules.combat;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.FriendManager;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.SliderSetting;
import grim.util.Timer;

import java.util.List;

public final class AutoDripstone extends Module {
    
    private final SliderSetting cooldown = new SliderSetting("Cooldown", 0.0, 0.0, 10.0, 1.0);

    private final Timer actionTimer = new Timer();
    private int previousSlot = -1;

    public AutoDripstone() {
        super("Auto Dripstone", "Automatically places dripstone and opens trapdoors", Category.COMBAT);
        registerSettings(cooldown);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !actionTimer.hasElapsed(cooldownMs())) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        World world = client.getWorld();
        if (player == null || world == null) {
            return;
        }
        PlayerEntity target = resolveTarget(player, world);
        if (target == null) {
            return;
        }
        BlockPos trapdoor = findTrapdoor(world, target);
        BlockPos placement = trapdoor != null ? findPlacementUnder(trapdoor, world) : findPlacementAtFeet(target, world);
        if (placement == null) {
            return;
        }
        int slot = findDripstone(player);
        if (slot < 0) {
            return;
        }
        ItemStack stack = player.getInventory().getStack(slot);
        previousSlot = player.getInventory().getSelectedSlot();
        player.getInventory().setSelectedSlot(slot);
        boolean placed = InteractionManager.getInstance().placeBlock(placement, slot);
        if (placed && trapdoor != null) {
            InteractionManager.getInstance().useItemOnBlock(trapdoor, stack, slot);
        }
        restoreSlot();
        actionTimer.reset();
    }

    private PlayerEntity resolveTarget(PlayerEntity player, World world) {
        if (TargetManager.current() instanceof PlayerEntity current
                && current.isAlive()
                && !FriendManager.isFriend(current)
                && !TeamManager.isTeammate(current)
                && player.getPos().squaredDistanceTo(current.getPos()) <= 36.0) {
            return current;
        }
        List<PlayerEntity> nearby = world.getPlayersInRange(player.getPos(), 6.0);
        PlayerEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (PlayerEntity candidate : nearby) {
            if (candidate == player || !candidate.isAlive() || candidate.isBot()
                    || FriendManager.isFriend(candidate) || TeamManager.isTeammate(candidate)) {
                continue;
            }
            double distance = player.getPos().squaredDistanceTo(candidate.getPos());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private BlockPos findTrapdoor(World world, PlayerEntity target) {
        int tx = (int) Math.floor(target.getPos().x);
        int ty = (int) Math.floor(target.getPos().y);
        int tz = (int) Math.floor(target.getPos().z);
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int x = -4; x <= 4; x++) {
            for (int y = -3; y <= 2; y++) {
                for (int z = -4; z <= 4; z++) {
                    BlockPos pos = new BlockPos(tx + x, ty + y, tz + z);
                    BlockState state = world.getBlockState(pos);
                    if (state.isAir() || !state.getBlock().getPath().contains("trapdoor")) {
                        continue;
                    }
                    double distance = target.getPos().squaredDistanceTo(pos.center());
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = pos;
                    }
                }
            }
        }
        return best;
    }

    private BlockPos findPlacementUnder(BlockPos trapdoor, World world) {
        BlockPos below = trapdoor.down();
        if (!world.getBlockState(below).isAir()) {
            return null;
        }
        if (!world.getBlockState(below.down()).isSolid()) {
            return null;
        }
        return below;
    }

    private BlockPos findPlacementAtFeet(PlayerEntity target, World world) {
        BlockPos feet = new BlockPos((int) Math.floor(target.getPos().x),
                (int) Math.floor(target.getPos().y), (int) Math.floor(target.getPos().z));
        if (!world.getBlockState(feet).isAir()) {
            return null;
        }
        BlockPos support = feet.down();
        if (!world.getBlockState(support).isSolid()) {
            return null;
        }
        return feet;
    }

    private int findDripstone(PlayerEntity player) {
        List<ItemStack> main = player.getInventory().getMain();
        for (int i = 0; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (!stack.isEmpty() && stack.is("pointed_dripstone")) {
                return i;
            }
        }
        return -1;
    }

    private long cooldownMs() {
        return Math.max(100L, (long) (cooldown.get() * 1000.0));
    }

    private void restoreSlot() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && previousSlot >= 0) {
            player.getInventory().setSelectedSlot(previousSlot);
            previousSlot = -1;
        }
    }
}
