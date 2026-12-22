package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ConnectScreenConnectEvent;
import dev.tealaxdev.china.client.modules.exploit.PingBypassModule;
import dev.tealaxdev.china.client.utils.ServerAddressUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerData.Type;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConnectScreen.class)
public class ConnectScreenMixin {

   @ModifyVariable(method = "startConnecting", at = @At("HEAD"), index = 2)
   private static ServerAddress redirectToPingBypass(ServerAddress address) {
      PingBypassModule module = ClientContext.getModule(PingBypassModule.class);
      if (module != null && module.isProxyEnabled()) {
         // prepareProxy() also brings up the SSH tunnel when the module is
         // configured for it; it returns the loopback address either way.
         // Only the socket target is redirected: keep the real host for the
         // handshake, which the relay resolves the target from.
         ServerAddressUtils.setPendingHandshakeHost(address.getHost());
         return ServerAddress.parseString(module.prepareProxy());
      }
      ServerAddressUtils.setPendingHandshakeHost(null);
      return address;
   }

   @Inject(method = "startConnecting", at = @At("HEAD"))
   private static void recordServerConnection(
      Screen screen, Minecraft minecraft, ServerAddress address, ServerData serverData, boolean quickPlay, TransferState transferState, CallbackInfo callback
   ) {
      ServerData resolvedServerData = serverData;
      if (resolvedServerData == null) {
         resolvedServerData = new ServerData("cnclient", address.getHost(), Type.OTHER);
      }

      ClientAccess.eventBus
         .post(new ConnectScreenConnectEvent(resolvedServerData.ip));
      if (ClientContext.serverStateManager != null) {
         ClientContext.serverStateManager
            .setServerData(resolvedServerData);
      }
   }
}
