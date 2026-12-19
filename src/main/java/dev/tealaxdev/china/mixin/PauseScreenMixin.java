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
//#if MC_1_21_11
   private static final AntiQuitModule antiQuitModule = ClientContext.getModule(AntiQuitModule.class);
   private static final IllegalDisconnectModule illegalDisconnectModule = ClientContext.getModule(IllegalDisconnectModule.class);
//#else
//#endif
   @Unique
//#if MC_1_21_11
   private static boolean disconnectConfirmed;
//#else
   private boolean disconnectConfirmed;
//#endif

   protected PauseScreenMixin(Component title) {
      super(title);
   }

//#if MC_1_21_11
   // Mojang leaves the disconnect lambda unnamed.
   @Inject(method = "method_72129()V", at = @At("HEAD"), cancellable = true)
//#else
//#if MC_26_2
   // 26.2 renumbers the lambdas: the disconnect callback is
   // lambda$createPauseMenu$12 (it calls Minecraft.disconnectFromWorld).
   @Inject(method = "lambda$createPauseMenu$12()V", at = @At("HEAD"), cancellable = true)
//#else
   // 26.1.2 names the disconnect callback lambda$createPauseMenu$7.
   @Inject(method = "lambda$createPauseMenu$7()V", at = @At("HEAD"), cancellable = true)
//#endif
//#endif
   private void confirmOrInterceptDisconnect(CallbackInfo callback) {
      Minecraft client = Minecraft.getInstance();
//#if MC_1_21_11
      if (antiQuitModule.isToggled()
         && antiQuitModule.disconnectSetting.getValue()
//#else
      if (cnclient$PauseScreenMixin$getAntiQuitModule().isToggled()
         && cnclient$PauseScreenMixin$getAntiQuitModule().disconnectSetting.getValue()
//#endif
         && !disconnectConfirmed) {
         client.setScreen(new DisconnectConfirmationScreen(() -> {
            disconnectConfirmed = true;
            try {
               client.getReportingContext().draftReportHandled(client, this, () -> this.minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE), true);
            } finally {
               // The legacy 1.21.x family shares this flag statically between
               // pause screens; leaving it set skipped the AntiQuit
               // confirmation after the first disconnect.
               disconnectConfirmed = false;
            }
         }));
         callback.cancel();
      } else {
//#if MC_1_21_11
         if (illegalDisconnectModule.isToggled()
//#else
         if (cnclient$PauseScreenMixin$getIllegalDisconnectModule().isToggled()
//#endif
            && client.player != null
            && !client.isLocalServer()) {
//#if MC_1_21_11
            illegalDisconnectModule.requestDisconnect();
//#else
            cnclient$PauseScreenMixin$getIllegalDisconnectModule().requestDisconnect();
//#endif
            callback.cancel();
         }
      }
   }
//#if MC_1_21_11
//#else
   @Unique
   private static AntiQuitModule cnclient$PauseScreenMixin$getAntiQuitModule() {
      return ClientContext.getModule(AntiQuitModule.class);
   }
   @Unique
   private static IllegalDisconnectModule cnclient$PauseScreenMixin$getIllegalDisconnectModule() {
      return ClientContext.getModule(IllegalDisconnectModule.class);
   }
//#endif
}

