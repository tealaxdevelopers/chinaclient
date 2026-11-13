package me.itsmahir.traceware.client.modules.impl.combat.automine;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerUpdateEvent;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.utils.minecraft.HoleUtils;
import me.itsmahir.traceware.api.utils.minecraft.WorldUtils;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.client.modules.impl.combat.AutoCrystalModule;
import me.itsmahir.traceware.client.modules.impl.client.anticheat.components.RangeComponent;
import me.itsmahir.traceware.client.modules.impl.player.SpeedMineModule;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RegisterModule(name = "AutoMine", description = "Automatically mines blocks deemed optimal for defeating your opponents.", category = Module.Category.COMBAT)
public class AutoMineModule extends Module {

    public CategorySetting mineCategory = new CategorySetting("Mine", "Settings for mining behavior.");
    public BooleanSetting cityOnly = new BooleanSetting("CityOnly", "Only mines the target's city positions.", new CategorySetting.Visibility(mineCategory), false);
    public BooleanSetting holeCheck = new BooleanSetting("HoleCheck", "Only mine the player in hole.", new CategorySetting.Visibility(mineCategory), false);
    public BooleanSetting preferCev = new BooleanSetting("PreferCev", "Allow Cev when no city is available.", new CategorySetting.Visibility(mineCategory), true);
    public BooleanSetting crystalRange = new BooleanSetting("CrystalRange", "Only mine blocks within AutoCrystal place and break range.", new CategorySetting.Visibility(mineCategory), true);
    public ModeSetting sequence = new ModeSetting("Sequence", "Sequence of mining for double mine. Requires Double to be enabled in SpeedMine.", new CategorySetting.Visibility(mineCategory), "Surround", new String[]{"Surround", "Phase"});
    private final SimulationEngine simulationEngine = new SimulationEngine();

    @SubscribeEvent
    public void onPlayerUpdate(PlayerUpdateEvent event) {
        if (mc.player == null || mc.world == null) return;
        SpeedMineModule speedMine = TraceWare.MODULE_MANAGER.getModule(SpeedMineModule.class);
        if (speedMine == null || !speedMine.isToggled()) return;
        SpeedMineModule.Action primary = speedMine.getPrimary();
        SpeedMineModule.Action secondary = speedMine.getSecondary();
        if ((primary != null && primary.getPriority() > 0 && !WorldUtils.isReplaceable(primary.getPosition())) || (secondary != null && secondary.getPriority() > 0 && !WorldUtils.isReplaceable(secondary.getPosition()))) return;
        Target target = getTarget(speedMine);
        if (target == null) return;
        if (speedMine.doubleMine.getValue()) handleDoubleMine(speedMine, target);
        else handleSingleMine(speedMine, target, primary);
    }

    private void handleSingleMine(SpeedMineModule speedMine, Target target, SpeedMineModule.Action primary) {
        if (!speedMine.getMineTimer().hasTimeElapsed(350L)) return;
        List<BlockPos> candidates = new ArrayList<>();
        candidates.add(target.player().getBlockPos());
        for (BlockPos pos : HoleUtils.getFeetPositions(target.player(), true, false, true)) {
            candidates.add(pos);
            candidates.add(pos.up());
            candidates.add(pos.up(2));
            candidates.add(pos.up(3));
        }
        candidates.add(target.player().getBlockPos().up(2));
        candidates.add(target.player().getBlockPos().up(3));
        List<MineCandidate> simulated = simulationEngine.simulate(target.player(), candidates, RangeComponent.getRange() + 2.0);
        if (cityOnly.getValue()) simulated.removeIf(c -> c.getType() != MineType.CITY && c.getType() != MineType.CITY_OBSTRUCTION);
        if (!preferCev.getValue()) simulated.removeIf(c -> c.getType() == MineType.CEV || c.getType() == MineType.CEV_OBSTRUCTION);
        if (crystalRange.getValue()) simulated.removeIf(c -> !isWithinCrystalRange(c.getPosition()));
        if (holeCheck.getValue() && !HoleUtils.isPlayerInHole(target.player()) && simulated.stream().noneMatch(c -> c.getType() == MineType.BURROW)) return;
        Optional<MineCandidate> best = simulationEngine.findBest(simulated);
        if (best.isEmpty()) return;
        BlockPos position = best.get().getPosition();
        if (primary != null && position.equals(primary.getPosition())) return;
        speedMine.handle(position, 0);
    }

