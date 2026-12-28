package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.gui.panels.GamePanel;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.settings.options.GameType;
import dev.tealaxdev.china.client.settings.options.MinesweeperDifficulty;
import dev.tealaxdev.china.client.utils.math.FloatBounds;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.concurrent.ThreadLocalRandom;

public class MinesweeperGameComponent extends GridGameComponent {
   /** Old cells were 8 px; 20 px makes the game 2.5x bigger. */
   private static final int CELL_SIZE = 20;
   private static final float HEADER_TEXT_SCALE = 2.0F;
   private static final float NUMBER_TEXT_SCALE = 1.75F;
   private static final float WIN_TEXT_SCALE = 1.75F;
   private final MinesweeperDifficulty difficulty;
   private MinesweeperCell[][] board = new MinesweeperCell[this.gridRows
      - 1][this.gridColumns];
   private boolean boardGenerated = false;
   private boolean won = false;
   // -1 means "no reset scheduled". Starting at 0 made isResetPending() true
   // for the first second, which swallowed every click until the first tick.
   private long resetAtMillis = -1L;
   private int score = 0;
   private int flagCount = 0;

   public MinesweeperGameComponent(Panel panel, MinesweeperDifficulty difficulty) {
      super(
         panel,
         0,
         difficulty.getColumns(),
         difficulty.getRows()
      );
      this.difficulty = difficulty;
      // Fill the board right away: renderBoard() draws every cell and the
      // array is all nulls until the first reset/generation.
      this.resetBoard();
   }

   @Override
   protected void tickGame() {
      if (this.resetAtMillis >= 0L
         && System.currentTimeMillis() > this.resetAtMillis) {
         this.resetBoard();
      }

      if (!this.isResetPending()
         && this.boardGenerated) {
         this.score = Math.max(
            this.score - 1, 0
         );
      }
   }

   @Override
   public void render(PoseStack poseStack, double mouseX, double mouseY) {
      super.render(poseStack, mouseX, mouseY);
      this.renderHeader(poseStack);
      this.renderBoard(poseStack, mouseX, mouseY);
      if (this.won) {
         this.renderWinOverlay(poseStack);
      }
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      super.mouseClicked(mouseX, mouseY, button);
      if (this.isHeaderHovered(mouseX, mouseY)) {
         MinesweeperDifficulty nextDifficulty = MinesweeperDifficulty.values()[(
               this.difficulty.ordinal() + 1
            )
            % MinesweeperDifficulty.values().length];
         ((GamePanel)this.getPanel())
            .switchGame(
               GameType.MINESWEEPER,
               new MinesweeperGameComponent(this.getPanel(), nextDifficulty)
            );
         return;
      }
      if (this.isResetPending()) {
         return;
      }
      for (int column = 0;
         column
            < this.gridColumns;
         column++
      ) {
         for (int displayRow = 1;
            displayRow
               < this.gridRows;
            displayRow++
         ) {
            if (this.isCellHovered(column, displayRow, mouseX, mouseY)) {
               if (!this.boardGenerated) {
                  this.generateBoard(displayRow - 1, column);
               }

               if (button == 0) {
                  this.openCell(displayRow - 1, column);
               } else if (button == 1) {
                  this.toggleFlag(displayRow - 1, column);
               }
            }
         }
      }

      if (button == 0
         && this.hasWon()
         && !this.isResetPending()) {
         this.resetAtMillis = System.currentTimeMillis() + 3000L;
         this.won = true;
      }
   }

   @Override
   protected int getTickDelayMillis() {
      return 1000;
   }

   @Override
   public int getHeight() {
      return CELL_SIZE * this.gridRows;
   }

   @Override
   public int getCellWidth() {
      return CELL_SIZE;
   }

   @Override
   public int getCellHeight() {
      return CELL_SIZE;
   }

   public int getPreferredWidth() {
      return CELL_SIZE * this.gridColumns;
   }

