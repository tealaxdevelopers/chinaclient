package dev.tealaxdev.china.client.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.tealaxdev.china.client.config.EnumJsonConverter;
import java.util.function.Predicate;

public final class EnumSetting<E extends Enum<E> & NamedEntry> extends Setting<E> implements CyclingTextSetting {
   private final EnumJsonConverter<E> converter;

   public EnumSetting(String name, E defaultValue, Predicate<? super E> visibility) {
      super(name, defaultValue, visibility);
      this.converter = new EnumJsonConverter<>(defaultValue.getDeclaringClass());
      if (!((Object)defaultValue instanceof NamedEntry)) {
         throw new IllegalArgumentException();
      }
   }

   public EnumSetting(String name, E defaultValue) {
      super(name, defaultValue);
      this.converter = new EnumJsonConverter<>(defaultValue.getDeclaringClass());
      if (!((Object)defaultValue instanceof NamedEntry)) {
         throw new IllegalArgumentException();
      }
   }

   @Override
   public boolean matchesText(String text) {
      // Aliases count as a match: cycling from a legacy name must continue
      // from the current value instead of jumping to the first option.
      return this.converter.matches(this.getValue(), text);
   }

   @Override
   public void fromJson(JsonElement json) {
      if (json == null || !json.isJsonPrimitive()) {
         return;
      }
      EnumJsonConverter<E> converter = this.converter;
      // Unknown names must leave the setting untouched instead of silently
      // snapping it to the first constant.
      E match = converter.find(json);
      if (match != null) {
         this.setValue(match);
      }
   }

   @Override
   public JsonElement toJson() {
      EnumJsonConverter<E> converter = this.converter;
      E value = this.getValue();
      return converter.toJson(value);
   }

   @Override
   public void setValueFromText(String text) {
      if (text == null) {
         return;
      }
      this.fromJson(new JsonPrimitive(text));
   }

   @Override
   public void parseValue(String text) {
      CyclingTextSetting.super.parseValue(text);
   }
}
