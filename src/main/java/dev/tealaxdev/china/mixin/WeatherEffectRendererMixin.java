package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
//#if MC_1_21_11
import dev.tealaxdev.china.client.ClientContext;
//#else
//#endif
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.biome.Biome.Precipitation;
import org.spongepowered.asm.mixin.Mixin;
//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.Unique;
//#endif
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WeatherEffectRenderer.class)
public class WeatherEffectRendererMixin {
//#if MC_1_21_11
   private static final AmbienceModule ambienceModule = ClientContext.getModule(AmbienceModule.class);
//#else
   @Unique
   private static AmbienceModule getAmbience() {
      return AmbienceModule.getInstance();
   }
//#endif

   @ModifyExpressionValue(method = "renderInstances", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;white(F)I"))
   private int cnclient$applyWeatherOpacity(int originalColor) {
//#if MC_1_21_11
      float opacityMultiplier = ambienceModule.getWeatherOpacityMultiplier();
//#else
      AmbienceModule ambience = getAmbience();
      float opacityMultiplier = ambience == null ? 1.0F : ambience.getWeatherOpacityMultiplier();
//#endif
      if (opacityMultiplier >= 1.0F) {
         return originalColor;
      }
      int adjustedAlpha = (int)(ARGB.alpha(originalColor) * opacityMultiplier) & 0xFF;
      return adjustedAlpha << 24 | originalColor & 0xFFFFFF;
   }

   @ModifyExpressionValue(
//#if MC_1_21_8
      method = "collectColumnInstances",
//#else
      method = "extractRenderState",
//#endif
//#if MC_26_2
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I")
//#else
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I")
//#endif
   )
   private int cnclient$forceWeatherBelowSurface(int originalHeight) {
//#if MC_1_21_11
      return ambienceModule.isToggled()
            && ambienceModule.worldWeatherSetting.getValue()
            && ambienceModule.weatherAlwaysSetting.getValue()
            && (ambienceModule.weatherSetting.getValue()).supportsPrecipitation()
//#else
      AmbienceModule ambience = getAmbience();
      return ambience != null
            && ambience.isToggled()
            && ambience.worldWeatherSetting.getValue()
            && ambience.weatherAlwaysSetting.getValue()
            && (ambience.weatherSetting.getValue()).supportsPrecipitation()
//#endif
         ? Integer.MIN_VALUE
         : originalHeight;
   }

   @ModifyExpressionValue(
//#if MC_26_2
      // 26.2 moved the precipitation lookup out of WeatherEffectRenderer:
      // extractRenderState now asks ClientLevel (Level.precipitationAt).
      method = "extractRenderState",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getPrecipitationAt(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;")
//#else
      method = "getPrecipitationAt",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;I)Lnet/minecraft/world/level/biome/Biome$Precipitation;")
//#endif
   )
   private Precipitation cnclient$overridePrecipitation(Precipitation originalPrecipitation) {
//#if MC_1_21_11
      Precipitation configuredPrecipitation = (ambienceModule.weatherSetting
            .getValue())
         .getPrecipitation();
      return ambienceModule.isToggled()
            && ambienceModule.worldWeatherSetting.getValue()
            && configuredPrecipitation != null
         ? configuredPrecipitation
         : originalPrecipitation;
//#else
      AmbienceModule ambience = getAmbience();
      if (ambience != null
            && ambience.isToggled()
            && ambience.worldWeatherSetting.getValue()) {
         Precipitation configuredPrecipitation = (ambience.weatherSetting.getValue()).getPrecipitation();
         if (configuredPrecipitation != null) {
            return configuredPrecipitation;
         }
      }
      return originalPrecipitation;
//#endif
   }
}

