/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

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
         if (array.size() >= 4) {
            return new Color(
               array.get(0).getAsInt(),
               array.get(1).getAsInt(),
               array.get(2).getAsInt(),
               array.get(3).getAsInt()
            );
         } else if (array.size() >= 3) {
            return new Color(
               array.get(0).getAsInt(),
               array.get(1).getAsInt(),
               array.get(2).getAsInt(),
               255
            );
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
         return new Color(r, g, b, a);
      } else if (json.isJsonPrimitive()) {
         var prim = json.getAsJsonPrimitive();
         if (prim.isNumber()) {
            return new Color(prim.getAsInt(), true);
         } else if (prim.isString()) {
            try {
               String s = prim.getAsString().trim();
               if (s.startsWith("#")) {
                  s = s.substring(1);
               }
               long val = Long.parseLong(s, 16);
               if (s.length() <= 6) {
                  return new Color((int) val, false);
               } else {
                  return new Color((int) val, true);
               }
            } catch (Exception ignored) {
            }
         }
      }
      return Color.WHITE;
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
