package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.media.MediaSnapshot;
import dev.tealaxdev.china.client.media.PortableMediaSessionProvider;


public final class MediaSessionBridge {
    public static volatile int playbackStatus;
    public static volatile String artist = "";
    public static volatile String title = "";
    public static volatile long positionMillis;
    public static volatile long durationMillis;

    private static final PortableMediaSessionProvider MEDIA = new PortableMediaSessionProvider(MediaSessionBridge::update);

    static {
        MEDIA.start();
        Runtime.getRuntime().addShutdownHook(new Thread(MEDIA::close, "cnclient-media-stop"));
    }

    private MediaSessionBridge() {}

    private static void update(MediaSnapshot state) {

        artist = state.artist();
        title = state.title();
        positionMillis = state.positionMillis();
        durationMillis = state.durationMillis();
        playbackStatus = state.playbackStatus();
    }

    public static String getDisplayText() {
        // Streams often report only one of the two fields; joining blindly
        // produced leading/trailing " - " separators. Read each volatile field
        // once so a concurrent update cannot swap it between checks.
        String rawArtist = artist;
        String rawTitle = title;
        String currentArtist = rawArtist == null ? "" : rawArtist.trim();
        String currentTitle = rawTitle == null ? "" : rawTitle.trim();
        if (currentArtist.isEmpty()) {
            return currentTitle;
        }
        if (currentTitle.isEmpty()) {
            return currentArtist;
        }
        return currentArtist + " - " + currentTitle;
    }

    public static void stopMediaUpdates() {
        MEDIA.close();
    }
}
