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

@Mixin(AtmosphericFogEnvironment.class)
public class AtmosphericFogEnvironmentMixin {

   @ModifyReturnValue(method = "getBaseColor", at = @At("RETURN"))
   private int blendConfiguredFogColor(int originalColor) {
      if (cnclient$AtmosphericFogEnvironmentMixin$getSkyboxModule().isToggled()
         && cnclient$AtmosphericFogEnvironmentMixin$getSkyboxModule().isCurrentDimensionEnabled()) {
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
