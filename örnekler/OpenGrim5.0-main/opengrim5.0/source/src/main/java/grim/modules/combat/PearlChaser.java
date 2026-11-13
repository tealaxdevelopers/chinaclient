 













package grim.modules.combat;

import grim.event.PacketEvent;
import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.FriendManager;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.SliderSetting;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.List;

public final class PearlChaser extends Module {
    
    private final SliderSetting minimalHealthToThrow = new SliderSetting("Minimal Health To Throw", 25.0, 1.0, 100.0, 0.1);
    private final BoolSetting ignoreFriends = new BoolSetting("Ignore Friends", true);

    private static final double PEARL_SPEED = 1.5;
    private static final double PEARL_GRAVITY = 0.03;
    private static final double PEARL_DRAG = 0.99;
    private static final double MAX_RANGE = 64.0;
    private static final double MIN_RANGE = 5.0;

    private final Timer throwTimer = new Timer();
    private final Timer scanTimer = new Timer();
    private int previousSlot = -1;
    private long restoreAt;
    private PlayerEntity target;
    private int thrown;

    public PearlChaser() {
        super("Pearl Chaser", "Automatically throws pearls toward players", Category.COMBAT);
        registerSettings(minimalHealthToThrow, ignoreFriends);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        target = null;
        thrown = 0;
        throwTimer.reset();
        scanTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        target = null;
        restoreSlot();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        target = null;
        restoreSlot();
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !event.isOutgoing()) {
            return;
        }
        String name = event.getPacketName();
        if (name.contains("InteractItem") || name.contains("UseItem")) {
            throwTimer.reset();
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
        if (restoreAt > 0L && System.currentTimeMillis() >= restoreAt) {
            restoreSlot();
        }
        if (self.getHealthPercentage() * 100.0 < minimalHealthToThrow.get()) {
            return;
        }
        if (!throwTimer.hasElapsed(600L)) {
            return;
        }
        if (scanTimer.hasElapsed(100)) {
            scanTimer.reset();
            if (target == null || !isValidTarget(self, target)) {
                target = findTarget(self, world);
            }
        }
        if (target == null) {
            return;
        }
        Vec3d aim = predictImpact(self, target);
        if (aim == null) {
            return;
        }
        int slot = findPearlSlot(self);
        if (slot < 0) {
            return;
        }
        if (previousSlot < 0) {
            previousSlot = self.getInventory().getSelectedSlot();
        }
        if (self.getInventory().getSelectedSlot() != slot) {
            self.getInventory().setSelectedSlot(slot);
        }
        Vec3d eye = self.getEyePos();
        float yaw = RotationUtil.yawTo(eye, aim);
        float pitch = solvePitch(world, eye, yaw, aim);
        MinecraftClient.getInstance().setRotation(yaw, pitch);
        ItemStack pearl = self.getInventory().getStack(slot);
        if (pearl.isEmpty() || !pearl.isPearl()) {
            return;
        }
        if (InteractionManager.getInstance().useItem(pearl, slot)) {
            InteractionManager.getInstance().swingHand(false);
            InteractionManager.getInstance().stopUsingItem();
            throwTimer.reset();
            thrown++;
            restoreAt = System.currentTimeMillis() + 120L;
        }
    }

