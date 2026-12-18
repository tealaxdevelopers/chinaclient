//#if MC_26_2
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.tealaxdev.china.client.render.ChamsBufferSource;
import dev.tealaxdev.china.client.render.EntityChamsRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// 26.2 replaced the model feature renderer's buffer-source pipeline with
// SubmitNode-based feature renderers. The vertex consumer is now handed out by
// RenderTypeFeatureRenderer.Group; capturing it there keeps the chams fill and
// outline meshes fed while a chams model is being submitted.
@Mixin(targets = "net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer$Group")
public class ModelFeatureRendererMixin {
   @ModifyReturnValue(method = "getVertexBuilder", at = @At("RETURN"), require = 0)
   private VertexConsumer cnclient$captureChamsGeometry(VertexConsumer original, RenderType renderType) {
      if (EntityChamsRenderer.isRenderingEntity()) {
         return ChamsBufferSource.INSTANCE.getBuffer(renderType);
      }
      return original;
   }
}
//#else
package dev.tealaxdev.china.mixin;

//#if MC_1_21_8
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.events.ModelFeatureRendererRenderModelEvent;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class ModelFeatureRendererMixin {
   @Shadow
   private EntityModel model;

   private void postModelEvent(EventStage stage) {
      if (this.model instanceof EntityModel entityModel) {
         ClientAccess.eventBus.post(new ModelFeatureRendererRenderModelEvent(entityModel, stage));
      }
   }

   @Inject(method = "render", at = @At("HEAD"))
   private void postBeforeEntityModelRender(
      LivingEntityRenderState renderState, PoseStack poses, MultiBufferSource buffers, int packedLight,
      CallbackInfo callback
   ) {
      this.postModelEvent(EventStage.Pre);
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void postAfterEntityModelRender(
      LivingEntityRenderState renderState, PoseStack poses, MultiBufferSource buffers, int packedLight,
      CallbackInfo callback
   ) {
      this.postModelEvent(EventStage.Post);
   }
}
//#else
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.events.ModelFeatureRendererRenderModelEvent;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.SubmitNodeStorage.ModelSubmit;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelFeatureRenderer.class)
public class ModelFeatureRendererMixin {
   @Inject(method = "renderModel", at = @At("HEAD"))
   private void postBeforeEntityModelRender(
      ModelSubmit submission, RenderType renderType, VertexConsumer vertices, OutlineBufferSource outlineBuffers, BufferSource buffers, CallbackInfo callback
   ) {
      if (submission.model() instanceof EntityModel entityModel) {
         ModelFeatureRendererRenderModelEvent event = new ModelFeatureRendererRenderModelEvent(entityModel, EventStage.Pre);
         ClientAccess.eventBus
            .post(event);
      }
   }

   @Inject(method = "renderModel", at = @At("RETURN"))
   private void postAfterEntityModelRender(
      ModelSubmit submission, RenderType renderType, VertexConsumer vertices, OutlineBufferSource outlineBuffers, BufferSource buffers, CallbackInfo callback
   ) {
      if (submission.model() instanceof EntityModel entityModel) {
         ModelFeatureRendererRenderModelEvent event = new ModelFeatureRendererRenderModelEvent(entityModel, EventStage.Post);
         ClientAccess.eventBus
            .post(event);
      }
   }
}
//#endif
//#endif
