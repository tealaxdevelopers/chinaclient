package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.misc.NoPacketKickModule;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.PacketListener;
import dev.tealaxdev.china.client.utils.network.PacketRateMonitor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ClientCommonPacketListenerImplMixin implements PacketListener {

   @Inject(method = "onDisconnect", at = @At("HEAD"), cancellable = true)
   public void suppressDecoderExceptionDisconnect(DisconnectionDetails details, CallbackInfo callback) {
      if (cnclient$ClientCommonPacketListenerImplMixin$getNoPacketKickModule().isToggled()
         && this.protocol() == ConnectionProtocol.PLAY
         && details.reason().getString().contains("io.netty.handler.codec.DecoderException")) {
         callback.cancel();
         return;
      }
      PacketRateMonitor.dumpOnDisconnect(details.reason().getString());
   }
   @Unique
   private static NoPacketKickModule cnclient$ClientCommonPacketListenerImplMixin$getNoPacketKickModule() {
      return ClientContext.getModule(NoPacketKickModule.class);
   }
}
