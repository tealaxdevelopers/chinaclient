//#if MC_1_21_5
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.SkyboxModule;
import dev.tealaxdev.china.client.settings.Setting;
import java.awt.Color;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogParameters;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.FogRenderer.FogMode;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * MC 1.21.5 variant. 1.21.5 has no FogData/FogRenderer UBO: setupFog returns one
 * immutable FogParameters per pass, so the NoRender range is applied to that
 * pair directly, and the Skybox fog color is applied to the shared color vector
 * computed once per frame by computeFogColor.
 */
@Mixin(FogRenderer.class)
public class FogRendererMixin {
   @Inject(method = "setupFog", at = @At("RETURN"), cancellable = true)
   private static void applyNoRenderFog(
      Camera camera, FogMode mode, Vector4f color, float renderDistance, boolean isFoggy, float partialTick,
      CallbackInfoReturnable<FogParameters> callback
   ) {
      FogParameters original = callback.getReturnValue();
      NoRenderModule noRender = cnclient$FogRendererMixin$getNoRenderModule();
      if (noRender == null
         || original == null
         || original == FogParameters.NO_FOG
         || !noRender.isToggled()
         || !noRender.fogSetting.getValue()) {
         return;
      }
      // Same split as NoRenderModule.applyFogSettings (1.21.6+ only, guarded out
      // here): the sky pass carries the environmental fog and is only overridden
      // when "Sky" is enabled; the terrain pass carries the render-distance fog.
      boolean skyPass = mode == FogMode.FOG_SKY;
      if (skyPass && !noRender.skySetting.getValue()) {
         return;
      }
      Setting<Float> range = noRender.rangeSetting;
      float start;
      float end;
      if (range.isAtMaximum()) {
         // applyFogSettings works in chunks (viewDistance * 160); setupFog's
         // renderDistance is already in blocks (viewDistance * 16).
         float distance = Math.max(1024.0F, renderDistance * 10.0F);
         start = distance;
         end = distance;
      } else {
         start = 0.0F;
         end = 0.5F * range.getValue() * renderDistance;
      }
      callback.setReturnValue(new FogParameters(
         start, end, original.shape(), original.red(), original.green(), original.blue(), original.alpha()
      ));
   }

   @ModifyReturnValue(method = "computeFogColor", at = @At("RETURN"))
   private static Vector4f applySkyboxFogColor(Vector4f originalColor) {
      SkyboxModule skybox = cnclient$FogRendererMixin$getSkyboxModule();
      if (skybox == null || !skybox.isToggled() || !skybox.isCurrentDimensionEnabled()) {
         return originalColor;
      }
      Color configuredColor = skybox.fogSetting.getValue();
      originalColor.set(
         configuredColor.getRed() / 255.0F,
         configuredColor.getGreen() / 255.0F,
         configuredColor.getBlue() / 255.0F,
         configuredColor.getAlpha() / 255.0F
      );
      return originalColor;
   }

   @Unique
   private static NoRenderModule cnclient$FogRendererMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }

   @Unique
   private static SkyboxModule cnclient$FogRendererMixin$getSkyboxModule() {
      return ClientContext.getModule(SkyboxModule.class);
   }
}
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

         //#if MC_26_2
         try (MappedView mappedBuffer = cnclient$FogRendererMixin$getSkyboxModule().getSkyFogBuffer()
               .currentBuffer()
               .map(false, true)) {
         //#else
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
         //#endif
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