   private void renderHeader(PoseStack poseStack) {
      boolean fullLiquid = GuiStyle.isFullLiquid();
      Color textColor = fullLiquid ? FullLiquidStyle.TEXT_TITLE : Color.white;
      float headerTop = this.getPanel().getY() + this.yOffset;
      float textY = headerTop
         + (this.getCellHeight() - FontRenderer.INSTANCE.getHeight() * HEADER_TEXT_SCALE) / 2.0F;
      FontRenderer.INSTANCE
         .drawWithShadow(
            poseStack,
            String.valueOf(this.score),
            this.getPanel().getX() + 2.0F,
            textY,
            HEADER_TEXT_SCALE,
            textColor
         );
      String remainingMines = String.valueOf(
         this.difficulty.getMineCount() - this.flagCount
      );
      float textWidth = FontRenderer.INSTANCE.getWidth(remainingMines) * HEADER_TEXT_SCALE;
      FontRenderer.INSTANCE
         .drawWithShadow(
            poseStack,
            remainingMines,
            this.getPanel().getX()
               + this.getPanel().getWidth()
               - textWidth
               - this.getCellWidth(),
            textY,
            HEADER_TEXT_SCALE,
            textColor
         );
      String difficultyName = this.difficulty.getName();
      textWidth = FontRenderer.INSTANCE.getWidth(difficultyName) * HEADER_TEXT_SCALE;
      FontRenderer.INSTANCE
         .drawWithShadow(
            poseStack,
            difficultyName,
            this.getPanel().getX()
               + this.getPanel().getWidth() / 2.0F
               - textWidth / 2.0F,
            textY,
            HEADER_TEXT_SCALE,
            textColor
         );
      FloatBounds flagBounds = this.getCellBounds(this.gridColumns - 1, 0);
      float flagSize = Math.min(
         flagBounds.maxX() - flagBounds.minX(),
         flagBounds.maxY() - flagBounds.minY()
      );
      this.drawFlagIcon(
         poseStack,
         flagBounds.minX(),
         flagBounds.minY(),
         flagSize,
         GuiStyle.accentSolid(),
         fullLiquid
      );
   }

   private void renderBoard(PoseStack poseStack, double mouseX, double mouseY) {
      boolean fullLiquid = GuiStyle.isFullLiquid();
      Color accent = GuiStyle.accentSolid();
      // Normal styles use the current GUI style colors. Full Liquid draws its
      // own rounded glass cells with custom icons.
      Color coveredColor = fullLiquid
         ? NewCellColors.COVERED
         : ColorUtils.withAlpha(accent, 0.35F);
      Color hoverColor = fullLiquid
         ? FullLiquidStyle.lerp(coveredColor, accent, 0.35F)
         : ColorUtils.withAlpha(accent, 0.65F);
      Color openColor = fullLiquid ? NewCellColors.OPEN : NewCellColors.OPEN_NORMAL;
      Color bombColor = fullLiquid ? FullLiquidStyle.TEXT_TITLE : accent;

      for (int column = 0; column < this.gridColumns; column++) {
         for (int displayRow = 1; displayRow < this.gridRows; displayRow++) {
            MinesweeperCell cell = this.board[displayRow - 1][column];
            FloatBounds bounds = this.getCellBounds(column, displayRow);
            float left = bounds.minX();
            float top = bounds.minY();
            float right = bounds.maxX();
            float bottom = bounds.maxY();
            float size = Math.min(right - left, bottom - top);
            boolean hovered = !this.won
               && !this.isResetPending()
               && this.isCellHovered(column, displayRow, mouseX, mouseY);
            boolean covered = cell.state == MinesweeperCellState.COVERED
               || cell.state == MinesweeperCellState.FLAGGED;
            Color background;
            if (covered) {
               background = hovered ? hoverColor : coveredColor;
            } else if (cell.state == MinesweeperCellState.BLOWN) {
               background = ColorUtils.withAlpha(accent, 0.6F);
            } else {
               background = openColor;
            }

            if (fullLiquid) {
               GuiDrawUtils.fillRoundedRect(
                  poseStack, left + 1.0F, top + 1.0F, right - 1.0F, bottom - 1.0F, 5.0F, background.hashCode()
               );
            } else {
               GuiDrawUtils.fillRect(
                  poseStack, left + 0.5F, top + 0.5F, right - 0.5F, bottom - 0.5F, background
               );
            }

            if (covered) {
               if (cell.state == MinesweeperCellState.FLAGGED) {
                  this.drawFlagIcon(poseStack, left, top, size, accent, fullLiquid);
               }
               continue;
            }
            if (cell.state == MinesweeperCellState.BLOWN) {
               this.drawBombIcon(poseStack, left, top, size, FullLiquidStyle.TEXT_TITLE, fullLiquid);
               continue;
            }
            if (cell.content == MinesweeperCellContent.BOMB) {
               this.drawBombIcon(poseStack, left, top, size, bombColor, fullLiquid);
            } else if (cell.content != MinesweeperCellContent.NUMBER_0) {
               this.drawNumber(poseStack, cell.content.ordinal() - 1, left, top, size, accent);
            }
         }
      }
   }

