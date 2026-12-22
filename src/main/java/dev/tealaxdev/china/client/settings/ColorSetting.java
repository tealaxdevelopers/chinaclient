package dev.tealaxdev.china.client.settings;

import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.config.ColorJsonConverter;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.client.ColorsModule;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.function.Predicate;

public final class ColorSetting extends Setting<Color> {
   private static ColorsModule colorsModule;
   private final ColorJsonConverter colorCodec = new ColorJsonConverter();
   private boolean rainbow;
   private boolean synced;

   public ColorSetting(String name, Color defaultColor, Predicate<? super Color> visibility) {
      super(name, defaultColor, visibility);
   }

   public ColorSetting(String name, Color defaultColor) {
      super(name, defaultColor);
   }

   static {
      colorsModule = (ColorsModule)ClientContext.getModule(ColorsModule.class);
   }

   @Override
   public Color getValue() {
      return this.getColor();
   }

   public void setRainbow(boolean rainbow) {
      this.rainbow = rainbow;
   }

   public boolean isRainbow() {
      if (colorsModule != null && this == colorsModule.themeColorSetting) {
         return this.rainbow;
      }

      if (!this.rainbow) {
         if (this.isSynced()) {
            ColorSetting themeSetting = colorsModule == null ? null : (ColorSetting)colorsModule.themeColorSetting;

            if (themeSetting != null && themeSetting.isRainbow()) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   /** Raw user-set flag; isRainbow() folds in the synced theme's state. */
   public boolean isRainbowRaw() {
      return this.rainbow;
   }

   public boolean isThemeColor() {
      return colorsModule != null && this == colorsModule.themeColorSetting;
   }

   public void setColor(Color color) {
      if (color == null) {
         return;
      }
      if (this.opaqueColor) {
         super.setValue(new Color(color.hashCode(), false));
      } else {
         super.setValue(color);
      }
   }

   @Override
   public void reset() {
      // Rainbow and sync are part of the setting's state, not of the colour
      // value: resetting only the colour would leave /defaults with a
      // rainbow or theme-synced colour still active.
      this.setRainbow(false);
      this.setSynced(false);
      super.reset();
   }

   @Override
   public void fromJson(JsonElement json) {
      if (json == null || json.isJsonNull()) {
         return;
      }
      try {
         this.readJson(json);
      } catch (RuntimeException malformed) {
         // A malformed color entry must not abort loading the rest of the module.
      }
   }

   private void readJson(JsonElement json) {
      if (json.isJsonArray() || json.isJsonPrimitive()) {
         this.setColor(this.colorCodec.fromJson(json));
      } else if (json.isJsonObject()) {
         JsonObject object = json.getAsJsonObject();
         if (object.has("rgba")) {
            this.setColor(this.colorCodec.fromJson(object.get("rgba")));
         } else {
            this.setColor(this.colorCodec.fromJson(object));
         }
         if (object.has("rainbow") && object.get("rainbow").isJsonPrimitive()) {
            this.setRainbow(object.get("rainbow").getAsBoolean());
         }
         if (object.has("sync") && object.get("sync").isJsonPrimitive()) {
            this.setSynced(object.get("sync").getAsBoolean());
         }
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject json = new JsonObject();
      ColorJsonConverter codec = this.colorCodec;
      // Persist the raw user color: getColor() folds in the live rainbow phase
      // or the synced theme color, which would overwrite the real base color.
      Color color = super.getValue();
      json.add("rgba", codec.toJson(color == null ? Color.WHITE : color));
      json.addProperty("rainbow", this.isRainbowRaw());
      json.addProperty("sync", this.isSynced());
      return json;
   }

   public Color applyRainbow(Color color, int phaseOffset) {
      if (color == null) {
         return Color.WHITE;
      }
      int red = color.getRed();

      int green = color.getGreen();

      int blue = color.getBlue();
      float[] hsb = Color.RGBtoHSB(red, green, blue, null);
      float rainbowPeriodFactor = MathConstants.FULL_TURN_DEGREES;
      ColorsModule colorsSnapshot = colorsModule;

      int rainbowPeriod = colorsSnapshot == null ? (int)rainbowPeriodFactor : (int)(rainbowPeriodFactor * colorsSnapshot.getRainbowPeriod());
      float saturation = hsb[1];

      float brightness = hsb[2];

      return ColorUtils.rainbow(
         rainbowPeriod, phaseOffset, saturation, brightness, color.getAlpha()
      );
   }

   public Color getColor() {
      Color color = super.getValue();
      if (color == null) {
         return null;
      }
      // isSynced() (not the raw field): the theme color setting must never read
      // itself through the synced branch below, or getValue() recurses forever.
      if (this.isSynced() && colorsModule != null) {
         Setting<Color> themeSetting = colorsModule.themeColorSetting;
         Color themeColor = themeSetting != null ? themeSetting.getValue() : null;
         if (themeColor != null) {
            return ColorUtils.withAlpha(themeColor, color.getAlpha());
         }
         return color;
      } else if (this.rainbow) {
         return this.applyRainbow(color, 0);
      } else {
         return color;
      }
   }

   /**
    * The stored colour, without the rainbow/sync transformation that
    * {@link #getValue()} applies on read. Editors need this to tell a real
    * external change from the animated display value.
    */
   public Color getBaseValue() {
      return super.getValue();
   }

   public boolean isSynced() {
      return colorsModule != null
            && this == colorsModule.themeColorSetting
         ? false
         : this.synced;
   }

   public void setSynced(boolean synced) {
      if (colorsModule == null
         || this != colorsModule.themeColorSetting) {
         this.synced = synced;
      }
   }

   @Override
   public void parseValue(String text) {
      if (text == null) {
         return;
      }
      try {
         Color parsedColor = ColorUtils.parseHexColor(text);
         this.setColor(parsedColor);
      } catch (IllegalArgumentException invalidColor) {
         // Command input is user-typed; an invalid hex string must not crash
         // and must not swallow Errors either.
      }
   }

   @Override
   public void setValue(Color value) {
      this.setColor(value);
   }

   public static void bindModuleRegistry(ModuleRegistry registry) {
      colorsModule = (ColorsModule)registry.getModule(ColorsModule.class);
   }
}
