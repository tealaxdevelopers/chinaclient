 











package grim.modules.movement;

import grim.game.BlockPos;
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

public final class Scaffold extends Module {
    
    private final GroupSetting autoBlock = new GroupSetting("Auto Block");
    private final ModeSetting selectBlocks = new ModeSetting(this.autoBlock, "Select Blocks", "On Depletion", "No", "On Depletion", "Always");
    private final ModeSetting swapType = new ModeSetting(this.autoBlock, "Swap Type", "Silent", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.autoBlock, "Switch Back", true);
    private final ModeSetting mode = new ModeSetting(this.autoBlock, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.autoBlock, "Switch Back Delay", 0.0, 1000.0, 10.0);
    private final SliderSetting doNotUseBelowCount = new SliderSetting(this.autoBlock, "Do Not Use Below Count", 1.0, 0.0, 64.0, 1.0);
    private final MultiSelectSetting allowedBlocks = new MultiSelectSetting(this.autoBlock, "Allowed Blocks",
            "minecraft:stone", "minecraft:cobblestone", "minecraft:dirt", "minecraft:netherrack",
            "minecraft:sandstone", "minecraft:oak_planks", "minecraft:spruce_planks", "minecraft:birch_planks",
            "minecraft:jungle_planks", "minecraft:acacia_planks", "minecraft:dark_oak_planks");
    private final SliderSetting minDistance = new SliderSetting("Min Distance", 0.0, 0.0, 0.25, 0.01);
    private final RangeSetting delay = new RangeSetting("Delay", 0.0, 40.0, 1.0);
    private final GroupSetting prediction = new GroupSetting("Prediction");
    private final SliderSetting bootstrapBackoff = new SliderSetting(this.prediction, "Bootstrap Backoff", 0.2, 0.0, 0.4, 0.01);
    private final SliderSetting predictionCutoffDistance = new SliderSetting(this.prediction, "Prediction Cutoff Distance", 0.05, 0.0, 0.3, 0.01);
    private final ModeSetting swing = new ModeSetting(this.prediction, "Swing", "Do Not Hide", "Do Not Hide", "Hide For Both", "Hide For Client", "Hide For Server");
    private final RangeSetting cps = new RangeSetting(this.prediction, "CPS", 1.0, 100.0, 1.0);
    private final ModeSetting clickTechnique = new ModeSetting(this.prediction, "Click Technique", "Stabilized", "Stabilized", "Efficient", "Spamming", "Double Click", "Drag", "Butterfly", "Normal Distribution");
    private final BoolSetting failedAttemptsOnly = new BoolSetting(this.prediction, "Failed Attempts Only", true);
    private final GroupSetting simulatePlacementAttempts = new GroupSetting(this.prediction, "Simulate Placement Attempts");
    private final BoolSetting ledge = new BoolSetting(this.prediction, "Ledge", true);
    private final ModeSetting rotationMode = new ModeSetting(this.prediction, "Rotation Mode", "Stabilized", "Center", "Random", "Stabilized", "Nearest Rotation", "Reverse Yaw", "Diagonal Yaw", "Angle Yaw", "Edge Point");
    private final BoolSetting requiresSight = new BoolSetting(this.prediction, "Requires Sight", false);
    private final RangeSetting blocksToEagle = new RangeSetting(this.prediction, "Blocks To Eagle", 0.0, 10.0, 1.0);
    private final RangeSetting edgeDistance = new RangeSetting(this.prediction, "Edge Distance", 0.01, 1.3, 0.01);
    private final SliderSetting warmupPlacements = new SliderSetting(this.prediction, "Warmup Placements", 2.0, 0.0, 4.0, 1.0);
    private final BoolSetting onlyOnGround = new BoolSetting(this.prediction, "Only On Ground", true);
    private final GroupSetting eagle = new GroupSetting(this.prediction, "Eagle");
    private final ModeSetting resetMode = new ModeSetting(this.prediction, "Reset Mode", "Reset", "Reverse", "Reset");
    private final SliderSetting straight = new SliderSetting(this.prediction, "Straight", 0.0, 0.0, 5.0, 1.0);
    private final RangeSetting jump = new RangeSetting(this.prediction, "Jump", 0.0, 10.0, 1.0);
    private final GroupSetting telly = new GroupSetting(this.prediction, "Telly");
    private final BoolSetting down = new BoolSetting(this.prediction, "Down", false);
    private final BoolSetting stabilizeMovement = new BoolSetting(this.prediction, "Stabilize Movement", true);
    private final SliderSetting expandLength = new SliderSetting(this.prediction, "Expand Length", 4.0, 1.0, 10.0, 1.0);
    private final MultiKeybindSetting godBridgeModes = new MultiKeybindSetting(this.prediction, "God Bridge Modes", "Jump");
    private final SliderSetting forceSneakBelowCount = new SliderSetting(this.prediction, "Force Sneak Below Count", 3.0, 0.0, 10.0, 1.0);
    private final RangeSetting sneakTime = new RangeSetting(this.prediction, "Sneak Time", 1.0, 10.0, 1.0);
    private final ModeSetting client = new ModeSetting(this.prediction, "Client", "Do Not Change", "Do Not Change", "Force Sprint", "Force No Sprint", "No Sprint On Place", "No Sprint On Ground");
    private final ModeSetting server = new ModeSetting(this.prediction, "Server", "Do Not Change", "Do Not Change", "Force Sprint", "Force No Sprint", "No Sprint On Place", "No Sprint On Ground");
    private final GroupSetting sprintControl = new GroupSetting(this.prediction, "Sprint Control");
    private final SliderSetting speedLimit = new SliderSetting(this.prediction, "Speed Limit", 0.11, 0.01, 0.4, 0.01);
    private final GroupSetting speedLimiter = new GroupSetting(this.prediction, "Speed Limiter");
    private final ModeSetting technique = new ModeSetting(this.prediction, "Technique", "Normal", "Normal", "Expand", "God Bridge");
    private final ModeSetting sameY = new ModeSetting(this.prediction, "Same Y", "Off", "Off", "On", "Jump Key", "Falling");
    private final GroupSetting rotations = new GroupSetting(this.prediction, "Rotations");
    private final ModeSetting predictionRotationMode = new ModeSetting(this.prediction, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.prediction, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.prediction, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.prediction, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.prediction, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.prediction, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.prediction, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.prediction, "Movement Correction", "Silent", "None", "Focused", "Silent");

