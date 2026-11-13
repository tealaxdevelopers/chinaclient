 










package grim.modules.movement;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.Timer;

import java.util.List;

public final class Clutch extends Module {
    
    private final GroupSetting rotations = new GroupSetting("Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.rotations, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.rotations, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.rotations, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.rotations, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.rotations, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.rotations, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.rotations, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.rotations, "Movement Correction", "Silent", "None", "Focused", "Silent");
    private final RangeSetting placeSpeed = new RangeSetting("Place Speed", 1.0, 20.0, 1.0);
    private final SliderSetting minimumHeight = new SliderSetting(this.placeSpeed, "Minimum Height", 8.0, 4.0, 20.0, 0.1);
    private final BoolSetting keepJumpDirection = new BoolSetting(this.placeSpeed, "Keep Jump Direction", false);
    private final MultiKeybindSetting activateWhen = new MultiKeybindSetting(this.placeSpeed, "Activate When", "In Air", "Recently Damaged", "Moving Backwards");
    private final BoolSetting onlyPlaceSideways = new BoolSetting(this.placeSpeed, "Only Place Sideways", false);
    private final SliderSetting range = new SliderSetting("Range", 5.0, 2.0, 10.0, 0.1);
    private final GroupSetting autoBlock = new GroupSetting("Auto Block");
    private final ModeSetting selectBlocks = new ModeSetting(this.autoBlock, "Select Blocks", "Always", "No", "On Depletion", "Always");
    private final ModeSetting swapType = new ModeSetting(this.autoBlock, "Swap Type", "Visible", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.autoBlock, "Switch Back", true);
    private final ModeSetting mode = new ModeSetting(this.autoBlock, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.autoBlock, "Switch Back Delay", 0.0, 1000.0, 10.0);
    private final MultiSelectSetting allowedBlocks = new MultiSelectSetting(this.autoBlock, "Allowed Blocks",
            "minecraft:stone", "minecraft:cobblestone", "minecraft:dirt", "minecraft:netherrack",
            "minecraft:sandstone", "minecraft:oak_planks", "minecraft:spruce_planks", "minecraft:birch_planks",
            "minecraft:jungle_planks", "minecraft:acacia_planks", "minecraft:dark_oak_planks");

    private final Timer placeTimer = new Timer();
    private int previousSlot = -1;

    public Clutch() {
        super("Clutch", "Places blocks to break a fall", Category.MOVEMENT);
        registerSettings(rotations, rotationMode, horizontalSpeed, resetThreshold, considerInventory, resetAfterTicks,
                smoothMode, verticalSpeed, movementCorrection, placeSpeed, minimumHeight, keepJumpDirection,
                activateWhen, onlyPlaceSideways, range, autoBlock, selectBlocks, swapType, switchBack, mode,
                switchBackDelay, allowedBlocks);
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
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null || !shouldActivate(player)) {
            return;
        }
        if (player.getPos().y - Math.floor(player.getPos().y) < minimumHeight.get() / 10.0) {
            return;
        }
        if (!placeTimer.hasElapsed((long) placeSpeed.getLow())) {
            return;
        }
        BlockPos below = new BlockPos((int) Math.floor(player.getPos().x),
                (int) Math.floor(player.getPos().y) - 1, (int) Math.floor(player.getPos().z));
        if (!MinecraftClient.getInstance().getWorld().getBlockState(below).isAir()) {
            return;
        }
        int slot = findBlockSlot(player);
        if (slot < 0) {
            return;
        }
        previousSlot = player.getInventory().getSelectedSlot();
        player.getInventory().setSelectedSlot(slot);
        InteractionManager.getInstance().placeBlock(below, slot);
        placeTimer.reset();
        if (switchBack.get()) {
            restoreSlot();
        }
    }

    private boolean shouldActivate(PlayerEntity player) {
        boolean air = activateWhen.isEnabled("In Air") && !player.isOnGround() && player.getVelocity().y < 0.0;
        boolean hurt = activateWhen.isEnabled("Recently Damaged") && player.getHealth() < player.getMaxHealth();
        boolean backwards = activateWhen.isEnabled("Moving Backwards")
                && player.getVelocity().x * Math.sin(Math.toRadians(player.getYaw()))
                + player.getVelocity().z * Math.cos(Math.toRadians(player.getYaw())) < 0.0;
        return air || hurt || backwards;
    }

    private int findBlockSlot(PlayerEntity player) {
        if (selectBlocks.is("No")) {
            return player.getInventory().getSelectedSlot();
        }
        List<ItemStack> main = player.getInventory().getMain();
        for (int i = 0; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            String id = stack.getItemId().toString();
            if (allowedBlocks.getSelected().contains(id)) {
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
