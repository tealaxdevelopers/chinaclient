package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.modules.exploit.PingOptimizerModule;
import dev.tealaxdev.china.client.modules.exploit.PingSpoofModule;
import dev.tealaxdev.china.client.modules.misc.NoPacketKickModule;
import dev.tealaxdev.china.client.utils.ServerAddressUtils;
import dev.tealaxdev.china.client.utils.network.PingSpoofDelayHandler;
import dev.tealaxdev.china.pb.PbBridge;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import org.spongepowered.asm.mixin.Final;
import dev.tealaxdev.china.client.utils.network.PacketRateMonitor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public class ConnectionMixin {
   @Shadow
   private Channel channel;
   @Shadow
   @Final
   private PacketFlow receiving;

   /**
    * The PingBypass socket connects to the local proxy, so the handshake
    * would carry 127.0.0.1 as its server address and the relay refuses it as a
    * private target. Restore the real server host captured by
    * {@link ConnectScreenMixin}.
    */
   @ModifyVariable(method = "initiateServerboundConnection", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private String cnclient$restoreHandshakeHost(String host) {
      return ServerAddressUtils.consumePendingHandshakeHost(host);
   }

   @Inject(method = "channelActive", at = @At("TAIL"))
   private void installPingSpoofDelayHandler(ChannelHandlerContext context, CallbackInfo callback) {
      if (this.receiving != PacketFlow.CLIENTBOUND) {
         return;
      }
      ChannelPipeline pipeline = context.pipeline();
      if (pipeline.get(PingSpoofDelayHandler.NAME) == null) {
         pipeline.addFirst(PingSpoofDelayHandler.NAME, new PingSpoofDelayHandler(
            cnclient$ConnectionMixin$getPingSpoofModule(), () -> ((Connection)(Object)this).getPacketListener() instanceof ClientGamePacketListener
         ));
      }
      PingOptimizerModule.tuneChannel(context.channel());
   }

   @Inject(method = "channelRead0*", at = @At("HEAD"), cancellable = true)
   public void onPacketReceive(
      ChannelHandlerContext context, Packet packet, CallbackInfo callback
   ) {
      if (this.receiving == PacketFlow.CLIENTBOUND && this.channel.isOpen() && packet != null) {
         try {
            if (PbBridge.answerCommonPacket((Connection)(Object)this, packet)) {
               callback.cancel();
               return;
            }
         } catch (Exception failure) {
            cnclient$logPacketFailure("receive/bridge", failure);
         }
         try {
            PbBridge.onReceive((Connection)(Object)this, packet);
         } catch (Exception failure) {
            cnclient$logPacketFailure("receive/forward", failure);
         }
         // A PbBridge failure must not stop the event from reaching the
         // modules. ServerStateManager and the latency trackers update their
         // state here, so skipping the post desynchronises them from the
         // connection even though the packet itself was delivered.
         try {
            PacketEvent.Receive event = new PacketEvent.Receive(packet);
            ClientAccess.eventBus
               .post(event);
            if (event.isCancelled()) {
               callback.cancel();
            }
         } catch (Exception failure) {
            cnclient$logPacketFailure("receive/event", failure);
         }
      }
   }

   @Inject(method = "sendPacket", at = @At("HEAD"), cancellable = true)
   private void onPacketSend(
//#if MC_1_21_5
      Packet packet, net.minecraft.network.PacketSendListener listener, boolean flush, CallbackInfo callback
//#else
      Packet packet, ChannelFutureListener listener, boolean flush, CallbackInfo callback
//#endif
   ) {
      if (this.receiving == PacketFlow.CLIENTBOUND) {
         try {
            if (PbBridge.suppressBotPacket((Connection)(Object)this, packet)) {
               callback.cancel();
               return;
            }
         } catch (Exception failure) {
            cnclient$logPacketFailure("send/bridge", failure);
         }
      }
      if (this.receiving == PacketFlow.CLIENTBOUND) {
         try {
            PacketEvent.Send event = new PacketEvent.Send(packet);
            ClientAccess.eventBus
               .post(event);
            if (event.isCancelled()) {
               callback.cancel();
            } else {
               PacketRateMonitor.record(packet);
            }
         } catch (Exception failure) {
            cnclient$logPacketFailure("send/event", failure);
         }
      }
   }

   @Inject(method = "doSendPacket", at = @At("TAIL"))
   private void onPacketPostSend(
//#if MC_1_21_5
      Packet packet, net.minecraft.network.PacketSendListener listener, boolean flush, CallbackInfo callback
//#else
      Packet packet, ChannelFutureListener listener, boolean flush, CallbackInfo callback
//#endif
   ) {
      if (this.receiving == PacketFlow.CLIENTBOUND) {
         try {
            PacketEvent.PostSend event = new PacketEvent.PostSend(packet);
            ClientAccess.eventBus
               .post(event);
         } catch (Exception failure) {
            cnclient$logPacketFailure("post-send/event", failure);
         }
      }
   }

   @Inject(method = "exceptionCaught", at = @At("HEAD"), cancellable = true)
   private void onConnectionException(
      ChannelHandlerContext context, Throwable failure, CallbackInfo callback
   ) {
      if (cnclient$ConnectionMixin$getNoPacketKickModule().isToggled()) {
         cnclient$ConnectionMixin$getNoPacketKickModule().logInterceptedException(failure);
         callback.cancel();
      }
   }
   @Unique
   private static NoPacketKickModule cnclient$ConnectionMixin$getNoPacketKickModule() {
      return ClientContext.getModule(NoPacketKickModule.class);
   }
   @Unique
   private static PingSpoofModule cnclient$ConnectionMixin$getPingSpoofModule() {
      return ClientContext.getModule(PingSpoofModule.class);
   }

   @Unique
   private static long packetFailureLogAtMillis;

   /**
    * Packet handlers are hot paths: log the first failure in a window at WARN
    * and keep every later one visible at DEBUG, so a broken bridge never fails
    * silently without flooding the log.
    */
   @Unique
   private static void cnclient$logPacketFailure(String stage, Throwable failure) {
      long now = System.currentTimeMillis();
      boolean warn;
      synchronized (ConnectionMixin.class) {
         warn = now - packetFailureLogAtMillis >= 2000L;
         if (warn) {
            packetFailureLogAtMillis = now;
         }
      }
      if (warn) {
         ClientAccess.logger.warn("Packet {} failed ({})", stage, failure.toString(), failure);
      } else if (ClientAccess.logger.isDebugEnabled()) {
         ClientAccess.logger.debug("Packet {} failed ({})", stage, failure.toString(), failure);
      }
   }
}
