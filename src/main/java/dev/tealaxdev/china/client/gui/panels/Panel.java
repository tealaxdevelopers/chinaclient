package dev.tealaxdev.china.client.gui.panels;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;
import dev.tealaxdev.china.client.audio.FullLiquidSounds;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.render.LiquidGlassRenderer;
import dev.tealaxdev.china.client.utils.InterpolatedFloat;
import dev.tealaxdev.china.client.utils.FloatAnimation;
import dev.tealaxdev.china.client.utils.ClampedInterpolatedFloat;
import dev.tealaxdev.china.client.utils.inventory.RegistryContainer;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.gui.GuiElement;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.gui.ScissorStack;
import dev.tealaxdev.china.client.render.GuiScaleUtils;
import dev.tealaxdev.china.client.modules.client.UIModule;
import dev.tealaxdev.china.client.settings.NamedEntry;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;

public class Panel implements RegistryContainer, GuiElement, NamedEntry {
   public final ArrayList<GuiElement> children = new ArrayList<>();
   protected final ClampedInterpolatedFloat expansionAnimation = new ClampedInterpolatedFloat(
      () -> 2.0F,
      true
   );
   private final InterpolatedFloat scrollAnimation = new InterpolatedFloat(
      () -> this.getUiModule().animSpeedSetting.getValue()
         * 2.0F,
      true
   );
   private final FloatAnimation topScrollFadeAnimation = new FloatAnimation();
   private final FloatAnimation bottomScrollFadeAnimation = new FloatAnimation();
   private final FloatAnimation headerAlphaAnimation = new FloatAnimation();
   private final String name;
   protected final int baseWidth;
   public int dragOffsetX;
   public int dragOffsetY;
   protected boolean expanded;
   protected int y;
   protected int x;
   protected boolean dragging;
   private int height;
   private int contentHeight;
   private boolean heightLimitDisabled;
   private int scrollOffset;
   private int scrollRecoveryCounter;

   private static final Color FULL_LIQUID_BODY = new Color(16, 18, 22, 89);
   private static final float SCROLL_RECOVERY_FPS_BASE = 200.0F;
   private static final float SCROLL_RECOVERY_SPEED = 20.0F;
   private static final int SLOW_FRAME_RATE = 40;
   private static final int MAX_SCROLL_OVERSHOOT = 40;

   public void updateLayout() {
      int animatedScrollOffset = GuiStyle.isFullLiquid()
         ? 0
         : (int)this.scrollAnimation.getValue();
      boolean fullLiquidLayout = GuiStyle.isFullLiquid();
      int nextYOffset = this.getHeaderHeight()
         + (fullLiquidLayout ? 2 : 1)
         + animatedScrollOffset;

      for (GuiElement child : this.children) {
         if (!this.isChildVisible(child)) {
            child.setYOffset(0);
         } else {
            child.setYOffset(nextYOffset);
            nextYOffset += child.getHeight();
         }
      }

      int heightLimit = this.getHeightLimit();
      this.contentHeight = this.expansionAnimation
               .getValue()
            == 0.0F
         ? this.getHeaderHeight()
            + (fullLiquidLayout ? 4 : 1)
         : nextYOffset - animatedScrollOffset + (fullLiquidLayout ? 2 : 0);
      if (this.heightLimitDisabled || fullLiquidLayout) {
         this.height = this.contentHeight;
      } else {
         this.height = Math.min(
            this.contentHeight, heightLimit
         );
      }
   }

   private void recoverScrollOffset() {
      if (GuiStyle.isFullLiquid()) {
         return;
      }

      if (!this.heightLimitDisabled) {
         int minimumOffset = Math.min(
            -this.contentHeight
               + this.height,
            0
         );
         byte maximumOffset = 0;
         int framesPerSecond = ClientContext.frameTiming.getFramesPerSecond();
         float recoveryDivisor = Math.max(framesPerSecond, 1) / SCROLL_RECOVERY_FPS_BASE
            * SCROLL_RECOVERY_SPEED;
         if (framesPerSecond <= SLOW_FRAME_RATE) {
            recoveryDivisor /= 2.0F;
         }

         if (this.scrollOffset < minimumOffset) {
            this.scrollOffset = this.scrollOffset
               + (int)Math.min(
                  this.scrollRecoveryCounter++ / recoveryDivisor,
                  minimumOffset - this.scrollOffset
               );
         } else if (this.scrollOffset > maximumOffset) {
            this.scrollOffset = this.scrollOffset
               - (int)Math.min(
                  this.scrollRecoveryCounter++ / recoveryDivisor,
                  this.scrollOffset - maximumOffset
               );
         } else {
            this.scrollRecoveryCounter = 0;
         }

         this.scrollOffset = Mth.clamp(
            this.scrollOffset,
            minimumOffset - MAX_SCROLL_OVERSHOOT,
            maximumOffset + MAX_SCROLL_OVERSHOOT
         );
      }
   }

