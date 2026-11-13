 











package grim.modules.player;

import grim.event.PacketEvent;
import grim.game.Entity;
import grim.game.Identifier;
import grim.game.LivingEntity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.ModeSetting;
import grim.settings.SliderSetting;
import grim.settings.TextSetting;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class HitSounds extends Module {
    
    private final ModeSetting volume = new ModeSetting("Volume", "Custom", "Synchronized", "Custom");
    private final SliderSetting soundVolume = new SliderSetting("Sound Volume", 50.0, 0.0, 100.0, 1.0);
    private final TextSetting soundURL = new TextSetting("Sound URL", "");
    private final BoolSetting cancelOriginalSound = new BoolSetting("Cancel Original Sound", true);
    private final ModeSetting hitSound = new ModeSetting("Hit Sound", "One", "Custom", "One", "Two", "Three", "Four", "Five", "Six");

    private final Map<UUID, Float> previousHealth = new HashMap<>();
    private final Map<UUID, Integer> previousHurtTime = new HashMap<>();
    private final Deque<String> pendingSounds = new ArrayDeque<>();
    private final Timer scanTimer = new Timer();

    public HitSounds() {
        super("Hit Sounds", "Plays a sound after successful hits", Category.PLAYER);
        registerSettings(volume, soundVolume, soundURL, cancelOriginalSound, hitSound);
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
        if (!isEnabled() || !scanTimer.hasElapsed(50)) {
            return;
        }
        scanTimer.reset();
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        World world = client.getWorld();
        if (player == null || world == null) {
            return;
        }
        for (Entity entity : world.getEntities()) {
            if (entity == player || !(entity instanceof LivingEntity living) || !living.isAlive()) {
                continue;
            }
            if (entity.getPos().squaredDistanceTo(player.getPos()) > 25.0) {
                previousHealth.remove(entity.getUuid());
                previousHurtTime.remove(entity.getUuid());
                continue;
            }
            Float oldHealth = previousHealth.put(entity.getUuid(), living.getHealth());
            Integer oldHurt = previousHurtTime.put(entity.getUuid(), living.getHurtTime());
            boolean lostHealth = oldHealth != null && living.getHealth() < oldHealth - 0.01f;
            boolean startedHurting = oldHurt != null && oldHurt == 0 && living.getHurtTime() > 0;
            if ((lostHealth || startedHurting) && isLookingAt(player, entity)) {
                queueHitSound();
            }
        }
        if (previousHealth.size() > 128) {
            previousHealth.clear();
            previousHurtTime.clear();
        }
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !event.isIncoming() || !cancelOriginalSound.get()) {
            return;
        }
        String packetName = event.getPacketName().toLowerCase(Locale.ROOT);
        if (!packetName.contains("sound")) {
            return;
        }
        String identifier = findSoundIdentifier(event.getPacket());
        if (identifier != null && shouldCancelOriginalSound(identifier)) {
            event.cancel();
        }
    }

     
    public boolean shouldCancelOriginalSound(String identifier) {
        if (!isEnabled() || !cancelOriginalSound.get() || identifier == null) {
            return false;
        }
        String id = identifier.toLowerCase(Locale.ROOT);
        return id.contains("entity.player.hurt")
                || id.contains("entity.generic.hurt")
                || id.contains("entity.player.attack");
    }

     
    public String resolveSoundIdentifier() {
        if (hitSound.is("Custom")) {
            String url = soundURL.get();
            return url == null || url.isBlank() ? "minecraft:entity.player.attack.strong" : url.trim();
        }
        return switch (hitSound.get()) {
            case "Two" -> "minecraft:entity.player.attack.knockback";
            case "Three" -> "minecraft:entity.player.attack.sweep";
            case "Four" -> "minecraft:entity.player.hurt";
            case "Five" -> "minecraft:entity.generic.hurt";
            case "Six" -> "minecraft:entity.player.hurt_on_fire";
            default -> "minecraft:entity.player.attack.strong";
        };
    }

    public float getVolume() {
        return (float) (soundVolume.get() / 100.0);
    }

    public boolean isSynchronizedVolume() {
        return volume.is("Synchronized");
    }

    public String peekPendingSound() {
        return pendingSounds.peekFirst();
    }

    public String pollPendingSound() {
        return pendingSounds.pollFirst();
    }

    private void queueHitSound() {
        String identifier = resolveSoundIdentifier();
        if (identifier == null || identifier.isBlank()) {
            return;
        }
        pendingSounds.addLast(identifier);
        while (pendingSounds.size() > 8) {
            pendingSounds.removeFirst();
        }
    }

    private boolean isLookingAt(PlayerEntity player, Entity entity) {
        Vec3d toEntity = entity.getEyePos().subtract(player.getEyePos());
        if (toEntity.length() < 0.01) {
            return true;
        }
        Vec3d look = RotationUtil.lookVector(player.getYaw(), player.getPitch()).normalize();
        return look.dot(toEntity.normalize()) > 0.5;
    }

    private String findSoundIdentifier(Object packet) {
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
                    if (value instanceof Identifier identifier) {
                        return identifier.toString();
                    }
                    if (value instanceof String text && text.contains(":")) {
                        return text;
                    }
                    if (value != null) {
                        String simpleName = value.getClass().getSimpleName();
                        if (simpleName.contains("Sound") || simpleName.contains("RegistryEntry")) {
                            String text = value.toString();
                            if (text.contains(":")) {
                                return text;
                            }
                        }
                    }
                } catch (IllegalAccessException | RuntimeException ignored) {
                    
                }
            }
            type = type.getSuperclass();
        }
        return null;
    }

    private void resetState() {
        previousHealth.clear();
        previousHurtTime.clear();
        pendingSounds.clear();
    }
}
