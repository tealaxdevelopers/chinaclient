package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.modules.render.CrosshairModule;
import dev.tealaxdev.china.client.modules.misc.ExtraTabModule;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.modules.combat.NoHitDelayModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
//#if MC_26_2
//#else
import net.minecraft.client.gui.components.PlayerTabOverlay;
//#endif
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
//#if MC_26_2
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.ScreenChangeEvent;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At.Shift;
//#endif

@Mixin(Gui.class)
public class GuiMixin {
//#if MC_26_2
//#else
   @Shadow
   @Final
   private PlayerTabOverlay tabList;
//#endif
   @Shadow
   @Final
   private Minecraft minecraft;

//#if MC_26_2
   @Shadow
   private Screen screen;
   @Unique
   private Screen previousScreen;

   /**
    * MC 26.2: Minecraft.setScreen moved to Gui.setScreen (Minecraft.screen ->
    * Gui.screen()). These two hooks used to live in MinecraftMixin.
    */
   @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
   private void postBeforeScreenChange(Screen newScreen, CallbackInfo callback) {
      this.previousScreen = this.screen;
      ScreenChangeEvent.Before event = new ScreenChangeEvent.Before(
         this.previousScreen, newScreen
      );
      ClientAccess.eventBus
         .post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @Inject(
      method = "setScreen",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init(II)V", shift = Shift.AFTER),
      cancellable = true
   )
   private void postAfterScreenInit(Screen newScreen, CallbackInfo callback) {
      ScreenChangeEvent.AfterInit event = new ScreenChangeEvent.AfterInit(
         this.previousScreen, newScreen
      );
      ClientAccess.eventBus
         .post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }
//#endif

//#if MC_26_2
   // The client HUD hooks that sat in GameRenderer.extractGui before 26.2.
   @Inject(
      method = "extractRenderState(Lnet/minecraft/client/DeltaTracker;ZZ)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V", shift = Shift.AFTER)
   )
   private void cnclient$afterVanillaHud(
      DeltaTracker deltaTracker, boolean first, boolean second, CallbackInfo callback,
      @com.llamalad7.mixinextras.sugar.Local net.minecraft.client.gui.GuiGraphicsExtractor graphics
   ) {
      ((dev.tealaxdev.china.client.render.ClientHudHooks) ClientAccess.mc().gameRenderer).cnclient$afterVanillaHud(graphics);
   }

   @Inject(
      method = "extractRenderState(Lnet/minecraft/client/DeltaTracker;ZZ)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V")
   )
   private void cnclient$beforeScreen(
      DeltaTracker deltaTracker, boolean first, boolean second, CallbackInfo callback,
      @com.llamalad7.mixinextras.sugar.Local net.minecraft.client.gui.GuiGraphicsExtractor graphics
   ) {
      ((dev.tealaxdev.china.client.render.ClientHudHooks) ClientAccess.mc().gameRenderer).cnclient$beforeScreen(deltaTracker, graphics);
   }

   @Inject(
      method = "extractRenderState(Lnet/minecraft/client/DeltaTracker;ZZ)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V", shift = Shift.AFTER)
   )
   private void cnclient$afterScreen(
      DeltaTracker deltaTracker, boolean first, boolean second, CallbackInfo callback
   ) {
      ((dev.tealaxdev.china.client.render.ClientHudHooks) ClientAccess.mc().gameRenderer).cnclient$afterScreen(deltaTracker);
   }

   @Inject(
      method = "extractRenderState(Lnet/minecraft/client/DeltaTracker;ZZ)V",
      at = @At("TAIL")
   )
   private void cnclient$endGuiExtraction(
      DeltaTracker deltaTracker, boolean first, boolean second, CallbackInfo callback
   ) {
      ((dev.tealaxdev.china.client.render.ClientHudHooks) ClientAccess.mc().gameRenderer).cnclient$endGuiExtraction(deltaTracker);
   }

//#endif

//#if MC_26_2
   // 26.2: this hook lives in HudMixin.
//#else
//#if MC_1_21_11
   @Inject(method = "render", at = @At("HEAD"))
//#else
   @Inject(method = "extractRenderState", at = @At("HEAD"))
//#endif
   private void resetHudRenderColor(
//#if MC_1_21_11
      GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback
//#endif
   ) {
      RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }
//#endif

//#if MC_26_2
   // 26.2: HUD extraction moved from Gui to Hud; these hooks live in HudMixin.
