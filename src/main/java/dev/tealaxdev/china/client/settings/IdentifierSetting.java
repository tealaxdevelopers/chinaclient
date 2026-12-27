package dev.tealaxdev.china.client.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.tealaxdev.china.client.config.JsonUtils;
import dev.tealaxdev.china.client.utils.collections.NamedIdentifier;
import java.util.function.Predicate;

public final class IdentifierSetting extends Setting<NamedIdentifier> {

   public IdentifierSetting(String name, NamedIdentifier defaultValue) {
      super(name, defaultValue);
   }

   public IdentifierSetting(String name, NamedIdentifier defaultValue, Predicate<? super NamedIdentifier> visibility) {
      super(name, defaultValue, visibility);
   }

   @Override
   public void fromJson(JsonElement element) {
      if (element == null || !element.isJsonObject()) {
         return;
      }
      JsonObject object = element.getAsJsonObject();
      if (JsonUtils.hasProperties(object, "name", "category")) {
         JsonElement nameElement = object.get("name");
         JsonElement categoryElement = object.get("category");
         if (nameElement == null || !nameElement.isJsonPrimitive() || categoryElement == null || !categoryElement.isJsonPrimitive()) {
            return;
         }
         String name = nameElement.getAsString();
         String category = categoryElement.getAsString();
         NamedIdentifier identifier = new NamedIdentifier(category, name);
         this.setValue(identifier);
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject object = new JsonObject();
      NamedIdentifier identifier = this.getValue();
      if (identifier != null) {
         object.addProperty("name", identifier.getName());
         object.addProperty("category", identifier.getCategory());
      }
      return object;
   }

   @Override
   public void parseValue(String value) {
      if (value == null) {
         return;
      }
      String[] parts = value.split(":");
      if (parts.length == 1) {
         NamedIdentifier identifier = new NamedIdentifier(value);
         this.setValue(identifier);
      } else if (parts.length == 2) {
         NamedIdentifier identifier = new NamedIdentifier(parts[0], parts[1]);
         this.setValue(identifier);
      }
   }
}
