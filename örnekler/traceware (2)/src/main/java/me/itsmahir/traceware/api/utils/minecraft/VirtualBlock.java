package me.itsmahir.traceware.api.utils.minecraft;

import lombok.Getter;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

@Getter
public class VirtualBlock {
    private final BlockPos pos;
    private final BlockState state;
    private final long timestamp;
    private final int ticksToLive;

    public VirtualBlock(BlockPos pos, BlockState state, int ticksToLive) {
        this.pos = pos;
        this.state = state;
        this.timestamp = System.currentTimeMillis();
        this.ticksToLive = ticksToLive;
    }

    public boolean isExpired(long currentTime, int ticksPassed) {
        return ticksPassed >= ticksToLive;
    }
}