   private void drawNumber(
      PoseStack poseStack, int number, float left, float top, float size, Color color
   ) {
      String text = String.valueOf(number);
      float textWidth = FontRenderer.INSTANCE.getWidth(text) * NUMBER_TEXT_SCALE;
      float textHeight = FontRenderer.INSTANCE.getHeight() * NUMBER_TEXT_SCALE;
      FontRenderer.INSTANCE
         .drawWithShadow(
            poseStack,
            text,
            left + (size - textWidth) / 2.0F,
            top + (size - textHeight) / 2.0F,
            NUMBER_TEXT_SCALE,
            color
         );
   }

   private void drawFlagIcon(
      PoseStack poseStack, float left, float top, float size, Color color, boolean fullLiquid
   ) {
      float centerX = left + size / 2.0F;
      float poleLeft = centerX - size * 0.05F;
      float poleRight = centerX + size * 0.05F;
      float poleTop = top + size * 0.20F;
      float poleBottom = top + size * 0.78F;
      float baseLeft = centerX - size * 0.20F;
      float baseRight = centerX + size * 0.26F;
      float baseBottom = poleBottom + size * 0.08F;
      if (fullLiquid) {
         // Full Liquid: rounded pole, rounded base and a curved flag cloth.
         GuiDrawUtils.fillRoundedRect(
            poseStack, poleLeft, poleTop, poleRight, poleBottom, 1.5F, color.hashCode()
         );
         GuiDrawUtils.fillRoundedRect(
            poseStack, baseLeft, poleBottom - 1.0F, baseRight, baseBottom, 1.5F, color.hashCode()
         );
      } else {
         GuiDrawUtils.fillRect(poseStack, poleLeft, poleTop, poleRight, poleBottom, color);
         GuiDrawUtils.fillRect(poseStack, baseLeft, poleBottom - 1.0F, baseRight, baseBottom, color);
      }
      GuiDrawUtils.fillTriangle(
         poseStack,
         poleRight, poleTop,
         poleRight, poleTop + size * 0.30F,
         centerX + size * 0.30F, poleTop + size * 0.15F,
         color.hashCode(), color.hashCode(), color.hashCode()
      );
   }

   private void drawBombIcon(
      PoseStack poseStack, float left, float top, float size, Color body, boolean fullLiquid
   ) {
      float centerX = left + size / 2.0F;
      float centerY = top + size * 0.56F;
      float radius = size * 0.26F;
      float fuseLeft = centerX + radius * 0.35F;
      float fuseTop = centerY - radius * 1.55F;
      float fuseRight = centerX + radius * 0.75F;
      float fuseBottom = centerY - radius * 0.55F;
      GuiDrawUtils.fillCircle(poseStack, centerX, centerY, radius, body.hashCode());
      if (fullLiquid) {
         // Full Liquid: rounded fuse with a bright spark and a glass highlight.
         GuiDrawUtils.fillRoundedRect(
            poseStack, fuseLeft, fuseTop, fuseRight, fuseBottom, 2.0F, body.hashCode()
         );
         GuiDrawUtils.fillCircle(
            poseStack,
            fuseRight + radius * 0.45F,
            fuseTop - radius * 0.10F,
            radius * 0.22F,
            GuiStyle.accentSolid().hashCode()
         );
      } else {
         GuiDrawUtils.fillRect(poseStack, fuseLeft, fuseTop, fuseRight, fuseBottom, body);
      }
      Color highlight = fullLiquid
         ? NewCellColors.BOMB_HIGHLIGHT
         : ColorUtils.withAlpha(Color.white, 0.65F);
      GuiDrawUtils.fillCircle(
         poseStack,
         centerX - radius * 0.35F,
         centerY - radius * 0.35F,
         radius * 0.26F,
         highlight.hashCode()
      );
   }

