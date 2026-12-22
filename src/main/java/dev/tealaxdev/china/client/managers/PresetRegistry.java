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
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class PresetRegistry extends Registry<PresetData> implements ClientAccess {
   private static final String ORDER_FILE_NAME = "order.txt";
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
               // A malformed preset file must fail alone instead of aborting a
               // batch (AutoPreset applies several categories in a row).
               try {
                  category.fromJson(contents.deepCopy());
               } catch (RuntimeException applyFailure) {
                  ClientAccess.logger.warn("Could not apply preset '{}'", presetName, applyFailure);
                  return false;
               }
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
      // Undo entries replay names that came from disk or the command layer; a
      // name that escapes the preset directory must never be written to disk.
      if (!isValidPresetName(preset.getName())) {
         throw new IOException("Invalid preset name: " + preset.getName());
      }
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
         // Deep copy: the renamed preset must not share its mutable contents
         // object with the source entry (an edit to one would corrupt both).
         this.entries.add(new PresetData(targetName, source.contents().deepCopy()));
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
         List<PresetData> orderedPresets = new ArrayList<>(this.entries);
         int previousIndex = -1;
         for (int presetIndex = 0; presetIndex < orderedPresets.size(); presetIndex++) {
            if (orderedPresets.get(presetIndex).getName().equalsIgnoreCase(name)) {
               previousIndex = presetIndex;
               break;
            }
         }
         orderedPresets.removeIf((Predicate<PresetData>)candidate -> candidate.getName().equalsIgnoreCase(name));
         int insertIndex = previousIndex == -1 ? orderedPresets.size() : Math.min(previousIndex, orderedPresets.size());
         orderedPresets.add(insertIndex, preset);
         this.entries.clear();
         this.entries.addAll(orderedPresets);
         this.saveOrder();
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
         boolean removed = this.entries.removeIf((Predicate<PresetData>)candidate -> candidate.getName().equalsIgnoreCase(name));
         if (removed) {
            this.saveOrder();
         }
         return removed;
      }
   }

   public boolean renamePreset(String oldName, String newName) {
      synchronized (this.getRegistry()) {
         // Both ends reach the filesystem; validate the source as well, not
         // only the target.
         if (!isValidPresetName(oldName) || !isValidPresetName(newName) || oldName.equalsIgnoreCase(newName) || this.getPreset(newName) != null) {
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
               ClientAccess.logger.warn("Could not save preset '{}' as '{}'", oldName, newName, writeFailure);
               return false;
            }
         }

         this.entries.removeIf((Predicate<PresetData>)candidate -> candidate.getName().equalsIgnoreCase(oldName));
         this.entries.add(new PresetData(newName, preset.contents().deepCopy()));
         this.saveOrder();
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
         // Deterministic base order: presets missing from order.txt keep the
         // directory order, which the filesystem does not guarantee.
         java.util.Arrays.sort(files, java.util.Comparator.comparing(File::getName));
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
                     ClientAccess.logger.warn("Could not load preset file '{}'; skipping it", fileName, entryFailure);
                  }
               }
            }
         } catch (Exception directoryFailure) {
            ClientAccess.logger.warn("Could not read preset directory", directoryFailure);
         }
         this.applySavedOrder();
      }
   }

   /**
    * Moves an already loaded preset to a new position and persists the order.
    *
    * @param name preset name to move (case-insensitive)
    * @param targetIndex desired index after the move, clamped to the list size
    */
   public void movePreset(String name, int targetIndex) {
      synchronized (this.getRegistry()) {
         List<PresetData> orderedPresets = new ArrayList<>(this.entries);
         int sourceIndex = -1;
         for (int presetIndex = 0; presetIndex < orderedPresets.size(); presetIndex++) {
            if (orderedPresets.get(presetIndex).getName().equalsIgnoreCase(name)) {
               sourceIndex = presetIndex;
               break;
            }
         }
         if (sourceIndex == -1) {
            return;
         }

         PresetData movedPreset = orderedPresets.remove(sourceIndex);
         int boundedTarget = Math.max(0, Math.min(targetIndex, orderedPresets.size()));
         orderedPresets.add(boundedTarget, movedPreset);

         this.entries.clear();
         this.entries.addAll(orderedPresets);
         this.saveOrder();
      }
   }

   private void saveOrder() {
      try {
         Path orderPath = this.directory.resolve(ORDER_FILE_NAME);
         StringBuilder orderText = new StringBuilder();
         for (PresetData preset : this.entries) {
            if (orderText.length() > 0) {
               orderText.append('\n');
            }
            orderText.append(preset.getName());
         }
         FileUtils.writeUtf8(orderPath, orderText.toString());
      } catch (IOException orderFailure) {
         ClientAccess.logger.warn("Could not save preset order", orderFailure);
      }
   }

   private void applySavedOrder() {
      Path orderPath = this.directory.resolve(ORDER_FILE_NAME);
      if (!Files.isRegularFile(orderPath)) {
         return;
      }

      List<PresetData> reorderedPresets = new ArrayList<>();
      try {
         List<String> savedNames = Files.readAllLines(orderPath);
         for (String savedName : savedNames) {
            String trimmedName = savedName.trim();
            if (trimmedName.isEmpty()) {
               continue;
            }
            for (PresetData preset : this.entries) {
               if (!reorderedPresets.contains(preset) && preset.getName().equalsIgnoreCase(trimmedName)) {
                  reorderedPresets.add(preset);
                  break;
               }
            }
         }
      } catch (IOException orderFailure) {
         ClientAccess.logger.warn("Could not read preset order", orderFailure);
         return;
      }

      // Presets created since the order was written keep their file order.
      for (PresetData preset : this.entries) {
         if (!reorderedPresets.contains(preset)) {
            reorderedPresets.add(preset);
         }
      }
      this.entries.clear();
      this.entries.addAll(reorderedPresets);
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
                  copiedPresets.add(new PresetData(targetName, preset.contents().deepCopy()));
                  // Every other preset mutation persists the order file; without
                  // this a stale entry for targetName in presets.txt would place
                  // the copy at that old position after a restart.
                  this.saveOrder();
                  return true;
               } catch (IOException writeFailure) {
                  ClientAccess.logger.warn("Could not copy preset '{}' to '{}'", sourceName, targetName, writeFailure);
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
               ClientAccess.logger.warn("Could not save preset '{}'", preset.getName(), writeFailure);
            }
         }
      }
   }
}
