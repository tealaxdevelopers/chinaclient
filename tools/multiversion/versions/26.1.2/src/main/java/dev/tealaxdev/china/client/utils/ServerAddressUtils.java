/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.utils;

import dev.tealaxdev.china.client.ClientAccess;
import java.net.SocketAddress;
import java.util.Locale;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.Connection;

public final class ServerAddressUtils {
   private static final String fallbackServerAddress;

   static {
      fallbackServerAddress = "singleplayer";
   }

   private ServerAddressUtils() {}

   public static String getCurrentServerAddress() {
      String address = null;

      try {
         ClientPacketListener packetListener = ClientAccess.cnclientMinecraft.getConnection();
         Connection connection = packetListener.getConnection();
         SocketAddress remoteAddress = connection.getRemoteAddress();
         address = remoteAddress.toString();

         int separatorIndex = address.indexOf(':');
         if (separatorIndex > 0) {
            address = address.substring(0, separatorIndex);
         }

         while (address.endsWith(".")) {
            address = address.substring(0, address.length() - 1);
         }
      } catch (Throwable ignoredFailure) {
      }

      return address != null && !address.isEmpty() ? address : fallbackServerAddress;
   }

   public static String getCurrentServerHost() {
      ServerData server = ClientAccess.cnclientMinecraft.getCurrentServer();
      if (server != null && server.ip != null) {
         return server.ip.toLowerCase(Locale.ROOT);
      }
      return getCurrentServerAddress().toLowerCase(Locale.ROOT);
   }

   public static boolean isCrystalPvpCC() {
      return getCurrentServerHost().contains("crystalpvp.cc");
   }
}
