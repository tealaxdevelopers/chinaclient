 












package grim.modules.combat;

import grim.game.BlockHit;
import grim.game.Entity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.KeybindSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

import java.util.Locale;

public final class TargetLock extends Module {
    
    private final KeybindSetting lockKeybind = new KeybindSetting("Lock Keybind", "Unbound");
    private final BoolSetting selectThroughWalls = new BoolSetting("Select Through Walls", false);
    private final SliderSetting selectRange = new SliderSetting("Select Range", 5.0, 3.0, 10.0, 0.1);

    private final Timer validateTimer = new Timer();
    private Entity locked;

    public TargetLock() {
        super("Target Lock", "Locks combat features onto one target", Category.COMBAT);
        registerSettings(lockKeybind, selectThroughWalls, selectRange);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        validateTimer.reset();
        if (isAutoSelect()) {
            locked = findTarget();
            publish();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !validateTimer.hasElapsed(100)) {
            return;
        }
        validateTimer.reset();
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null) {
            clear();
            return;
        }
        if (locked != null && (!locked.isAlive() || locked.isRemoved()
                || locked.getPos().distanceTo(self.getPos()) > selectRange.get())) {
            locked = null;
        }
        if (locked == null && isAutoSelect()) {
            locked = findTarget();
        }
        publish();
    }

     
    public void toggleLock() {
        if (locked != null) {
            clear();
            return;
        }
        locked = findTarget();
        publish();
    }

    public Entity getLockedTarget() {
        return locked;
    }

    private boolean isAutoSelect() {
        return lockKeybind.get() == null || lockKeybind.get().equalsIgnoreCase("Unbound");
    }

    private Entity findTarget() {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        World world = client.getWorld();
        if (self == null || world == null) {
            return null;
        }
        Entity best = null;
        double bestDistance = selectRange.get() * selectRange.get();
        for (PlayerEntity candidate : world.getPlayers()) {
            if (!accepts(self, candidate)) {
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

    private boolean accepts(PlayerEntity self, PlayerEntity candidate) {
        if (candidate == self || !candidate.isAlive() || candidate.isBot()) {
            return false;
        }
        if (!candidate.getGameMode().equalsIgnoreCase("survival")
                && !candidate.getGameMode().equalsIgnoreCase("adventure")) {
            return false;
        }
        Vec3d eye = self.getEyePos();
        if (eye.distanceTo(candidate.getPos()) > selectRange.get() + 1.0) {
            return false;
        }
        return selectThroughWalls.get() || hasLineOfSight(self, candidate);
    }

    private boolean hasLineOfSight(PlayerEntity self, PlayerEntity target) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return true;
        }
        Vec3d from = self.getEyePos();
        Vec3d to = target.getEyePos();
        BlockHit hit = world.raycast(from, to, 0.25);
        if (hit == null || hit.pos() == null) {
            return true;
        }
        double blockedAt = hit.hitPos().distanceTo(from);
        double targetAt = to.distanceTo(from);
        return blockedAt >= targetAt - 0.25;
    }

    private void publish() {
        if (locked != null) {
            TargetManager.setCurrent(locked);
        }
    }

    private void clear() {
        if (locked != null && TargetManager.current() == locked) {
            TargetManager.setCurrent(null);
        }
        locked = null;
    }

    @Override
    public String toString() {
        return name + "[" + (locked == null ? "none" : locked.getDisplayName().toLowerCase(Locale.ROOT)) + "]";
    }
}
