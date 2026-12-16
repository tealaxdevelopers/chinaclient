package dev.tealaxdev.china.client.render.text;

import dev.tealaxdev.china.client.modules.client.UIModule;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.ChatFormatting;
import org.apache.commons.io.IOUtils;

public final class LanguageTable {
   private final Map<String, String> translations = new HashMap<>();
   // English text, kept so a key that the selected language does not translate
   // yet still resolves instead of coming back empty.
   private final Map<String, String> fallbackTranslations = new HashMap<>();

   public LanguageTable() {
      InputStream languageInput = UIModule.LanguageChoice.ENGLISH.openStream();
      this.load(languageInput);
      this.fallbackTranslations.putAll(this.translations);
   }

   public void load(InputStream input) {
      // Both callers pass a freshly opened resource stream and never reuse it;
      // IOUtils.toString does not close it, so every language switch leaked a
      // file handle. Close the stream here after the full read.
      try (InputStream stream = input) {
         Map<String, String> targetTranslations = this.translations;
         Charset encoding = StandardCharsets.UTF_8;
         parseInto(targetTranslations, IOUtils.toString(stream, encoding));
      } catch (Exception languageFailure) {
         // Do not swallow Error (OOM, linkage); a broken language file should
         // leave the previous table and a diagnostic instead of failing mute.
         org.slf4j.LoggerFactory.getLogger(LanguageTable.class)
            .warn("Could not load language table", languageFailure);
      }
   }

   private static void parseInto(Map<String, String> table, String languageText) {
      table.clear();
      String sectionPrefix = "";
      for (String line : languageText.split("\n")) {
         line = line.trim();
         if (line.isEmpty()) {
            continue;
         }
         if (line.charAt(0) == '#') {
            continue;
         }
         if (line.charAt(0) == ';') {
            continue;
         }
         if (line.charAt(0) == '['
            && line.charAt(line.length() - 1) == ']'
            && line.length() > 2) {
            int sectionNameEnd = line.length() - 1;
            sectionPrefix = line.substring(1, sectionNameEnd) + ".";
            continue;
         }

         int separatorIndex = line.indexOf('=');
         if (separatorIndex == -1) {
            continue;
         }
         String untrimmedKey = line.substring(0, separatorIndex);
         String trimmedKey = untrimmedKey.trim();
         // Plain concatenation: the previous replaceFirst() built the key with
         // a regex replacement, so a '$' or '\' in the section header threw or
         // mangled the key.
         String key = sectionPrefix + trimmedKey;
         String untrimmedValue = line.substring(separatorIndex + 1);
         String value = untrimmedValue.trim();
         if (value.length() >= 2
            && value.startsWith("\"")
            && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
         }
         value = value.replace("\\n", "\n");
         value = value.replace("<red>", ChatFormatting.RED.toString());
         value = value.replace("<yellow>", ChatFormatting.YELLOW.toString());
         table.put(key, value);
      }
   }

   public String getTranslation(String key) {
      String translated = this.translations.get(key);
      return translated != null ? translated : this.fallbackTranslations.get(key);
   }

   public String getTranslationOrDefault(String key, String fallback) {
      String translated = this.getTranslation(key);
      return translated != null ? translated : fallback;
   }
}
