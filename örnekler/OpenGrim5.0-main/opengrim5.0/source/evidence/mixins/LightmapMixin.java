 

















package grim.mixins;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import grim.mixin.Mixin;
import grim.modules.player.FullBright;
import grim.modules.visuals.XRay;
import java.nio.ByteBuffer;
import java.util.Optional;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;

@Mixin(target = "net.minecraft.client.renderer.Lightmap")
public abstract class LightmapMixin {
    
    
    public void render(LightmapRenderState lightmapRenderState) {
        CancellableEvent event = new CancellableEvent(false);
        XRay uZ = (XRay)GrimBridge.H(XRay.class);
        FullBright uK2 = (FullBright)GrimBridge.H(FullBright.class);
        if (uZ != null && uZ.L() || uK2 != null && uK2.L() && uK2.I()) {
            lightmapRenderState.brightness = 100.0f;
        }
        if (!lightmapRenderState.needsUpdate) {
            return;
        }
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("lightmap");
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        try (Object object = this.ubo.currentBuffer().map(false, true);){
            Std140Builder.intoBuffer((ByteBuffer)object.data()).putFloat(lightmapRenderState.skyFactor).putFloat(lightmapRenderState.blockFactor).putFloat(lightmapRenderState.nightVisionEffectIntensity).putFloat(lightmapRenderState.darknessEffectScale).putFloat(lightmapRenderState.bossOverlayWorldDarkening).putFloat(lightmapRenderState.brightness).putVec3(lightmapRenderState.blockLightTint).putVec3(lightmapRenderState.skyLightColor).putVec3(lightmapRenderState.ambientColor).putVec3(lightmapRenderState.nightVisionColor);
        }
        object = commandEncoder.createRenderPass(() -> "Update light", this.textureView, Optional.empty());
        try {
            ((RenderPass)object).setPipeline(RenderPipelines.LIGHTMAP);
            RenderSystem.bindDefaultUniforms((RenderPass)object);
            ((RenderPass)object).setUniform("LightmapInfo", this.ubo.currentBuffer());
            ((RenderPass)object).draw(3, 1, 0, 0);
        }
        finally {
            if (object != null) {
                ((RenderPass)object).close();
            }
        }
        this.ubo.rotate();
        profilerFiller.pop();
    }

}
