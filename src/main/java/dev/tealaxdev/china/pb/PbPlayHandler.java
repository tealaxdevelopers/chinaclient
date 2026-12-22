package dev.tealaxdev.china.pb;

import dev.tealaxdev.china.client.CNClient;
import java.lang.reflect.Proxy;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerGamePacketListener;

/**
 * Forwards every play-phase packet from the local client to the real server.
 *
 * <p>A dynamic proxy keeps us from implementing the ~50 methods of
 * {@link ServerGamePacketListener} by hand. Every packet handler receives the
 * packet as its single argument, so the proxy can simply forward it.</p>
 */
public final class PbPlayHandler {
   private static volatile long lastMoveLog;
   private static volatile long lastAcceptLog;

   private PbPlayHandler() {
   }

   public static ServerGamePacketListener create(PbSession session) {
      return (ServerGamePacketListener) Proxy.newProxyInstance(
         PbPlayHandler.class.getClassLoader(),
         new Class<?>[]{ServerGamePacketListener.class},
         (proxy, method, args) -> {
            Class<?> type = method.getReturnType();
            if (type == void.class && args != null && args.length == 1 && args[0] instanceof Packet<?> packet) {
               if (packet instanceof net.minecraft.network.protocol.common.ServerboundKeepAlivePacket) {
                  // The only keep-alives this listener can answer are the proxy's
                  // own (PbSession.startKeepAlive): real server keep-alives are
                  // answered on the bot connection and never forwarded. Echoing
                  // one to the server would be an unsolicited keep-alive
                  // response, which vanilla kicks for.
                  return null;
               }
               if (packet instanceof net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket accept) {
                  long now = System.currentTimeMillis();
                  if (now - lastAcceptLog > 1000L) {
                     lastAcceptLog = now;
                     CNClient.LOGGER.info(
                        "PB accept teleport id={} join={} forwarded={}",
                        accept.getId(),
                        session.joinTeleportId(),
                        accept.getId() != session.joinTeleportId()
                     );
                  }
                  if (accept.getId() == session.joinTeleportId()) {
                     // The synthetic join teleport never existed on the real
                     // server. Clear the id so a later server teleport can
                     // never be mistaken for it.
                     session.setJoinTeleportId(Integer.MIN_VALUE);
                     return null;
                  }
                  PbBridge.toServer(session, accept);
                  return null;
               }
               if (packet instanceof net.minecraft.network.protocol.game.ServerboundMovePlayerPacket move) {
                  long now = System.currentTimeMillis();
                  if (now - lastMoveLog > 1000L) {
                     lastMoveLog = now;
                     CNClient.LOGGER.info(
                        "PB move {} pos=({}, {}, {}) rot=({}, {}) ground={} hasPos={} hasRot={}",
                        move.getClass().getSimpleName(),
                        move.getX(0.0),
                        move.getY(0.0),
                        move.getZ(0.0),
                        move.getYRot(0.0F),
                        move.getXRot(0.0F),
                        move.isOnGround(),
                        move.hasPosition(),
                        move.hasRotation()
                     );
                  }
                  net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
                  minecraft.execute(() -> {
                     net.minecraft.client.player.LocalPlayer player = minecraft.player;
                     if (player == null) {
                        return;
                     }
                     double previousY = player.getY();
                     player.setPos(
                        move.getX(player.getX()),
                        move.getY(player.getY()),
                        move.getZ(player.getZ())
                     );
                     player.setYRot(move.getYRot(player.getYRot()));
                     player.setXRot(move.getXRot(player.getXRot()));
                     player.setOnGround(move.isOnGround());
                     double currentY = player.getY();
                     if (currentY < previousY && !move.isOnGround()) {
                        player.fallDistance += (float) (previousY - currentY);
                     } else if (move.isOnGround()) {
                        player.fallDistance = 0.0F;
                     }
                  });
                  PbBridge.toServer(session, move);
                  return null;
               }
               if (packet instanceof net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket heldSlot) {
                  int slot = heldSlot.getSlot();
                  if (net.minecraft.world.entity.player.Inventory.isHotbarSlot(slot)) {
                     net.minecraft.client.Minecraft.getInstance().execute(() -> {
                        net.minecraft.client.player.LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
                        if (player != null) {
                           player.getInventory().setSelectedSlot(slot);
                        }
                     });
                  }
                  PbBridge.toServer(session, packet);
                  return null;
               }
               if (packet instanceof net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket command) {
                  net.minecraft.client.Minecraft.getInstance().execute(() -> {
                     net.minecraft.client.player.LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
                     if (player == null) {
                        return;
                     }
                     switch (command.getAction()) {
                        case START_SPRINTING -> player.setSprinting(true);
                        case STOP_SPRINTING -> player.setSprinting(false);
                        default -> {
                        }
                     }
                  });
                  PbBridge.toServer(session, command);
                  return null;
               }
               if (packet instanceof net.minecraft.network.protocol.game.ServerboundChatPacket chat) {
                  net.minecraft.client.Minecraft.getInstance().execute(() -> {
                     var connection = PbBridge.target();
                     if (connection != null) {
                        connection.sendChat(chat.message());
                     }
                  });
                  return null;
               }
               if (packet instanceof net.minecraft.network.protocol.game.ServerboundChatCommandPacket command) {
                  net.minecraft.client.Minecraft.getInstance().execute(() -> {
                     var connection = PbBridge.target();
                     if (connection != null) {
                        connection.sendCommand(command.command());
                     }
                  });
                  return null;
               }
               if (packet instanceof net.minecraft.network.protocol.game.ServerboundChatCommandSignedPacket command) {
                  net.minecraft.client.Minecraft.getInstance().execute(() -> {
                     var connection = PbBridge.target();
                     if (connection != null) {
                        connection.sendCommand(command.command());
                     }
                  });
                  return null;
               }
               if (packet instanceof net.minecraft.network.protocol.game.ServerboundChatSessionUpdatePacket
                  || packet instanceof net.minecraft.network.protocol.game.ServerboundChatAckPacket) {
                  // Chat is re-sent through the bot connection
                  // (sendChat/sendCommand), which signs with the bot's own
                  // session. Forwarding the proxy client's session update
                  // would replace the server-side key and every re-sent
                  // message would fail signature validation; forwarding its
                  // acknowledgements would slide the server's last-seen window
                  // behind the bot's back and the next signed message would be
                  // kicked for a checksum mismatch.
                  return null;
               }
               PbBridge.toServer(session, packet);
               return null;
            }
            String name = method.getName();
            if (name.equals("equals")) {
               return args != null && args.length == 1 && proxy == args[0];
            }
            if (name.equals("hashCode")) {
               return System.identityHashCode(proxy);
            }
            if (name.equals("toString")) {
               return "PbPlayHandler";
            }
            if (type == boolean.class || type == Boolean.class) {
               return true;
            }
            if (type == PacketFlow.class) {
               return PacketFlow.SERVERBOUND;
            }
            if (type == ConnectionProtocol.class) {
               return ConnectionProtocol.PLAY;
            }
            return null;
         }
      );
   }
}
