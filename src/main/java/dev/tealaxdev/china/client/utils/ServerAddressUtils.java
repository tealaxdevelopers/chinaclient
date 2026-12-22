package dev.tealaxdev.china.client.utils;

import dev.tealaxdev.china.client.ClientAccess;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.Locale;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.Connection;

public final class ServerAddressUtils {
   private static final String fallbackServerAddress;
   // Host of the server the player actually asked for while the socket is
   // redirected to the local PingBypass proxy. The handshake consumes it so
   // the relay can resolve the real target instead of the loopback address.
   private static volatile String pendingHandshakeHost;

   static {
      fallbackServerAddress = "singleplayer";
   }

   private ServerAddressUtils() {}

   public static void setPendingHandshakeHost(String host) {
      pendingHandshakeHost = host;
   }

   public static String consumePendingHandshakeHost(String fallback) {
      String pending = pendingHandshakeHost;
      pendingHandshakeHost = null;
      return pending != null && !pending.isBlank() ? pending : fallback;
   }

   public static String getCurrentServerAddress() {
      String address = null;

      try {
         ClientPacketListener packetListener = ClientAccess.mc().getConnection();
         Connection connection = packetListener.getConnection();
         SocketAddress remoteAddress = connection.getRemoteAddress();
         if (remoteAddress instanceof InetSocketAddress inetAddress) {
            // getHostString() has no leading '/' and no port, and keeps IPv6
            // literals intact (toString() would split at the first ':').
            address = inetAddress.getHostString();
         } else {
            address = remoteAddress.toString();
            int separatorIndex = address.lastIndexOf(':');
            if (separatorIndex > 0) {
               address = address.substring(0, separatorIndex);
            }
         }

         while (address.endsWith(".")) {
            address = address.substring(0, address.length() - 1);
         }
      } catch (Throwable ignoredFailure) {
      }

      return address != null && !address.isEmpty() ? address : fallbackServerAddress;
   }

   public static String getCurrentServerHost() {
      ServerData server = ClientAccess.mc().getCurrentServer();
      if (server != null && server.ip != null) {
         return server.ip.toLowerCase(Locale.ROOT);
      }
      return getCurrentServerAddress().toLowerCase(Locale.ROOT);
   }

   public static boolean isCrystalPvpCC() {
      return getCurrentServerHost().contains("crystalpvp.cc");
   }
}
