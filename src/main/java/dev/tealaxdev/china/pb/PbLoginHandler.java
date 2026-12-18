package dev.tealaxdev.china.pb;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.network.protocol.login.ClientboundLoginCompressionPacket;
import net.minecraft.network.protocol.login.ClientboundLoginFinishedPacket;
import net.minecraft.network.protocol.login.ServerLoginPacketListener;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.network.protocol.login.ServerboundKeyPacket;
import net.minecraft.network.protocol.login.ServerboundLoginAcknowledgedPacket;

public final class PbLoginHandler implements ServerLoginPacketListener {
   private final PbSession session;

   public PbLoginHandler(PbSession session) {
      this.session = session;
   }

   @Override
   public void handleHello(ServerboundHelloPacket packet) {
      GameProfile bot = PbBridge.localProfile();
      GameProfile profile = bot != null ? bot : new GameProfile(
         packet.profileId() == null
            ? UUID.nameUUIDFromBytes(("OfflinePlayer:" + packet.name()).getBytes(java.nio.charset.StandardCharsets.UTF_8))
            : packet.profileId(),
         packet.name()
      );
      this.session.setProfile(profile);
      //#if MC_26_2
      this.session.connection().send(new ClientboundLoginFinishedPacket(profile, profile.id()));
      //#else
      this.session.connection().send(new ClientboundLoginFinishedPacket(profile));
      //#endif
   }

   @Override
   public void handleKey(ServerboundKeyPacket packet) {
      // Offline proxy; encryption is handled by the real server connection only.
   }

   @Override
   public void handleCustomQueryPacket(ServerboundCustomQueryAnswerPacket packet) {
   }

   @Override
   public void handleLoginAcknowledgement(ServerboundLoginAcknowledgedPacket packet) {
      PbConfigurationHandler configuration = new PbConfigurationHandler(this.session);
      this.session.connection().setupInboundProtocol(ConfigurationProtocols.SERVERBOUND, configuration);
      this.session.connection().setupOutboundProtocol(ConfigurationProtocols.CLIENTBOUND);
      configuration.start();
   }

   @Override
   public void handleCookieResponse(ServerboundCookieResponsePacket packet) {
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
