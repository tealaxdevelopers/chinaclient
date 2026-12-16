package dev.tealaxdev.china.client.utils.world;

import dev.tealaxdev.china.client.ClientAccess;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public record BlockStateSnapshot(
   BlockState state,
   BlockPos position,
   long capturedAtMillis
) implements ClientAccess {

   public boolean hasExpired() {
      return System.currentTimeMillis() - this.capturedAtMillis >= 500L;
   }

   public static BlockState captureState(BlockPos position) {
      ClientLevel level = ClientAccess.mc().level;
      // Disconnect race: callers may still hold a position while the level is
      // torn down. Report air (same fallback as WorldUtils.getBlock) instead
      // of throwing an NPE.
      return level == null ? Blocks.AIR.defaultBlockState() : level.getBlockState(position);
   }
}
