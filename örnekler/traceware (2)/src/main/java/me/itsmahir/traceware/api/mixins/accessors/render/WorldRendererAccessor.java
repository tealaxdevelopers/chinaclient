package me.itsmahir.traceware.api.mixins.accessors.render;

import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(WorldRenderer.class)
public interface WorldRendererAccessor {

    @Accessor("frustum")
    Frustum getFrustum();

    @Accessor("framebufferSet")
    DefaultFramebufferSet getFramebufferSet();
}