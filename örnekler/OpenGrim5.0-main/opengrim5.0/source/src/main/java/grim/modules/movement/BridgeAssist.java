 














package grim.modules.movement;

import grim.game.BlockPos;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.List;

public final class BridgeAssist extends Module {
    
    private final BoolSetting sneakOnJump = new BoolSetting("Sneak On Jump", false);
    private final RangeSetting edgeDistance = new RangeSetting("Edge Distance", 0.0, 0.3, 0.01);
    private final MultiKeybindSetting activateWhen = new MultiKeybindSetting("Activate When", "Sneak Key Pressed", "Holding Blocks", "Looking Down", "Not Moving Forward");
    private final BoolSetting avoidDoubleSneaking = new BoolSetting("Avoid Double Sneaking", false);
    private final GroupSetting autoBlock = new GroupSetting("Auto Block");
    private final ModeSetting selectBlocks = new ModeSetting(this.autoBlock, "Select Blocks", "No", "No", "On Depletion", "Always");
    private final ModeSetting swapType = new ModeSetting(this.autoBlock, "Swap Type", "Visible", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.autoBlock, "Switch Back", true);
    private final ModeSetting mode = new ModeSetting(this.autoBlock, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.autoBlock, "Switch Back Delay", 0.0, 1000.0, 10.0);
    private final MultiSelectSetting allowedBlocks = new MultiSelectSetting(this.autoBlock, "Allowed Blocks",
            "minecraft:stone", "minecraft:cobblestone", "minecraft:dirt", "minecraft:netherrack",
            "minecraft:sandstone", "minecraft:oak_planks", "minecraft:spruce_planks", "minecraft:birch_planks",
            "minecraft:jungle_planks", "minecraft:acacia_planks", "minecraft:dark_oak_planks");
    private final RangeSetting unsneakDelay = new RangeSetting("Unsneak Delay", 0.0, 250.0, 5.0);

    private final Timer unsneakTimer = new Timer();
    private final Timer switchBackTimer = new Timer();
    private boolean moduleSneak;
    private int previousSlot = -1;

    public BridgeAssist() {
        super("Bridge Assist", "Automatically sneaks near block edges", Category.MOVEMENT);
        registerSettings(sneakOnJump, edgeDistance, activateWhen, avoidDoubleSneaking, autoBlock, selectBlocks,
                swapType, switchBack, mode, switchBackDelay, allowedBlocks, unsneakDelay);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        moduleSneak = false;
        previousSlot = -1;
        unsneakTimer.reset();
        switchBackTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        stopSneaking();
        restoreSlot();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        stopSneaking();
        restoreSlot();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        World world = MinecraftClient.getInstance().getWorld();
        if (player == null || world == null) {
            return;
        }
        boolean activated = shouldActivate(player);
        boolean jumping = sneakOnJump.get() && !player.isOnGround() && player.getVelocity().y > 0.0;
        boolean shouldSneak = activated && (jumping || isNearEdge(player, world));
        if (shouldSneak) {
            if (!player.isSneaking()) {
                player.setSneaking(true);
                moduleSneak = true;
            } else if (!avoidDoubleSneaking.get()) {
                moduleSneak = true;
            }
            unsneakTimer.reset();
            updateBlockSlot(player);
        } else if (moduleSneak && unsneakTimer.hasElapsed((long) Math.max(0.0, unsneakDelay.getLow()))) {
            player.setSneaking(false);
            moduleSneak = false;
        }
        if (previousSlot >= 0 && switchBack.get()
                && switchBackTimer.hasElapsed((long) Math.max(0.0, switchBackDelay.getLow()))) {
            restoreSlot();
        }
    }

    private boolean shouldActivate(PlayerEntity player) {
        Vec3d velocity = player.getVelocity();
        if (activateWhen.isEnabled("Sneak Key Pressed") && player.isSneaking()) {
            return true;
        }
        if (activateWhen.isEnabled("Holding Blocks") && player.getMainHandStack().isBlockItem()) {
            return true;
        }
        if (activateWhen.isEnabled("Looking Down") && player.getPitch() > 35.0f) {
            return true;
        }
        if (activateWhen.isEnabled("Not Moving Forward")) {
            Vec3d forward = RotationUtil.lookVector(player.getYaw(), 0.0f);
            double dot = velocity.x * forward.x + velocity.z * forward.z;
            if (dot < 0.05) {
                return true;
            }
        }
        return false;
    }

    private boolean isNearEdge(PlayerEntity player, World world) {
        int feetX = (int) Math.floor(player.getPos().x);
        int feetY = (int) Math.floor(player.getPos().y) - 1;
        int feetZ = (int) Math.floor(player.getPos().z);
        if (!world.getBlockState(new BlockPos(feetX, feetY, feetZ)).isSolid()) {
            return false;
        }
        Vec3d forward = RotationUtil.lookVector(player.getYaw(), 0.0f);
        double edge = Math.max(0.05, edgeDistance.getHigh());
        for (double scale : new double[]{edge, 0.35, 0.7}) {
            int x = (int) Math.floor(player.getPos().x + forward.x * scale);
            int z = (int) Math.floor(player.getPos().z + forward.z * scale);
            if (x == feetX && z == feetZ) {
                continue;
            }
            if (world.getBlockState(new BlockPos(x, feetY, z)).isAir()) {
                return true;
            }
        }
        return false;
    }

    private void updateBlockSlot(PlayerEntity player) {
        if (mode.is("Manual") || selectBlocks.is("No")) {
            return;
        }
        if (selectBlocks.is("On Depletion") && player.getMainHandStack().isBlockItem()) {
            return;
        }
        int current = player.getInventory().getSelectedSlot();
        List<ItemStack> hotbar = player.getInventory().getHotbar();
        for (int i = 0; i < hotbar.size(); i++) {
            ItemStack stack = hotbar.get(i);
            if (stack.isEmpty() || !stack.isBlockItem()) {
                continue;
            }
            if (!allowedBlocks.getSelected().contains(stack.getItemId().toString())) {
                continue;
            }
            if (i != current) {
                if (previousSlot < 0) {
                    previousSlot = current;
                }
                player.getInventory().setSelectedSlot(i);
                switchBackTimer.reset();
            }
            if (swapType.is("Silent") && switchBack.get()) {
                restoreSlot();
            }
            return;
        }
    }

    private void stopSneaking() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (moduleSneak && player != null) {
            player.setSneaking(false);
        }
        moduleSneak = false;
    }

    private void restoreSlot() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && previousSlot >= 0) {
            player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
    }
}
