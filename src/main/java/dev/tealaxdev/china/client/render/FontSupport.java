package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientAccess;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

public final class FontSupport {
   private static final List<String> chineseFonts = new CopyOnWriteArrayList<>();
   private static final List<String> japaneseFonts = new CopyOnWriteArrayList<>();
   private static final List<String> bothFonts = new CopyOnWriteArrayList<>();
   private static final AtomicBoolean scanComplete = new AtomicBoolean(false);
   private static final AtomicBoolean scanRunning = new AtomicBoolean(false);

   private FontSupport() {
   }

   public static boolean isScanComplete() {
      return scanComplete.get();
   }

   public static void initialize() {
      // A second initialize() (font setting toggled again) must not append to
      // the previous scan: families would be listed twice and the completion
      // flag would flip while the old worker is still filling the lists.
      if (!scanRunning.compareAndSet(false, true)) {
         return;
      }
      scanComplete.set(false);
      chineseFonts.clear();
      japaneseFonts.clear();
      bothFonts.clear();
      Set<Character> chinese = new HashSet<>();
      Set<Character> japanese = new HashSet<>();
      FontLanguage.CHINESE.getRange().forEachCharacter(chinese::add);
      FontLanguage.JAPANESE.getRange().forEachCharacter(japanese::add);
      ClientAccess.executorService.submit(() -> {
         try {
            Set<String> families = new HashSet<>();
            for (Font font : GraphicsEnvironment.getLocalGraphicsEnvironment().getAllFonts()) {
               String family = font.getFamily();
               if (families.add(family)) {
                  boolean supportsChinese = chinese.stream().allMatch(font::canDisplay);
                  boolean supportsJapanese = japanese.stream().allMatch(font::canDisplay);
                  if (supportsChinese) chineseFonts.add(family);
                  if (supportsJapanese) japaneseFonts.add(family);
                  if (supportsChinese && supportsJapanese) bothFonts.add(family);
               }
            }
         } finally {
            // Published only after every family list is filled, so a consumer
            // on the client thread cannot observe a half-populated scan
            // result; the running flag is released even if the scan threw.
            scanComplete.set(true);
            scanRunning.set(false);
         }
      });
   }

   public static List<String> getCompatibleFonts(boolean chinese, boolean japanese) {
      if (chinese) {
         return japanese ? bothFonts : chineseFonts;
      }
      // No CJK language selected: the previous expression fell through to the
      // Japanese-only list, which is not "compatible with nothing".
      return japanese ? japaneseFonts : List.of();
   }

   public static boolean supports(String font, boolean chinese, boolean japanese) {
      return getCompatibleFonts(chinese, japanese).stream().anyMatch(font::equalsIgnoreCase);
   }
}
