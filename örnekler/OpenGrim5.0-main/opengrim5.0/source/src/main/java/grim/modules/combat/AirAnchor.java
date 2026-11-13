 














package grim.modules.combat;

import grim.game.BlockPos;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.SliderSetting;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class AirAnchor extends Module {
    
    private final SliderSetting chance = new SliderSetting("Chance", 100.0, 1.0, 100.0, 1.0);
    private final BoolSetting doubleAnchor = new BoolSetting("Double Anchor", false);

    private final Timer placeTimer = new Timer();
    private int previousSlot = -1;

    public AirAnchor() {
        super("Air Anchor", "Allows placing anchors without block support", Category.COMBAT);
        registerSettings(chance, doubleAnchor);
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
        if (!isEnabled() || !placeTimer.hasElapsed(120)) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        if (player == null || client.getWorld() == null) {
            return;
        }
        if (chance.get() < 100.0 && ThreadLocalRandom.current().nextDouble(100.0) >= chance.get()) {
            return;
        }
        int slot = findItem(player, "respawn_anchor");
        if (slot < 0) {
            return;
        }
        BlockPos placement = findPlacement(player);
        if (placement == null) {
            return;
        }
        ItemStack anchor = player.getInventory().getStack(slot);
        previousSlot = player.getInventory().getSelectedSlot();
        player.getInventory().setSelectedSlot(slot);
        InteractionManager.getInstance().placeBlock(placement, slot);
        placeTimer.reset();
        if (doubleAnchor.get() && anchor.getCount() > 1) {
            BlockPos second = placement.up();
            if (client.getWorld().getBlockState(second).isAir()) {
                InteractionManager.getInstance().placeBlock(second, slot);
            }
        }
        restoreSlot();
    }

    private BlockPos findPlacement(PlayerEntity player) {
        MinecraftClient client = MinecraftClient.getInstance();
        BlockPos targetBased = targetPlacement(player);
        if (targetBased != null) {
            return targetBased;
        }
        Vec3d look = RotationUtil.lookVector(player.getYaw(), player.getPitch());
        for (double distance = 1.5; distance <= 4.5; distance += 0.5) {
            Vec3d point = player.getEyePos().add(look.multiply(distance));
            BlockPos pos = floor(point);
            if (!client.getWorld().getBlockState(pos).isAir()) {
                continue;
            }
            if (!client.getWorld().getBlockState(pos.up()).isAir()) {
                continue;
            }
            if (distanceTo(player, pos) > 5.5) {
                continue;
            }
            return pos;
        }
        return null;
    }

    private BlockPos targetPlacement(PlayerEntity player) {
        if (!(TargetManager.current() instanceof PlayerEntity target) || !target.isAlive()) {
            return null;
        }
        if (player.getPos().squaredDistanceTo(target.getPos()) > 64.0) {
            return null;
        }
        BlockPos base = new BlockPos((int) Math.floor(target.getPos().x),
                (int) Math.floor(target.getPos().y), (int) Math.floor(target.getPos().z));
        for (int dy = 0; dy <= 2; dy++) {
            BlockPos pos = base.up().add(0, dy, 0);
            if (!MinecraftClient.getInstance().getWorld().getBlockState(pos).isAir()) {
                continue;
            }
            if (!MinecraftClient.getInstance().getWorld().getBlockState(pos.up()).isAir()) {
                continue;
            }
            return pos;
        }
        return null;
    }

    private int findItem(PlayerEntity player, String path) {
        List<ItemStack> main = player.getInventory().getMain();
        for (int i = 0; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (!stack.isEmpty() && stack.is(path)) {
                return i;
            }
        }
        return -1;
    }

    private static double distanceTo(PlayerEntity player, BlockPos pos) {
        return Math.sqrt(player.getPos().squaredDistanceTo(pos.center()));
    }

    private static BlockPos floor(Vec3d point) {
        return new BlockPos((int) Math.floor(point.x), (int) Math.floor(point.y), (int) Math.floor(point.z));
    }

    private void restoreSlot() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && previousSlot >= 0) {
            player.getInventory().setSelectedSlot(previousSlot);
            previousSlot = -1;
        }
    }
}
