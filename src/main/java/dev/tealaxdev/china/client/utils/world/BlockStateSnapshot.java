/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.utils.world;

import dev.tealaxdev.china.client.ClientAccess;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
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
      ClientLevel level = ClientAccess.cnclientMinecraft.level;
      return level.getBlockState(position);
   }
}
