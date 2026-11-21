package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
import dev.tealaxdev.china.client.ClientAccess;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.biome.Biome.Precipitation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WeatherEffectRenderer.class)
public class WeatherEffectRendererMixin implements ClientAccess {
   @Unique
   private static AmbienceModule getAmbience() {
      return AmbienceModule.getInstance();
   }

   @ModifyExpressionValue(method = "renderInstances", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;white(F)I"))
   private int cnclient$applyWeatherOpacity(int originalColor) {
      AmbienceModule ambience = getAmbience();
      if (ambience != null
         && ambience.isToggled()
         && ambience.worldWeatherSetting.getValue()) {
         float opacityMultiplier = (ambience.opacitySetting.getValue()).intValue() / 100.0F;
         int adjustedAlpha = (int)(ARGB.alpha(originalColor) * opacityMultiplier) & 0xFF;
         return adjustedAlpha << 24 | originalColor & 0xFFFFFF;
      } else {
         return originalColor;
      }
   }

   @ModifyExpressionValue(
      method = "extractRenderState",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I")
   )
   private int cnclient$forceWeatherBelowSurface(int originalHeight) {
      AmbienceModule ambience = getAmbience();
      return ambience != null
            && ambience.isToggled()
            && ambience.worldWeatherSetting.getValue()
            && ambience.weatherAlwaysSetting.getValue()
            && (ambience.weatherSetting.getValue()).supportsPrecipitation()
         ? Integer.MIN_VALUE
         : originalHeight;
   }

   @ModifyExpressionValue(
      method = "getPrecipitationAt",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;I)Lnet/minecraft/world/level/biome/Biome$Precipitation;")
   )
   private Precipitation cnclient$overridePrecipitation(Precipitation originalPrecipitation) {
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
   }
}
