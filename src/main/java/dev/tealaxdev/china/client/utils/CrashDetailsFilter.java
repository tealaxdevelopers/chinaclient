package dev.tealaxdev.china.client.utils;

import java.util.regex.Pattern;

/**
 * Reduces a full crash report to the lines that matter for triage: the
 * exception headline, causal chains, stack frames, the crashing thread and the
 * suspected mods. Everything else - affected level, player list, system
 * details, mod file list - is dropped before anything leaves the client, so
 * chat/world/session data is never forwarded.
 */
public final class CrashDetailsFilter {
   private static final Pattern EXCEPTION_HEADLINE =
      Pattern.compile("^[\\w.$]+(Exception|Error|Throwable)(:.*)?$");
   private static final int MAX_LINE_LENGTH = 500;

   private CrashDetailsFilter() {
   }

   public static String filter(String details) {
      if (details == null) {
         return "";
      }
      StringBuilder filtered = new StringBuilder();
      for (String line : details.split("\n", -1)) {
         String trimmed = line.trim();
         if (!keep(trimmed)) {
            continue;
         }
         if (trimmed.length() > MAX_LINE_LENGTH) {
            trimmed = trimmed.substring(0, MAX_LINE_LENGTH) + "...";
         }
         filtered.append(trimmed).append('\n');
      }
      return filtered.toString().trim();
   }

   private static boolean keep(String line) {
      if (line.isEmpty()) {
         return false;
      }
      // Stack frames ("at pkg.Class.method(File:12)") and causal chains.
      if (line.startsWith("at ") && line.contains("(")) {
         return true;
      }
      if (line.startsWith("Caused by:") || line.startsWith("Suppressed:")) {
         return true;
      }
      if (line.startsWith("Thread:") || line.startsWith("Suspected Mods:")) {
         return true;
      }
      if (EXCEPTION_HEADLINE.matcher(line).matches()) {
         return true;
      }
      // Keep anything that names this client even in a non-standard format.
      return line.contains("dev.tealaxdev") || line.contains("cnclient");
   }

   public static boolean hasExceptionHeadline(String details) {
      if (details == null) {
         return false;
      }
      for (String line : details.split("\n", -1)) {
         if (EXCEPTION_HEADLINE.matcher(line.trim()).matches()) {
            return true;
         }
      }
      return false;
   }
}
