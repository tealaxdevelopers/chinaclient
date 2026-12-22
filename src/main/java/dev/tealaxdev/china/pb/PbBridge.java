package dev.tealaxdev.china.pb;

import com.mojang.authlib.GameProfile;
import dev.tealaxdev.china.client.CNClient;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.Connection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.configuration.ClientConfigurationPacketListener;
import net.minecraft.network.protocol.game.GameProtocols;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheCenterPacket;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundPaddleBoatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.handshake.HandshakeProtocols;
import net.minecraft.network.protocol.login.LoginProtocols;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;

/**
 * Bridge between the local PingBypass proxy and the headless Minecraft
 * connection that keeps the real server session alive.
 */
public final class PbBridge {
   // Guards CONFIGURATION_PACKETS: the bot connection captures on its netty
   // thread while a proxy session replays the list from another one. A
   // CopyOnWriteArrayList alone is not enough because its iterator keeps the
   // array it was created with, so a clear() during iteration would still
   // replay the previous server's packets.
   private static final Object CONFIGURATION_LOCK = new Object();
   private static final List<Packet<?>> CONFIGURATION_PACKETS = new ArrayList<>();
   private static volatile Connection configurationOwner;
   private static volatile boolean configurationPhaseActive;
   private static final Set<Connection> PROXY_CONNECTIONS = ConcurrentHashMap.newKeySet();
   private static final Map<Packet<?>, Boolean> FORWARDED =
      Collections.synchronizedMap(new IdentityHashMap<>());
   private static volatile int lastCenterX = Integer.MIN_VALUE;
   private static volatile int lastCenterZ = Integer.MIN_VALUE;
   private static volatile long lastTeleportLog;
   private static volatile long lastPingLog;
   private static volatile ClientboundPlayerPositionPacket lastServerTeleport;
   private static volatile Connection lastServerTeleportConnection;
   // Last teleport accept swallowed while a proxy session was playing. If that
   // session dies before its client answers, the server keeps waiting and
   // ignores every later movement packet, so it is re-sent once no session is
   // left (a duplicate accept for an already answered id is ignored).
   private static volatile int suppressedAcceptId = Integer.MIN_VALUE;
   private static volatile Connection suppressedAcceptConnection;
   // The server disconnects a player that answers the same teleport twice
   // (awaitingPositionFromClient is already null on the second accept). Two
   // clients drive this connection (the bot and the proxy), so every accept
   // that actually reaches the server is recorded and any later accept for the
   // same id - forwarded, re-sent on session close, or sent by the bot itself -
   // is dropped instead of producing a duplicate.
   private static final Object ACCEPT_LOCK = new Object();
   private static Connection lastAcceptedConnection;
   private static int lastAcceptedId = Integer.MIN_VALUE;

   private PbBridge() {
   }

   public static void register(Connection connection) {
      PROXY_CONNECTIONS.add(connection);
   }

   public static void unregister(Connection connection) {
      PROXY_CONNECTIONS.remove(connection);
   }

   public static boolean isProxy(Connection connection) {
      return PROXY_CONNECTIONS.contains(connection);
   }

   public static ClientPacketListener target() {
      Minecraft minecraft = Minecraft.getInstance();
      return minecraft != null ? minecraft.getConnection() : null;
   }

   public static Connection targetConnection() {
      ClientPacketListener listener = target();
      return listener == null ? null : listener.getConnection();
   }

   public static RegistryAccess registryAccess() {
      ClientPacketListener listener = target();
      return listener == null ? null : listener.registryAccess();
   }

   public static GameProfile localProfile() {
      ClientPacketListener listener = target();
      return listener == null ? null : listener.getLocalGameProfile();
   }

