 













package grim.modules.combat;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.Blocks;
import grim.game.FriendManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.Timer;

public final class Criticals extends Module {
    
    private final GroupSetting packet1 = new GroupSetting("Packet 1");
    private final BoolSetting sendPacket1 = new BoolSetting(this.packet1, "Send Packet 1", true);
    private final BoolSetting ground1 = new BoolSetting(this.packet1, "Ground 1", true);
    private final BoolSetting full1 = new BoolSetting(this.packet1, "Full 1", true);
    private final SliderSetting offset1 = new SliderSetting(this.packet1, "Offset 1", 0.0, -1.0, 1.0, 0.01);
    private final GroupSetting packet4 = new GroupSetting("Packet 4");
    private final BoolSetting sendPacket4 = new BoolSetting(this.packet4, "Send Packet 4", false);
    private final BoolSetting ground4 = new BoolSetting(this.packet4, "Ground 4", false);
    private final BoolSetting full4 = new BoolSetting(this.packet4, "Full 4", false);
    private final SliderSetting offset4 = new SliderSetting(this.packet4, "Offset 4", 0.0, -1.0, 1.0, 0.01);
    private final GroupSetting packet3 = new GroupSetting("Packet 3");
    private final BoolSetting sendPacket3 = new BoolSetting(this.packet3, "Send Packet 3", true);
    private final BoolSetting ground3 = new BoolSetting(this.packet3, "Ground 3", false);
    private final BoolSetting full3 = new BoolSetting(this.packet3, "Full 3", false);
    private final SliderSetting offset3 = new SliderSetting(this.packet3, "Offset 3", 0.05, -1.0, 1.0, 0.01);
    private final RangeSetting lagDelay = new RangeSetting("Lag Delay", 0.0, 2000.0, 5.0);
    private final ModeSetting mode = new ModeSetting("Mode", "Web Lag", "Vanilla", "Custom", "Packet", "Web Lag", "Legit");
    private final GroupSetting packet2 = new GroupSetting("Packet 2");
    private final BoolSetting sendPacket2 = new BoolSetting(this.packet2, "Send Packet 2", true);
    private final BoolSetting ground2 = new BoolSetting(this.packet2, "Ground 2", false);
    private final BoolSetting full2 = new BoolSetting(this.packet2, "Full 2", true);
    private final SliderSetting offset2 = new SliderSetting(this.packet2, "Offset 2", 0.06, -1.0, 1.0, 0.01);
    private final GroupSetting packet5 = new GroupSetting("Packet 5");
    private final BoolSetting sendPacket5 = new BoolSetting(this.packet5, "Send Packet 5", false);
    private final BoolSetting ground5 = new BoolSetting(this.packet5, "Ground 5", false);
    private final BoolSetting full5 = new BoolSetting(this.packet5, "Full 5", false);
    private final SliderSetting offset5 = new SliderSetting(this.packet5, "Offset 5", 0.0, -1.0, 1.0, 0.01);

    private final Timer actionTimer = new Timer();
    private Vec3d restorePos;
    private boolean restoreGround;
    private boolean restoreSprint;
    private boolean windowActive;
    private long restoreAt;

