package dev.tealaxdev.china.mixin;

import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
//#if MC_1_21_8
import org.spongepowered.asm.mixin.gen.Accessor;
//#endif

@Mixin(Particle.class)
public interface ParticleAccessor {
//#if MC_1_21_8
   @Accessor("alpha")
   float cnclient$getAlpha();

   @Accessor("alpha")
   void cnclient$setAlpha(float alpha);
//#endif
}
