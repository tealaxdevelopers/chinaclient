package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;
import dev.tealaxdev.china.client.audio.FullLiquidSounds;

import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.render.GuiDrawUtils;

import dev.tealaxdev.china.client.gui.components.SettingComponent;
import dev.tealaxdev.china.client.gui.components.ModuleComponent;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.gui.registry.RegistrySetScreen;
import dev.tealaxdev.china.client.settings.RegistrySetSetting;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Set;

public class RegistrySetSettingComponent<E> extends SettingComponent<java.util.Set<E>> {

   private final RegistrySetSetting<E> registrySetting;

   public RegistrySetSettingComponent(Panel panel, ModuleComponent moduleComponent, RegistrySetSetting<E> setting) {
      super(panel, moduleComponent, setting);
      this.registrySetting = setting;
   }

   @Override
   public void render(PoseStack poseStack, double mouseX, double mouseY) {
      if (!this.isUnavailable()) {
         super.render(poseStack, mouseX, mouseY);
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
         String selectionCount = "[%d]"
            .formatted((this.setting.getValue()).size());
         float textY = this.panel
               .getY()
            + this.getTextYOffset()
            - this.getHoverAnimationValue()
            + this.yOffset;
         FontRenderer.INSTANCE
            .drawWithShadow(
               poseStack,
               settingName,
               this.panel
                     .getX()
                  + (GuiStyle.isFullLiquid() ? 8 : 4),
               textY,
               (GuiStyle.isFullLiquid() ? FullLiquidStyle.TEXT_SETTING : this.getUiModule().textColorSetting.getValue())
            );
         FontRenderer.INSTANCE
            .drawWithShadow(
               poseStack,
               selectionCount,
               this.panel
                        .getX()
                     + this.panel
                        .getWidth()
                  - FontRenderer.INSTANCE
                     .getWidth(selectionCount)
                  - (GuiStyle.isFullLiquid() ? 8.0F : 2.5F),
               textY,
               (GuiStyle.isFullLiquid() ? FullLiquidStyle.TEXT_SETTING : this.getUiModule().textColorSetting.getValue())
            );
      }
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (!this.isUnavailable()) {
         super.mouseClicked(mouseX, mouseY, button);
         if (this.isMouseOver(mouseX, mouseY) && (button == 0 || button == 1)) {
            if (GuiStyle.isFullLiquid()) {
               FullLiquidSounds.play(FullLiquidSounds.Sound.CLICK);
            }
            new RegistrySetScreen<>(
                  ClientAccess.mc().screen,
                  this.registrySetting
               )
               .open();
         }
      }
   }

}
