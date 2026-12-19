package dev.tealaxdev.china.mixin;

//#if MC_1_21_8
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.events.RenderTypeDrawEvent;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.RenderType$CompositeRenderType", priority = 1500)
public class RenderTypeMixin {
   @Unique
   private boolean isGlintBatch() {
      RenderType self = (RenderType)(Object)this;
      String name = self.toString().toLowerCase(java.util.Locale.ROOT);
      return name.contains("glint");
   }

   @Inject(method = "draw", at = @At("HEAD"))
   private void postGlintDrawPreEvent(CallbackInfo callback) {
      if (this.isGlintBatch()) ClientAccess.eventBus.post(new RenderTypeDrawEvent(EventStage.Pre));
   }

   @Inject(method = "draw", at = @At("TAIL"))
   private void postGlintDrawPostEvent(CallbackInfo callback) {
      if (this.isGlintBatch()) ClientAccess.eventBus.post(new RenderTypeDrawEvent(EventStage.Post));
   }
}
//#else

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.textures.GpuTextureView;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.events.RenderTypeDrawEvent;
import dev.tealaxdev.china.client.render.ClientRenderPipelines;
//#if MC_26_2
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
//#endif
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//#if MC_26_2
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#endif
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RenderType.class, priority = 1500)
public class RenderTypeMixin {
   @Unique
   private GpuTextureView glintTextureOverride;
   @Unique
   private boolean glintPipeline;

   @Inject(method = "<init>", at = @At("TAIL"))
   private void captureGlintPipeline(
      String name, RenderSetup setup, CallbackInfo callback
   ) {
      this.glintPipeline = ClientRenderPipelines.isGlint(setup.pipeline);
   }

//#if MC_26_2
   // 26.2 replaced RenderType.draw() with prepare(), which resolves the textures
   // via RenderSetup.prepareTextures(...) and writes the transform uniforms.
   // prepare() returns PreparedRenderType, so the callback carries a return value.
   @Inject(method = "prepare", at = @At("HEAD"))
   private void captureGlintTextureOverride(CallbackInfoReturnable<PreparedRenderType> callback) {
//#else
   @Inject(method = "draw", at = @At("HEAD"))
   private void captureGlintTextureOverride(CallbackInfo callback) {
//#endif
      if (this.glintPipeline) {
         RenderTypeDrawEvent event = new RenderTypeDrawEvent(EventStage.Pre);
         ClientAccess.eventBus
            .post(event);
         this.glintTextureOverride = event.getOverride();
      }
   }

//#if MC_26_2
   @ModifyExpressionValue(
      method = "prepare",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderSetup;prepareTextures(Lnet/minecraft/client/renderer/texture/TextureManager;Lcom/mojang/blaze3d/systems/SamplerCache;Lcom/mojang/blaze3d/textures/GpuTextureView;Lcom/mojang/blaze3d/textures/GpuTextureView;)Ljava/util/List;")
   )
   private List<PreparedRenderType.Texture> overrideGlintTexture(List<PreparedRenderType.Texture> originalTextures) {
      if (!this.glintPipeline || this.glintTextureOverride == null) {
         return originalTextures;
      }
      List<PreparedRenderType.Texture> replaced = new ArrayList<>(originalTextures.size());
      for (PreparedRenderType.Texture texture : originalTextures) {
         // Sampler1/Sampler2 are the overlay and lightmap, never the glint input.
         replaced.add(
            "Sampler1".equals(texture.name()) || "Sampler2".equals(texture.name())
               ? texture
               : new PreparedRenderType.Texture(texture.name(), this.glintTextureOverride, texture.sampler())
         );
      }
      return replaced;
   }
//#else
   @ModifyExpressionValue(
      method = "draw",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderSetup$TextureAndSampler;textureView()Lcom/mojang/blaze3d/textures/GpuTextureView;")
   )
   private GpuTextureView overrideGlintTexture(GpuTextureView originalTexture) {
      return this.glintPipeline
            && this.glintTextureOverride != null
         ? this.glintTextureOverride
         : originalTexture;
   }
//#endif

//#if MC_26_2
   @Inject(method = "prepare", at = @At("TAIL"))
   private void postGlintDrawPostEvent(CallbackInfoReturnable<PreparedRenderType> callback) {
//#else
   @Inject(method = "draw", at = @At("TAIL"))
   private void postGlintDrawPostEvent(CallbackInfo callback) {
//#endif
      if (this.glintPipeline) {
         ClientAccess.eventBus
            .post(new RenderTypeDrawEvent(EventStage.Post));
      }
   }

}
//#endif
