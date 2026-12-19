package dev.tealaxdev.china.client.settings.options;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.config.LegacyBranding;
import dev.tealaxdev.china.client.managers.AbstractRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.render.LogoutSpotsModule;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Predicate;

public final class ModulePresetFilter {
   public static final ModulePresetFilter INSTANCE = new ModulePresetFilter();

   private ModulePresetFilter() {
   }

   public void retainScalarSettings(JsonObject modulesJson) {
      Iterator moduleValues = modulesJson.asMap().values().iterator();

      while (moduleValues.hasNext()) {
         JsonElement moduleElement = (JsonElement)moduleValues.next();
         if (moduleElement instanceof JsonObject moduleJson) {
            moduleJson.remove("key");

            if (moduleJson.has("settings")) {
               JsonElement settingsElement = moduleJson.get("settings");
               if (settingsElement.isJsonObject()) {
                  ArrayList nestedSettingKeys = new ArrayList();
                  JsonObject settingsJson = settingsElement.getAsJsonObject();
                  Iterator settingEntries = settingsJson.asMap().entrySet().iterator();

                  while (settingEntries.hasNext()) {
                     Entry settingEntry = (Entry)settingEntries.next();
                     JsonElement settingValue = (JsonElement)settingEntry.getValue();
                     if (settingValue.isJsonObject() && !isColorElement(settingValue) && !isIdentifierElement(settingValue)) {
                        nestedSettingKeys.add((String)settingEntry.getKey());
                     }
                  }

                  settingEntries = nestedSettingKeys.iterator();

                  while (settingEntries.hasNext()) {
                     String removalKey = (String)settingEntries.next();
                     JsonObject removalSettingsJson = settingsElement.getAsJsonObject();
                     removalSettingsJson.remove(removalKey);
                  }
               }
            }
         }
      }
   }

   /**
    * Identifier settings serialize as {"name", "category"}: a plain value, not a
    * nested group, so a Modules preset must keep them or the save/load round
    * trip silently drops every sound/path selection.
    */
   private static boolean isIdentifierElement(JsonElement settingValue) {
      if (!(settingValue instanceof JsonObject object)) {
         return false;
      }
      return object.has("name") && object.has("category");
   }

   public void retainModuleSettings(JsonObject modulesJson, Predicate includedModules) {
      Iterator moduleNames = modulesJson.asMap().keySet().iterator();

      while (moduleNames.hasNext()) {
         String moduleName = (String)moduleNames.next();

         if (modulesJson.get(moduleName) instanceof JsonObject moduleJson) {
            AbstractRegistry modules = ClientContext.moduleRegistry;
            Predicate<Module> modulePredicate = module -> {
               return module.getConfigName().equals(LegacyBranding.canonicalModuleName(moduleName));
            };

            Optional matchingModule = modules.findFirst(modulePredicate);

            if (!matchingModule.isEmpty()) {
               boolean includeModule = includedModules.test((Module)matchingModule.get());
               if (!includeModule || matchingModule.orElse(null) instanceof LogoutSpotsModule) {
                  moduleJson.remove("enabled");
               }

               moduleJson.remove("key");

               if (moduleJson.has("settings")) {
                  JsonElement settingsElement = moduleJson.get("settings");
                  if (settingsElement.isJsonObject()) {
                     ArrayList filteredSettingKeys = new ArrayList();
                     JsonObject settingsJson = settingsElement.getAsJsonObject();
                     Iterator settingEntries = settingsJson.asMap().entrySet().iterator();

                     while (settingEntries.hasNext()) {
                        Entry settingEntry = (Entry)settingEntries.next();
                        if (includeModule) {
                           break;
                        }

                        String settingName = (String)settingEntry.getKey();
                        JsonElement settingValue = (JsonElement)settingEntry.getValue();

                        if (!this.isVisualSetting(settingName, settingValue)) {
                           filteredSettingKeys.add((String)settingEntry.getKey());
                        }
                     }

                     settingEntries = filteredSettingKeys.iterator();

                     while (settingEntries.hasNext()) {
                        String removalKey = (String)settingEntries.next();
                        JsonObject removalSettingsJson = settingsElement.getAsJsonObject();
                        removalSettingsJson.remove(removalKey);
                     }
                  }
               }
            }
         }
      }
   }

   public void retainKeyBindings(JsonObject modulesJson) {
      Iterator moduleValues = modulesJson.asMap().values().iterator();

      while (moduleValues.hasNext()) {
         JsonElement moduleElement = (JsonElement)moduleValues.next();
         if (moduleElement instanceof JsonObject moduleJson) {
            moduleJson.remove("enabled");

            moduleJson.remove("settings");
         }
      }
   }

   public static boolean isColorElement(JsonElement settingValue) {
      if (settingValue == null) {
         return false;
      }
      if (settingValue.isJsonArray()) {
         // Only numeric arrays are colors ([r, g, b(, a)]). A string set with
         // three or more entries used to be misclassified as a color and kept
         // in scalar-only presets.
         JsonArray array = settingValue.getAsJsonArray();
         if (array.size() >= 3) {
            for (JsonElement channel : array) {
               if (!channel.isJsonPrimitive() || !channel.getAsJsonPrimitive().isNumber()) {
                  return false;
               }
            }
            return true;
         }
      }
      if (settingValue.isJsonObject()) {
         JsonObject obj = settingValue.getAsJsonObject();
         return obj.has("rgba") || obj.has("rainbow") || obj.has("sync") 
             || (obj.has("red") && obj.has("green") && obj.has("blue"))
             || (obj.has("r") && obj.has("g") && obj.has("b"));
      }
      return false;
   }

   public boolean isVisualSetting(String settingName, JsonElement settingValue) {
      if (isColorElement(settingValue)) {
         return true;
      }
      String name = settingName.toLowerCase(java.util.Locale.ROOT);
      return name.contains("render") || name.contains("color") || name.contains("line") 
          || name.contains("width") || name.contains("fill") || name.contains("outline")
          || name.contains("alpha") || name.contains("fade") || name.contains("glow")
          || name.contains("blur") || name.contains("box") || name.contains("visual")
          || name.contains("draw") || name.contains("mode") || name.contains("esp")
          || settingValue.isJsonObject();
   }
}
