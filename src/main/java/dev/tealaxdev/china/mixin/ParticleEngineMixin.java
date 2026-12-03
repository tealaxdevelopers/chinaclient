package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.events.ParticleEngineAddEvent;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {

   @Shadow
   @Nullable
   protected abstract Particle makeParticle(ParticleOptions options, double x, double y, double z, double velocityX, double velocityY, double velocityZ);

   @Inject(method = "add", at = @At("HEAD"), cancellable = true)
   private void postParticleAddEvent(Particle particle, CallbackInfo callback) {
      ParticleEngineAddEvent event = new ParticleEngineAddEvent(particle);
      ClientAccess.eventBus
         .post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
   private void suppressSelectedParticle(
      ParticleOptions options, double x, double y, double z, double velocityX, double velocityY, double velocityZ, CallbackInfoReturnable<Particle> callback
   ) {
      if (cnclient$ParticleEngineMixin$getNoRenderModule().shouldHideParticle(
         options
      )) {
         callback.setReturnValue(this.makeParticle(options, x, y, z, velocityX, velocityY, velocityZ));
         callback.cancel();
      }
   }
//#if MC_1_21_8
   // MC 1.21.8: the breaking-block crack particles live in ParticleEngine.crack
   // (ClientLevel.addBreakingBlockEffect only exists from 1.21.11).
   @Inject(method = "crack", at = @At("HEAD"), cancellable = true)
   private void suppressBreakingBlockEffect(net.minecraft.core.BlockPos blockPos, net.minecraft.core.Direction face, CallbackInfo callback) {
      if (cnclient$ParticleEngineMixin$getNoRenderModule().shouldHideBlockBreakingParticles()) {
         callback.cancel();
      }
   }
//#endif
   @Unique
   private static NoRenderModule cnclient$ParticleEngineMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
}
