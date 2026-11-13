 












package grim.modules.player;

import grim.event.PacketEvent;
import grim.game.BlockHit;
import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.InteractionManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.util.Timer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class GhostHand extends Module {
    private static final double REACH = 4.5;
    private static final Set<String> CONTAINERS = Set.of(
            "chest", "trapped_chest", "ender_chest", "barrel", "hopper", "dispenser",
            "dropper", "furnace", "blast_furnace", "smoker", "brewing_stand",
            "enchanting_table", "anvil", "chipped_anvil", "damaged_anvil", "beacon",
            "crafting_table", "cartography_table", "fletching_table", "grindstone",
            "loom", "smithing_table", "stonecutter", "lectern");

    private final Set<BlockPos> opened = new HashSet<>();
    private final Timer interactionTimer = new Timer();
    private BlockPos lastTarget;

    public GhostHand() {
        super("Ghost Hand", "Allows opening containers through walls", Category.PLAYER);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        opened.clear();
        lastTarget = null;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        opened.clear();
        lastTarget = null;
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !event.isOutgoing()) {
            return;
        }
        String packetName = event.getPacketName().toLowerCase(Locale.ROOT);
        if (!packetName.contains("interact") && !packetName.contains("useitem")) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        World world = client.getWorld();
        if (player == null || world == null) {
            return;
        }
        BlockPos target = findTarget(event.getPacket());
        if (target == null || !canReachThroughWalls(player, world, target)) {
            return;
        }
        if (target.equals(lastTarget) && !interactionTimer.hasElapsed(150)) {
            return;
        }
        event.cancel();
        lastTarget = target;
        interactionTimer.reset();
        int slot = player.getInventory().getSelectedSlot();
        InteractionManager.getInstance().useItemOnBlock(target, player.getMainHandStack(), slot);
        opened.add(target);
        if (opened.size() > 32) {
            opened.clear();
        }
    }

     
    public boolean canReachThroughWalls(PlayerEntity player, World world, BlockPos pos) {
        if (player == null || world == null || pos == null) {
            return false;
        }
        if (player.getEyePos().distanceTo(pos.center()) > REACH) {
            return false;
        }
        BlockState state = world.getBlockState(pos);
        if (!isContainer(state)) {
            return false;
        }
        BlockHit hit = world.raycast(player.getEyePos(), pos.center(), 0.2);
        return !hit.isEmpty() && !pos.equals(hit.pos());
    }

     
    public boolean isContainer(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        String path = state.getBlock().getPath();
        return CONTAINERS.contains(path) || path.endsWith("shulker_box");
    }

    public Set<BlockPos> getOpenedBlocks() {
        return Set.copyOf(opened);
    }

    private BlockPos findTarget(Object packet) {
        if (packet == null) {
            return null;
        }
        Class<?> type = packet.getClass();
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !field.trySetAccessible()) {
                    continue;
                }
                try {
                    Object value = field.get(packet);
                    if (value instanceof BlockPos pos) {
                        return pos;
                    }
                    if (value instanceof BlockHit hit) {
                        return hit.pos();
                    }
                    Class<?> fieldType = field.getType();
                    if (fieldType.getSimpleName().contains("BlockHitResult") && value != null) {
                        Method method = fieldType.getMethod("getBlockPos");
                        Object result = method.invoke(value);
                        if (result instanceof BlockPos pos) {
                            return pos;
                        }
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    
                }
            }
            type = type.getSuperclass();
        }
        return null;
    }
}
