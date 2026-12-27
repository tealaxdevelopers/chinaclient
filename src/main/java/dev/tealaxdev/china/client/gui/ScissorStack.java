package dev.tealaxdev.china.client.gui;

import dev.tealaxdev.china.client.render.GuiScaleUtils;

import dev.tealaxdev.china.client.ClientAccess;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.ScissorState;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Vector4d;
import org.joml.Vector4i;

public final class ScissorStack implements ClientAccess {
   private static final Deque<ScissorRegion> regions = new ArrayDeque<>();

   private ScissorStack() {
   }

   public static ScreenRectangle currentGuiBounds() {
      ScissorStack.ScissorRegion region = regions.peekLast();
      if (region == null) {
         return null;
      }

      Vector4i guiBounds = region.guiBounds();
      return new ScreenRectangle(guiBounds.x, guiBounds.y, guiBounds.z, guiBounds.w);
   }

   public static void pop() {
      if (regions.isEmpty()) {
         getScissorState().disable();
         return;
      }
      regions.removeLast();
      getScissorState().disable();
      if (!regions.isEmpty()) {
         ScissorStack.ScissorRegion previousRegion = regions.getLast();
         Vector4i framebufferBounds = previousRegion.framebufferBounds();
         enableFramebufferScissor(framebufferBounds.x, framebufferBounds.y, framebufferBounds.z, framebufferBounds.w);
      }
   }

   public static void push(
      int x, int y, int width, int height
   ) {
      ScissorStack.ScissorRegion region = ScissorStack.ScissorRegion.create(
         x, y, width, height
      );
      Vector4i framebufferBounds = region.framebufferBounds();
      enableFramebufferScissor(framebufferBounds.x, framebufferBounds.y, framebufferBounds.z, framebufferBounds.w);
      regions.addLast(region);
   }

   private static ScissorState getScissorState() {
//#if MC_1_21_5
      return RenderSystem.SCISSOR_STATE;
//#else
      return RenderSystem.getScissorStateForRenderTypeDraws();
//#endif
   }

   /**
    * Pushes a clip region for one slice of a rounded shape. Vertical edges
    * snap to the nearest framebuffer pixel, so stacked slices share the same
    * edge and leave no seams at fractional GUI scales. Horizontal edges snap
    * inward to the nearest pixel, so the clip stays inside the curve.
    */
   public static void pushBand(
      float left, float top, float right, float bottom
   ) {
      Window window = ClientAccess.mc().getWindow();
      double framebufferScale = window.getGuiScale() * GuiScaleUtils.getScaleMultiplier();
      int fbLeft = (int)Math.ceil(left * framebufferScale);
      int fbRight = (int)Math.floor(right * framebufferScale);
      int fbTopEdge = (int)Math.round(top * framebufferScale);
      int fbBottomEdge = (int)Math.round(bottom * framebufferScale);
      int fbWidth = Math.max(0, fbRight - fbLeft);
      int fbHeight = Math.max(0, fbBottomEdge - fbTopEdge);
      int fbY = window.getHeight() - fbBottomEdge;
      enableFramebufferScissor(fbLeft, fbY, fbWidth, fbHeight);
      regions.addLast(
         new ScissorStack.ScissorRegion(
            new Vector4i(
               (int)Math.floor(left),
               (int)Math.floor(top),
               (int)Math.ceil(right - left),
               (int)Math.ceil(bottom - top)
            ),
            new Vector4i(fbLeft, fbY, fbWidth, fbHeight)
         )
      );
   }

   public static void pushIntersection(
      int x, int y, int width, int height
   ) {
      ScissorStack.ScissorRegion previousRegion = regions.peekLast();
      if (previousRegion != null) {
         Vector4i previousBounds = previousRegion.guiBounds();
         int intersectionX = Math.max(previousBounds.x, x);
         int intersectionY = Math.max(previousBounds.y, y);
         int intersectionWidth = Math.max(0, Math.min(previousBounds.x + previousBounds.z, x + width) - intersectionX);
         int intersectionHeight = Math.max(0, Math.min(previousBounds.y + previousBounds.w, y + height) - intersectionY);
         push(intersectionX, intersectionY, intersectionWidth, intersectionHeight);
      } else {
         push(x, y, width, height);
      }
   }

   public static void enableFramebufferScissor(
      int x, int y, int width, int height
   ) {
      getScissorState()
         .enable(x, y, Math.max(width, 0), Math.max(height, 0));
   }

   record ScissorRegion(
      Vector4i guiBounds,
      Vector4i framebufferBounds
   ) {
      private static final Vector4d framebufferBoundsScratch = new Vector4d();

      public static ScissorStack.ScissorRegion create(
         int x, int y, int width, int height
      ) {
         double framebufferScale = ClientAccess.mc().getWindow().getGuiScale() * GuiScaleUtils.getScaleMultiplier();
         float guiHeight = (float)(
            ClientAccess.mc().getWindow().getHeight()
               / framebufferScale
         );
         framebufferBoundsScratch.set(x, guiHeight - y - height, width, height)
            .mul(framebufferScale)
            .sub(0.0, 0.0, 0.0, 1.0);
         Vector4i guiBounds = new Vector4i(x, y, width, height);
         Vector4i framebufferBounds = new Vector4i(framebufferBoundsScratch, 0);
         return new ScissorStack.ScissorRegion(guiBounds, framebufferBounds);
      }
   }
}
