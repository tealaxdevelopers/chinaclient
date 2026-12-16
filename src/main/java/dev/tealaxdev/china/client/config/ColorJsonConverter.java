package dev.tealaxdev.china.client.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.awt.Color;
import org.jetbrains.annotations.NotNull;

public final class ColorJsonConverter {

   @NotNull
   public Color fromJson(JsonElement json) {
      if (json == null || json.isJsonNull()) {
         return Color.WHITE;
      }
      if (json.isJsonArray()) {
         JsonArray array = json.getAsJsonArray();
         try {
            if (array.size() >= 4) {
               return new Color(
                  clamp(array.get(0).getAsInt()),
                  clamp(array.get(1).getAsInt()),
                  clamp(array.get(2).getAsInt()),
                  clamp(array.get(3).getAsInt())
               );
            } else if (array.size() >= 3) {
               return new Color(
                  clamp(array.get(0).getAsInt()),
                  clamp(array.get(1).getAsInt()),
                  clamp(array.get(2).getAsInt()),
                  255
               );
            }
         } catch (RuntimeException malformedComponents) {
            // A truncated or non-numeric entry must not abort the whole config load.
            return Color.WHITE;
         }
      } else if (json.isJsonObject()) {
         var obj = json.getAsJsonObject();
         if (obj.has("rgba")) {
            return fromJson(obj.get("rgba"));
         }
         int r = getInt(obj, 255, "red", "r");
         int g = getInt(obj, 255, "green", "g");
         int b = getInt(obj, 255, "blue", "b");
         int a = getInt(obj, 255, "alpha", "a");
         return new Color(clamp(r), clamp(g), clamp(b), clamp(a));
      } else if (json.isJsonPrimitive()) {
         var prim = json.getAsJsonPrimitive();
         if (prim.isNumber()) {
            try {
               return new Color(prim.getAsInt(), true);
            } catch (RuntimeException malformedNumber) {
               // Fractional or out-of-range numbers used to escape as an exception.
               return Color.WHITE;
            }
         } else if (prim.isString()) {
            try {
               String s = prim.getAsString().trim();
               if (s.startsWith("#")) {
                  s = s.substring(1);
               }
               // Match ColorUtils.parseHexColor: #RGB is shorthand for #RRGGBB.
               // Without expansion 0xFFF becomes RGB 0x000FFF instead of white.
               if (s.length() == 3) {
                  s = "" + s.charAt(0) + s.charAt(0) + s.charAt(1) + s.charAt(1) + s.charAt(2) + s.charAt(2);
               }
               // Match ColorUtils.parseHexColor: only 6 (RGB) and 8 (ARGB)
               // digits are valid here (3 was expanded above). Other lengths
               // used to be parsed silently into a wrong color.
               if (s.length() != 6 && s.length() != 8) {
                  return Color.WHITE;
               }
               long val = Long.parseLong(s, 16);
               return s.length() == 6 ? new Color((int) val, false) : new Color((int) val, true);
            } catch (Exception ignored) {
            }
         }
      }
      return Color.WHITE;
   }

   private static int clamp(int component) {
      return Math.max(0, Math.min(255, component));
   }

   private static int getInt(com.google.gson.JsonObject obj, int fallback, String... keys) {
      for (String k : keys) {
         if (obj.has(k)) {
            try {
               return obj.get(k).getAsInt();
            } catch (Exception ignored) {
            }
         }
      }
      return fallback;
   }

   @NotNull
   public JsonElement toJson(Color color) {
      JsonArray array = new JsonArray();
      array.add(color.getRed());
      array.add(color.getGreen());
      array.add(color.getBlue());
      array.add(color.getAlpha());
      return array;
   }

}
