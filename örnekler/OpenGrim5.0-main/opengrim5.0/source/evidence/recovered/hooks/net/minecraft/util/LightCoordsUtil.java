 
















package net.minecraft.util;

import a.Li;
import a._P;
import a.uK;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.block.state.BlockState;

public class LightCoordsUtil {
    public static final int FULL_BRIGHT = 0xF000F0;
    public static final int FULL_SKY = 0xF00000;
    private static final int MAX_SMOOTH_LIGHT_LEVEL = 240;

    public static int block(int n) {
        return n >> 4 & 0xF;
    }

    public static int max(int n, int n2) {
        int n3 = LightCoordsUtil.block(n);
        int n4 = LightCoordsUtil.block(n2);
        int n5 = LightCoordsUtil.sky(n);
        int n6 = LightCoordsUtil.sky(n2);
        return LightCoordsUtil.pack(Math.max(n3, n4), Math.max(n5, n6));
    }

    public static int pack(int n, int n2) {
        return n << 4 | n2 << 20;
    }

    public static int sky(int n) {
        return n >> 20 & 0xF;
    }

    public static int getLightCoords(BlockAndLightGetter blockAndLightGetter, BlockPos blockPos) {
        return LightCoordsUtil.getLightCoords(BrightnessGetter.DEFAULT, blockAndLightGetter, blockAndLightGetter.getBlockState(blockPos), blockPos);
    }

    public static int getLightCoords(BrightnessGetter brightnessGetter, BlockAndLightGetter blockAndLightGetter, BlockState blockState, BlockPos blockPos) {
        int n;
        if (blockState.emissiveRendering()) {
            int n2 = 0xF000F0;
            uK uK2 = (uK)_P.H(uK.class);
            return uK2 == null || !uK2.L() || !(blockAndLightGetter instanceof BlockAndTintGetter) ? n2 : Li.u(uK2, blockPos, n2);
        }
        int n3 = brightnessGetter.packedBrightness(blockAndLightGetter, blockPos);
        int n4 = LightCoordsUtil.block(n3);
        if (n4 < (n = blockState.getLightEmission())) {
            int n5 = LightCoordsUtil.withBlock(n3, n);
            uK uK3 = (uK)_P.H(uK.class);
            return uK3 == null || !uK3.L() || !(blockAndLightGetter instanceof BlockAndTintGetter) ? n5 : Li.u(uK3, blockPos, n5);
        }
        int n6 = n3;
        uK uK4 = (uK)_P.H(uK.class);
        return uK4 == null || !uK4.L() || !(blockAndLightGetter instanceof BlockAndTintGetter) ? n6 : Li.u(uK4, blockPos, n6);
    }

    public static int lightCoordsWithEmission(int n, int n2) {
        if (n2 == 0) {
            return n;
        }
        int n3 = Math.max(LightCoordsUtil.sky(n), n2);
        int n4 = Math.max(LightCoordsUtil.block(n), n2);
        return LightCoordsUtil.pack(n4, n3);
    }

    public static int withBlock(int n, int n2) {
        return n & 0xFF0000 | n2 << 4;
    }

    public static int smoothSky(int n) {
        return n >> 16 & 0xFF;
    }

    public static int smoothPack(int n, int n2) {
        return n & 0xFF | (n2 & 0xFF) << 16;
    }

    public static int smoothBlock(int n) {
        return n & 0xFF;
    }

    public static int smoothBlend(int n, int n2, int n3, int n4) {
        if (LightCoordsUtil.sky(n4) > 2 || LightCoordsUtil.block(n4) > 2) {
            if (n == 0) {
                n = n4;
            } else if (LightCoordsUtil.sky(n) == 0) {
                n |= n4 & 0xFF0000;
            }
            if (n2 == 0) {
                n2 = n4;
            } else if (LightCoordsUtil.sky(n2) == 0) {
                n2 |= n4 & 0xFF0000;
            }
            if (n3 == 0) {
                n3 = n4;
            } else if (LightCoordsUtil.sky(n3) == 0) {
                n3 |= n4 & 0xFF0000;
            }
        }
        return n + n2 + n3 + n4 >> 2 & 0xFF00FF;
    }

    public static int smoothWeightedBlend(int n, int n2, int n3, int n4, float f, float f2, float f3, float f4) {
        int n5 = (int)((float)LightCoordsUtil.smoothSky(n) * f + (float)LightCoordsUtil.smoothSky(n2) * f2 + (float)LightCoordsUtil.smoothSky(n3) * f3 + (float)LightCoordsUtil.smoothSky(n4) * f4);
        int n6 = (int)((float)LightCoordsUtil.smoothBlock(n) * f + (float)LightCoordsUtil.smoothBlock(n2) * f2 + (float)LightCoordsUtil.smoothBlock(n3) * f3 + (float)LightCoordsUtil.smoothBlock(n4) * f4);
        return LightCoordsUtil.smoothPack(n6, n5);
    }

    public static int addSmoothBlockEmission(int n, float f) {
        f = Mth.clamp((float)f, (float)0.0f, (float)1.0f);
        int n2 = (int)(Mth.clamp((float)f, (float)0.0f, (float)1.0f) * 240.0f);
        int n3 = Math.min(LightCoordsUtil.smoothBlock(n) + n2, 240);
        return LightCoordsUtil.smoothPack(n3, LightCoordsUtil.smoothSky(n));
    }
}
