package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.renderer.WorldBorderRenderer;
import net.minecraft.client.renderer.state.level.WorldBorderRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldBorderRenderer.class)
public class WorldBorderRendererMixin {

   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void suppressWorldBorder(
      WorldBorderRenderState borderState, Vec3 cameraPosition, double ignoredRenderDouble1, double ignoredRenderDouble2, CallbackInfo callback
   ) {
      if (cnclient$WorldBorderRendererMixin$getNoRenderModule().isToggled()
         && cnclient$WorldBorderRendererMixin$getNoRenderModule().worldBorderSetting.getValue()) {
         callback.cancel();
      }
   }
   @Unique
   private static NoRenderModule cnclient$WorldBorderRendererMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
}
