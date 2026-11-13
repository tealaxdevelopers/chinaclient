package me.itsmahir.traceware.api.mixins.world;

import me.itsmahir.traceware.TraceWare;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class WorldMixin {

    @Inject(method = "getBlockState", at = @At("HEAD"), cancellable = true)
    private void getBlockState(BlockPos pos, CallbackInfoReturnable<BlockState> cir) {
        if (TraceWare.VIRTUAL_BLOCK_MANAGER == null) return;
        
        BlockState virtualState = TraceWare.VIRTUAL_BLOCK_MANAGER.getVirtualBlockState(pos);
        if (virtualState != null) {
            cir.setReturnValue(virtualState);
        }
    }
}
