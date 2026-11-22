package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net/minecraft/client/gui/components/toasts/ToastManager$ToastInstance")
public class ToastManagerToastInstanceMixin {
   @Final
   @Shadow
   private Toast toast;

   @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
   public void suppressSelectedToast(GuiGraphicsExtractor graphics, int screenWidth, CallbackInfo callback) {
      if (cnclient$ToastManagerToastInstanceMixin$getNoRenderModule().isToggled()
         && (
            this.toast.getToken() == SystemToastId.UNSECURE_SERVER_WARNING && cnclient$ToastManagerToastInstanceMixin$getNoRenderModule().unsecureServerSetting.getValue()
               || this.toast instanceof TutorialToast && cnclient$ToastManagerToastInstanceMixin$getNoRenderModule().tutorialToastSetting.getValue()
         )) {
         callback.cancel();
      }
   }
   @Unique
   private static NoRenderModule cnclient$ToastManagerToastInstanceMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
}
