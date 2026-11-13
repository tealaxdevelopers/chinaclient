 

















package grim.mixins;

import grim.mixin.Mixin;
import grim.modules.visuals.Ambience;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

@Mixin(target = "net.minecraft.client.renderer.WeatherEffectRenderer")
public abstract class WeatherEffectRendererMixin {
    
    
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
                Ambience u62 = (Ambience)GrimBridge.H(Ambience.class);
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

}
