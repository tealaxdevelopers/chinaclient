package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.particle.FireworkParticles.SparkParticle;
import net.minecraft.client.particle.FireworkParticles.Starter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Starter.class)
public class FireworkParticlesStarterMixin {
   @Inject(
      method = "createParticle",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/particle/FireworkParticles$SparkParticle;setTrail(Z)V"
      ),
      cancellable = true
   )
   private void cancelUnavailableFireworkParticle(
      double x,
      double y,
      double z,
      double velocityX,
      double velocityY,
      double velocityZ,
      IntList colors,
      IntList fadeColors,
      boolean trail,
      boolean twinkle,
      CallbackInfo callback,
      @Local(ordinal = 0) SparkParticle spark
   ) {
      // ParticleEngine#createParticle can return null when the FIREWORK provider is
      // unavailable; vanilla would then NPE on the first SparkParticle call. Guard at
      // that point instead of pre-creating a particle at HEAD, which duplicated every
      // spark and left the probe without trail/twinkle/color/fade configuration.
      if (spark == null) {
         callback.cancel();
      }
   }
}
