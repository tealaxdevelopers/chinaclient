/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.events;

import net.minecraft.world.phys.Vec3;

public final class ClientPacketListenerHandleMoveVehicleEvent extends CancellableEvent {
   private Vec3 position;

   public ClientPacketListenerHandleMoveVehicleEvent(Vec3 position) {
      this.position = position;
   }

   public Vec3 getPosition() {
      return this.position;
   }
}
