 













package grim.modules.combat;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.Blocks;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.ModeSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

public final class AutoMLG extends Module {
    
    private final BoolSetting anchorPlayer = new BoolSetting("Anchor Player", false);
    private final BoolSetting pickUp = new BoolSetting("Pick Up", false);
    private final SliderSetting threshold = new SliderSetting("Threshold", 4.0, 3.0, 15.0, 0.1);
    private final ModeSetting mode = new ModeSetting("Mode", "Bucket", "Bucket", "Slime", "Honey", "Cobweb", "HayBale", "Cherry");

    private static final int MAX_GROUND_SCAN = 32;

    private final Timer placeTimer = new Timer();
    private int previousSlot = -1;
    private BlockPos placedPos;
    private boolean firstAction = true;

    public AutoMLG() {
        super("Auto MLG", "Places blocks below you to prevent fall damage", Category.COMBAT);
        registerSettings(anchorPlayer, pickUp, threshold, mode);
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
        placedPos = null;
        firstAction = true;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
        placedPos = null;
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
        if (pickUp.get()) {
            tryPickUp(player, world);
        }
        if (player.isOnGround() || player.getVelocity().y >= 0.0 || player.isInWater() || player.isInLava()) {
            return;
        }
        double height = heightAboveGround(player, world);
        if (height < 0.0 || height > threshold.get()) {
            return;
        }
        if (!placeTimer.hasElapsed(50) && !firstAction) {
            return;
        }
        BlockPos placement = findPlacement(player);
        if (placement == null || !world.getBlockState(placement).isReplaceable()) {
            return;
        }
        int slot = findModeItem(player);
        if (slot < 0) {
            return;
        }
        if (previousSlot < 0) {
            previousSlot = player.getInventory().getSelectedSlot();
        }
        player.getInventory().setSelectedSlot(slot);
        ItemStack stack = player.getInventory().getStack(slot);
        boolean placed;
        if (mode.is("Bucket")) {
            placed = InteractionManager.getInstance().useItemOnBlock(placement, stack, slot);
        } else {
            placed = InteractionManager.getInstance().placeBlock(placement, slot);
        }
        if (placed) {
            placedPos = placement;
            placeTimer.reset();
            firstAction = false;
        }
    }

    private double heightAboveGround(PlayerEntity player, World world) {
        int x = (int) Math.floor(player.getPos().x);
        int z = (int) Math.floor(player.getPos().z);
        int startY = (int) Math.floor(player.getPos().y) - 1;
        for (int offset = 0; offset <= MAX_GROUND_SCAN; offset++) {
            BlockPos pos = new BlockPos(x, startY - offset, z);
            BlockState state = world.getBlockState(pos);
            if (state.isSolid() || state.isLiquid()) {
                return player.getPos().y - (pos.y() + 1.0);
            }
        }
        return -1.0;
    }

    private BlockPos findPlacement(PlayerEntity player) {
        Vec3d pos = player.getPos();
        int x = (int) Math.floor(pos.x);
        int z = (int) Math.floor(pos.z);
        int y = (int) Math.floor(pos.y) - 1;
        if (!anchorPlayer.get()) {
            Vec3d velocity = player.getVelocity();
            int leadX = (int) Math.floor(pos.x + velocity.x * 2.0);
            int leadZ = (int) Math.floor(pos.z + velocity.z * 2.0);
            x = leadX;
            z = leadZ;
        }
        return new BlockPos(x, y, z);
    }

    private int findModeItem(PlayerEntity player) {
        String item = switch (mode.get()) {
            case "Slime" -> "slime_block";
            case "Honey" -> "honey_block";
            case "Cobweb" -> "cobweb";
            case "HayBale" -> "hay_block";
            case "Cherry" -> "cherry_leaves";
            default -> "water_bucket";
        };
        return player.getInventory().findHotbarSlot(item);
    }

    private void tryPickUp(PlayerEntity player, World world) {
        if (placedPos == null || !player.isOnGround()) {
            return;
        }
        BlockState state = world.getBlockState(placedPos);
        if (state.isAir()) {
            placedPos = null;
            return;
        }
        if (state.isOf(Blocks.WATER) && mode.is("Bucket")) {
            int bucket = player.getInventory().findHotbarSlot("bucket");
            if (bucket >= 0) {
                InteractionManager.getInstance().useItemOnBlock(placedPos,
                        player.getInventory().getStack(bucket), bucket);
            }
        } else {
            InteractionManager.getInstance().breakBlock(placedPos);
        }
        placedPos = null;
        if (previousSlot >= 0) {
            player.getInventory().setSelectedSlot(previousSlot);
            previousSlot = -1;
        }
    }

    private void restoreSlot() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && previousSlot >= 0) {
            player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
    }
}
