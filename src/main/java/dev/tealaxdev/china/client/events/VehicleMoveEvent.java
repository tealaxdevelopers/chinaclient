/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.events;

import dev.tealaxdev.china.client.ClientAccess;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class VehicleMoveEvent extends LocalPlayerMoveEvent {

   public VehicleMoveEvent(Vec3 velocity) {
      super(velocity, null);
   }

   public static boolean isLocalPlayerVehicle(Object candidate) {
      return ClientAccess.cnclientMinecraft.player == null
         ? false
         : candidate instanceof Entity
            && ClientAccess.cnclientMinecraft.player.getVehicle()
               == candidate;
   }
}
