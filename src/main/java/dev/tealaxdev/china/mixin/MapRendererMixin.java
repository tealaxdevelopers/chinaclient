package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.renderer.MapRenderer;
//#if MC_1_21_8
import net.minecraft.client.renderer.MultiBufferSource;
//#else
import net.minecraft.client.renderer.SubmitNodeCollector;
//#endif
import net.minecraft.client.renderer.state.MapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MapRenderer.class)
public class MapRendererMixin {

   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void suppressMapRendering(
      //#if MC_1_21_8
       MapRenderState mapState, PoseStack poses, MultiBufferSource collector, boolean ignoredRenderFlag, int packedLight, CallbackInfo callback
       //#else
       MapRenderState mapState, PoseStack poses, SubmitNodeCollector collector, boolean ignoredRenderFlag, int packedLight, CallbackInfo callback
       //#endif
   ) {
      if (cnclient$MapRendererMixin$getNoRenderModule().shouldHideMaps()) {
         callback.cancel();
      }
   }
   @Unique
   private static NoRenderModule cnclient$MapRendererMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
}
