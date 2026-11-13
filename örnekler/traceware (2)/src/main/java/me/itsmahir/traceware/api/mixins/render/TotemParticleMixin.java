package me.itsmahir.traceware.api.mixins.render;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.mixins.accessors.render.ParticleAccessor;
import me.itsmahir.traceware.client.modules.impl.visuals.particles.ParticlesModule;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.particle.TotemParticle;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;
import java.util.concurrent.ThreadLocalRandom;

@Mixin(TotemParticle.class)
public class TotemParticleMixin {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void onInit(ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteProvider spriteProvider, CallbackInfo info) {
        ParticlesModule module = TraceWare.MODULE_MANAGER.getModule(ParticlesModule.class);
        if (module == null || !module.isToggled() || !module.totemEnable.getValue()) return;
        if (!module.totemMode.getValue().equals("Vanilla")) return;

        Color color = ThreadLocalRandom.current().nextBoolean() ? module.totemColorA.getColor() : module.totemColorB.getColor();
        ((ParticleAccessor) this).invokeSetColor(color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f);
        ((ParticleAccessor) this).invokeSetAlpha(color.getAlpha() / 255f);
    }
}