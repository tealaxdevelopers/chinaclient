package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.settings.options.WarpRechargeChoice;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

public class WarpRechargeController implements ClientAccess {
   // Pongs are queued from the Netty thread (packet send) while the client
   // thread polls, drains and sizes the queue (WarpModule boost + HUD info);
   // a plain LinkedList corrupts under that access pattern.
   protected final Queue<ServerboundPongPacket> pendingPongs = new ConcurrentLinkedQueue<>();
   private final WarpModule warp;
   private boolean releasing;

   public WarpRechargeController(WarpModule warp) {
      ClientAccess.eventBus.subscribe(this);
      this.warp = warp;
   }

   /**
    * Sends one stored pong back to the server.
    *
    * <p>{@code connection.send()} re-enters the packet-send event handler.
    * Without the {@code releasing} marker the blanket cancel below would drop
    * every released pong while any charge remains, leaving only the final one
    * to reach the server.
    *
    * @return true when a pong was released, false when the queue was empty
    */
   public boolean releaseNextPong() {
      ServerboundPongPacket pong = this.pendingPongs.poll();
      if (pong == null) {
         return false;
      }
      this.releasing = true;
      try {
         ClientAccess.mc().player.connection.send(pong);
      } finally {
         this.releasing = false;
      }
      return true;
   }

   /**
    * Releases every stored pong back to the server. Runs through
    * {@link #releaseNextPong()} so the send handler does not cancel them while
    * the queue is still non-empty. Without a live connection the queue is
    * simply dropped: the pongs can no longer be delivered.
    */
   public void drainPendingPongs() {
      if (this.pendingPongs.isEmpty()) {
         return;
      }
      if (ClientAccess.mc().player == null || ClientAccess.mc().player.connection == null) {
         this.pendingPongs.clear();
         return;
      }
      try {
         while (this.releaseNextPong()) {
            // Drain until empty.
         }
      } catch (RuntimeException sendFailure) {
         // The connection is going away (disconnect/close) and the remaining
         // pongs can no longer be delivered; drop them instead of keeping a
         // queue that would be retried forever.
         this.pendingPongs.clear();
      }
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      if (this.warp.hasDisplacement() || this.warp.modeSetting.getValue() != WarpModule.ModeChoice.PLAIN) {
         return;
      }
      int maximumCharge = this.warp.chargeSetting.getValue();
      int increasedCharge = this.warp.plainCharge + this.warp.chargeSpeedSetting.getValue();
      this.warp.plainCharge = Math.min(maximumCharge, increasedCharge);
   }

   @EventHandler
   private void onConnectionSendPacketEvent(PacketEvent.Send event) {
      if (this.isWorldUnavailable() || this.releasing) {
         return;
      }

      if (this.warp.isToggled()
         && this.warp.modeSetting.getValue() == WarpModule.ModeChoice.ALTERNATIVE
         && event.getPacket() instanceof ServerboundPongPacket pong) {
         // PingBypass/FakeLag/PingSpoof may already have answered or queued this
         // pong and cancelled the event; the bus still dispatches to us. Queueing
         // it again would send the same pong twice when the charge drains.
         if (event.isCancelled()) {
            return;
         }
         if (!this.warp.hasMovementInputOrDisplacement()) {
            int pendingCount = this.pendingPongs.size();
            Integer chargeLimit = this.warp.chargeSetting.getValue();
            if (pendingCount < chargeLimit) {
               event.cancel();
               this.pendingPongs.add(pong);
            }
         }

         if (!this.pendingPongs.isEmpty()) {
            event.cancel();
         }
      }

      if (this.warp.modeSetting.getValue() != WarpModule.ModeChoice.PLAIN
         || !(event.getPacket() instanceof ServerboundMovePlayerPacket)) {
         return;
      }

      if (!this.warp.hasDisplacement() || this.warp.plainCharge == 0) {
         return;
      }
      if (!this.warp.isToggled() && this.warp.rechargeSetting.getValue() == WarpRechargeChoice.HOLD) {
         return;
      }

      int decreasedCharge = this.warp.plainCharge - 1;
      this.warp.plainCharge = Math.max(0, decreasedCharge);
   }
}
