 













package grim.modules.combat;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.ItemStack;
import grim.game.LivingEntity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.ColorSetting;
import grim.settings.GroupSetting;
import grim.settings.ModeSetting;
import grim.settings.SliderSetting;
import grim.util.MathUtil;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ProjectileAimBot extends Module {
    
    private final GroupSetting limitFOV = new GroupSetting("Limit FOV");
    private final SliderSetting pitchLimit = new SliderSetting(this.limitFOV, "Pitch Limit", 45.0, 10.0, 180.0, 1.0);
    private final SliderSetting fov = new SliderSetting(this.limitFOV, "FOV", 23.0, 10.0, 180.0, 1.0);
    private final ModeSetting limitMode = new ModeSetting(this.limitFOV, "Limit Mode", "Single", "Single", "Split");
    private final SliderSetting yawLimit = new SliderSetting(this.limitFOV, "Yaw Limit", 90.0, 10.0, 180.0, 1.0);
    private final ColorSetting drawFOVColor = new ColorSetting(this.limitFOV, "Draw FOV Color", new Color(151, 71, 255, 255));
    private final BoolSetting drawFOV = new BoolSetting(this.limitFOV, "Draw FOV", false);
    private final BoolSetting renderPrediction = new BoolSetting("Render Prediction", false);
    private final BoolSetting ignoreFriends = new BoolSetting("Ignore Friends", true);
    private final BoolSetting ignoreWalls = new BoolSetting("Ignore Walls", false);
    private final ColorSetting outlineColor = new ColorSetting("Outline Color", new Color(151, 71, 255, 255));
    private final BoolSetting filled = new BoolSetting("Filled", false);
    private final ColorSetting fillColor = new ColorSetting("Fill Color", new Color(151, 71, 255, 128));

    private static final double MAX_RANGE = 96.0;

    private final Timer solveTimer = new Timer();
    private final List<Vec3d> trajectory = new ArrayList<>();
    private LivingEntity target;
    private boolean hasSolution;
    private float solvedYaw;
    private float solvedPitch;

    public ProjectileAimBot() {
        super("Projectile Aim Bot", "Automatically aims projectiles at targets", Category.COMBAT);
        registerSettings(limitFOV, pitchLimit, fov, limitMode, yawLimit, drawFOVColor, drawFOV, renderPrediction,
                ignoreFriends, ignoreWalls, outlineColor, filled, fillColor);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        clear();
        solveTimer.reset();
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
        if (!isEnabled() || !solveTimer.hasElapsed(150)) {
            return;
        }
        solveTimer.reset();
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        World world = client.getWorld();
        if (self == null || world == null) {
            clear();
            return;
        }
        if (client.getCurrentScreen() != null) {
            clear();
            return;
        }
        ItemStack held = self.getMainHandStack();
        if (!isProjectileLauncher(held)) {
            clear();
            return;
        }
        ProjectileProfile profile = profileFor(held);
        if (target == null || !isValidTarget(self, world, target)) {
            target = findTarget(self, world);
        }
        if (target == null) {
            clear();
            return;
        }
        Vec3d eye = self.getEyePos();
        double aimHeight = target instanceof PlayerEntity ? 1.4 : Math.max(0.8, target.getHeight() * 0.5);
        Vec3d point = target.getPos().add(0.0, aimHeight, 0.0);
        Vec3d velocity = clampVelocity(target.getVelocity());
        float yaw = 0.0f;
        float pitch = 0.0f;
        List<Vec3d> path = List.of();
        for (int iteration = 0; iteration < 3; iteration++) {
            yaw = RotationUtil.yawTo(eye, point);
            pitch = solvePitch(world, eye, yaw, point, profile);
            path = simulatePath(world, eye, yaw, pitch, profile);
            double flightTicks = Math.min(60.0, path.size());
            point = target.getPos().add(velocity.multiply(flightTicks)).add(0.0, aimHeight, 0.0);
        }
        yaw = RotationUtil.yawTo(eye, point);
        pitch = solvePitch(world, eye, yaw, point, profile);
        path = simulatePath(world, eye, yaw, pitch, profile);
        hasSolution = true;
        trajectory.clear();
        trajectory.addAll(path);
        MinecraftClient.getInstance().setRotation(yaw, pitch);
    }

    private boolean isProjectileLauncher(ItemStack stack) {
        return !stack.isEmpty()
                && (stack.isBow() || stack.isCrossbow() || stack.isTrident() || stack.isProjectile());
    }

    private LivingEntity findTarget(PlayerEntity self, World world) {
        Set<Integer> seen = new HashSet<>();
        List<LivingEntity> candidates = new ArrayList<>();
        for (PlayerEntity player : world.getPlayersInRange(self.getPos(), MAX_RANGE)) {
            if (player != self && seen.add(player.getId())) {
                candidates.add(player);
            }
        }
        for (Entity entity : world.getEntitiesInRange(self.getPos(), MAX_RANGE)) {
            if (entity instanceof LivingEntity living && !(entity instanceof PlayerEntity)
                    && seen.add(entity.getId())) {
                candidates.add(living);
            }
        }
        LivingEntity best = null;
        double bestAngle = Double.MAX_VALUE;
        for (LivingEntity candidate : candidates) {
            if (!isValidTarget(self, world, candidate)) {
                continue;
            }
            if (!withinFov(self, candidate)) {
                continue;
            }
            Vec3d aim = candidate.getPos().add(0.0, aimHeight(candidate), 0.0);
            float yaw = RotationUtil.yawTo(self.getEyePos(), aim);
            float pitch = RotationUtil.pitchTo(self.getEyePos(), aim);
            double angle = Math.abs(MathUtil.wrapDegrees(yaw - self.getYaw()))
                    + Math.abs(pitch - self.getPitch()) * 0.5;
            if (angle < bestAngle) {
                bestAngle = angle;
                best = candidate;
            }
        }
        return best;
    }

    private boolean isValidTarget(PlayerEntity self, World world, LivingEntity candidate) {
        if (candidate == self || candidate == null || !candidate.isAlive() || candidate.isRemoved()) {
            return false;
        }
        if (candidate instanceof PlayerEntity player) {
            if (player.isBot()) {
                return false;
            }
            if (ignoreFriends.get() && (FriendManager.isFriend(player) || TeamManager.isTeammate(player))) {
                return false;
            }
        }
        double distance = candidate.getPos().distanceTo(self.getPos());
        if (distance < 1.0 || distance > MAX_RANGE) {
            return false;
        }
        if (!ignoreWalls.get()) {
            return true;
        }
        return world.raycast(self.getEyePos(), candidate.getEyePos(), 0.25).isEmpty();
    }

    private boolean withinFov(PlayerEntity self, LivingEntity candidate) {
        Vec3d aim = candidate.getPos().add(0.0, aimHeight(candidate), 0.0);
        float yaw = RotationUtil.yawTo(self.getEyePos(), aim);
        float pitch = RotationUtil.pitchTo(self.getEyePos(), aim);
        double yawDifference = Math.abs(MathUtil.wrapDegrees(yaw - self.getYaw()));
        double pitchDifference = Math.abs(pitch - self.getPitch());
        if (limitMode.is("Split")) {
            return yawDifference <= yawLimit.get() / 2.0 && pitchDifference <= pitchLimit.get() / 2.0;
        }
        return yawDifference <= fov.get() / 2.0 && pitchDifference <= pitchLimit.get() / 2.0;
    }

    private static double aimHeight(LivingEntity entity) {
        return entity instanceof PlayerEntity ? 1.4 : Math.max(0.8, entity.getHeight() * 0.5);
    }

    private static Vec3d clampVelocity(Vec3d velocity) {
        return new Vec3d(Math.max(-2.0, Math.min(2.0, velocity.x)),
                Math.max(-2.0, Math.min(2.0, velocity.y)),
                Math.max(-2.0, Math.min(2.0, velocity.z)));
    }

    private ProjectileProfile profileFor(ItemStack stack) {
        if (stack.isBow()) {
            return new ProjectileProfile(3.0, 0.05, 0.99);
        }
        if (stack.isCrossbow()) {
            return new ProjectileProfile(3.15, 0.05, 0.99);
        }
        if (stack.isTrident()) {
            return new ProjectileProfile(2.5, 0.05, 0.99);
        }
        if (stack.isPearl()) {
            return new ProjectileProfile(1.5, 0.03, 0.99);
        }
        if (stack.is("wind_charge") || stack.is("snowball") || stack.is("egg")
                || stack.is("experience_bottle")) {
            return new ProjectileProfile(1.5, 0.03, 0.99);
        }
        return new ProjectileProfile(2.0, 0.04, 0.99);
    }

    private float solvePitch(World world, Vec3d eye, float yaw, Vec3d aim, ProjectileProfile profile) {
        float bestPitch = 0.0f;
        double bestMiss = Double.MAX_VALUE;
        for (double pitch = -80.0; pitch <= 45.0; pitch += 3.0) {
            double miss = simulateMiss(world, eye, yaw, pitch, aim, profile);
            if (miss < bestMiss) {
                bestMiss = miss;
                bestPitch = (float) pitch;
            }
        }
        float coarse = bestPitch;
        for (double pitch = coarse - 3.0; pitch <= coarse + 3.0; pitch += 0.25) {
            double miss = simulateMiss(world, eye, yaw, pitch, aim, profile);
            if (miss < bestMiss) {
                bestMiss = miss;
                bestPitch = (float) pitch;
            }
        }
        return bestPitch;
    }

    private double simulateMiss(World world, Vec3d eye, float yaw, double pitch, Vec3d aim,
                                ProjectileProfile profile) {
        Vec3d position = eye;
        Vec3d velocity = RotationUtil.lookVector(yaw, (float) pitch).multiply(profile.speed());
        double best = position.squaredDistanceTo(aim);
        for (int tick = 0; tick < 140; tick++) {
            position = position.add(velocity);
            velocity = new Vec3d(velocity.x * profile.drag(), (velocity.y - profile.gravity()) * profile.drag(),
                    velocity.z * profile.drag());
            best = Math.min(best, position.squaredDistanceTo(aim));
            if (position.distanceTo(aim) < 0.6) {
                return 0.0;
            }
            if (isBlocked(world, position)) {
                return best * 4.0 + 4.0;
            }
        }
        return best;
    }

    private List<Vec3d> simulatePath(World world, Vec3d eye, float yaw, float pitch, ProjectileProfile profile) {
        List<Vec3d> points = new ArrayList<>();
        Vec3d position = eye;
        Vec3d velocity = RotationUtil.lookVector(yaw, pitch).multiply(profile.speed());
        for (int tick = 0; tick < 140; tick++) {
            position = position.add(velocity);
            velocity = new Vec3d(velocity.x * profile.drag(), (velocity.y - profile.gravity()) * profile.drag(),
                    velocity.z * profile.drag());
            points.add(position);
            if (isBlocked(world, position)) {
                break;
            }
        }
        return points;
    }

    private boolean isBlocked(World world, Vec3d position) {
        BlockPos pos = new BlockPos((int) Math.floor(position.x), (int) Math.floor(position.y),
                (int) Math.floor(position.z));
        BlockState state = world.getBlockState(pos);
        return state.isSolid();
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled() || target == null) {
            return;
        }
        Box box = target.getBox();
        if (box.sizeX() < 0.01 || box.sizeY() < 0.01 || box.sizeZ() < 0.01) {
            Vec3d pos = target.getPos();
            box = new Box(pos.x - 0.35, pos.y, pos.z - 0.35, pos.x + 0.35, pos.y + 1.8, pos.z + 0.35);
        }
        context.drawBox(box, outlineColor.get(), fillColor.get(), true, filled.get());
        if (renderPrediction.get() && hasSolution) {
            Color color = outlineColor.get();
            int limit = Math.min(trajectory.size(), 80);
            for (int i = 1; i < limit; i++) {
                context.drawLine(trajectory.get(i - 1), trajectory.get(i), color, 1.5f);
            }
        }
        if (drawFOV.get()) {
            PlayerEntity self = MinecraftClient.getInstance().getPlayer();
            if (self == null) {
                return;
            }
            float half = (float) ((limitMode.is("Split") ? yawLimit.get() : fov.get()) / 2.0);
            Vec3d start = self.getEyePos();
            Vec3d left = start.add(RotationUtil.lookVector(self.getYaw() - half, 0.0f).multiply(8.0));
            Vec3d right = start.add(RotationUtil.lookVector(self.getYaw() + half, 0.0f).multiply(8.0));
            context.drawLine(start, left, drawFOVColor.get(), 1.5f);
            context.drawLine(start, right, drawFOVColor.get(), 1.5f);
        }
    }

    private void clear() {
        target = null;
        hasSolution = false;
        trajectory.clear();
    }

    private record ProjectileProfile(double speed, double gravity, double drag) {
    }
}
