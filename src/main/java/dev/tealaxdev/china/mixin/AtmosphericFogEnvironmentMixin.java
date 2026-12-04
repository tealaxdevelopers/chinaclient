//#if MC_1_21_5
// Fog environment classes do not exist on 1.21.5 (excluded in its mixin config).
//#else
package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.modules.render.SkyboxModule;
import java.awt.Color;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//#if MC_1_21_8
// MC 1.21.8: getBaseColor is declared on AirBasedFogEnvironment and only
// inherited by AtmosphericFogEnvironment, so target the superclass.
@Mixin(net.minecraft.client.renderer.fog.environment.AirBasedFogEnvironment.class)
//#else
@Mixin(AtmosphericFogEnvironment.class)
//#endif
public class AtmosphericFogEnvironmentMixin {

   @ModifyReturnValue(method = "getBaseColor", at = @At("RETURN"))
   private int blendConfiguredFogColor(int originalColor) {
//#if MC_1_21_8
      if ((Object)this instanceof AtmosphericFogEnvironment
         && cnclient$AtmosphericFogEnvironmentMixin$getSkyboxModule().isToggled()
         && cnclient$AtmosphericFogEnvironmentMixin$getSkyboxModule().isCurrentDimensionEnabled()) {
//#else
      if (cnclient$AtmosphericFogEnvironmentMixin$getSkyboxModule().isToggled()
         && cnclient$AtmosphericFogEnvironmentMixin$getSkyboxModule().isCurrentDimensionEnabled()) {
//#endif
         Color configuredColor = cnclient$AtmosphericFogEnvironmentMixin$getSkyboxModule().backgroundSetting.getValue();
         Color baseColor = new Color(originalColor, true);
         return ColorUtils.blend(
               configuredColor, baseColor, configuredColor.getAlpha() / 255.0F
            )
            .hashCode();
      } else {
         return originalColor;
      }
   }
   @Unique
   private static SkyboxModule cnclient$AtmosphericFogEnvironmentMixin$getSkyboxModule() {
      return ClientContext.getModule(SkyboxModule.class);
   }
}
//#endif
