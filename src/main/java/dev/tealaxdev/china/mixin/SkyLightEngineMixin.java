package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.world.level.lighting.SkyLightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SkyLightEngine.class)
public class SkyLightEngineMixin {

   @Inject(at = @At("HEAD"), method = "getLowestSourceY", cancellable = true)
   private void suppressSkyLightSource(
      int chunkX, int chunkZ, int blockY, CallbackInfoReturnable<Integer> callback
   ) {
      if (cnclient$SkyLightEngineMixin$getNoRenderModule().isToggled() && cnclient$SkyLightEngineMixin$getNoRenderModule().skyLightSetting.getValue()) {
         callback.setReturnValue(15);
         callback.cancel();
      }
   }
   @Unique
   private static NoRenderModule cnclient$SkyLightEngineMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
}
