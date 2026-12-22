package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.utils.world.WorldUtils;

import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.ConnectScreenConnectEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.exploit.FastLatencyModule;
import dev.tealaxdev.china.client.settings.options.DimensionType;

import com.mojang.authlib.GameProfile;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.Iterator;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;

public final class ServerStateManager implements ClientAccess {
   private static FastLatencyModule fastLatency;
   private static final Pattern LATENCY_PATTERN;
   // Concurrent deque: SetTime packets update this on the Netty thread while the
   // connect handler clears it on the client thread.
   private final ConcurrentLinkedDeque<Float> tickRateSamples;
   private final ElapsedTimer setbackTimer;
   private final ElapsedTimer teleportAckTimer;
   private final ElapsedTimer packetFlowTimer;
   private final ElapsedTimer peakLatencyTimer;
   // PacketEvent handlers run on the Netty channel thread; the tick handler and
   // the public getters run on the client thread. Every field crossing that
   // boundary is volatile so stale values never reach movement/combat modules.
   private volatile float latestTickRate;
   private volatile float averageTickRate;
   private volatile long lastPacketMillis;
   private volatile long lastEntityPacketMillis;
   private volatile long lastTimeUpdateMillis;
   private volatile int teleportId;
   private volatile boolean serverSprinting;
   private volatile boolean serverSneaking;
   // Client-thread snapshot of the local player's sprint flag. Packet handlers
   // run on the Netty thread and must not read LocalPlayer state directly
   // (see the threading note above); they mirror the server view from this.
   private volatile boolean clientSprinting;
   private volatile boolean inEnd;
   private ServerData serverData;
   private volatile int footerLatencyMillis;
   // Packet handlers run on the Netty thread and must never touch the tab-list
   // player map; the client thread refreshes this once per tick instead.
   private volatile int cachedLatencyMillis;
   private int peakLatencyMillis;
   public boolean autoLogged;

   public boolean isServerSneaking() {
      return this.serverSneaking;
   }

   public int getTeleportId() {
      return this.teleportId;
   }

   public ElapsedTimer getTeleportAckTimer() {
      return this.teleportAckTimer;
   }

   public float getTickRate() {
      return this.averageTickRate;
   }

   public long getLastPacketTime() {
      return this.getLastPacketTime(PacketActivity.ANY);
   }

   public boolean isServerSprinting() {
      return this.serverSprinting;
   }

   public int getPlayerLatencyMillis(Player player) {
//#if MC_1_21_11
      if (player == null || ClientAccess.mc().player == null
         || ClientAccess.mc().player.connection == null) {
         return 0;
      }
//#else
      if (player == null || ClientAccess.mc().player == null || ClientAccess.mc().player.connection == null) {
         return 0;
      }
//#endif
      ClientPacketListener capturedConnection = ClientAccess.mc().player.connection;
      GameProfile profile = player.getGameProfile();
      UUID profileId = profile.id();
      PlayerInfo playerInfo = capturedConnection.getPlayerInfo(profileId);
      return playerInfo == null ? 0 : playerInfo.getLatency();
   }

   public float getLatestTickRate() {
      return this.latestTickRate;
   }

   public ElapsedTimer getSetbackTimer() {
      return this.setbackTimer;
   }

   private static FastLatencyModule getFastLatency() {
      if (fastLatency == null) {
         fastLatency = ClientContext.getModule(FastLatencyModule.class);
      }
      return fastLatency;
   }

   public int getLatencyMillis() {
      if (ClientAccess.mc().player == null) {
         return 0;
      }
      FastLatencyModule fastLatencyModule = getFastLatency();
      // The static binding may not have happened yet (early tick before
      // ModuleDependencies.bind), so a null module must fall through to the
      // normal tab-list/player latency path instead of failing every tick.
      if (fastLatencyModule != null && fastLatencyModule.isToggled()) {
         return fastLatencyModule.getLatencyMillis();
      }
      LocalPlayer latencyPlayer = ClientAccess.mc().player;
      int playerLatency = this.getPlayerLatencyMillis(latencyPlayer);
      return playerLatency == 0 ? this.footerLatencyMillis : playerLatency;
   }

