package me.itsmahir.traceware.api.mixins.block;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.client.modules.impl.movement.NoSlowModule;
import me.itsmahir.traceware.api.utils.IMinecraft;
import net.minecraft.block.BlockState;
import net.minecraft.block.CobwebBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CobwebBlock.class)
public class CobwebBlockMixin implements IMinecraft {

    @Inject(method = "onEntityCollision", at = @At("HEAD"), cancellable = true)
    private void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity, CallbackInfo info) {
        if (TraceWare.MODULE_MANAGER.getModule(NoSlowModule.class).isToggled()) {
            if (TraceWare.MODULE_MANAGER.getModule(NoSlowModule.class).webSneak.getValue() && !mc.player.isSneaking()) return;

            if (TraceWare.MODULE_MANAGER.getModule(NoSlowModule.class).webMode.getValue().equalsIgnoreCase("Ignore")) {
                entity.onLanding();
                info.cancel();
            }

            if (TraceWare.MODULE_MANAGER.getModule(NoSlowModule.class).webMode.getValue().equalsIgnoreCase("Strong")) {
                entity.slowMovement(state, new Vec3d(TraceWare.MODULE_MANAGER.getModule(NoSlowModule.class).webHorizontal.getValue().doubleValue(), TraceWare.MODULE_MANAGER.getModule(NoSlowModule.class).webVertical.getValue().doubleValue(), TraceWare.MODULE_MANAGER.getModule(NoSlowModule.class).webHorizontal.getValue().doubleValue()));
                info.cancel();
            }
        }
    }
}