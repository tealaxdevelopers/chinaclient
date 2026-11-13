 












package grim.modules.player;

import grim.event.PacketEvent;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.MultiSelectIntSetting;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class SlotLock extends Module {
    
    private final MultiSelectIntSetting lockedSlots = new MultiSelectIntSetting("Locked Slots");

    private Set<Integer> cachedSlots = Set.of();
    private long cacheTime;
    private int blockedActions;

    public SlotLock() {
        super("Slot Lock", "Prevents dropping items from selected slots", Category.PLAYER);
        registerSettings(lockedSlots);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        cachedSlots = Set.of();
        cacheTime = 0L;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        cachedSlots = Set.of();
        cacheTime = 0L;
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !event.isOutgoing()) {
            return;
        }
        String packetName = event.getPacketName().toLowerCase(Locale.ROOT);
        Object packet = event.getPacket();
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        if (packetName.contains("drop") || (packetName.contains("action") && isDropAction(packet))) {
            if (isSlotLocked(player.getInventory().getSelectedSlot())) {
                event.cancel();
                blockedActions++;
            }
            return;
        }
        if (packetName.contains("click") || packetName.contains("container")) {
            if (!isThrowAction(packet)) {
                return;
            }
            int slot = findSlot(packet);
            if (isSlotLocked(slot)) {
                event.cancel();
                blockedActions++;
            }
        }
    }

     
    public boolean isSlotLocked(int slot) {
        if (!isEnabled() || slot < 0) {
            return false;
        }
        Set<Integer> selected = selectedSlots();
        if (selected.isEmpty()) {
            return false;
        }
        if (selected.contains(slot)) {
            return true;
        }
        return slot >= 36 && slot <= 44 && selected.contains(slot - 36);
    }

    public int getBlockedActions() {
        return blockedActions;
    }

    private boolean isDropAction(Object packet) {
        return containsToken(packet, "drop");
    }

    private boolean isThrowAction(Object packet) {
        return containsToken(packet, "throw") || containsToken(packet, "drop");
    }

    private boolean containsToken(Object packet, String token) {
        if (packet == null) {
            return false;
        }
        Class<?> type = packet.getClass();
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !field.trySetAccessible()) {
                    continue;
                }
                try {
                    Object value = field.get(packet);
                    if (value instanceof Enum<?> constant
                            && constant.name().toLowerCase(Locale.ROOT).contains(token)) {
                        return true;
                    }
                    if (value instanceof String text
                            && text.toLowerCase(Locale.ROOT).contains(token)) {
                        return true;
                    }
                } catch (IllegalAccessException | RuntimeException ignored) {
                    
                }
            }
            type = type.getSuperclass();
        }
        return false;
    }

    private int findSlot(Object packet) {
        if (packet == null) {
            return -1;
        }
        int fallback = -1;
        Class<?> type = packet.getClass();
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !field.trySetAccessible()) {
                    continue;
                }
                Class<?> fieldType = field.getType();
                if (fieldType != int.class && fieldType != short.class && fieldType != byte.class
                        && fieldType != Integer.class && fieldType != Short.class && fieldType != Byte.class) {
                    continue;
                }
                try {
                    int value = ((Number) field.get(packet)).intValue();
                    if (field.getName().toLowerCase(Locale.ROOT).contains("slot")) {
                        return value;
                    }
                    if (value >= -1 && value <= 45) {
                        fallback = value;
                    }
                } catch (IllegalAccessException | RuntimeException ignored) {
                    
                }
            }
            type = type.getSuperclass();
        }
        return fallback;
    }

    private Set<Integer> selectedSlots() {
        long now = System.currentTimeMillis();
        if (now - cacheTime < 1000L) {
            return cachedSlots;
        }
        Set<Integer> result = new HashSet<>();
        Class<?> type = lockedSlots.getClass();
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !field.trySetAccessible()) {
                    continue;
                }
                try {
                    collectSlots(field.get(lockedSlots), result);
                } catch (IllegalAccessException | RuntimeException ignored) {
                    
                }
            }
            type = type.getSuperclass();
        }
        cachedSlots = Set.copyOf(result);
        cacheTime = now;
        return cachedSlots;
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
