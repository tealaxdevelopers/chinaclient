/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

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
   private BlockPos pos;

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
            if (blockUpdate.getPos().equals(this.pos)) {
               Minecraft minecraft = ClientAccess.cnclientMinecraft;
               Runnable resetTask = this::reset;
               minecraft.executeIfPossible(resetTask);
            }
         }
      }

      if (event.getPacket() instanceof ClientboundSectionBlocksUpdatePacket sectionUpdate) {
         BiConsumer<BlockPos, BlockState> resetOnAirUpdate = (updatedPos, updatedState) -> {
            if (updatedPos.equals(this.pos)) {
               if (updatedState.isAir()) {
                  Minecraft minecraft = ClientAccess.cnclientMinecraft;
                  Runnable resetTask = this::reset;
                  minecraft.executeIfPossible(resetTask);
               }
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

         Minecraft minecraft = ClientAccess.cnclientMinecraft;
         Runnable resetTask = this::reset;
         minecraft.execute(resetTask);
      }
   }

   public void startTracking(BlockPos blockPos) {
      if (!this.tracking) {
         this.tracking = true;
         this.pos = blockPos;

         this.rebreakTimer.reset();
      }
   }

}
