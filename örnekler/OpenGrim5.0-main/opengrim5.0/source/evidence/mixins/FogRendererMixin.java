 

















package grim.mixins;

import a.Dr;
import a.Ex;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import grim.mixin.Mixin;
import grim.modules.visuals.Ambience;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(target = "net.minecraft.client.renderer.fog.FogRenderer")
public abstract class FogRendererMixin {
    
    
    
    private void onStoreFogParameters(Camera camera, int n, DeltaTracker deltaTracker, float f, ClientLevel clientLevel, CallbackInfoReturnable callbackInfoReturnable, FogData fogData) {
        this.parameters = new FogParameters(fogData.color.x, fogData.color.y, fogData.color.z, fogData.color.w, fogData.environmentalStart, fogData.environmentalEnd, fogData.renderDistanceStart, fogData.renderDistanceEnd);
    }

    
    
    public GpuBufferSlice getBuffer(FogMode fogMode) {
        Ex ex;
        CancellableEvent event = new CancellableEvent(true);
        if (Dr.Y()) {
            ex = new Ex();
            FOG_ENVIRONMENTS.addFirst((FogEnvironment)ex);
            FOG_ENVIRONMENTS.add((FogEnvironment)ex);
        }
        if ((ex = (Ambience)GrimBridge.H(Ambience.class)) != null && ex.L() && ex.b()) {
            event.setReturnValue((Object)this.emptyBuffer.slice(0L, (long)FOG_UBO_SIZE));
        }
        if (event.isCancelled()) {
            return (GpuBufferSlice)event.getReturnValue();
        }
        if (!fogEnabled) {
            return this.emptyBuffer.slice(0L, (long)FOG_UBO_SIZE);
        }
        return switch (fogMode.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> this.emptyBuffer.slice(0L, (long)FOG_UBO_SIZE);
            case 1 -> this.regularBuffer.currentBuffer().slice(0L, (long)FOG_UBO_SIZE);
        };
    }

    
    public FogData setupFog(Camera camera, int n, DeltaTracker deltaTracker, float f, ClientLevel clientLevel) {
        float f2 = deltaTracker.getGameTimeDeltaPartialTick(false);
        float f3 = n * 16;
        FogType fogType = this.getFogType(camera);
        Entity entity = camera.entity();
        FogData fogData = new FogData();
        this.computeFogColor(camera, f2, clientLevel, n, f, fogData.color);
        for (FogEnvironment fogEnvironment : FOG_ENVIRONMENTS) {
            if (!fogEnvironment.isApplicable(fogType, entity)) continue;
            fogEnvironment.setupFog(fogData, camera, clientLevel, f3, deltaTracker);
            break;
        }
        float f4 = Mth.clamp((float)(f3 / 10.0f), (float)4.0f, (float)64.0f);
        fogData.renderDistanceStart = f3 - f4;
        fogData.renderDistanceEnd = f3;
        this.onStoreFogParameters(camera, n, deltaTracker, f, clientLevel, null, fogData);
        return fogData;
    }

}
