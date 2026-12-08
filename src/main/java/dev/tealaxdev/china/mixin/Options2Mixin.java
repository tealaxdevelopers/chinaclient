package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.tealaxdev.china.client.modules.render.AmbienceModule;
import dev.tealaxdev.china.client.ClientContext;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net/minecraft/client/Options$2")
public class Options2Mixin {
//#if MC_1_21_11
   // Options$2 loads while Options is read during the Minecraft constructor, so
   // the module may not exist yet; resolve it lazily instead of caching null.
   @Unique
   private static AmbienceModule getAmbience() {
      return ClientContext.getModule(AmbienceModule.class);
   }
//#else
   @Unique
   private static AmbienceModule getAmbience() {
      AmbienceModule instance = AmbienceModule.getInstance();
      return instance != null ? instance : ClientContext.getModule(AmbienceModule.class);
   }
//#endif

//#if MC_1_21_11
   // Mojang leaves the option parse error lambda unnamed.
//#else
   // 26.1.2 names the option parse error lambda$process$0.
//#endif
   @WrapWithCondition(
//#if MC_1_21_11
      method = "method_42571(Ljava/lang/String;Lnet/minecraft/client/OptionInstance;Lcom/mojang/serialization/DataResult$Error;)V",
//#else
      method = "lambda$process$0(Ljava/lang/String;Lnet/minecraft/client/OptionInstance;Lcom/mojang/serialization/DataResult$Error;)V",
//#endif
      at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;error(Ljava/lang/String;[Ljava/lang/Object;)V", remap = false)
   )
   private static boolean shouldLogOptionParseError(
      Logger logger, String message, Object[] arguments
   ) {
      AmbienceModule ambience = getAmbience();
      if (ambience == null || ambience.brightnessSetting == null) {
         return true;
      }
      return ambience.brightnessSetting.getValue()
         != AmbienceModule.BrightnessChoice.GAMMA;
   }
}