    private void handleDoubleMine(SpeedMineModule speedMine, Target target) {
        if (!speedMine.getMineTimer().hasTimeElapsed(350L)) return;
        if (mc.player.isCrawling()) {
            BlockPos playerPosition = mc.player.getBlockPos();
            BlockPos position;
            if (WorldUtils.canBreak(playerPosition.down()) && !WorldUtils.isReplaceable(playerPosition.down()) && (!WorldUtils.isReplaceable(playerPosition.down(2)) || HoleUtils.getSingleHole(playerPosition.down(2), 1, false) != null)) {
                position = playerPosition.down();
            } else {
                position = playerPosition.up();
            }
            if (speedMine.isValid(position) && !speedMine.isOutOfRange(position)) {
                if (crystalRange.getValue() && !isWithinCrystalRange(position)) return;
                if (!speedMine.isInvalid(position)) speedMine.handle(position, 0);
                return;
            }
        }
        SpeedMineModule.Action primary = speedMine.getPrimary();
        SpeedMineModule.Action secondary = speedMine.getSecondary();
        if ((primary != null && primary.isInstantMine() && !speedMine.getInstantTimer().hasTimeElapsed(speedMine.instantTimeout.getValue().longValue() * 50L) && primary.getAttempts() != 0) || secondary != null) return;
        Runnable inside = () -> {
            List<BlockPos> insidePositions = HoleUtils.getInsidePositions(target.player()).stream().filter(p -> !mc.world.getBlockState(p).isReplaceable()).toList();
            List<MineCandidate> candidates = simulationEngine.simulate(target.player(), insidePositions, RangeComponent.getRange() + 2.0);
            if (crystalRange.getValue()) candidates.removeIf(c -> !isWithinCrystalRange(c.getPosition()));
            for (MineCandidate candidate : candidates) {
                if (speedMine.getPrimary() != null && speedMine.getSecondary() != null) break;
                BlockPos pos = candidate.getPosition();
                if (speedMine.isInvalid(pos) || speedMine.isOutOfRange(pos)) continue;
                speedMine.handle(pos, 0);
            }
        };
        Runnable outside = () -> {
            if (!HoleUtils.isPlayerInHole(target.player()) && holeCheck.getValue()) return;
            List<BlockPos> surroundPositions = HoleUtils.getFeetPositions(target.player(), true, false, true).stream().filter(p -> !mc.world.getBlockState(p).isReplaceable()).toList();
            List<BlockPos> extendedPositions = new ArrayList<>(surroundPositions);
            extendedPositions.add(target.player().getBlockPos());
            for (BlockPos pos : surroundPositions) {
                extendedPositions.add(pos.up());
                extendedPositions.add(pos.up(2));
                extendedPositions.add(pos.up(3));
            }
            List<MineCandidate> candidates = simulationEngine.simulate(target.player(), extendedPositions, RangeComponent.getRange() + 2.0);
            if (crystalRange.getValue()) candidates.removeIf(c -> !isWithinCrystalRange(c.getPosition()));
            candidates.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
            for (MineCandidate candidate : candidates) {
                if (speedMine.getPrimary() != null && speedMine.getSecondary() != null) break;
                BlockPos pos = candidate.getPosition();
                if (speedMine.isMining(pos)) continue;
                if (speedMine.isInvalid(pos) || speedMine.isOutOfRange(pos)) continue;
                speedMine.handle(pos, 0);
            }
        };
        if (sequence.getValue().equals("Surround")) {
            outside.run();
            inside.run();
        } else {
            inside.run();
            outside.run();
        }
    }