   public void disableHeightLimit() {
      this.heightLimitDisabled = true;
   }

   protected int getHeightLimit() {
      float guiScale = 1.0F;
      if (ClientAccess.mc().screen instanceof ClientScreen clientScreen
         )
       {
         guiScale = clientScreen.getGuiScale();
      }

      if (GuiStyle.isFullLiquid()) {
         int limit = (int)((GuiScaleUtils.getBaseScaledHeight() - 50) / guiScale) - (FullLiquidStyle.START_Y - 5);
         return Math.max(40, limit);
      }
      return (int)((GuiScaleUtils.getBaseScaledHeight() - 50) / guiScale);
   }

   @Override
   public int getHeight() {
      return this.height;
   }

   public ArrayList getChildren() {
      return this.children;
   }

   public void setExpanded(boolean expanded) {
      this.expanded = expanded;
   }

   public void setX(int x) {
      this.x = x;
   }

   public int getWidth() {
      if (GuiStyle.isFullLiquid()) {
         return FullLiquidStyle.PANEL_WIDTH;
      }
      return this.baseWidth
         + (UIModule.INSTANCE
               .styleSetting
               .getValue())
            .getWidthPadding();
   }

   public void setDragging(boolean requestedDragging) {
      if (requestedDragging
         && !ClientContext.getClickGui()
            .isPanelDragging()) {
         ClientContext.getClickGui()
            .setPanelDragging(
               true
            );
         this.dragging = true;
      } else {
         if (ClientContext.getClickGui()
            .isPanelDragging()) {
            ClientContext.getClickGui()
               .setPanelDragging(
                  false
               );
         }

         this.dragging = false;
      }
   }

   public boolean isDragging() {
      return this.dragging;
   }

   private static double getDragScale() {
      // Mouse handlers divide coordinates by calculateScaleMultiplier(guiScale)
      // before they reach panels. getScaleMultiplier() disagrees with that when
      // the advanced-ui-scale mod is loaded (it never applies a scale), which
      // clamped dragged panels to the wrong bounds.
      if (ClientAccess.mc().screen instanceof ClientScreen clientScreen) {
         return GuiScaleUtils.calculateScaleMultiplier(clientScreen.getGuiScale());
      }
      return GuiScaleUtils.getScaleMultiplier();
   }

   public void updateDragPosition(int mouseX, int mouseY) {
      if (this.dragging) {
         double guiScale = getDragScale();
         // Math.clamp throws when max < min, which happens when the panel is
         // larger than the window (small window or high GUI scale).
         double maxX = Math.max(0.0,
            ClientAccess.mc().getWindow().getGuiScaledWidth()
                  / guiScale
               - this.getWidth()
         );
         double maxY = Math.max(0.0,
            ClientAccess.mc().getWindow().getGuiScaledHeight()
                  / guiScale
               - (GuiStyle.isFullLiquid() ? this.getHeaderHeight() : this.getHeight())
         );
         this.setX((int)Math.clamp(mouseX - this.dragOffsetX, 0.0, maxX));
         this.setY((int)Math.clamp(mouseY - this.dragOffsetY, 0.0, maxY));
      }
   }

   public float getExpansionValue() {
      return this.expansionAnimation
         .getValue();
   }

   @Override
   public void keyPressed(int keyCode) {
      if (this.expanded) {
         for (GuiElement child : this.children) {
            child.keyPressed(keyCode);
         }
      }
   }

   public void setY(int y) {
      this.y = y;
   }

   public int getHeaderHeight() {
      if (GuiStyle.isFullLiquid()) {
         return FullLiquidStyle.HEADER_HEIGHT;
      }
      return this.getUiModule().styleSetting.getValue()
            == UIModule.StyleChoice.SLIM
         ? (int)(12L)
         : (int)(14L);
   }

   @Override
   public String getName() {
      return this.name;
   }

   public Panel(String name) {
      this(name, 92);
   }

