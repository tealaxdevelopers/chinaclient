package me.itsmahir.traceware.api.mixins.render;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.client.modules.impl.visuals.NoRenderModule;
import me.itsmahir.traceware.client.modules.impl.visuals.particles.ParticlesModule;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {

    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("HEAD"), cancellable = true)
    private void addParticle(ParticleEffect parameters, double x, double y, double z, double velocityX, double velocityY, double velocityZ, CallbackInfoReturnable<Particle> info) {
        NoRenderModule noRender = TraceWare.MODULE_MANAGER.getModule(NoRenderModule.class);
        if (noRender.isToggled()) {
            ParticleType particleType = parameters.getType();
            if (noRender.particles.getWhitelistIds().contains(Registries.PARTICLE_TYPE.getId(particleType).toString())) {
                info.cancel();
                return;
            }
        }

        ParticlesModule particles = TraceWare.MODULE_MANAGER.getModule(ParticlesModule.class);
        if (particles != null && particles.isToggled() && particles.totemEnable.getValue()
                && particles.totemMode.getValue().equals("Custom")
                && parameters.getType() == ParticleTypes.TOTEM_OF_UNDYING) {
            info.cancel();
        }
    }
}