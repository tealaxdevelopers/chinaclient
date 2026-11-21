/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
   @Accessor("useItemRemaining")
   void setItemUseTimeLeft(int useItemRemaining);

   @Accessor("swimAmount")
   void cnclient$setLeaningPitch(float swimAmount);

   @Accessor("swimAmount")
   float cnclient$getLeaningPitch();

   @Accessor("swimAmountO")
   float cnclient$getLastLeaningPitch();

   @Accessor("swimAmountO")
   void cnclient$setLastLeaningPitch(float swimAmountO);

   @Accessor("fallFlyTicks")
   void cnclient$setGlidingTicks(int fallFlyTicks);

   @Invoker("getCurrentSwingDuration")
   int getSwingDuration();

   @Invoker("updateFallFlyingMovement")
   Vec3 cnclient$updateFallFlyingMovement(Vec3 movement);

   @Accessor("DATA_EFFECT_PARTICLES")
   static EntityDataAccessor cnclient$potion_swirls() {
      return null;
   }
}