   public int getLatencyTicks() {
      // Read the tick-cached value: callers include Netty-thread packet
      // handlers (WorldStateManager glass windows), where querying
      // ClientPacketListener player info is not thread-safe.
      return (int)Math.ceil(this.cachedLatencyMillis / 50.0F);
   }

   public int getPeakLatencyMillis() {
      return this.peakLatencyMillis;
   }

   public ServerData getServerData() {
      return this.serverData;
   }

   public ServerStateManager() {
      this.tickRateSamples = new ConcurrentLinkedDeque<>();
      this.setbackTimer = new ElapsedTimer();
      this.teleportAckTimer = new ElapsedTimer();
      this.packetFlowTimer = new ElapsedTimer();
      this.peakLatencyTimer = new ElapsedTimer();
      ClientAccess.eventBus.subscribe(this);
   }

   static {
      LATENCY_PATTERN = Pattern.compile("\\d+ ping");
   }

   public boolean hasElapsedSinceSetback(long durationMillis) {
      ElapsedTimer timer = this.getSetbackTimer();
      return timer.hasElapsed(durationMillis);
   }

   public void setServerData(ServerData data) {
      this.serverData = data;
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      LocalPlayer tickPlayer = ClientAccess.mc().player;
      if (tickPlayer != null) {
         this.clientSprinting = tickPlayer.isSprinting();
      }
      long packetAgeMillis = System.currentTimeMillis() - this.lastPacketMillis;
      if (packetAgeMillis > 500L) {
         this.packetFlowTimer.reset();
      }

      int latencyMillis = this.getLatencyMillis();
      this.cachedLatencyMillis = latencyMillis;
      if (this.peakLatencyTimer.hasElapsed(10.0D, TimeUnit.SECONDS) || latencyMillis > this.peakLatencyMillis) {
         this.peakLatencyMillis = latencyMillis;
         this.peakLatencyTimer.reset();
      }

      DimensionType dimension = WorldUtils.getDimension();
      this.inEnd = dimension.isEnd();
   }

   public long getLastPacketTime(ServerStateManager.PacketActivity activity) {
      return switch (activity) {
         case ANY -> this.lastPacketMillis;
         case ENTITY -> this.lastEntityPacketMillis;
      };
   }

   @EventHandler(priority = 200)
   private void onConnectionSendPacketEvent(
      PacketEvent.Send event
   ) {
      // Only the de-duplication belongs on the pre-send event. Every listener
      // still runs after this one (the bus fans out without stopping on
      // cancel), so a module can drop the packet after it was seen here; the
      // server-side state is mirrored in onConnectionPostSendPacketEvent.
      if (event.getPacket() instanceof ServerboundPlayerCommandPacket commandPacket) {
         Action action = commandPacket.getAction();
         if (action == Action.START_SPRINTING && this.serverSprinting) {
            event.cancel();
         } else if (action == Action.STOP_SPRINTING && !this.serverSprinting) {
            event.cancel();
         }
      }
   }

