package me.itsmahir.traceware.client.modules.impl.movement;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerMoveEvent;
import me.itsmahir.traceware.api.managers.BoostManager;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;

import java.util.Objects;

@RegisterModule(name = "LongJump", description = "Jumps but long and fast", category = Module.Category.MOVEMENT)
public class LongJumpModule extends Module {

    public static LongJumpModule INSTANCE;

    public enum Mode {
        BOOST,
        STRICT,
        STRICT_HIGH
    }

    public ModeSetting mode = new ModeSetting("Mode", "The longjump mode.", "Boost", new String[]{"Boost", "Strict", "StrictHigh"});
    public NumberSetting boost = new NumberSetting("Boost", "Speed boost multiplier.", 0.4, 1.0, 10.0);
    public BooleanSetting autoDisable = new BooleanSetting("AutoDisable", "Disables on server position correction.", true);
    public BooleanSetting onGround = new BooleanSetting("OnGround", "Only works after touching ground.", true);

    private boolean hasBeenGrounded;
    private boolean hasBoosted;
    private int stage;
    private double moveSpeed;
    private double lastDist;

    public LongJumpModule() {
        INSTANCE = this;
        hasBeenGrounded = false;
        hasBoosted = false;
        stage = 0;
        moveSpeed = 0.0;
        lastDist = 0.0;
    }

    @Override
    public void onEnable() {
        if (mc.player == null) return;

        hasBeenGrounded = false;
        hasBoosted = false;
        stage = 0;
        moveSpeed = 0.0;
        lastDist = 0.0;
    }

    @Override
    public void onDisable() {
        // Reset
    }

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (!hasBeenGrounded) {
            hasBeenGrounded = mc.player.isOnGround();
        }

        if (hasBeenGrounded || !onGround.getValue()) {
            lastDist = Math.sqrt(
                (mc.player.getX() - mc.player.prevX) * (mc.player.getX() - mc.player.prevX) + 
                (mc.player.getZ() - mc.player.prevZ) * (mc.player.getZ() - mc.player.prevZ)
            );
            
            if (canSprint()) {
                mc.player.setSprinting(true);
            }
        }
    }

    @SubscribeEvent
    public void onMove(PlayerMoveEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (!(hasBeenGrounded || !onGround.getValue())) return;

        // Check mode and boost manager for strict modes
        if ((mode.getValue().equalsIgnoreCase("Strict") || mode.getValue().equalsIgnoreCase("StrictHigh"))
            && (BoostManager.INSTANCE == null || !BoostManager.INSTANCE.canDoLongjump())) {
            return;
        }

        if (mc.player.isSneaking() || mc.player.isTouchingWater() || mc.player.isInLava()) {
            return;
        }

        switch (stage) {
            case 0:
                stage++;
                lastDist = 0.0;
                break;

            case 1:
            default:
                // Check for collisions or vertical collision
                if ((mc.world.getBlockCollisions(mc.player, mc.player.getBoundingBox().offset(0.0, mc.player.getVelocity().y, 0.0)).iterator().hasNext()
                    || mc.player.verticalCollision) && stage > 0) {
                    stage = (mc.player.forwardSpeed == 0.0f && mc.player.sidewaysSpeed == 0.0f) ? 0 : 1;
                }

                moveSpeed = lastDist - lastDist / 159.0;
                break;

            case 2:
                double jumpHeight = 0.40123128;
                if ((mc.player.forwardSpeed != 0.0f || mc.player.sidewaysSpeed != 0.0f) && mc.player.isOnGround()) {
                    if (mc.player.hasStatusEffect(StatusEffects.JUMP_BOOST)) {
                        jumpHeight += (float)(Objects.requireNonNull(mc.player.getStatusEffect(StatusEffects.JUMP_BOOST)).getAmplifier() + 1) * 0.1f;
                    }

                    event.setY(jumpHeight);
                    moveSpeed *= 2.149;
                }
                break;

            case 3:
                moveSpeed = lastDist - 0.76 * (lastDist - getBaseMoveSpeed());
                break;
        }

        moveSpeed = Math.max(moveSpeed, getBaseMoveSpeed());

        double forward = mc.player.input.movementForward;
        double strafe = mc.player.input.movementSideways;
        double yaw = mc.player.getYaw();

        if (forward == 0.0 && strafe == 0.0) {
            event.setX(0.0);
            event.setZ(0.0);
        } else {
            if (forward != 0.0 && strafe != 0.0) {
                forward *= Math.sin(Math.PI / 4.0);
                strafe *= Math.cos(Math.PI / 4.0);
            }

            event.setX((forward * moveSpeed * -Math.sin(Math.toRadians(yaw)) + strafe * moveSpeed * Math.cos(Math.toRadians(yaw))) * 0.99);
            event.setZ((forward * moveSpeed * Math.cos(Math.toRadians(yaw)) - strafe * moveSpeed * -Math.sin(Math.toRadians(yaw))) * 0.99);
        }

        stage++;
    }

    @SubscribeEvent
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacket() instanceof PlayerPositionLookS2CPacket && autoDisable.getValue()) {
            setToggled(false);
        }
    }

    private double getBaseMoveSpeed() {
        double baseSpeed = 0.272;
        
        if (mc.player.hasStatusEffect(StatusEffects.SPEED)) {
            int amplifier = Objects.requireNonNull(mc.player.getStatusEffect(StatusEffects.SPEED)).getAmplifier();
            baseSpeed *= 1.0 + 0.2 * (amplifier + 1);
        }

        return baseSpeed * boost.getValue().doubleValue();
    }

    private boolean canSprint() {
        return (mc.player.input.movementSideways != 0.0f || mc.player.input.movementForward != 0.0f)
            && !mc.player.isSneaking()
            && !mc.player.isTouchingWater()
            && !mc.player.isInLava()
            && !mc.player.hasVehicle()
            && mc.player.getHungerManager().getFoodLevel() > 6;
    }

    @Override
    public String getMetaData() {
        return mode.getValue();
    }
}
