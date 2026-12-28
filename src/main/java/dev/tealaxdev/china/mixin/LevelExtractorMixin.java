//#if MC_26_2
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.modules.render.SkyboxModule;
import net.minecraft.client.renderer.extract.LevelExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// 26.2 moved level extraction out of LevelRenderer; these are the freecam and
// cloud hooks that LevelRendererMixin applies on the other versions.
@Mixin(LevelExtractor.class)
public class LevelExtractorMixin {
   @ModifyExpressionValue(method = "extractVisibleEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;isDetached()Z"))
   private boolean cnclient$freecamDetachedCamera(boolean original) {
      FreecamModule freecam = ClientContext.getModule(FreecamModule.class);
      return freecam != null && freecam.isToggled() || original;
   }

   @ModifyExpressionValue(
      method = "extract",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/EnvironmentAttributeProbe;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;F)Ljava/lang/Object;", ordinal = 0)
   )
   private Object cnclient$cloudColor(Object original) {
      SkyboxModule skybox = ClientContext.getModule(SkyboxModule.class);
      return skybox != null
            && skybox.isToggled()
            && skybox.cloudsSetting.getValue()
         ? (Object)skybox.cloudsColorSetting.getValue().hashCode()
         : original;
   }

   @ModifyExpressionValue(
      method = "extract",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/EnvironmentAttributeProbe;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;F)Ljava/lang/Object;", ordinal = 1)
   )
   private Object cnclient$cloudHeight(Object original) {
      SkyboxModule skybox = ClientContext.getModule(SkyboxModule.class);
      return skybox != null ? (Object)skybox.getCloudHeight((Float)original) : original;
   }
}
//#else
package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

// Only 26.2 has a LevelExtractor to hook.
@Pseudo
@Mixin(targets = "net.minecraft.client.renderer.extract.LevelExtractor", remap = false)
public class LevelExtractorMixin {
}
//#endif
