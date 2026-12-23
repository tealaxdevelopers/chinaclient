package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.render.FontRenderer;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;

public class TetrisGameComponent extends GridGameComponent {
   private boolean waitingAfterLineClear = false;
   private boolean gameOver = false;
   private int clearedLines = 0;
   private int pieceX = 0;
   private int pieceY = 0;
   private TetrisPiece currentPiece;
   private TetrisShape[] board;

   public TetrisGameComponent(Panel panel, int yOffset) {
      super(
         panel,
         yOffset,22,22);
   }

   @Override
   protected void tickGame() {
      if (this.currentPiece == null) {
         this.resetGame();
      }

      if (this.waitingAfterLineClear) {
         this.waitingAfterLineClear = false;
         this.spawnPiece();
      } else {
         this.stepDown();
      }
   }

   @Override
   protected int getTickDelayMillis() {
      return 500;
   }

   @Override
   public void render(PoseStack poseStack, double mouseX, double mouseY) {
      super.render(poseStack, mouseX, mouseY);
      // The panel can be expanded before the first tick ran (the tick timer
      // starts at panel construction, not at first render): the board and the
      // current piece only exist after resetGame().
      if (this.currentPiece == null || this.board == null) {
         return;
      }

      for (int renderRow = 0; renderRow < this.gridRows; renderRow++) {
         for (int column = 0; column < this.gridColumns; column++) {
            TetrisShape shape = this.getBoardShape(column, this.gridRows - renderRow - 1);
            if (shape != TetrisShape.NoShape) {
               this.drawCell(
                  poseStack, column, renderRow, shape.getColor()
               );
            }
         }
      }

      if (this.currentPiece
            .getShape()
         != TetrisShape.NoShape) {
         TetrisPiece ghostPiece = new TetrisPiece();
         ghostPiece.setShape(
            this.currentPiece
               .getShape()
         );

         for (int blockIndex = 0;
            blockIndex
               < (4);
            blockIndex++
         ) {
            ghostPiece.setX(
               blockIndex,
               this.currentPiece
                  .getX(
                     blockIndex
                  )
            );
            ghostPiece.setY(
               blockIndex,
               this.currentPiece
                  .getY(
                     blockIndex
                  )
            );
            int blockX = this.pieceX
               + this.currentPiece
                  .getX(
                     blockIndex
                  );
            int blockY = this.pieceY
               - this.currentPiece
                  .getY(
                     blockIndex
                  );
            Color pieceColor = this.currentPiece
               .getShape()
               .getColor();
            this.drawCell(
               poseStack, blockX, this.gridRows - blockY - 1, pieceColor
            );
         }

         int ghostY = this.pieceY;

         while (
            ghostY > 0
               && this.canPlacePiece(
                  ghostPiece, this.pieceX, ghostY - 1
               )
         ) {
            ghostY--;
         }

         for (int ghostBlockIndex = 0;
            ghostBlockIndex
               < (4);
            ghostBlockIndex++
         ) {
            int ghostBlockX = this.pieceX
               + ghostPiece.getX(
                  ghostBlockIndex
               );
            int ghostBlockY = ghostY
               - ghostPiece.getY(
                  ghostBlockIndex
               );
            Color ghostColor = this.currentPiece
               .getShape()
               .getColor();
            this.drawCell(
               poseStack,
               ghostBlockX,
               this.gridRows - ghostBlockY - 1,
               ColorUtils.withAlpha(
                  ghostColor,50)
            );
         }
      }

      if (this.gameOver) {
         int score = this.clearedLines;
         String gameOverText = "Score " + score + ". Press R.";
         FontRenderer.INSTANCE
            .drawWithShadow(
               poseStack,
               gameOverText,
               (float)(
                  this.getPanel()
                        .getX()
                     + this.getPanel()
                           .getWidth()
                        * MathConstants.HALF
                     - FontRenderer.INSTANCE
                           .getWidth(gameOverText)
                        * MathConstants.HALF
               ),
               (float)(
                  this.getPanel()
                           .getY()
                        + this.yOffset
                     + this.getHeight()
                        * MathConstants.HALF
               ),
               Color.white
            );
      } else {
         FontRenderer.INSTANCE
            .drawWithShadow(
               poseStack,
               String.valueOf(this.clearedLines),
               this.getPanel()
                     .getX()
                  + 1.5F,
               this.getPanel()
                     .getY()
                  + this.yOffset
                  + 1,
               0.75F,
               Color.white
            );
      }
   }

   @Override
   public void keyPressed(int keyCode) {
      // A key can arrive before the first render tick initialized the game.
      if (this.currentPiece == null || this.board == null) {
         return;
      }
      switch (keyCode) {
         case 32:
            this.hardDrop();
            break;
         case 68:
            this.stepDown();
            break;
         case 82:
            this.resetGame();
            break;
         case 262:
            this.tryMovePiece(
               this.currentPiece,
               this.pieceX + 1,
               this.pieceY
            );
            break;
         case 263:
            this.tryMovePiece(
               this.currentPiece,
               this.pieceX - 1,
               this.pieceY
            );
            break;
         case 264:
            this.tryMovePiece(
               this.currentPiece
                  .rotateRight(),
               this.pieceX,
               this.pieceY
            );
            break;
         case 265:
            this.tryMovePiece(
               this.currentPiece
                  .rotateLeft(),
               this.pieceX,
               this.pieceY
            );
      }
   }