   public Panel(String name, int baseWidth) {
      this.name = name;
      this.baseWidth = baseWidth;
      this.dragOffsetX = 0;
      this.expanded = true;
      this.y = GuiStyle.isFullLiquid() ? FullLiquidStyle.START_Y : 5;
      this.x = GuiStyle.isFullLiquid() ? FullLiquidStyle.START_X : 5;
      this.dragging = false;
      this.expansionAnimation.setValue(1.0F);
      this.headerAlphaAnimation
         .setValue(
            1.0F
         );
   }

   @Override
   public boolean register(Object child) {
      return this.registerChild(
         (GuiElement)child
      );
   }

   @Override
   public void init() {
      if (this.expanded) {
         for (GuiElement child : this.children) {
            child.init();
         }
      }
   }

   @Override
   public void resetViewState() {
      this.expanded = true;
      this.scrollOffset = 0;
      this.scrollRecoveryCounter = 0;
      for (GuiElement child : this.children) {
         child.resetViewState();
      }
   }

   @Override
   public boolean unregister(Object child) {
      GuiElement element = (GuiElement)child;

      return this.getRegistry().remove(element);
   }

   public int getY() {
      return this.y;
   }

   @Override
   public List<GuiElement> getRegistry() {
      return this.children;
   }

   public int getX() {
      return this.x;
   }

   private void renderScrollFade(PoseStack poseStack, float fadeAmount, boolean top, float visibleBottom) {
      if (GuiStyle.isFullLiquid()) {
         return;
      }
      float expansionValue = this.getExpansionValue();
      if (expansionValue
         < 1.0F) {
         fadeAmount *= expansionValue;
      }

      Color uiColor = GuiStyle.accentSolid();
      int startColor = ColorUtils.toArgb(uiColor, 0);
      int endColor = ColorUtils.toArgb(
         uiColor,
         0.3F
            * fadeAmount
      );
      if (top) {
         startColor = endColor;
         endColor = ColorUtils.toArgb(uiColor, 0);
      }

      if (fadeAmount != 0.0F) {
         GuiDrawUtils.fillVerticalGradient(
            poseStack,
            this.x,
            top
               ? this.y
                  + this.getHeaderHeight()
               : visibleBottom - 10.5F,
            this.getWidth(),
            10.5F,
            startColor,
            endColor
         );
      }
   }

   public void addChildren(GuiElement... children) {
      for (GuiElement child : children) {
         this.addChild(child);
      }
   }

