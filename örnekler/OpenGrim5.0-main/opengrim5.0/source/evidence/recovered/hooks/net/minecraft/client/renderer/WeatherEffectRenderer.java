 
















package net.minecraft.client.renderer;

import a._P;
import a.u6;
import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public class WeatherEffectRenderer
implements AutoCloseable {
    private static final Identifier RAIN_LOCATION = Identifier.withDefaultNamespace((String)"textures/environment/rain.png");
    private static final Identifier SNOW_LOCATION = Identifier.withDefaultNamespace((String)"textures/environment/snow.png");
    private static final int RAIN_TABLE_SIZE = 32;
    private static final int HALF_RAIN_TABLE_SIZE = 16;
    private static final int INDICES_PER_COLUMN = 6;
    private final float[] columnSizeX = new float[1024];
    private final float[] columnSizeZ = new float[1024];
    private GpuBuffer vertexBuffer;

    public WeatherEffectRenderer() {
        for (int i = 0; i < 32; ++i) {
            for (int j = 0; j < 32; ++j) {
                float f = j - 16;
                float f2 = i - 16;
                float f3 = Mth.length((float)f, (float)f2);
                this.columnSizeX[i * 32 + j] = -f2 / f3;
                this.columnSizeZ[i * 32 + j] = f / f3;
            }
        }
    }

    @Override
    public void close() {
        if (this.vertexBuffer != null) {
            this.vertexBuffer.close();
            this.vertexBuffer = null;
        }
    }

    public void render(Vec3 vec3, WeatherRenderState weatherRenderState) {
        IndexType indexType;
        GpuBuffer gpuBuffer;
        GpuBuffer gpuBuffer2;
        Object object;
        int n = weatherRenderState.rainColumns.size() + weatherRenderState.snowColumns.size();
        if (n == 0) {
            return;
        }
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        AbstractTexture abstractTexture = textureManager.getTexture(RAIN_LOCATION);
        AbstractTexture abstractTexture2 = textureManager.getTexture(SNOW_LOCATION);
        RenderTarget renderTarget = OutputTarget.WEATHER_TARGET.getRenderTarget();
        GpuTextureView gpuTextureView = renderTarget.getColorTextureView();
        GpuTextureView gpuTextureView2 = renderTarget.getDepthTextureView();
        RenderPipeline renderPipeline = Minecraft.getInstance().gameRenderer.gameRenderState().useShaderTransparency() ? RenderPipelines.WEATHER_DEPTH_WRITE : RenderPipelines.WEATHER_NO_DEPTH_WRITE;
        try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized((int)(n * DefaultVertexFormat.PARTICLE.getVertexSize() * 4));){
            object = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, DefaultVertexFormat.PARTICLE);
            this.renderInstances((VertexConsumer)object, weatherRenderState.rainColumns, vec3, 1.0f, weatherRenderState.radius, weatherRenderState.intensity);
            this.renderInstances((VertexConsumer)object, weatherRenderState.snowColumns, vec3, 0.8f, weatherRenderState.radius, weatherRenderState.intensity);
            try (MeshData meshData = object.buildOrThrow();){
                gpuBuffer2 = this.uploadVertexBuffer(meshData.vertexBuffer());
                RenderSystem.AutoStorageIndexBuffer autoStorageIndexBuffer = RenderSystem.getSequentialBuffer((PrimitiveTopology)meshData.drawState().primitiveTopology());
                gpuBuffer = autoStorageIndexBuffer.getBuffer(meshData.drawState().indexCount());
                indexType = autoStorageIndexBuffer.type();
            }
        }
        byteBufferBuilder = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy());
        object = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Weather Effect", gpuTextureView, Optional.empty(), gpuTextureView2, OptionalDouble.empty());
        try {
            ((RenderPass)object).setPipeline(renderPipeline);
            RenderSystem.bindDefaultUniforms((RenderPass)object);
            ((RenderPass)object).setUniform("DynamicTransforms", (GpuBufferSlice)byteBufferBuilder);
            ((RenderPass)object).bindTexture("Sampler2", Minecraft.getInstance().gameRenderer.lightmap(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            ((RenderPass)object).setIndexBuffer(gpuBuffer, indexType);
            ((RenderPass)object).setVertexBuffer(0, gpuBuffer2.slice());
            this.renderWeather((RenderPass)object, abstractTexture, 0, weatherRenderState.rainColumns.size());
            this.renderWeather((RenderPass)object, abstractTexture2, weatherRenderState.rainColumns.size(), weatherRenderState.snowColumns.size());
        }
        finally {
            if (object != null) {
                ((RenderPass)object).close();
            }
        }
    }

    public void extractRenderState(ClientLevel clientLevel, float f, Vec3 vec3, WeatherRenderState weatherRenderState) {
        weatherRenderState.intensity = clientLevel.getRainLevel(f);
        if (weatherRenderState.intensity <= 0.0f) {
            return;
        }
        weatherRenderState.radius = (Integer)Minecraft.getInstance().options.weatherRadius().get();
        int n = Mth.floor((double)vec3.x);
        int n2 = Mth.floor((double)vec3.y);
        int n3 = Mth.floor((double)vec3.z);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        RandomSource randomSource = RandomSource.createThreadLocalInstance();
        for (int i = n3 - weatherRenderState.radius; i <= n3 + weatherRenderState.radius; ++i) {
            for (int j = n - weatherRenderState.radius; j <= n + weatherRenderState.radius; ++j) {
                Biome.Precipitation precipitation;
                int n4 = clientLevel.getHeight(Heightmap.Types.MOTION_BLOCKING, j, i);
                int n5 = Math.max(n2 - weatherRenderState.radius, n4);
                int n6 = Math.max(n2 + weatherRenderState.radius, n4);
                if (n6 - n5 == 0) continue;
                Biome.Precipitation precipitation2 = clientLevel.getPrecipitationAt((BlockPos)mutableBlockPos.set(j, n2, i));
                u6 u62 = (u6)_P.H(u6.class);
                Biome.Precipitation precipitation3 = precipitation = u62 != null && u62.L() && u62.w().F() && u62.L().L(3) ? Biome.Precipitation.SNOW : precipitation2;
                if (precipitation == Biome.Precipitation.NONE) continue;
                int n7 = j * j * 3121 + j * 45238971 ^ i * i * 418711 + i * 13761;
                randomSource.setSeed((long)n7);
                int n8 = Math.max(n2, n4);
                int n9 = LightCoordsUtil.getLightCoords((BlockAndLightGetter)clientLevel, (BlockPos)mutableBlockPos.set(j, n8, i));
                if (precipitation == Biome.Precipitation.RAIN) {
                    weatherRenderState.rainColumns.add(this.createRainColumnInstance(randomSource, clientLevel.getGameTime(), j, n5, n6, i, n9, f));
                    continue;
                }
                if (precipitation != Biome.Precipitation.SNOW) continue;
                weatherRenderState.snowColumns.add(this.createSnowColumnInstance(randomSource, clientLevel.getGameTime(), j, n5, n6, i, n9, f));
            }
        }
    }

    private ColumnInstance createRainColumnInstance(RandomSource randomSource, long l, int n, int n2, int n3, int n4, int n5, float f) {
        int n6 = (int)(l & 0x1FFFFL);
        int n7 = n * n * 3121 + n * 45238971 + n4 * n4 * 418711 + n4 * 13761 & 0xFF;
        float f2 = 3.0f + randomSource.nextFloat();
        float f3 = -((float)(n6 + n7) + f) / 32.0f * f2;
        float f4 = f3 % 32.0f;
        return new ColumnInstance(n, n4, n2, n3, 0.0f, f4, n5);
    }

    private GpuBuffer uploadVertexBuffer(ByteBuffer byteBuffer) {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        if (this.vertexBuffer == null || this.vertexBuffer.size() < (long)byteBuffer.remaining()) {
            if (this.vertexBuffer != null) {
                this.vertexBuffer.close();
            }
            this.vertexBuffer = gpuDevice.createBuffer(() -> "Weather Vertex Buffer", 40, (long)byteBuffer.remaining());
        }
        gpuDevice.createCommandEncoder().writeToBuffer(this.vertexBuffer.slice(), byteBuffer);
        return this.vertexBuffer;
    }

    private void renderWeather(RenderPass renderPass, AbstractTexture abstractTexture, int n, int n2) {
        renderPass.bindTexture("Sampler0", abstractTexture.getTextureView(), abstractTexture.getSampler());
        renderPass.drawIndexed(n2 * 6, 1, n * 6, 0, 0);
    }

    private ColumnInstance createSnowColumnInstance(RandomSource randomSource, long l, int n, int n2, int n3, int n4, int n5, float f) {
        int n6 = (int)(l & 0x1FFFFL);
        float f2 = (float)n6 + f;
        float f3 = (float)(randomSource.nextDouble() + (double)(f2 * 0.01f * (float)randomSource.nextGaussian()));
        float f4 = (float)(randomSource.nextDouble() + (double)(f2 * (float)randomSource.nextGaussian() * 0.001f));
        float f5 = -((float)(l & 0x1FFL) + f) / 512.0f;
        int n7 = LightCoordsUtil.pack((LightCoordsUtil.block(n5) * 3 + 15) / 4, (LightCoordsUtil.sky(n5) * 3 + 15) / 4);
        return new ColumnInstance(n, n4, n2, n3, f3, f5 + f4, n7);
    }

    private void renderInstances(VertexConsumer vertexConsumer, List<ColumnInstance> list, Vec3 vec3, float f, int n, float f2) {
        if (list.isEmpty()) {
            return;
        }
        float f3 = n * n;
        for (ColumnInstance columnInstance : list) {
            float f4 = (float)((double)columnInstance.x + 0.5 - vec3.x);
            float f5 = (float)((double)columnInstance.z + 0.5 - vec3.z);
            float f6 = (float)Mth.lengthSquared((double)f4, (double)f5);
            float f7 = Mth.lerp((float)Math.min(f6 / f3, 1.0f), (float)f, (float)0.5f) * f2;
            int n2 = ARGB.white((float)f7);
            int n3 = (columnInstance.z - Mth.floor((double)vec3.z) + 16) * 32 + columnInstance.x - Mth.floor((double)vec3.x) + 16;
            float f8 = this.columnSizeX[n3] / 2.0f;
            float f9 = this.columnSizeZ[n3] / 2.0f;
            float f10 = f4 - f8;
            float f11 = f4 + f8;
            float f12 = (float)((double)columnInstance.topY - vec3.y);
            float f13 = (float)((double)columnInstance.bottomY - vec3.y);
            float f14 = f5 - f9;
            float f15 = f5 + f9;
            float f16 = columnInstance.uOffset + 0.0f;
            float f17 = columnInstance.uOffset + 1.0f;
            float f18 = (float)columnInstance.bottomY * 0.25f + columnInstance.vOffset;
            float f19 = (float)columnInstance.topY * 0.25f + columnInstance.vOffset;
            vertexConsumer.addVertex(f10, f12, f14).setUv(f16, f18).setColor(n2).setLight(columnInstance.lightCoords);
            vertexConsumer.addVertex(f11, f12, f15).setUv(f17, f18).setColor(n2).setLight(columnInstance.lightCoords);
            vertexConsumer.addVertex(f11, f13, f15).setUv(f17, f19).setColor(n2).setLight(columnInstance.lightCoords);
            vertexConsumer.addVertex(f10, f13, f14).setUv(f16, f19).setColor(n2).setLight(columnInstance.lightCoords);
        }
    }
}
