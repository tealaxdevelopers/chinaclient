/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;

public interface EntityRenderStateAccess {
   Entity cnclient$getEntity();

   void cnclient$setEntity(Entity entity);

   static Entity getEntity(EntityRenderState renderState) {
      EntityRenderStateAccess access = (EntityRenderStateAccess)renderState;
      return access.cnclient$getEntity();
   }

   static void setEntity(EntityRenderState renderState, Entity entity) {
      EntityRenderStateAccess access = (EntityRenderStateAccess)renderState;
      access.cnclient$setEntity(entity);
   }
}
