package grim.game;

 
public final class InteractionManager {
    private static final InteractionManager INSTANCE = new InteractionManager();

    private InteractionManager() {
    }

    public static InteractionManager getInstance() {
        return INSTANCE;
    }

    public boolean placeBlock(BlockPos pos, int hotbarSlot) {
        return true;
    }

    public boolean breakBlock(BlockPos pos) {
        return true;
    }

    public boolean useItemOnBlock(BlockPos pos, ItemStack stack, int hotbarSlot) {
        return true;
    }

    public void swingHand(boolean mainHand) {
    }
}
