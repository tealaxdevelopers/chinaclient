package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.collections.IntPair;
import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.render.FontRenderer;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.glfw.GLFW;

public class SnakeGameComponent extends GridGameComponent {
   private SnakeDirection direction = SnakeDirection.UP;
   private SnakeDirection pendingDirection = null;
   private final List<IntPair> segments = new ArrayList<>();
   private IntPair food;
   private int score;
   private boolean gameOver;

   public SnakeGameComponent(Panel panel, int yOffset) {
      super(panel, yOffset);
      this.resetGame();
   }

   @Override
   protected void tickGame() {
      if (this.gameOver) {
         return;
      }
      if (this.pendingDirection != null) {
         this.direction = this.pendingDirection;
         this.pendingDirection = null;
      }

      if (this.segments.isEmpty()) {
         return;
      }
      IntPair head = this.segments
         .getFirst();
      IntPair nextHead = head.add(
         this.direction
            .getOffset()
      );
      if (nextHead.first()
         > this.gridColumns - 1) {
         nextHead = new IntPair(
            0,
            nextHead.second()
         );
      } else if (nextHead.first()
         < 0) {
         nextHead = new IntPair(
            this.gridColumns - 1,
            nextHead.second()
         );
      } else if (nextHead.second()
         > this.gridRows - 1) {
         nextHead = new IntPair(
            nextHead.first(),
            0
         );
      } else if (nextHead.second()
         < 0) {
         nextHead = new IntPair(
            nextHead.first(),
            this.gridRows - 1
         );
      }

      // The tail cell is vacated by this same tick (the addFirst/removeLast
      // below), so moving into it is legal; checking the whole list first
      // killed the snake on that move. When the snake grows by eating, the
      // tail stays, so every segment still counts.
      int hitIndex = this.segments.indexOf(nextHead);
      boolean growing = nextHead.equals(this.food);
      if (hitIndex >= 0 && (growing || hitIndex != this.segments.size() - 1)) {
         this.gameOver = true;
         return;
      }

      this.segments.addFirst(nextHead);
      if (this.segments.getFirst()
         .equals(this.food)) {
         this.food = this.findFoodPosition();
         this.score++;
      } else {
         this.segments.removeLast();
      }
   }

   @Override
   public void render(PoseStack poseStack, double mouseX, double mouseY) {
      super.render(poseStack, mouseX, mouseY);
      this.drawCell(
         poseStack,
         this.food
            .first(),
         this.food
            .second(),
         Color.red
      );
      boolean headRendered = false;

      for (IntPair segment : this.segments) {
         if (!headRendered) {
            this.drawCell(
               poseStack,
               segment.first(),
               segment.second(),
               this.gameOver ? Color.GRAY.brighter() : Color.GREEN
            );
            headRendered = true;
         } else {
            this.drawCell(
               poseStack,
               segment.first(),
               segment.second(),
               this.gameOver
                  ? Color.GRAY
                  : new Color(
                     0,150,
                     0
                  )
            );
         }
      }

      if (this.gameOver) {
         int displayedScore = this.score;
         String gameOverText = "Score " + displayedScore + ". Press R.";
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
               String.valueOf(this.score),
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
      SnakeDirection requestedDirection = null;
      switch (keyCode) {
         case 82:
            this.resetGame();
            break;
         case 262:
            requestedDirection = SnakeDirection.RIGHT;
            break;
         case 263:
            requestedDirection = SnakeDirection.LEFT;
            break;
         case 264:
            requestedDirection = SnakeDirection.DOWN;
            break;
         case 265:
            requestedDirection = SnakeDirection.UP;
      }

      if (requestedDirection != null
         && requestedDirection
            != this.direction
               .opposite()) {
         this.pendingDirection = requestedDirection;
      }
   }

   @Override
   protected int getTickDelayMillis() {
      return GLFW.glfwGetKey(ClientAccess.mc().getWindow().handle(), GLFW.GLFW_KEY_SPACE) == GLFW.GLFW_PRESS
         ? 200 : 500;
   }

   @Override
   public int getHeight() {
      return this.getPanel()
         .getWidth();
   }

   private void resetGame() {
      // A restart must not keep the previous direction (or a queued turn),
      // otherwise the new snake immediately moves the old way and the
      // reversal guard blocks the first input.
      this.direction = SnakeDirection.UP;
      this.pendingDirection = null;
      this.segments.clear();
      // Derive the spawn from the grid: the hardcoded (11,11) only fits the
      // default 22x22 board and would start out of bounds on any other size.
      this.segments
         .add(
            new IntPair(this.gridColumns / 2, this.gridRows / 2)
         );
      this.food = this.findFoodPosition();
      this.score = 0;
      this.gameOver = false;
   }

   private IntPair findFoodPosition() {
      IntPair candidate = this.segments
         .getFirst();

      int attemptsLeft = this.gridColumns * this.gridRows;
      while (this.segments.contains(candidate) && attemptsLeft-- > 0) {
         candidate = new IntPair(
            (int)(Math.random() * this.gridColumns),
            (int)(Math.random() * this.gridRows)
         );
      }
      if (this.segments.contains(candidate)) {
         // Board is (almost) full: random retries can never succeed, so scan
         // for the first free cell instead of freezing the client.
         for (int row = 0; row < this.gridRows; row++) {
            for (int column = 0; column < this.gridColumns; column++) {
               IntPair cell = new IntPair(column, row);
               if (!this.segments.contains(cell)) {
                  return cell;
               }
            }
         }
      }

      return candidate;
   }

}
