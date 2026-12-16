package dev.tealaxdev.china.pb;

import com.mojang.authlib.GameProfile;
import io.netty.channel.Channel;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;

/**
 * One client connected to the local PingBypass proxy.
 */
public final class PbSession {
   private static final int MAX_PENDING = 4096;

   private final Channel channel;
   private final Connection connection;
   private final List<Packet<?>> pending = new ArrayList<>();
   private GameProfile profile = new GameProfile(UUID.randomUUID(), "Player");
   private int protocolVersion;
   private volatile boolean passwordAccepted;
   private volatile boolean joining;
   private volatile boolean playing;
   private volatile int joinTeleportId = Integer.MIN_VALUE;
   private boolean joinOverflowReported;
   private final long connectedAt = System.currentTimeMillis();

   public PbSession(Channel channel) {
      this.channel = channel;
      this.connection = new Connection(PacketFlow.SERVERBOUND);
   }

   public Channel channel() {
      return this.channel;
   }

   public Connection connection() {
      return this.connection;
   }

   public GameProfile profile() {
      return this.profile;
   }

   public void setProfile(GameProfile profile) {
      this.profile = profile;
   }

   public int protocolVersion() {
      return this.protocolVersion;
   }

   public void setProtocolVersion(int protocolVersion) {
      this.protocolVersion = protocolVersion;
   }

   public boolean isPasswordAccepted() {
      return this.passwordAccepted;
   }

   public void setPasswordAccepted(boolean passwordAccepted) {
      this.passwordAccepted = passwordAccepted;
   }

   public boolean isPlaying() {
      return this.playing;
   }

   public void setPlaying(boolean playing) {
      this.playing = playing;
   }

   public int joinTeleportId() {
      return this.joinTeleportId;
   }

   public void setJoinTeleportId(int joinTeleportId) {
      this.joinTeleportId = joinTeleportId;
   }

   /** Stops live forwarding until the synthetic join sequence has been queued. */
   public synchronized void beginJoin() {
      this.joining = true;
      this.joinOverflowReported = false;
      this.pending.clear();
   }

   /** Queues one live server packet for this session. */
   public synchronized void offer(Packet<?> packet) {
      if (this.playing) {
         this.sendDirect(packet);
      } else if (this.joining) {
         if (this.pending.size() < MAX_PENDING) {
            this.pending.add(packet);
         } else if (!this.joinOverflowReported) {
            // Dropping packets silently leaves the joining client in a
            // half-desynced state; at least make the loss visible once.
            this.joinOverflowReported = true;
            dev.tealaxdev.china.client.CNClient.LOGGER.warn(
               "PingBypass join backlog is full; dropping server packets for {}",
               this.profile.name()
            );
         }
      }
   }

   /** Finishes the join and flushes everything buffered while it was built. */
   public synchronized void finishJoin() {
      if (!this.joining) {
         return;
      }
      this.joining = false;
      for (Packet<?> packet : this.pending) {
         this.sendDirect(packet);
      }
      this.pending.clear();
      this.playing = true;
   }

   public synchronized void rejectJoin() {
      this.joining = false;
      this.pending.clear();
   }

   public long connectedAt() {
      return this.connectedAt;
   }

   public boolean isOpen() {
      return this.channel.isOpen();
   }

   public synchronized void send(Packet<?> packet) {
      this.sendDirect(packet);
   }

   private void sendDirect(Packet<?> packet) {
      if (this.connection.isConnected()) {
         this.connection.send(packet);
      }
   }

   public void disconnect(Component reason) {
      this.connection.disconnect(reason);
   }
}
