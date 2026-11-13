 











package grim.modules.player;

import grim.event.PacketEvent;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.BoolSetting;

import java.util.Locale;

public final class NoSwing extends Module {
    
    private final BoolSetting both = new BoolSetting("Both", false);
    private final BoolSetting client = new BoolSetting("Client", true);

    private int suppressedPackets;
    private long lastSuppressed;

    public NoSwing() {
        super("No Swing", "Disables the player's swing animation", Category.PLAYER);
        registerSettings(both, client);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        suppressedPackets = 0;
        lastSuppressed = 0L;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        suppressedPackets = 0;
        lastSuppressed = 0L;
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !event.isOutgoing() || !shouldCancelSwingPacket()) {
            return;
        }
        String packetName = event.getPacketName().toLowerCase(Locale.ROOT);
        if (!packetName.contains("swing") && !packetName.contains("animation")) {
            return;
        }
        event.cancel();
        suppressedPackets++;
        lastSuppressed = System.currentTimeMillis();
    }

     
    public boolean shouldHideAnimation() {
        return isEnabled() && (client.get() || both.get());
    }

     
    public boolean shouldCancelSwingPacket() {
        return isEnabled() && both.get();
    }

    public int getSuppressedPackets() {
        return suppressedPackets;
    }

    public long getLastSuppressed() {
        return lastSuppressed;
    }
}