   private void resetGame() {
      this.gameOver = false;
      // A restart right after a line clear must not keep the wait flag: the
      // next tick would spawn another piece and discard the fresh one.
      this.waitingAfterLineClear = false;
      this.currentPiece = new TetrisPiece();
      this.board = new TetrisShape[this.gridColumns
         * this.gridRows];
      this.clearBoard();
      this.spawnPiece();
   }

   private TetrisShape getBoardShape(int column, int row) {
      return this.board[row
            * this.gridColumns
         + column];
   }

   private void hardDrop() {
      int dropY = this.pieceY;

      while (
         dropY > 0
            && this.tryMovePiece(
               this.currentPiece,
               this.pieceX,
               dropY - 1
            )
      ) {
         dropY--;
      }

      this.lockPiece();
   }

   private void stepDown() {
      if (!this.tryMovePiece(
         this.currentPiece,
         this.pieceX,
         this.pieceY - 1
      )) {
         this.lockPiece();
      }
   }

   private void clearBoard() {
      this.clearedLines = 0;

      for (int cellIndex = 0;
         cellIndex
            < this.gridRows
               * this.gridColumns;
         cellIndex++
      ) {
         this.board[cellIndex] = TetrisShape.NoShape;
      }
   }

   private void lockPiece() {
      // After a game over / line clear the current piece has no shape; writing
      // its (0,0) coordinates would erase board cells at the spawn position.
      if (this.currentPiece.getShape() == TetrisShape.NoShape) {
         return;
      }
      for (int blockIndex = 0; blockIndex < 4; blockIndex++) {
         int blockX = this.pieceX
            + this.currentPiece
               .getX(
                  blockIndex
               );
         int blockY = this.pieceY
            - this.currentPiece
               .getY(
                  blockIndex
               );
         this.board[blockY
               * this.gridColumns
            + blockX] = this.currentPiece
            .getShape();
      }

      this.removeFullLines();
      if (!this.waitingAfterLineClear) {
         this.spawnPiece();
      }
   }

   private void spawnPiece() {
      this.currentPiece
         .setRandomShape();
      this.pieceX = this.gridColumns
            / 2
         + 1;
      this.pieceY = this.gridRows
         - 1
         + this.currentPiece
            .getMinimumY();
      if (!this.tryMovePiece(
         this.currentPiece,
         this.pieceX,
         this.pieceY
      )) {
         this.currentPiece
            .setShape(TetrisShape.NoShape);
         this.gameOver = true;
      }
   }

   private boolean canPlacePiece(TetrisPiece piece, int targetX, int targetY) {
      for (int blockIndex = 0;
         blockIndex
            < (4);
         blockIndex++
      ) {
         int blockX = targetX
            + piece.getX(
               blockIndex
            );
         int blockY = targetY
            - piece.getY(
               blockIndex
            );
         if (blockX < 0
            || blockX >= this.gridColumns
            || blockY < 0
            || blockY >= this.gridRows) {
            return false;
         }

         if (this.getBoardShape(blockX, blockY)
            != TetrisShape.NoShape) {
            return false;
         }
      }

      return true;
   }

   private boolean tryMovePiece(TetrisPiece piece, int targetX, int targetY) {
      if (!this.canPlacePiece(piece, targetX, targetY)) {
         return false;
      }

      this.currentPiece = piece;
      this.pieceX = targetX;
      this.pieceY = targetY;
      return true;
   }

   private void removeFullLines() {
      int removedLines = 0;

      for (int row = this.gridRows - 1; row >= 0; row--) {
         boolean fullRow = true;

         for (int column = 0; column < this.gridColumns; column++) {
            if (this.getBoardShape(column, row)
               == TetrisShape.NoShape) {
               fullRow = false;
               break;
            }
         }

         if (fullRow) {
            removedLines++;

            for (int shiftRow = row; shiftRow < this.gridRows - 1; shiftRow++) {
               for (int shiftColumn = 0; shiftColumn < this.gridColumns; shiftColumn++) {
                  this.board[shiftRow
                        * this.gridColumns
                     + shiftColumn] = this.getBoardShape(shiftColumn, shiftRow + 1);
               }
            }
            // The shift copies rows down but never clears the top row; without
            // this the full top row survives and the next spawn collides.
            for (int clearColumn = 0; clearColumn < this.gridColumns; clearColumn++) {
               this.board[(this.gridRows - 1) * this.gridColumns + clearColumn] = TetrisShape.NoShape;
            }
            // The row above just moved into this index: re-check it, or two
            // full rows in a row only clear one per pass (and the score
            // under-counts).
            row++;
         }
      }

      if (removedLines > 0) {
         this.clearedLines += removedLines;
         this.waitingAfterLineClear = true;
         this.currentPiece
            .setShape(TetrisShape.NoShape);
      }
   }

   @Override
   public int getHeight() {
      return this.getPanel()
         .getWidth();
   }

}
