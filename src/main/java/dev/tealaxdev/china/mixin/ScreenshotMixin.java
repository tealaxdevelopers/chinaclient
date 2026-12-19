package dev.tealaxdev.china.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.misc.ExtraScreenshotModule;
import java.io.File;
import java.util.function.Consumer;
import net.minecraft.client.Screenshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screenshot.class)
public class ScreenshotMixin {
   @Unique
   private static ExtraScreenshotModule cnclient$ScreenshotMixin$getModule() {
      // Resolve lazily. Screenshot can be class-loaded before the module
      // registry is built; a static field would capture null forever and every
      // screenshot would then fail on the IO thread with an NPE.
      return ClientContext.getModule(ExtraScreenshotModule.class);
   }

//#if MC_1_21_11
   // The 1.21.x family maps the screenshot save lambda as method_22691. This
   // hook already runs on Util.ioPool(), so encode here directly instead of
   // rescheduling a second IO task that could race the vanilla writeToFile call.
   @Inject(method = "method_22691(Lcom/mojang/blaze3d/platform/NativeImage;Ljava/io/File;Ljava/util/function/Consumer;)V", at = @At("HEAD"), cancellable = true)
//#else
//#if MC_26_2
   // 26.2 renumbers the lambdas: the save lambda (NativeImage, File, Consumer)
   // is lambda$grab$3; it runs on the IO pool and closes the NativeImage when
   // it returns, so encode before that.
   @Inject(method = "lambda$grab$3(Lcom/mojang/blaze3d/platform/NativeImage;Ljava/io/File;Ljava/util/function/Consumer;)V", at = @At("HEAD"), cancellable = true)
//#else
   // 26.1.2 names the screenshot save lambda lambda$grab$1; it runs on the IO
   // pool and closes the NativeImage when it returns, so encode before that.
   @Inject(method = "lambda$grab$1(Lcom/mojang/blaze3d/platform/NativeImage;Ljava/io/File;Ljava/util/function/Consumer;)V", at = @At("HEAD"), cancellable = true)
//#endif
//#endif
   private static void processExtraScreenshot(
      NativeImage image, File directory, Consumer messageConsumer, CallbackInfo callback
   ) {
      ExtraScreenshotModule module = cnclient$ScreenshotMixin$getModule();
      if (module == null || !module.isToggled() || module.isModeNone()) {
         return;
      }
      // Decide once: reading the setting again after processScreenshot() could
      // disagree with the close decision made there and leak or double-close.
      boolean deleteFile = module.shouldDeleteFile();
      module.processScreenshot(image, deleteFile);
      if (deleteFile) {
         callback.cancel();
      }
   }

//#if MC_1_21_5
   @ModifyVariable(method = "grab(Ljava/io/File;Ljava/lang/String;Lcom/mojang/blaze3d/pipeline/RenderTarget;Ljava/util/function/Consumer;)V", at = @At("HEAD"), ordinal = 0, argsOnly = true)
//#else
   @ModifyVariable(method = "grab(Ljava/io/File;Ljava/lang/String;Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V", at = @At("HEAD"), ordinal = 0, argsOnly = true)
//#endif
   private static Consumer suppressVanillaScreenshotMessage(Consumer messageConsumer) {
      ExtraScreenshotModule module = cnclient$ScreenshotMixin$getModule();
      return module != null && module.isToggled() && !module.isModeNone()
         ? ignoredMessage -> {}
         : messageConsumer;
   }
}
