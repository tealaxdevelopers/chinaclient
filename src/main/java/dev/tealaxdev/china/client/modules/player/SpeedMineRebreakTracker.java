package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.managers.ServerStateManager;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.world.WorldUtils;

import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class SpeedMineRebreakTracker implements ClientAccess {
   private static final long MINIMUM_REBREAK_DELAY_MILLIS = 750L;
   private final SpeedMineModule speedMineModule;
   private final ElapsedTimer rebreakTimer = new ElapsedTimer();
   private boolean tracking;
   // Written on the client thread, read from the Netty thread in
   // handleBlockUpdates(); volatile publishes the tracked position.
   private volatile BlockPos pos;

   public void validateTarget() {
      if (this.tracking && this.pos != null) {
         BlockPos trackedPos = this.pos;
         boolean validTarget = false;
         if (WorldUtils.canMineBlock(trackedPos)) {
            BlockPos currentPos = this.pos;
            validTarget = !WorldUtils.isAir(currentPos);
         }
         if (!validTarget) {
            this.reset();
         }

         if (this.pos != null) {
            BlockPos positionToCompare = this.pos;
            SpeedMineModule module = this.speedMineModule;

            if (!positionToCompare.equals(module.getMiningPos())) {
               this.reset();
            }
         }
      }
   }

   public boolean hasRebreakDelayElapsed() {
      if (!this.tracking || this.pos == null) {
         return false;
      }

      ServerStateManager serverState = ClientContext.serverStateManager;
      // One-way rebreak window: roughly 1.5x the measured RTT, never below the
      // 750 ms floor. The old code multiplied by 15, i.e. 15x the ping.
      long latencyDelayMillis = (long)Math.ceil(serverState.getLatencyMillis() * 1.5D);
      long delayMillis = Math.max(latencyDelayMillis, MINIMUM_REBREAK_DELAY_MILLIS);

      float tickRateScale = serverState.getTickRateScale();
      if (tickRateScale > 0.0F) {
         delayMillis = (long)(delayMillis / tickRateScale);
      }

      // InstantDelay is configured in seconds; the old code added it as if it
      // were milliseconds (1 s became 1 ms).
      float instantDelaySeconds = this.speedMineModule.instantDelaySetting.getValue();
      delayMillis += (long)(instantDelaySeconds * 1000.0F);
      return this.rebreakTimer.hasElapsed(delayMillis);
   }

   public SpeedMineRebreakTracker(SpeedMineModule module) {
      this.speedMineModule = module;
   }

   public void reset() {
      this.tracking = false;
      this.pos = null;
   }

   public void handleBlockUpdates(
      PacketEvent.Receive event) {
      if (event.getPacket() instanceof ClientboundBlockUpdatePacket blockUpdate) {
         if (blockUpdate.getBlockState().isAir()) {
            BlockPos updatedPosition = blockUpdate.getPos();
            if (updatedPosition.equals(this.pos)) {
               this.scheduleReset(updatedPosition);
            }
         }
      }

      if (event.getPacket() instanceof ClientboundSectionBlocksUpdatePacket sectionUpdate) {
         BiConsumer<BlockPos, BlockState> resetOnAirUpdate = (updatedPos, updatedState) -> {
            if (updatedState.isAir() && updatedPos.equals(this.pos)) {
               this.scheduleReset(updatedPos);
            }
         };
         sectionUpdate.runUpdates(resetOnAirUpdate);
      }

      if (event.getPacket() instanceof ClientboundAddEntityPacket entitySpawn) {
         BlockPos spawnCheckPosition = this.pos;
         if (spawnCheckPosition == null) {
            return;
         }

         AABB trackedBounds = new AABB(spawnCheckPosition);
         Vec3 spawnPosition = new Vec3(entitySpawn.getX(), entitySpawn.getY(), entitySpawn.getZ());
         if (!trackedBounds.contains(spawnPosition)) {
            return;
         }

         this.scheduleReset(spawnCheckPosition);
      }
   }

   /**
    * Queues a reset on the client thread, but only when the tracked position is
    * still the one the packet matched: a new target may start tracking between
    * the Netty-thread packet check and the client-thread task, and an
    * unconditional reset would then drop the new target's tracking.
    *
    * @param matchedPosition Position the packet matched on the Netty thread
    */
   private void scheduleReset(BlockPos matchedPosition) {
      // runUpdates() reuses ONE MutableBlockPos for every entry of a section
      // update while this task runs later on the client thread: without a
      // snapshot the comparison below would see whatever position the mutable
      // holds by then, not the one the packet actually matched.
      BlockPos snapshot = matchedPosition.immutable();
      Minecraft minecraft = ClientAccess.mc();
      Runnable resetTask = () -> {
         if (snapshot.equals(this.pos)) {
            this.reset();
         }
      };
      minecraft.executeIfPossible(resetTask);
   }

   public void startTracking(BlockPos blockPos) {
      if (!this.tracking) {
         this.tracking = true;
         this.pos = blockPos;

         this.rebreakTimer.reset();
      }
   }

}
