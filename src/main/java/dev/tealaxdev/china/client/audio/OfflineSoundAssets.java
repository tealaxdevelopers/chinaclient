package dev.tealaxdev.china.client.audio;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;

public final class OfflineSoundAssets {
    private static final String PREFIX = "/assets/cnclient/offline/killstreaks/";

    private OfflineSoundAssets() {
    }

    public static void installKillstreaks(Path path) {
        Path directory = path.toAbsolutePath().normalize();
        try {
            String manifest;
            // Do not return early when the directory already exists: a previous
            // install may have been interrupted, and the manifest loop below
            // copies exactly the files that are still missing.
            if (Files.exists(directory, LinkOption.NOFOLLOW_LINKS) && !Files.isDirectory(directory)) {
                throw new IOException("Sound-pack path is occupied by a file: " + directory);
            }
            try (InputStream inputStream = OfflineSoundAssets.class.getResourceAsStream(PREFIX + "manifest.txt")) {
                if (inputStream == null) {
                    throw new IOException("Preserved sound-pack manifest is missing");
                }
                manifest = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            }
            for (String relativePath : manifest.lines().toList()) {
                if (relativePath.isBlank()) {
                    continue;
                }
                Path destination = directory.resolve(relativePath).normalize();
                if (!destination.startsWith(directory) || !relativePath.endsWith(".ogg")) {
                    throw new IOException("Invalid preserved sound path");
                }
                InputStream inputStream = OfflineSoundAssets.class.getResourceAsStream(PREFIX + relativePath);

                if (inputStream == null) {
                    continue;
                }
                try {
                    Files.createDirectories(destination.getParent());
                    if (Files.exists(destination, LinkOption.NOFOLLOW_LINKS)) {
                        continue;
                    }
                    // Through a sibling temp file: a crash mid-copy would otherwise
                    // leave a truncated .ogg that the exists() check treats as
                    // installed forever.
                    Path temporary = destination.resolveSibling(destination.getFileName() + ".tmp");
                    try {
                        Files.copy(inputStream, temporary, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                        Files.move(temporary, destination, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    } finally {
                        Files.deleteIfExists(temporary);
                    }
                } finally {
                    inputStream.close();
                }
            }
        } catch (IOException | SecurityException exception) {
            System.getLogger("cnclient Offline Sounds").log(System.Logger.Level.WARNING, "Optional killstreak sounds are unavailable: " + exception.getMessage());
        }
    }
}

