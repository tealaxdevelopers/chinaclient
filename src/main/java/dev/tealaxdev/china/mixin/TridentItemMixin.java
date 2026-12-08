package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.exploit.TridentModule;
import net.minecraft.world.item.TridentItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.tridentModule;

@Mixin(TridentItem.class)
public class TridentItemMixin {

   @ModifyExpressionValue(method = "releaseUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isInWaterOrRain()Z"))
   private boolean allowRiptideOnRelease(boolean inWaterOrRain) {
      return inWaterOrRain
         || tridentModule.isAlwaysRiptideEnabled()
         || tridentModule.isBlockDesyncEnabled();
   }

   @ModifyExpressionValue(method = "use", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isInWaterOrRain()Z"))
   private boolean allowRiptideOnUse(boolean inWaterOrRain) {
      return inWaterOrRain
         || tridentModule.isAlwaysRiptideEnabled()
         || tridentModule.isBlockDesyncEnabled();
   }

   @ModifyArgs(method = "releaseUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;push(DDD)V"))
   private void scaleRiptidePush(Args arguments) {
      arguments.set(
         0,
         arguments.<Double>get(0)
            * tridentModule.getBoostMultiplier()
      );
      arguments.set(
         1,
         arguments.<Double>get(1)
            * tridentModule.getBoostMultiplier()
      );
      arguments.set(
         2,
         arguments.<Double>get(2)
            * tridentModule.getBoostMultiplier()
      );
   }

   @ModifyExpressionValue(method = "releaseUsing", at = @At(value = "CONSTANT", args = "intValue=10"))
   private int removeMinimumChargeTime(int originalChargeTime) {
      return tridentModule.isToggled() ? 0 : originalChargeTime;
   }

}
