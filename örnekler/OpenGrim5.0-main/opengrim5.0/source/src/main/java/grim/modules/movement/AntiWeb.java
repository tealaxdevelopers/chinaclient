 














package grim.modules.movement;

import grim.game.BlockPos;
import grim.game.Blocks;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.ModeSetting;
import grim.settings.SliderSetting;
import grim.util.RotationUtil;

public final class AntiWeb extends Module {
    
    private final ModeSetting mode = new ModeSetting("Mode", "Flight", "Vanilla", "Flight", "Solid");
    private final SliderSetting verticalSpeed = new SliderSetting("Vertical Speed", 0.64, 0.1, 2.0, 0.01);
    private final SliderSetting horizontalSpeed = new SliderSetting("Horizontal Speed", 0.64, 0.1, 2.0, 0.01);

    public AntiWeb() {
        super("Anti Web", "Allows faster movement through webs", Category.MOVEMENT);
        registerSettings(mode, verticalSpeed, horizontalSpeed);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        World world = MinecraftClient.getInstance().getWorld();
        if (player == null || world == null || !isInsideWeb(player, world)) {
            return;
        }
        Vec3d velocity = player.getVelocity();
        double horizontal = horizontalSpeed.get();
        double vertical = verticalSpeed.get();
        double motionX = scale(velocity.x, horizontal);
        double motionZ = scale(velocity.z, horizontal);
        if (mode.is("Flight") && velocity.horizontalLength() < 0.01) {
            
            Vec3d look = RotationUtil.lookVector(player.getYaw(), 0.0f);
            motionX = look.x * horizontal * 0.1;
            motionZ = look.z * horizontal * 0.1;
        }
        Vec3d result;
        if (mode.is("Solid")) {
            result = new Vec3d(motionX, 0.0, motionZ);
        } else if (mode.is("Vanilla")) {
            result = new Vec3d(motionX, scale(velocity.y, vertical), motionZ);
        } else {
            
            result = new Vec3d(motionX, vertical, motionZ);
        }
        player.setVelocity(result);
        player.setFallDistance(0.0);
    }

    private boolean isInsideWeb(PlayerEntity player, World world) {
        int baseX = (int) Math.floor(player.getPos().x);
        int baseY = (int) Math.floor(player.getPos().y);
        int baseZ = (int) Math.floor(player.getPos().z);
        for (int x = -1; x <= 1; x++) {
            for (int y = 0; y <= 2; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (isWeb(world, new BlockPos(baseX + x, baseY + y, baseZ + z))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean isWeb(World world, BlockPos pos) {
        return world.getBlockState(pos).isOf(Blocks.COBWEB);
    }

    private double scale(double value, double factor) {
        double scaled = value * factor;
        return Math.copySign(Math.min(Math.abs(scaled), 2.0), scaled);
    }
}
