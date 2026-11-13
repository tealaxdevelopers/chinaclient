/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.access.MobEffectDurationAccess;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEffectInstance.class)
public class MobEffectInstanceMixin implements MobEffectDurationAccess {
   @Shadow
   private int duration;
   @Unique
   private int cnclient$initialDuration;

   @Inject(method = "<init>(Lnet/minecraft/core/Holder;IIZZZLnet/minecraft/world/effect/MobEffectInstance;)V", at = @At("TAIL"))
   private void cnclient$captureInitialDuration(
      Holder effect, int duration, int amplifier, boolean ambient, boolean visible, boolean showIcon, MobEffectInstance hiddenEffect, CallbackInfo ci
   ) {
      this.cnclient$initialDuration = duration;
   }

   @Inject(method = "setDetailsFrom", at = @At("TAIL"))
   private void cnclient$captureCopiedDuration(MobEffectInstance effect, CallbackInfo ci) {
      this.cnclient$initialDuration = effect.getDuration();
   }

   @Inject(method = "update", at = @At(value = "FIELD", target = "Lnet/minecraft/world/effect/MobEffectInstance;duration:I", opcode = 181, shift = Shift.AFTER))
   private void cnclient$captureUpdatedDuration(CallbackInfoReturnable<Boolean> ci) {
      this.cnclient$initialDuration = this.duration;
   }

   @Override
   public float cnclient$getDurationRatio() {
      return (float)this.duration / this.cnclient$initialDuration;
   }
}
