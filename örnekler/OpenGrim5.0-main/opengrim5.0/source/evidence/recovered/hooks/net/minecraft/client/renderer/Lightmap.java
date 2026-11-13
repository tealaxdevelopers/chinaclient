 
















package net.minecraft.client.renderer;

import a.UZ;
import a._P;
import a.uK;
import b.b;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.ByteBuffer;
import java.util.Optional;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.dimension.DimensionType;
import org.joml.Vector4fc;

public class Lightmap
implements AutoCloseable {
    public static final int TEXTURE_SIZE = 16;
    private static final Vector4fc CLEAR_COLOR = ARGB.vector4fFromARGB32((int)-1);
    private static final int LIGHTMAP_UBO_SIZE = new Std140SizeCalculator().putFloat().putFloat().putFloat().putFloat().putFloat().putFloat().putVec3().putVec3().putVec3().putVec3().get();
    private final GpuTexture texture;
    private final GpuTextureView textureView;
    private final MappableRingBuffer ubo;

    public Lightmap() {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        this.texture = gpuDevice.createTexture("Lightmap", 13, GpuFormat.RGBA8_UNORM, 16, 16, 1, 1);
        this.textureView = gpuDevice.createTextureView(this.texture);
        gpuDevice.createCommandEncoder().clearColorTexture(this.texture, CLEAR_COLOR);
        this.ubo = new MappableRingBuffer(() -> "Lightmap UBO", 130, LIGHTMAP_UBO_SIZE);
    }

    @Override
    public void close() {
        this.texture.close();
        this.textureView.close();
        this.ubo.close();
    }

    public void render(LightmapRenderState lightmapRenderState) {
        b b2 = new b(false);
        UZ uZ = (UZ)_P.H(UZ.class);
        uK uK2 = (uK)_P.H(uK.class);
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

    public static float getBrightness(DimensionType dimensionType, int n) {
        float f = (float)n / 15.0f;
        float f2 = f / (4.0f - 3.0f * f);
        return Mth.lerp((float)dimensionType.ambientLight(), (float)f2, (float)1.0f);
    }

    public GpuTextureView getTextureView() {
        return this.textureView;
    }
}
