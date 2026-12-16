package dev.tealaxdev.china.client.gui.screens;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.utils.FloatAnimation;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.modules.client.HUDModule;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;

public final class HudMarginController implements ClientAccess {
   private static HUDModule hud;
   private static HUDModule getHud() {
      if (hud == null) hud = (HUDModule)ClientContext.getModule(HUDModule.class);
      return hud;
   }
   private boolean draggingFromRight;
   private boolean draggingFromBottom;
   private boolean draggingHorizontalMargin;
   private boolean draggingVerticalMargin;
   private final FloatAnimation horizontalOverlayOpacity = new FloatAnimation();
   private final FloatAnimation verticalOverlayOpacity = new FloatAnimation();

   private boolean isOverHorizontalMargin(double mouseX) {
      HUDModule h = getHud();
      float safeX = h != null ? h.getSafeX() : 0.0F;
      return mouseX
            < safeX
               + 1
         || mouseX
            > ClientAccess.mc().getWindow().getGuiScaledWidth()
               - safeX
               - 1;
   }

   public void render(
      PoseStack poseStack, int mouseX, int mouseY
   ) {
      int screenWidth = ClientAccess.mc().getWindow().getGuiScaledWidth();
      int screenHeight = ClientAccess.mc().getWindow().getGuiScaledHeight();
      // An active drag owns the overlay: without this, moving the pointer into
      // the other band mid-drag swapped the overlay and froze the dragged
      // margin (its setSafeX/setSafeY call sits inside the branch).
      boolean showHorizontalMargin = (
            this.isOverHorizontalMargin(mouseX)
               || this.draggingHorizontalMargin
         )
         && !this.draggingVerticalMargin;
      boolean showVerticalMargin = (
            this.isOverVerticalMargin(mouseY)
               || this.draggingVerticalMargin
         )
         && !this.draggingHorizontalMargin;
      this.horizontalOverlayOpacity
         .setTarget(
            showHorizontalMargin
               ? 1.4e+02F
               : 0.0F,
            250L
         );
      this.verticalOverlayOpacity
         .setTarget(
            showVerticalMargin
                  && (
                     this.draggingVerticalMargin
                        || this.horizontalOverlayOpacity
                              .getValue()
                           <= 1.0E-2F
                  )
               ? 1.4e+02F
               : 0.0F,
            250L
         );
      HUDModule h = getHud();
      if (this.horizontalOverlayOpacity
            .getValue()
         > 0.0F
         && !this.draggingVerticalMargin) {
         if (this.draggingHorizontalMargin && h != null) {
            h.setSafeX(this.draggingFromRight ? Math.abs(mouseX - screenWidth) : mouseX);
         }

         float safeX = h != null ? h.getSafeX() : 0.0F;
         int horizontalOverlayColor = ColorUtils.toArgb(
            Color.black,
            (int)this.horizontalOverlayOpacity
               .getValue()
         );
         GuiDrawUtils.fillRect(
            poseStack,
            0.0F,
            0.0F,
            safeX,
            screenHeight,
            horizontalOverlayColor
         );
         GuiDrawUtils.fillRect(
            poseStack,
            screenWidth
               - safeX,
            0.0F,
            screenWidth,
            screenHeight,
            horizontalOverlayColor
         );
      } else if (this.verticalOverlayOpacity
            .getValue()
         > 0.0F) {
         if (this.draggingVerticalMargin && h != null) {
            h.setSafeY(
               this.draggingFromBottom ? Math.abs(mouseY - screenHeight) : mouseY
            );
         }

         float safeY = h != null ? h.getSafeY() : 0.0F;
         int verticalOverlayColor = ColorUtils.toArgb(
            Color.black,
            (int)this.verticalOverlayOpacity
               .getValue()
         );
         GuiDrawUtils.fillRect(
            poseStack,
            0.0F,
            0.0F,
            screenWidth,
            safeY,
            verticalOverlayColor
         );
         GuiDrawUtils.fillRect(
            poseStack,
            0.0F,
            screenHeight
               - safeY,
            screenWidth,
            screenHeight,
            verticalOverlayColor
         );
      }
   }

   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0) {
         this.draggingHorizontalMargin = this.isOverHorizontalMargin(mouseX);
         if (!this.draggingHorizontalMargin) {
            this.draggingVerticalMargin = this.isOverVerticalMargin(
               mouseY
            );
         }

         this.draggingFromRight = mouseX
            > ClientAccess.mc().getWindow().getGuiScaledWidth()
               / 2.0F;
         this.draggingFromBottom = mouseY
            > ClientAccess.mc().getWindow().getGuiScaledHeight()
               / 2.0F;
      }
   }

   public void mouseReleased(int button) {
      if (button == 0) {
         this.draggingHorizontalMargin = false;
         this.draggingVerticalMargin = false;
      }
   }

   private boolean isOverVerticalMargin(double mouseY) {
      HUDModule h = getHud();
      float safeY = h != null ? h.getSafeY() : 0.0F;
      return mouseY
            < safeY
               + 1
         || mouseY
            > ClientAccess.mc().getWindow().getGuiScaledHeight()
               - safeY
               - 1;
   }

}
