 













package grim.modules.combat;

import grim.game.BlockPos;
import grim.game.Blocks;
import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.BoolSetting;
import grim.settings.MultiSelectIntSetting;
import grim.settings.RangeSetting;
import grim.util.Timer;

import java.util.Locale;

public final class TargetMargin extends Module {
    
    private final BoolSetting disableIfInCobweb = new BoolSetting("Disable If In Cobweb", false);
    private final BoolSetting disableIfHoldingCobweb = new BoolSetting("Disable If Holding Cobweb", false);
    private final BoolSetting ignoreFriends = new BoolSetting("Ignore Friends", false);
    private final RangeSetting size = new RangeSetting("Size", 0.0, 2.0, 0.01);
    private final MultiSelectIntSetting slots = new MultiSelectIntSetting("Slots");
    private final BoolSetting onlyForSlots = new BoolSetting("Only For Slots", false);

    private static final double BASE_REACH = 4.5;

    private final Timer scanTimer = new Timer();
    private float margin;
    private Entity target;

    public TargetMargin() {
        super("Target Margin", "Invisible extension of entity hitboxes", Category.COMBAT);
        registerSettings(disableIfInCobweb, disableIfHoldingCobweb, ignoreFriends, size, slots, onlyForSlots);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        scanTimer.reset();
        updateMargin();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        margin = 0.0f;
        releaseTarget();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        margin = 0.0f;
        releaseTarget();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !scanTimer.hasElapsed(50)) {
            return;
        }
        scanTimer.reset();
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null) {
            margin = 0.0f;
            releaseTarget();
            return;
        }
        if (disabled(self) || (onlyForSlots.get() && !hasUsableSlot(self))) {
            margin = 0.0f;
            releaseTarget();
            return;
        }
        updateMargin();
        keepOrFindTarget(self);
    }

     
    public float getMargin() {
        return margin;
    }

    public Entity getMarginTarget() {
        return target;
    }

    private void updateMargin() {
        double low = Math.max(0.0, size.getLow());
        double high = Math.max(low, size.getHigh());
        margin = (float) ((low + high) * 0.5);
    }

    private boolean disabled(PlayerEntity self) {
        if (disableIfInCobweb.get()) {
            BlockPos feet = self.getBlockPos();
            World world = MinecraftClient.getInstance().getWorld();
            if (world != null && (world.getBlockState(feet).isOf(Blocks.COBWEB)
                    || world.getBlockState(feet.up()).isOf(Blocks.COBWEB))) {
                return true;
            }
        }
        return disableIfHoldingCobweb.get() && isCobweb(self.getMainHandStack().getItemId().path());
    }

    private boolean hasUsableSlot(PlayerEntity self) {
        int slot = self.getInventory().getSelectedSlot();
        return slot >= 0 && slot < 9;
    }

    private void keepOrFindTarget(PlayerEntity self) {
        if (target instanceof PlayerEntity current && valid(self, current)) {
            TargetManager.setCurrent(target);
            return;
        }
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            releaseTarget();
            return;
        }
        double reach = BASE_REACH + margin;
        Entity best = null;
        double bestDistance = reach * reach;
        for (PlayerEntity candidate : world.getPlayersInRange(self.getPos(), reach)) {
            if (!valid(self, candidate)) {
                continue;
            }
            double distance = candidate.getPos().squaredDistanceTo(self.getPos());
            if (distance <= bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        if (best == null) {
            releaseTarget();
            return;
        }
        target = best;
        TargetManager.setCurrent(best);
    }

    private boolean valid(PlayerEntity self, PlayerEntity candidate) {
        if (candidate == self || !candidate.isAlive() || candidate.isBot()) {
            return false;
        }
        if (ignoreFriends.get() && (FriendManager.isFriend(candidate) || TeamManager.isTeammate(candidate))) {
            return false;
        }
        double reach = BASE_REACH + margin;
        return candidate.getPos().squaredDistanceTo(self.getPos()) <= reach * reach;
    }

    private boolean isCobweb(String path) {
        String normalized = path.toLowerCase(Locale.ROOT);
        return normalized.equals("cobweb") || normalized.endsWith("_web");
    }

    private void releaseTarget() {
        if (target != null && TargetManager.current() == target) {
            TargetManager.setCurrent(null);
        }
        target = null;
    }
}
