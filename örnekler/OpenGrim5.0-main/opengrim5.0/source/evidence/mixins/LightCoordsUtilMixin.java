 

















package grim.mixins;

import grim.mixin.Mixin;
import grim.modules.player.FullBright;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(target = "net.minecraft.util.LightCoordsUtil")
public abstract class LightCoordsUtilMixin {
    
    
    public static int getLightCoords(BrightnessGetter brightnessGetter, BlockAndLightGetter blockAndLightGetter, BlockState blockState, BlockPos blockPos) {
        int n;
        if (blockState.emissiveRendering()) {
            int n2 = 0xF000F0;
            FullBright uK2 = (FullBright)GrimBridge.H(FullBright.class);
            return uK2 == null || !uK2.L() || !(blockAndLightGetter instanceof BlockAndTintGetter) ? n2 : HookBridge.u(uK2, blockPos, n2);
        }
        int n3 = brightnessGetter.packedBrightness(blockAndLightGetter, blockPos);
        int n4 = LightCoordsUtil.block(n3);
        if (n4 < (n = blockState.getLightEmission())) {
            int n5 = LightCoordsUtil.withBlock(n3, n);
            FullBright uK3 = (FullBright)GrimBridge.H(FullBright.class);
            return uK3 == null || !uK3.L() || !(blockAndLightGetter instanceof BlockAndTintGetter) ? n5 : HookBridge.u(uK3, blockPos, n5);
        }
        int n6 = n3;
        FullBright uK4 = (FullBright)GrimBridge.H(FullBright.class);
        return uK4 == null || !uK4.L() || !(blockAndLightGetter instanceof BlockAndTintGetter) ? n6 : HookBridge.u(uK4, blockPos, n6);
    }

}