   /**
    * Mirrors the server-side state for packets that were really sent.
    *
    * <p>The bus delivers {@link PacketEvent.Send} to every listener without
    * stopping on cancel, so a listener at any priority can drop a packet after
    * this manager has seen it (AntiHunger drops sprint commands, PortalGodMode
    * holds teleport acks). {@link PacketEvent.PostSend} is only posted by the
    * connection once the packet passed that decision, so this mirror never
    * records a sprint, sneak or teleport ack the server never received.
    */
   @EventHandler(priority = -9999, ignoreCancelled = true)
   private void onConnectionPostSendPacketEvent(
      PacketEvent.PostSend event
   ) {
      if (event.getPacket() instanceof ServerboundPlayerCommandPacket commandPacket) {
         if (commandPacket.getAction() == Action.START_SPRINTING) {
            this.serverSprinting = true;
         } else if (commandPacket.getAction() == Action.STOP_SPRINTING) {
            this.serverSprinting = false;
         }
      }

      if (event.getPacket() instanceof ServerboundPlayerInputPacket inputPacket) {
         Input extractedInput;
         try {
            extractedInput = inputPacket.input();
         } catch (Throwable inputFailure) {
            throw new MatchException(inputFailure.toString(), inputFailure);
         }

         this.serverSneaking = extractedInput.shift();
      }

      if (event.getPacket() instanceof ServerboundAcceptTeleportationPacket) {
         this.teleportAckTimer.reset();
      }
   }

   public boolean hasStablePacketFlowFor(long durationMillis) {
      return this.packetFlowTimer.hasElapsed(durationMillis);
   }

   @EventHandler
   private void onConnectScreenConnectEvent(ConnectScreenConnectEvent event) {
      this.autoLogged = false;
      this.footerLatencyMillis = 0;
      this.cachedLatencyMillis = 0;
      this.peakLatencyMillis = 0;
      this.peakLatencyTimer.setTime(-1L);
      // Everything below belongs to one connection. Without the reset a stale
      // sprint/sneak flag cancels the first matching packet on the next server
      // and old telemetry feeds timers until fresh packets finally arrive.
      this.serverSprinting = false;
      this.serverSneaking = false;
      this.clientSprinting = false;
      this.teleportId = 0;
      this.lastPacketMillis = 0L;
      this.lastEntityPacketMillis = 0L;
      this.lastTimeUpdateMillis = 0L;
      this.inEnd = false;
      this.latestTickRate = 0.0F;
      this.averageTickRate = 0.0F;
      this.tickRateSamples.clear();
      this.setbackTimer.reset();
      this.teleportAckTimer.reset();
      this.packetFlowTimer.reset();
   }

   private void recordReceivedPacket(Packet packet) {
      if (packet instanceof ClientboundMoveEntityPacket
         || packet instanceof ClientboundRotateHeadPacket
         || this.inEnd) {
         this.lastEntityPacketMillis = System.currentTimeMillis();
      }

      this.lastPacketMillis = System.currentTimeMillis();
   }

   public float getTickRateScale() {
      // No sample yet (right after login) used to return 0, which turned every
      // "delay / tickRateScale" calculation into Infinity and froze timers.
      if (this.averageTickRate <= 0.0F) {
         return 1.0F;
      }
      return this.averageTickRate / 20.0F;
   }

   @EventHandler
   private void onPacketReceive(
      PacketEvent.Receive event
   ) {
      this.handleReceivedPacket(event.getPacket());
   }

