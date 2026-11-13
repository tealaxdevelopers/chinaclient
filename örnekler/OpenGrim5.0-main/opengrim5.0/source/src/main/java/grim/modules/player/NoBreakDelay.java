 












package grim.modules.player;

import grim.event.BlockUpdateEvent;
import grim.game.BlockHit;
import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.InteractionManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.SliderSetting;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.Locale;
import java.util.Set;

public final class NoBreakDelay extends Module {
    
    private final SliderSetting destroyDelay = new SliderSetting("Destroy Delay", 0.0, 0.0, 10.0, 1.0);

    private static final Set<String> PROTECTED = Set.of(
            "bedrock", "barrier", "command_block", "chain_command_block", "repeating_command_block",
            "structure_block", "structure_void", "jigsaw", "end_portal", "end_portal_frame",
            "end_gateway", "nether_portal", "water", "lava", "fire", "soul_fire", "reinforced_deepslate");

    private static final double REACH = 5.0;
    private final Timer breakTimer = new Timer();
    private BlockPos currentTarget;

    public NoBreakDelay() {
        super("No Break Delay", "Removes the block breaking delay", Category.PLAYER);
        registerSettings(destroyDelay);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        stopBreaking();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        stopBreaking();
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
            stopBreaking();
            return;
        }
        if (client.getCurrentScreen() != null) {
            stopBreaking();
            return;
        }
        if (!player.getMainHandStack().isTool() && !player.getMainHandStack().isSword()) {
            stopBreaking();
            return;
        }
        BlockPos target = findTarget(player, world);
        if (target == null) {
            stopBreaking();
            return;
        }
        if (!target.equals(currentTarget)) {
            stopBreaking();
            currentTarget = target;
            InteractionManager.getInstance().startBreaking(target);
        }
        BlockState state = world.getBlockState(target);
        if (state.isAir() || isProtected(state)) {
            stopBreaking();
            return;
        }
        long delay = Math.max(0L, (long) (destroyDelay.get() * 50.0));
        if (!breakTimer.hasElapsed(delay)) {
            return;
        }
        InteractionManager.getInstance().breakBlock(target);
        breakTimer.reset();
    }

    @Override
    public void onBlockUpdate(BlockUpdateEvent event) {
        if (!isEnabled() || event == null || currentTarget == null) {
            return;
        }
        if (currentTarget.equals(event.getPos()) && event.getState().isAir()) {
            currentTarget = null;
        }
    }

     
    public boolean isBreakable(BlockState state) {
        return state != null && !state.isAir() && !isProtected(state);
    }

    public BlockPos getCurrentTarget() {
        return currentTarget;
    }

    private BlockPos findTarget(PlayerEntity player, World world) {
        Vec3d eye = player.getEyePos();
        Vec3d look = RotationUtil.lookVector(player.getYaw(), player.getPitch()).normalize();
        BlockHit hit = world.raycast(eye, eye.add(look.multiply(REACH)), 0.1);
        if (hit.isEmpty()) {
            return null;
        }
        return hit.pos();
    }

    private boolean isProtected(BlockState state) {
        String path = state.getBlock().getPath().toLowerCase(Locale.ROOT);
        return PROTECTED.contains(path);
    }

    private void stopBreaking() {
        if (currentTarget != null) {
            InteractionManager.getInstance().stopBreaking(currentTarget);
            currentTarget = null;
        }
    }
}
