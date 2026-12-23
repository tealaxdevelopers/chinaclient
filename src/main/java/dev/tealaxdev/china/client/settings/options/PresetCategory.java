package dev.tealaxdev.china.client.settings.options;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.MacroRegistry;
import dev.tealaxdev.china.client.config.JsonUtils;
import dev.tealaxdev.china.client.managers.ConfigurationManager;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.modules.Keybind;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.client.ColorsModule;
import dev.tealaxdev.china.client.modules.client.FontsModule;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.modules.client.NotificationsModule;
import dev.tealaxdev.china.client.modules.client.UIModule;
import dev.tealaxdev.china.client.modules.misc.KillEffectsModule;
import dev.tealaxdev.china.client.modules.misc.SwingModule;
import dev.tealaxdev.china.client.modules.render.LogoutSpotsModule;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.JsonConfigurable;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.Setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;

public enum PresetCategory implements JsonConfigurable, NamedEntry {
   MODULES("Modules") {

      @Override
      public void fromJson(JsonElement json) {
         ModulePresetFilter filter = ModulePresetFilter.INSTANCE;
         JsonObject object = json.getAsJsonObject();

         filter.retainScalarSettings(object);
         super.fromJson(json);
      }

      @Override
      public JsonElement toJson() {
         JsonObject preset = new JsonObject();
         this.writeMetadata(preset);
         ModuleRegistry moduleRegistry = ClientContext.moduleRegistry;
         Iterator<?> modules = ((List<?>)moduleRegistry.getRegistry()).iterator();

         while (modules.hasNext()) {
            Module module = (Module)modules.next();
            if (!(module instanceof HudWidgetModule) && !(module instanceof FontsModule)) {
               JsonObject moduleJson = new JsonObject();

               moduleJson.addProperty("enabled", module.isToggled());
               JsonObject settingsJson = new JsonObject();

               Iterator<?> settings = module.getSettings().iterator();

               while (settings.hasNext()) {
                  Setting<?> setting = (Setting<?>)settings.next();
                  if (!(setting instanceof ColorSetting)) {

//#if MC_1_21_11
                     if (!setting.isGroupOnly()) {

                        if (!setting.isExcludedFromConfig()) {
                           String settingName = setting.getConfigName();
                           JsonElement settingJson = setting.toJson();
                           settingsJson.add(settingName, settingJson);
                        }
//#else
                     if (!setting.isExcludedFromPresets()) {
                        String settingName = setting.getConfigName();
                        JsonElement settingJson = setting.toJson();
                        settingsJson.add(settingName, settingJson);
//#endif
                     }
                  }
               }

               if (!JsonUtils.isRecursivelyEmpty(settingsJson)) {

                  moduleJson.add("settings", settingsJson);
               }

               String moduleName = module.getConfigName();
               preset.add(moduleName, moduleJson);
            }
         }

         return preset;
      }

   },
   BINDS("Binds") {

      @Override
      public void fromJson(JsonElement json) {
         ModulePresetFilter filter = ModulePresetFilter.INSTANCE;
         JsonObject object = json.getAsJsonObject();

         filter.retainKeyBindings(object);
         super.fromJson(json);
      }

      @Override
      public JsonElement toJson() {
         JsonObject preset = new JsonObject();
         this.writeMetadata(preset);
         ModuleRegistry moduleRegistry = ClientContext.moduleRegistry;
         Iterator<?> modules = ((List<?>)moduleRegistry.getRegistry()).iterator();

         while (modules.hasNext()) {
            Module module = (Module)modules.next();
            if (!(module instanceof HudWidgetModule)) {
               JsonObject moduleJson = new JsonObject();

               Keybind keybind = module.getKeybind();

               moduleJson.addProperty("key", keybind.code());

               keybind = module.getKeybind();

               Keybind.Mode keyMode = keybind.mode();
               String modeName = keyMode.name();
               String modeValue = modeName.toLowerCase(java.util.Locale.ROOT);
               moduleJson.addProperty("state", modeValue);

               keybind = module.getKeybind();

               moduleJson.addProperty("mouse", keybind.mouse());
               // The second keybind (key2/state2/mouse2) is saved too: without it
               // a Binds preset silently dropped half of the module's binds.
               keybind = module.getSecondaryKeybind();
               moduleJson.addProperty("key2", keybind.code());
               String secondaryModeValue = keybind.mode().name().toLowerCase(java.util.Locale.ROOT);
               moduleJson.addProperty("state2", secondaryModeValue);
               moduleJson.addProperty("mouse2", keybind.mouse());
               String moduleName = module.getConfigName();
               preset.add(moduleName, moduleJson);
            }
         }

         return preset;
      }

   },
   HUD("Hud") {

      @Override
      public void fromJson(JsonElement json) {
         if (json == null || !json.isJsonObject()) {
            return;
         }
         JsonObject preset = json.getAsJsonObject();
         ModuleRegistry moduleRegistry = ClientContext.moduleRegistry;
         Iterator<?> modules = ((List<?>)moduleRegistry.getRegistry()).iterator();

         while (modules.hasNext()) {
            Module module = (Module)modules.next();
            if (this.isHudModule(module)) {
               String moduleName = module.getConfigName();
               JsonElement moduleElement = preset.get(moduleName);
               // A widget added after the preset was saved has no entry: that is
               // a normal miss, not a failed load to hide behind an exception.
               if (moduleElement == null || !moduleElement.isJsonObject()) {
                  continue;
               }
               try {
                  JsonObject moduleJson = moduleElement.getAsJsonObject();
                  // Strip the secondary bind fields too: the second-keybind
                  // feature added key2/state2/mouse2 next to key/state/mouse.
                  String[] bindingKeys = {"key", "state", "mouse", "key2", "state2", "mouse2"};
                  JsonUtils.removeProperties(moduleJson, bindingKeys);
                  module.fromJson(moduleJson);
               } catch (Exception loadFailure) {
                  ClientAccess.logger.warn("Failed to load HUD preset entry for {}", moduleName, loadFailure);
               }
            }
         }
      }

      @Override
      public JsonElement toJson() {
         JsonObject preset = new JsonObject();
         this.writeMetadata(preset);
         ModuleRegistry moduleRegistry = ClientContext.moduleRegistry;
         Iterator<?> modules = ((List<?>)moduleRegistry.getRegistry()).iterator();

         while (modules.hasNext()) {
            Module module = (Module)modules.next();
            if (this.isHudModule(module)) {
//#if MC_1_21_11
               JsonElement moduleElement = module.toJson();
//#else
               JsonElement moduleElement = module.toPresetJson();
//#endif
               JsonObject moduleJson = moduleElement.getAsJsonObject();
               String[] bindingKeys = {"key", "state", "mouse", "key2", "state2", "mouse2"};
               JsonUtils.removeProperties(moduleJson, bindingKeys);
               String moduleName = module.getConfigName();
               preset.add(moduleName, moduleJson);
            }
         }

         return preset;
      }

      private boolean isHudModule(Module module) {
         return module instanceof HudWidgetModule || module instanceof HUDModule;
      }

   },
   COLORS("Colors") {

      @Override
      public void fromJson(JsonElement json) {
         ModulePresetFilter filter = ModulePresetFilter.INSTANCE;
         JsonObject object = json.getAsJsonObject();
         Predicate<Module> includeModule = module -> false;
         filter.retainModuleSettings(object, includeModule);
         super.fromJson(json);
      }

      @Override
      public JsonElement toJson() {
         JsonObject preset = new JsonObject();
         this.writeMetadata(preset);
         ModuleRegistry moduleRegistry = ClientContext.moduleRegistry;
         Iterator<?> modules = ((List<?>)moduleRegistry.getRegistry()).iterator();

         while (modules.hasNext()) {
            Module module = (Module)modules.next();
            if (!(module instanceof HudWidgetModule)) {
               JsonObject moduleJson = new JsonObject();
               JsonObject settingsJson = new JsonObject();
               Iterator<?> settings = module.getSettings().iterator();

               while (settings.hasNext()) {
                  Setting<?> setting = (Setting<?>)settings.next();
                  if (setting instanceof ColorSetting) {
//#if MC_1_21_11
                     if (!setting.isExcludedFromConfig()) {
//#else
                     if (!setting.isExcludedFromPresets()) {
//#endif
                        String settingName = setting.getConfigName();
                        JsonElement settingJson = setting.toJson();
                        settingsJson.add(settingName, settingJson);
                     }
                  }
               }

               moduleJson.add("settings", settingsJson);
               if (!JsonUtils.isRecursivelyEmpty(moduleJson)) {
                  String moduleName = module.getConfigName();
                  preset.add(moduleName, moduleJson);
               }
            }
         }

         return preset;
      }

   },
   VISUALS("Visuals") {
      private static final Set<Class<?>> VISUAL_MODULE_CLASSES;

      static {
         Class<KillEffectsModule> killEffectsClass = KillEffectsModule.class;
         Class<SwingModule> swingClass = SwingModule.class;
         Class<NotificationsModule> notificationsClass = NotificationsModule.class;
         Class<ColorsModule> colorsClass = ColorsModule.class;
         Class<HUDModule> hudClass = HUDModule.class;
         Class<FontsModule> fontsClass = FontsModule.class;
         Class<UIModule> uiClass = UIModule.class;
         VISUAL_MODULE_CLASSES = new HashSet<>(
            List.of(uiClass, fontsClass, hudClass, colorsClass, notificationsClass, swingClass, killEffectsClass)
         );
      }

      @Override
      public void fromJson(JsonElement json) {
         ModulePresetFilter filter = ModulePresetFilter.INSTANCE;
         JsonObject object = json.getAsJsonObject();
         Predicate<Module> includeModule = this::isVisualModule;
         filter.retainModuleSettings(object, includeModule);
         super.fromJson(json);
      }

      @Override
      public JsonElement toJson() {
         JsonObject preset = new JsonObject();
         this.writeMetadata(preset);
         ModuleRegistry moduleRegistry = ClientContext.moduleRegistry;
         Iterator<?> modules = ((List<?>)moduleRegistry.getRegistry()).iterator();

         while (modules.hasNext()) {
            Module module = (Module)modules.next();
            if (!(module instanceof HudWidgetModule)) {
               JsonObject moduleJson = new JsonObject();
               boolean visualModule = this.isVisualModule(module);
               boolean logoutSpots = module instanceof LogoutSpotsModule;
               if (visualModule && !logoutSpots) {

                  moduleJson.addProperty("enabled", module.isToggled());
               }

               JsonObject settingsJson = new JsonObject();

               Iterator<?> settings = module.getSettings().iterator();

               while (settings.hasNext()) {
                  Setting<?> setting = (Setting<?>)settings.next();

//#if MC_1_21_11
                  if (!setting.isExcludedFromConfig()) {
//#else
                  if (!setting.isExcludedFromPresets()) {
//#endif
                     if (this.isVisualSetting(setting) || visualModule) {
                        String settingName = setting.getConfigName();
                        JsonElement settingJson = setting.toJson();
                        settingsJson.add(settingName, settingJson);
                     }
                  }
               }

               moduleJson.add("settings", settingsJson);
               if (!JsonUtils.isRecursivelyEmpty(moduleJson)) {
                  String moduleName = module.getConfigName();
                  preset.add(moduleName, moduleJson);
               }
            }
         }

         return preset;
      }

      boolean isVisualModule(Module module) {
         if (module instanceof HudWidgetModule) {
            return true;
         }

         if (VISUAL_MODULE_CLASSES.contains(module.getClass())) {
            return true;
         }

         if (module.getCategory() != ModuleCategory.RENDER) {

            if (module.getCategory() != ModuleCategory.HUD) {
               return false;
            }
         }

         return true;
      }

      boolean isVisualSetting(Setting<?> setting) {
//#if MC_1_21_11
         String settingName = setting.getName();

         if (settingName.equalsIgnoreCase("render")) {
//#else
         if (setting instanceof ColorSetting) {
//#endif
            return true;
         }
//#if MC_1_21_11

         settingName = setting.getName();

         if (settingName.equalsIgnoreCase("linewidth")) {
            return true;
         }

         settingName = setting.getName();

         if (!settingName.equalsIgnoreCase("colormode")) {
            settingName = setting.getName();

            if (!settingName.equalsIgnoreCase("rendermode")) {
               return setting instanceof ColorSetting;
            }
         }

         return true;
//#else
         String settingName = setting.getName().toLowerCase(Locale.ROOT);
         return settingName.contains("render") || settingName.contains("color") || settingName.contains("line") 
             || settingName.contains("width") || settingName.contains("fill") || settingName.contains("outline")
             || settingName.contains("alpha") || settingName.contains("fade") || settingName.contains("glow")
             || settingName.contains("blur") || settingName.contains("box") || settingName.contains("visual")
             || settingName.contains("draw") || settingName.contains("mode") || settingName.contains("esp");
//#endif
      }

   },
   MACRO("Macro") {

      @Override
      public void fromJson(JsonElement json) {
         MacroRegistry registryForLock = ClientContext.macroRegistry;
         synchronized ((List)registryForLock.getRegistry()) {
            MacroRegistry registryForClear = ClientContext.macroRegistry;
            ((List<?>)registryForClear.getRegistry()).clear();
            MacroRegistry registryForLoad = ClientContext.macroRegistry;
            registryForLoad.fromJson(json);
         }
      }

      @Override
      public JsonElement toJson() {
         MacroRegistry macroRegistry = ClientContext.macroRegistry;
         return macroRegistry.toJson();
      }

   },
   SOCIAL("Social") {

      @Override
      public void fromJson(JsonElement json) {
         SocialRegistry registryForLock = ClientContext.socialRegistry;
         synchronized ((List)registryForLock.getRegistry()) {
            // SocialRegistry.fromJson replaces the list from the "socials"
            // array, so loading a social preset is authoritative just like
            // reloading socials.json.
            SocialRegistry registryForLoad = ClientContext.socialRegistry;
            registryForLoad.fromJson(json);
         }
      }

      @Override
      public JsonElement toJson() {
         SocialRegistry socialRegistry = ClientContext.socialRegistry;
         JsonObject preset = socialRegistry.toJson().getAsJsonObject();
         this.writeMetadata(preset);
         return preset;
      }

   },
   ALL("All") {
      @Override
      public JsonElement toJson() {
         ModuleRegistry moduleRegistry = ClientContext.moduleRegistry;
//#if MC_1_21_11
         JsonElement modulesJson = moduleRegistry.toJson();
//#else
         JsonElement modulesJson = moduleRegistry.toPresetJson();
//#endif
         return modulesJson.getAsJsonObject();
      }
   };

   private final String displayName;
   private final Path directory;

   public Path getDirectory() {
      return this.directory;
   }

   @Override
   public String getName() {
      return this.displayName;
   }

   PresetCategory(String displayName) {
      this.displayName = displayName;
      Path presetsDirectory = ConfigurationManager.PRESETS_DIRECTORY;
      this.directory = presetsDirectory.resolve(displayName.toLowerCase(java.util.Locale.ROOT));
   }

   @Override
   public void fromJson(JsonElement json) {
      ModuleRegistry moduleRegistry = ClientContext.moduleRegistry;
      moduleRegistry.fromJson(json);
   }

   public void writeMetadata(JsonObject json) {

      json.addProperty("client", "cnclient-fabric");

      String categoryName = this.getName();
      Locale locale = Locale.ROOT;
      String categoryValue = categoryName.toLowerCase(locale);
      json.addProperty("category", categoryValue);
   }

   public static PresetCategory findByName(String name) {
//#if MC_1_21_11

//#else
      if (name == null) {
         return null;
      }
//#endif
      for (PresetCategory category : values()) {
         String categoryName = category.getName();
         if (categoryName.equalsIgnoreCase(name)) {
            return category;
         }
      }
//#if MC_1_21_11

      return null;
//#else
      String lower = name.toLowerCase(Locale.ROOT);
      return switch (lower) {
         case "visual", "render", "renders" -> VISUALS;
         case "color", "colour", "colours" -> COLORS;
         case "bind", "keybind", "keybinds" -> BINDS;
         case "module" -> MODULES;
         case "macros" -> MACRO;
         case "socials", "friend", "friends", "enemy", "enemies" -> SOCIAL;
         default -> null;
      };
//#endif
   }

}

