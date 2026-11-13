 














package grim.modules.combat;

import grim.game.BlockPos;
import grim.game.Blocks;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.SliderSetting;
import grim.util.MathUtil;
import grim.util.Timer;

import java.util.concurrent.ThreadLocalRandom;

public final class AutoJumpReset extends Module {
    
    private final BoolSetting onlyWhileLookingAtTarget = new BoolSetting("Only While Looking At Target", false);
    private final BoolSetting onlyFromPlayers = new BoolSetting("Only From Players", true);
    private final BoolSetting cancelInFire = new BoolSetting("Cancel In Fire", false);
    private final SliderSetting chance = new SliderSetting("Chance", 100.0, 1.0, 100.0, 1.0);

    private static final double ATTACKER_RANGE = 6.0;
    private static final double JUMP_IMPULSE = 0.42;
    private static final double KNOCKBACK_REDUCTION = 0.35;

    private final Timer jumpTimer = new Timer();
    private int previousHurtTime;
    private boolean firstAction = true;

    public AutoJumpReset() {
        super("Auto Jump Reset", "Reduces knockback by jumping when hit", Category.COMBAT);
        registerSettings(onlyWhileLookingAtTarget, onlyFromPlayers, cancelInFire, chance);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        previousHurtTime = 0;
        firstAction = true;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        previousHurtTime = 0;
        firstAction = true;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        previousHurtTime = 0;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            previousHurtTime = 0;
            return;
        }
        int hurtTime = player.getHurtTime();
        boolean justHit = hurtTime > 0 && previousHurtTime <= 0;
        previousHurtTime = hurtTime;
        if (!justHit || (!jumpTimer.hasElapsed(100) && !firstAction)) {
            return;
        }
        if (cancelInFire.get() && isInFire(player)) {
            return;
        }
        PlayerEntity attacker = findAttacker(player);
        if (onlyFromPlayers.get() && attacker == null) {
            return;
        }
        if (onlyWhileLookingAtTarget.get() && (!isLookingAt(player, attacker))) {
            return;
        }
        if (ThreadLocalRandom.current().nextDouble(100.0) >= chance.get()) {
            return;
        }
        jump(player);
        jumpTimer.reset();
        firstAction = false;
    }

    private void jump(PlayerEntity player) {
        Vec3d velocity = player.getVelocity();
        double horizontalScale = 1.0 - KNOCKBACK_REDUCTION;
        double vertical = player.isOnGround() ? JUMP_IMPULSE : velocity.y;
        player.setVelocity(new Vec3d(velocity.x * horizontalScale, vertical, velocity.z * horizontalScale));
        player.setOnGround(false);
    }

    private PlayerEntity findAttacker(PlayerEntity self) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return null;
        }
        if (TargetManager.current() instanceof PlayerEntity target && !target.equals(self)
                && target.distanceTo(self) <= ATTACKER_RANGE) {
            return target;
        }
        PlayerEntity closest = null;
        double best = ATTACKER_RANGE * ATTACKER_RANGE;
        for (PlayerEntity candidate : world.getPlayers()) {
            if (candidate.equals(self) || !candidate.isAlive()) {
                continue;
            }
            double distance = candidate.getPos().squaredDistanceTo(self.getPos());
            if (distance <= best) {
                best = distance;
                closest = candidate;
            }
        }
        return closest;
    }

    private boolean isLookingAt(PlayerEntity self, PlayerEntity target) {
        if (target == null) {
            return false;
        }
        float yaw = grim.util.RotationUtil.yawTo(self.getEyePos(), target.getEyePos());
        double delta = Math.abs(MathUtil.wrapDegrees(yaw - self.getYaw()));
        return delta <= Math.max(10.0, MinecraftClient.getInstance().getOptions().getFov() / 2.0);
    }

    private boolean isInFire(PlayerEntity player) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return false;
        }
        BlockPos feet = player.getBlockPos();
        return world.getBlockState(feet).isOf(Blocks.FIRE)
                || world.getBlockState(feet).isOf(Blocks.SOUL_FIRE)
                || world.getBlockState(feet.up()).isOf(Blocks.FIRE)
                || player.isInLava();
    }
}
