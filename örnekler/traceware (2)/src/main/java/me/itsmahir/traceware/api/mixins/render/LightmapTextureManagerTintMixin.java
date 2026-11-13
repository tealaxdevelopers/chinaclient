package me.itsmahir.traceware.api.mixins.render;

import me.itsmahir.traceware.client.modules.impl.visuals.tint.TintLightmapHandler;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerTintMixin {

    @Shadow @Final private SimpleFramebuffer lightmapFramebuffer;

    @Inject(method = "update", at = @At("TAIL"))
    private void update$tint(float delta, CallbackInfo ci) {
        TintLightmapHandler.update(lightmapFramebuffer.getColorAttachment());
    }
}