    private final Timer placeTimer = new Timer();
    private int previousSlot = -1;

    public Scaffold() {
        super("Scaffold", "Automatically places blocks under the player", Category.MOVEMENT);
        registerSettings(autoBlock, selectBlocks, swapType, switchBack, mode, switchBackDelay, doNotUseBelowCount,
                allowedBlocks, minDistance, delay, prediction, bootstrapBackoff, predictionCutoffDistance, swing, cps,
                clickTechnique, failedAttemptsOnly, simulatePlacementAttempts, ledge, rotationMode, requiresSight,
                blocksToEagle, edgeDistance, warmupPlacements, onlyOnGround, eagle, resetMode, straight, jump,
                telly, down, stabilizeMovement, expandLength, godBridgeModes, forceSneakBelowCount, sneakTime,
                client, server, sprintControl, speedLimit, speedLimiter, technique, sameY, rotations,
                predictionRotationMode, horizontalSpeed, resetThreshold, considerInventory, resetAfterTicks,
                smoothMode, verticalSpeed, movementCorrection);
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
        if (player == null || !player.isOnGround()) {
            return;
        }
        Vec3d velocity = player.getVelocity();
        double horizontal = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
        if (horizontal < Math.max(0.01, minDistance.get())) {
            return;
        }
        if (!placeTimer.hasElapsed((long) Math.max(10.0, delay.getLow()))) {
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

    private int findBlockSlot(PlayerEntity player) {
        if (selectBlocks.is("No")) {
            return player.getInventory().getSelectedSlot();
        }
        List<ItemStack> main = player.getInventory().getMain();
        for (int i = 0; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (stack.isEmpty() || stack.getCount() < doNotUseBelowCount.getInt()) {
                continue;
            }
            if (allowedBlocks.getSelected().contains(stack.getItemId().toString())) {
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
