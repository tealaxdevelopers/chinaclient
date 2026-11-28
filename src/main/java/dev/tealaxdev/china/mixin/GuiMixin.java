package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.Unique;
//#endif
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
import net.minecraft.client.gui.components.PlayerTabOverlay;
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

@Mixin(Gui.class)
public class GuiMixin {
//#if MC_1_21_11
   private static final ExtraTabModule extraTabModule = ClientContext.getModule(ExtraTabModule.class);
   private static final HUDModule hudModule = ClientContext.getModule(HUDModule.class);
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static final CrosshairModule crosshair = ClientContext.getModule(CrosshairModule.class);
   private static final NoHitDelayModule noHitDelayModule = ClientContext.getModule(NoHitDelayModule.class);
//#else
//#endif
   @Shadow
   @Final
   private PlayerTabOverlay tabList;
   @Shadow
   @Final
   private Minecraft minecraft;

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

//#if MC_1_21_11
   @Inject(method = "renderSelectedItemName", at = @At("HEAD"), cancellable = true)
   private void suppressHeldItemTooltip(GuiGraphics graphics, CallbackInfo callback) {
      if (noRenderModule.isToggled()
         && noRenderModule.heldTooltipsSetting.getValue()) {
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
//#if MC_1_21_11
      if (hudModule.isToggled()
         && hudModule.iconsSetting
//#else
      if (cnclient$GuiMixin$getHudModule().isToggled()
         && cnclient$GuiMixin$getHudModule().iconsSetting
//#endif
               .getValue()
            == HUDModule.EffectIconMode.HIDE) {
         callback.cancel();
      }
   }

//#if MC_1_21_11
   @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
   private void cancelVanillaCrosshair(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo callback) {
      if (!crosshair.isToggled()) {
//#else
   @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
   private void cancelVanillaCrosshair(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback) {
      if (!cnclient$GuiMixin$getCrosshair().isToggled()) {
//#endif
         return;
      }
//#if MC_1_21_11
      if (crosshair.shouldHideVanillaCrosshair()) {
//#else
      if (cnclient$GuiMixin$getCrosshair().shouldHideVanillaCrosshair()) {
//#endif
         callback.cancel();
         return;
      }
      float guiScale = this.minecraft.getWindow().getGuiScale();
//#if MC_1_21_11
      int pixelScale = Math.max(1, Math.round(guiScale * crosshair.scaleSetting.getValue() / 2.0F));
//#else
      int pixelScale = Math.max(1, Math.round(guiScale * cnclient$GuiMixin$getCrosshair().scaleSetting.getValue() / 2.0F));
//#endif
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
      if (crosshair.isToggled() && !crosshair.shouldHideVanillaCrosshair()) {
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
//#if MC_1_21_11
      return firstPerson || crosshair.isToggled() && !crosshair.shouldHideVanillaCrosshair() && crosshair.thirdPersonSetting.getValue();
//#else
      return firstPerson || cnclient$GuiMixin$getCrosshair().isToggled() && !cnclient$GuiMixin$getCrosshair().shouldHideVanillaCrosshair() && cnclient$GuiMixin$getCrosshair().thirdPersonSetting.getValue();
//#endif
   }

//#if MC_1_21_11
   @ModifyExpressionValue(method = "renderCrosshair", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;"))
//#else
   @ModifyExpressionValue(method = "extractCrosshair", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;"))
//#endif
   public Object suppressCrosshairAttackIndicator(Object originalStatus) {
//#if MC_1_21_11
      return noHitDelayModule.isToggled() ? AttackIndicatorStatus.OFF : originalStatus;
//#else
      return cnclient$GuiMixin$getNoHitDelayModule().isToggled() ? AttackIndicatorStatus.OFF : originalStatus;
//#endif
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
//#if MC_1_21_11
      if (noRenderModule.isToggled() && noRenderModule.scoreBoardSetting.getValue()) {
//#else
      if (cnclient$GuiMixin$getNoRenderModule().isToggled() && cnclient$GuiMixin$getNoRenderModule().scoreBoardSetting.getValue()) {
//#endif
         callback.cancel();
         return;
      }
      graphics.pose().pushMatrix();
      graphics.pose()
         .translate(
            -Math.max(
//#if MC_1_21_11
               hudModule.getSafeX()
//#else
               cnclient$GuiMixin$getHudModule().getSafeX()
//#endif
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
      if (noRenderModule.isToggled()
         && noRenderModule.scoreBoardSetting.getValue()) {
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
//#if MC_1_21_11
      if (noRenderModule.isToggled()
         && noRenderModule.actionBarSetting.getValue()) {
//#else
      if (cnclient$GuiMixin$getNoRenderModule().isToggled()
         && cnclient$GuiMixin$getNoRenderModule().actionBarSetting.getValue()) {
//#endif
         callback.cancel();
      }
   }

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
//#if MC_1_21_11
      if (extraTabModule.isToggled()
         && extraTabModule.smoothSetting.getValue()) {
//#else
      if (cnclient$GuiMixin$getExtraTabModule().isToggled()
         && cnclient$GuiMixin$getExtraTabModule().smoothSetting.getValue()) {
//#endif
         callback.cancel();
         Scoreboard scoreboard = this.minecraft.level.getScoreboard();
         Objective objective = scoreboard.getDisplayObjective(DisplaySlot.LIST);
         Matrix3x2fStack poses = graphics.pose();
//#if MC_1_21_11
         float openProgress = extraTabModule.getOpenProgress();
//#else
         float openProgress = cnclient$GuiMixin$getExtraTabModule().getOpenProgress();
//#endif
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

   @ModifyArgs(
//#if MC_1_21_11
      method = "renderCameraOverlays",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderTextureOverlay(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/Identifier;F)V", ordinal = 0)
//#else
      method = "extractCameraOverlays",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;extractTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V", ordinal = 0)
//#endif
   )
   private void applyBlindnessOverlayVisibility(Args arguments) {
//#if MC_1_21_11
      if (noRenderModule.isToggled()
         && noRenderModule.blindnessSetting.getValue()) {
//#else
      if (cnclient$GuiMixin$getNoRenderModule().isToggled()
         && cnclient$GuiMixin$getNoRenderModule().blindnessSetting.getValue()) {
//#endif
         arguments.set(
            2,
            0.0F
         );
      }
   }
//#if MC_1_21_11
//#else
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
//#endif
}
