package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.render.ParticleInitialAlpha;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
//#if MC_1_21_8
//#else
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
//#endif
import org.spongepowered.asm.mixin.Mixin;
//#if MC_1_21_8
//#else
import org.spongepowered.asm.mixin.Shadow;
//#endif
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//#if MC_1_21_8
// MC 1.21.8: setAlpha and the alpha field are declared on Particle, not on
// SingleQuadParticle, so the mixin must target Particle itself.
@Mixin(net.minecraft.client.particle.Particle.class)
//#else
@Mixin(SingleQuadParticle.class)
//#endif
public class SingleQuadParticleMixin implements ParticleInitialAlpha {
//#if MC_1_21_8
//#else
   @Shadow
   protected float alpha;
//#endif
   @Unique
   private float initialAlpha;

//#if MC_1_21_8
   @Inject(method = "<init>(Lnet/minecraft/client/multiplayer/ClientLevel;DDD)V", at = @At("TAIL"))
   private void captureInitialAlphaFromPosition(
      ClientLevel level, double x, double y, double z, CallbackInfo callback
   ) {
      this.initialAlpha = ((ParticleAccessor)this).cnclient$getAlpha();
   }

   @Inject(method = "<init>(Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDD)V", at = @At("TAIL"))
   private void captureInitialAlphaFromVelocity(
      ClientLevel level, double x, double y, double z, double velocityX, double velocityY, double velocityZ, CallbackInfo callback
   ) {
      this.initialAlpha = ((ParticleAccessor)this).cnclient$getAlpha();
   }
//#else
   @Inject(method = "<init>(Lnet/minecraft/client/multiplayer/ClientLevel;DDDLnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V", at = @At("TAIL"))
   private void captureInitialAlphaFromPosition(
      ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite, CallbackInfo callback
   ) {
      this.initialAlpha = this.alpha;
   }

   @Inject(method = "<init>(Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDDLnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V", at = @At("TAIL"))
   private void captureInitialAlphaFromVelocity(
      ClientLevel level, double x, double y, double z, double velocityX, double velocityY, double velocityZ, TextureAtlasSprite sprite, CallbackInfo callback
   ) {
      this.initialAlpha = this.alpha;
   }
//#endif

   @ModifyVariable(method = "setAlpha", at = @At("HEAD"), ordinal = 0, argsOnly = true)
   private float scaleByInitialAlpha(float requestedAlpha) {
      return requestedAlpha * this.initialAlpha;
   }

   @Override
   public void cnclient$setInitialAlpha(float newAlpha) {
      this.initialAlpha = newAlpha;
//#if MC_1_21_8
      ((ParticleAccessor)this).cnclient$setAlpha(newAlpha);
//#else
      this.alpha = newAlpha;
//#endif
   }

   @Override
   public float cnclient$getInitialAlpha() {
      return this.initialAlpha;
   }
}
