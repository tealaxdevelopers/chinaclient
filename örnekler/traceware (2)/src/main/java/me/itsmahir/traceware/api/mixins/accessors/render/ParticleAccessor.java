package me.itsmahir.traceware.api.mixins.accessors.render;

import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Particle.class)
public interface ParticleAccessor {

    @Invoker("setColor")
    void invokeSetColor(float red, float green, float blue);

    @Invoker("setAlpha")
    void invokeSetAlpha(float alpha);
}