   public static boolean answerCommonPacket(Connection connection, Packet<?> packet) {
      if (!PbServer.isRunning()) {
         return false;
      }
      Connection target = targetConnection();
      if (target == null || target != connection || isProxy(connection)) {
         return false;
      }
      if (packet instanceof ClientboundKeepAlivePacket keepAlive) {
         connection.send(new net.minecraft.network.protocol.common.ServerboundKeepAlivePacket(keepAlive.getId()));
         return true;
      }
      if (packet instanceof ClientboundPingPacket ping) {
         // Grim and other anticheats use ping packets as ordered transactions.
         // Answering on the bot's netty thread moves the transaction ahead of
         // the user's teleport acknowledgement, which makes the server believe
         // the teleport was ignored and turns every setback into an endless
         // setback loop. With a playing session the user's client must reply,
         // in the same order it processes the teleport and the ping.
         if (hasPlayingSession()) {
            return false;
         }
         connection.send(new net.minecraft.network.protocol.common.ServerboundPongPacket(ping.getId()));
         return true;
      }
      return false;
   }

   public static void toServer(PbSession session, Packet<?> packet) {
      Connection connection = targetConnection();
      if (connection == null || !connection.isConnected()) {
         return;
      }
      if (session != null && !session.isOpen()) {
         // The proxy client is gone; its last packets must not reach the live
         // server session.
         return;
      }
      if (packet instanceof net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket accept
         && !registerAccept(connection, accept.getId())) {
         // Another client already answered this teleport id.
         return;
      }
      // size/clear/put must be atomic together: another proxy thread clearing
      // in between would drop a packet we just marked as forwarded.
      synchronized (FORWARDED) {
         if (FORWARDED.size() > 8192) {
            FORWARDED.clear();
         }
         FORWARDED.put(packet, Boolean.TRUE);
      }
      connection.send(packet);
   }

   /** Called from the Connection mixin for every inbound packet. */
   public static void onReceive(Connection connection, Packet<?> packet) {
      if (!PbServer.isRunning() || isProxy(connection)) {
         return;
      }
      if (packet instanceof ClientboundKeepAlivePacket) {
         return;
      }
      if (packet instanceof ClientboundPingPacket ping) {
         long now = System.currentTimeMillis();
         if (now - lastPingLog > 1000L) {
            lastPingLog = now;
            CNClient.LOGGER.info("PB transaction ping id={}", ping.getId());
         }
      }
      if (connection.getPacketListener() instanceof ClientConfigurationPacketListener) {
         // Every configuration phase starts a fresh replay list: a new
         // connection after a reconnect, and also the same connection
         // re-entering configuration after a server-driven reconfigure.
         // Appending to the previous phase's list would replay stale
         // registry data to the next proxy client.
         synchronized (CONFIGURATION_LOCK) {
            if (configurationOwner != connection || !configurationPhaseActive) {
               CONFIGURATION_PACKETS.clear();
               configurationOwner = connection;
               configurationPhaseActive = true;
            }
            CONFIGURATION_PACKETS.add(packet);
         }
         return;
      }
      if (configurationPhaseActive && configurationOwner == connection) {
         // Left configuration: the next configuration packet on this
         // connection starts a new phase and must clear the list again.
         synchronized (CONFIGURATION_LOCK) {
            if (configurationOwner == connection) {
               configurationPhaseActive = false;
            }
         }
      }
      ClientPacketListener target = target();
      if (target == null || target.getConnection() != connection) {
         return;
      }
      if (packet instanceof ClientboundPlayerPositionPacket position) {
         // A relative teleport carries deltas, so resolve the absolute
         // position against the bot's live state on the main thread instead.
         lastServerTeleport = position;
         lastServerTeleportConnection = connection;
         long now = System.currentTimeMillis();
         if (now - lastTeleportLog > 1000L) {
            lastTeleportLog = now;
            CNClient.LOGGER.info(
               "PB server teleport id={} pos={} rot=({}, {}) rel={}",
               position.id(),
               position.change().position(),
               position.change().yRot(),
               position.change().xRot(),
               position.relatives()
            );
         }
      }
      if (packet instanceof net.minecraft.network.protocol.game.ClientboundLoginPacket
         || packet instanceof net.minecraft.network.protocol.game.ClientboundRespawnPacket) {
         // New world or new server session: a teleport captured before it is stale.
         lastServerTeleport = null;
         lastServerTeleportConnection = null;
      }
      if (packet instanceof ClientboundSetChunkCacheCenterPacket center
         && (center.getX() != lastCenterX || center.getZ() != lastCenterZ)) {
         lastCenterX = center.getX();
         lastCenterZ = center.getZ();
         CNClient.LOGGER.info("PB server chunk center {}/{}", lastCenterX, lastCenterZ);
      }
      for (PbSession session : PbSessionManager.sessions()) {
         session.offer(packet);
      }
   }

