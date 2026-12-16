package dev.tealaxdev.china.client.utils.combat;

import dev.tealaxdev.china.client.utils.entity.EntityUtils;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.PlayerTotemEvent;
import dev.tealaxdev.china.client.events.ConnectScreenConnectEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.bus.EventBus;

import com.mojang.authlib.GameProfile;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.world.entity.player.Player;

public final class TotemPopTracker implements ClientAccess {
   private final Map popCounts = new ConcurrentHashMap();
   private final Map disconnectTimes = new ConcurrentHashMap();

   public TotemPopTracker() {
      ClientAccess.eventBus.subscribe(this);
   }

   public int getPopCount(Player player) {
      GameProfile profile = player.getGameProfile();
      return this.getPopCount(profile.name());
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      Iterator players = ClientAccess.mc().level.players().iterator();

      while (players.hasNext()) {
         Player player = (Player)players.next();
         if (player != null) {
            if (!(EntityUtils.getHealthWithAbsorption(player) > 0.0F)) {
               // popCounts is keyed by the GameProfile name (see onPacketReceive);
               // the display name may carry server prefixes and would never match.
               String name = player.getGameProfile().name();
               if (this.popCounts.containsKey(name)) {
                  int count = (Integer)this.popCounts.get(name);
                  this.popCounts.remove(name);
                  EventBus eventBus = ClientAccess.eventBus;
                  PlayerTotemEvent deathEvent = new PlayerTotemEvent(player, count, PlayerTotemEvent.Kind.DEATH);
                  eventBus.post(deathEvent);
               }
            }
         }
      }

      Iterator disconnectIterator = this.disconnectTimes.entrySet().iterator();

      while (disconnectIterator.hasNext()) {
         Entry entry = (Entry)disconnectIterator.next();

         long expiresAt = (Long)entry.getValue();

         expiresAt += 120000L;
         if (expiresAt < System.currentTimeMillis()) {
            disconnectIterator.remove();
            this.popCounts.remove(entry.getKey());
         }
      }
   }

   @EventHandler
   private void onConnectScreenConnectEvent(ConnectScreenConnectEvent event) {
      // The connect event is posted before ServerStateManager receives the new
      // ServerData, so comparing against the previous server only preserved
      // stale pop counts when joining a different server. A new connection
      // always invalidates the previous session's counts.
      this.popCounts.clear();
   }

   public int getPopCount(String name) {
      return (Integer)this.popCounts.getOrDefault(name, Integer.valueOf(0));
   }

   /** Client-thread half of the pop packet handling; see onPacketReceive. */
   private void recordTotemPop(Player player) {
      String playerName = player.getGameProfile().name();
      Map counts = this.popCounts;
      BiFunction<String, Integer, Integer> incrementCount =
         (ignoredKey, previousCount) -> previousCount == null ? 1 : previousCount + 1;
      counts.compute(playerName, incrementCount);
      EventBus eventBus = ClientAccess.eventBus;
      PlayerTotemEvent popEvent = new PlayerTotemEvent(player, (Integer)this.popCounts.get(playerName), PlayerTotemEvent.Kind.TOTEM_POP);
      eventBus.post(popEvent);
   }

   @EventHandler
   private void onPacketReceive(
      PacketEvent.Receive event
   ) {
      if (!this.isWorldUnavailable()) {
         if (event.getPacket() instanceof ClientboundEntityEventPacket entityEventPacket) {
            byte eventId = entityEventPacket.getEventId();

            if (eventId == 35) {
               // This fires on the Netty thread (vanilla resolves the entity
               // there too). The consumers below build render-side ghost
               // entities and touch level state, so the pop itself is handled
               // on the client thread: capture the player now, post next tick.
               if (entityEventPacket.getEntity(ClientAccess.mc().level) instanceof Player player) {
                  ClientContext.taskScheduler.scheduleRunTickTask(() -> this.recordTotemPop(player));
               }
            }
         }

         if (event.getPacket() instanceof ClientboundPlayerInfoUpdatePacket playerInfoUpdatePacket) {
            Iterator joinedEntries = playerInfoUpdatePacket.newEntries().iterator();

            while (joinedEntries.hasNext()) {
               ClientboundPlayerInfoUpdatePacket.Entry joinedEntry = (ClientboundPlayerInfoUpdatePacket.Entry)joinedEntries.next();
               Map joinedDisconnectTimes = this.disconnectTimes;
               GameProfile joinedProfile = joinedEntry.profile();
               String joinedName = joinedProfile.name();
               joinedDisconnectTimes.remove(joinedName);
            }
         }

         if (event.getPacket() instanceof ClientboundPlayerInfoRemovePacket playerInfoRemovePacket) {
            Iterator removedProfiles = playerInfoRemovePacket.profileIds().iterator();

            while (removedProfiles.hasNext()) {
               UUID removedId = (UUID)removedProfiles.next();
               ClientPacketListener listener = ClientAccess.mc().player == null
                  ? null
                  : ClientAccess.mc().player.connection;
               if (listener == null) {
                  continue;
               }
               PlayerInfo playerInfo = listener.getPlayerInfo(removedId);
               if (playerInfo != null) {
                  Map removedDisconnectTimes = this.disconnectTimes;
                  GameProfile removedProfile = playerInfo.getProfile();
                  String removedName = removedProfile.name();
                  long disconnectedAt = System.currentTimeMillis();
                  removedDisconnectTimes.put(removedName, disconnectedAt);
               }
            }
         }
      }
   }
}
