 











package grim.modules.player;

import grim.event.PacketEvent;
import grim.game.MinecraftClient;
import grim.modules.Category;
import grim.modules.Module;
import grim.util.Timer;

import java.util.Locale;

public final class NoSignScreen extends Module {
    private final Timer checkTimer = new Timer();
    private int closedScreens;

    public NoSignScreen() {
        super("No Sign Screen", "Prevents the sign editing screen opening", Category.PLAYER);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        closeSignScreen();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        closedScreens = 0;
    }

    @Override
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !event.isIncoming()) {
            return;
        }
        String packetName = event.getPacketName().toLowerCase(Locale.ROOT);
        if (!packetName.contains("sign")) {
            return;
        }
        if (packetName.contains("open") || packetName.contains("edit") || packetName.contains("editor")) {
            event.cancel();
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !checkTimer.hasElapsed(100)) {
            return;
        }
        checkTimer.reset();
        closeSignScreen();
    }

    public boolean isSignScreen(Object screen) {
        if (screen == null) {
            return false;
        }
        String name = screen.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        String text = String.valueOf(screen).toLowerCase(Locale.ROOT);
        boolean sign = name.contains("sign") || text.contains("sign");
        boolean editor = name.contains("edit") || name.contains("screen")
                || text.contains("edit") || text.contains("editor");
        return sign && editor;
    }

    public int getClosedScreens() {
        return closedScreens;
    }

    private void closeSignScreen() {
        MinecraftClient client = MinecraftClient.getInstance();
        Object screen = client.getCurrentScreen();
        if (screen == null || !isSignScreen(screen)) {
            return;
        }
        client.setCurrentScreen(null);
        closedScreens++;
    }
}