   @Override
   public void render(PoseStack poseStack, double mouseX, double mouseY) {
      Color uiColor = GuiStyle.accentSolid();
      Color headerColor = GuiStyle.panelHeader();
      this.expansionAnimation.setTarget(this.expanded ? 1.0F : 0.0F);
      float expansionValue = this.expansionAnimation
         .updateAndGet();
      if (!GuiStyle.isFullLiquid()) {
         this.scrollAnimation
            .setTarget(
               this.scrollOffset
            );
      }
      this.scrollAnimation
         .updateAndGet();
      this.headerAlphaAnimation
         .setTarget(
            expansionValue
                  > 0.25F
               || this.isMouseOverHeader(mouseX, mouseY),
            200L
         );
      // With liquid glass the glass shader cuts rounded corners. Use the
      // same radius for the real panel (header, body, outline) so the solid
      // panel matches the glass shape instead of leaving square corners.
      boolean fullLiquid = GuiStyle.isFullLiquid();
      boolean glassCorners = UIModule.INSTANCE.isLiquidGlassActive();
      float visualHeight = this.getHeaderHeight()
         + (this.height - this.getHeaderHeight()) * expansionValue;
      boolean hasBodyFill = expansionValue > 0.0F && !this.children.isEmpty();
      float cornerRadius = glassCorners
         ? LiquidGlassRenderer.cornerRadius(
            this.getWidth(),
            Math.max(this.getHeaderHeight(), visualHeight)
         )
         : 0.0F;
      float headerVerticalOffset = this.getUiModule().lineSetting.getValue()
         ? 0.0F
         : 0.5F;
      Color headerFill = this.applyHeaderAlpha(headerColor);
      if (fullLiquid) {
         // Full Liquid: the water.wtf glass card is the whole background.
         // Draw only the light dark body wash over the glass shader.
         GuiDrawUtils.fillRoundedRect(
            poseStack,
            this.x,
            this.y,
            this.x + this.getWidth(),
            this.y + Math.max(this.getHeaderHeight(), visualHeight),
            cornerRadius,
            FullLiquidStyle.ROW_BODY.hashCode()
         );
      } else if (glassCorners) {
         GuiDrawUtils.fillRoundedRect(
            poseStack,
            this.x,
            this.y,
            this.x + this.getWidth(),
            this.y + this.getHeaderHeight() + headerVerticalOffset,
            cornerRadius,
            headerFill.hashCode(),
            true,
            !hasBodyFill
         );
      } else {
         GuiDrawUtils.fillRect(
            poseStack,
            this.x,
            this.y,
            this.x
               + this.getWidth(),
            this.y
                  + this.getHeaderHeight()
               + headerVerticalOffset,
            headerFill
         );
      }
      FontRenderer.INSTANCE
         .drawWithShadow(
            poseStack,
            this.name,
            this.x
               + (fullLiquid ? 8 : 2),
            this.y
               + this.getHeaderHeight()
                  / 2.0F
               - FontRenderer.INSTANCE
                     .getHeight()
                  / 2.0F
               + headerVerticalOffset,
            this.applyHeaderAlpha(Color.white)
         );
      Color backgroundColor = GuiStyle.panelBackground();
      boolean scissorPushed = false;
      int contentTop = this.y + this.getHeaderHeight();
      float cardBottom = this.y + Math.max(visualHeight, this.getHeaderHeight());
      float cornerStart = cardBottom - cornerRadius;
      if (expansionValue != 0.0F) {
         GuiDrawUtils.flush();
         if (glassCorners) {
            if (hasBodyFill && !fullLiquid) {
               // Draw the full rounded card shape clipped to the body band, so
               // the body corners are the same curves as the glass.
               int bodyClipHeight = Math.max(
                  0,
                  (int)Math.ceil(cardBottom) - contentTop
               );
               if (bodyClipHeight > 0) {
                  ScissorStack.push(this.x, contentTop, this.getWidth(), bodyClipHeight);
                  GuiDrawUtils.fillRoundedRect(
                     poseStack,
                     this.x,
                     this.y,
                     this.x + this.getWidth(),
                     cardBottom,
                     cornerRadius,
                     backgroundColor.hashCode()
                  );
                  GuiDrawUtils.flush();
                  ScissorStack.pop();
               }
            }
            // Rows reach the rounded bottom. Clip the straight part here; the
            // curved corner bands are drawn after the rows.
            ScissorStack.pushBand(
               this.x - 1.0F,
               contentTop,
               this.x + this.getWidth(),
               cornerStart
            );
            scissorPushed = true;
         } else {
            ScissorStack.push(
               this.x - 1,
               this.y
                  + this.getHeaderHeight(),
               this.getWidth() + 1,
               (int)(this.height * expansionValue)
                  + 1
                  - this.getHeaderHeight()
            );
            scissorPushed = true;
         }
      }

      // A throwing child must not leave its scissor region on the stack.
      try {
      if (hasBodyFill) {
         if (!glassCorners) {
            GuiDrawUtils.fillRect(
               poseStack,
               this.x,
               this.y
                  + this.getHeaderHeight(),
               this.x
                  + this.getWidth(),
               this.y
                     + this.height
                  + 0.5F,
               backgroundColor
            );
         }
         GuiDrawUtils.flush();
         this.children
            .forEach(
               child -> {
                  if (this.isChildVisible(child)) {
                     child.update(mouseX, mouseY);
                     int childYOffset = child.getYOffset();
                     if (childYOffset <= this.height
                        && childYOffset + child.getHeight() >= 0) {
                        child.render(poseStack, mouseX, mouseY);
                     }
                  }
               }
            );
      }
      } finally {
         if (scissorPushed) {
            GuiDrawUtils.flush();
            ScissorStack.pop();
         }
      }

      if (glassCorners && scissorPushed && hasBodyFill) {
         this.renderRoundedCornerRows(
            poseStack, mouseX, mouseY, contentTop, cardBottom, cornerRadius, cornerStart
         );
      }

      poseStack.pushPose();
      poseStack.translate(
         0.0F,
         0.0F,
         500.0F
      );
      this.bottomScrollFadeAnimation
         .setTarget(
            this.scrollOffset
               > Math.min(
                  -this.contentHeight
                     + this.height,
                  0
               ),
            200L
         );
      this.topScrollFadeAnimation
         .setTarget(
            this.scrollOffset < 0, 200L
         );
      float fadeBottom = glassCorners
         ? this.y + visualHeight
         : this.y + this.height * expansionValue + 0.5F;
      this.renderScrollFade(
         poseStack,
         this.bottomScrollFadeAnimation
            .getValue(),
         false,
         fadeBottom
      );
      this.renderScrollFade(
         poseStack,
         this.topScrollFadeAnimation
            .getValue(),
         true,
         fadeBottom
      );
      if (GuiStyle.isExeter()) {
         float styleOutlineHeight = Math.max(
            (int)(this.height * expansionValue) + 0.5F,
            this.getHeaderHeight()
         );
         if (glassCorners) {
            GuiDrawUtils.drawRoundedRectOutline(
               poseStack,
               this.x,
               this.y,
               this.x + this.getWidth(),
               this.y + styleOutlineHeight,
               cornerRadius,
               1.0F,
               GuiStyle.EXETER_ACCENT.hashCode()
            );
         } else {
            GuiDrawUtils.drawRectOutline(
               poseStack,
               this.x - 1,
               this.y - 1,
               this.x + this.getWidth(),
               this.y + styleOutlineHeight,
               GuiStyle.EXETER_ACCENT
            );
         }
      } else if (GuiStyle.isFuturePlus()) {
         float styleBottom = this.y + Math.max(
            (int)(this.height * expansionValue) + 0.5F,
            this.getHeaderHeight()
         );
         int styleEdge = ColorUtils.toArgb(GuiStyle.FUTURE_ACCENT, 110.0F / 255.0F);
         if (glassCorners) {
            // Keep the edges clear of the rounded corners.
            GuiDrawUtils.fillRect(poseStack, this.x - 1, this.y + cornerRadius, this.x, styleBottom - cornerRadius, styleEdge);
            GuiDrawUtils.fillRect(poseStack, this.x + this.getWidth(), this.y + cornerRadius, this.x + this.getWidth() + 1, styleBottom - cornerRadius, styleEdge);
            GuiDrawUtils.fillRect(poseStack, this.x - 1 + cornerRadius, styleBottom, this.x + this.getWidth() + 1 - cornerRadius, styleBottom + 1, styleEdge);
         } else {
            GuiDrawUtils.fillRect(poseStack, this.x - 1, this.y, this.x, styleBottom, styleEdge);
            GuiDrawUtils.fillRect(poseStack, this.x + this.getWidth(), this.y, this.x + this.getWidth() + 1, styleBottom + 1, styleEdge);
            GuiDrawUtils.fillRect(poseStack, this.x - 1, styleBottom, this.x + this.getWidth() + 1, styleBottom + 1, styleEdge);
         }
      }
      if (UIModule.INSTANCE.lineSetting.getValue() && !GuiStyle.isStyled() && !fullLiquid) {
         float outlineHeight = (int)(this.height * expansionValue)
            + 0.5F;
         if (outlineHeight
            <= this.getHeaderHeight()
               + (2)) {
            outlineHeight = this.getHeaderHeight();
         }

         Color outlineColor = this.applyHeaderAlpha(headerColor);
         if (glassCorners) {
            GuiDrawUtils.drawRoundedRectOutline(
               poseStack,
               this.x,
               this.y,
               this.x + this.getWidth(),
               this.y + outlineHeight,
               cornerRadius,
               1.0F,
               outlineColor.hashCode()
            );
         } else {
            GuiDrawUtils.drawRectOutline(
               poseStack,
               this.x - 1,
               this.y - 1,
               this.x
                  + this.getWidth(),
               this.y + outlineHeight,
               outlineColor
            );
         }
      }

      poseStack.popPose();
      this.recoverScrollOffset();
      this.updateLayout();
      GuiDrawUtils.flush();
   }

