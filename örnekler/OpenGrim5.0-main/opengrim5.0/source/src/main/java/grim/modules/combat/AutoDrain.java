 









package grim.modules.combat;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.Blocks;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.*;
import grim.util.Timer;

import java.util.List;

public final class AutoDrain extends Module {
    
    private final ModeSetting mode = new ModeSetting("Mode", "Blatant", "Blatant", "Legit");
    private final MultiSelectSetting drainBlocks = new MultiSelectSetting("Drain Blocks", "minecraft:cobweb");
    private final MultiKeybindSetting useForDrain = new MultiKeybindSetting("Use For Drain", "Bucket");
    private final GroupSetting slotSwap = new GroupSetting("Slot Swap");
    private final RangeSetting switchDelay = new RangeSetting(this.slotSwap, "Switch Delay", 0.0, 1000.0, 50.0);
    private final ModeSetting swapType = new ModeSetting(this.slotSwap, "Swap Type", "Visible", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.slotSwap, "Switch Back", true);
    private final ModeSetting slotSwapMode = new ModeSetting(this.slotSwap, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.slotSwap, "Switch Back Delay", 0.0, 1000.0, 10.0);
    private final MultiKeybindSetting stealMode = new MultiKeybindSetting("Steal Mode", "Water Cobweb");
    private final BoolSetting cancelInScreens = new BoolSetting("Cancel In Screens", true);
    private final MultiKeybindSetting cancelFor = new MultiKeybindSetting("Cancel For", "Own");

    private final Timer actionTimer = new Timer();
    private int previousSlot = -1;

    public AutoDrain() {
        super("Auto Drain", "Removes cobwebs and fluids around the player", Category.COMBAT);
        registerSettings(mode, drainBlocks, useForDrain, slotSwap, switchDelay, swapType, switchBack, slotSwapMode,
                switchBackDelay, stealMode, cancelInScreens, cancelFor);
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
        if (!isEnabled()) {
            return;
        }
        if (cancelInScreens.get() && MinecraftClient.getInstance().getCurrentScreen() != null) {
            return;
        }
        if (!actionTimer.hasElapsed((long) Math.max(50.0, switchDelay.getLow()))) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        BlockPos target = findDrain(player);
        if (target == null) {
            return;
        }
        int slot = findBucketSlot(player);
        if (slot < 0) {
            return;
        }
        previousSlot = player.getInventory().getSelectedSlot();
        player.getInventory().setSelectedSlot(slot);
        InteractionManager.getInstance().useItemOnBlock(target, player.getInventory().getStack(slot), slot);
        actionTimer.reset();
        if (switchBack.get()) {
            restoreSlot();
        }
    }

    private BlockPos findDrain(PlayerEntity player) {
        int px = (int) Math.floor(player.getPos().x);
        int py = (int) Math.floor(player.getPos().y);
        int pz = (int) Math.floor(player.getPos().z);
        for (int x = -4; x <= 4; x++) {
            for (int y = -3; y <= 3; y++) {
                for (int z = -4; z <= 4; z++) {
                    BlockPos pos = new BlockPos(px + x, py + y, pz + z);
                    BlockState state = MinecraftClient.getInstance().getWorld().getBlockState(pos);
                    if (state.isOf(Blocks.WATER) || state.isOf(Blocks.LAVA)) {
                        if (stealMode.isEnabled("Water Cobweb")) {
                            return pos;
                        }
                    }
                    if (drainBlocks.getSelected().contains(state.getBlock().getId().toString())) {
                        return pos;
                    }
                }
            }
        }
        return null;
    }

    private int findBucketSlot(PlayerEntity player) {
        List<ItemStack> main = player.getInventory().getMain();
        for (int i = 0; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (!stack.isEmpty() && stack.getItemId().path().equals("bucket")) {
                return i;
            }
        }
        return -1;
    }

    private void restoreSlot() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && previousSlot >= 0) {
            player.getInventory().setSelectedSlot(previousSlot);
            previousSlot = -1;
        }
    }
}
