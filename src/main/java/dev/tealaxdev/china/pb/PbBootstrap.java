package dev.tealaxdev.china.pb;

import dev.tealaxdev.china.client.CNClient;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.exploit.PingBypassModule;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

public final class PbBootstrap {
   private static boolean connecting;
   private static int ticks;
   private static int latencyTicks;
   private static long lastAttempt;
   private static long retryDelay = 15_000L;
   private static Object lastDisconnect;

   private PbBootstrap() {
   }

   /** Called from the main entrypoint, before networking is frozen. */
   public static void initRegistry() {
      try {
         PbConfig.get().load();
//#if MC_1_21_11
         PayloadTypeRegistry.configurationS2C().register(PbPayload.ID, PbPayload.CODEC);
         PayloadTypeRegistry.configurationC2S().register(PbPayload.ID, PbPayload.CODEC);
         PayloadTypeRegistry.playS2C().register(PbPayload.ID, PbPayload.CODEC);
         PayloadTypeRegistry.playC2S().register(PbPayload.ID, PbPayload.CODEC);
//#else
         PayloadTypeRegistry.clientboundConfiguration().register(PbPayload.ID, PbPayload.CODEC);
         PayloadTypeRegistry.serverboundConfiguration().register(PbPayload.ID, PbPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(PbPayload.ID, PbPayload.CODEC);
         PayloadTypeRegistry.serverboundPlay().register(PbPayload.ID, PbPayload.CODEC);
//#endif
      } catch (Throwable failure) {
         CNClient.LOGGER.error("PingBypass registry failed", failure);
      }
   }

   /** Called from the client entrypoint. */
   public static void initClient() {
      try {
         ClientConfigurationNetworking.registerGlobalReceiver(PbPayload.ID, (payload, context) -> {
            if (payload.kind() != PbPayload.Kind.PASSWORD) {
               return;
            }
            PingBypassModule module = ClientContext.getModule(PingBypassModule.class);
            String password = module == null ? "" : module.getProxyPassword();
            context.responseSender().sendPacket(new PbPayload(PbPayload.Kind.PASSWORD, password));
         });
      } catch (Throwable failure) {
         CNClient.LOGGER.error("PingBypass receiver failed", failure);
      }
      try {
         PbServer.startIfConfigured();
         PbSshServer.startIfConfigured();
         ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            PbServer.stopIfRunning();
            PbSshServer.stopIfRunning();
            PbSshTunnel.stop();
         });
      } catch (Throwable failure) {
         CNClient.LOGGER.error("PingBypass server failed", failure);
      }
      String target = PbConfig.get().target();
      if (target.isBlank()) {
         return;
      }
      if (PbConfig.get().isServer()) {
//#if MC_1_21_11
         Minecraft.getInstance().noRender = true;
//#else
         CNClient.LOGGER.info("PingBypass server mode enabled; skipping render initialization is handled by the bootstrap.");
//#endif
      }
      CNClient.LOGGER.info("PingBypass target {} (server={})", target, PbServer.isRunning());
      ClientTickEvents.END_CLIENT_TICK.register(PbBootstrap::tick);
   }

   private static String plainText(Object value) {
      if (value == null) {
         return "";
      }
      if (value instanceof net.minecraft.network.chat.Component component) {
         return component.getString();
      }
      try {
         var method = value.getClass().getMethod("method_10851");
         Object text = method.invoke(value);
         if (text instanceof String string) {
            return string;
         }
      } catch (Throwable ignored) {
      }
      String raw = String.valueOf(value);
      var matcher = java.util.regex.Pattern.compile("literal\\{([^}]*)\\}").matcher(raw);
      StringBuilder plain = new StringBuilder();
      while (matcher.find()) {
         plain.append(matcher.group(1));
      }
      return plain.length() > 0 ? plain.toString() : raw;
   }

   private static void logDisconnect(DisconnectedScreen screen) {
      String longest = "";
      for (var field : DisconnectedScreen.class.getDeclaredFields()) {
         if (net.minecraft.client.gui.screens.Screen.class.isAssignableFrom(field.getType())) {
            continue;
         }
         try {
            field.setAccessible(true);
            Object value = field.get(screen);
            if (value == null) {
               continue;
            }
            String text = plainText(value);
            if (text.length() > longest.length()) {
               longest = text;
            }
         } catch (Throwable ignored) {
         }
      }
      if (longest.length() < 60) {
         return;
      }
      if (longest.length() > 4000) {
         longest = longest.substring(0, 4000);
      }
      CNClient.LOGGER.info("PingBypass kick: {}", longest);
   }

   private static void tick(Minecraft client) {
      if (client.screen instanceof DisconnectedScreen screen) {
         if (screen != lastDisconnect) {
            lastDisconnect = screen;
            logDisconnect(screen);
            // AntiBot systems blacklist an IP that reconnects every few seconds.
            // Back off long enough for the verification and the blacklist to settle.
            retryDelay = 300_000L;
            // Start the backoff now, not at the last connect attempt: a long
            // session would otherwise make the delay look already expired.
            lastAttempt = System.currentTimeMillis();
            ticks = 0;
         }
      } else {
         // Do not keep the last DisconnectedScreen (and its whole UI tree) alive.
         lastDisconnect = null;
      }
      if (client.getConnection() != null) {
         connecting = false;
         retryDelay = 15_000L;
         if (++latencyTicks % 200 == 0 && client.player != null) {
            var info = client.getConnection().getPlayerInfo(client.player.getUUID());
            if (info != null) {
               CNClient.LOGGER.info("PingBypass target latency {} ms", info.getLatency());
            }
         }
         return;
      }
      if (client.screen == null) {
         return;
      }
      // The backoff must also apply when a previous attempt already finished:
      // connecting is cleared as soon as the connection exists, so checking the
      // delay only inside `if (connecting)` skipped it after every reconnect.
      if (lastAttempt != 0L && System.currentTimeMillis() - lastAttempt < retryDelay) {
         return;
      }
      if (connecting) {
         connecting = false;
         ticks = 0;
      }
      if (!(client.screen instanceof TitleScreen) && !(client.screen instanceof DisconnectedScreen)) {
         return;
      }
      if (++ticks < 40) {
         return;
      }
      connecting = true;
      lastAttempt = System.currentTimeMillis();
      String target = PbConfig.get().target();
      CNClient.LOGGER.info("PingBypass connecting to {}", target);
      try {
         ServerAddress address = ServerAddress.parseString(target);
         ServerData data = new ServerData("PingBypass", target, ServerData.Type.OTHER);
         client.execute(() -> ConnectScreen.startConnecting(client.screen, client, address, data, false, null));
      } catch (Throwable failure) {
         connecting = false;
         CNClient.LOGGER.error("PingBypass connect failed", failure);
      }
   }
}

