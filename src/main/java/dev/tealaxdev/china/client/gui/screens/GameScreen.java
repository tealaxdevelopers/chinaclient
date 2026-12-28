package dev.tealaxdev.china.client.gui.screens;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.gui.panels.GamePanel;
import dev.tealaxdev.china.client.modules.client.GamesModule;
import dev.tealaxdev.china.client.render.GuiScaleUtils;

import com.mojang.blaze3d.vertex.PoseStack;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.screens.Screen;

/**
 * Separate games GUI. It extends ClientScreen, so the backdrop, blur, glass,
 * panel colors and sounds follow the current GUI style.
 */
public final class GameScreen extends ClientScreen {
   private final GamePanel gamePanel = new GamePanel();
   private boolean dismissed;
   private int lastPanelWidth = -1;

   public GameScreen() {
      this.gamePanel.setInitiallyExpanded();
      this.gamePanel.updateLayout();
      this.getPanels().add(this.gamePanel);
   }

   @Override
   protected void init() {
      super.init();
      this.centerGamePanel();
   }

   private void centerGamePanel() {
      this.gamePanel.updateLayout();
      int panelWidth = this.gamePanel.getWidth();
      int panelHeight = this.gamePanel.getHeight();
      int screenWidth = GuiScaleUtils.getScaledWidth();
      int screenHeight = GuiScaleUtils.getScaledHeight();
      this.gamePanel.setX(Math.max(0, (screenWidth - panelWidth) / 2));
      this.gamePanel.setY(Math.max(0, (screenHeight - panelHeight) / 2));
      this.lastPanelWidth = panelWidth;
   }

   @Override
   public void renderContents(
//#if MC_1_21_11
      GuiGraphics graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
//#else
      GuiGraphicsExtractor graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
//#endif
   ) {
      // Switching the game changes the panel width (Minesweeper is wider).
      if (this.gamePanel.getWidth() != this.lastPanelWidth) {
         this.centerGamePanel();
      }
   }

   /** Called by the module when it turns off: leaves the screen without recursion. */
   public void dismissFromModule() {
      if (this.dismissed) {
         return;
      }
      this.dismissed = true;
      Screen parent = this.getParentScreen();
      this.setParentScreen(null);
      if (ClientAccess.mc().screen == this) {
         ClientAccess.mc().setScreen(parent);
      }
   }

   @Override
   public void closeWithTransition() {
      if (this.dismissed) {
         return;
      }
      this.dismissed = true;
      Screen parent = this.getParentScreen();
      this.setParentScreen(null);
      if (ClientAccess.mc().screen == this) {
         ClientAccess.mc().setScreen(parent);
      }
      GamesModule module = GamesModule.INSTANCE;
      if (module != null && module.isToggled()) {
         module.disable();
      }
   }

   @Override
   public void removed() {
      super.removed();
      GamesModule module = GamesModule.INSTANCE;
      if (module != null && module.isToggled()) {
         this.dismissed = true;
         module.disable();
      }
   }
}
