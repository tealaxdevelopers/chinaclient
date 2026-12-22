package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.config.LegacySocialMigration;
import dev.tealaxdev.china.client.config.ModulePresetCodec;
import dev.tealaxdev.china.client.config.PresetUndoState;
import dev.tealaxdev.china.client.render.BundledResourceInstaller;
import dev.tealaxdev.china.client.utils.FileUtils;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.commands.PanicCommand;
import dev.tealaxdev.china.client.settings.JsonConfigurable;
import dev.tealaxdev.china.client.settings.options.PresetCategory;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigurationManager implements ClientAccess {
   public static final Path ROOT_DIRECTORY;
   public static final Path PRESETS_DIRECTORY;
   public static final Path SPAMMER_DIRECTORY;
   public static final Path KILLSAY_DIRECTORY;
   public static final Path TEXTURES_DIRECTORY;
   public static final Path MAPS_DIRECTORY;
   public static final Path CHUNKS_DIRECTORY;
   public static final Path SOUNDS_DIRECTORY;
   public static final Path SHADERS_DIRECTORY;
   public static final Path USER_HOME_MARKER_PATH;
   private final ModulePresetCodec modulePresetCodec = new ModulePresetCodec();
   // Concurrent: load() may run on a registry worker (deferred reload) while
   // the GUI or command suggestion threads read entries through
   // getPresetRegistry(); a plain HashMap must not be structurally modified
   // while another thread reads it.
   private final Map<PresetCategory, PresetRegistry> presetRegistries = new java.util.concurrent.ConcurrentHashMap<>();
   private final BundledResourceInstaller bundledResources = new BundledResourceInstaller();
   private final PresetUndoState presetUndoState = new PresetUndoState();
   private final ConfigurableRegistry configurables = new ConfigurableRegistry();

   public ModulePresetCodec getModulePresetCodec() {
      return this.modulePresetCodec;
   }

   public PresetUndoState getPresetUndoState() {
      return this.presetUndoState;
   }

   /**
    * Applies every configurable's stored config and reloads the preset files.
    *
    * <p>Synchronized: the reload also runs from the game-registry worker
    * ({@code ClientInitializer.reloadDeferredConfiguration}) and from the
    * reload command on the client thread. Both mutate the same registry
    * entries through {@code fromJson}, so they must not interleave.</p>
    */
   public synchronized void load() {
      this.prepareDirectories();

      try {

         LegacySocialMigration.migrate();
      } catch (Throwable ignoredBootstrapFailure) {
         // The legacy migration is best effort: a failure must not abort config loading.
      }

      Iterator<?> configurableIterator = this.configurables.iterator();

      while (configurableIterator.hasNext()) {
         JsonConfigurable configurable = (JsonConfigurable)configurableIterator.next();

         try {
            Path configPath = ROOT_DIRECTORY.resolve(configurable.getConfigName());
            File configFile = configPath.toFile();
            if (configFile.exists()) {
               String configText = FileUtils.readUtf8(configPath);
               JsonElement configJson = JsonParser.parseString(configText);
               configurable.fromJson(configJson.getAsJsonObject());
            }
         } catch (Throwable loadFailure) {
            ClientAccess.logger.warn("Could not load config {}", configurable.getConfigName(), loadFailure);
            this.backupUnreadableConfig(configurable.getConfigName());
         }
      }

      for (PresetCategory presetCategory : PresetCategory.values()) {
         // Keep the same instances across the deferred reload: preset undo
         // actions hold references to the registry that created them.
         PresetRegistry presetRegistry = this.presetRegistries.computeIfAbsent(presetCategory, category -> new PresetRegistry(category));

         presetRegistry.loadPresets();
      }
   }

   /**
    * A config that failed to parse would otherwise be overwritten with defaults on the
    * next save; keep a copy so the user can recover it.
    */
   private void backupUnreadableConfig(String configName) {
      try {
         Path source = ROOT_DIRECTORY.resolve(configName);
         if (Files.isRegularFile(source)) {
            Files.copy(source, ROOT_DIRECTORY.resolve(configName + ".corrupt"),
               java.nio.file.StandardCopyOption.REPLACE_EXISTING);
         }
      } catch (Throwable ignoredBackupFailure) {
         // The backup is best effort; the original load failure was already logged.
      }
   }

   public void prepareDirectories() {
      Path legacyAutoEzPath = ROOT_DIRECTORY.resolve("autoez");
      if (Files.isDirectory(legacyAutoEzPath)) {
         File legacyAutoEz = legacyAutoEzPath.toFile();
         File killsayTarget = KILLSAY_DIRECTORY.toFile();
         // renameTo silently fails when the target exists or the paths are on
         // different drives; fall back to Files.move so the legacy data is
         // not stranded without any trace.
         if (!legacyAutoEz.renameTo(killsayTarget)) {
            try {
               Files.move(legacyAutoEzPath, KILLSAY_DIRECTORY, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException migrationFailure) {
               ClientAccess.logger.warn(
                  "Could not migrate legacy autoez directory to {}; its files remain in {}",
                  KILLSAY_DIRECTORY, legacyAutoEzPath, migrationFailure
               );
            }
         }
      }

      // Built locally instead of in a shared static list: prepareDirectories()
      // is also reachable from the reload command while a concurrent load()
      // iterates, and mutating one static list from both threads could throw.
      List<Path> directories = new ArrayList<>(List.of(
         ROOT_DIRECTORY, PRESETS_DIRECTORY, SPAMMER_DIRECTORY, KILLSAY_DIRECTORY,
         TEXTURES_DIRECTORY, MAPS_DIRECTORY, SOUNDS_DIRECTORY, SHADERS_DIRECTORY, CHUNKS_DIRECTORY
      ));
      for (PresetCategory category : PresetCategory.values()) {
         directories.add(category.getDirectory());
      }
      for (Path path : directories) {
         try {
            Files.createDirectories(path);
         } catch (IOException failure) {
            ClientAccess.logger.warn("Could not create configuration directory {}", path.getFileName(), failure);
         }
      }
      this.bundledResources.installMissingResources();
   }

   static {

      Path parentDirectory = FabricLoader.getInstance().getGameDir();

      ROOT_DIRECTORY = dev.tealaxdev.china.client.config.ClientDataDirectory.migrateLegacy(parentDirectory.resolve("cnclient-fabric"));
      parentDirectory = ROOT_DIRECTORY;

      PRESETS_DIRECTORY = parentDirectory.resolve("presets");
      parentDirectory = ROOT_DIRECTORY;

      SPAMMER_DIRECTORY = parentDirectory.resolve("spammer");
      parentDirectory = ROOT_DIRECTORY;

      KILLSAY_DIRECTORY = parentDirectory.resolve("killsay");
      parentDirectory = ROOT_DIRECTORY;

      TEXTURES_DIRECTORY = parentDirectory.resolve("textures");
      parentDirectory = ROOT_DIRECTORY;

      MAPS_DIRECTORY = parentDirectory.resolve("maps");
      parentDirectory = ROOT_DIRECTORY;

      CHUNKS_DIRECTORY = parentDirectory.resolve("chunks");
      parentDirectory = ROOT_DIRECTORY;

      SOUNDS_DIRECTORY = parentDirectory.resolve("sounds");
      parentDirectory = ROOT_DIRECTORY;

      SHADERS_DIRECTORY = parentDirectory.resolve("shaders");

      String userHome = System.getProperty("user.home");
      USER_HOME_MARKER_PATH = Path.of(userHome, "_____a");
   }

   public PresetRegistry getPresetRegistry(PresetCategory category) {
      return this.presetRegistries.get(category);
   }

   /**
    * Serializes every configurable to disk.
    *
    * <p>Synchronized on the same monitor as {@link #load()}: a save running on
    * the client thread while a deferred load serializes the same registries
    * would otherwise walk them while they are being rebuilt.</p>
    */
   public synchronized void save() {
      if (!PanicCommand.unloaded) {
         Iterator<?> configurableIterator = this.configurables.iterator();

         while (configurableIterator.hasNext()) {
            JsonConfigurable configurable = (JsonConfigurable)configurableIterator.next();

            try {
               Path configPath = ROOT_DIRECTORY.resolve(configurable.getConfigName());
               Gson gsonSnapshot = ClientAccess.gson;
               JsonElement serialized = configurable.toJson();
               JsonObject object = serialized.getAsJsonObject();
               FileUtils.writeUtf8(configPath, gsonSnapshot.toJson(object));
            } catch (Throwable saveFailure) {
               ClientAccess.logger.warn("Could not save config {}", configurable.getConfigName(), saveFailure);
            }
         }
      }
   }

}
