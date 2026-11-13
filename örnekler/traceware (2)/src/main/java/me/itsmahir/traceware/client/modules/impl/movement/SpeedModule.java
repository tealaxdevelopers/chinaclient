package me.itsmahir.traceware.client.modules.impl.movement;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerMoveEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.managers.BoostManager;
import me.itsmahir.traceware.api.mixins.accessors.misc.Vec3dAccessor;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.client.modules.impl.miscellaneous.FakePlayerModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.minecraft.MovementUtils;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector2d;

@RegisterModule(name = "Speed", description = "Makes it so that you move faster than normal.", category = Module.Category.MOVEMENT)
public class SpeedModule extends Module {

    public ModeSetting mode = new ModeSetting("Mode", "The method that will be used to increase your speed.", "Strafe", new String[]{"Vanilla", "Strafe", "Grim"});
    public BooleanSetting fast = new BooleanSetting("Fast", "Uses a higher base speed.", new ModeSetting.Visibility(mode, "Strafe"), false);
    public BooleanSetting strict = new BooleanSetting("Strict", "Restricts the speed limit.", new ModeSetting.Visibility(mode, "Strafe"), false);
    public NumberSetting vanillaSpeed = new NumberSetting("VanillaSpeed", "Speed", "The speed that will be applied to your movement.", new ModeSetting.Visibility(mode, "Vanilla"), 10.0, 0.0, 20.0);
    public BooleanSetting vanillaOnGround = new BooleanSetting("VanillaOnGround", "OnGround", "Only applies the speed when you are on ground.", new ModeSetting.Visibility(mode, "Vanilla"), false);
    public BooleanSetting useTimer = new BooleanSetting("UseTimer", "Adds a timer multiplier when strafing.", new ModeSetting.Visibility(mode, "Strafe"), false);
    public BooleanSetting timerBypass = new BooleanSetting("Bypass", "Allows you to use timer on certain servers.", new BooleanSetting.Visibility(useTimer, true), true);
    public NumberSetting bypassThreshold = new NumberSetting("Threshold", "The threshold value for the timer bypass.", new BooleanSetting.Visibility(timerBypass, true), 25, 15, 30);
    public NumberSetting timerMultiplier = new NumberSetting("TimerMultiplier", "Multiplier", "The timer multiplier that will be applied to the timer.", new BooleanSetting.Visibility(useTimer, true), 1.08f, 1.0f, 1.2f);
    public BooleanSetting speedInWater = new BooleanSetting("SpeedInWater", "Increases your speed while in water.", new ModeSetting.Visibility(mode, "Strafe"), false);
    public BooleanSetting boost = new BooleanSetting("Boost", "Uses explosion knockback to boost your speed.", new ModeSetting.Visibility(mode, "Strafe"), false);
    public NumberSetting boostMultiplier = new NumberSetting("BoostMultiplier", "Multiplier", "Scales the explosion knockback boost.", new BooleanSetting.Visibility(boost, true), 1.0, 0.01, 5.0);
    public NumberSetting boostCap = new NumberSetting("BoostCap", "Cap", "Maximum boost value that can be applied.", new BooleanSetting.Visibility(boost, true), 5.0, 0.0, 10.0);

    public BooleanSetting autoJump = new BooleanSetting("AutoJump", "Automatically jumps for you when on ground.", new ModeSetting.Visibility(mode, "Grim"), false);

    private double distance, speed, forward;
    private int stage, ticks;
    private boolean pressed = false;

    @Override
    public void onEnable() {
        stage = 1;
        ticks = 0;
    }

    @Override
    public void onDisable() {
        TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
        if(pressed) mc.options.jumpKey.setPressed(false);
    }

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (mode.getValue().equalsIgnoreCase("Strafe")) {
            distance = Math.sqrt(MathHelper.square(mc.player.getX() - mc.player.prevX) + MathHelper.square(mc.player.getZ() - mc.player.prevZ));
            boolean flag = MovementUtils.isMoving() && !mc.player.isSneaking() && !mc.player.isInFluid() && mc.player.fallDistance < 5.0f;

            SurgeModule tickShift = TraceWare.MODULE_MANAGER.getModule(SurgeModule.class);
            boolean tickShiftActive = tickShift.isToggled() && tickShift.air.getValue() && tickShift.getTicks() > 0 && !mc.options.jumpKey.isPressed();

            if (!tickShiftActive) {
                TraceWare.WORLD_MANAGER.setTimerMultiplier(useTimer.getValue() && flag && (ticks > bypassThreshold.getValue().intValue() || !timerBypass.getValue()) ? timerMultiplier.getValue().floatValue() : 1.0f);
            }
        }

