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

    public boolean attack(Entity entity) {
        return entity != null && entity.isAlive();
    }

    public boolean attackEntity(Entity entity) {
        return attack(entity);
    }

    public boolean interactEntity(Entity entity, boolean mainHand) {
        return entity != null && entity.isAlive();
    }

    public boolean useItem(ItemStack stack, int hotbarSlot) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ClientPlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null) {
            player.startUsingItem();
        }
        return true;
    }

    public void startUsingItem(ItemStack stack) {
        ClientPlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && stack != null && !stack.isEmpty()) {
            player.startUsingItem();
        }
    }

    public void stopUsingItem() {
        ClientPlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null) {
            player.stopUsingItem();
        }
    }

    public boolean startBreaking(BlockPos pos) {
        return pos != null;
    }

    public void stopBreaking(BlockPos pos) {
    }

    public void setSelectedSlot(int slot) {
        MinecraftClient.getInstance().getPlayer().setSelectedSlot(slot);
    }

    public void clickSlot(int slot, int button, boolean shift) {
        ClientPlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && slot >= 0) {
            player.getInventory().setSelectedSlot(slot < 9 ? slot : player.getInventory().getSelectedSlot());
        }
    }

    public void swingHand(boolean mainHand) {
    }
}
