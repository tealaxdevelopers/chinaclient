package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;
import dev.tealaxdev.china.client.audio.FullLiquidSounds;

import dev.tealaxdev.china.client.gui.CursorType;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.utils.collections.NamedIdentifier;
import java.util.regex.Matcher;
import dev.tealaxdev.china.client.gui.CloseState;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.gui.screens.SoundSelectionScreen;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.vertex.PoseStack;

public class SoundSettingComponent extends SettingComponent<NamedIdentifier> {

   public SoundSettingComponent(Panel panel, CloseState parentCloseState, Setting<NamedIdentifier> setting) {
      super(panel, parentCloseState, setting);
   }

   @Override
   public void render(PoseStack poseStack, double mouseX, double mouseY) {
      if (!this.isUnavailable()) {
         super.render(poseStack, mouseX, mouseY);
         if (this.isMouseOver(mouseX, mouseY)) {
            ClientScreen.cursor = CursorType.POINTER;
         }

         if (!GuiStyle.isFullLiquid()) {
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
               + this.panel
                  .getWidth()
               - 1,
            this.panel
                     .getY()
                  + this.yOffset
                  + this.getHeight()
               - 0.5F,
            GuiStyle.accentFill()
         );
      }
         String settingName = this.setting.getName();
         String soundName = (this.setting.getValue()).getName();

         String label = (String.valueOf(settingName) + ": \u0001")
            .replaceFirst("\u0001", Matcher.quoteReplacement(String.valueOf(soundName)));
         this.renderWithTextScroll(
            poseStack,
            label,
            () -> FontRenderer.INSTANCE
               .drawWithShadow(
                  poseStack,
                  label,
                  this.getContentX(),
                  this.panel
                        .getY()
                     + this.getTextYOffset()
                     - this.getHoverAnimationValue()
                     + this.yOffset,
                  (GuiStyle.isFullLiquid() ? FullLiquidStyle.TEXT_SETTING : this.getUiModule().textColorSetting.getValue())
               )
         );
      }
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (!this.isUnavailable()
         && this.isMouseOver(mouseX, mouseY)
         && button == 0) {
         if (GuiStyle.isFullLiquid()) {
            FullLiquidSounds.play(FullLiquidSounds.Sound.CLICK);
         }
         new SoundSelectionScreen(
               this.setting,
               this.getClickGui()
            )
            .open();
      }
   }

}
