package dev.tealaxdev.china.client.utils.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.LivingEntityRotationEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.RotationRequestEvent;
import dev.tealaxdev.china.client.events.FireworkRocketEntityTickEvent;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MinecraftRunTickEvent;
import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule;

public abstract class ElytraFlyModeHandler implements ClientAccess {
   protected final ElytraFlyModule module;

   protected ElytraFlyModeHandler(ElytraFlyModule module) {
      this.module = module;
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   /**
    * Drops per-connection state when the client leaves a server. The mode handlers
    * keep packet queues and counters that belong to the old connection; replaying
    * them after a reconnect would send stale packets to the new server.
    */
   public void onDisconnect() {
   }

   public void handleFireworkTick(FireworkRocketEntityTickEvent event) {
   }

   public void handlePrePlayerTick(LocalPlayerPreTickEvent event) {
   }

   public void handleOutgoingPacket(
      PacketEvent.Send event
   ) {
   }

   public void handlePlayerTick(LocalPlayerTickEvent event) {
   }

   public void handleMovement(LocalPlayerMoveEvent event) {
   }

   public void handleTravelRotation(LivingEntityRotationEvent event) {
   }

   public void handleClientTick(MinecraftRunTickEvent event) {
   }

   public void handleRotationManagerEvent(RotationRequestEvent event) {
   }

   public void handleIncomingPacket(
      PacketEvent.Receive event
   ) {
   }

   public void handleSendPosition(LocalPlayerSendPositionEvent event) {
   }
}