    public Criticals() {
        super("Criticals", "Makes critical hits easier to perform", Category.COMBAT);
        registerSettings(packet1, sendPacket1, ground1, full1, offset1, packet4, sendPacket4, ground4, full4, offset4,
                packet3, sendPacket3, ground3, full3, offset3, lagDelay, mode, packet2, sendPacket2, ground2, full2,
                offset2, packet5, sendPacket5, ground5, full5, offset5);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restore();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restore();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        if (restoreAt > 0L && System.currentTimeMillis() >= restoreAt) {
            restore();
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        World world = client.getWorld();
        if (self == null || world == null) {
            return;
        }
        PlayerEntity target = findTarget(self, world);
        if (target == null) {
            return;
        }
        TargetManager.setCurrent(target);
        if (!actionTimer.hasElapsed(250)) {
            return;
        }
        switch (mode.get()) {
            case "Vanilla" -> jump(self);
            case "Legit" -> {
                if (target.getPos().distanceTo(self.getPos()) <= 3.0) {
                    jump(self);
                }
            }
            case "Web Lag" -> webLag(self, world);
            default -> {
                if (client.getAttackCooldown() >= 0.9) {
                    sendCritPackets(self);
                }
            }
        }
    }

    private PlayerEntity findTarget(PlayerEntity self, World world) {
        PlayerEntity best = null;
        double bestDistance = 4.0 * 4.0;
        for (PlayerEntity candidate : world.getPlayersInRange(self.getPos(), 4.0)) {
            if (candidate == self || !candidate.isAlive() || candidate.isBot()
                    || FriendManager.isFriend(candidate) || grim.game.TeamManager.isTeammate(candidate)) {
                continue;
            }
            if (!isLookingAt(self, candidate)) {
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

    private boolean isLookingAt(PlayerEntity self, PlayerEntity target) {
        Vec3d look = grim.util.RotationUtil.lookVector(self.getYaw(), self.getPitch());
        Vec3d toTarget = target.getPos().add(0.0, 1.0, 0.0).subtract(self.getEyePos()).normalize();
        return look.dot(toTarget) >= 0.55;
    }

    private void jump(PlayerEntity self) {
        if (!self.isOnGround() || self.isInWater() || self.isInLava()) {
            return;
        }
        beginSprintWindow(self);
        Vec3d velocity = self.getVelocity();
        self.setVelocity(new Vec3d(velocity.x, 0.42, velocity.z));
        actionTimer.reset();
    }

    private void webLag(PlayerEntity self, World world) {
        BlockState feet = world.getBlockState(self.getBlockPos());
        if (!feet.isOf(Blocks.COBWEB) && !feet.isOf(Blocks.SCAFFOLDING)) {
            return;
        }
        beginWindow(self);
        Vec3d velocity = self.getVelocity();
        self.setOnGround(false);
        self.setVelocity(new Vec3d(velocity.x, Math.min(velocity.y, -0.06), velocity.z));
        sendCritPackets(self);
        actionTimer.reset();
    }

    private void sendCritPackets(PlayerEntity self) {
        beginWindow(self);
        applyGroup(self, sendPacket1.get(), ground1.get(), full1.get(), offset1.get());
        applyGroup(self, sendPacket2.get(), ground2.get(), full2.get(), offset2.get());
        applyGroup(self, sendPacket3.get(), ground3.get(), full3.get(), offset3.get());
        applyGroup(self, sendPacket4.get(), ground4.get(), full4.get(), offset4.get());
        applyGroup(self, sendPacket5.get(), ground5.get(), full5.get(), offset5.get());
        followUp(self);
        actionTimer.reset();
    }

    private void applyGroup(PlayerEntity self, boolean send, boolean ground, boolean full, double offset) {
        if (!send) {
            return;
        }
        Vec3d pos = self.getPos();
        Vec3d nudged = full ? pos.add(offset, offset, offset) : pos.add(0.0, offset, 0.0);
        self.setPos(nudged);
        self.setOnGround(ground);
    }

    private void followUp(PlayerEntity self) {
        if (self.isOnGround() && mode.is("Custom")) {
            Vec3d velocity = self.getVelocity();
            self.setVelocity(new Vec3d(velocity.x, 0.42, velocity.z));
        }
        long delay = mode.is("Web Lag")
                ? randomBetween(lagDelay)
                : 120L;
        actionTimer.reset();
        restoreAt = System.currentTimeMillis() + Math.max(50L, delay);
    }

    private void beginWindow(PlayerEntity self) {
        if (restorePos == null) {
            restorePos = self.getPos();
            restoreGround = self.isOnGround();
            restoreSprint = self.isSprinting();
            windowActive = true;
        }
        self.setSprinting(false);
        if (restoreAt == 0L) {
            restoreAt = System.currentTimeMillis() + 200L;
        }
    }

    private void beginSprintWindow(PlayerEntity self) {
        if (!windowActive) {
            restoreGround = self.isOnGround();
            restoreSprint = self.isSprinting();
            windowActive = true;
        }
        self.setSprinting(false);
        if (restoreAt == 0L) {
            restoreAt = System.currentTimeMillis() + 200L;
        }
    }

    private void restore() {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null && windowActive) {
            if (restorePos != null) {
                self.setPos(restorePos);
                self.setOnGround(restoreGround);
            }
            self.setSprinting(restoreSprint);
        }
        restorePos = null;
        windowActive = false;
        restoreAt = 0L;
    }

    private long randomBetween(RangeSetting setting) {
        double low = Math.max(0.0, setting.getLow());
        double high = Math.max(low, setting.getHigh());
        return (long) (low + Math.random() * (high - low));
    }
}
