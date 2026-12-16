package dev.tealaxdev.china.client.config;

import dev.tealaxdev.china.client.managers.AbstractRegistry;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.Module;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Base64.Encoder;
import java.util.function.Predicate;

public final class ModulePresetCodec {
   public ModulePresetCodec.DecodedPreset decode(String encodedPreset) {
      if (encodedPreset == null || encodedPreset.isBlank()) {
         throw new IllegalArgumentException("Preset text is empty");
      }
      // Copied presets are often wrapped; the Base64 decoder rejects any
      // whitespace, so strip all of it instead of only line breaks.
      String compactPreset = encodedPreset.replaceAll("\\s+", "");
      String jsonText;
      try {
         jsonText = new String(Base64.getDecoder().decode(compactPreset), StandardCharsets.UTF_8);
      } catch (IllegalArgumentException invalidBase64) {
         throw new IllegalArgumentException("Preset is not valid Base64", invalidBase64);
      }
      JsonElement parsedJson;
      try {
         parsedJson = JsonParser.parseString(jsonText);
      } catch (com.google.gson.JsonParseException invalidJson) {
         throw new IllegalArgumentException("Preset is not valid JSON", invalidJson);
      }
      if (!parsedJson.isJsonObject()) {
         throw new IllegalArgumentException("Preset is not a JSON object");
      }

      JsonObject presetJson = parsedJson.getAsJsonObject();
      String moduleConfigName = LegacyBranding.canonicalModuleName(this.readModuleConfigName(presetJson));
      AbstractRegistry registry = ClientContext.moduleRegistry;
      Predicate<Module> matchesModule = candidateModule -> {
         String candidateName = candidateModule.getConfigName();
         return candidateName.equals(moduleConfigName);
      };
      Module module = (Module)registry.findFirstOrNull(matchesModule);
      if (module == null) {
         throw new IllegalArgumentException("Preset module not found: " + moduleConfigName);
      }
      return new ModulePresetCodec.DecodedPreset(module, presetJson);
   }

   private String readModuleConfigName(JsonObject presetJson) {
      if (presetJson.has("m")) {
         return presetJson.get("m").getAsString();
      } else if (presetJson.has("module")) {
         return presetJson.get("module").getAsString();
      } else {
         throw new IllegalArgumentException("Preset has no module name");
      }
   }

   public String encode(Module module) {
      JsonElement moduleJson = module.toPresetJson();
      JsonObject presetJson = moduleJson.getAsJsonObject();
      presetJson.remove("key");
      presetJson.remove("state");
      presetJson.remove("mouse");
      presetJson.remove("enabled");
      presetJson.remove("drawn");
      String moduleConfigName = module.getConfigName();
      presetJson.addProperty("m", moduleConfigName);
      Encoder base64Encoder = Base64.getEncoder();
      String jsonText = presetJson.toString();
      Charset charset = StandardCharsets.UTF_8;
      byte[] jsonBytes = jsonText.getBytes(charset);
      return base64Encoder.encodeToString(jsonBytes);
   }

   public record DecodedPreset(
      Module module,
      JsonObject json
   ) {
   }
}
