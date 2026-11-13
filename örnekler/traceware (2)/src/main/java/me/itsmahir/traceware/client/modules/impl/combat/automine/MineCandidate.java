package me.itsmahir.traceware.client.modules.impl.combat.automine;

import lombok.Getter;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

@Getter
public class MineCandidate {

    private final BlockPos position;
    private final BlockState state;
    private final MineType type;
    private final double score;
    private final double airExposure;
    private final double distance;
    private final boolean crystalPlaceable;

    public MineCandidate(BlockPos position, BlockState state, MineType type, double score, double airExposure, double distance, boolean crystalPlaceable) {
        this.position = position;
        this.state = state;
        this.type = type;
        this.score = score;
        this.airExposure = airExposure;
        this.distance = distance;
        this.crystalPlaceable = crystalPlaceable;
    }

}