   /**
    * Draws the rows again inside the rounded bottom corner bands of the glass
    * card. The straight part of the rows is already drawn above the corner
    * curve, so the last row fills the bottom of the panel and its corners are
    * cut by the same curve as the glass.
    */
   private void renderRoundedCornerRows(
      PoseStack poseStack,
      double mouseX,
      double mouseY,
      int contentTop,
      float cardBottom,
      float cornerRadius,
      float cornerStart
   ) {
      List<float[]> bands = ClientScreen.roundedClipBands(
         this.x,
         this.y,
         this.x + this.getWidth(),
         cardBottom,
         cornerRadius
      );
      for (float[] band : bands) {
         if (band[1] < cornerStart - 0.001F) {
            continue;
         }
         float bandTop = Math.max(
            Math.max(band[1], cornerStart),
            contentTop
         );
         float bandBottom = band[3];
         if (bandBottom <= bandTop) {
            continue;
         }
         GuiDrawUtils.flush();
         ScissorStack.pushBand(band[0], bandTop, band[2], bandBottom);
         try {
            for (GuiElement child : this.children) {
               if (!this.isChildVisible(child)) {
                  continue;
               }
               int childTop = this.y + child.getYOffset();
               int childBottom = childTop + child.getHeight();
               if (childBottom <= bandTop || childTop >= bandBottom) {
                  continue;
               }
               if (child.getYOffset() <= this.height
                  && child.getYOffset() + child.getHeight() >= 0) {
                  child.render(poseStack, mouseX, mouseY);
               }
            }
            GuiDrawUtils.flush();
         } finally {
            ScissorStack.pop();
         }
      }
   }

