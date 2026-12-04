//#if MC_1_21_5
// Fog environment classes do not exist on 1.21.5 (excluded in its mixin config).
//#else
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
//#if MC_1_21_11
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static final SkyboxModule skyboxModule = ClientContext.getModule(SkyboxModule.class);
//#else
//#endif
   @Unique
   private SkyboxModule.FogDistances capturedFogDistances;

//#if MC_1_21_11
   @Inject(method = "updateBuffer", at = @At("HEAD"))
//#else
   @Inject(method = "updateBuffer(Lnet/minecraft/client/renderer/fog/FogData;)V", at = @At("HEAD"))
//#endif
   private void captureFogDistances(
//#if MC_1_21_11
      ByteBuffer buffer, int bufferOffset, Vector4f fogColor, float environmentalStart, float environmentalEnd, float renderDistanceStart, float renderDistanceEnd, float skyEnd, float cloudsEnd, CallbackInfo callback
//#else
      FogData fogData, CallbackInfo callback
//#endif
   ) {
//#if MC_1_21_11
//#else
      // MC 26.1.2: el UBO de fog se serializa desde FogData (updateBuffer de
      // alto nivel delega en el write de 9 args). Capturar las distancias al
      // HEAD equivale al hook viejo sobre el write directo.
//#endif
      this.capturedFogDistances = new SkyboxModule.FogDistances(
//#if MC_1_21_11
         environmentalStart, environmentalEnd, renderDistanceStart, renderDistanceEnd, skyEnd, cloudsEnd
//#else
         fogData.environmentalStart, fogData.environmentalEnd, fogData.renderDistanceStart, fogData.renderDistanceEnd, fogData.skyEnd, fogData.cloudEnd
//#endif
      );
   }

//#if MC_1_21_11
   @Inject(
      method = "setupFog",
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/RenderSystem;getDevice()Lcom/mojang/blaze3d/systems/GpuDevice;",
         shift = Shift.BEFORE,
         remap = false
      )
   )
//#else
   /**
    * MC 26.1.2: setupFog ya no escribe el UBO ni invoca RenderSystem;
    * construye y rellena un FogData (que serializa updateBuffer(FogData)).
    * El override de NoRender/Skybox se aplica al TAIL con las distancias ya
    * calculadas y el color en FogData.color.
    */
   @Inject(method = "setupFog", at = @At("TAIL"))
//#endif
   private void applyNoRenderFogSettings(
//#if MC_1_21_11
//#if MC_1_21_8
      Camera camera, int renderDistance, boolean isFoggy, DeltaTracker deltaTracker, float ignoredSetupFloat, ClientLevel level, CallbackInfoReturnable<Vector4f> callback, @Local Vector4f fogColor, @Local FogData fogData
//#else
      Camera camera, int renderDistance, DeltaTracker deltaTracker, float ignoredSetupFloat, ClientLevel level, CallbackInfoReturnable<Vector4f> callback, @Local Vector4f fogColor, @Local FogData fogData
//#endif
//#else
      Camera camera, int renderDistance, DeltaTracker deltaTracker, float ignoredSetupFloat, ClientLevel level, CallbackInfoReturnable<FogData> callback, @Local FogData fogData
//#endif
   ) {
//#if MC_1_21_11
      if (noRenderModule.isToggled()
         && noRenderModule.fogSetting.getValue()) {
         noRenderModule.applyFogSettings(
//#else
      if (cnclient$FogRendererMixin$getNoRenderModule().isToggled()
         && cnclient$FogRendererMixin$getNoRenderModule().fogSetting.getValue()) {
         cnclient$FogRendererMixin$getNoRenderModule().applyFogSettings(
//#endif
            fogData, renderDistance
         );
      }

//#if MC_1_21_11
      if (skyboxModule.isToggled()
         && skyboxModule.isCurrentDimensionEnabled()) {
         Color configuredColor = skyboxModule.fogSetting.getValue();
//#else
      if (cnclient$FogRendererMixin$getSkyboxModule().isToggled()
         && cnclient$FogRendererMixin$getSkyboxModule().isCurrentDimensionEnabled()) {
         Color configuredColor = cnclient$FogRendererMixin$getSkyboxModule().fogSetting.getValue();
//#endif
         float red = configuredColor.getRed() / 255.0F;
         float green = configuredColor.getGreen() / 255.0F;
         float blue = configuredColor.getBlue() / 255.0F;
         float alpha = configuredColor.getAlpha() / 255.0F;
//#if MC_1_21_11
         fogColor.set(red, green, blue, alpha);
//#else
         fogData.color.set(red, green, blue, alpha);
//#endif
      }
   }

   @Inject(method = "setupFog", at = @At("TAIL"))
   private void updateSplitSkyFogBuffer(
//#if MC_1_21_11
//#if MC_1_21_8
      Camera camera, int renderDistance, boolean isFoggy, DeltaTracker deltaTracker, float ignoredSetupFloat, ClientLevel level, CallbackInfoReturnable<Vector4f> callback
//#else
      Camera camera, int renderDistance, DeltaTracker deltaTracker, float ignoredSetupFloat, ClientLevel level, CallbackInfoReturnable<Vector4f> callback
//#endif
//#else
      Camera camera, int renderDistance, DeltaTracker deltaTracker, float ignoredSetupFloat, ClientLevel level, CallbackInfoReturnable<FogData> callback
//#endif
   ) {
//#if MC_1_21_11
      if (skyboxModule.isToggled()
         && skyboxModule.splitFogSetting.getValue()
//#else
      if (cnclient$FogRendererMixin$getSkyboxModule().isToggled()
         && cnclient$FogRendererMixin$getSkyboxModule().splitFogSetting.getValue()
//#endif
         && this.capturedFogDistances != null) {
//#if MC_1_21_11
         Color backgroundColor = skyboxModule.backgroundSetting.getValue();
//#else
         Color backgroundColor = cnclient$FogRendererMixin$getSkyboxModule().backgroundSetting.getValue();
//#endif
         Vector4f skyColor = new Vector4f(backgroundColor.getRed(), backgroundColor.getGreen(), backgroundColor.getBlue(), backgroundColor.getAlpha()).div(255.0F);

         try (MappedView mappedBuffer = RenderSystem.getDevice()
               .createCommandEncoder()
               .mapBuffer(
//#if MC_1_21_11
                  skyboxModule.getSkyFogBuffer()
//#else
                  cnclient$FogRendererMixin$getSkyboxModule().getSkyFogBuffer()
//#endif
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
//#if MC_1_21_11
//#else
   @Unique
   private static NoRenderModule cnclient$FogRendererMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
   @Unique
   private static SkyboxModule cnclient$FogRendererMixin$getSkyboxModule() {
      return ClientContext.getModule(SkyboxModule.class);
   }
//#endif
}

//#endif
