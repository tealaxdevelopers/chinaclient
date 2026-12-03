package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
import dev.tealaxdev.china.client.ClientAccess;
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
public class WeatherEffectRendererMixin implements ClientAccess {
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
      if (ambienceModule.isToggled()
         && ambienceModule.worldWeatherSetting.getValue()) {
         float opacityMultiplier = (ambienceModule.opacitySetting.getValue())
               .intValue()
            / 100.0F;
//#else
      AmbienceModule ambience = getAmbience();
      if (ambience != null
         && ambience.isToggled()
         && ambience.worldWeatherSetting.getValue()) {
         float opacityMultiplier = (ambience.opacitySetting.getValue()).intValue() / 100.0F;
//#endif
         int adjustedAlpha = (int)(ARGB.alpha(originalColor) * opacityMultiplier) & 0xFF;
         return adjustedAlpha << 24 | originalColor & 0xFFFFFF;
      } else {
         return originalColor;
      }
   }

   @ModifyExpressionValue(
//#if MC_1_21_8
      method = "collectColumnInstances",
//#else
      method = "extractRenderState",
//#endif
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I")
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
      method = "getPrecipitationAt",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;I)Lnet/minecraft/world/level/biome/Biome$Precipitation;")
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

