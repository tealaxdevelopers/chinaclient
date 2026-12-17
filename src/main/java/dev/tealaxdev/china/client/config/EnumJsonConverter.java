package dev.tealaxdev.china.client.config;

import dev.tealaxdev.china.client.utils.ExperimentalFeatures;

import dev.tealaxdev.china.client.settings.NamedEntry;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class EnumJsonConverter<E extends Enum<E>> {
   private final Class<E> enumClass;

   public EnumJsonConverter(Class<E> enumClass) {
      this.enumClass = enumClass;
   }

   public JsonElement toJson(Enum value) {
      if (value instanceof NamedEntry namedValue) {
         return new JsonPrimitive(namedValue.getName());
      } else {
         throw new IllegalArgumentException();
      }
   }

   public static int findSelectableIndex(Enum value) {
      int selectableIndex = 0;

      for (Enum candidate : (Enum[])value.getDeclaringClass().getEnumConstants()) {
         if (ExperimentalFeatures.isEnumConstantHidden(candidate)) {
            continue;
         }

         if (candidate.name().equalsIgnoreCase(value.name())) {
            return selectableIndex;
         }

         selectableIndex++;
      }

      return -1;
   }

   /** Exact (case-insensitive) match by display name or alias, or null when nothing matches. */
   public E find(JsonElement json) {
      if (json == null || !json.isJsonPrimitive()) {
         return null;
      }
      String jsonName = json.getAsString();
      for (E candidate : this.enumClass.getEnumConstants()) {
         if (!(candidate instanceof NamedEntry namedCandidate)) {
            throw new IllegalArgumentException();
         }

         if (!ExperimentalFeatures.isEnumConstantHidden(candidate)
            && matchesNameOrAlias(namedCandidate, jsonName)) {
            return candidate;
         }
      }
      return null;
   }

   /** True when the text names the given value by display name or alias. */
   public boolean matches(E value, String text) {
      if (value == null || text == null) {
         return false;
      }
      if (!(value instanceof NamedEntry namedValue)) {
         throw new IllegalArgumentException();
      }
      return matchesNameOrAlias(namedValue, text);
   }

   private static boolean matchesNameOrAlias(NamedEntry candidate, String text) {
      if (text.equalsIgnoreCase(candidate.getName())) {
         return true;
      }
      for (String alias : candidate.getAliases()) {
         if (text.equalsIgnoreCase(alias)) {
            return true;
         }
      }
      return false;
   }

   public E fromJson(JsonElement json) {
      // A missing, unknown or non-primitive entry falls through to the default
      // instead of throwing on getAsString() while a config is loaded. Aliases
      // resolve here too, so a renamed display name keeps old configs working.
      E match = this.find(json);
      if (match != null) {
         return match;
      }
      for (E candidate : this.enumClass.getEnumConstants()) {
         // The fallback must never hand out a hidden @Experimental constant.
         if (!ExperimentalFeatures.isEnumConstantHidden(candidate)) {
            return candidate;
         }
      }
      return this.enumClass.getEnumConstants()[0];
   }

   public static Enum nextValue(Enum value) {
      Enum[] constants = (Enum[])value.getDeclaringClass().getEnumConstants();
      Enum firstSelectable = null;
      boolean currentFound = false;

      for (Enum candidate : constants) {
         if (ExperimentalFeatures.isEnumConstantHidden(candidate)) {
            continue;
         }

         if (firstSelectable == null) {
            firstSelectable = candidate;
         }

         if (!currentFound) {
            if (candidate.name().equalsIgnoreCase(value.name())) {
               currentFound = true;
            }
            continue;
         }

         return candidate;
      }

      return firstSelectable != null ? firstSelectable : constants[0];
   }

   public static String getName(Enum value) {
      if (value instanceof NamedEntry namedValue) {
         return namedValue.getName();
      } else {
         throw new IllegalArgumentException();
      }
   }

}
