package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.SkyboxModule;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BossHealthOverlay.class)
public class BossHealthOverlayMixin {

   @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
   private void suppressBossBars(GuiGraphicsExtractor graphics, CallbackInfo callback) {
      if (cnclient$BossHealthOverlayMixin$getNoRenderModule().isToggled()
         && cnclient$BossHealthOverlayMixin$getNoRenderModule().bossBarsSetting.getValue()) {
         callback.cancel();
      }
   }

   @Inject(method = "shouldDarkenScreen", at = @At("HEAD"), cancellable = true)
   private void suppressBossBarDarkening(CallbackInfoReturnable<Boolean> callback) {
      if (cnclient$BossHealthOverlayMixin$getNoRenderModule().isToggled()
            && cnclient$BossHealthOverlayMixin$getNoRenderModule().bossBarsSetting.getValue()
         || cnclient$BossHealthOverlayMixin$getSkyboxModule().isToggled()
            && cnclient$BossHealthOverlayMixin$getSkyboxModule().isCurrentDimensionEnabled()) {
         callback.setReturnValue(false);
         callback.cancel();
      }
   }
   @Unique
   private static NoRenderModule cnclient$BossHealthOverlayMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
   @Unique
   private static SkyboxModule cnclient$BossHealthOverlayMixin$getSkyboxModule() {
      return ClientContext.getModule(SkyboxModule.class);
   }
}