        if (mode.getValue().equalsIgnoreCase("Grim")) {
            if(autoJump.getValue() && MovementUtils.isMoving() && mc.player.isOnGround() && !pressed) {
                mc.options.jumpKey.setPressed(true);
                pressed = true;
            }

            if(!mc.player.isOnGround() && pressed) {
                mc.options.jumpKey.setPressed(false);
                pressed = false;
            }

            int collisions = 0;
            for (Entity entity : mc.world.getEntities()) {
                if (entity != null && entity != mc.player && entity instanceof LivingEntity && !(TraceWare.MODULE_MANAGER.getModule(FakePlayerModule.class).isToggled() && TraceWare.MODULE_MANAGER.getModule(FakePlayerModule.class).getPlayer() == entity) && !(entity instanceof ArmorStandEntity) && MathHelper.sqrt((float) mc.player.squaredDistanceTo(entity)) <= 1.5) {
                    collisions++;
                }
            }

            if (collisions > 0) {
                Vector2d vector2d = MovementUtils.forward(0.08 * collisions);
                mc.player.setVelocity(mc.player.getVelocity().x + vector2d.x, mc.player.getVelocity().y, mc.player.getVelocity().z + vector2d.y);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerMove(PlayerMoveEvent event) {
        String currentMode = mode.getValue();
        if (!currentMode.equalsIgnoreCase("Strafe")) return;

        boolean useFastFalling = strict.getValue() && fast.getValue() && !mc.player.hasStatusEffect(StatusEffects.SPEED);

        if ((TraceWare.MODULE_MANAGER.getModule(HoleTPModule.class).isToggled() && TraceWare.MODULE_MANAGER.getModule(HoleTPModule.class).hole != null)) return;

        if (mc.player.fallDistance >= 5.0f || mc.player.isSneaking() || mc.player.isClimbing() || mc.world.getBlockState(mc.player.getBlockPos()).getBlock() == Blocks.COBWEB || mc.player.getAbilities().flying || (mc.player.isInFluid() && !speedInWater.getValue()))
            return;

        double baseSpeed = fast.getValue() ? 0.31 : MovementUtils.DEFAULT_SPEED;
        speed = MovementUtils.getPotionSpeed(baseSpeed) * (mc.player.input.movementForward <= 0 && forward > 0 ? 0.66 : 1);

        if (useFastFalling) {
            double yDecimal = Math.round((mc.player.getY() - (int) mc.player.getY()) * 1000.0) / 1000.0;
            if (yDecimal == 0.138) {
                Vec3d vel = mc.player.getVelocity();
                mc.player.setVelocity(vel.x, vel.y - 0.08, vel.z);
                event.setY(event.getY() - 0.09316090325960147D);
                mc.player.setPos(mc.player.getPos().x, mc.player.getPos().y - 0.09316090325960147D, mc.player.getPos().z);
            }
        }

        if (stage == 1 && MovementUtils.isMoving() && mc.player.verticalCollision) {
            if (useFastFalling)
                speed = 1.38 * MovementUtils.getPotionSpeed(MovementUtils.DEFAULT_SPEED) - 0.01;

            ((Vec3dAccessor) mc.player.getVelocity()).setY(MovementUtils.getPotionJump(0.3999999463558197));
            event.setMovement(new Vec3d(event.getMovement().getX(), mc.player.getVelocity().getY(), event.getMovement().getZ()));
            speed *= 2.149;

            if (boost.getValue())
                speed += getAppliedBoost();

            stage = 2;
        } else if (stage == 2) {
            speed = distance - (0.66 * (distance - MovementUtils.getPotionSpeed(MovementUtils.DEFAULT_SPEED)));

            if (boost.getValue())
                speed += getAppliedBoost();

            stage = 3;
        } else {
            if ((mc.world.getCollisions(mc.player, mc.player.getBoundingBox().offset(0.0, mc.player.getVelocity().y, 0.0)).iterator().hasNext() || mc.player.verticalCollision) && stage > 0) {
                stage = MovementUtils.isMoving() ? 1 : 0;
            } else if (stage == 0 && MovementUtils.isMoving() && mc.player.verticalCollision) {
                stage = 1;
            }

            speed = distance - distance / 159.0;
        }

        speed = Math.max(speed, MovementUtils.getPotionSpeed(MovementUtils.DEFAULT_SPEED));

        if (strict.getValue()) {
            double ncp = MovementUtils.getPotionSpeed(0.465);
            double bypass = MovementUtils.getPotionSpeed(0.44);
            speed = Math.min(speed, ticks > 25 ? ncp : bypass);
        } else {
            double ncp = MovementUtils.getPotionSpeed(mc.player.input.movementForward < 1 ? 0.465 : 0.576);
            double bypass = MovementUtils.getPotionSpeed(mc.player.input.movementForward < 1 ? 0.44 : 0.57);
            speed = Math.min(speed, ticks > 25 ? ncp : bypass);
        }

        if (ticks++ > 50) ticks = 0;

        Vector2d velocity = MovementUtils.forward(speed);
        event.setMovement(new Vec3d(velocity.x, event.getMovement().getY(), event.getMovement().getZ()));
        event.setMovement(new Vec3d(event.getMovement().getX(), event.getMovement().getY(), velocity.y));
        forward = mc.player.input.movementForward;

        event.setCancelled(true);
    }

    private double getAppliedBoost() {
        double raw = BoostManager.INSTANCE.getBoostSpeed(false);
        if (raw == 0) return 0;
        double scaled = raw * boostMultiplier.getValue().doubleValue();
        return Math.min(scaled, boostCap.getValue().doubleValue());
    }

    @Override
    public String getMetaData() {
        String modeName = mode.getValue();
        if (modeName.equals("Strafe")) {
            if (strict.getValue() && fast.getValue()) return "StrictFast";
            if (strict.getValue()) return "StrictStrafe";
            if (fast.getValue()) return "StrafeFast";
        }
        return modeName;
    }
}