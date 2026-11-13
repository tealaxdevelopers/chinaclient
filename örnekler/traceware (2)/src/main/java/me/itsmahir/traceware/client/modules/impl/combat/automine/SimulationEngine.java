package me.itsmahir.traceware.client.modules.impl.combat.automine;

import me.itsmahir.traceware.api.utils.IMinecraft;
import me.itsmahir.traceware.api.utils.minecraft.HoleUtils;
import me.itsmahir.traceware.api.utils.minecraft.WorldUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class SimulationEngine implements IMinecraft {

    private static final Vec3i[] HORIZONTAL = {
            new Vec3i(1, 0, 0), new Vec3i(-1, 0, 0),
            new Vec3i(0, 0, 1), new Vec3i(0, 0, -1)
    };

    public List<MineCandidate> simulate(PlayerEntity target, List<BlockPos> candidates, double range) {
        List<MineCandidate> results = new ArrayList<>();
        if (target == null || candidates == null || candidates.isEmpty()) return results;
        BlockPos targetPos = target.getBlockPos();
        boolean inHole = HoleUtils.isPlayerInHole(target);
        for (BlockPos candidate : candidates) {
            MineCandidate result = simulatePosition(candidate, target, targetPos, inHole, range);
            if (result != null) results.add(result);
        }
        return results;
    }

    public MineCandidate simulatePosition(BlockPos position, PlayerEntity target, BlockPos targetPos, boolean inHole, double range) {
        if (mc.world == null || mc.player == null) return null;
        BlockState state = mc.world.getBlockState(position);
        if (state.isReplaceable()) return null;
        if (state.getBlock().getHardness() == -1.0f) return null;
        double distance = Math.sqrt(mc.player.squaredDistanceTo(position.toCenterPos()));
        if (distance > range) return null;

        MineType type = MineType.NONE;
        if (position.equals(targetPos)) {
            type = MineType.BURROW;
        } else if (isCityPosition(position, targetPos)) {
            if (hasCityExposure(position, targetPos)) type = MineType.CITY;
        } else if (isFacePosition(position, targetPos)) {
            if (isAirOrReplaceable(position.up())) type = MineType.FACE;
        } else if (isCevPosition(position, targetPos)) {
            if (isAirOrReplaceable(position.up())) type = MineType.CEV;
        }

        if (type == MineType.NONE) {
            type = checkObstruction(position, targetPos, inHole);
        }

        double airExposure = calculateAirExposure(position);
        boolean crystalPlaceable = isCrystalPlaceableAfterBreak(position);
        double score = computeScore(state, type, airExposure, crystalPlaceable, distance, range);

        return new MineCandidate(position, state, type, score, airExposure, distance, crystalPlaceable);
    }

    public List<MineCandidate> simulateFromPerspective(PlayerEntity miner, PlayerEntity target,
                                                       List<BlockPos> candidates, double range) {
        List<MineCandidate> results = new ArrayList<>();
        if (miner == null || target == null || candidates == null || candidates.isEmpty()) return results;
        BlockPos targetPos = target.getBlockPos();
        boolean inHole = HoleUtils.isPlayerInHole(target);
        for (BlockPos candidate : candidates) {
            MineCandidate result = simulatePositionFromMiner(miner, target, candidate, targetPos, inHole, range);
            if (result != null) results.add(result);
        }
        return results;
    }

    private MineCandidate simulatePositionFromMiner(PlayerEntity miner, PlayerEntity target,
                                                    BlockPos position, BlockPos targetPos,
                                                    boolean inHole, double range) {
        if (mc.world == null || miner == null) return null;
        BlockState state = mc.world.getBlockState(position);
        if (state.isReplaceable()) return null;
        if (state.getBlock().getHardness() == -1.0f) return null;
        double distance = Math.sqrt(miner.squaredDistanceTo(position.toCenterPos()));
        if (distance > range) return null;

        MineType type = MineType.NONE;
        if (position.equals(targetPos)) {
            type = MineType.BURROW;
        } else if (isCityPosition(position, targetPos)) {
            if (hasCityExposure(position, targetPos)) type = MineType.CITY;
        } else if (isFacePosition(position, targetPos)) {
            if (isAirOrReplaceable(position.up())) type = MineType.FACE;
        } else if (isCevPosition(position, targetPos)) {
            if (isAirOrReplaceable(position.up())) type = MineType.CEV;
        }

        if (type == MineType.NONE) {
            type = checkObstruction(position, targetPos, inHole);
        }

        double airExposure = calculateAirExposure(position);
        boolean crystalPlaceable = isCrystalPlaceableAfterBreak(position);
        double score = computeScore(state, type, airExposure, crystalPlaceable, distance, range);

        return new MineCandidate(position, state, type, score, airExposure, distance, crystalPlaceable);
    }

    private MineType checkObstruction(BlockPos position, BlockPos targetPos, boolean inHole) {
        if (inHole) {
            for (Vec3i h : HORIZONTAL) {
                BlockPos cityPos = targetPos.add(h);
                if (cityPos.equals(targetPos)) continue;
                if (!mc.world.getBlockState(cityPos).isReplaceable()) {
                    if (position.equals(cityPos.up())) return MineType.CITY_OBSTRUCTION;
                    if (position.equals(cityPos.add(h))) return MineType.CITY_OBSTRUCTION;
                    Vec3i perp1 = new Vec3i(h.getZ(), 0, h.getX());
                    Vec3i perp2 = new Vec3i(-h.getZ(), 0, -h.getX());
                    if (position.equals(cityPos.add(perp1)) || position.equals(cityPos.add(perp2))) return MineType.CITY_OBSTRUCTION;
                }
            }
        }

        for (Vec3i h : HORIZONTAL) {
            BlockPos facePos = targetPos.add(h).up();
            if (!mc.world.getBlockState(facePos).isReplaceable()) {
                if (position.equals(facePos.up())) return MineType.FACE_OBSTRUCTION;
            }
        }

        BlockPos topPos = targetPos.up(2);
        if (!mc.world.getBlockState(topPos).isReplaceable()) {
            if (position.equals(topPos.up())) return MineType.CEV_OBSTRUCTION;
        }

        return MineType.NONE;
    }

    private boolean hasCityExposure(BlockPos pos, BlockPos targetPos) {
        if (isAirOrReplaceable(pos.up())) return true;

        Vec3i away = new Vec3i(pos.getX() - targetPos.getX(), 0, pos.getZ() - targetPos.getZ());
        if (!away.equals(Vec3i.ZERO) && isAirOrReplaceable(pos.add(away))) return true;

        Vec3i perp1 = new Vec3i(away.getZ(), 0, away.getX());
        Vec3i perp2 = new Vec3i(-away.getZ(), 0, -away.getX());
        if (isAirOrReplaceable(pos.add(perp1)) || isAirOrReplaceable(pos.add(perp2))) return true;

        return false;
    }

    public Optional<MineCandidate> findBest(List<MineCandidate> candidates) {
        if (candidates == null || candidates.isEmpty()) return Optional.empty();
        for (MineType type : MineType.values()) {
            Optional<MineCandidate> best = candidates.stream()
                    .filter(c -> c.getType() == type)
                    .max(Comparator.comparingDouble(MineCandidate::getScore));
            if (best.isPresent()) return best;
        }
        return Optional.empty();
    }

    private double computeScore(BlockState state, MineType type, double airExposure, boolean crystalPlaceable, double distance, double range) {
        double score = 0.0;
        if (type == MineType.BURROW) {
            score += 4.0;
        } else if (type == MineType.CITY) {
            score += 3.0;
        } else if (type == MineType.FACE) {
            score += 2.0;
        } else if (type == MineType.CEV) {
            score += 1.0;
        } else if (type == MineType.CITY_OBSTRUCTION) {
            score += 0.5;
        } else if (type == MineType.FACE_OBSTRUCTION) {
            score += 0.4;
        } else if (type == MineType.CEV_OBSTRUCTION) {
            score += 0.3;
        } else {
            score += 0.05;
        }

        if (crystalPlaceable) score += 0.2;
        Block block = state.getBlock();
        if (block == Blocks.ENDER_CHEST) score += 0.6;
        if (block == Blocks.OBSIDIAN) score += 0.15;
        if (block == Blocks.RESPAWN_ANCHOR) score += 0.15;
        score += (airExposure / 6.0) * 0.25;
        score += (1.0 - (distance / range)) * 0.15;
        return score;
    }

    private boolean isCityPosition(BlockPos position, BlockPos targetPos) {
        if (position.getY() != targetPos.getY()) return false;
        for (Vec3i offset : HORIZONTAL) {
            if (targetPos.add(offset).equals(position)) return true;
        }
        return false;
    }

    private boolean isFacePosition(BlockPos position, BlockPos targetPos) {
        int yDiff = position.getY() - targetPos.getY();
        if (yDiff != 1) return false;
        BlockPos basePos = position.down(yDiff);
        for (Vec3i offset : HORIZONTAL) {
            if (targetPos.add(offset).equals(basePos)) return true;
        }
        return false;
    }

    private boolean isCevPosition(BlockPos position, BlockPos targetPos) {
        return position.equals(targetPos.up(2));
    }

    private boolean isAirOrReplaceable(BlockPos pos) {
        return mc.world.getBlockState(pos).isReplaceable();
    }

    private double calculateAirExposure(BlockPos position) {
        double exposure = 0.0;
        for (Vec3i offset : HORIZONTAL) {
            BlockPos neighbor = position.add(offset);
            if (isAirOrReplaceable(neighbor)) exposure += 1.0;
        }
        if (isAirOrReplaceable(position.up())) exposure += 1.0;
        if (isAirOrReplaceable(position.down())) exposure += 1.0;
        return exposure;
    }

    private boolean isCrystalPlaceableAfterBreak(BlockPos position) {
        BlockPos up = position.up();
        BlockPos upUp = up.up();
        boolean placeOnSelf = mc.world.getBlockState(position.down()).isFullCube(mc.world, position.down())
                && isAirOrReplaceable(up)
                && isAirOrReplaceable(upUp)
                && WorldUtils.isCrystalPlaceable(position);
        boolean placeOnTop = mc.world.getBlockState(position).isFullCube(mc.world, position)
                && isAirOrReplaceable(up)
                && isAirOrReplaceable(upUp)
                && WorldUtils.isCrystalPlaceable(up);
        return placeOnSelf || placeOnTop;
    }
}