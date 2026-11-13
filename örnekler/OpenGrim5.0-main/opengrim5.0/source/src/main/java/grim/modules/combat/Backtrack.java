 













package grim.modules.combat;

import grim.game.FriendManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.TeamManager;
import grim.game.World;
import grim.event.PacketEvent;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.Timer;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class Backtrack extends Module {
    
    private final ModeSetting targetMode = new ModeSetting("Target Mode", "Hit", "Hit", "Distance");
    private final SliderSetting targetDelay = new SliderSetting("Target Delay", 150.0, 0.0, 2000.0, 10.0);
    private final RangeSetting knockDelay = new RangeSetting("Knock Delay", 0.0, 9000.0, 25.0);
    private final BoolSetting pauseOnHurtTime = new BoolSetting("Pause On Hurt Time", true);
    private final RangeSetting latency = new RangeSetting("Latency", 0.0, 2500.0, 10.0);
    private final SliderSetting lastAttackTime = new SliderSetting("Last Attack Time", 1000.0, 0.0, 5000.0, 10.0);
    private final SliderSetting chance = new SliderSetting("Chance", 100.0, 1.0, 100.0, 1.0);
    private final BoolSetting delayKnockback = new BoolSetting("Delay Knockback", false);
    private final RangeSetting minMaxDistance = new RangeSetting("Min-Max Distance", 0.0, 10.0, 0.1);
    private final GroupSetting renderPosition = new GroupSetting("Render Position");
    private final ModeSetting renderMode = new ModeSetting(this.renderPosition, "Render Mode", "Glow", "Glow", "Textured", "Glow Textured");
    private final ColorSetting positionColor = new ColorSetting(this.renderPosition, "Position Color", new Color(151, 71, 255, 255));
    private final SliderSetting hurtTime = new SliderSetting("Hurt Time", 3.0, 0.0, 10.0, 1.0);
    private final RangeSetting trackDelay = new RangeSetting("Track Delay", 0.0, 2000.0, 10.0);

    private static final int MAX_SNAPSHOTS = 120;

    private final Timer trackTimer = new Timer();
    private final Map<UUID, Deque<Snapshot>> history = new HashMap<>();
    private PlayerEntity renderTarget;
    private Vec3d renderPos;
    private long lastHitAt;

    public Backtrack() {
        super("Backtrack", "Delays incoming packets for an advantage", Category.COMBAT);
        registerSettings(targetMode, targetDelay, knockDelay, pauseOnHurtTime, latency, lastAttackTime, chance,
                delayKnockback, minMaxDistance, renderPosition, renderMode, positionColor, hurtTime, trackDelay);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        history.clear();
        renderTarget = null;
        renderPos = null;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        history.clear();
        renderTarget = null;
        renderPos = null;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        history.clear();
        renderTarget = null;
        renderPos = null;
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !trackTimer.hasElapsed(40)) {
            return;
        }
        trackTimer.reset();
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        World world = client.getWorld();
        if (self == null || world == null) {
            return;
        }
        PlayerEntity target = findTarget(self, world);
        long now = System.currentTimeMillis();
        prune(now);
        if (target == null) {
            renderTarget = null;
            renderPos = null;
            return;
        }
        if (target.getHurtTime() > 0) {
            lastHitAt = now;
        }
        if (targetMode.is("Hit") && now - lastHitAt > Math.max(1.0, lastAttackTime.get())
                && target.getHurtTime() <= 0) {
            renderTarget = null;
            return;
        }
        if (ThreadLocalRandom.current().nextDouble(100.0) >= chance.get()) {
            return;
        }
        if (!shouldTrack(self, target, now)) {
            renderTarget = null;
            renderPos = null;
            return;
        }
        Deque<Snapshot> snapshots = history.computeIfAbsent(target.getUuid(), id -> new ArrayDeque<>());
        if (!pauseOnHurtTime.get() || target.getHurtTime() <= hurtTime.get()) {
            snapshots.addLast(new Snapshot(target.getPos(), now));
        }
        while (snapshots.size() > MAX_SNAPSHOTS) {
            snapshots.removeFirst();
        }
        long delay = (long) targetDelay.get() + (long) latency.getLow();
        if (delayKnockback.get() && target.getSpeed() > 0.2) {
            delay += randomBetween(knockDelay);
        }
        Vec3d delayed = positionAt(snapshots, now - delay);
        if (delayed != null) {
            renderTarget = target;
            renderPos = delayed;
        }
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled() || renderTarget == null || renderPos == null || !renderTarget.isAlive()) {
            return;
        }
        Vec3d actual = renderTarget.getPos();
        Box box = renderTarget.getBox().offset(renderPos.x - actual.x, renderPos.y - actual.y,
                renderPos.z - actual.z);
        Color color = positionColor.get();
        switch (renderMode.get()) {
            case "Textured" -> context.drawBox(box, color, color, false, true);
            case "Glow Textured" -> context.drawBox(box, color, color, true, true);
            default -> context.drawBox(box, color, color, true, false);
        }
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !event.isIncoming()) {
            return;
        }
        String name = event.getPacketName().toLowerCase(Locale.ROOT);
        if ((name.contains("damage") || name.contains("hurt") || name.contains("animation"))
                && TargetManager.current() instanceof PlayerEntity) {
            lastHitAt = System.currentTimeMillis();
        }
    }

    private PlayerEntity findTarget(PlayerEntity self, World world) {
        if (TargetManager.current() instanceof PlayerEntity current && valid(self, current)) {
            return current;
        }
        PlayerEntity best = null;
        double bestDistance = 48.0 * 48.0;
        for (PlayerEntity candidate : world.getPlayersInRange(self.getPos(), 48.0)) {
            if (!valid(self, candidate)) {
                continue;
            }
            double distance = candidate.getPos().squaredDistanceTo(self.getPos());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private boolean valid(PlayerEntity self, PlayerEntity target) {
        return target != self && target.isAlive()
                && !FriendManager.isFriend(target) && !TeamManager.isTeammate(target)
                && target.getPos().distanceTo(self.getPos()) <= 48.0;
    }

    private boolean shouldTrack(PlayerEntity self, PlayerEntity target, long now) {
        double distance = target.getPos().distanceTo(self.getPos());
        if (targetMode.is("Distance")) {
            if (distance < minMaxDistance.getLow() || distance > minMaxDistance.getHigh()) {
                return false;
            }
        } else if (now - lastHitAt > lastAttackTime.get() && target.getHurtTime() <= 0) {
            return false;
        }
        return distance <= Math.max(32.0, minMaxDistance.getHigh() + 8.0);
    }

    private Vec3d positionAt(Deque<Snapshot> snapshots, long time) {
        Snapshot before = null;
        Snapshot after = null;
        for (Snapshot snapshot : snapshots) {
            if (snapshot.time <= time) {
                before = snapshot;
            } else {
                after = snapshot;
                break;
            }
        }
        if (before == null) {
            return after == null ? null : after.position;
        }
        if (after == null || after.time <= before.time) {
            return before.position;
        }
        double delta = (time - before.time) / (double) (after.time - before.time);
        return before.position.add(after.position.subtract(before.position).multiply(delta));
    }

    private void prune(long now) {
        long maxAge = Math.max(500L, (long) trackDelay.getHigh());
        history.values().forEach(snapshots -> {
            while (!snapshots.isEmpty() && now - snapshots.peekFirst().time > maxAge) {
                snapshots.removeFirst();
            }
        });
        List<UUID> empty = history.entrySet().stream()
                .filter(entry -> entry.getValue().isEmpty())
                .map(Map.Entry::getKey)
                .toList();
        empty.forEach(history::remove);
    }

    private long randomBetween(RangeSetting setting) {
        double low = Math.max(0.0, setting.getLow());
        double high = Math.max(low, setting.getHigh());
        return (long) (low + Math.random() * (high - low));
    }

    private record Snapshot(Vec3d position, long time) {
    }
}
