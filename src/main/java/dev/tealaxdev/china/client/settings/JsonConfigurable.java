package dev.tealaxdev.china.client.settings;

import com.google.gson.JsonElement;

public interface JsonConfigurable {
   void fromJson(JsonElement json);

   JsonElement toJson();

   default String getConfigName() {
      return "";
   }
}