   public static boolean hasPlayingSession() {
      for (PbSession session : PbSessionManager.sessions()) {
         if (session.isPlaying()) {
            return true;
         }
      }
      return false;
   }

   /**
    * Called when a proxy session closed: if no session is left, re-sends the
    * last teleport accept that was suppressed on behalf of a proxy client.
    * Otherwise the server would keep waiting for it and ignore the bot's
    * movement forever.
    */
   public static void onSessionClosed() {
      if (hasPlayingSession()) {
         return;
      }
      int id = suppressedAcceptId;
      Connection connection = suppressedAcceptConnection;
      suppressedAcceptId = Integer.MIN_VALUE;
      suppressedAcceptConnection = null;
      if (id == Integer.MIN_VALUE || connection == null) {
         return;
      }
      if (connection != targetConnection() || !connection.isConnected()) {
         return;
      }
      if (!registerAccept(connection, id)) {
         // The proxy answered this teleport already; only an accept the server
         // is still waiting for may be re-sent.
         return;
      }
      CNClient.LOGGER.info("PB re-sending suppressed teleport accept id={}", id);
      connection.send(new net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket(id));
   }

   public static Vec3 lastServerPosition() {
      ClientboundPlayerPositionPacket teleport = lastServerTeleport;
      if (teleport == null || lastServerTeleportConnection != targetConnection()) {
         // Never resolve a teleport captured on another connection or server.
         return null;
      }
      if (teleport.relatives().isEmpty()) {
         return teleport.change().position();
      }
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.player == null) {
         return null;
      }
      PositionMoveRotation base = PositionMoveRotation.of(minecraft.player);
      return PositionMoveRotation.calculateAbsolute(base, teleport.change(), teleport.relatives()).position();
   }

   /** True when a packet from the bot's own client must not reach the server. */
   public static boolean suppressBotPacket(Connection connection, Packet<?> packet) {
      if (!PbServer.isRunning()) {
         return false;
      }
      Connection target = targetConnection();
      if (target == null || target != connection) {
         return false;
      }
      if (consumeForwarded(packet)) {
         return false;
      }
      boolean playing = hasPlayingSession();
      if (packet instanceof net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket accept) {
         ClientboundPlayerPositionPacket teleport = lastServerTeleport;
         if (teleport != null && teleport.id() == accept.getId()) {
            // The bot's client applied this teleport: a later join must use the
            // live player position instead of resolving it a second time.
            lastServerTeleport = null;
            lastServerTeleportConnection = null;
         }
         if (playing) {
            suppressedAcceptId = accept.getId();
            suppressedAcceptConnection = connection;
         } else if (!registerAccept(connection, accept.getId())) {
            // The proxy already answered this id; a second accept for the same
            // teleport makes the server disconnect for invalid movement.
            return true;
         }
      }
      if (packet instanceof ServerboundMovePlayerPacket) {
         return true;
      }
      if (packet instanceof ServerboundPlayerInputPacket
         || packet instanceof net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket
         || packet instanceof net.minecraft.network.protocol.game.ServerboundContainerClickPacket
         || packet instanceof net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket
         || packet instanceof net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket
         || packet instanceof net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket
         || packet instanceof net.minecraft.network.protocol.game.ServerboundSwingPacket
         || packet instanceof net.minecraft.network.protocol.game.ServerboundInteractPacket
         || packet instanceof net.minecraft.network.protocol.game.ServerboundUseItemPacket
         || packet instanceof net.minecraft.network.protocol.game.ServerboundUseItemOnPacket
         || packet instanceof net.minecraft.network.protocol.game.ServerboundPlayerActionPacket
         || packet instanceof net.minecraft.network.protocol.game.ServerboundClientCommandPacket
         || packet instanceof ServerboundMoveVehiclePacket
         || packet instanceof ServerboundPaddleBoatPacket) {
         return true;
      }
      if (!playing) {
         return false;
      }
      return packet instanceof net.minecraft.network.protocol.game.ServerboundClientTickEndPacket
         || packet instanceof net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket
         || packet instanceof net.minecraft.network.protocol.common.ServerboundClientInformationPacket
         || packet instanceof net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket
         || packet instanceof net.minecraft.network.protocol.game.ServerboundContainerClosePacket
         || packet instanceof net.minecraft.network.protocol.common.ServerboundPongPacket
         || packet instanceof net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
   }

   private static boolean consumeForwarded(Packet<?> packet) {
      return FORWARDED.remove(packet) != null;
   }

   /**
    * Records that a teleport accept reached the server on a connection.
    *
    * <p>Ids are unique per connection (the server increments them for every
    * teleport), so a repeated id is always a duplicate answer, never a new
    * teleport.</p>
    *
    * @return false when the same id was already answered on this connection
    */
   private static boolean registerAccept(Connection connection, int id) {
      synchronized (ACCEPT_LOCK) {
         if (connection == lastAcceptedConnection && id == lastAcceptedId) {
            return false;
         }
         lastAcceptedConnection = connection;
         lastAcceptedId = id;
         return true;
      }
   }

   public static List<Packet<?>> configurationPackets() {
      // Snapshot: the caller replays the list while the bot connection may be
      // capturing the next configuration phase.
      synchronized (CONFIGURATION_LOCK) {
         return List.copyOf(CONFIGURATION_PACKETS);
      }
   }

   public static void enterPlay(PbSession session) {
      RegistryAccess registries = registryAccess();
      if (registries == null) {
         session.disconnect(Component.literal("PingBypass: no server connection"));
         return;
      }
      // Buffer live packets before installing the protocols: anything arriving
      // between the client's configuration finish and this point would
      // otherwise be dropped instead of replayed after the synthetic join.
      session.beginJoin();
      Function<ByteBuf, RegistryFriendlyByteBuf> decorator = RegistryFriendlyByteBuf.decorator(registries);
      var inbound = GameProtocols.SERVERBOUND_TEMPLATE.bind(decorator, () -> true);
      var outbound = GameProtocols.CLIENTBOUND_TEMPLATE.bind(decorator);
      session.connection().setupInboundProtocol(inbound, PbPlayHandler.create(session));
      session.connection().setupOutboundProtocol(outbound);
      Minecraft.getInstance().execute(() -> {
         try {
            PbJoinWorld.join(session);
         } catch (Throwable failure) {
            CNClient.LOGGER.error("PingBypass join failed", failure);
            session.rejectJoin();
            session.disconnect(Component.literal("PingBypass: join failed"));
         }
      });
   }

   public static void handshake(PbSession session) {
      session.connection().setupInboundProtocol(
         HandshakeProtocols.SERVERBOUND,
         new PbHandshakeHandler(session)
      );
      session.connection().setupInboundProtocol(
         LoginProtocols.SERVERBOUND,
         new PbLoginHandler(session)
      );
      session.connection().setupInboundProtocol(
         ConfigurationProtocols.SERVERBOUND,
         new PbConfigurationHandler(session)
      );
   }

   public static void disconnectTarget() {
      Connection connection = targetConnection();
      if (connection != null) {
         connection.disconnect(Component.literal("PingBypass"));
      }
   }
}
