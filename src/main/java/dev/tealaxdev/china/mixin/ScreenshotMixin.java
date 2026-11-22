package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.mojang.blaze3d.platform.NativeImage;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.misc.ExtraScreenshotModule;
import java.io.File;
import java.util.function.Consumer;
import net.minecraft.client.Screenshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screenshot.class)
public class ScreenshotMixin {

   // 26.1.2 names the screenshot save lambda lambda$grab$1; it runs on the IO
   // pool and closes the NativeImage when it returns, so encode before that.
   @Inject(method = "lambda$grab$1(Lcom/mojang/blaze3d/platform/NativeImage;Ljava/io/File;Ljava/util/function/Consumer;)V", at = @At("HEAD"), cancellable = true)
   private static void processExtraScreenshot(
      NativeImage image, File directory, Consumer messageConsumer, CallbackInfo callback
   ) {
      if (cnclient$ScreenshotMixin$getExtraScreenshotModule().isToggled()) {
         cnclient$ScreenshotMixin$getExtraScreenshotModule().processScreenshot(image);
         if (cnclient$ScreenshotMixin$getExtraScreenshotModule().shouldDeleteFile()) {
            callback.cancel();
         }
      }
   }

   @ModifyVariable(method = "grab(Ljava/io/File;Ljava/lang/String;Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V", at = @At("HEAD"), ordinal = 0, argsOnly = true)
   private static Consumer suppressVanillaScreenshotMessage(Consumer messageConsumer) {
      return cnclient$ScreenshotMixin$getExtraScreenshotModule().isToggled()
            && !cnclient$ScreenshotMixin$getExtraScreenshotModule().isModeNone()
         ? ignoredMessage -> {}
         : messageConsumer;
   }
   @Unique
   private static ExtraScreenshotModule cnclient$ScreenshotMixin$getExtraScreenshotModule() {
      return ClientContext.getModule(ExtraScreenshotModule.class);
   }
}
