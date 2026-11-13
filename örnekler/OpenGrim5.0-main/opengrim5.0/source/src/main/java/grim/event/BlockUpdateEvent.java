package grim.event;

import grim.game.BlockPos;
import grim.game.BlockState;

public class BlockUpdateEvent {
    private final BlockPos pos;
    private final BlockState state;

    public BlockUpdateEvent(BlockPos pos, BlockState state) {
        this.pos = pos;
        this.state = state;
    }

    public BlockPos getPos() {
        return pos;
    }

    public BlockState getState() {
        return state;
    }
}
