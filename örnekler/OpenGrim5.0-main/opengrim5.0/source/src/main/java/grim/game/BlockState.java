package grim.game;

public final class BlockState {
    private final Block block;

    public BlockState(Block block) {
        this.block = block;
    }

    public Block getBlock() {
        return block;
    }

    public boolean isAir() {
        return block == Blocks.AIR;
    }

    public boolean isOf(Block other) {
        return block == other;
    }

    public boolean is(Block other) {
        return block == other;
    }

    public boolean isSolid() {
        return !isAir() && block != Blocks.WATER && block != Blocks.LAVA && block != Blocks.FIRE && block != Blocks.SOUL_FIRE;
    }

    public boolean isReplaceable() {
        return isAir() || block == Blocks.WATER || block == Blocks.LAVA;
    }

    public boolean isLiquid() {
        return block == Blocks.WATER || block == Blocks.LAVA;
    }

    public Identifier getBlockId() {
        return block.getId();
    }

    @Override
    public String toString() {
        return block.getId().toString();
    }
}
