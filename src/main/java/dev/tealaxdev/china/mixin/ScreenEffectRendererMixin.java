package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {

   @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
   private static void suppressFireOverlay(
//#if MC_1_21_8
      PoseStack poses, MultiBufferSource buffers, CallbackInfo callback
//#else
      PoseStack poses, MultiBufferSource buffers, TextureAtlasSprite sprite, CallbackInfo callback
//#endif
   ) {
      if (cnclient$ScreenEffectRendererMixin$getNoRenderModule().isToggled()
         && cnclient$ScreenEffectRendererMixin$getNoRenderModule().fireSetting.getValue()) {
         callback.cancel();
      }
   }

   @Inject(method = "renderWater", at = @At("HEAD"), cancellable = true)
   private static void suppressWaterOverlay(
      Minecraft client, PoseStack poses, MultiBufferSource buffers, CallbackInfo callback
   ) {
      if (cnclient$ScreenEffectRendererMixin$getNoRenderModule().isToggled()
         && cnclient$ScreenEffectRendererMixin$getNoRenderModule().blindnessSetting.getValue()) {
         callback.cancel();
      }
   }

   @Inject(method = "renderTex", at = @At("HEAD"), cancellable = true)
   private static void suppressTextureOverlay(
      TextureAtlasSprite sprite, PoseStack poses, MultiBufferSource buffers, CallbackInfo callback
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