    private PlayerEntity findTarget(PlayerEntity self, World world) {
        if (TargetManager.current() instanceof PlayerEntity current && isValidTarget(self, current)
                && self.getPos().distanceTo(current.getPos()) >= MIN_RANGE) {
            return current;
        }
        PlayerEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (PlayerEntity candidate : world.getPlayersInRange(self.getPos(), MAX_RANGE)) {
            if (!isValidTarget(self, candidate)) {
                continue;
            }
            double distance = self.getPos().distanceTo(candidate.getPos());
            if (distance < MIN_RANGE) {
                continue;
            }
            double score = distance;
            Vec3d direction = candidate.getPos().subtract(self.getPos()).normalize();
            if (candidate.getVelocity().dot(direction) > 0.05) {
                score *= 0.7;
            }
            if (score < bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }

    private boolean isValidTarget(PlayerEntity self, PlayerEntity candidate) {
        if (candidate == self || !candidate.isAlive() || candidate.isBot()) {
            return false;
        }
        if (TeamManager.isTeammate(candidate)
                || (ignoreFriends.get() && FriendManager.isFriend(candidate))) {
            return false;
        }
        if (self.getPos().distanceTo(candidate.getPos()) > MAX_RANGE) {
            return false;
        }
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return false;
        }
        return world.raycast(self.getEyePos(), candidate.getEyePos(), 0.3).isEmpty();
    }

    private Vec3d predictImpact(PlayerEntity self, PlayerEntity candidate) {
        Vec3d eye = self.getEyePos();
        double body = Math.max(0.9, candidate.getHeight() * 0.55);
        double aimHeight = candidate.isBlocking() ? 0.15 : body;
        Vec3d point = candidate.getPos().add(0.0, aimHeight, 0.0);
        Vec3d velocity = clampVelocity(candidate.getVelocity());
        for (int i = 0; i < 3; i++) {
            double ticks = Math.min(40.0, eye.distanceTo(point) / PEARL_SPEED);
            point = candidate.getPos().add(velocity.multiply(ticks)).add(0.0, aimHeight, 0.0);
        }
        double distance = eye.distanceTo(point);
        if (distance < 1.0 || distance > MAX_RANGE) {
            return null;
        }
        return point;
    }

    private static Vec3d clampVelocity(Vec3d velocity) {
        double x = Math.max(-1.5, Math.min(1.5, velocity.x));
        double y = Math.max(-1.5, Math.min(1.5, velocity.y));
        double z = Math.max(-1.5, Math.min(1.5, velocity.z));
        return new Vec3d(x, y, z);
    }

    private float solvePitch(World world, Vec3d eye, float yaw, Vec3d aim) {
        float bestPitch = 0.0f;
        double bestMiss = Double.MAX_VALUE;
        for (double pitch = -75.0; pitch <= 45.0; pitch += 3.0) {
            double miss = simulateMiss(world, eye, yaw, pitch, aim);
            if (miss < bestMiss) {
                bestMiss = miss;
                bestPitch = (float) pitch;
            }
        }
        float coarse = bestPitch;
        for (double pitch = coarse - 3.0; pitch <= coarse + 3.0; pitch += 0.25) {
            double miss = simulateMiss(world, eye, yaw, pitch, aim);
            if (miss < bestMiss) {
                bestMiss = miss;
                bestPitch = (float) pitch;
            }
        }
        return bestPitch;
    }

    private double simulateMiss(World world, Vec3d eye, float yaw, double pitch, Vec3d aim) {
        Vec3d position = eye;
        Vec3d velocity = RotationUtil.lookVector(yaw, (float) pitch).multiply(PEARL_SPEED);
        double best = position.squaredDistanceTo(aim);
        boolean blocked = false;
        for (int i = 0; i < 120; i++) {
            position = position.add(velocity);
            velocity = new Vec3d(velocity.x * PEARL_DRAG, (velocity.y - PEARL_GRAVITY) * PEARL_DRAG,
                    velocity.z * PEARL_DRAG);
            best = Math.min(best, position.squaredDistanceTo(aim));
            if (position.distanceTo(aim) < 0.7) {
                return 0.0;
            }
            BlockPos pos = new BlockPos((int) Math.floor(position.x), (int) Math.floor(position.y),
                    (int) Math.floor(position.z));
            BlockState state = world.getBlockState(pos);
            if (state.isSolid()) {
                blocked = true;
                break;
            }
        }
        return blocked ? best * 4.0 + 4.0 : best;
    }

    private int findPearlSlot(PlayerEntity self) {
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 0; i < Math.min(9, main.size()); i++) {
            if (main.get(i).isPearl()) {
                return i;
            }
        }
        for (int i = 9; i < main.size(); i++) {
            if (!main.get(i).isPearl()) {
                continue;
            }
            int hotbar = -1;
            for (int j = 0; j < Math.min(9, main.size()); j++) {
                if (main.get(j).isEmpty()) {
                    hotbar = j;
                    break;
                }
            }
            if (hotbar < 0) {
                hotbar = self.getInventory().getSelectedSlot();
            }
            ItemStack displaced = self.getInventory().getStack(hotbar);
            self.getInventory().setStack(hotbar, main.get(i));
            self.getInventory().setStack(i, displaced);
            return hotbar;
        }
        return -1;
    }

    private void restoreSlot() {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null && previousSlot >= 0) {
            self.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
        restoreAt = 0L;
    }
}
