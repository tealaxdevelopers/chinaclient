package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBuffer.MappedView;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.SkyboxModule;
import java.awt.Color;
import java.nio.ByteBuffer;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
   @Unique
   private SkyboxModule.FogDistances capturedFogDistances;

   @Inject(method = "updateBuffer(Lnet/minecraft/client/renderer/fog/FogData;)V", at = @At("HEAD"))
   private void captureFogDistances(
      FogData fogData, CallbackInfo callback
   ) {
      // MC 26.1.2: el UBO de fog se serializa desde FogData (updateBuffer de
      // alto nivel delega en el write de 9 args). Capturar las distancias al
      // HEAD equivale al hook viejo sobre el write directo.
      this.capturedFogDistances = new SkyboxModule.FogDistances(
         fogData.environmentalStart, fogData.environmentalEnd, fogData.renderDistanceStart, fogData.renderDistanceEnd, fogData.skyEnd, fogData.cloudEnd
      );
   }

   /**
    * MC 26.1.2: setupFog ya no escribe el UBO ni invoca RenderSystem;
    * construye y rellena un FogData (que serializa updateBuffer(FogData)).
    * El override de NoRender/Skybox se aplica al TAIL con las distancias ya
    * calculadas y el color en FogData.color.
    */
   @Inject(method = "setupFog", at = @At("TAIL"))
   private void applyNoRenderFogSettings(
      Camera camera, int renderDistance, DeltaTracker deltaTracker, float ignoredSetupFloat, ClientLevel level, CallbackInfoReturnable<FogData> callback, @Local FogData fogData
   ) {
      if (cnclient$FogRendererMixin$getNoRenderModule().isToggled()
         && cnclient$FogRendererMixin$getNoRenderModule().fogSetting.getValue()) {
         cnclient$FogRendererMixin$getNoRenderModule().applyFogSettings(
            fogData, renderDistance
         );
      }

      if (cnclient$FogRendererMixin$getSkyboxModule().isToggled()
         && cnclient$FogRendererMixin$getSkyboxModule().isCurrentDimensionEnabled()) {
         Color configuredColor = cnclient$FogRendererMixin$getSkyboxModule().fogSetting.getValue();
         float red = configuredColor.getRed() / 255.0F;
         float green = configuredColor.getGreen() / 255.0F;
         float blue = configuredColor.getBlue() / 255.0F;
         float alpha = configuredColor.getAlpha() / 255.0F;
         fogData.color.set(red, green, blue, alpha);
      }
   }

   @Inject(method = "setupFog", at = @At("TAIL"))
   private void updateSplitSkyFogBuffer(
      Camera camera, int renderDistance, DeltaTracker deltaTracker, float ignoredSetupFloat, ClientLevel level, CallbackInfoReturnable<FogData> callback
   ) {
      if (cnclient$FogRendererMixin$getSkyboxModule().isToggled()
         && cnclient$FogRendererMixin$getSkyboxModule().splitFogSetting.getValue()
         && this.capturedFogDistances != null) {
         Color backgroundColor = cnclient$FogRendererMixin$getSkyboxModule().backgroundSetting.getValue();
         Vector4f skyColor = new Vector4f(backgroundColor.getRed(), backgroundColor.getGreen(), backgroundColor.getBlue(), backgroundColor.getAlpha()).div(255.0F);

         try (MappedView mappedBuffer = RenderSystem.getDevice()
               .createCommandEncoder()
               .mapBuffer(
                  cnclient$FogRendererMixin$getSkyboxModule().getSkyFogBuffer()
                     .currentBuffer(),
                  false,
                  true
               )) {
            this.updateBuffer(
               mappedBuffer.data(),
               0,
               skyColor,
               this.capturedFogDistances
                  .environmentalStart(),
               this.capturedFogDistances
                  .environmentalEnd(),
               this.capturedFogDistances
                  .renderDistanceStart(),
               this.capturedFogDistances
                  .renderDistanceEnd(),
               this.capturedFogDistances
                  .skyEnd(),
               this.capturedFogDistances
                  .cloudsEnd()
            );
         }
      }
   }

   @Shadow
   protected abstract void updateBuffer(ByteBuffer buffer, int bufferOffset, Vector4f fogColor, float environmentalStart, float environmentalEnd, float renderDistanceStart, float renderDistanceEnd, float skyEnd, float cloudsEnd);
   @Unique
   private static NoRenderModule cnclient$FogRendererMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
   @Unique
   private static SkyboxModule cnclient$FogRendererMixin$getSkyboxModule() {
      return ClientContext.getModule(SkyboxModule.class);
   }
}
