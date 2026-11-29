package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.Unique;
//#endif
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.SkyboxModule;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BossHealthOverlay.class)
public class BossHealthOverlayMixin {
//#if MC_1_21_11
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static final SkyboxModule skyboxModule = ClientContext.getModule(SkyboxModule.class);
//#else
//#endif

//#if MC_1_21_11
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void suppressBossBars(GuiGraphics graphics, CallbackInfo callback) {
      if (noRenderModule.isToggled()
         && noRenderModule.bossBarsSetting.getValue()) {
//#else
   @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
   private void suppressBossBars(GuiGraphicsExtractor graphics, CallbackInfo callback) {
      if (cnclient$BossHealthOverlayMixin$getNoRenderModule().isToggled()
         && cnclient$BossHealthOverlayMixin$getNoRenderModule().bossBarsSetting.getValue()) {
//#endif
         callback.cancel();
      }
   }

   @Inject(method = "shouldDarkenScreen", at = @At("HEAD"), cancellable = true)
   private void suppressBossBarDarkening(CallbackInfoReturnable<Boolean> callback) {
//#if MC_1_21_11
      if (noRenderModule.isToggled()
            && noRenderModule.bossBarsSetting.getValue()
         || skyboxModule.isToggled()
            && skyboxModule.isCurrentDimensionEnabled()) {
//#else
      if (cnclient$BossHealthOverlayMixin$getNoRenderModule().isToggled()
            && cnclient$BossHealthOverlayMixin$getNoRenderModule().bossBarsSetting.getValue()
         || cnclient$BossHealthOverlayMixin$getSkyboxModule().isToggled()
            && cnclient$BossHealthOverlayMixin$getSkyboxModule().isCurrentDimensionEnabled()) {
//#endif
         callback.setReturnValue(false);
         callback.cancel();
      }
   }
//#if MC_1_21_11
//#else
   @Unique
   private static NoRenderModule cnclient$BossHealthOverlayMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
   @Unique
   private static SkyboxModule cnclient$BossHealthOverlayMixin$getSkyboxModule() {
      return ClientContext.getModule(SkyboxModule.class);
   }
//#endif
}

