 

















package grim.mixins;

import a.Dr;
import grim.mixin.Mixin;
import java.util.ArrayList;
import java.util.Optional;
import java.util.function.Function;
import net.fabricmc.fabric.impl.client.particle.ParticleGroupRegistryImpl;
import net.minecraft.core.particles.ParticleLimit;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(target = "net.minecraft.client.particle.ParticleEngine")
public abstract class ParticleEngineMixin {
    
    
    
    private void onCreateParticleGroup(ParticleRenderType particleRenderType, CallbackInfoReturnable callbackInfoReturnable) {
        Function function = ParticleGroupRegistryImpl.INSTANCE.getFactory(particleRenderType);
        if (function != null) {
            callbackInfoReturnable.setReturnValue((Object)((ParticleGroup)function.apply(this)));
        }
    }

    
    
    private static void onClassInit(CallbackInfo callbackInfo) {
        RENDER_ORDER = new ArrayList<ParticleRenderType>(RENDER_ORDER);
    }

    
    
    public void add(Particle particle) {
        CancellableEvent event = new CancellableEvent(true);
        if (Dr.h()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        Optional optional = particle.getParticleLimit();
        if (optional.isPresent()) {
            if (this.hasSpaceInParticleLimit((ParticleLimit)optional.get())) {
                this.particlesToAdd.add(particle);
                this.updateCount((ParticleLimit)optional.get(), 1);
            }
        } else {
            this.particlesToAdd.add(particle);
        }
    }

    
    private ParticleGroup<?> createParticleGroup(ParticleRenderType particleRenderType) {
        if (particleRenderType == ParticleRenderType.ITEM_PICKUP) {
            return new ItemPickupParticleGroup(this);
        }
        if (particleRenderType == ParticleRenderType.ELDER_GUARDIANS) {
            return new ElderGuardianParticleGroup(this);
        }
        if (particleRenderType == ParticleRenderType.NO_RENDER) {
            return new NoRenderParticleGroup(this);
        }
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("createParticleGroup", true);
        this.onCreateParticleGroup(particleRenderType, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return (ParticleGroup)callbackInfoReturnable.getReturnValue();
        }
        return new QuadParticleGroup(this, particleRenderType);
    }

}
