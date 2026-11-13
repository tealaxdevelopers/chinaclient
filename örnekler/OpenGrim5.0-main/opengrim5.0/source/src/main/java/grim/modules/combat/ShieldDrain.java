 













package grim.modules.combat;

import grim.game.BlockHit;
import grim.game.FriendManager;
import grim.game.InteractionManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.ModeSetting;
import grim.settings.SliderSetting;
import grim.util.RotationUtil;
import grim.util.Timer;

public final class ShieldDrain extends Module {
    
    private final SliderSetting minFallDistance = new SliderSetting("Min Fall Distance", 1.5, 0.0, 12.0, 0.1);
    private final ModeSetting clickMode = new ModeSetting("Click Mode", "Vanilla", "Vanilla", "Blatant");
    private final SliderSetting hitPerTick = new SliderSetting("Hit Per Tick", 10.0, 1.0, 50.0, 1.0);

    private static final double ATTACK_RANGE = 4.5;
    private static final int MAX_HITS_PER_TICK = 50;

    private final Timer actionTimer = new Timer();
    private PlayerEntity target;

    public ShieldDrain() {
        super("Shield Drain", "Rapidly attacks enemy shields to break them", Category.COMBAT);
        registerSettings(minFallDistance, clickMode, hitPerTick);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        target = null;
        actionTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        target = null;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        target = null;
    }

    @Override
    public void onEntityDeath(grim.game.LivingEntity entity) {
        if (entity == target) {
            target = null;
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        World world = client.getWorld();
        if (self == null || world == null) {
            return;
        }
        if (client.getCurrentScreen() != null) {
            return;
        }
        if (target == null || !isValidTarget(self, target)) {
            target = findTarget(self, world);
        }
        if (target == null) {
            return;
        }
        if (!target.isBlocking() && !target.isShielded()) {
            target = null;
            return;
        }
        boolean blatant = clickMode.is("Blatant");
        if (!blatant && self.getFallDistance() < minFallDistance.get()) {
            return;
        }
        if (!blatant && self.getAttackCooldown() < 0.9) {
            return;
        }
        if (!actionTimer.hasElapsed(50)) {
            return;
        }
        actionTimer.reset();
        rotateTo(self, target);
        int hits = blatant ? Math.max(1, Math.min(MAX_HITS_PER_TICK, hitPerTick.getInt())) : 1;
        for (int i = 0; i < hits; i++) {
            if (!target.isAlive() || !isWithinReach(self, target)) {
                break;
            }
            InteractionManager.getInstance().swingHand(true);
            if (!InteractionManager.getInstance().attack(target)) {
                break;
            }
            if (!blatant) {
                break;
            }
        }
        if (!target.isAlive()) {
            target = null;
        }
    }

    private PlayerEntity findTarget(PlayerEntity self, World world) {
        PlayerEntity best = null;
        double bestDistance = ATTACK_RANGE * ATTACK_RANGE;
        for (PlayerEntity candidate : world.getPlayersInRange(self.getEyePos(), ATTACK_RANGE)) {
            if (!isValidTarget(self, candidate)) {
                continue;
            }
            if (!candidate.isBlocking() && !candidate.isShielded()) {
                continue;
            }
            if (!hasLineOfSight(self, candidate)) {
                continue;
            }
            double distance = candidate.getPos().squaredDistanceTo(self.getPos());
            if (distance <= bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private boolean isValidTarget(PlayerEntity self, PlayerEntity candidate) {
        if (candidate == self || !candidate.isAlive() || candidate.isBot()) {
            return false;
        }
        if (FriendManager.isFriend(candidate) || TeamManager.isTeammate(candidate)) {
            return false;
        }
        return isWithinReach(self, candidate);
    }

    private boolean isWithinReach(PlayerEntity self, PlayerEntity candidate) {
        return candidate.getPos().distanceTo(self.getEyePos()) <= ATTACK_RANGE;
    }

    private void rotateTo(PlayerEntity self, PlayerEntity target) {
        Vec3d aim = target.getPos().add(0.0, target.getHeight() * 0.5, 0.0);
        MinecraftClient.getInstance().setRotation(
                RotationUtil.yawTo(self.getEyePos(), aim),
                RotationUtil.pitchTo(self.getEyePos(), aim));
    }

    private boolean hasLineOfSight(PlayerEntity self, PlayerEntity target) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return true;
        }
        BlockHit hit = world.raycast(self.getEyePos(), target.getEyePos(), 0.2);
        return hit == null || hit.isEmpty();
    }
}
