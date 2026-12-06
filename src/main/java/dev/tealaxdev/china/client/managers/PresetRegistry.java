package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.config.PresetData;
import dev.tealaxdev.china.client.utils.FileUtils;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.managers.Registry;
import dev.tealaxdev.china.client.settings.options.PresetCategory;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class PresetRegistry extends Registry<PresetData> implements ClientAccess {
   private final PresetCategory category;
   private final Path directory;

   public PresetRegistry(PresetCategory category) {
      this.directory = category.getDirectory();
      this.category = category;
   }

   public boolean applyPreset(String name) {
      synchronized (this.getRegistry()) {
         Iterator<PresetData> presets = this.getRegistry().iterator();
         while (presets.hasNext()) {
            PresetData preset = presets.next();
            String presetName = preset.getName();
            if (presetName.equalsIgnoreCase(name)) {
               PresetCategory category = this.category;
               JsonObject contents = preset.contents();
               // fromJson strips keys from the object it receives; applying the
               // live preset contents twice would lose settings permanently.
               category.fromJson(contents.deepCopy());
               return true;
            }
         }
         return false;
      }
   }

   public PresetData getPreset(String name) {
      synchronized (this.getRegistry()) {
         for (PresetData preset : this.entries) {
            if (preset.getName().equalsIgnoreCase(name)) {
               return preset;
            }
         }
         return null;
      }
   }

   public void restorePreset(PresetData preset) throws IOException {
      this.restorePreset(preset, preset.getName());
   }

   public void restorePreset(PresetData preset, String replacedName) throws IOException {
      synchronized (this.getRegistry()) {
         this.writePresetForUndo(preset);
         Path replacedPath = this.directory.resolve(replacedName + ".json");
         Path restoredPath = this.directory.resolve(preset.getName() + ".json");
         if (!replacedName.equals(preset.getName()) && Files.exists(replacedPath)
            && !Files.isSameFile(replacedPath, restoredPath)) {
            Files.delete(replacedPath);
         }
         this.entries.removeIf(candidate -> candidate.getName().equalsIgnoreCase(preset.getName()));
         this.entries.add(preset);
      }
   }

   private void writePresetForUndo(PresetData preset) throws IOException {
      Path temporary = Files.createTempFile(this.directory, ".cnclient-preset-", ".tmp");
      try {
         FileUtils.writeUtf8(temporary, ClientAccess.gson.toJson(preset.contents()));
         Files.move(temporary, this.directory.resolve(preset.getName() + ".json"),
            StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } finally {
         Files.deleteIfExists(temporary);
      }
   }

   public void deletePresetForUndo(String name) throws IOException {
      synchronized (this.getRegistry()) {
         Path path = this.directory.resolve(name + ".json");
         if (Files.isDirectory(path)) {
            throw new IOException("Preset path is a directory: " + path.getFileName());
         }
         Files.deleteIfExists(path);
         this.entries.removeIf(candidate -> candidate.getName().equalsIgnoreCase(name));
      }
   }

   public void renamePresetForUndo(String sourceName, String targetName, PresetData previousTarget, PresetData source) throws IOException {
      synchronized (this.getRegistry()) {
         if (source == null) {
            throw new IOException("Preset no longer exists: " + sourceName);
         }
         Path sourcePath = this.directory.resolve(sourceName + ".json");
         Path targetPath = this.directory.resolve(targetName + ".json");
         if (!Files.isRegularFile(sourcePath)) {
            throw new IOException("Preset file no longer exists: " + sourcePath.getFileName());
         }
         Files.move(sourcePath, targetPath);
         try {
            if (previousTarget != null) {
               this.writePresetForUndo(previousTarget);
            }
         } catch (IOException failure) {
            try {
               Files.move(targetPath, sourcePath);
            } catch (IOException rollbackFailure) {
               failure.addSuppressed(rollbackFailure);
            }
            throw failure;
         }
         this.entries.removeIf(candidate -> candidate.getName().equalsIgnoreCase(sourceName));
         this.entries.add(new PresetData(targetName, source.contents()));
         if (previousTarget != null) {
            this.entries.add(previousTarget);
         }
      }
   }

   public static boolean isValidPresetName(String name) {
      if (name == null) {
         return false;
      }
      String trimmed = name.trim();
      if (trimmed.isEmpty() || !trimmed.equals(name) || name.length() > 64) {
         return false;
      }
      for (char invalid : new char[]{'/', '\\', ':', '*', '?', '"', '<', '>', '|'}) {
         if (name.indexOf(invalid) >= 0) {
            return false;
         }
      }
      return !name.contains("..");
   }

   public void savePreset(String name) throws IOException {
      synchronized (this.getRegistry()) {
         if (!isValidPresetName(name)) {
            throw new IOException("Invalid preset name");
         }
         PresetData preset = new PresetData(name, this.category.toJson().getAsJsonObject());
         preset.saveToDirectory(this.directory);
         // Dosyaya başarılı yazıldıktan sonra bellekteki listeyi güncelle; disk
         // yazısı başarısız olursa eski preset kaybolmasın ve eşiz tutarsızlık
         // oluşmasın.
         this.entries.removeIf((Predicate<PresetData>)candidate -> candidate.getName().equalsIgnoreCase(name));
         this.entries.add(preset);
      }
   }

   public boolean deletePreset(String name) {
      synchronized (this.getRegistry()) {
         if (!isValidPresetName(name)) {
            return false;
         }
         File file = this.directory.resolve(name + ".json").toFile();
         if (file.exists() && !file.delete()) {
            ClientAccess.logger.warn("Could not delete preset file '{}': preset '{}' was kept", file, name);
            return false;
         }
         return this.entries.removeIf((Predicate<PresetData>)candidate -> candidate.getName().equalsIgnoreCase(name));
      }
   }

   public boolean renamePreset(String oldName, String newName) {
      synchronized (this.getRegistry()) {
         if (!isValidPresetName(newName) || oldName.equalsIgnoreCase(newName) || this.getPreset(newName) != null) {
            return false;
         }

         PresetData preset = this.getPreset(oldName);
         if (preset == null) {
            return false;
         }

         Path sourcePath = this.directory.resolve(oldName + ".json");
         if (Files.exists(sourcePath)) {
            Path targetPath = this.directory.resolve(newName + ".json");
            try {
               Files.move(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException moveFailure) {
               ClientAccess.logger.warn("Could not rename preset '{}' to '{}'", oldName, newName, moveFailure);
               return false;
            }
         } else {
            try {
               new PresetData(newName, preset.contents()).saveToDirectory(this.directory);
            } catch (IOException writeFailure) {
               writeFailure.printStackTrace();
               return false;
            }
         }

         this.entries.removeIf((Predicate<PresetData>)candidate -> candidate.getName().equalsIgnoreCase(oldName));
         this.entries.add(new PresetData(newName, preset.contents()));
         return true;
      }
   }

   public void loadPresets() {
      synchronized (this.getRegistry()) {
         File directoryFile = this.directory.toFile();
         File[] files = directoryFile.listFiles();
         if (files == null) {
            // Keep the in-memory presets when the directory cannot be read.
            return;
         }
         this.entries.clear();
         try {
            for (File file : files) {
               String fileName = file.getName();
               if (fileName.endsWith(".json") && file.length() > 0L) {
                  try {
                     String jsonText = FileUtils.readUtf8(file.toPath());
                     JsonObject contents = JsonParser.parseString(jsonText).getAsJsonObject();
                     if (contents != null) {
                        Collection<PresetData> loadedPresets = this.entries;
                        loadedPresets.add(new PresetData(fileName.substring(0, fileName.length() - ".json".length()), contents));
                     }
                  } catch (Throwable entryFailure) {
                     entryFailure.printStackTrace();
                  }
               }
            }
         } catch (Exception directoryFailure) {
            directoryFailure.printStackTrace();
         }
      }
   }

   public boolean copyPreset(String sourceName, String targetName) {
      synchronized (this.getRegistry()) {
         if (!isValidPresetName(targetName)) {
            return false;
         }
         if (this.getPreset(targetName) != null) {
            return false;
         }

         Iterator<PresetData> presets = this.entries.iterator();
         while (presets.hasNext()) {
            PresetData preset = presets.next();
            String presetName = preset.getName();
            if (presetName.equalsIgnoreCase(sourceName)) {
               try {
                  // Presets are always stored as <name>.json; the previous code
                  // wrote the bare name, which loadPresets() then ignored.
                  Path copyPath = this.directory.resolve(targetName + ".json");
                  Gson gson = ClientAccess.gson;
                  JsonObject contents = preset.contents();
                  String serializedContents = gson.toJson(contents);
                  FileUtils.writeUtf8(copyPath, serializedContents);
                  Collection<PresetData> copiedPresets = this.entries;
                  copiedPresets.add(new PresetData(targetName, preset.contents()));
                  return true;
               } catch (IOException writeFailure) {
                  writeFailure.printStackTrace();
                  return false;
               }
            }
         }
         return false;
      }
   }

   public void savePresetByExactName(String name) throws IOException {
      synchronized (this.getRegistry()) {
         Iterator<PresetData> presets = this.entries.iterator();
         while (presets.hasNext()) {
            PresetData preset = presets.next();
            if (preset.getName().equals(name)) {
               preset.saveToDirectory(this.directory);
            }
         }
      }
   }

   public void forEachPreset(Consumer consumer) {
      synchronized (this.getRegistry()) {
         this.getRegistry().forEach(consumer);
      }
   }

   public void saveAllPresets() {
      synchronized (this.getRegistry()) {
         Iterator<PresetData> presets = this.entries.iterator();
         while (presets.hasNext()) {
            PresetData preset = presets.next();
            try {
               preset.saveToDirectory(this.directory);
            } catch (IOException writeFailure) {
               writeFailure.printStackTrace();
            }
         }
      }
   }
}