   private void renderWinOverlay(PoseStack poseStack) {
      Color textColor = GuiStyle.isFullLiquid() ? FullLiquidStyle.TEXT_TITLE : Color.white;
      String[] lines = new String[2];
      lines[0] = "You done it!";
      lines[1] = "Score " + this.score;
      float lineHeight = FontRenderer.INSTANCE.getHeight() * WIN_TEXT_SCALE + 2.0F;
      float startY = this.yOffset
         + (this.getHeight() - lineHeight * lines.length) / 2.0F;
      for (int lineIndex = 0; lineIndex < lines.length; lineIndex++) {
         String line = lines[lineIndex];
         float textWidth = FontRenderer.INSTANCE.getWidth(line) * WIN_TEXT_SCALE;
         FontRenderer.INSTANCE
            .drawWithShadow(
               poseStack,
               line,
               this.getPanel().getX()
                  + (this.getPanel().getWidth() - textWidth) / 2.0F,
               this.getPanel().getY() + startY + lineIndex * lineHeight,
               WIN_TEXT_SCALE,
               textColor
            );
      }
   }

   private void resetBoard() {
      this.board = new MinesweeperCell[this.gridRows
         - 1][this.gridColumns];

      for (int column = 0;
         column
            < this.gridColumns;
         column++
      ) {
         for (int row = 0;
            row
               < this.gridRows
                  - 1;
            row++
         ) {
            this.board[row][column] = new MinesweeperCell(
               MinesweeperCellContent.NUMBER_0
            );
         }
      }

      this.boardGenerated = false;
      this.resetAtMillis = -1L;
      this.flagCount = 0;
      this.won = false;
      this.score = this.difficulty
         .getInitialScore();
   }

   private void generateBoard(int firstRow, int firstColumn) {
      this.board = new MinesweeperCell[this.gridRows
         - 1][this.gridColumns];
      HashSet<Integer> minePositions = new HashSet<>();
      int cellCount = (
            this.gridRows
               - 1
         )
         * this.gridColumns;

      int mineCount = Math.min(this.difficulty.getMineCount(), cellCount);
      // Bounded random placement: with a mine count close to the cell count the
      // first-click neighborhood rejects almost every roll and the old
      // unbounded loop froze the client.
      int attemptsLeft = cellCount * 4;
      while (minePositions.size() < mineCount && attemptsLeft-- > 0) {
         int position = ThreadLocalRandom.current().nextInt(cellCount);
         if (!this.isInFirstClickNeighborhood(firstRow, firstColumn, position)) {
            minePositions.add(position);
         }
      }
      if (minePositions.size() < mineCount) {
         // Deterministic fallback: random retries kept landing in the safe
         // neighborhood, so fill the rest with a linear scan.
         for (int position = 0; position < cellCount && minePositions.size() < mineCount; position++) {
            if (!this.isInFirstClickNeighborhood(firstRow, firstColumn, position)) {
               minePositions.add(position);
            }
         }
      }

      for (int column = 0;
         column
            < this.gridColumns;
         column++
      ) {
         for (int row = 0;
            row
               < this.gridRows
                  - 1;
            row++
         ) {
            int position = row
                  * this.gridColumns
               + column;
            if (minePositions.contains(position)) {
               this.board[row][column] = new MinesweeperCell(
                  MinesweeperCellContent.BOMB
               );
            } else {
               this.board[row][column] = new MinesweeperCell(
                  MinesweeperCellContent.NUMBER_0
               );
            }

            this.board[row][column].state = MinesweeperCellState.COVERED;
         }
      }

      for (int numberRow = 0;
         numberRow
            < this.gridRows
               - 1;
         numberRow++
      ) {
         for (int numberColumn = 0;
            numberColumn
               < this.gridColumns;
            numberColumn++
         ) {
            if (this.board[numberRow][numberColumn].content
               != MinesweeperCellContent.BOMB) {
               int adjacentMines = this.countAdjacentMines(numberRow, numberColumn);
               this.board[numberRow][numberColumn].content = MinesweeperCellContent.fromAdjacentMines(
                  adjacentMines
               );
            }
         }
      }

      this.boardGenerated = true;
   }

