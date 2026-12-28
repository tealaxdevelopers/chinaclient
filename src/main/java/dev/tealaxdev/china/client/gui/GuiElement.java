package dev.tealaxdev.china.client.gui;

import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.modules.client.UIModule;

import com.mojang.blaze3d.vertex.PoseStack;

public interface GuiElement {
   default UIModule getUiModule() {
      return UIModule.INSTANCE;
   }

   default int getBaseHeight() {
      if (GuiStyle.isFullLiquid()) {
         return FullLiquidStyle.ROW_HEIGHT;
      }
      return UIModule.INSTANCE.styleSetting.getValue().getHeightPadding()
         + FontRenderer.INSTANCE.getHeight();
   }

   default int getYOffset() {
      return 0;
   }

   default void setYOffset(int yOffset) {
   }

   default float getTextYOffset() {
      return (this.getBaseHeight() - FontRenderer.INSTANCE.getHeight() + 1) / 2.0F;
   }

   default int getHeight() {
      return this.getBaseHeight();
   }

   default void keyPressed(int keyCode) {
   }

   default void init() {
   }

   default void resetViewState() {
   }

   default void render(PoseStack stack, double mouseX, double mouseY) {
   }

   default void mouseClicked(double mouseX, double mouseY, int button) {
   }

   default boolean isMouseOver(double mouseX, double mouseY) {
      return false;
   }

   default void update(double mouseX, double mouseY) {
   }

   /**
    * Handles a scroll wheel event.
    *
    * @return true when this element consumed the scroll, so ancestors must not
    *         scroll as well
    */
   default boolean mouseScrolled(double mouseX, double mouseY, double amount) {
      return false;
   }

   default void mouseReleased(double mouseX, double mouseY, int button) {
   }

   default void charTyped(char character) {
   }
}
