//#if MC_1_21_8
package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.renderer.WorldBorderRenderer;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldBorderRenderer.class)
public class WorldBorderRendererMixin {
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);

   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void suppressWorldBorder(
       WorldBorder borderState, Vec3 cameraPosition, double ignoredRenderDouble1, double ignoredRenderDouble2, CallbackInfo callback
   ) {
      if (noRenderModule.isToggled()
         && noRenderModule.worldBorderSetting.getValue()) {
         callback.cancel();
      }
   }
}
//#else
package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.Unique;
//#endif
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.renderer.WorldBorderRenderer;
//#if MC_1_21_11
import net.minecraft.client.renderer.state.WorldBorderRenderState;
//#else
import net.minecraft.client.renderer.state.level.WorldBorderRenderState;
//#endif
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldBorderRenderer.class)
public class WorldBorderRendererMixin {
//#if MC_1_21_11
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
//#else
//#endif

   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void suppressWorldBorder(
      WorldBorderRenderState borderState, Vec3 cameraPosition, double ignoredRenderDouble1, double ignoredRenderDouble2, CallbackInfo callback
   ) {
//#if MC_1_21_11
      if (noRenderModule.isToggled()
         && noRenderModule.worldBorderSetting.getValue()) {
//#else
      if (cnclient$WorldBorderRendererMixin$getNoRenderModule().isToggled()
         && cnclient$WorldBorderRendererMixin$getNoRenderModule().worldBorderSetting.getValue()) {
//#endif
         callback.cancel();
      }
   }
//#if MC_1_21_11
//#else
   @Unique
   private static NoRenderModule cnclient$WorldBorderRendererMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
//#endif
}
//#endif