    private Target getTarget(SpeedMineModule speedMine) {
        Target optimalTarget = null;
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player) continue;
            if (!player.isAlive() || player.getHealth() <= 0.0f) continue;
            if (mc.player.squaredDistanceTo(player) > MathHelper.square(RangeComponent.getRange() + 2.0)) continue;
            if (TraceWare.FRIEND_MANAGER.contains(player.getName().getString())) continue;
            List<Position> feetPositions = getPositions(player, speedMine);
            BlockPos position = getTargetPosition(feetPositions, speedMine);
            if (!speedMine.doubleMine.getValue()) {
                if (feetPositions.isEmpty()) continue;
                if (position == null) continue;
            }
            if (optimalTarget == null || mc.player.squaredDistanceTo(player) < mc.player.squaredDistanceTo(optimalTarget.player())) {
                optimalTarget = new Target(player, feetPositions, position);
            }
        }
        return optimalTarget;
    }

    private BlockPos getTargetPosition(List<Position> positions, SpeedMineModule speedMine) {
        BlockPos optimalPosition = null;
        double optimalScore = 0.0;
        for (Position position : positions) {
            if ((speedMine.doubleMine.getValue() || cityOnly.getValue()) && !position.feetPosition()) continue;
            if (!isValidPosition(position.position(), speedMine)) continue;
            if (HoleUtils.isPlayerInHole(mc.player) && HoleUtils.getFeetPositions(mc.player, true, false, true).contains(position.position())) continue;
            double score = 0.0;
            if (position.feetPosition()) {
                score += 0.05;
                if (mc.world.getBlockState(position.position()).getBlock() == Blocks.ENDER_CHEST) score += 0.95;
                else if (WorldUtils.isCrystalPlaceable(position.position().add(0, 1, 0))) score += 0.35;
                if (hasCityPosition(position.position())) score += 0.6;
            } else {
                if (mc.world.getBlockState(position.position()).getBlock() == Blocks.ENDER_CHEST) {
                    score -= 2.0;
                } else {
                    if (WorldUtils.isCrystalPlaceable(position.position().add(0, 1, 0))) score += 0.75;
                    else score -= 2.0;
                }
            }
            if (crystalRange.getValue() && !isWithinCrystalRange(position.position())) score -= 1.5;
            if (score >= optimalScore) {
                optimalPosition = position.position();
                optimalScore = score;
            }
        }
        return optimalPosition;
    }

    private List<Position> getPositions(PlayerEntity player, SpeedMineModule speedMine) {
        List<Position> positions = new ArrayList<>();
        for (BlockPos position : HoleUtils.getFeetPositions(player, true, false, true)) {
            positions.add(new Position(position, true));
            if (!speedMine.doubleMine.getValue()) positions.add(new Position(position.add(0, 1, 0), false));
        }
        if (!speedMine.doubleMine.getValue()) positions.add(new Position(player.getBlockPos().add(0, 2, 0), false));
        return positions;
    }

    private boolean isValidPosition(BlockPos position, SpeedMineModule speedMine) {
        if (mc.world.getBlockState(position).isReplaceable()) return false;
        if (mc.world.getBlockState(position).getBlock().getHardness() == -1) return false;
        return !speedMine.isOutOfRange(position);
    }

    public boolean isWithinCrystalRange(BlockPos position) {
        if (mc.player == null || mc.world == null) return true;
        AutoCrystalModule autoCrystal = TraceWare.MODULE_MANAGER.getModule(AutoCrystalModule.class);
        if (autoCrystal == null || !autoCrystal.isToggled()) return true;

        double placeRange = RangeComponent.getRange();
        double breakRange = RangeComponent.getRange();
        double minRange = Math.min(placeRange, breakRange);
        double minRangeSq = minRange * minRange;

        if (mc.player.squaredDistanceTo(position.toCenterPos()) <= minRangeSq) return true;
        if (mc.player.squaredDistanceTo(position.up().toCenterPos()) <= minRangeSq) return true;
        return false;
    }

    private boolean hasCityPosition(BlockPos position) {
        Vec3i[] offsets = new Vec3i[]{new Vec3i(1, 0, 0), new Vec3i(-1, 0, 0), new Vec3i(0, 0, 1), new Vec3i(0, 0, -1)};
        for (Vec3i vec3i : offsets) {
            if (WorldUtils.isPlaceable(position.add(vec3i))) return true;
        }
        return false;
    }

    private record Target(PlayerEntity player, List<Position> feetPositions, BlockPos position) {}
    private record Position(BlockPos position, boolean feetPosition) {}
}