package dev.tealaxdev.china.pb;

import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.network.protocol.status.ClientboundStatusResponsePacket;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.network.protocol.status.ServerStatusPacketListener;
import net.minecraft.network.protocol.status.ServerboundStatusRequestPacket;

public final class PbStatusHandler implements ServerStatusPacketListener {
   private final PbSession session;

   public PbStatusHandler(PbSession session) {
      this.session = session;
   }

   @Override
   public void handleStatusRequest(ServerboundStatusRequestPacket packet) {
      if (!PbConfig.get().replyToStatus()) {
         // The status protocol has no disconnect packet; closing the channel is
         // the only way to stay silent in the server list.
         this.session.channel().close();
         return;
      }
      ServerStatus status = new ServerStatus(
         Component.literal("PingBypass"),
         java.util.Optional.of(new ServerStatus.Players(0, 0, java.util.List.of())),
         java.util.Optional.of(ServerStatus.Version.current()),
         java.util.Optional.empty(),
         false
      );
      this.session.send(new ClientboundStatusResponsePacket(status));
   }

   @Override
   public void handlePingRequest(ServerboundPingRequestPacket packet) {
      this.session.send(new ClientboundPongResponsePacket(packet.getTime()));
   }

   @Override
   public void onDisconnect(DisconnectionDetails details) {
      PbSessionManager.remove(this.session);
   }

   @Override
   public net.minecraft.network.protocol.PacketFlow flow() {
      return net.minecraft.network.protocol.PacketFlow.SERVERBOUND;
   }

   @Override
   public boolean isAcceptingMessages() {
      return true;
   }
}
