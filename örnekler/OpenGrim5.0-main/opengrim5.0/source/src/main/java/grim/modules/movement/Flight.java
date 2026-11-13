 















package grim.modules.movement;

import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.ModeSetting;
import grim.settings.SliderSetting;
import grim.util.MathUtil;
import grim.util.RotationUtil;

public final class Flight extends Module {
    
    private final BoolSetting antiKick = new BoolSetting("Anti Kick", false);
    private final ModeSetting antiKickMode = new ModeSetting("Anti Kick Mode", "Normal", "Normal", "Packet", "None");
    private final SliderSetting offTime = new SliderSetting("Off Time", 1.0, 1.0, 20.0, 1.0);
    private final SliderSetting delay = new SliderSetting("Delay", 20.0, 1.0, 200.0, 1.0);
    private final ModeSetting mode = new ModeSetting("Mode", "Abilities", "Abilities", "Velocity");
    private final SliderSetting speed = new SliderSetting("Speed", 0.05, 0.01, 3.0, 0.01);
    private final BoolSetting verticalSpeedMatch = new BoolSetting("Vertical Speed Match", false);

    private int tickCounter;

    public Flight() {
        super("Flight", "Allows the player to fly", Category.MOVEMENT);
        registerSettings(antiKick, antiKickMode, offTime, delay, mode, speed, verticalSpeedMatch);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        tickCounter = 0;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        Vec3d velocity = player.getVelocity();
        double configured = speed.get();
        double horizontal = configured;
        double directionX;
        double directionZ;
        double horizontalLength = velocity.horizontalLength();
        if (horizontalLength > 0.01) {
            directionX = velocity.x / horizontalLength;
            directionZ = velocity.z / horizontalLength;
        } else {
            Vec3d look = RotationUtil.lookVector(player.getYaw(), 0.0f);
            directionX = look.x;
            directionZ = look.z;
        }
        double vertical = resolveVertical(player, velocity, configured);
        if (antiKick.get() && !antiKickMode.is("None")) {
            tickCounter++;
            int delayTicks = Math.max(1, delay.getInt());
            int offTicks = Math.max(1, offTime.getInt());
            int phase = tickCounter % (delayTicks + offTicks);
            if (phase < offTicks) {
                vertical = antiKickMode.is("Packet") ? -0.04 : -0.03;
                horizontal *= 0.65;
            }
        }
        player.setOnGround(false);
        player.setFallDistance(0.0);
        player.setVelocity(new Vec3d(directionX * horizontal, vertical, directionZ * horizontal));
    }

    private double resolveVertical(PlayerEntity player, Vec3d velocity, double configured) {
        if (verticalSpeedMatch.get()) {
            if (Math.abs(velocity.y) < 0.01) {
                return 0.0;
            }
            return Math.copySign(configured, velocity.y);
        }
        if (mode.is("Abilities")) {
            float pitch = player.getPitch();
            if (pitch < -25.0f) {
                return MathUtil.clamp(configured * 0.8, 0.0, 0.6);
            }
            if (pitch > 25.0f) {
                return -MathUtil.clamp(configured * 0.8, 0.0, 0.6);
            }
            return 0.0;
        }
        return MathUtil.clamp(velocity.y * 0.75, -configured, configured);
    }
}
