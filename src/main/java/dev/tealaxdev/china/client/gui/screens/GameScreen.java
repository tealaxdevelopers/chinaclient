package dev.tealaxdev.china.client.gui.screens;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.gui.panels.GamePanel;
import dev.tealaxdev.china.client.modules.client.GamesModule;
import dev.tealaxdev.china.client.modules.client.MinesweeperModule;
import dev.tealaxdev.china.client.render.GuiScaleUtils;
import dev.tealaxdev.china.client.settings.options.GameType;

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
   private int lastPanelHeight = -1;
   private float baseGuiScale = 1.0F;

   public GameScreen() {
      this(GameType.TETRIS);
   }

   public GameScreen(GameType initialGame) {
      this.gamePanel.setInitiallyExpanded();
      this.gamePanel.updateLayout();
      this.getPanels().add(this.gamePanel);
      if (initialGame != null && initialGame != GameType.TETRIS) {
         this.gamePanel.switchGame(initialGame);
      }
   }

   @Override
   protected void init() {
      super.init();
      this.baseGuiScale = this.guiScale;
      this.applyFitScale();
      this.centerGamePanel();
   }

   /**
    * Minesweeper cells are 2.5x bigger (20 px). Shrink the GUI scale when the
    * panel would not fit the window, so every difficulty stays on screen.
    */
   private void applyFitScale() {
      this.gamePanel.updateLayout();
      double multiplier = Math.max(
         GuiScaleUtils.calculateScaleMultiplier(this.baseGuiScale), 1.0E-4D
      );
      double logicalWidth = ClientAccess.mc().getWindow().getGuiScaledWidth() / multiplier;
      double logicalHeight = ClientAccess.mc().getWindow().getGuiScaledHeight() / multiplier;
      float fit = this.baseGuiScale;
      if (this.gamePanel.getWidth() + 4 > logicalWidth
         || this.gamePanel.getHeight() + 4 > logicalHeight) {
         float widthFit = (float)(
            logicalWidth * this.baseGuiScale / (this.gamePanel.getWidth() + 4.0)
         );
         float heightFit = (float)(
            logicalHeight * this.baseGuiScale / (this.gamePanel.getHeight() + 4.0)
         );
         fit = Math.min(this.baseGuiScale, Math.min(widthFit, heightFit));
      }
      this.guiScale = Math.max(0.2F, fit);
   }

   private void centerGamePanel() {
      this.gamePanel.updateLayout();
      int panelWidth = this.gamePanel.getWidth();
      int panelHeight = this.gamePanel.getHeight();
      double multiplier = Math.max(
         GuiScaleUtils.calculateScaleMultiplier(this.guiScale), 1.0E-4D
      );
      int screenWidth = (int)(
         ClientAccess.mc().getWindow().getGuiScaledWidth() / multiplier
      );
      int screenHeight = (int)(
         ClientAccess.mc().getWindow().getGuiScaledHeight() / multiplier
      );
      this.gamePanel.setX(Math.max(0, (screenWidth - panelWidth) / 2));
      this.gamePanel.setY(Math.max(0, (screenHeight - panelHeight) / 2));
      this.lastPanelWidth = panelWidth;
      this.lastPanelHeight = panelHeight;
   }

   @Override
   public void renderContents(
//#if MC_1_21_11
      GuiGraphics graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
//#else
      GuiGraphicsExtractor graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
//#endif
   ) {
      // Switching the game or difficulty changes the panel size.
      this.gamePanel.updateLayout();
      if (this.gamePanel.getWidth() != this.lastPanelWidth
         || this.gamePanel.getHeight() != this.lastPanelHeight) {
         this.guiScale = this.baseGuiScale;
         this.applyFitScale();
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
      this.disableMenuModules();
   }

   @Override
   public void removed() {
      super.removed();
      GamesModule gamesModule = GamesModule.INSTANCE;
      if ((gamesModule != null && gamesModule.isToggled())
         || (MinesweeperModule.INSTANCE != null && MinesweeperModule.INSTANCE.isToggled())) {
         this.dismissed = true;
         this.disableMenuModules();
      }
   }

   private void disableMenuModules() {
      GamesModule gamesModule = GamesModule.INSTANCE;
      if (gamesModule != null && gamesModule.isToggled()) {
         gamesModule.disable();
      }
      MinesweeperModule minesweeperModule = MinesweeperModule.INSTANCE;
      if (minesweeperModule != null && minesweeperModule.isToggled()) {
         minesweeperModule.disable();
      }
   }
}
