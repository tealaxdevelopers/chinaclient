/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.utils.entity;

import dev.tealaxdev.china.client.settings.options.SocialRole;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface PlayerState {
   void cnclient$setRole(SocialRole role);

   boolean cnclient$isNextToWall();

   SocialRole cnclient$getRole();

   boolean cnclient$wasCrawling();

   default float getItemUseProgress(ItemStack stack, LivingEntity entity) {
      float elapsedMillis = (float)(System.currentTimeMillis() - cnclient$getLastEatingTime());
      return elapsedMillis / (stack.getUseDuration(entity) * 50.0F + 50.0F);
   }

   float cnclient$getHealthFactor();

   long cnclient$getLastEatingTime();

   int cnclient$getLastAttackedTicksServer();

   void cnclient$resetLastAttackedServer();
}
