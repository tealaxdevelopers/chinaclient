package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.resources.RegistryDataLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RegistryDataLoader.class)
public class RegistryDataLoaderMixin {

//#if MC_1_21_11
   @ModifyExpressionValue(method = "load(Lnet/minecraft/resources/RegistryDataLoader$LoadingFunction;Ljava/util/List;Ljava/util/List;)Lnet/minecraft/core/RegistryAccess$Frozen;", at = @At(value = "INVOKE", target = "Ljava/util/Map;isEmpty()Z"))
   private static boolean reportRegistryErrorsAsEmpty(boolean originalEmpty) {
      return true;
   }
//#else
   // MC 26.1.2: error checks live in the async completion lambda, not in load().
   // Two Map.isEmpty() calls there: freeze errors and validation errors.
   @ModifyExpressionValue(method = "lambda$load$2(Ljava/util/List;Ljava/util/Map;Ljava/lang/Void;)Lnet/minecraft/core/RegistryAccess$Frozen;", at = @At(value = "INVOKE", target = "Ljava/util/Map;isEmpty()Z", ordinal = 0))
   private static boolean reportFreezeErrorsAsEmpty(boolean originalEmpty) {
      return true;
   }

   @ModifyExpressionValue(method = "lambda$load$2(Ljava/util/List;Ljava/util/Map;Ljava/lang/Void;)Lnet/minecraft/core/RegistryAccess$Frozen;", at = @At(value = "INVOKE", target = "Ljava/util/Map;isEmpty()Z", ordinal = 1))
   private static boolean reportValidationErrorsAsEmpty(boolean originalEmpty) {
      return true;
   }
//#endif
}
