package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
//#if MC_26_2
import net.minecraft.client.renderer.SubmitNodeCollector;
//#endif
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {

//#if MC_26_2
   // 26.2 renamed the overlay draws to a submit-based API.
   @Inject(method = "submitFire", at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
//#endif
   private static void suppressFireOverlay(
//#if MC_26_2
      PoseStack poses, SubmitNodeCollector collector, TextureAtlasSprite sprite, CallbackInfo callback
//#else
//#if MC_1_21_8
      PoseStack poses, MultiBufferSource buffers, CallbackInfo callback
//#else
      PoseStack poses, MultiBufferSource buffers, TextureAtlasSprite sprite, CallbackInfo callback
//#endif
//#endif
   ) {
      if (cnclient$ScreenEffectRendererMixin$getNoRenderModule().isToggled()
         && cnclient$ScreenEffectRendererMixin$getNoRenderModule().fireSetting.getValue()) {
         callback.cancel();
      }
   }

//#if MC_26_2
   @Inject(method = "submitWater", at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "renderWater", at = @At("HEAD"), cancellable = true)
//#endif
   private static void suppressWaterOverlay(
//#if MC_26_2
      Minecraft client, PoseStack poses, SubmitNodeCollector collector, CallbackInfo callback
//#else
      Minecraft client, PoseStack poses, MultiBufferSource buffers, CallbackInfo callback
//#endif
   ) {
      if (cnclient$ScreenEffectRendererMixin$getNoRenderModule().isToggled()
         && cnclient$ScreenEffectRendererMixin$getNoRenderModule().blindnessSetting.getValue()) {
         callback.cancel();
      }
   }

//#if MC_26_2
   @Inject(method = "submitBlockSprite", at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "renderTex", at = @At("HEAD"), cancellable = true)
//#endif
   private static void suppressTextureOverlay(
//#if MC_26_2
      TextureAtlasSprite sprite, PoseStack poses, SubmitNodeCollector collector, int color, CallbackInfo callback
//#else
      TextureAtlasSprite sprite, PoseStack poses, MultiBufferSource buffers, CallbackInfo callback
//#endif
   ) {
      if (cnclient$ScreenEffectRendererMixin$getNoRenderModule().isToggled()
            && cnclient$ScreenEffectRendererMixin$getNoRenderModule().blindnessSetting.getValue()
         || cnclient$ScreenEffectRendererMixin$getFreecamModule().isToggled()) {
         callback.cancel();
      }
   }
   @Unique
   private static NoRenderModule cnclient$ScreenEffectRendererMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
   @Unique
   private static FreecamModule cnclient$ScreenEffectRendererMixin$getFreecamModule() {
      return ClientContext.getModule(FreecamModule.class);
   }
}
