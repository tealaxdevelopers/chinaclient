package dev.tealaxdev.china.client.gui.panels;

import dev.tealaxdev.china.client.gui.components.GridGameComponent;
import dev.tealaxdev.china.client.gui.components.SnakeGameComponent;
import dev.tealaxdev.china.client.gui.components.TetrisGameComponent;
import dev.tealaxdev.china.client.gui.components.MinesweeperGameComponent;
import dev.tealaxdev.china.client.gui.components.ButtonComponent;
import dev.tealaxdev.china.client.settings.options.GameType;
import dev.tealaxdev.china.client.settings.options.MinesweeperDifficulty;

import com.mojang.blaze3d.vertex.PoseStack;

public class GamePanel extends Panel {
   private GridGameComponent game = new TetrisGameComponent(this, 0);
   private GameType gameType = GameType.TETRIS;
   private boolean gameReplacementPending;

   public GamePanel() {
      super("Game");
      this.expansionAnimation
         .setValue(false);
      this.setExpanded(
         false
      );
      this.disableHeightLimit();
      this.registerChild(
         this.game
      );
      this.registerChild(
         new ButtonComponent(this, () -> this.gameType.getName()) {
            @Override
            public void mouseClicked(double mouseX, double mouseY, int button) {
               super.mouseClicked(mouseX, mouseY, button);
               if (this.isMouseOver(mouseX, mouseY) && button == 0) {
                  GamePanel.this.switchGame(
                     GameType.values()[(
                           GamePanel.this.gameType.ordinal()
                              + 1
                        )
                        % GameType.values().length]
                  );
               }
            }

         }
      );
   }

   /** Opens the panel at full size, used when it is the only panel on GameScreen. */
   public void setInitiallyExpanded() {
      this.setExpanded(true);
      this.expansionAnimation.setValue(1.0F);
   }

   public void switchGame(GameType gameType) {
      GridGameComponent game = switch (gameType) {
         case TETRIS -> new TetrisGameComponent(this, 0);
         case SNAKE -> new SnakeGameComponent(this, 0);
         case MINESWEEPER -> new MinesweeperGameComponent(this, MinesweeperDifficulty.EASY);
         default -> throw new MatchException(null, null);
      };
      this.switchGame(gameType, game);
   }

   public void switchGame(GameType gameType, GridGameComponent game) {
      this.gameType = gameType;
      this.game = game;
      this.gameReplacementPending = true;
   }

   @Override
   public void render(PoseStack matrices, double mouseX, double mouseY) {
      super.render(matrices, mouseX, mouseY);
      if (this.gameReplacementPending) {
         synchronized (this.children) {
            this.children
               .set(0, this.game);
         }

         this.gameReplacementPending = false;
         // Lay the replacement out in the same frame instead of the next one:
         // otherwise it renders one frame at the stale yOffset (over the
         // header).
         this.updateLayout();
      }
   }

   @Override
   public int getWidth() {
      return this.game instanceof MinesweeperGameComponent minesweeper
         ? minesweeper.getPreferredWidth()
         : 110;
   }

}
