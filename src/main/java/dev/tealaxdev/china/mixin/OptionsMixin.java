package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.ViewClipModule;
import net.minecraft.client.CameraType;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsMixin {

   @Shadow
   public abstract void setCameraType(CameraType cameraType);

   @ModifyExpressionValue(method = "<init>", at = @At(value = "CONSTANT", args = "intValue=110"))
   private int replaceFovUpperBound(int originalUpperBound) {
      return 150;
   }

//#if MC_1_21_11
//#else
   // Exclusive fullscreen switches the monitor's video mode, blanking the screen
   // for seconds. The window reads the option once when it is created, so it has
   // to be turned off as soon as options.txt is loaded. 1.21.x has no option.
   @Inject(method = "load", at = @At("TAIL"))
   private void disableExclusiveFullscreen(CallbackInfo callback) {
      ((Options) (Object) this).exclusiveFullscreen().set(false);
   }

//#endif
   @Inject(method = "setCameraType", at = @At("HEAD"), cancellable = true)
   public void skipConfiguredCameraType(CameraType cameraType, CallbackInfo callback) {
      if (cnclient$OptionsMixin$getViewClip().shouldSkipCameraType(cameraType)) {
         CameraType[] cameraTypes = CameraType.values();
         this.setCameraType(cameraTypes[(cameraType.ordinal() + 1) % cameraTypes.length]);
         callback.cancel();
      }
   }
   @Unique
   private static ViewClipModule cnclient$OptionsMixin$getViewClip() {
      return ClientContext.getModule(ViewClipModule.class);
   }
}