   public boolean isChildVisible(GuiElement child) {
      return true;
   }

   public void addChild(GuiElement child) {
      this.children.add(child);
   }

   public boolean isFullyExpanded() {
      return this.expanded && this.expansionAnimation.currentValue >= 1.0F;
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      return mouseX >= this.x
         && mouseX
            <= this.x
               + this.getWidth()
         && mouseY >= this.y
         && mouseY
            <= this.y
               + this.height;
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (this.isMouseOverHeader(mouseX, mouseY)
         && button == 1) {
         this.setExpanded(
            !this.expanded
         );
         if (GuiStyle.isFullLiquid()) {
            FullLiquidSounds.play(FullLiquidSounds.Sound.CLICK);
         }
      }

      if (this.expanded) {
         // Scrolled children can sit under the header (their hit box is
         // clamped to the panel). The header is the drag zone, so it must not
         // also click rows hidden behind it.
         boolean overHeader = this.isMouseOverHeader(mouseX, mouseY);
         for (GuiElement child : this.children) {
            // Hidden children (search filter) are also skipped by render(); without
            // this guard they kept receiving clicks at their stale offsets.
            if (!overHeader && this.isChildVisible(child)) {
               child.mouseClicked(mouseX, mouseY, button);
            }
         }
      }
   }

   public boolean registerChild(GuiElement child) {
      return this.getRegistry()
         .add(child);
   }

   @Override
   public void mouseReleased(double mouseX, double mouseY, int button) {
      // Always forward: a panel collapsed while a child was mid-drag (right
      // click on the header with the left button held) must still let that
      // child clear its drag state, otherwise the slider follows the cursor.
      for (GuiElement child : this.children) {
         child.mouseReleased(mouseX, mouseY, button);
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double scrollAmount) {
      if (!this.expanded
         || !this.isMouseOver(mouseX, mouseY)) {
         return false;
      }

      // Full Liquid (water.wtf DropdownGui): the wheel moves the whole column
      // in ClientScreen.mouseScrolled, not the rows inside the column.
      if (GuiStyle.isFullLiquid()) {
         return false;
      }

      // Innermost element wins: a scrollable child (item list, ...) consumes
      // the wheel before the panel moves its own content, otherwise both
      // scrolled at once.
      for (GuiElement child : this.children) {
         if (child.mouseScrolled(mouseX, mouseY, scrollAmount)) {
            return true;
         }
      }

      // Same guard as ORH's ScrollableView#canScroll: only take the wheel
      // when the content actually overflows. A short panel used to consume
      // the scroll anyway, so the panel underneath the cursor never moved.
      if (!this.heightLimitDisabled
         && this.contentHeight > this.height) {
         this.scrollOffset = this.scrollOffset
            + (int)(scrollAmount * 20.0D);
         return true;
      }

      return false;
   }

   @Override
   public void charTyped(char character) {
      if (this.expanded) {
         for (GuiElement child : this.children) {
            child.charTyped(character);
         }
      }
   }

   protected Color applyHeaderAlpha(Color color) {
      float alphaFactor = this.headerAlphaAnimation
               .getValue()
            * 0.5F
         + 0.5F;
      return ColorUtils.withAlpha(
         color,
         color.getAlpha()
            / 255.0F
            * alphaFactor
      );
   }

   public boolean isMouseOverHeader(double mouseX, double mouseY) {
      return mouseX >= this.x
         && mouseX
            <= this.x
               + this.getWidth()
         && mouseY >= this.y
         && mouseY
            <= this.y
               + this.getHeaderHeight();
   }

}
