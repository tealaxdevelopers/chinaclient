package dev.tealaxdev.china.pb;

import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.handshake.ClientIntent;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.network.protocol.handshake.ServerHandshakePacketListener;
import net.minecraft.network.protocol.login.LoginProtocols;
import net.minecraft.network.protocol.status.StatusProtocols;

public final class PbHandshakeHandler implements ServerHandshakePacketListener {
   private final PbSession session;

   public PbHandshakeHandler(PbSession session) {
      this.session = session;
   }

   @Override
   public void handleIntention(ClientIntentionPacket packet) {
      this.session.setProtocolVersion(packet.protocolVersion());
      // TRANSFER opens a login phase too; the proxy is offline and ignores the
      // transfer cookie, so it is handled exactly like LOGIN.
      if (packet.intention() == ClientIntent.LOGIN || packet.intention() == ClientIntent.TRANSFER) {
         this.session.connection().setupInboundProtocol(
            LoginProtocols.SERVERBOUND,
            new PbLoginHandler(this.session)
         );
         this.session.connection().setupOutboundProtocol(LoginProtocols.CLIENTBOUND);
      } else if (packet.intention() == ClientIntent.STATUS) {
         this.session.connection().setupInboundProtocol(
            StatusProtocols.SERVERBOUND,
            new PbStatusHandler(this.session)
         );
         this.session.connection().setupOutboundProtocol(StatusProtocols.CLIENTBOUND);
      }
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
