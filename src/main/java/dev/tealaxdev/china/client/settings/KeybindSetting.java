package dev.tealaxdev.china.client.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.tealaxdev.china.client.modules.Keybind;
import dev.tealaxdev.china.client.utils.KeyUtils;

public final class KeybindSetting extends Setting<Keybind> {

   public KeybindSetting(String name, Keybind defaultValue) {
      super(name, defaultValue);
   }

   public KeybindSetting(String name) {
      this(name, Keybind.UNBOUND);
   }

   @Override
   public void fromJson(JsonElement json) {
      if (json == null) {
         return;
      }
      try {
         if (json.isJsonObject()) {
            JsonObject object = json.getAsJsonObject();
            JsonElement keyElement = object.has("key") ? object.get("key") : object.get("code");
            if (keyElement == null || !keyElement.isJsonPrimitive()) {
               return;
            }
            int code = keyElement.getAsInt();
            boolean mouse = object.has("mouse") && object.get("mouse").getAsBoolean();
            Keybind.Mode mode = object.has("state")
               ? Keybind.Mode.fromSerializedName(object.get("state").getAsString())
               : Keybind.Mode.TOGGLE;
            this.setValue(new Keybind(code, mode, mouse));
         } else if (json.isJsonPrimitive()) {
            this.parseValue(json.getAsString());
         }
      } catch (RuntimeException invalid) {
         // Keep the previous binding when the config entry is malformed.
      }
   }

   @Override
   public JsonElement toJson() {
      Keybind binding = this.getValue() == null ? Keybind.UNBOUND : this.getValue();
      JsonObject object = new JsonObject();
      object.addProperty("key", binding.code());
      object.addProperty("state", binding.mode().getSerializedName());
      object.addProperty("mouse", binding.mouse());
      return object;
   }

   @Override
   public void parseValue(String text) {
      if (text == null) {
         return;
      }
      String trimmed = text.trim();
      if (trimmed.isEmpty()
         || trimmed.equalsIgnoreCase("none")
         || trimmed.equalsIgnoreCase("unbound")
         || trimmed.equalsIgnoreCase("clear")) {
         this.setValue(Keybind.UNBOUND);
         return;
      }
      try {
         int code = Integer.parseInt(trimmed);
         this.setValue(new Keybind(code, Keybind.Mode.TOGGLE, false));
      } catch (NumberFormatException notANumber) {
         try {
            this.setValue(KeyUtils.parseKeybind(trimmed));
         } catch (RuntimeException invalid) {
            // Unknown key name: keep the previous binding.
         }
      }
   }
}
