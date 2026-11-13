/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.managers.RotationManager;
import net.minecraft.core.BlockPos;

public enum ObstacleAlignmentDirection implements ClientAccess {
   XP,
   XN,
   ZP,
   ZN,
   XP_ZP,
   XN_ZP,
   XP_ZN,
   XN_ZN;

   public BlockPos positionAtOffset(Integer offset) {
      BlockPos origin = ClientAccess.cnclientMinecraft.player.blockPosition();
      int distance = offset == null ? 0 : offset;
      return switch (this) {
         case XP -> origin.offset(distance, 0, 0);
         case XN -> origin.offset(-distance, 0, 0);
         case ZP -> origin.offset(0, 0, distance);
         case ZN -> origin.offset(0, 0, -distance);
         case XP_ZP -> origin.offset(distance, 0, distance);
         case XN_ZP -> origin.offset(-distance, 0, distance);
         case XP_ZN -> origin.offset(distance, 0, -distance);
         case XN_ZN -> origin.offset(-distance, 0, -distance);
      };
   }

   public static ObstacleAlignmentDirection fromYaw(float yaw) {
      return switch (RotationManager.getYawSector(yaw)) {
         case 0 -> ZP;
         case 1 -> XN_ZP;
         case 2 -> XN;
         case 3 -> XN_ZN;
         case 4 -> ZN;
         case 5 -> XP_ZN;
         case 6 -> XP;
         case 7 -> XP_ZP;
         default -> null;
      };
   }
}
