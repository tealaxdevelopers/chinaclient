package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.Unique;
//#endif
import com.mojang.blaze3d.platform.NativeImage;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.misc.ExtraScreenshotModule;
import java.io.File;
import java.util.function.Consumer;
import net.minecraft.client.Screenshot;
//#if MC_1_21_11
import net.minecraft.util.Util;
//#else
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screenshot.class)
public class ScreenshotMixin {
//#if MC_1_21_11
   private static ExtraScreenshotModule extraScreenshotModule = ClientContext.getModule(ExtraScreenshotModule.class);
//#else
//#endif

//#if MC_1_21_11
   // Mojang leaves the screenshot save lambda unnamed.
   @Inject(method = "method_22691(Lcom/mojang/blaze3d/platform/NativeImage;Ljava/io/File;Ljava/util/function/Consumer;)V", at = @At("HEAD"), cancellable = true)
//#else
   // 26.1.2 names the screenshot save lambda lambda$grab$1; it runs on the IO
   // pool and closes the NativeImage when it returns, so encode before that.
   @Inject(method = "lambda$grab$1(Lcom/mojang/blaze3d/platform/NativeImage;Ljava/io/File;Ljava/util/function/Consumer;)V", at = @At("HEAD"), cancellable = true)
//#endif
   private static void processExtraScreenshot(
      NativeImage image, File directory, Consumer messageConsumer, CallbackInfo callback
   ) {
//#if MC_1_21_11
      if (extraScreenshotModule.isToggled()) {
         Util.ioPool()
            .execute(
               () -> extraScreenshotModule.processScreenshot(
                  image
               )
            );
         if (extraScreenshotModule.shouldDeleteFile()) {
//#else
      if (cnclient$ScreenshotMixin$getExtraScreenshotModule().isToggled()) {
         cnclient$ScreenshotMixin$getExtraScreenshotModule().processScreenshot(image);
         if (cnclient$ScreenshotMixin$getExtraScreenshotModule().shouldDeleteFile()) {
//#endif
            callback.cancel();
         }
      }
   }

   @ModifyVariable(method = "grab(Ljava/io/File;Ljava/lang/String;Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V", at = @At("HEAD"), ordinal = 0, argsOnly = true)
   private static Consumer suppressVanillaScreenshotMessage(Consumer messageConsumer) {
//#if MC_1_21_11
      return extraScreenshotModule.isToggled()
            && !extraScreenshotModule.isModeNone()
//#else
      return cnclient$ScreenshotMixin$getExtraScreenshotModule().isToggled()
            && !cnclient$ScreenshotMixin$getExtraScreenshotModule().isModeNone()
//#endif
         ? ignoredMessage -> {}
         : messageConsumer;
   }
//#if MC_1_21_11
//#else
   @Unique
   private static ExtraScreenshotModule cnclient$ScreenshotMixin$getExtraScreenshotModule() {
      return ClientContext.getModule(ExtraScreenshotModule.class);
   }
//#endif
}