   /**
    * Runs the connection bookkeeping for one received packet. Bundles are
    * expanded: the vanilla bundle handler delivers their contents one by one,
    * so a teleport or time packet inside a bundle must update the same state as
    * a standalone one.
    */
   private void handleReceivedPacket(Packet receivedPacket) {
      this.recordReceivedPacket(receivedPacket);
      if (receivedPacket instanceof ClientboundPlayerPositionPacket positionPacket) {
         this.teleportId = positionPacket.id();
         ElapsedTimer ackTimer = this.teleportAckTimer;
         if (ackTimer.hasElapsed(50L)) {
            this.setbackTimer.reset();
         }

         LocalPlayer sprintPlayer = ClientAccess.mc().player;
//#if MC_1_21_11
         if (sprintPlayer == null) {
            return;
//#else
         if (sprintPlayer != null) {
            // isSprinting() belongs to the client thread; mirror from the
            // per-tick snapshot instead of reading player state on Netty.
            this.serverSprinting = this.clientSprinting;
//#endif
         }
//#if MC_1_21_11
         this.serverSprinting = sprintPlayer.isSprinting();
//#else
//#endif
      }

      if (receivedPacket instanceof ClientboundSetTimePacket) {
         if (this.lastTimeUpdateMillis != 0L) {
            int sampleCount = this.tickRateSamples.size();
//#if MC_1_21_11
            if (sampleCount > (20)) {
//#else
            if (sampleCount >= (20)) {
//#endif
               this.tickRateSamples.poll();
            }

            float maxRate = 2e+01F;
            float rateScale = 2e+01F;
            float periodScale = 1e+03F;
            float measuredTickRate = rateScale
               * (
                  periodScale
                     / (float)(
                        System.currentTimeMillis() - this.lastTimeUpdateMillis
                     )
               );
            float upperClampedRate = Math.min(maxRate, measuredTickRate);
            this.latestTickRate = Math.max(0.0F, upperClampedRate);
            ConcurrentLinkedDeque<Float> samples = this.tickRateSamples;
            float capturedRate = this.latestTickRate;
            samples.add(capturedRate);
            float rateSum = 0.0F;
            Iterator<Float> samplesIterator = this.tickRateSamples.iterator();

            while (samplesIterator.hasNext()) {
               Float sample = samplesIterator.next();
               float sampleMax = 2e+01F;
               float sampleRate = sample;
               float upperClampedSample = Math.min(sampleMax, sampleRate);
               rateSum += Math.max(0.0F, upperClampedSample);
            }

            if (!this.tickRateSamples.isEmpty()) {
               rateSum /= this.tickRateSamples.size();
            }

            double averageAsDouble = rateSum;
            float averagedRate;
            if (averageAsDouble > 19.95D) {
               averagedRate = 2e+01F;
            } else {
               averagedRate = rateSum;
            }

            this.averageTickRate = averagedRate;
         }

         this.lastTimeUpdateMillis = System.currentTimeMillis();
      }

      if (receivedPacket instanceof ClientboundBundlePacket bundlePacket) {
         for (Packet<?> subpacket : bundlePacket.subPackets()) {
            EventBus eventBus = ClientAccess.eventBus;
            PacketEvent.Receive subpacketEvent = new PacketEvent.Receive(subpacket);
            // The post is synchronous and this manager listens to its own
            // event, so onPacketReceive already runs handleReceivedPacket for
            // the subpacket. Calling it again here would process every bundled
            // packet twice; a SetTime twice in a row even fabricates a ~0 ms
            // delta and a bogus 20 tps sample.
            eventBus.post(subpacketEvent);
         }
      }

      if (receivedPacket instanceof ClientboundTabListPacket tabListPacket) {
//#if MC_1_21_11
         LocalPlayer player = ClientAccess.mc().player;
         if (player == null || player.connection == null) {
//#else
         if (ClientAccess.mc().player == null || ClientAccess.mc().player.connection == null) {
//#endif
            return;
         }
//#if MC_1_21_11
         ClientPacketListener serverConnection = player.connection;
//#else
         ClientPacketListener serverConnection = ClientAccess.mc().player.connection;
//#endif
         ServerData connectedServer = serverConnection.getServerData();
         if (connectedServer == null) {
            return;
         }

         Component footerComponent = tabListPacket.footer();
         String footer = footerComponent.getString();
         Matcher latencyMatcher = LATENCY_PATTERN.matcher(footer);
         if (latencyMatcher.find()) {
            String latencyText = latencyMatcher.group();

            try {
               int textLength = latencyText.length();
               int suffixEnd = textLength - 5;
               latencyText = latencyText.substring(0, suffixEnd).trim();
               this.footerLatencyMillis = Integer.parseInt(latencyText);
            } catch (Throwable parseFailure) {
               // Non-numeric footer text keeps the previous latency value.
            }
         }
      }
   }

   public static void bindModules(ModuleRegistry registry) {
      fastLatency = (FastLatencyModule)registry.getModule(
         FastLatencyModule.class
      );
   }

   public enum PacketActivity {
      ANY,
      ENTITY;
   }
}

