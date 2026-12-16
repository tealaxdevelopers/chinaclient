package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.utils.inventory.Kit;
import dev.tealaxdev.china.client.utils.network.AutoPresetServerEntry;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ConnectScreenConnectEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.settings.JsonConfigurable;
import dev.tealaxdev.china.client.settings.options.PresetCategory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;

public final class AutoPresetRegistry implements ClientAccess, JsonConfigurable {
   private final Map serverSettings = new HashMap();
   private String lastServer;

   public Collection getServers() {
      return this.serverSettings.keySet();
   }

   public AutoPresetRegistry() {
      ClientAccess.eventBus.subscribe(this);
   }

   @Override
   public void fromJson(JsonElement json) {
      if (!(json instanceof JsonObject root)) {
         return;
      }
      // Reload is authoritative: configuration.load() also runs again on world join,
      // so a server removed from auto.json must not survive and be re-saved.
      this.serverSettings.clear();
      Iterator serverIterator = root.entrySet().iterator();

      while (serverIterator.hasNext()) {
         Entry serverEntry = (Entry)serverIterator.next();
         String server = (String)serverEntry.getKey();
         JsonElement serverJson = (JsonElement)serverEntry.getValue();
         // A non-object server entry used to throw and abort the whole file,
         // dropping every other server's presets.
         if (!(serverJson instanceof JsonObject settingsJson)) {
            ClientAccess.logger.warn("Skipping malformed auto preset entry for server '{}'", server);
            continue;
         }
         Iterator settingIterator = settingsJson.entrySet().iterator();

         while (settingIterator.hasNext()) {
            Entry settingEntry = (Entry)settingIterator.next();
            String categoryName = (String)settingEntry.getKey();
            PresetCategory category = PresetCategory.findByName(categoryName);
            JsonElement presetJson = (JsonElement)settingEntry.getValue();
            if (category == null || !presetJson.isJsonPrimitive()) {
               continue;
            }
            String presetName = presetJson.getAsString();
            this.setPreset(server, category, presetName);
         }

         JsonElement kitJson = settingsJson.get("kit");
         if (kitJson != null && kitJson.isJsonPrimitive()) {
            this.setKit(server, kitJson.getAsString());
         }
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject root = new JsonObject();
      Iterator serverIterator = this.serverSettings.values().iterator();

      while (serverIterator.hasNext()) {
         AutoPresetServerEntry serverSettings = (AutoPresetServerEntry)serverIterator.next();
         JsonObject settingsJson = new JsonObject();

         Iterator presetIterator = serverSettings.getPresets().entrySet().iterator();

         while (presetIterator.hasNext()) {
            Entry presetEntry = (Entry)presetIterator.next();
            PresetCategory category = (PresetCategory)presetEntry.getKey();
            String categoryKey = category.getName().toLowerCase(Locale.ROOT);
            String presetName = (String)presetEntry.getValue();
            settingsJson.addProperty(categoryKey, presetName);
         }

         if (serverSettings.hasKit()) {
            String kitName = serverSettings.getKitName();
            settingsJson.addProperty("kit", kitName);
         }

         String serverName = serverSettings.getServer();
         root.add(serverName, settingsJson);
      }

      return root;
   }

   public boolean removeKit(String server) {
      AutoPresetServerEntry settings = (AutoPresetServerEntry)this.serverSettings.get(server);
      if (settings == null) {
         return false;
      }

      settings.setKitName(null);
      return true;
   }

   @Override
   public String getConfigName() {
      // Relative to the config root so the separator matches the platform;
      // resolving "presets" + "auto.json" as a name breaks on POSIX.
      return ConfigurationManager.ROOT_DIRECTORY
         .relativize(ConfigurationManager.PRESETS_DIRECTORY.resolve("auto.json"))
         .toString();
   }

   public boolean removePreset(String server, PresetCategory category) {
      AutoPresetServerEntry settings = (AutoPresetServerEntry)this.serverSettings.get(server);
      if (settings == null) {
         return false;
      }

      return settings.getPresets().remove(category) != null;
   }

   public void setPreset(
      String server, PresetCategory category, String presetName
   ) {
      AutoPresetServerEntry settings = (AutoPresetServerEntry)this.serverSettings.computeIfAbsent(server, (Function<String, AutoPresetServerEntry>)ignoredServer -> new AutoPresetServerEntry(server));

      settings.getPresets().put(category, presetName);
   }

   @EventHandler
   public void onMinecraftDisconnectEvent(MinecraftDisconnectEvent event) {
      // Allow the same server to re-apply its preset on the next connection.
      this.lastServer = null;
   }

   @EventHandler
   public void onConnectScreenConnectEvent(ConnectScreenConnectEvent event) {
      String serverAddress = event.getServerAddress();
      String previousServer = this.lastServer;
      if (!serverAddress.equalsIgnoreCase(previousServer)) {
         this.lastServer = serverAddress;
         String normalizedServer = serverAddress.toLowerCase(Locale.ROOT);
         AutoPresetServerEntry settings = (AutoPresetServerEntry)this.serverSettings.get(normalizedServer);
         if (settings == null) {
            settings = (AutoPresetServerEntry)this.serverSettings.get(serverAddress);
         }
         if (settings != null) {

            AtomicInteger messageCounter = new AtomicInteger(-2);

            settings.getPresets().forEach((BiConsumer<PresetCategory, String>)(category, presetName) -> {
               ConfigurationManager configurationManager = ClientContext.configurationManager;
               PresetRegistry presetRegistry = configurationManager.getPresetRegistry(category);
               presetRegistry.applyPreset(presetName);
               TaskScheduler schedulerForPreset = ClientContext.taskScheduler;
               Runnable messageForPreset = () -> {
                  int messageId = messageCounter.getAndDecrement();

                  MessageSignature signature = ChatUtils.createSignature(messageId);

                  Object[] messageArguments = new Object[]{presetName};
                  String messageFormat = "Preset %s has been loaded.";
                  String messageText = messageFormat.formatted(messageArguments);
                  ChatUtils.printChat(Component.literal(messageText), signature);
               };
               schedulerForPreset.scheduleRotationTask(messageForPreset, 0);
            });

            if (settings.hasKit()) {
               String kitName = settings.getKitName();
               ClientContext.kitRegistry.findFirst((Predicate<Kit>)kit -> kit.getName().equalsIgnoreCase(kitName))
                  .ifPresent((Consumer<Kit>)matchingKit -> {
                     KitRegistry kitRegistry = ClientContext.kitRegistry;
                     kitRegistry.setCurrentKitName(kitName);
                     TaskScheduler schedulerForKit = ClientContext.taskScheduler;
                     Runnable messageForKit = () -> {
                        int messageId = messageCounter.getAndDecrement();

                        MessageSignature signature = ChatUtils.createSignature(messageId);

                        Object[] messageArguments = new Object[]{kitName};
                        String messageFormat = "Kit %s has been loaded.";
                        String messageText = messageFormat.formatted(messageArguments);
                        ChatUtils.printChat(Component.literal(messageText), signature);
                     };
                     schedulerForKit.scheduleRunTickTask(messageForKit);
                  });
            }
         }
      }
   }

   public boolean removeServer(String server) {
      return this.serverSettings.remove(server) != null;
   }

   public void setKit(String server, String kitName) {
      AutoPresetServerEntry settings = (AutoPresetServerEntry)this.serverSettings.computeIfAbsent(server, (Function<String, AutoPresetServerEntry>)ignoredServer -> new AutoPresetServerEntry(server));

      settings.setKitName(kitName);
   }

}
