package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ClientInitializationEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.hud.ArmorModule;
import dev.tealaxdev.china.client.modules.hud.ChatModule;
import dev.tealaxdev.china.client.modules.hud.ClockModule;
import dev.tealaxdev.china.client.modules.hud.CryptoModule;
import dev.tealaxdev.china.client.modules.hud.DirectionModule;
import dev.tealaxdev.china.client.modules.hud.EffectsModule;
import dev.tealaxdev.china.client.modules.hud.EntityListModule;
import dev.tealaxdev.china.client.modules.hud.GraphModule;
import dev.tealaxdev.china.client.modules.hud.IndicatorModule;
import dev.tealaxdev.china.client.modules.hud.InfoBiomeModule;
import dev.tealaxdev.china.client.modules.hud.InfoChestModule;
import dev.tealaxdev.china.client.modules.hud.InfoDayModule;
import dev.tealaxdev.china.client.modules.hud.InfoDurabilityModule;
import dev.tealaxdev.china.client.modules.hud.InfoHealthModule;
import dev.tealaxdev.china.client.modules.hud.InfoFpsModule;
import dev.tealaxdev.china.client.modules.hud.InfoPingModule;
import dev.tealaxdev.china.client.modules.hud.InfoServerBrandModule;
import dev.tealaxdev.china.client.modules.hud.InfoShulkersModule;
import dev.tealaxdev.china.client.modules.hud.InfoSpeedModule;
import dev.tealaxdev.china.client.modules.hud.InfoTotemPopsModule;
import dev.tealaxdev.china.client.modules.hud.InfoTpsModule;
import dev.tealaxdev.china.client.modules.hud.InventoryModule;
import dev.tealaxdev.china.client.modules.hud.LagOMeterModule;
import dev.tealaxdev.china.client.modules.hud.MapModule;
import dev.tealaxdev.china.client.modules.hud.ModuleListModule;
import dev.tealaxdev.china.client.modules.hud.MusicModule;
import dev.tealaxdev.china.client.modules.hud.PlayerModelModule;
import dev.tealaxdev.china.client.modules.hud.PositionModule;
import dev.tealaxdev.china.client.modules.hud.TextRadarModule;
import dev.tealaxdev.china.client.modules.hud.TotemsModule;
import dev.tealaxdev.china.client.modules.hud.WatermarkModule;
import dev.tealaxdev.china.client.modules.hud.WelcomerModule;
import dev.tealaxdev.china.client.settings.JsonConfigurable;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import java.util.function.Predicate;

public final class HudModuleRegistry implements ClientAccess, JsonConfigurable {
   public HudModuleRegistry() {
      EventBus events = ClientAccess.eventBus;
      events.subscribe(this);
      ModuleRegistry watermarkRegistry = ClientContext.moduleRegistry;
      WatermarkModule watermark = new WatermarkModule();
      watermarkRegistry.registerModule(watermark);
      ClientContext.moduleRegistry.registerModule(new ModuleListModule());
      ClientContext.moduleRegistry.registerModule(new ArmorModule());
      ClientContext.moduleRegistry.registerModule(new GraphModule());
      ClientContext.moduleRegistry.registerModule(new EffectsModule());
      ClientContext.moduleRegistry.registerModule(new WelcomerModule());
      ClientContext.moduleRegistry.registerModule(new PositionModule());
      ClientContext.moduleRegistry.registerModule(new DirectionModule());
      ClientContext.moduleRegistry.registerModule(new TextRadarModule());
      ClientContext.moduleRegistry.registerModule(new InfoSpeedModule());
      ClientContext.moduleRegistry.registerModule(new InfoTpsModule());
      ClientContext.moduleRegistry.registerModule(new InfoPingModule());
      ClientContext.moduleRegistry.registerModule(new InfoFpsModule());
      ClientContext.moduleRegistry.registerModule(new InfoServerBrandModule());
      ClientContext.moduleRegistry.registerModule(new InfoBiomeModule());
      ClientContext.moduleRegistry.registerModule(new InfoDayModule());
      ClientContext.moduleRegistry.registerModule(new InfoHealthModule());
      ClientContext.moduleRegistry.registerModule(new InfoTotemPopsModule());
      ClientContext.moduleRegistry.registerModule(new ClockModule());
      ClientContext.moduleRegistry.registerModule(new InfoDurabilityModule());
      ClientContext.moduleRegistry.registerModule(new InfoChestModule());
      ClientContext.moduleRegistry.registerModule(new InfoShulkersModule());
      ClientContext.moduleRegistry.registerModule(new TotemsModule());
      ClientContext.moduleRegistry.registerModule(new LagOMeterModule());
      ClientContext.moduleRegistry.registerModule(new InventoryModule());
      ClientContext.moduleRegistry.registerModule(new MusicModule());
      ClientContext.moduleRegistry.registerModule(new PlayerModelModule());
      ClientContext.moduleRegistry.registerModule(new EntityListModule());
      ClientContext.moduleRegistry.registerModule(new ChatModule());
      ClientContext.moduleRegistry.registerModule(new MapModule());
      ClientContext.moduleRegistry.registerModule(new CryptoModule());
      ClientContext.moduleRegistry.registerModule(new IndicatorModule());
   }

