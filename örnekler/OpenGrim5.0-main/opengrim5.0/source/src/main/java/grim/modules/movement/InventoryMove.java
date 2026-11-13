 













package grim.modules.movement;

import grim.game.BlockPos;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.ModeSetting;

public final class InventoryMove extends Module {
    
    private final ModeSetting behavior = new ModeSetting("Behavior", "Normal", "Normal", "Safe", "Stop On Action");

    private Vec3d lastMotion = new Vec3d(0.0, 0.0, 0.0);

    public InventoryMove() {
        super("Inventory Move", "Allows movement while screens are open", Category.MOVEMENT);
        registerSettings(behavior);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        lastMotion = new Vec3d(0.0, 0.0, 0.0);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        lastMotion = new Vec3d(0.0, 0.0, 0.0);
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        lastMotion = new Vec3d(0.0, 0.0, 0.0);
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
        if (MinecraftClient.getInstance().getCurrentScreen() == null) {
            lastMotion = new Vec3d(velocity.x, 0.0, velocity.z);
            return;
        }
        if (behavior.is("Stop On Action") || (behavior.is("Safe") && !isSafe(player, world))) {
            stopHorizontal(player, velocity);
            return;
        }
        if (lastMotion.horizontalLength() < 0.002) {
            return;
        }
        player.setVelocity(new Vec3d(lastMotion.x, velocity.y, lastMotion.z));
    }

    private void stopHorizontal(PlayerEntity player, Vec3d velocity) {
        lastMotion = new Vec3d(0.0, 0.0, 0.0);
        player.setVelocity(new Vec3d(0.0, velocity.y, 0.0));
    }

    private boolean isSafe(PlayerEntity player, World world) {
        if (!player.isOnGround() || player.isInWater() || player.isInLava()) {
            return false;
        }
        if (player.getHurtTime() > 0 || player.getHealth() < player.getMaxHealth()) {
            return false;
        }
        int x = (int) Math.floor(player.getPos().x);
        int y = (int) Math.floor(player.getPos().y) - 1;
        int z = (int) Math.floor(player.getPos().z);
        return world.getBlockState(new BlockPos(x, y, z)).isSolid();
    }
}
