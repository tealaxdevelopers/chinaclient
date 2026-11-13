 













package grim.modules.player;

import grim.game.BlockHit;
import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.InteractionManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.MultiKeybindSetting;
import grim.util.Timer;

public final class AutoLeverReplace extends Module {
    
    private final MultiKeybindSetting workWith = new MultiKeybindSetting("Work With", "Auto Trap", "Auto Web");
    private final BoolSetting ignoreWalls = new BoolSetting("Ignore Walls", true);

    private static final int RADIUS = 5;
    private final Timer breakTimer = new Timer();

    public AutoLeverReplace() {
        super("Auto Lever Replace", "Automatically destroys nearby levers", Category.PLAYER);
        registerSettings(workWith, ignoreWalls);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        breakTimer.reset();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        breakTimer.reset();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !breakTimer.hasElapsed(120L)) {
            return;
        }
        if (!workWith.isEnabled("Auto Trap") && !workWith.isEnabled("Auto Web")) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        if (player == null || client.getWorld() == null) {
            return;
        }
        BlockPos lever = findLever(player);
        if (lever == null) {
            return;
        }
        if (!ignoreWalls.get() && !hasLineOfSight(player, lever)) {
            return;
        }
        InteractionManager.getInstance().breakBlock(lever);
        breakTimer.reset();
    }

    private BlockPos findLever(PlayerEntity player) {
        BlockPos origin = player.getBlockPos();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int y = -3; y <= 3; y++) {
                for (int z = -RADIUS; z <= RADIUS; z++) {
                    BlockPos pos = origin.add(x, y, z);
                    BlockState state = MinecraftClient.getInstance().getWorld().getBlockState(pos);
                    if (!isLever(state)) {
                        continue;
                    }
                    double distance = pos.center().squaredDistanceTo(player.getEyePos());
                    if (distance <= (double) (RADIUS * RADIUS) && distance < bestDistance) {
                        bestDistance = distance;
                        best = pos;
                    }
                }
            }
        }
        return best;
    }

    private boolean isLever(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        String path = state.getBlock().getPath();
        return path.equals("lever");
    }

    private boolean hasLineOfSight(PlayerEntity player, BlockPos lever) {
        Vec3d eye = player.getEyePos();
        Vec3d target = lever.center();
        BlockHit hit = MinecraftClient.getInstance().getWorld().raycast(eye, target, 0.05);
        return hit.isEmpty() || lever.equals(hit.pos());
    }
}
