package dev.tealaxdev.china.mixin;

import net.minecraft.world.item.component.BundleContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.tooltipsModule;

@Mixin(BundleContents.class)
public abstract class BundleContentsMixin {

   @Shadow
   public abstract int size();

   @Inject(method = "getNumberOfItemsToShow", at = @At("HEAD"), cancellable = true)
   private void overrideBundlePreviewItemCount(CallbackInfoReturnable<Integer> callback) {
      if (tooltipsModule.isToggled()
         && tooltipsModule.bundleContentSetting.getValue()) {
         callback.setReturnValue(this.size());
      }
   }

}
