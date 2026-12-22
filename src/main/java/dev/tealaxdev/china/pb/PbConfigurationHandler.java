package dev.tealaxdev.china.pb;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
//#if MC_1_21_5
//#else
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
//#endif
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.configuration.ClientboundFinishConfigurationPacket;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;
//#if MC_1_21_8
//#else
import net.minecraft.network.protocol.configuration.ServerboundAcceptCodeOfConductPacket;
//#endif
import net.minecraft.network.protocol.configuration.ServerboundFinishConfigurationPacket;
import net.minecraft.network.protocol.configuration.ServerboundSelectKnownPacks;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;

public final class PbConfigurationHandler implements ServerConfigurationPacketListener {
   private final PbSession session;
   private boolean enteredPlay;

   public PbConfigurationHandler(PbSession session) {
      this.session = session;
   }

   public void start() {
      // Keep-alives are valid in configuration too, and this phase can sit idle
      // for a long time (resource pack download) while the client's 30 second
      // read timeout runs.
      this.session.startKeepAlive();
      // SSH-style: with no configured password the proxy refuses every login
      // instead of running open. A blank password is not "no password" - the
      // explicit pb.no.password flag is the only way to opt out.
      if (!PbConfig.get().noPassword() && PbConfig.get().password().isBlank()) {
         this.session.disconnect(Component.literal("PingBypass: server password is not configured"));
         return;
      }
      for (Packet<?> packet : PbBridge.configurationPackets()) {
         if (packet instanceof ClientboundFinishConfigurationPacket) {
            continue;
         }
         this.session.send(packet);
      }
      if (!PbConfig.get().noPassword()) {
         this.session.send(new ClientboundCustomPayloadPacket(new PbPayload(PbPayload.Kind.PASSWORD)));
      }
      this.session.send(ClientboundFinishConfigurationPacket.INSTANCE);
   }

   @Override
   public void handleCustomPayload(ServerboundCustomPayloadPacket packet) {
      if (packet.payload() instanceof PbPayload payload && payload.kind() == PbPayload.Kind.PASSWORD) {
         String expected = PbConfig.get().password();
         // A blank configured password must never accept a blank client
         // password: the old `expected.isBlank()` branch let anyone in.
         // Constant-time comparison: equals() leaks the matching prefix
         // length through its timing.
         if (!expected.isBlank() && MessageDigest.isEqual(
            expected.getBytes(StandardCharsets.UTF_8),
            payload.value().getBytes(StandardCharsets.UTF_8)
         )) {
            this.session.setPasswordAccepted(true);
         } else {
            this.session.disconnect(Component.literal("PingBypass: wrong password"));
         }
      }
   }

   @Override
   public void handleConfigurationFinished(ServerboundFinishConfigurationPacket packet) {
      if (!PbConfig.get().noPassword()) {
         if (PbConfig.get().password().isBlank()) {
            this.session.disconnect(Component.literal("PingBypass: server password is not configured"));
            return;
         }
         if (!this.session.isPasswordAccepted()) {
            this.session.disconnect(Component.literal("PingBypass: password required"));
            return;
         }
      }
      if (this.enteredPlay) {
         // A duplicated finish packet must not rebuild the join and reset the
         // session state a second time.
         return;
      }
      this.enteredPlay = true;
      PbBridge.enterPlay(this.session);
   }

   @Override
   public void handleSelectKnownPacks(ServerboundSelectKnownPacks packet) {
   }

   //#if MC_1_21_8
   //#else
   @Override
   public void handleAcceptCodeOfConduct(ServerboundAcceptCodeOfConductPacket packet) {
   }
   //#endif

   @Override
   public void handleKeepAlive(ServerboundKeepAlivePacket packet) {
   }

   @Override
   public void handlePong(ServerboundPongPacket packet) {
   }

   @Override
   public void handleResourcePackResponse(ServerboundResourcePackPacket packet) {
   }

   @Override
   public void handleClientInformation(ServerboundClientInformationPacket packet) {
   }

//#if MC_1_21_5
//#else
   @Override
   public void handleCustomClickAction(ServerboundCustomClickActionPacket packet) {
   }
//#endif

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
