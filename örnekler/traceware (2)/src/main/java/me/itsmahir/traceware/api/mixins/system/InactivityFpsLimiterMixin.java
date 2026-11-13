package me.itsmahir.traceware.api.mixins.system;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.client.modules.impl.client.optimizations.OptimizationsModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.InactivityFpsLimiter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InactivityFpsLimiter.class)
public class InactivityFpsLimiterMixin {

    @Shadow @Final private MinecraftClient client;

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void getFramerateLimit(CallbackInfoReturnable<Integer> info) {
        OptimizationsModule optimizations = TraceWare.MODULE_MANAGER.getModule(OptimizationsModule.class);
        if (optimizations.isToggled() && optimizations.getUnfocusedFPSComponent().isEnabled() && !client.isWindowFocused()) {
            info.setReturnValue(optimizations.getUnfocusedFPSComponent().limit.getValue().intValue());
        }
    }
}