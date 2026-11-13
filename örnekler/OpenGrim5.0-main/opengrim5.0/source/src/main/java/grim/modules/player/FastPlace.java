 












package grim.modules.player;

import grim.event.PacketEvent;
import grim.game.BlockHit;
import grim.game.BlockPos;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.MultiSelectIntSetting;
import grim.settings.MultiSelectSetting;
import grim.settings.RangeSetting;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.Collection;
import java.util.Locale;

public final class FastPlace extends Module {
    
    private final BoolSetting blocks = new BoolSetting("Blocks", true);
    private final BoolSetting items = new BoolSetting("Items", false);
    private final BoolSetting onlyForSlots = new BoolSetting("Only For Slots", false);
    private final MultiSelectSetting validBlocks = new MultiSelectSetting("Valid Blocks");
    private final BoolSetting onlyForValidBlocks = new BoolSetting("Only For Valid Blocks", false);
    private final MultiSelectIntSetting slots = new MultiSelectIntSetting("Slots");
    private final RangeSetting rightClickDelay = new RangeSetting("Right Click Delay", 0.0, 4.0, 1.0);
    private final BoolSetting onlyIfYouCanPlace = new BoolSetting("Only If You Can Place", false);

    private final Timer useTimer = new Timer();
    private boolean ready;

    public FastPlace() {
        super("Fast Place", "Removes the right-click placement delay", Category.PLAYER);
        registerSettings(blocks, items, onlyForSlots, validBlocks, onlyForValidBlocks, slots, rightClickDelay, onlyIfYouCanPlace);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        useTimer.reset();
        ready = true;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        ready = false;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        ready = false;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            ready = false;
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        if (player == null || client.getWorld() == null) {
            ready = false;
            return;
        }
        ItemStack held = heldStack(player);
        if (held.isEmpty()) {
            ready = false;
            return;
        }
        boolean block = held.isBlockItem();
        boolean item = !block;
        if (block && !blocks.get()) {
            ready = false;
            return;
        }
        if (item && !items.get()) {
            ready = false;
            return;
        }
        if (onlyForValidBlocks.get() && block && !validBlock(held)) {
            ready = false;
            return;
        }
        int selected = player.getInventory().getSelectedSlot();
        if (onlyForSlots.get() && (selected < 0 || selected > 8)) {
            ready = false;
            return;
        }
        if (onlyIfYouCanPlace.get() && block && !canPlace(player)) {
            ready = false;
            return;
        }
        ready = useTimer.hasElapsed(delayMillis());
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || event == null || !event.isOutgoing()) {
            return;
        }
        String name = event.getPacketName() == null ? "" : event.getPacketName().toLowerCase(Locale.ROOT);
        if (name.contains("interact") || name.contains("useitem") || name.contains("place")) {
            markRightClick();
        }
    }

     
    public boolean canRightClickNow() {
        return isEnabled() && ready;
    }

    public void markRightClick() {
        useTimer.reset();
        ready = false;
    }

    private ItemStack heldStack(PlayerEntity player) {
        ItemStack selected = player.getInventory().getStack(player.getInventory().getSelectedSlot());
        return selected.isEmpty() ? player.getMainHandStack() : selected;
    }

    private boolean validBlock(ItemStack stack) {
        Collection<String> allowed = validBlocks.getSelected();
        if (allowed.isEmpty()) {
            return true;
        }
        String path = stack.getItemId().path();
        for (String option : allowed) {
            String normalized = option == null ? "" : option.toLowerCase(Locale.ROOT);
            int colon = normalized.indexOf(':');
            if (colon >= 0) {
                normalized = normalized.substring(colon + 1);
            }
            if (normalized.equals(path)) {
                return true;
            }
        }
        return false;
    }

    private boolean canPlace(PlayerEntity player) {
        MinecraftClient client = MinecraftClient.getInstance();
        Vec3d eye = player.getEyePos();
        Vec3d direction = RotationUtil.lookVector(player.getYaw(), player.getPitch());
        Vec3d end = eye.add(direction.multiply(4.5));
        BlockHit hit = client.getWorld().raycast(eye, end, 0.05);
        if (hit.isEmpty() || hit.pos() == null || hit.hitPos() == null) {
            return false;
        }
        BlockPos pos = hit.pos();
        Vec3d point = hit.hitPos();
        double dx = point.x - (pos.x() + 0.5);
        double dy = point.y - (pos.y() + 0.5);
        double dz = point.z - (pos.z() + 0.5);
        BlockPos target;
        if (Math.abs(dx) >= Math.abs(dy) && Math.abs(dx) >= Math.abs(dz)) {
            target = pos.add(dx >= 0.0 ? 1 : -1, 0, 0);
        } else if (Math.abs(dy) >= Math.abs(dx) && Math.abs(dy) >= Math.abs(dz)) {
            target = pos.add(0, dy >= 0.0 ? 1 : -1, 0);
        } else {
            target = pos.add(0, 0, dz >= 0.0 ? 1 : -1);
        }
        return client.getWorld().getBlockState(target).isReplaceable();
    }

    private long delayMillis() {
        double ticks = Math.max(0.0, rightClickDelay.getLow());
        return Math.max(0L, Math.round(ticks * 50.0));
    }
}
