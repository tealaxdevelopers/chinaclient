 












package grim.modules.client;

import grim.event.PacketEvent;
import grim.game.MinecraftClient;
import grim.modules.Category;
import grim.modules.Module;

import java.util.Locale;

public final class AntiPacketKick extends Module {
    private static final int MAX_PAYLOAD_LENGTH = 1_048_576;

    private long blockedPackets;

    public AntiPacketKick() {
        super("Anti Packet Kick", "Prevents disconnects from invalid server packets", Category.CLIENT);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        blockedPackets = 0;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        blockedPackets = 0;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        blockedPackets = 0;
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || event.isCancelled() || !event.isIncoming()) {
            return;
        }
        String name = event.getPacketName().toLowerCase(Locale.ROOT);
        if (name.contains("kick") || name.contains("disconnect")) {
            event.cancel();
            blockedPackets++;
            return;
        }
        if ((name.contains("custompayload") || name.contains("pluginmessage"))
                && payloadSize(event.getPacket()) > MAX_PAYLOAD_LENGTH) {
            event.cancel();
            blockedPackets++;
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        
        if (MinecraftClient.getInstance().getWorld() == null && blockedPackets != 0) {
            blockedPackets = 0;
        }
    }

    private int payloadSize(Object packet) {
        if (packet == null) {
            return 0;
        }
        if (packet instanceof byte[] bytes) {
            return bytes.length;
        }
        if (packet instanceof CharSequence text) {
            return text.length();
        }
        try {
            String description = packet.toString();
            return description == null ? 0 : description.length();
        } catch (RuntimeException ignored) {
            return 0;
        }
    }

    public long getBlockedPackets() {
        return blockedPackets;
    }
}