//#else
//#if MC_1_21_11
   @Inject(method = "renderSelectedItemName", at = @At("HEAD"), cancellable = true)
   private void suppressHeldItemTooltip(GuiGraphics graphics, CallbackInfo callback) {
      if (cnclient$GuiMixin$getNoRenderModule().isToggled()
         && cnclient$GuiMixin$getNoRenderModule().heldTooltipsSetting.getValue()) {
//#else
   @Inject(method = "extractSelectedItemName", at = @At("HEAD"), cancellable = true)
   private void suppressHeldItemTooltip(GuiGraphicsExtractor graphics, CallbackInfo callback) {
      if (cnclient$GuiMixin$getNoRenderModule().isToggled()
         && cnclient$GuiMixin$getNoRenderModule().heldTooltipsSetting.getValue()) {
//#endif
         callback.cancel();
      }
   }

//#if MC_1_21_11
   @Inject(method = "renderEffects", at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "extractEffects", at = @At("HEAD"), cancellable = true)
//#endif
   private void suppressEffectIcons(
//#if MC_1_21_11
      GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback
//#endif
   ) {
      if (cnclient$GuiMixin$getHudModule().isToggled()
         && cnclient$GuiMixin$getHudModule().iconsSetting
               .getValue()
            == HUDModule.EffectIconMode.HIDE) {
         callback.cancel();
      }
   }

//#if MC_1_21_11
   @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
   private void cancelVanillaCrosshair(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo callback) {
      if (!cnclient$GuiMixin$getCrosshair().isToggled()) {
//#else
   @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
   private void cancelVanillaCrosshair(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback) {
      if (!cnclient$GuiMixin$getCrosshair().isToggled()) {
//#endif
         return;
      }
      if (cnclient$GuiMixin$getCrosshair().shouldHideVanillaCrosshair()) {
         callback.cancel();
         return;
      }
      float guiScale = this.minecraft.getWindow().getGuiScale();
      int pixelScale = Math.max(1, Math.round(guiScale * cnclient$GuiMixin$getCrosshair().scaleSetting.getValue() / 2.0F));
      float scale = pixelScale / guiScale;
      int left = (graphics.guiWidth() - 15) / 2;
      int top = (graphics.guiHeight() - 15) / 2;
      float x = Math.round((left + 7.5F) * guiScale - 7.5F * pixelScale) / guiScale;
      float y = Math.round((top + 7.5F) * guiScale - 7.5F * pixelScale) / guiScale;
      Matrix3x2fStack poses = graphics.pose();
      poses.pushMatrix();
      poses.translate(x, y);
      poses.scale(scale, scale);
      poses.translate(-left, -top);
   }

//#if MC_1_21_11
   @Inject(method = "renderCrosshair", at = @At("RETURN"))
   private void restoreCrosshairPose(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo callback) {
      if (cnclient$GuiMixin$getCrosshair().isToggled() && !cnclient$GuiMixin$getCrosshair().shouldHideVanillaCrosshair()) {
//#else
   @Inject(method = "extractCrosshair", at = @At("RETURN"))
   private void restoreCrosshairPose(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback) {
      if (cnclient$GuiMixin$getCrosshair().isToggled() && !cnclient$GuiMixin$getCrosshair().shouldHideVanillaCrosshair()) {
//#endif
         graphics.pose().popMatrix();
      }
   }

//#if MC_1_21_11
   @ModifyExpressionValue(method = "renderCrosshair", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z"))
//#else
   @ModifyExpressionValue(method = "extractCrosshair", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z"))
//#endif
   private boolean showVanillaCrosshairInThirdPerson(boolean firstPerson) {
      return firstPerson || cnclient$GuiMixin$getCrosshair().isToggled() && !cnclient$GuiMixin$getCrosshair().shouldHideVanillaCrosshair() && cnclient$GuiMixin$getCrosshair().thirdPersonSetting.getValue();
   }

//#if MC_1_21_11
   @ModifyExpressionValue(method = "renderCrosshair", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;"))
//#else
   @ModifyExpressionValue(method = "extractCrosshair", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;"))
//#endif
   public Object suppressCrosshairAttackIndicator(Object originalStatus) {
      return cnclient$GuiMixin$getNoHitDelayModule().isToggled() ? AttackIndicatorStatus.OFF : originalStatus;
   }

//#if MC_1_21_11
   @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "extractScoreboardSidebar", at = @At("HEAD"), cancellable = true)
//#endif
   private void suppressScoreboardSidebar(
//#if MC_1_21_11
      GuiGraphics graphics, Objective objective, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback
//#endif
   ) {
      if (cnclient$GuiMixin$getNoRenderModule().isToggled() && cnclient$GuiMixin$getNoRenderModule().scoreBoardSetting.getValue()) {
         callback.cancel();
         return;
      }
      graphics.pose().pushMatrix();
      graphics.pose()
         .translate(
            -Math.max(
               cnclient$GuiMixin$getHudModule().getSafeX()
                  - 1,
               0
            ),
            0.0F
         );
   }

//#if MC_1_21_11
   @Inject(method = "displayScoreboardSidebar", at = @At("TAIL"), cancellable = true)
//#else
   @Inject(method = "extractScoreboardSidebar", at = @At("TAIL"), cancellable = true)
//#endif
   private void restoreScoreboardPose(
//#if MC_1_21_11
      GuiGraphics graphics, Objective objective, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback
//#endif
   ) {
//#if MC_1_21_11
//#else
      if (cnclient$GuiMixin$getNoRenderModule().isToggled()
         && cnclient$GuiMixin$getNoRenderModule().scoreBoardSetting.getValue()) {
         return;
      }
//#endif
//#if MC_1_21_11
      // The HEAD hook cancels the whole sidebar, so it never pushes a pose.
      // TAIL injectors still fire on cancelled methods: popping here would
      // unbalance Matrix3x2fStack and break the rest of Gui.render().
      if (cnclient$GuiMixin$getNoRenderModule().isToggled()
         && cnclient$GuiMixin$getNoRenderModule().scoreBoardSetting.getValue()) {
         return;
      }
//#endif
      graphics.pose().popMatrix();
   }

//#if MC_1_21_11
   @Inject(method = "renderOverlayMessage", at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "extractOverlayMessage", at = @At("HEAD"), cancellable = true)
//#endif
   private void suppressActionBar(
//#if MC_1_21_11
      GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback
//#endif
   ) {
      if (cnclient$GuiMixin$getNoRenderModule().isToggled()
         && cnclient$GuiMixin$getNoRenderModule().actionBarSetting.getValue()) {
         callback.cancel();
      }
   }
//#endif

//#if MC_26_2
   // 26.2: the tab list moved from Gui to Hud; the hook lives in HudMixin.
//#else
//#if MC_1_21_11
   @Inject(method = "renderTabList", at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "extractTabList", at = @At("HEAD"), cancellable = true)
//#endif
   private void renderSmoothTabList(
//#if MC_1_21_11
      GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback
//#endif
   ) {
      if (cnclient$GuiMixin$getExtraTabModule().isToggled()
         && cnclient$GuiMixin$getExtraTabModule().smoothSetting.getValue()) {
         callback.cancel();
         Scoreboard scoreboard = this.minecraft.level.getScoreboard();
         Objective objective = scoreboard.getDisplayObjective(DisplaySlot.LIST);
         Matrix3x2fStack poses = graphics.pose();
         float openProgress = cnclient$GuiMixin$getExtraTabModule().getOpenProgress();
         if (openProgress != 0.0F) {
            poses.pushMatrix();
            poses.translate(0.0F, (1.0F - openProgress) * -graphics.guiHeight());
//#if MC_1_21_11
            this.tabList.render(graphics, graphics.guiWidth(), scoreboard, objective);
//#else
            this.tabList.extractRenderState(graphics, graphics.guiWidth(), scoreboard, objective);
//#endif
            poses.popMatrix();
         }
      }
   }
//#endif

//#if MC_1_21_11
   @ModifyArgs(
      method = "renderCameraOverlays",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderTextureOverlay(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/Identifier;F)V", ordinal = 0)
   )
   private void applyBlindnessOverlayVisibility(Args arguments) {
      if (cnclient$GuiMixin$getNoRenderModule().isToggled()
         && cnclient$GuiMixin$getNoRenderModule().blindnessSetting.getValue()) {
         arguments.set(
            2,
            0.0F
         );
      }
   }
//#else
   // 26.1.2 has no blindness texture overlay in Gui: extractTextureOverlay's only
   // call in extractCameraOverlays renders the equipment camera overlay (pumpkin,
   // goggles, ...), so modifying it hid the wrong thing. Blindness is fog-based
   // here and already handled by GameRendererMixin/LevelRendererMixin.
//#endif
   @Unique
   private static ExtraTabModule cnclient$GuiMixin$getExtraTabModule() {
      return ClientContext.getModule(ExtraTabModule.class);
   }
   @Unique
   private static HUDModule cnclient$GuiMixin$getHudModule() {
      return ClientContext.getModule(HUDModule.class);
   }
   @Unique
   private static NoRenderModule cnclient$GuiMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
   @Unique
   private static CrosshairModule cnclient$GuiMixin$getCrosshair() {
      return ClientContext.getModule(CrosshairModule.class);
   }
   @Unique
   private static NoHitDelayModule cnclient$GuiMixin$getNoHitDelayModule() {
      return ClientContext.getModule(NoHitDelayModule.class);
   }
}
