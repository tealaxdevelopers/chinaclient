package dev.tealaxdev.china.client.utils;

import dev.tealaxdev.china.client.render.text.ReverseStringFormatter;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class FileUtils {
   private static final String suffixPathPattern;

   static {
      suffixPathPattern = "\u0001\u0001";
   }

   public static byte[] readBytes(Path path) throws IOException {
      FileInputStream input = null;

      byte[] bytes;
      try {
         input = new FileInputStream(path.toFile());
         bytes = input.readAllBytes();
      } finally {
         if (input != null) {
            try {
               input.close();
            } catch (Exception ignoredCloseFailure) {
            }
         }
      }

      return bytes;
   }

   public static Path findExistingWithSuffixes(Path path, String... suffixes) {
      File baseFile = path.toFile();
      if (baseFile.exists()) {
         return path;
      }

      for (String suffix : suffixes) {
         String pathText = String.valueOf(path);
         String candidatePathText = new ReverseStringFormatter()
            .prepend(suffix)
            .prepend(pathText)
            .format(suffixPathPattern);
         Path candidatePath = Path.of(candidatePathText, new String[0]);
         File candidateFile = candidatePath.toFile();
         if (candidateFile.exists()) {
            return candidatePath;
         }
      }

      return path;
   }

   public static void writeBytes(Path path, byte[] bytes) throws IOException {
      synchronized (FileUtils.class) {
         Path parent = path.getParent();
         if (parent != null) {
            Files.createDirectories(parent);
         }
         Path temporaryPath = path.resolveSibling(path.getFileName() + ".tmp");
         try {
            try (FileOutputStream output = new FileOutputStream(temporaryPath.toFile())) {
               output.write(bytes);
            }
            try {
               Files.move(temporaryPath, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException fallback) {
               Files.move(temporaryPath, path, StandardCopyOption.REPLACE_EXISTING);
            }
         } finally {
            try {
               Files.deleteIfExists(temporaryPath);
            } catch (IOException cleanupFailure) {
               // Keep the original failure; a leftover .tmp file is harmless.
            }
         }
      }
   }

   public static void writeUtf8(Path path, String text) throws IOException {
      Charset charset = StandardCharsets.UTF_8;
      writeBytes(path, text.getBytes(charset));
   }

   public static String readUtf8(Path path) throws IOException {
      String text = new String(readBytes(path), StandardCharsets.UTF_8);
      // Windows editors may prepend a BOM, which Gson rejects.
      return !text.isEmpty() && text.charAt(0) == '﻿' ? text.substring(1) : text;
   }
}
