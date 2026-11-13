package dev.tealaxdev.pb.bootstrap;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

final class Log {
   private static final java.util.regex.Pattern ANSI =
      java.util.regex.Pattern.compile("\u001B\\[[0-9;?]*[ -/]*[@-~]");
   private static final String[] NOISE = {
      "Missing sound for event",
      "Found unknown and unsupported uniform",
      "Invalid frame index on sprite",
      "Ignoring player info update for unknown player",
      "Discarding incorrectly sized (128x128) skin texture",
      "Error loading class:",
      "libflite.so",
      "Error while loading the narrator",
      "Unable to load font",
      "is not multiple of frame size",
      "OpenAL 1.1 not supported",
      "Couldn't find command for 'tellraw",
      "Unsupported upgrade request",
      "No supported WebSocket library",
      "LeakWarning",
      "funcaptcha tidak ditemukan",
      "Baritone settings file not found",
      "Completely ignored arguments",
      "Experimental features are enabled",
      "Not setting icon for unrecognized platform",
      "Closing TerminalConsoleAppender",
      "Removing appender SysOut",
      "SysOut: SysOut",
      "Loading HMC-Specifics",
      "HMC-Specifics initialized",
      "Loading JLine",
      "Starting account refreshing service",
      "AccountRefreshingService",
      "ColorLevel:",
      "AdventureHelperImpl",
      "uses the version",
      "isn't compatible with Loader's extended semantic version",
      "Registering Indigo renderer",
      "Backend library: LWJGL",
      "Using optional rendering extensions",
      "Completing hmc_optimizations",
      "Finished mapping loading"
   };

   private static PrintWriter file;

   private Log() {
   }

   private static String clean(String message) {
      if (message == null) {
         return "";
      }
      return ANSI.matcher(message).replaceAll("").replace('\r', ' ').trim();
   }

   static void init(Path workDir) {
      try {
         Path path = workDir.resolve("pb-bootstrap.log");
         file = new PrintWriter(Files.newBufferedWriter(
            path,
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING
         ));
      } catch (IOException ignored) {
      }
   }

   private static void write(String prefix, String message) {
      String line = prefix + message;
      System.out.println(line);
      PrintWriter writer = file;
      if (writer != null) {
         writer.println(line);
         writer.flush();
      }
   }

   private static boolean noisy(String line) {
      if (line.startsWith("at ")) {
         return true;
      }
      if (line.startsWith("Caused by:") || line.startsWith("Suppressed:")) {
         return true;
      }
      if (line.startsWith("... ") || line.equals("...")) {
         return true;
      }
      for (String noise : NOISE) {
         if (line.contains(noise)) {
            return true;
         }
      }
      return false;
   }

   static void info(String message) {
      write("[Server thread/INFO]: ", clean(message));
   }

   static void warn(String message) {
      write("[Server thread/WARN]: ", clean(message));
   }

   static void raw(String message) {
      String cleaned = clean(message);
      if (!cleaned.isEmpty() && !cleaned.equals(">") && !noisy(cleaned)) {
         write("", cleaned);
      }
   }
}
