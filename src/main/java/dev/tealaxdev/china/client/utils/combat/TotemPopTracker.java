package dev.tealaxdev.china.client.utils.combat;

import dev.tealaxdev.china.client.utils.entity.EntityUtils;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.PlayerTotemEvent;
import dev.tealaxdev.china.client.events.ConnectScreenConnectEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;

import com.mojang.authlib.GameProfile;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.world.entity.player.Player;

public final class TotemPopTracker implements ClientAccess {
   private static final long DISCONNECT_RETENTION_MILLIS = 120000L;
   private final Map<String, Integer> popCounts = new ConcurrentHashMap<>();
   private final Map<String, Long> disconnectTimes = new ConcurrentHashMap<>();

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
      for (Player player : ClientAccess.mc().level.players()) {
         if (player != null && !(EntityUtils.getHealthWithAbsorption(player) > 0.0F)) {
            // popCounts is keyed by the GameProfile name (see onPacketReceive);
            // the display name may carry server prefixes and would never match.
            Integer count = this.popCounts.remove(player.getGameProfile().name());
            if (count != null) {
               ClientAccess.eventBus.post(new PlayerTotemEvent(player, count, PlayerTotemEvent.Kind.DEATH));
            }
         }
      }

      long now = System.currentTimeMillis();
      this.disconnectTimes.entrySet().removeIf(entry -> {
         if (entry.getValue() + DISCONNECT_RETENTION_MILLIS >= now) {
            return false;
         }
         this.popCounts.remove(entry.getKey());
         return true;
      });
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
      return this.popCounts.getOrDefault(name, 0);
   }

   @EventHandler
   private void onPacketReceive(
      PacketEvent.Receive event
   ) {
      if (this.isWorldUnavailable()) {
         return;
      }
      if (event.getPacket() instanceof ClientboundEntityEventPacket entityEventPacket) {
         if (entityEventPacket.getEventId() == 35
            && entityEventPacket.getEntity(ClientAccess.mc().level) instanceof Player player) {
            String playerName = player.getGameProfile().getName();
            int count = this.popCounts.merge(playerName, 1, Integer::sum);
            ClientAccess.eventBus.post(new PlayerTotemEvent(player, count, PlayerTotemEvent.Kind.TOTEM_POP));
         }
      }

      if (event.getPacket() instanceof ClientboundPlayerInfoUpdatePacket playerInfoUpdatePacket) {
         for (ClientboundPlayerInfoUpdatePacket.Entry joinedEntry : playerInfoUpdatePacket.newEntries()) {
            this.disconnectTimes.remove(joinedEntry.profile().getName());
         }
      }

      if (event.getPacket() instanceof ClientboundPlayerInfoRemovePacket playerInfoRemovePacket) {
         ClientPacketListener listener = ClientAccess.mc().player == null
            ? null
            : ClientAccess.mc().player.connection;
         if (listener == null) {
            return;
         }
         long disconnectedAt = System.currentTimeMillis();
         for (UUID removedId : playerInfoRemovePacket.profileIds()) {
            PlayerInfo playerInfo = listener.getPlayerInfo(removedId);
            if (playerInfo != null) {
               this.disconnectTimes.put(playerInfo.getProfile().name(), disconnectedAt);
            }
         }
      }
   }
}
