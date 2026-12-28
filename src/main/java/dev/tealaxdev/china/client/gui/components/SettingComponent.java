package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;

import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.gui.CloseState;
import dev.tealaxdev.china.client.render.text.LanguageTable;
import dev.tealaxdev.china.client.gui.components.EnumSettingComponent;
import dev.tealaxdev.china.client.utils.FloatAnimation;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.gui.ScissorStack;
import dev.tealaxdev.china.client.gui.components.ModuleComponent;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.gui.screens.ClickGuiScreen;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.vertex.PoseStack;

public abstract class SettingComponent<T> extends AbstractComponent {
   protected final FloatAnimation textScrollAnimation = new FloatAnimation();
   protected final CloseState parentCloseState;
   protected final Setting<T> setting;
   private boolean wasHoveredForTextScroll;
   private long textScrollHoverStartedAtMillis;
   public boolean editing;

   @Override
   public int getHeight() {
      if (!this.setting.isVisible()) {
         return 0;
      }
      return GuiStyle.isFullLiquid() ? this.getBaseHeight() + FullLiquidStyle.ROW_GAP : this.getBaseHeight();
   }

   public boolean isUnavailable() {
      boolean unavailable = !this.setting
            .isVisible()
         || this.parentCloseState.isClosed();
      if (unavailable) {
         this.setting.expanded = false;
      }

      return unavailable;
   }

   public Setting<T> getSetting() {
      return this.setting;
   }

   protected ClickGuiScreen getClickGui() {
      return ClientContext.getClickGui();
   }

   public CloseState getParentCloseState() {
      return this.parentCloseState;
   }

   public SettingComponent(Panel panel, Setting<T> setting) {
      this(panel, () -> false, setting);
   }

   public SettingComponent(Panel panel, CloseState parentCloseState, Setting<T> setting) {
      super(panel, 0);
      this.parentCloseState = parentCloseState;
      this.setting = setting;
   }

   @Override
   public void resetViewState() {
      this.editing = false;
      this.setting.expanded = false;
      this.textScrollAnimation.setValue(0.0F);
      this.wasHoveredForTextScroll = false;
   }

   private void updateTextScroll(float textWidth) {
      if (textWidth
         <= this.panel
               .getWidth()
            - (4)) {
         this.textScrollAnimation
            .setValue(
               0.0F
            );
         // Drop the hover latch too: keeping a stale true made the scroll
         // start immediately (instead of after the 750 ms delay) the next
         // time the text overflowed while hovered.
         this.wasHoveredForTextScroll = false;
      } else {
         if (this.hovered) {
            if (!this.wasHoveredForTextScroll) {
               this.textScrollHoverStartedAtMillis = System.currentTimeMillis();
            }

            if (System.currentTimeMillis() > this.textScrollHoverStartedAtMillis + 750L) {
               this.textScrollAnimation
                  .setTarget(
                     textWidth
                        - (
                           this.panel
                                 .getWidth()
                              - (4)
                        ),
                     500L
                  );
            }
         } else {
            this.textScrollAnimation
               .setTarget(0.0F, 500L);
         }

         this.wasHoveredForTextScroll = this.hovered;
      }
   }

   protected void renderWithTextScroll(
      PoseStack poseStack, String text, Runnable renderer
   ) {
      poseStack.pushPose();
      this.updateTextScroll(
         FontRenderer.INSTANCE
            .getWidth(text)
      );
      float scrollOffset = -this.textScrollAnimation
         .getValue();
      boolean scissorRequired = scrollOffset != 0.0F && !(this instanceof EnumSettingComponent<?>)
         && this.parentCloseState instanceof ModuleComponent;
      if (scissorRequired) {
         ModuleComponent parentModule = (ModuleComponent)this.parentCloseState;
         GuiDrawUtils.flush();
         ScissorStack.pushIntersection(
            this.panel
                  .getX()
               + this.getHorizontalPadding(),
            this.panel
                  .getY()
               + parentModule.getYOffset(),
            this.panel
                  .getWidth()
               - this.getHorizontalPadding(),
            parentModule.getHeight()
         );
      }

      poseStack.translate(scrollOffset, 0.0F, 0.0F);
      try {
         renderer.run();
      } finally {
         if (scissorRequired) {
            GuiDrawUtils.flush();
            ScissorStack.pop();
         }
         poseStack.popPose();
      }
   }

   @Override
   public void render(PoseStack poseStack, double mouseX, double mouseY) {
      if (this.getUiModule().descriptionsSetting.getValue()
         && this.getUiModule().settingsSetting.getValue()
         && this.isMouseOver(mouseX, mouseY)
         && this.parentCloseState instanceof ModuleComponent parentModule) {
         String moduleConfigName = parentModule.getModule()
            .getConfigName();
         String settingConfigName = this.setting.getConfigName();
         LanguageTable translations = ClientContext.languageTable;
         String description = translations.getTranslation(
            "descriptions.settings.%s.%s".formatted(moduleConfigName, settingConfigName));
         if (description != null) {
            ClientContext.getClickGui()
               .setTooltipText(
                  description
               );
         }
      }

      if (GuiStyle.isFuturePlus() && !this.isUnavailable()) {
         float rowX = this.panel.getX();
         float rowY = this.panel.getY() + this.yOffset;
         GuiDrawUtils.fillRect(
            poseStack,
            rowX + 1.0F,
            rowY + 0.5F,
            rowX + this.panel.getWidth() - 1.0F,
            rowY + this.getHeight() - 0.5F,
            GuiStyle.FUTURE_SUB
         );
         GuiDrawUtils.fillRect(
            poseStack,
            rowX + 1.0F,
            rowY + 0.5F,
            rowX + 2.0F,
            rowY + this.getHeight() - 0.5F,
            GuiStyle.FUTURE_ACCENT
         );
      }
      if (GuiStyle.isFullLiquid() && !this.isUnavailable()) {
         float liquidX = this.panel.getX();
         float liquidY = this.panel.getY() + this.yOffset;
         GuiDrawUtils.fillRoundedRect(
            poseStack,
            liquidX + 4.0F,
            liquidY,
            liquidX + this.panel.getWidth() - 4.0F,
            liquidY + this.getBaseHeight(),
            4.0F,
            FullLiquidStyle.SETTING_BOX.hashCode()
         );
      }
      super.render(poseStack, mouseX, mouseY);
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (!this.isUnavailable()) {
         super.mouseClicked(mouseX, mouseY, button);
      }
   }

}
