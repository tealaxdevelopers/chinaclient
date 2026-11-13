package dev.tealaxdev.pb.bootstrap;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Writes chat traffic and console announcements to a plain text log next to
 * server.jar.
 *
 * Servers send in-game announcements as `tellraw @a {...}` on the server
 * console. This client does not implement tellraw, so the line arrives as
 * "Couldn't find command for 'tellraw ...'". The JSON text fields are
 * extracted and stored as plain text.
 */
final class ChatLog {
   private static final Pattern TELLRAW = Pattern.compile("tellraw\\s+@[ae]\\s+(\\{.*\\})");
   private static final Pattern TEXT_FIELD = Pattern.compile("text\\s*:\\s*\"([^\"]*)\"");
   private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
   private static final Path CHAT = Path.of(System.getProperty("user.dir"), "chat.log");

   static {
      reset(CHAT);
   }

   private ChatLog() {
   }

   static void accept(String line) {
      if (line == null) {
         return;
      }
      String text = line.strip();
      if (text.isEmpty() || text.equals(">") || text.startsWith("at ") || text.startsWith("...")) {
         return;
      }
      Matcher tellraw = TELLRAW.matcher(text);
      if (tellraw.find()) {
         String plain = plainText(tellraw.group(1));
         if (plain.isBlank()) {
            return;
         }
         write(CHAT, "[tellraw] " + plain);
         return;
      }
      if (text.contains("[CHAT]") || text.contains("[System]")) {
         write(CHAT, text);
      }
   }

   private static String plainText(String json) {
      StringBuilder out = new StringBuilder();
      Matcher field = TEXT_FIELD.matcher(json);
      while (field.find()) {
         out.append(field.group(1));
      }
      return out.toString().replace("\\n", " ").strip();
   }

   private static void reset(Path path) {
      try {
         Files.writeString(path, "", StandardCharsets.UTF_8,
            StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
      } catch (IOException ignored) {
      }
   }

   private static void write(Path path, String text) {
      try {
         Files.writeString(path, "[" + LocalDateTime.now().format(TIME) + "] " + text + System.lineSeparator(),
            StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
      } catch (IOException ignored) {
      }
   }
}