   void toggleFlag(int row, int column) {
      MinesweeperCell cell = this.board[row][column];
      if (cell.state == MinesweeperCellState.OPEN) {
         return;
      }
      if (cell.state == MinesweeperCellState.FLAGGED) {
         cell.state = MinesweeperCellState.COVERED;
         this.flagCount--;
      } else if (cell.state == MinesweeperCellState.COVERED
         && this.flagCount
            < this.difficulty
               .getMineCount()) {
         cell.state = MinesweeperCellState.FLAGGED;
         this.flagCount++;
      }
   }

   void openCell(int row, int column) {
      MinesweeperCell cell = this.board[row][column];
      if (cell.state == MinesweeperCellState.OPEN) {
         // Chording is only safe when the flags around this number match its
         // count; opening neighbors unconditionally loses the game on a plain
         // second click.
         if (this.countAdjacentFlags(row, column) == this.countAdjacentMines(row, column)) {
            this.openNeighbors(row, column);
         }
         return;
      }
      if (cell.state != MinesweeperCellState.COVERED) {
         return;
      }
      if (cell.content == MinesweeperCellContent.BOMB) {
         this.loseGame(cell);
      } else {
         if (cell.content == MinesweeperCellContent.NUMBER_0) {
            this.openEmptyRegion(row, column);
         }

         cell.state = MinesweeperCellState.OPEN;
      }
   }

   void openNeighbors(int row, int column) {
      int rowCount = this.board.length;
      int columnCount = this.board[0].length;

      for (int rowOffset = -1; rowOffset <= 1; rowOffset++) {
         for (int columnOffset = -1; columnOffset <= 1; columnOffset++) {
            int neighborRow = row + rowOffset;
            int neighborColumn = column + columnOffset;
            if (neighborRow >= 0 && neighborRow < rowCount && neighborColumn >= 0 && neighborColumn < columnCount) {
               MinesweeperCell neighbor = this.board[neighborRow][neighborColumn];
               if (neighbor.state == MinesweeperCellState.COVERED) {
                  this.openCell(neighborRow, neighborColumn);
               }
            }
         }
      }
   }

   void loseGame(MinesweeperCell explodedCell) {
      for (MinesweeperCell[] row : this.board) {
         for (MinesweeperCell cell : row) {
            if (cell.content == MinesweeperCellContent.BOMB) {
               cell.state = MinesweeperCellState.OPEN;
            }
         }
      }

      explodedCell.state = MinesweeperCellState.BLOWN;
      this.resetAtMillis = System.currentTimeMillis() + 2000L;
      this.score = 0;
   }

   private void openEmptyRegion(int row, int column) {
      int rowCount = this.board.length;
      int columnCount = this.board[0].length;
      ArrayDeque<int[]> pendingCells = new ArrayDeque<>();
      int[] coordinates = {row, column};
      pendingCells.add(coordinates);

      while (!pendingCells.isEmpty()) {
         int[] position = pendingCells.remove();
         int currentRow = position[0];
         int currentColumn = position[1];
         if (this.board[currentRow][currentColumn].state == MinesweeperCellState.OPEN) {
            continue;
         }
         this.board[currentRow][currentColumn].state = MinesweeperCellState.OPEN;
         if (this.board[currentRow][currentColumn].content
            == MinesweeperCellContent.NUMBER_0) {
            for (int rowOffset = -1; rowOffset <= 1; rowOffset++) {
               for (int columnOffset = -1; columnOffset <= 1; columnOffset++) {
                  if (rowOffset != 0 || columnOffset != 0) {
                     int neighborRow = currentRow + rowOffset;
                     int neighborColumn = currentColumn + columnOffset;
                     if (neighborRow >= 0
                        && neighborRow < rowCount
                        && neighborColumn >= 0
                        && neighborColumn < columnCount
                        && this.board[neighborRow][neighborColumn].state
                           != MinesweeperCellState.FLAGGED
                        && this.board[neighborRow][neighborColumn].state
                           != MinesweeperCellState.OPEN) {
                        coordinates = new int[2];
                        coordinates[0] = neighborRow;
                        coordinates[1] = neighborColumn;
                        pendingCells.add(coordinates);
                     }
                  }
               }
            }
         }
      }
   }

