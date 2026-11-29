package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.Unique;
//#endif
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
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
//#if MC_1_21_11
   private static NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
//#else
//#endif
   @Final
   @Shadow
   private Toast toast;

//#if MC_1_21_11
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   public void suppressSelectedToast(GuiGraphics graphics, int screenWidth, CallbackInfo callback) {
      if (noRenderModule.isToggled()
//#else
   @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
   public void suppressSelectedToast(GuiGraphicsExtractor graphics, int screenWidth, CallbackInfo callback) {
      if (cnclient$ToastManagerToastInstanceMixin$getNoRenderModule().isToggled()
//#endif
         && (
//#if MC_1_21_11
            this.toast.getToken() == SystemToastId.UNSECURE_SERVER_WARNING && noRenderModule.unsecureServerSetting.getValue()
               || this.toast instanceof TutorialToast && noRenderModule.tutorialToastSetting.getValue()
//#else
            this.toast.getToken() == SystemToastId.UNSECURE_SERVER_WARNING && cnclient$ToastManagerToastInstanceMixin$getNoRenderModule().unsecureServerSetting.getValue()
               || this.toast instanceof TutorialToast && cnclient$ToastManagerToastInstanceMixin$getNoRenderModule().tutorialToastSetting.getValue()
//#endif
         )) {
         callback.cancel();
      }
   }
//#if MC_1_21_11
//#else
   @Unique
   private static NoRenderModule cnclient$ToastManagerToastInstanceMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
//#endif
}

