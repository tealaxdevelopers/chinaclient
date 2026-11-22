package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.modules.misc.AntiQuitModule;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.screens.DisconnectConfirmationScreen;
import dev.tealaxdev.china.client.modules.exploit.IllegalDisconnectModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {
   @Unique
   private static boolean disconnectConfirmed;

   protected PauseScreenMixin(Component title) {
      super(title);
   }

   // 26.1.2 names the disconnect callback lambda$createPauseMenu$7.
   @Inject(method = "lambda$createPauseMenu$7()V", at = @At("HEAD"), cancellable = true)
   private void confirmOrInterceptDisconnect(CallbackInfo callback) {
      Minecraft client = Minecraft.getInstance();
      if (cnclient$PauseScreenMixin$getAntiQuitModule().isToggled()
         && cnclient$PauseScreenMixin$getAntiQuitModule().disconnectSetting.getValue()
         && !disconnectConfirmed) {
         client.setScreen(new DisconnectConfirmationScreen(() -> {
            disconnectConfirmed = true;
            client.getReportingContext().draftReportHandled(client, this, () -> this.minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE), true);
         }));
         callback.cancel();
      } else {
         if (cnclient$PauseScreenMixin$getİllegalDisconnectModule().isToggled()
            && client.player != null
            && !client.isLocalServer()) {
            cnclient$PauseScreenMixin$getİllegalDisconnectModule().requestDisconnect();
            callback.cancel();
         }
      }
   }
   @Unique
   private static AntiQuitModule cnclient$PauseScreenMixin$getAntiQuitModule() {
      return ClientContext.getModule(AntiQuitModule.class);
   }
   @Unique
   private static IllegalDisconnectModule cnclient$PauseScreenMixin$getİllegalDisconnectModule() {
      return ClientContext.getModule(IllegalDisconnectModule.class);
   }
}
