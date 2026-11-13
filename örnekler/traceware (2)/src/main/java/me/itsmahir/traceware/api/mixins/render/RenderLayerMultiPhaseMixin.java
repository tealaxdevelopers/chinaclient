package me.itsmahir.traceware.api.mixins.render;

import me.itsmahir.traceware.api.utils.mixins.IMultiPhase;
import net.minecraft.client.render.RenderLayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(RenderLayer.MultiPhase.class)
public class RenderLayerMultiPhaseMixin implements IMultiPhase {

    @Shadow
    @Final
    private RenderLayer.MultiPhaseParameters phases;

    @Override
    public RenderLayer.MultiPhaseParameters zen$getParameters() {
        return this.phases;
    }
}