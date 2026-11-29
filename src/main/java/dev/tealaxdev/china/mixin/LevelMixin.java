package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import java.util.function.Consumer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#if MC_1_21_11
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.ambience;
//#else
import dev.tealaxdev.china.client.bootstrap.MixinModuleBindings;
//#endif

@Mixin(Level.class)
public class LevelMixin {

//#if MC_1_21_11
//#else
   @Unique
   private static AmbienceModule getAmbience() {
      return MixinModuleBindings.getAmbienceModule();
   }

//#endif
   @Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
   private void overrideRainLevel(CallbackInfoReturnable<Float> callback) {
//#if MC_1_21_11
      if (ambience.worldWeatherSetting.getValue()
         && ambience.isToggled()
         && !ambience.isWeatherOverrideSuppressed()) {
         callback.setReturnValue(ambience.weatherSetting.getValue() == AmbienceModule.WeatherChoice.CLEAR ? 0.0F : 1.0F);
//#else
      AmbienceModule amb = getAmbience();
      if (amb != null
         && amb.isToggled()
         && amb.worldWeatherSetting.getValue()
         && !amb.isWeatherOverrideSuppressed()) {
         callback.setReturnValue(amb.weatherSetting.getValue() == AmbienceModule.WeatherChoice.CLEAR ? 0.0F : 1.0F);
//#endif
         callback.cancel();
      }
   }

   @WrapOperation(method = "isRaining", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getRainLevel(F)F"))
   private float readRainLevelForRainCheck(
      Level level, float partialTick, Operation original
   ) {
//#if MC_1_21_11
      if (ambience.worldWeatherSetting.getValue() && ambience.isToggled() && ambience.weatherSetting.getValue() == AmbienceModule.WeatherChoice.CLEAR) {
         return (Float)ambience.withWeatherOverrideSuppressed(
//#else
      AmbienceModule amb = getAmbience();
      if (amb != null
         && amb.isToggled()
         && amb.worldWeatherSetting.getValue()
         && amb.weatherSetting.getValue() == AmbienceModule.WeatherChoice.CLEAR) {
         return (Float)amb.withWeatherOverrideSuppressed(
//#endif
            () -> (Float)original.call(level, partialTick)
         );
      }

      return (Float)original.call(level, partialTick);
   }

   @ModifyExpressionValue(
      method = "<init>",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;create()Lnet/minecraft/util/RandomSource;"),
      require = 0
   )
   private RandomSource useThreadSafeRandomSource(RandomSource originalRandom) {
      return RandomSource.createThreadSafe();
   }

   @Inject(method = "guardEntityTick", at = @At("HEAD"), cancellable = true)
   private void cancelNullEntityTick(
      Consumer ticker, Entity entity, CallbackInfo callback
   ) {
      if (entity == null) {
         callback.cancel();
      }
   }

}

