 












package grim.modules.player;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.PlayerInventory;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.ModeSetting;
import grim.settings.MultiSelectSetting;
import grim.util.Timer;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class LeverReplace extends Module {
    
    private final ModeSetting mode = new ModeSetting("Mode", "Instant", "Instant", "Legit");
    private final MultiSelectSetting allowedItems = new MultiSelectSetting("Allowed Items");
    private final ModeSetting blockToReplace = new ModeSetting("Block To Replace", "Cobweb", "Cobweb", "Obsidian", "Held Block");

    private final Timer actionTimer = new Timer();
    private final Map<BlockPos, Long> replacedAt = new HashMap<>();
    private BlockPos lastTarget;

    public LeverReplace() {
        super("Lever Replace", "Automatically replaces levers and buttons", Category.PLAYER);
        registerSettings(mode, allowedItems, blockToReplace);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        replacedAt.clear();
        lastTarget = null;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        replacedAt.clear();
        lastTarget = null;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getCurrentScreen() != null) {
            return;
        }
        long delay = mode.is("Instant") ? 100L : 300L;
        if (!actionTimer.hasElapsed(delay)) {
            return;
        }
        PlayerEntity player = client.getPlayer();
        World world = client.getWorld();
        if (player == null || world == null) {
            return;
        }
        BlockPos target = findLever(player, world);
        if (target == null) {
            lastTarget = null;
            return;
        }
        long now = System.currentTimeMillis();
        Long previous = replacedAt.get(target);
        if (previous != null && now - previous < 1500L) {
            return;
        }
        int slot = findReplacementSlot(player);
        if (slot < 0) {
            return;
        }
        actionTimer.reset();
        lastTarget = target;
        int previousSlot = player.getInventory().getSelectedSlot();
        player.getInventory().setSelectedSlot(slot);
        InteractionManager.getInstance().placeBlock(target, slot);
        if (previousSlot >= 0 && previousSlot < 9 && previousSlot != slot) {
            player.getInventory().setSelectedSlot(previousSlot);
        }
        replacedAt.put(target, now);
        if (replacedAt.size() > 32) {
            replacedAt.clear();
        }
    }

     
    public boolean isLeverOrButton(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        String path = state.getBlock().getPath();
        return path.equals("lever") || path.endsWith("_button") || path.contains("button");
    }

    public BlockPos getLastTarget() {
        return lastTarget;
    }

    private BlockPos findLever(PlayerEntity player, World world) {
        int px = (int) Math.floor(player.getPos().x);
        int py = (int) Math.floor(player.getPos().y);
        int pz = (int) Math.floor(player.getPos().z);
        BlockPos closest = null;
        double best = Double.MAX_VALUE;
        for (int x = -4; x <= 4; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -4; z <= 4; z++) {
                    BlockPos pos = new BlockPos(px + x, py + y, pz + z);
                    if (!isLeverOrButton(world.getBlockState(pos))) {
                        continue;
                    }
                    double distance = player.getPos().squaredDistanceTo(pos.center());
                    if (distance < best) {
                        best = distance;
                        closest = pos;
                    }
                }
            }
        }
        return closest;
    }

    private int findReplacementSlot(PlayerEntity player) {
        PlayerInventory inventory = player.getInventory();
        int selected = inventory.getSelectedSlot();
        ItemStack held = player.getMainHandStack();
        if (blockToReplace.is("Held Block")) {
            if (isUsableReplacement(held)) {
                return selected;
            }
            for (int slot = 0; slot < 9; slot++) {
                ItemStack stack = inventory.getStack(slot);
                if (isUsableReplacement(stack)) {
                    return slot;
                }
            }
            return -1;
        }
        String wanted = blockToReplace.is("Obsidian") ? "obsidian" : "cobweb";
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (!stack.isEmpty() && stack.is(wanted) && isAllowed(stack)) {
                return slot;
            }
        }
        return -1;
    }

    private boolean isUsableReplacement(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.isBlockItem() && isAllowed(stack);
    }

    private boolean isAllowed(ItemStack stack) {
        if (allowedItems.getSelected().isEmpty()) {
            return true;
        }
        String path = normalize(stack.getItemId().path());
        for (String allowed : allowedItems.getSelected()) {
            if (normalize(allowed).equals(path)) {
                return true;
            }
        }
        return false;
    }

    private String normalize(String identifier) {
        if (identifier == null) {
            return "";
        }
        String value = identifier.toLowerCase(Locale.ROOT);
        int colon = value.indexOf(':');
        return colon >= 0 ? value.substring(colon + 1) : value;
    }
}
