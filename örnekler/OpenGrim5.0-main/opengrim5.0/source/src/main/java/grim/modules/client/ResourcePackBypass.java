 













package grim.modules.client;

import grim.event.PacketEvent;
import grim.game.MinecraftClient;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.ModeSetting;
import grim.settings.TextSetting;
import grim.util.Timer;

import java.util.Locale;

public final class ResourcePackBypass extends Module {
    
    private final TextSetting servers = new TextSetting("Servers", "anarchia.gg"); 
    private final ModeSetting mode = new ModeSetting("Mode", "Specific Servers", "Enable For All", "Specific Servers"); 

    private static final long SERVER_REFRESH_MS = 250L;

    private final Timer refreshTimer = new Timer();
    private boolean active;
    private long bypassedPacks;

    public ResourcePackBypass() {
        super("Resource Pack Bypass", "Bypasses mandatory server resource packs", Category.CLIENT);
        registerSettings(servers, mode);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        active = shouldBypassCurrentServer();
        refreshTimer.reset();
        bypassedPacks = 0;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        active = false;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        active = false;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            active = false;
            return;
        }
        if (refreshTimer.hasElapsed(SERVER_REFRESH_MS)) {
            refreshTimer.reset();
            active = shouldBypassCurrentServer();
        }
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || event.isCancelled() || !event.isIncoming() || !active) {
            return;
        }
        String name = event.getPacketName().toLowerCase(Locale.ROOT);
        if (name.contains("resourcepack") || name.contains("resource_pack")) {
            event.cancel();
            bypassedPacks++;
        }
    }

    public boolean isBypassing() {
        return isEnabled() && active;
    }

    public long getBypassedPacks() {
        return bypassedPacks;
    }

    private boolean shouldBypassCurrentServer() {
        if (mode.is("Enable For All")) {
            return true;
        }
        String server = normalize(MinecraftClient.getInstance().getServerAddress());
        if (server.isEmpty() || server.equals("singleplayer")) {
            return false;
        }
        String configured = servers.get();
        if (configured == null || configured.isBlank()) {
            return false;
        }
        for (String entry : configured.split("[,;\\s]+")) {
            String candidate = normalize(entry);
            if (candidate.isEmpty()) {
                continue;
            }
            if (server.equals(candidate) || server.endsWith("." + candidate) || server.contains(candidate)) {
                return true;
            }
        }
        return false;
    }

    private String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String value = raw.trim().toLowerCase(Locale.ROOT);
        if (value.startsWith("*.")) {
            value = value.substring(2);
        }
        int scheme = value.indexOf("://");
        if (scheme >= 0) {
            value = value.substring(scheme + 3);
        }
        int slash = value.indexOf('/');
        if (slash >= 0) {
            value = value.substring(0, slash);
        }
        int colon = value.lastIndexOf(':');
        if (colon > 0 && value.indexOf(':') == colon) {
            value = value.substring(0, colon);
        }
        return value;
    }
}
