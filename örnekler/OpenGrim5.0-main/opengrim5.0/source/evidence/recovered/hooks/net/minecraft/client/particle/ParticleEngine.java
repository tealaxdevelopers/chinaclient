 
















package net.minecraft.client.particle;

import a.Dr;
import b.b;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.function.Function;
import net.fabricmc.fabric.impl.client.particle.ParticleGroupRegistryImpl;
import net.fabricmc.fabric.mixin.client.particle.ParticleEngineAccessor;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.ParticlesRenderState;
import net.minecraft.core.particles.ParticleLimit;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class ParticleEngine
implements ParticleEngineAccessor {
    private static List<ParticleRenderType> RENDER_ORDER = List.of(ParticleRenderType.SINGLE_QUADS, ParticleRenderType.ITEM_PICKUP, ParticleRenderType.ELDER_GUARDIANS);
    protected ClientLevel level;
    private final Map<ParticleRenderType, ParticleGroup<?>> particles = Maps.newIdentityHashMap();
    private final Queue<TrackingEmitter> trackingEmitters = Queues.newArrayDeque();
    private final Queue<Particle> particlesToAdd = Queues.newArrayDeque();
    private final Object2IntOpenHashMap<ParticleLimit> trackedParticleCounts = new Object2IntOpenHashMap();
    public final ParticleResources resourceManager;
    private final RandomSource random = RandomSource.create();

    public ParticleEngine(ClientLevel clientLevel, ParticleResources particleResources) {
        this.level = clientLevel;
        this.resourceManager = particleResources;
    }

    static {
        ParticleEngine.handler$zmd000$fabric-particles-v1$classInit(null);
    }

    public void extract(ParticlesRenderState particlesRenderState, Frustum frustum, Camera camera, float f) {
        for (ParticleRenderType particleRenderType : RENDER_ORDER) {
            ParticleGroup<?> particleGroup = this.particles.get(particleRenderType);
            if (particleGroup == null || particleGroup.isEmpty()) continue;
            particlesRenderState.add(particleGroup.extractRenderState(frustum, camera, f));
        }
    }

    public void add(Particle particle) {
        b b2 = new b(true);
        if (Dr.h()) {
            b2.c(true);
        }
        if (b2.a()) {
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

    public void tick() {
        ArrayList arrayList;
        this.particles.forEach((particleRenderType, particleGroup) -> {
            Profiler.get().push(particleRenderType.name());
            particleGroup.tickParticles();
            Profiler.get().pop();
        });
        if (!this.trackingEmitters.isEmpty()) {
            arrayList = Lists.newArrayList();
            for (TrackingEmitter trackingEmitter : this.trackingEmitters) {
                trackingEmitter.tick();
                if (trackingEmitter.isAlive()) continue;
                arrayList.add(trackingEmitter);
            }
            this.trackingEmitters.removeAll(arrayList);
        }
        if (!this.particlesToAdd.isEmpty()) {
            while ((arrayList = this.particlesToAdd.poll()) != null) {
                if (this.particles.computeIfAbsent(arrayList.getGroup(), this::createParticleGroup).add((Particle)arrayList)) continue;
                arrayList.getParticleLimit().ifPresent(particleLimit -> this.updateCount((ParticleLimit)particleLimit, -1));
            }
        }
    }

    public void setLevel(ClientLevel clientLevel) {
        this.level = clientLevel;
        this.clearParticles();
        this.trackingEmitters.clear();
    }

    public RandomSource getRandom() {
        return this.random;
    }

    private <T extends ParticleOptions> Particle makeParticle(T t, double d, double d2, double d3, double d4, double d5, double d6) {
        ParticleProvider particleProvider = (ParticleProvider)this.resourceManager.getProviders().get(BuiltInRegistries.PARTICLE_TYPE.getId((Object)t.getType()));
        if (particleProvider == null) {
            return null;
        }
        return particleProvider.createParticle(t, this.level, d, d2, d3, d4, d5, d6, this.random);
    }

    public void clearParticles() {
        this.particles.clear();
        this.particlesToAdd.clear();
        this.trackingEmitters.clear();
        this.trackedParticleCounts.clear();
    }

    protected void updateCount(ParticleLimit particleLimit, int n) {
        this.trackedParticleCounts.addTo((Object)particleLimit, n);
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
        this.handler$zmd000$fabric-particles-v1$createParticleGroup(particleRenderType, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return (ParticleGroup)callbackInfoReturnable.getReturnValue();
        }
        return new QuadParticleGroup(this, particleRenderType);
    }

    private boolean hasSpaceInParticleLimit(ParticleLimit particleLimit) {
        return this.trackedParticleCounts.getInt((Object)particleLimit) < particleLimit.limit();
    }

    public Particle createParticle(ParticleOptions particleOptions, double d, double d2, double d3, double d4, double d5, double d6) {
        Particle particle = this.makeParticle(particleOptions, d, d2, d3, d4, d5, d6);
        if (particle != null) {
            this.add(particle);
            return particle;
        }
        return null;
    }

    public void createTrackingEmitter(Entity entity, ParticleOptions particleOptions, int n) {
        this.trackingEmitters.add(new TrackingEmitter(this.level, entity, particleOptions, n));
    }

    public void createTrackingEmitter(Entity entity, ParticleOptions particleOptions) {
        this.trackingEmitters.add(new TrackingEmitter(this.level, entity, particleOptions));
    }

    
    private void handler$zmd000$fabric-particles-v1$createParticleGroup(ParticleRenderType particleRenderType, CallbackInfoReturnable callbackInfoReturnable) {
        Function function = ParticleGroupRegistryImpl.INSTANCE.getFactory(particleRenderType);
        if (function != null) {
            callbackInfoReturnable.setReturnValue((Object)((ParticleGroup)function.apply(this)));
        }
    }

    
    private static void handler$zmd000$fabric-particles-v1$classInit(CallbackInfo callbackInfo) {
        RENDER_ORDER = new ArrayList<ParticleRenderType>(RENDER_ORDER);
    }

    public String countParticles() {
        StringBuilder stringBuilder = new StringBuilder();
        int n = 0;
        for (Map.Entry<ParticleRenderType, ParticleGroup<?>> entry : this.particles.entrySet()) {
            stringBuilder.append(entry.getKey().shorthand()).append(" ");
            int n2 = entry.getValue().size();
            stringBuilder.append(n2).append(" ");
            n += n2;
        }
        stringBuilder.append("T ");
        stringBuilder.append(n);
        return stringBuilder.toString();
    }

    public static  List getParticleRenderTypes$fabric-particles-v1_$md$b63664$0() {
        return ParticleEngine.RENDER_ORDER;
    }
}
