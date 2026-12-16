package dev.tealaxdev.china.client.config;

import dev.tealaxdev.china.client.utils.FileUtils;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.settings.NamedEntry;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Path;

public record PresetData(String name, JsonObject contents) implements ClientAccess, NamedEntry {
   @Override
   public String getName() {
      return this.name;
   }

   public void saveToDirectory(Path directory) throws IOException {
      String presetName = this.name;
      if (presetName == null || presetName.isBlank()) {
         throw new IOException("Preset name is empty");
      }
      Path targetPath = directory.resolve(presetName + ".json").normalize();
      // Defense in depth: preset names are validated at the command layer, but
      // a name loaded from an existing file must never escape the directory.
      if (!targetPath.startsWith(directory.normalize())) {
         throw new IOException("Preset path escapes its directory: " + presetName);
      }
      Gson gson = ClientAccess.gson;
      JsonObject contents = this.contents();
      String serializedContents = gson.toJson(contents);
      FileUtils.writeUtf8(targetPath, serializedContents);
   }
}
