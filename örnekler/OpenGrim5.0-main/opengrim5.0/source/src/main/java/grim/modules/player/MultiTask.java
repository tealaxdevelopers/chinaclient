 











package grim.modules.player;

import grim.event.PacketEvent;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.util.Timer;

import java.util.Locale;

public final class MultiTask extends Module {
    private static final int MAX_OFFHAND_REARMS = 4;

    private final Timer useTimer = new Timer();
    private int offhandRearms;
    private long lastDualAction;
    private boolean dualUsing;

    public MultiTask() {
        super("Multi Task", "Allows using multiple items simultaneously", Category.PLAYER);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        resetState();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        resetState();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            resetState();
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        if (player == null) {
            resetState();
            return;
        }
        ItemStack main = player.getMainHandStack();
        ItemStack off = player.getOffHandStack();
        if (!player.isUsingItem() || !isDualUseItem(main) || !isDualUseItem(off)) {
            if (!player.isUsingItem()) {
                resetState();
            }
            return;
        }
        if (offhandRearms >= MAX_OFFHAND_REARMS || !useTimer.hasElapsed(250)) {
            return;
        }
        useTimer.reset();
        InteractionManager.getInstance().useItem(off, 40);
        offhandRearms++;
        dualUsing = true;
        lastDualAction = System.currentTimeMillis();
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !event.isOutgoing()) {
            return;
        }
        String name = event.getPacketName().toLowerCase(Locale.ROOT);
        if (!name.contains("attack") && !name.contains("interact") && !name.contains("use")) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player != null && player.isUsingItem() && dualUsing) {
            lastDualAction = System.currentTimeMillis();
        }
    }

     
    public boolean isMultiTasking() {
        return isEnabled() && dualUsing;
    }

    public int getOffhandRearms() {
        return offhandRearms;
    }

    public long getLastDualAction() {
        return lastDualAction;
    }

    private boolean isDualUseItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.isShield() || stack.isPotion() || stack.isFood()
                || stack.isBow() || stack.isCrossbow() || stack.isTrident()
                || stack.isGapple();
    }

    private void resetState() {
        offhandRearms = 0;
        dualUsing = false;
    }
}