   private static void migrateLegacyMetricsPart(
      JsonObject configuration,
      JsonObject legacySettings,
      JsonObject legacyHud,
      String moduleName,
      String legacySettingName,
      boolean defaultValue,
      String... copiedSettings
   ) {
      boolean enabled = defaultValue;
      JsonElement settingElement = legacySettings.get(legacySettingName);
      if (settingElement != null && settingElement.isJsonPrimitive()) {
         try {
            enabled = settingElement.getAsBoolean();
         } catch (RuntimeException ignoredInvalidValue) {
            enabled = defaultValue;
         }
      }
      if (!enabled || configuration.has(moduleName)) {
         return;
      }
      JsonObject partConfiguration = new JsonObject();
      partConfiguration.addProperty("enabled", true);
      JsonObject partSettings = new JsonObject();
      for (String copiedSetting : copiedSettings) {
         JsonElement copied = legacySettings.get(copiedSetting);
         if (copied != null) {
            partSettings.add(copiedSetting, copied.deepCopy());
         }
      }
      partConfiguration.add("settings", partSettings);
      if (legacyHud != null) {
         partConfiguration.add("hud", legacyHud.deepCopy());
      }
      configuration.add(moduleName, partConfiguration);
   }

   // The old "Metrics" widget held every info row in one element. Split those
   // rows into separate widgets while keeping the user's enabled parts and
   // placement on the first load after the split.
   private static void migrateLegacyMetrics(JsonObject configuration) {
      JsonElement legacyElement = configuration.get("Metrics");
      if (!(legacyElement instanceof JsonObject legacy)) {
         return;
      }
      JsonObject legacySettings = legacy.get("settings") instanceof JsonObject settings ? settings : new JsonObject();
      JsonObject legacyHud = legacy.get("hud") instanceof JsonObject hud ? hud : null;
      boolean legacyEnabled = legacy.has("enabled")
         && legacy.get("enabled").isJsonPrimitive()
         && legacy.get("enabled").getAsBoolean();
      if (legacyEnabled) {
         migrateLegacyMetricsPart(configuration, legacySettings, legacyHud, "InfoSpeed", "Speed", true, "BPS");
         migrateLegacyMetricsPart(configuration, legacySettings, legacyHud, "InfoTPS", "TPS", true);
         migrateLegacyMetricsPart(configuration, legacySettings, legacyHud, "InfoPing", "Ping", true);
         migrateLegacyMetricsPart(configuration, legacySettings, legacyHud, "InfoFPS", "FPS", true);
         migrateLegacyMetricsPart(configuration, legacySettings, legacyHud, "InfoServerBrand", "ServerBrand", true);
         migrateLegacyMetricsPart(configuration, legacySettings, legacyHud, "InfoDurability", "Durability", false);
         migrateLegacyMetricsPart(configuration, legacySettings, legacyHud, "InfoChest", "Chest", false, "Double");
         migrateLegacyMetricsPart(configuration, legacySettings, legacyHud, "InfoShulkers", "Shulkers", false);
      }
      configuration.remove("Metrics");
   }

   @Override
   public void fromJson(JsonElement json) {
      JsonObject configuration = json.getAsJsonObject();
      migrateLegacyMetrics(configuration);
      configuration.entrySet().stream()
         .sorted(Comparator.comparing(entry -> {
            try {
               JsonElement moduleJson = entry.getValue();
               JsonObject moduleConfiguration = moduleJson.getAsJsonObject();
               String hudKey = "hud";
               JsonObject hudConfiguration = moduleConfiguration.getAsJsonObject(hudKey);
               String indexKey = "index";
               JsonElement indexJson = hudConfiguration.get(indexKey);
               int index = indexJson.getAsInt();
               return index;
            } catch (Throwable failure) {
               return Integer.valueOf(0);
            }
         }))
         .map(entry -> new SimpleEntry<>(findConfiguredModule(entry), entry.getValue()))
         .filter(entry -> entry.getKey() instanceof HudWidgetModule)
         .forEach(entry -> {
            try {
               Module module = (Module)entry.getKey();
               JsonElement moduleJson = (JsonElement)entry.getValue();
               module.fromJson(moduleJson);
            } catch (Exception failure) {
               ClientAccess.logger.warn("Could not load HUD config for {}", entry.getKey(), failure);
            }
         });
   }

   private static Module findConfiguredModule(Entry configurationEntry) {
      ModuleRegistry registry = ClientContext.moduleRegistry;
      Predicate<Module> matchesName = candidate -> {
         String configName = candidate.getConfigName();
         String entryName = (String)configurationEntry.getKey();
         return configName.equalsIgnoreCase(entryName);
      };
      Optional match = registry.findFirst(matchesName);
      return (Module)match.orElse(null);
   }

   @Override
   public JsonElement toJson() {
      JsonObject configuration = new JsonObject();
      ModuleRegistry registry = ClientContext.moduleRegistry;
      Iterator modules = ((List)registry.getRegistry()).iterator();

      while (modules.hasNext()) {
         Module module = (Module)modules.next();
         if (module instanceof HudWidgetModule) {
            try {
               String configName = module.getConfigName();
               JsonElement moduleJson = module.toJson();
               configuration.add(configName, moduleJson);
            } catch (Exception failure) {
               ClientAccess.logger.warn("Could not save HUD config for {}", module.getConfigName(), failure);
            }
         }
      }

      return configuration;
   }

   @Override
   public String getConfigName() {
      return "hud.json";
   }

   @EventHandler
   private void refreshHudAnchors(ClientInitializationEvent event) {
      ModuleRegistry registry = ClientContext.moduleRegistry;
      Iterator modules = ((List)registry.getRegistry()).iterator();

      while (modules.hasNext()) {
         Module module = (Module)modules.next();
         if (module instanceof HudWidgetModule widget) {
            widget.setAnchor(widget.getAnchor());
         }
      }
   }

}
