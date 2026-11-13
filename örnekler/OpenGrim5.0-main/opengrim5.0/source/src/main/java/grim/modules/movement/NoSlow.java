 















package grim.modules.movement;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.Blocks;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.ModeSetting;
import grim.settings.MultiKeybindSetting;

public final class NoSlow extends Module {
    
    private final MultiKeybindSetting movementOptions = new MultiKeybindSetting("Movement Options", "Sneak", "Crawl");
    private final MultiKeybindSetting blockOptions = new MultiKeybindSetting("Block Options", "Honey", "Ice", "Slime", "Soul Sand", "Berry Bush");
    private final ModeSetting mode = new ModeSetting("Mode", "Grim V3", "Grim", "Matrix", "Matrix 2", "Matrix 3", "NCP", "Grim V3");
    private final MultiKeybindSetting itemOptions = new MultiKeybindSetting("Item Options", "Food", "Shield", "Chargeables");
    private final BoolSetting mainHand = new BoolSetting("Main Hand", true);

    private static final double ITEM_FACTOR = 0.25;
    private static final double SNEAK_FACTOR = 0.30;
    private static final double CRAWL_FACTOR = 0.35;

    public NoSlow() {
        super("No Slow", "Reduces slowdown while using items", Category.MOVEMENT);
        registerSettings(movementOptions, blockOptions, mode, itemOptions, mainHand);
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
        Vec3d velocity = player.getVelocity();
        double horizontal = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
        if (horizontal < 0.015) {
            return;
        }

        double factor = Math.max(itemFactor(player), movementFactor(player));
        factor = Math.max(factor, blockFactor(world, player));
        if (factor <= 0.0) {
            return;
        }

        double scale = 1.0 + factor * modeScale();
        double cap = 1.0 + 0.95 * modeScale();
        scale = Math.min(scale, cap);
        player.setVelocity(new Vec3d(velocity.x * scale, velocity.y, velocity.z * scale));
    }

    private double itemFactor(PlayerEntity player) {
        if (!player.isUsingItem()) {
            return 0.0;
        }
        ItemStack main = player.getMainHandStack();
        ItemStack off = player.getOffHandStack();
        if (mainHand.get() && matchesItemOption(main)) {
            return ITEM_FACTOR;
        }
        if (matchesItemOption(off) && (!mainHand.get() || off.isShield())) {
            return ITEM_FACTOR;
        }
        return 0.0;
    }

    private boolean matchesItemOption(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (itemOptions.isEnabled("Food") && stack.isFood()) {
            return true;
        }
        if (itemOptions.isEnabled("Shield") && stack.isShield()) {
            return true;
        }
        return itemOptions.isEnabled("Chargeables")
                && (stack.isBow() || stack.isCrossbow() || stack.isTrident()
                || stack.is("wind_charge") || stack.is("firework_rocket"));
    }

    private double movementFactor(PlayerEntity player) {
        double factor = 0.0;
        if (movementOptions.isEnabled("Sneak") && player.isSneaking()) {
            factor = Math.max(factor, SNEAK_FACTOR);
        }
        if (movementOptions.isEnabled("Crawl") && isCrawling(player)) {
            factor = Math.max(factor, CRAWL_FACTOR);
        }
        return factor;
    }

    private boolean isCrawling(PlayerEntity player) {
        double height = player.getHeight();
        return player.isSneaking() && height > 0.2 && height < 1.0;
    }

    private double blockFactor(World world, PlayerEntity player) {
        int px = (int) Math.floor(player.getPos().x);
        int py = (int) Math.floor(player.getPos().y);
        int pz = (int) Math.floor(player.getPos().z);
        double factor = 0.0;
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = -1; y <= 0; y++) {
                    BlockPos pos = new BlockPos(px + x, py + y, pz + z);
                    factor = Math.max(factor, blockFactor(world.getBlockState(pos)));
                }
            }
        }
        return factor;
    }

    private double blockFactor(BlockState state) {
        if (state == null || state.isAir()) {
            return 0.0;
        }
        if (state.isOf(Blocks.HONEY_BLOCK) && blockOptions.isEnabled("Honey")) {
            return 0.60;
        }
        if ((state.isOf(Blocks.ICE) || state.isOf(Blocks.PACKED_ICE) || state.isOf(Blocks.BLUE_ICE))
                && blockOptions.isEnabled("Ice")) {
            return 0.45;
        }
        if (state.isOf(Blocks.SLIME_BLOCK) && blockOptions.isEnabled("Slime")) {
            return 0.50;
        }
        if (state.isOf(Blocks.SOUL_SAND) && blockOptions.isEnabled("Soul Sand")) {
            return 0.50;
        }
        if (blockOptions.isEnabled("Berry Bush") && state.getBlock().getPath().contains("berry")) {
            return 0.35;
        }
        return 0.0;
    }

    private double modeScale() {
        return switch (mode.get()) {
            case "Grim" -> 0.80;
            case "Matrix" -> 0.65;
            case "Matrix 2" -> 0.60;
            case "Matrix 3" -> 0.55;
            case "NCP" -> 0.50;
            default -> 0.85;
        };
    }
}
