//#if MC_26_2
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.modules.combat.NoHitDelayModule;
import dev.tealaxdev.china.client.modules.misc.ExtraTabModule;
import dev.tealaxdev.china.client.modules.render.CrosshairModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * MC 26.2: HUD rendering moved from Gui to Hud (Gui keeps the screen state and
 * delegates to Hud). The hooks that GuiMixin owns on every other version are
 * ported here for 26.2, next to the members they touch.
 */
@Mixin(Hud.class)
public class HudMixin {
   @Shadow
   @Final
   private PlayerTabOverlay tabList;
   @Shadow
   @Final
   private Minecraft minecraft;

   @Inject(method = "extractRenderState", at = @At("HEAD"))
   private void resetHudRenderColor(CallbackInfo callback) {
      dev.tealaxdev.china.client.render.RenderUtils.setRenderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   @Inject(method = "extractSelectedItemName", at = @At("HEAD"), cancellable = true)
   private void suppressHeldItemTooltip(GuiGraphicsExtractor graphics, CallbackInfo callback) {
      if (cnclient$HudMixin$getNoRenderModule().isToggled()
         && cnclient$HudMixin$getNoRenderModule().heldTooltipsSetting.getValue()) {
         callback.cancel();
      }
   }

   @Inject(method = "extractEffects", at = @At("HEAD"), cancellable = true)
   private void suppressEffectIcons(
      GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback
   ) {
      if (cnclient$HudMixin$getHudModule().isToggled()
         && cnclient$HudMixin$getHudModule().iconsSetting.getValue() == HUDModule.EffectIconMode.HIDE) {
         callback.cancel();
      }
   }

   @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
   private void cancelVanillaCrosshair(
      GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback
   ) {
      if (!cnclient$HudMixin$getCrosshair().isToggled()) {
         return;
      }
      if (cnclient$HudMixin$getCrosshair().shouldHideVanillaCrosshair()) {
         callback.cancel();
         return;
      }
      float guiScale = this.minecraft.getWindow().getGuiScale();
      int pixelScale = Math.max(1, Math.round(guiScale * cnclient$HudMixin$getCrosshair().scaleSetting.getValue() / 2.0F));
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

   @Inject(method = "extractCrosshair", at = @At("RETURN"))
   private void restoreCrosshairPose(
      GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback
   ) {
      if (cnclient$HudMixin$getCrosshair().isToggled() && !cnclient$HudMixin$getCrosshair().shouldHideVanillaCrosshair()) {
         graphics.pose().popMatrix();
      }
   }

   @ModifyExpressionValue(
      method = "extractCrosshair",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z")
   )
   private boolean showVanillaCrosshairInThirdPerson(boolean firstPerson) {
      return firstPerson
         || cnclient$HudMixin$getCrosshair().isToggled()
            && !cnclient$HudMixin$getCrosshair().shouldHideVanillaCrosshair()
            && cnclient$HudMixin$getCrosshair().thirdPersonSetting.getValue();
   }

   @ModifyExpressionValue(
      method = "extractCrosshair",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;")
   )
   public Object suppressCrosshairAttackIndicator(Object originalStatus) {
      return cnclient$HudMixin$getNoHitDelayModule().isToggled() ? AttackIndicatorStatus.OFF : originalStatus;
   }

   @Inject(method = "extractScoreboardSidebar", at = @At("HEAD"), cancellable = true)
   private void suppressScoreboardSidebar(
      GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback
   ) {
      if (cnclient$HudMixin$getNoRenderModule().isToggled()
         && cnclient$HudMixin$getNoRenderModule().scoreBoardSetting.getValue()) {
         callback.cancel();
         return;
      }
      graphics.pose().pushMatrix();
      graphics.pose()
         .translate(
            -Math.max(
               cnclient$HudMixin$getHudModule().getSafeX() - 1,
               0
            ),
            0.0F
         );
   }

   @Inject(method = "extractScoreboardSidebar", at = @At("TAIL"), cancellable = true)
   private void restoreScoreboardPose(
      GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback
   ) {
      // The HEAD hook cancels the whole sidebar, so it never pushes a pose.
      // TAIL injectors still fire on cancelled methods: popping here would
      // unbalance Matrix3x2fStack and break the rest of the HUD render.
      if (cnclient$HudMixin$getNoRenderModule().isToggled()
         && cnclient$HudMixin$getNoRenderModule().scoreBoardSetting.getValue()) {
         return;
      }
      graphics.pose().popMatrix();
   }

   @Inject(method = "extractOverlayMessage", at = @At("HEAD"), cancellable = true)
   private void suppressActionBar(
      GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback
   ) {
      if (cnclient$HudMixin$getNoRenderModule().isToggled()
         && cnclient$HudMixin$getNoRenderModule().actionBarSetting.getValue()) {
         callback.cancel();
      }
   }

   @Inject(method = "extractTabList", at = @At("HEAD"), cancellable = true)
   private void renderSmoothTabList(
      GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo callback
   ) {
      ExtraTabModule extraTabModule = ClientContext.getModule(ExtraTabModule.class);
      if (extraTabModule.isToggled() && extraTabModule.smoothSetting.getValue()) {
         callback.cancel();
         Scoreboard scoreboard = this.minecraft.level.getScoreboard();
         Objective objective = scoreboard.getDisplayObjective(DisplaySlot.LIST);
         Matrix3x2fStack poses = graphics.pose();
         float openProgress = extraTabModule.getOpenProgress();
         if (openProgress != 0.0F) {
            poses.pushMatrix();
            poses.translate(0.0F, (1.0F - openProgress) * -graphics.guiHeight());
            this.tabList.extractRenderState(graphics, graphics.guiWidth(), scoreboard, objective);
            poses.popMatrix();
         }
      }
   }

   @Unique
   private static HUDModule cnclient$HudMixin$getHudModule() {
      return ClientContext.getModule(HUDModule.class);
   }
   @Unique
   private static NoRenderModule cnclient$HudMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
   @Unique
   private static CrosshairModule cnclient$HudMixin$getCrosshair() {
      return ClientContext.getModule(CrosshairModule.class);
   }
   @Unique
   private static NoHitDelayModule cnclient$HudMixin$getNoHitDelayModule() {
      return ClientContext.getModule(NoHitDelayModule.class);
   }
}
//#endif
