package dev.tealaxdev.china.client.config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystemLoopException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;

public final class ClientDataDirectory {
    private ClientDataDirectory() {
    }

    public static Path migrateLegacy(Path destination) {
        Path oldCnClient = destination.resolveSibling("zio");
        Path legacyMio = destination.resolveSibling("mio-fabric");
        Path legacy = Files.exists(oldCnClient, LinkOption.NOFOLLOW_LINKS) ? oldCnClient : legacyMio;
        Path staging = null;
        try {
            if (Files.exists(destination, LinkOption.NOFOLLOW_LINKS)) {
                if (!Files.isDirectory(destination)) {
                    throw new IOException("cnclient data path is not a directory: " + destination);
                }
                return destination;
            }
            if (!Files.exists(legacy, LinkOption.NOFOLLOW_LINKS)) {
                return destination;
            }
            if (!Files.isDirectory(legacy)) {
                throw new IOException("Legacy data path is not a directory: " + legacy);
            }
            staging = Files.createTempDirectory(destination.toAbsolutePath().getParent(), ".cnclient-migration-");
            Path copied = staging;
            // Never follow links: a junction pointing at an ancestor would loop
            // forever, and this runs from a static initializer so the failure
            // would abort client startup.
            Files.walkFileTree(legacy, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attributes) throws IOException {
                    if (!directory.equals(legacy) && attributes.isOther()) {
                        // Windows junctions are reported as directories even
                        // without FOLLOW_LINKS; descending would loop.
                        return FileVisitResult.SKIP_SUBTREE;
                    }
                    if (!directory.equals(legacy)) {
                        Files.createDirectory(copied.resolve(legacy.relativize(directory)));
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                    if (!attributes.isRegularFile()) {
                        // Symlinks and other special files are not migrated.
                        return FileVisitResult.CONTINUE;
                    }

                    Files.copy(file, copied.resolve(legacy.relativize(file)), StandardCopyOption.COPY_ATTRIBUTES);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException failure) throws IOException {
                    if (failure instanceof FileSystemLoopException) {
                        return FileVisitResult.CONTINUE;
                    }
                    throw failure;
                }
            });

            Files.move(staging, destination);
            return destination;
        } catch (IOException failure) {
            if (staging != null) {
                try {
                    removeStaging(staging);
                } catch (IOException cleanupFailure) {
                    failure.addSuppressed(cleanupFailure);
                }
            }
            throw new UncheckedIOException("Unable to copy legacy client data to " + destination, failure);
        }
    }

    private static void removeStaging(Path staging) throws IOException {
        Files.walkFileTree(staging, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path directory, IOException failure) throws IOException {
                if (failure != null) {
                    throw failure;
                }
                Files.delete(directory);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
