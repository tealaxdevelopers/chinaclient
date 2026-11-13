 














package grim.modules.combat;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.GroupSetting;
import grim.settings.ModeSetting;
import grim.settings.RangeSetting;
import grim.util.RotationUtil;
import grim.util.Timer;

public final class AutoTool extends Module {
    
    private final GroupSetting slotSwap = new GroupSetting("Slot Swap");
    private final RangeSetting switchDelay = new RangeSetting(this.slotSwap, "Switch Delay", 0.0, 1000.0, 50.0);
    private final ModeSetting swapType = new ModeSetting(this.slotSwap, "Swap Type", "Visible", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.slotSwap, "Switch Back", true);
    private final ModeSetting mode = new ModeSetting(this.slotSwap, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.slotSwap, "Switch Back Delay", 0.0, 1000.0, 10.0);

    private static final double REACH = 4.5;
    private static final double RAY_STEP = 0.2;

    private final Timer switchTimer = new Timer();
    private final Timer idleTimer = new Timer();
    private int previousSlot = -1;
    private boolean firstAction = true;

    public AutoTool() {
        super("Auto Tool", "Automatically selects the best mining tool", Category.COMBAT);
        registerSettings(slotSwap, switchDelay, swapType, switchBack, mode, switchBackDelay);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        firstAction = true;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
        firstAction = true;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || mode.is("Manual")) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        World world = client.getWorld();
        if (player == null || world == null) {
            return;
        }
        BlockPos target = findTargetBlock(player, world);
        if (target == null) {
            if (switchBack.get() && previousSlot >= 0
                    && idleTimer.hasElapsed((long) Math.max(0.0, switchBackDelay.getLow()))) {
                restoreSlot();
            }
            return;
        }
        idleTimer.reset();
        if (!switchTimer.hasElapsed((long) Math.max(0.0, switchDelay.getLow())) && !firstAction) {
            return;
        }
        BlockState state = world.getBlockState(target);
        int best = findBestTool(player, state);
        if (best < 0 || best == player.getInventory().getSelectedSlot()) {
            return;
        }
        if (previousSlot < 0) {
            previousSlot = player.getInventory().getSelectedSlot();
        }
        applySlot(player, best);
        switchTimer.reset();
        firstAction = false;
    }

    private BlockPos findTargetBlock(PlayerEntity player, World world) {
        Vec3d eye = player.getEyePos();
        Vec3d look = RotationUtil.lookVector(player.getYaw(), player.getPitch());
        Vec3d end = eye.add(look.multiply(REACH));
        var hit = world.raycast(eye, end, RAY_STEP);
        if (hit.isEmpty() || !hit.state().isSolid()) {
            return null;
        }
        return hit.pos();
    }

    private int findBestTool(PlayerEntity player, BlockState state) {
        ToolKind kind = kindFor(state);
        int bestSlot = -1;
        int bestScore = 0;
        int hotbar = Math.min(9, player.getInventory().getMain().size());
        for (int slot = 0; slot < hotbar; slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (stack.isEmpty()) {
                continue;
            }
            int score = scoreTool(stack, kind);
            if (score > bestScore) {
                bestScore = score;
                bestSlot = slot;
            }
        }
        return bestSlot;
    }

    private int scoreTool(ItemStack stack, ToolKind kind) {
        int tier = toolTier(stack);
        if (tier <= 0) {
            return 0;
        }
        boolean matches = switch (kind) {
            case PICKAXE -> stack.isPickaxe();
            case AXE -> stack.isAxe();
            case SHOVEL -> stack.isShovel();
            case SHEARS -> stack.is("shears");
            case ANY -> true;
        };
        return matches ? 10 + tier * 2 : 0;
    }

    private int toolTier(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        String path = stack.getItemId().path();
        if (path.startsWith("netherite_")) {
            return 6;
        }
        if (path.startsWith("diamond_")) {
            return 5;
        }
        if (path.startsWith("iron_")) {
            return 4;
        }
        if (path.startsWith("golden_")) {
            return 3;
        }
        if (path.startsWith("stone_")) {
            return 2;
        }
        if (path.startsWith("wooden_")) {
            return 1;
        }
        return stack.is("shears") ? 3 : 0;
    }

    private ToolKind kindFor(BlockState state) {
        String path = state.getBlock().getPath();
        if (path.contains("log") || path.contains("wood") || path.contains("planks")
                || path.contains("fence") || path.contains("chest") || path.contains("table")) {
            return ToolKind.AXE;
        }
        if (path.contains("leaves") || path.equals("cobweb") || path.contains("vine")
                || path.contains("wool") || path.contains("melon")) {
            return ToolKind.SHEARS;
        }
        if (path.contains("dirt") || path.contains("sand") || path.contains("gravel")
                || path.contains("clay") || path.contains("snow") || path.contains("soul_sand")) {
            return ToolKind.SHOVEL;
        }
        if (path.contains("stone") || path.contains("ore") || path.contains("deepslate")
                || path.contains("obsidian") || path.contains("netherrack") || path.contains("brick")
                || path.contains("terracotta") || path.contains("concrete")) {
            return ToolKind.PICKAXE;
        }
        return ToolKind.ANY;
    }

    private void applySlot(PlayerEntity player, int slot) {
        if (swapType.is("Silent")) {
            InteractionManager.getInstance().setSelectedSlot(slot);
        } else {
            player.getInventory().setSelectedSlot(slot);
        }
    }

    private void restoreSlot() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && previousSlot >= 0) {
            player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
    }

    private enum ToolKind {
        PICKAXE,
        AXE,
        SHOVEL,
        SHEARS,
        ANY
    }
}
