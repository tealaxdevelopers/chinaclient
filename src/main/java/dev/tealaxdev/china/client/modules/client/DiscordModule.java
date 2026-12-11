package dev.tealaxdev.china.client.modules.client;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.CNClient;
import dev.tealaxdev.china.client.events.MinecraftTickEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.jagrosh.discordipc.IPCClient;
import com.jagrosh.discordipc.entities.ActivityType;
import com.jagrosh.discordipc.entities.DiscordBuild;
import com.jagrosh.discordipc.entities.RichPresence;
import com.jagrosh.discordipc.entities.StatusDisplayType;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;

public class DiscordModule extends Module {
   private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
   private static final String ICON_URL = "https://cdn.discordapp.com/app-icons/1055222411819241572/22387af3b091639d90c2335d52cf11b7.png";
   private final Setting<Boolean> serverSetting;
   private volatile CompletableFuture<IPCClient> connectionFuture;
   private volatile boolean connectionCancelled;
   private long startTimestamp;
   private volatile boolean reconnecting;
   private final ElapsedTimer reconnectTimer = new ElapsedTimer();
   private String lastDetails;
   private final ElapsedTimer resendTimer = new ElapsedTimer();
   private final ElapsedTimer updateTimer;

   public DiscordModule() {
      super("Discord", "Displays cnclient as your Discord activity.", ModuleCategory.CLIENT, new String[0]);
      this.serverSetting = this.add(new BooleanSetting("Server", false));
      this.startTimestamp = System.currentTimeMillis();
      this.updateTimer = new ElapsedTimer();

      this.setDrawn(false);
   }

   @Override
   public void onEnable() {
      this.startTimestamp = System.currentTimeMillis();
      this.closeClient();
      this.reconnecting = false;
      this.startConnection();
   }

   private void startConnection() {
      this.connectionCancelled = false;
      this.lastDetails = null;
      CompletableFuture<IPCClient> pending = CompletableFuture.supplyAsync(() -> {
         IPCClient client = new IPCClient(1055222411819241572L);
         try {
            client.connect(new DiscordBuild[0]);
            return client;
         } catch (Exception failure) {
            try { client.close(); } catch (Exception cleanup) { failure.addSuppressed(cleanup); }
            throw new java.util.concurrent.CompletionException(failure);
         }
      });
      this.connectionFuture = pending;
      pending.whenComplete((client, failure) -> {
         if (failure != null) {
            LOGGER.warn("Discord connection failed: {}", failure.getClass().getSimpleName());
            if (this.reconnecting) {
               // Discord is probably still restarting; onTick will try again.
               this.reconnectTimer.reset();
               return;
            }
            ClientAccess.mc().execute(() -> {
               if (this.connectionFuture == pending && this.isToggled()) this.toggle();
            });
         } else if (client != null && this.connectionCancelled) {
            try { client.close(); } catch (Exception cleanup) {
               LOGGER.debug("Could not close cancelled Discord connection", cleanup);
            }
         }
      });
   }

   @Override
   public void onDisable() {
      this.closeClient();
   }

   @EventHandler
   private void onTick(MinecraftTickEvent event) {
      try {
         CompletableFuture<IPCClient> pendingConnection = this.connectionFuture;
         if (pendingConnection == null || !pendingConnection.isDone()) {
            return;
         }
         IPCClient existingClient;
         try {
            existingClient = pendingConnection.getNow(null);
         } catch (java.util.concurrent.CompletionException failedAttempt) {
            // A failed reconnect leaves an exceptionally completed future here.
            // getNow rethrows it, which used to skip the reconnect branch below
            // and strand the module enabled-but-disconnected until re-toggled.
            if (!this.reconnecting) {
               return;
            }
            existingClient = null;
         }
         if (existingClient == null || existingClient.getStatus() != com.jagrosh.discordipc.entities.pipe.PipeStatus.CONNECTED) {
            // Connection failed or Discord closed the pipe: reconnect instead of staying dead until re-toggled.
            if (this.reconnectTimer.hasElapsed(10000L)) {
               this.reconnectTimer.reset();
               this.closeClient();
               this.reconnecting = true;
               this.startConnection();
            }
            return;
         }
         ElapsedTimer timerSnapshot = this.updateTimer;
         if (!timerSnapshot.hasElapsed(2500L)) {
            return;
         }
         timerSnapshot = this.updateTimer;
         timerSnapshot.reset();
         IPCClient ipcClient = this.connectionFuture.getNow(null);
         if (ipcClient == null) {
            return;
         }
         RichPresence.Builder presenceBuilder = new RichPresence.Builder();
         presenceBuilder.setLargeImage(ICON_URL, "cnclient v" + CNClient.VERSION, ICON_URL);

         long timestamp = this.startTimestamp;
         presenceBuilder.setStartTimestamp(timestamp);
         ActivityType activityType = ActivityType.Playing;
         presenceBuilder.setActivityType(activityType);
         StatusDisplayType displayType = StatusDisplayType.Name;
         presenceBuilder.setStatusDisplayType(displayType);
         Setting<Boolean> serverVisibilitySetting = this.serverSetting;
         Boolean showServer = serverVisibilitySetting.getValue();
         if (showServer) {
            String serverDetails = "Not playing";
            if (!this.isWorldUnavailable()) {
               ClientPacketListener connection = ClientAccess.mc().player.connection;
               ServerData serverData = connection.getServerData();
               Minecraft minecraft = ClientAccess.mc();
               String serverLocation;
               if (!minecraft.isLocalServer() && serverData != null) {
                  String serverAddress = serverData.ip;
                  serverLocation = "on " + serverAddress;
               } else {
                  serverLocation = "singleplayer";
               }
               serverDetails = "Playing " + serverLocation;
            }
            presenceBuilder.setDetails(serverDetails);
         }
         // Discord rate-limits activity updates: only resend when something changed, or as a keep-alive.
         String details = presenceBuilder.build().toDecodedJson("UTF-8").toString();
         if (details.equals(this.lastDetails) && !this.resendTimer.hasElapsed(30000L)) {
            return;
         }
         this.lastDetails = details;
         this.resendTimer.reset();
         RichPresence presence = presenceBuilder.build();
         ipcClient.sendRichPresence(presence);
      } catch (Exception failure) {
         LOGGER.debug("Could not update Discord rich presence", failure);
      }
   }

   public void closeClient() {
      this.connectionCancelled = true;
      CompletableFuture<IPCClient> pending = this.connectionFuture;
      this.connectionFuture = null;
      if (pending == null) return;
      pending.thenAccept(client -> {
         if (client == null) return;
         try {
            client.sendRichPresence(null);
         } catch (Exception failure) {
            LOGGER.debug("Could not clear Discord activity", failure);
         } finally {
            try { client.close(); } catch (Exception failure) { LOGGER.debug("Could not close Discord connection", failure); }
         }
      });
   }

}
