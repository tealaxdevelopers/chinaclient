 









package grim.modules.player;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.Blocks;
import grim.game.InteractionManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.Timer;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public final class Nuker extends Module {
    
    private final SliderSetting range = new SliderSetting("Range", 4.5, 2.0, 6.0, 0.1);
    private final SliderSetting right = new SliderSetting("Right", 1.0, 0.0, 6.0, 1.0);
    private final GroupSetting rotations = new GroupSetting("Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.rotations, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.rotations, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.rotations, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.rotations, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.rotations, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.rotations, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.rotations, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.rotations, "Movement Correction", "Silent", "None", "Focused", "Silent");
    private final BoolSetting filled = new BoolSetting("Filled", false);
    private final ModeSetting blockToMine = new ModeSetting("Block To Mine", "From List", "From List", "Selected", "All");
    private final KeybindSetting selectionKey = new KeybindSetting("Selection Key", "Unbound");
    private final ModeSetting shape = new ModeSetting("Shape", "Sphere", "Sphere", "Uniform Cube", "Cube");
    private final MultiKeybindSetting avoidFluids = new MultiKeybindSetting("Avoid Fluids", "Water", "Lava");
    private final SliderSetting left = new SliderSetting("Left", 1.0, 0.0, 6.0, 1.0);
    private final MultiKeybindSetting options = new MultiKeybindSetting("Options", "Check Raycast");
    private final ColorSetting fillColor = new ColorSetting("Fill Color", new Color(151, 71, 255, 128));
    private final GroupSetting limitFOV = new GroupSetting("Limit FOV");
    private final SliderSetting pitchLimit = new SliderSetting(this.limitFOV, "Pitch Limit", 45.0, 10.0, 180.0, 1.0);
    private final SliderSetting fov = new SliderSetting(this.limitFOV, "FOV", 90.0, 10.0, 180.0, 1.0);
    private final ModeSetting limitMode = new ModeSetting(this.limitFOV, "Limit Mode", "Single", "Single", "Split");
    private final SliderSetting yawLimit = new SliderSetting(this.limitFOV, "Yaw Limit", 90.0, 10.0, 180.0, 1.0);
    private final ColorSetting drawFOVColor = new ColorSetting(this.limitFOV, "Draw FOV Color", new Color(151, 71, 255, 255));
    private final BoolSetting drawFOV = new BoolSetting(this.limitFOV, "Draw FOV", false);
    private final BoolSetting mineInScreens = new BoolSetting("Mine In Screens", false);
    private final SliderSetting down = new SliderSetting("Down", 1.0, 0.0, 6.0, 1.0);
    private final BoolSetting renderBlock = new BoolSetting("Render Block", false);
    private final SliderSetting forward = new SliderSetting("Forward", 1.0, 0.0, 6.0, 1.0);
    private final ModeSetting miningSpeed = new ModeSetting("Mining Speed", "Normal", "Normal", "Faster", "Fastest");
    private final SliderSetting up = new SliderSetting("Up", 1.0, 0.0, 6.0, 1.0);
    private final ColorSetting outlineColor = new ColorSetting("Outline Color", new Color(151, 71, 255, 255));
    private final SliderSetting delay = new SliderSetting("Delay", 0.0, 0.0, 20.0, 1.0);
    private final MultiSelectSetting blocks = new MultiSelectSetting("Blocks");
    private final SliderSetting back = new SliderSetting("Back", 1.0, 0.0, 6.0, 1.0);

    private final Timer mineTimer = new Timer();
    private final List<BlockPos> targets = new ArrayList<>();

    public Nuker() {
        super("Nuker", "Breaks blocks around the player", Category.PLAYER);
        registerSettings(range, right, rotations, rotationMode, horizontalSpeed, resetThreshold, considerInventory,
                resetAfterTicks, smoothMode, verticalSpeed, movementCorrection, filled, blockToMine, selectionKey,
                shape, avoidFluids, left, options, fillColor, limitFOV, pitchLimit, fov, limitMode, yawLimit,
                drawFOVColor, drawFOV, mineInScreens, down, renderBlock, forward, miningSpeed, up, outlineColor,
                delay, blocks, back);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        targets.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        targets.clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !mineTimer.hasElapsed((long) Math.max(20.0, delay.get() * 10.0))) {
            return;
        }
        mineTimer.reset();
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        targets.clear();
        collectTargets(player);
        if (!targets.isEmpty()) {
            InteractionManager.getInstance().breakBlock(targets.get(0));
        }
    }

    private void collectTargets(PlayerEntity player) {
        int r = (int) Math.ceil(range.get());
        int px = (int) Math.floor(player.getPos().x);
        int py = (int) Math.floor(player.getPos().y);
        int pz = (int) Math.floor(player.getPos().z);
        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    if (shape.is("Sphere") && x * x + y * y + z * z > r * r) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(px + x, py + y, pz + z);
                    BlockState state = MinecraftClient.getInstance().getWorld().getBlockState(pos);
                    if (state.isAir() || !matches(state) || avoids(state)) {
                        continue;
                    }
                    if (!insideFov(player, pos.center())) {
                        continue;
                    }
                    targets.add(pos);
                }
            }
        }
    }

    private boolean matches(BlockState state) {
        if (blockToMine.is("All")) {
            return true;
        }
        String path = state.getBlock().getPath();
        for (String selected : blocks.getSelected()) {
            String normalized = selected.toLowerCase();
            int colon = normalized.indexOf(':');
            if (colon >= 0) {
                normalized = normalized.substring(colon + 1);
            }
            if (normalized.equals(path)) {
                return true;
            }
        }
        return blockToMine.is("Selected") && state.getBlock() == Blocks.STONE;
    }

    private boolean avoids(BlockState state) {
        return (avoidFluids.isEnabled("Water") && state.isOf(Blocks.WATER))
                || (avoidFluids.isEnabled("Lava") && state.isOf(Blocks.LAVA));
    }

    private boolean insideFov(PlayerEntity player, Vec3d point) {
        if (!limitMode.is("Single") && !limitMode.is("Split")) {
            return true;
        }
        double dx = point.x - player.getPos().x;
        double dy = point.y - (player.getPos().y + 1.5);
        double dz = point.z - player.getPos().z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double pitch = Math.toDegrees(Math.atan2(dy, horizontal));
        double yaw = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
        if (Math.abs(pitch) > pitchLimit.get() / 2.0) {
            return false;
        }
        double deltaYaw = Math.abs(((yaw - player.getYaw() + 540.0) % 360.0) - 180.0);
        return deltaYaw <= yawLimit.get() / 2.0;
    }

    public List<BlockPos> getTargets() {
        return targets;
    }
}
