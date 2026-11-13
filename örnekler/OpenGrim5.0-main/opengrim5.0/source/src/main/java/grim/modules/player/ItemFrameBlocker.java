 












package grim.modules.player;

import grim.event.PacketEvent;
import grim.game.Entity;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.ModeSetting;
import grim.settings.MultiSelectIntSetting;
import grim.util.RotationUtil;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class ItemFrameBlocker extends Module {
    
    private final MultiSelectIntSetting slots = new MultiSelectIntSetting("Slots");
    private final ModeSetting mode = new ModeSetting("Mode", "All Items", "All Items", "Only Weapons", "Specified Slots");

    public ItemFrameBlocker() {
        super("Item Frame Blocker", "Prevents placing items into item frames", Category.PLAYER);
        registerSettings(slots, mode);
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !event.isOutgoing()) {
            return;
        }
        String packetName = event.getPacketName().toLowerCase(Locale.ROOT);
        if (!packetName.contains("interact") && !packetName.contains("useentity") && !packetName.contains("attackentity")) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        World world = client.getWorld();
        if (player == null || world == null) {
            return;
        }
        int entityId = findEntityId(event.getPacket(), world);
        Entity target = entityId >= 0 ? world.getEntityById(entityId) : null;
        if (target == null) {
            target = findLookedAtEntity(player, world);
        }
        if (target == null || !isItemFrame(target)) {
            return;
        }
        if (shouldBlock(player)) {
            event.cancel();
        }
    }

     
    public boolean isItemFrame(Entity entity) {
        if (entity == null) {
            return false;
        }
        String name = entity.getName() == null ? "" : entity.getName().toLowerCase(Locale.ROOT);
        return name.contains("item_frame") || name.contains("glow_item_frame")
                || name.contains("item frame") || name.contains("item-frame");
    }

    public boolean shouldBlock(PlayerEntity player) {
        if (player == null) {
            return false;
        }
        ItemStack held = player.getMainHandStack();
        if (held.isEmpty()) {
            return false;
        }
        if (mode.is("All Items")) {
            return true;
        }
        if (mode.is("Only Weapons")) {
            return isWeapon(held);
        }
        if (mode.is("Specified Slots")) {
            return isSpecifiedSlot(player.getInventory().getSelectedSlot());
        }
        return false;
    }

    public boolean isSpecifiedSlot(int slot) {
        return selectedSlots().contains(slot);
    }

    private boolean isWeapon(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        String path = stack.getItemId().path();
        return stack.isSword() || stack.isAxe() || stack.isTrident() || stack.isMace()
                || stack.isSpear() || stack.isBow() || stack.isCrossbow()
                || path.endsWith("_sword") || path.endsWith("_axe");
    }

    private Entity findLookedAtEntity(PlayerEntity player, World world) {
        Vec3d eye = player.getEyePos();
        Vec3d look = RotationUtil.lookVector(player.getYaw(), player.getPitch()).normalize();
        Entity closest = null;
        double best = 9.0;
        for (Entity entity : world.getEntities()) {
            if (entity == player || !entity.isAlive()) {
                continue;
            }
            if (!isItemFrame(entity)) {
                continue;
            }
            double distance = entity.getPos().squaredDistanceTo(player.getPos());
            if (distance > best) {
                continue;
            }
            Vec3d delta = entity.getPos().add(0.0, 0.75, 0.0).subtract(eye);
            if (delta.length() < 0.01 || look.dot(delta.normalize()) < 0.5) {
                continue;
            }
            best = distance;
            closest = entity;
        }
        return closest;
    }

    private int findEntityId(Object packet, World world) {
        if (packet == null) {
            return -1;
        }
        Class<?> type = packet.getClass();
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !field.trySetAccessible()) {
                    continue;
                }
                try {
                    Object value = field.get(packet);
                    if (value instanceof Entity entity) {
                        return entity.getId();
                    }
                    if (field.getType() == int.class || field.getType() == Integer.class) {
                        int candidate = ((Number) value).intValue();
                        if (world.getEntityById(candidate) != null) {
                            return candidate;
                        }
                    }
                } catch (IllegalAccessException | RuntimeException ignored) {
                    
                }
            }
            type = type.getSuperclass();
        }
        return -1;
    }

    private Set<Integer> selectedSlots() {
        Set<Integer> result = new HashSet<>();
        Class<?> type = slots.getClass();
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !field.trySetAccessible()) {
                    continue;
                }
                try {
                    collectSlots(field.get(slots), result);
                } catch (IllegalAccessException | RuntimeException ignored) {
                    
                }
            }
            type = type.getSuperclass();
        }
        return result;
    }

    private void collectSlots(Object value, Set<Integer> out) {
        if (value instanceof int[] array) {
            for (int slot : array) {
                out.add(slot);
            }
        } else if (value instanceof boolean[] flags) {
            for (int index = 0; index < flags.length; index++) {
                if (flags[index]) {
                    out.add(index);
                }
            }
        } else if (value instanceof Collection<?> collection) {
            for (Object element : collection) {
                if (element instanceof Number number) {
                    out.add(number.intValue());
                } else if (element instanceof String text) {
                    try {
                        out.add(Integer.parseInt(text.trim()));
                    } catch (NumberFormatException ignored) {
                        
                    }
                }
            }
        } else if (value instanceof Number number) {
            out.add(number.intValue());
        }
    }
}
