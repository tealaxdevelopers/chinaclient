package dev.tealaxdev.china.client.settings;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;

public final class StringSetSetting extends SetSetting<String> {

   public StringSetSetting(String name, String... defaultEntries) {
      super(name, defaultEntries);
   }

   public StringSetSetting(String name, Predicate<? super Set<String>> visibility, String... defaultEntries) {
      super(name, visibility, defaultEntries);
   }

   @Override
   public String parseEntry(String text) {
      return text == null ? null : text.toLowerCase(Locale.ROOT);
   }

   @Override
   public Collection<String> getAvailableEntries() {
      return Collections.emptyList();
   }

   @Override
   public void fromJson(JsonElement json) {
      if (json != null && json.isJsonArray()) {
         Set<String> values = this.getValue();
         values.clear();
         JsonArray array = json.getAsJsonArray();
         Iterator entries = array.iterator();
         while (entries.hasNext()) {
            JsonElement entry = (JsonElement)entries.next();
            if (entry == null || !entry.isJsonPrimitive()) {
               continue;
            }
            String text = entry.getAsString();
            // Normalize exactly like parseEntry()/formatEntry() do. Otherwise a
            // config holding "Death" never matches containsParsedEntry("death")
            // and the command path adds a duplicate lowercase entry.
            String normalized = this.parseEntry(text);
            if (normalized != null) {
               values.add(normalized);
            }
         }
         // The set was mutated in place, so Setting.setValue() (and with it the
         // change callback) never runs; listeners would otherwise miss every
         // config/preset load. SetSetting.reset() fires it for the same reason.
         this.runChangeCallback();
      }
   }

   @Override
   public String formatEntry(String entry) {
      return entry == null ? null : entry.toLowerCase(Locale.ROOT);
   }
}
