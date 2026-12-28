package dev.tealaxdev.china.mixin;

import com.mojang.blaze3d.opengl.GlCommandEncoder;
import com.mojang.blaze3d.opengl.GlRenderPass;
import com.mojang.blaze3d.opengl.GlRenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat.IndexType;
import dev.tealaxdev.china.client.managers.RenderStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GlCommandEncoder.class)
public class GlCommandEncoderMixin {

//#if MC_26_2
   // 26.2 calls LWJGL draw functions directly, so there is no GlStateManager
   // draw call to anchor to; nothing before the draw changes the applied state.
   @Inject(method = "drawFromBuffers", at = @At("HEAD"))
   private void applyRenderStateBeforeDraw(CallbackInfo callback) {
      RenderStateManager.applyRegistered(true);
   }

//#else
   @Inject(method = "drawFromBuffers", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/opengl/GlStateManager;_drawElements(IIIJ)V"))
   private void applyRenderStateBeforeIndexedDraw(
//#if MC_1_21_5
      GlRenderPass renderPass, int ignoredDrawInt1, int ignoredDrawInt2, IndexType indexType, GlRenderPipeline pipeline, CallbackInfo callback
//#else
      GlRenderPass renderPass, int ignoredDrawInt1, int ignoredDrawInt2, int ignoredDrawInt3, IndexType indexType, GlRenderPipeline pipeline, int ignoredDrawInt4, CallbackInfo callback
//#endif
   ) {
      RenderStateManager.applyRegistered(true);
   }

   @Inject(method = "drawFromBuffers", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/opengl/GlStateManager;_drawArrays(III)V"))
   private void applyRenderStateBeforeArrayDraw(
//#if MC_1_21_5
      GlRenderPass renderPass, int ignoredDrawInt1, int ignoredDrawInt2, IndexType indexType, GlRenderPipeline pipeline, CallbackInfo callback
//#else
      GlRenderPass renderPass, int ignoredDrawInt1, int ignoredDrawInt2, int ignoredDrawInt3, IndexType indexType, GlRenderPipeline pipeline, int ignoredDrawInt4, CallbackInfo callback
//#endif
   ) {
      RenderStateManager.applyRegistered(true);
   }

//#endif
   @Inject(method = "drawFromBuffers", at = @At("TAIL"))
   private void restoreRenderStateAfterDraw(CallbackInfo callback) {
      RenderStateManager.applyRegistered(false);
   }
}
