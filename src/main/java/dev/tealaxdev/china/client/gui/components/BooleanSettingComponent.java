package dev.tealaxdev.china.client.gui.components;

import java.awt.Color;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;
import dev.tealaxdev.china.client.audio.FullLiquidSounds;

import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.utils.ClampedInterpolatedFloat;
import dev.tealaxdev.china.client.gui.CloseState;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.modules.client.UIModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.vertex.PoseStack;

public class BooleanSettingComponent extends SettingComponent<Boolean> {
   private final ClampedInterpolatedFloat enabledAnimation = new ClampedInterpolatedFloat(
      () -> 2.0F
         * UIModule.INSTANCE.animSpeedSetting.getValue(),
      true
   );
   private float fullLiquidEnabled;
   private boolean fullLiquidEnabledInit;

   public BooleanSettingComponent(Panel panel, CloseState parentCloseState, Setting<Boolean> setting) {
      super(panel, parentCloseState, (BooleanSetting)setting);
   }

   @Override
   public void render(PoseStack poseStack, double mouseX, double mouseY) {
      if (this.isUnavailable()) {
         this.enabledAnimation.reset();
         return;
      }

      float enabledProgress;
      if (GuiStyle.isFullLiquid()) {
         float target = this.setting.getValue() ? 1.0F : 0.0F;
         if (!this.fullLiquidEnabledInit) {
            this.fullLiquidEnabled = target;
            this.fullLiquidEnabledInit = true;
         } else {
            this.fullLiquidEnabled = FullLiquidStyle.approach(this.fullLiquidEnabled, target);
         }
         enabledProgress = this.fullLiquidEnabled;
      } else {
         this.enabledAnimation
            .setTarget(this.setting.getValue());
         enabledProgress = this.enabledAnimation
            .updateAndGet();
      }
      super.render(poseStack, mouseX, mouseY);
      if (GuiStyle.isFullLiquid()) {
         this.renderFullLiquid(poseStack, enabledProgress);
         return;
      }
      if ((this.setting.getValue() || enabledProgress > 0.01D) && !this.setting.isGroupOnly()) {
         GuiDrawUtils.fillRect(
            poseStack,
            this.panel
                  .getX()
               + this.getHorizontalPadding(),
            this.panel
                     .getY()
                  + this.yOffset
               + 0.5F,
            this.panel
                  .getX()
               + Math.max(
                  this.panel
                           .getWidth()
                        * enabledProgress
                     - 1.0F,
                  2.0F
               ),
            this.panel
                     .getY()
                  + this.yOffset
                  + this.getHeight()
               - 0.5F,
            GuiStyle.accentFill()
         );
      }

      String settingName = this.setting.getName();
      if (!settingName.isEmpty()) {
         this.renderWithTextScroll(
            poseStack,
            settingName,
            () -> FontRenderer.INSTANCE
               .drawWithShadow(
                  poseStack,
                  settingName,
                  this.panel
                        .getX()
                     + (4),
                  this.panel
                        .getY()
                     + this.getTextYOffset()
                     - this.getHoverAnimationValue()
                     + this.yOffset,
                  this.getUiModule()
                     .textColorSetting
                     .getValue()
               )
         );
      }

      if (this.setting.visibilityDependency && !this.setting.isGroupOnly()) {
         String expansionIndicator = this.setting.expanded
            ? "-"
            : "+";
         FontRenderer.INSTANCE
            .drawWithShadow(
               poseStack,
               expansionIndicator,
               this.panel
                        .getX()
                     + this.panel
                        .getWidth()
                     - (4)
                  - FontRenderer.INSTANCE
                     .getWidth(expansionIndicator),
               this.panel
                     .getY()
                  + this.getTextYOffset()
                  - this.getHoverAnimationValue()
                  + this.yOffset,
               this.getUiModule()
                  .textColorSetting
                  .getValue()
            );
      }

      if (this.setting.isGroupOnly()) {
         String groupIndicator = "...";
         FontRenderer.INSTANCE
            .drawWithShadow(
               poseStack,
               groupIndicator,
               this.panel
                        .getX()
                     + this.panel
                        .getWidth()
                     - (4)
                  - FontRenderer.INSTANCE
                     .getWidth(groupIndicator),
               this.panel
                     .getY()
                  + this.getTextYOffset()
                  - this.getHoverAnimationValue()
                  + this.yOffset,
               this.getUiModule()
                  .textColorSetting
                  .getValue()
            );
      }
   }

   /** water.wtf DropdownGui bool setting: label left, 20x10 toggle pill right. */
   private void renderFullLiquid(PoseStack poseStack, float enabledProgress) {
      float x = this.panel.getX();
      float y = this.panel.getY() + this.yOffset;
      float right = x + this.panel.getWidth() - 8.0F;
      String settingName = this.setting.getName();
      if (!settingName.isEmpty()) {
         this.renderWithTextScroll(
            poseStack,
            settingName,
            () -> FontRenderer.INSTANCE.drawWithShadow(
               poseStack,
               settingName,
               x + 8.0F,
               y + this.getTextYOffset() - this.getHoverAnimationValue(),
               FullLiquidStyle.TEXT_SETTING
            )
         );
      }
      if (this.setting.isGroupOnly()) {
         FontRenderer.INSTANCE.drawWithShadow(
            poseStack, "...", right - FontRenderer.INSTANCE.getWidth("..."),
            y + this.getTextYOffset() - this.getHoverAnimationValue(), FullLiquidStyle.TEXT_CHEVRON
         );
         return;
      }
      float on = Math.max(0.0F, Math.min(1.0F, enabledProgress));
      float toggleWidth = 20.0F;
      float toggleHeight = 10.0F;
      float toggleX = right - toggleWidth;
      float toggleY = y + (FullLiquidStyle.ROW_HEIGHT - toggleHeight) / 2.0F;
      Color track = FullLiquidStyle.lerp(FullLiquidStyle.TOGGLE_OFF, GuiStyle.accentSolid(), on);
      GuiDrawUtils.fillRoundedRect(
         poseStack, toggleX, toggleY, toggleX + toggleWidth, toggleY + toggleHeight, 5.0F, track.hashCode()
      );
      float thumbX = toggleX + 1.0F + on * (toggleWidth - toggleHeight);
      GuiDrawUtils.fillRoundedRect(
         poseStack, thumbX, toggleY + 1.0F, thumbX + toggleHeight - 2.0F, toggleY + toggleHeight - 1.0F,
         4.0F, Color.WHITE.hashCode()
      );
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (this.isUnavailable()) {
         return;
      }

      if (this.setting.isGroupOnly() && button == 0) {
         return;
      }

      super.mouseClicked(mouseX, mouseY, button);
      if (this.isMouseOver(mouseX, mouseY)) {
         if (button == 0) {
            this.setting
               .setValue(
                  !this.setting.getValue()
               );
            if (GuiStyle.isFullLiquid()) {
               FullLiquidSounds.play(this.setting.getValue() ? FullLiquidSounds.Sound.TOGGLE_ON : FullLiquidSounds.Sound.TOGGLE_OFF);
            }
         }

         if (button == 1 && this.setting.visibilityDependency) {
            this.setting.expanded = !this.setting.expanded;
         }
      }
   }

}
