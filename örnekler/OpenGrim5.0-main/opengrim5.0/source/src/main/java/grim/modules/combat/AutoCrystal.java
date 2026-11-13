 














package grim.modules.combat;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.Blocks;
import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.LivingEntity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.KeybindSetting;
import grim.settings.RangeSetting;
import grim.settings.SliderSetting;
import grim.util.MathUtil;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class AutoCrystal extends Module {
    
    private final BoolSetting simulateMouse = new BoolSetting("Simulate Mouse", false);
    private final BoolSetting activateOnKey = new BoolSetting("Activate On Key", false);
    private final BoolSetting damageTick = new BoolSetting("Damage Tick", false);
    private final RangeSetting breakDelay = new RangeSetting("Break Delay", 0.0, 10.0, 1.0);
    private final BoolSetting noBounce = new BoolSetting("No Bounce", false);
    private final SliderSetting stopTime = new SliderSetting("Stop Time", 1000.0, 0.0, 8000.0, 25.0);
    private final BoolSetting predictId = new BoolSetting("Predict Id", false);
    private final BoolSetting stopOnKill = new BoolSetting("Stop on Kill", false);
    private final KeybindSetting activationKey = new KeybindSetting("Activation Key", "Unbound");
    private final BoolSetting noCountGlitch = new BoolSetting("No Count Glitch", false);
    private final RangeSetting placeDelay = new RangeSetting("Place Delay", 0.0, 10.0, 1.0);

    private final Timer placeTimer = new Timer();
    private final Timer breakTimer = new Timer();
    private PlayerEntity target;
    private BlockPos lastPlaced;
    private long lastPlacedAt;
    private long targetLostAt;

    public AutoCrystal() {
        super("Auto Crystal", "Automatically places and breaks crystals", Category.COMBAT);
        registerSettings(simulateMouse, activateOnKey, damageTick, breakDelay, noBounce, stopTime,
                predictId, stopOnKill, activationKey, noCountGlitch, placeDelay);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        placeTimer.reset();
        breakTimer.reset();
        target = null;
        lastPlaced = null;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        target = null;
        lastPlaced = null;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        target = null;
        lastPlaced = null;
    }

    @Override
    public void onEntityDeath(LivingEntity entity) {
        if (stopOnKill.get() && entity == target) {
            target = null;
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        World world = client.getWorld();
        if (player == null || world == null) {
            return;
        }
        PlayerEntity resolved = resolveTarget(player, world);
        if (resolved == null) {
            if (target != null && System.currentTimeMillis() - targetLostAt > stopTime.get()) {
                target = null;
            }
            return;
        }
        if (target == null) {
            targetLostAt = System.currentTimeMillis();
        }
        target = resolved;
        TargetManager.setCurrent(target);
        targetLostAt = System.currentTimeMillis();
        if (!target.isAlive()) {
            if (stopOnKill.get()) {
                target = null;
            }
            return;
        }
        if (breakTimer.hasElapsed(breakDelayMs())) {
            if (breakCrystal(player, world)) {
                breakTimer.reset();
            }
        }
        if (placeTimer.hasElapsed(placeDelayMs())) {
            if (placeCrystal(player, world)) {
                placeTimer.reset();
            }
        }
    }

    private PlayerEntity resolveTarget(PlayerEntity player, World world) {
        if (TargetManager.current() instanceof PlayerEntity current && validTarget(player, current)) {
            return current;
        }
        List<PlayerEntity> players = world.getPlayersInRange(player.getEyePos(), 6.0);
        PlayerEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        int inspected = 0;
        for (PlayerEntity candidate : players) {
            if (++inspected > 64) {
                break;
            }
            if (!validTarget(player, candidate)) {
                continue;
            }
            double distance = player.getPos().squaredDistanceTo(candidate.getPos());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private boolean validTarget(PlayerEntity self, PlayerEntity candidate) {
        if (candidate == self || !candidate.isAlive() || candidate.isBot()) {
            return false;
        }
        if (FriendManager.isFriend(candidate) || TeamManager.isTeammate(candidate)) {
            return false;
        }
        return self.getEyePos().squaredDistanceTo(candidate.getPos()) <= 8.0 * 8.0;
    }

    private boolean breakCrystal(PlayerEntity player, World world) {
        Entity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity entity : world.getEntitiesInRange(target.getPos(), 6.0)) {
            if (!isCrystal(entity) || !entity.isAlive()) {
                continue;
            }
            double selfDistance = player.getPos().squaredDistanceTo(entity.getPos());
            if (selfDistance < 3.2 * 3.2) {
                continue;
            }
            double distance = target.getPos().squaredDistanceTo(entity.getPos());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = entity;
            }
        }
        if (best == null) {
            return false;
        }
        if (simulateMouse.get()) {
            Vec3d point = best.getPos().add(0.0, 0.5, 0.0);
            clientRotateTo(player, point);
        }
        return InteractionManager.getInstance().attack(best);
    }

    private boolean placeCrystal(PlayerEntity player, World world) {
        if (damageTick.get() && target.getHurtTime() <= 0) {
            return false;
        }
        int crystalSlot = findCrystalSlot(player);
        if (crystalSlot < 0) {
            return false;
        }
        ItemStack crystal = player.getInventory().getStack(crystalSlot);
        if (crystal.isEmpty()) {
            return false;
        }
        if (noCountGlitch.get() && crystal.getCount() <= 1
                && player.getPos().distanceTo(target.getPos()) > 4.5) {
            return false;
        }
        Vec3d predicted = predictedTargetPos();
        BlockPos placement = findPlacement(player, world, predicted);
        if (placement == null) {
            return false;
        }
        if (simulateMouse.get()) {
            clientRotateTo(player, placement.center());
        }
        int previousSlot = player.getInventory().getSelectedSlot();
        player.getInventory().setSelectedSlot(crystalSlot);
        boolean placed = InteractionManager.getInstance().useItemOnBlock(placement, crystal, crystalSlot);
        player.getInventory().setSelectedSlot(previousSlot);
        if (placed) {
            lastPlaced = placement;
            lastPlacedAt = System.currentTimeMillis();
        }
        return placed;
    }

    private Vec3d predictedTargetPos() {
        if (!predictId.get()) {
            return target.getPos();
        }
        return target.getPos().add(target.getVelocity().multiply(2.0));
    }

    private BlockPos findPlacement(PlayerEntity player, World world, Vec3d predict) {
        int tx = (int) Math.floor(predict.x);
        int ty = (int) Math.floor(predict.y);
        int tz = (int) Math.floor(predict.z);
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (int x = -5; x <= 5; x++) {
            for (int y = -2; y <= 3; y++) {
                for (int z = -5; z <= 5; z++) {
                    BlockPos base = new BlockPos(tx + x, ty + y, tz + z);
                    BlockState state = world.getBlockState(base);
                    if (!isCrystalBase(state)) {
                        continue;
                    }
                    if (!world.getBlockState(base.up()).isAir() || !world.getBlockState(base.up(2)).isAir()) {
                        continue;
                    }
                    Vec3d center = base.up().center();
                    double targetDistance = predict.squaredDistanceTo(center);
                    if (targetDistance > 5.5 * 5.5) {
                        continue;
                    }
                    double selfDistance = player.getPos().squaredDistanceTo(center);
                    if (selfDistance < 3.4 * 3.4) {
                        continue;
                    }
                    if (noBounce.get() && base.equals(lastPlaced)
                            && System.currentTimeMillis() - lastPlacedAt < 1000L) {
                        continue;
                    }
                    if (hasCrystalNear(world, center)) {
                        continue;
                    }
                    double score = targetDistance + Math.max(0.0, 6.0 - Math.sqrt(selfDistance)) * 3.0;
                    if (score < bestScore) {
                        bestScore = score;
                        best = base;
                    }
                }
            }
        }
        return best;
    }

    private boolean hasCrystalNear(World world, Vec3d position) {
        for (Entity entity : world.getEntitiesInRange(position, 1.8)) {
            if (isCrystal(entity) && entity.isAlive()) {
                return true;
            }
        }
        return false;
    }

    private int findCrystalSlot(PlayerEntity player) {
        List<ItemStack> main = player.getInventory().getMain();
        for (int i = 0; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (!stack.isEmpty() && stack.isCrystal()) {
                if (stack.getCount() <= 0) {
                    continue;
                }
                return i;
            }
        }
        return -1;
    }

    private boolean isCrystalBase(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        String path = state.getBlock().getPath();
        return path.equals(Blocks.OBSIDIAN.getPath())
                || path.equals(Blocks.CRYING_OBSIDIAN.getPath())
                || path.equals(Blocks.BEDROCK.getPath());
    }

    private boolean isCrystal(Entity entity) {
        String name = entity.getName() == null ? "" : entity.getName().toLowerCase();
        return name.contains("end_crystal") || name.contains("crystal");
    }

    private void clientRotateTo(PlayerEntity player, Vec3d point) {
        float yaw = RotationUtil.yawTo(player.getEyePos(), point);
        float pitch = RotationUtil.pitchTo(player.getEyePos(), point);
        MinecraftClient.getInstance().setRotation(yaw, pitch);
    }

    private long breakDelayMs() {
        return delayMs(breakDelay);
    }

    private long placeDelayMs() {
        return delayMs(placeDelay);
    }

    private long delayMs(RangeSetting setting) {
        double ticks = setting.getLow() + ThreadLocalRandom.current()
                .nextDouble(Math.max(0.0, setting.getHigh() - setting.getLow()));
        return Math.max(50L, (long) MathUtil.clamp(ticks, 0.0, 20.0) * 50L);
    }
}