   private int countAdjacentFlags(int row, int column) {
      int flagCount = 0;

      for (int rowOffset = -1; rowOffset <= 1; rowOffset++) {
         for (int columnOffset = -1; columnOffset <= 1; columnOffset++) {
            if (rowOffset != 0 || columnOffset != 0) {
               int neighborRow = row + rowOffset;
               int neighborColumn = column + columnOffset;
               if (neighborRow >= 0
                  && neighborRow < this.gridRows - 1
                  && neighborColumn >= 0
                  && neighborColumn < this.gridColumns
                  && this.board[neighborRow][neighborColumn].state == MinesweeperCellState.FLAGGED) {
                  flagCount++;
               }
            }
         }
      }

      return flagCount;
   }

   private int countAdjacentMines(int row, int column) {
      int mineCount = 0;

      for (int rowOffset = -1; rowOffset <= 1; rowOffset++) {
         for (int columnOffset = -1; columnOffset <= 1; columnOffset++) {
            if (rowOffset != 0 || columnOffset != 0) {
               int neighborRow = row + rowOffset;
               int neighborColumn = column + columnOffset;
               if (neighborRow >= 0
                  && neighborRow
                     < this.gridRows
                        - 1
                  && neighborColumn >= 0
                  && neighborColumn
                     < this.gridColumns
                  && this.board[neighborRow][neighborColumn].content
                     == MinesweeperCellContent.BOMB) {
                  mineCount++;
               }
            }
         }
      }

      return mineCount;
   }

   private boolean isInFirstClickNeighborhood(int firstRow, int firstColumn, int position) {
      int rowCount = this.gridRows - 1;
      for (int rowOffset = -1; rowOffset <= 1; rowOffset++) {
         int neighborRow = firstRow + rowOffset;
         if (neighborRow < 0 || neighborRow >= rowCount) {
            continue;
         }
         for (int columnOffset = -1; columnOffset <= 1; columnOffset++) {
            int neighborColumn = firstColumn + columnOffset;
            if (neighborColumn < 0 || neighborColumn >= this.gridColumns) {
               continue;
            }
            int neighborPosition = neighborRow * this.gridColumns + neighborColumn;
            if (neighborPosition == position) {
               return true;
            }
         }
      }

      return false;
   }

   private boolean isResetPending() {
      return this.resetAtMillis != -1L;
   }

   private boolean hasWon() {
      for (MinesweeperCell[] row : this.board) {
         for (MinesweeperCell cell : row) {
            if (cell.state != MinesweeperCellState.OPEN
               && cell.content != MinesweeperCellContent.BOMB) {
               return false;
            }
         }
      }

      return true;
   }

   private boolean isCellHovered(
      int column, int displayRow, double mouseX, double mouseY
   ) {
      FloatBounds bounds = this.getCellBounds(column, displayRow);
      return mouseX
            >= bounds.minX()
         && mouseX
            < bounds.maxX()
         && mouseY
            >= bounds.minY()
         && mouseY
            < bounds.maxY();
   }

   private boolean isHeaderHovered(double mouseX, double mouseY) {
      return mouseX
            > this.getPanel()
               .getX()
         && mouseX
            < this.getPanel()
                  .getX()
               + this.getPanel()
                  .getWidth()
         && mouseY
            > this.getPanel()
                  .getY()
               + this.yOffset
         && mouseY
            < this.getPanel()
                  .getY()
               + this.yOffset
               + this.getCellWidth();
   }

   private FloatBounds getCellBounds(int column, int displayRow) {
      return new FloatBounds(
         this.getPanel()
               .getX()
            + column
               * this.getCellWidth(),
         this.getPanel()
               .getY()
            + this.yOffset
            + displayRow
               * this.getCellHeight(),
         this.getPanel()
               .getX()
            + column
               * this.getCellWidth()
            + this.getCellWidth(),
         this.getPanel()
               .getY()
            + this.yOffset
            + displayRow
               * this.getCellHeight()
            + this.getCellHeight()
      );
   }

   /** Cell colors shared by the style renderers. */
   private static final class NewCellColors {
      private static final Color COVERED = new Color(16, 18, 22, 150);
      private static final Color OPEN = new Color(0, 0, 0, 40);
      private static final Color OPEN_NORMAL = new Color(0, 0, 0, 55);
      private static final Color BOMB_HIGHLIGHT = new Color(255, 255, 255, 130);
   }
}
