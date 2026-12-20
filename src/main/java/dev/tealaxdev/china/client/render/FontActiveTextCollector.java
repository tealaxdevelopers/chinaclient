package dev.tealaxdev.china.client.render;

//#if MC_1_21_8
import java.util.function.Consumer;
import net.minecraft.network.chat.Style;

// ActiveTextCollector/TextAlignment/HoveredTextEffects only exist from 1.21.9.
// Keep the API used by ChatComponentMixin/GuiGraphicsMixin/ChatScreenMixin as a
// no-op so custom chat text and hovered-style lookup degrade cleanly.
public class FontActiveTextCollector implements Consumer<Style> {
   public static boolean customChatTextEnabled;

   public FontActiveTextCollector(
      Object parameters, Object graphics, Object hoveredTextEffects, Consumer<Style> styleConsumer
   ) {
   }

   @Override
   public void accept(Style style) {
   }

   public static class ClickableStyleFinder implements Consumer<Style> {
      public ClickableStyleFinder(
         double mouseX, double mouseY, boolean includeInsertions
      ) {
      }

      @Override
      public void accept(Style style) {
      }

      public Style result() {
         return null;
      }
   }
}


//#else
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.client.FontsModule;

import dev.tealaxdev.china.mixin.GuiGraphicsAccessor;
import java.util.function.Consumer;
import net.minecraft.client.gui.ActiveTextCollector;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.GuiGraphics.HoveredTextEffects;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiGraphicsExtractor.HoveredTextEffects;
//#endif
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;

public class FontActiveTextCollector implements Consumer<Style>, ActiveTextCollector {
   private static final FontsModule fontsModule;
   public static boolean customChatTextEnabled;
   private Parameters parameters;
   private final GuiGraphicsAccessor graphicsAccessor;
   private final HoveredTextEffects hoveredTextEffects;
   private final Consumer<Style> styleConsumer;

   @Override
   public void accept(TextAlignment alignment, int x, int y, Parameters parameters, FormattedCharSequence text) {
      boolean checkHoveredStyle = this.hoveredTextEffects.allowCursorChanges
         || this.hoveredTextEffects.allowTooltip
         || this.styleConsumer != null;
      float left = alignedX(alignment, x, text);
      float width = FontRenderer.INSTANCE
         .getWidth(text);
      float height = FontRenderer.INSTANCE
         .getHeight();
      if (checkHoveredStyle) {
         float mouseX = this.graphicsAccessor.cnclient$mouseX();
         float mouseY = this.graphicsAccessor.cnclient$mouseY();
         visitHoveredStyle(
            text, mouseX, mouseY, left, y, width, height, parameters, this
         );
      }

      if (ARGB.as8BitChannel(parameters.opacity()) != 0) {
         int color = ARGB.color(parameters.opacity(), -1);
         fontsModule.enqueueText(
            parameters.pose(), text, left, y, color, true
         );
      }
   }

   @Override
   public void defaultParameters(Parameters parameters) {
      this.parameters = parameters;
   }

   @Override
   public Parameters defaultParameters() {
      return this.parameters;
   }

   @Override
   public void acceptScrolling(Component text, int centerX, int left, int right, int top, int bottom, Parameters parameters) {
      int width = (int)FontRenderer.INSTANCE
         .getWidth(text.getVisualOrderText());
      int height = FontRenderer.INSTANCE
         .getHeight();
      this.defaultScrollingHelper(text, centerX, left, right, top, bottom, width, height, parameters);
   }

//#if MC_1_21_11
   public FontActiveTextCollector(Parameters parameters, GuiGraphics graphics, HoveredTextEffects hoveredTextEffects, Consumer<Style> styleConsumer) {
//#else
   public FontActiveTextCollector(Parameters parameters, GuiGraphicsExtractor graphics, HoveredTextEffects hoveredTextEffects, Consumer<Style> styleConsumer) {
//#endif
      this.parameters = parameters;
      this.graphicsAccessor = (GuiGraphicsAccessor)graphics;
      this.hoveredTextEffects = hoveredTextEffects;
      this.styleConsumer = styleConsumer;
   }

   static {
      fontsModule = (FontsModule)ClientContext.getModule(FontsModule.class);
      customChatTextEnabled = false;
   }

   static void visitHoveredStyle(
      FormattedCharSequence text, float mouseX, float mouseY, float left, float top, float width, float height, Parameters parameters, Consumer<Style> styleConsumer
   ) {
      ScreenRectangle scissor = parameters.scissor();
      if (scissor != null && (mouseX < scissor.left() || mouseX >= scissor.right() || mouseY < scissor.top() || mouseY >= scissor.bottom())) {
         return;
      }
      Vector2f localMouse = parameters.pose().invert(new Matrix3x2f()).transformPosition(new Vector2f(mouseX, mouseY));
      if (!containsPoint(localMouse.x(), localMouse.y(), left, top, left + width, top + height)) {
         return;
      }
      float relativeX = localMouse.x() - left;
      float relativeY = localMouse.y() - top;
      if (relativeY < 0.0F || relativeY >= height) {
         return;
      }
      // A per-glyph width taken from getWidth(singleCodepoint) carries the
      // renderer's rounding padding (+1px) on every glyph, so the running
      // advance drifts one pixel per character and the tail of a long line
      // becomes unhoverable. Measure prefixes instead: the padding appears in
      // both ends of the subtraction and cancels out, leaving no drift.
      StringBuilder measured = new StringBuilder();
      float[] advance = new float[]{0.0F};
      float[] previousWidth = new float[]{0.0F};
      text.accept(
         (index, style, codePoint) -> {
            measured.appendCodePoint(codePoint);
            float totalWidth = FontRenderer.INSTANCE
               .getWidth(measured.toString());
            float glyphWidth = Math.max(totalWidth - previousWidth[0], 0.0F);
            previousWidth[0] = totalWidth;
            if (relativeX >= advance[0] && relativeX < advance[0] + glyphWidth) {
               styleConsumer.accept(style);
               return false;
            } else {
               advance[0] += glyphWidth;
               return true;
            }
         }
      );
   }

   private static float alignedX(
      TextAlignment alignment, float x, FormattedCharSequence text
   ) {
      float width = FontRenderer.INSTANCE.getWidth(text);
      return switch (alignment) {
         case LEFT -> x;
         case CENTER -> x - width / 2.0F;
         case RIGHT -> x - width;
      };
   }

   private static boolean containsPoint(
      float x, float y, float left, float top, float right, float bottom
   ) {
      return x >= left && x < right && y >= top && y < bottom;
   }

   @Override
   public void accept(Style style) {
      if (this.hoveredTextEffects.allowTooltip && style.getHoverEvent() != null) {
         this.graphicsAccessor.cnclient$hoverStyle(style);
      }

      if (this.hoveredTextEffects.allowCursorChanges && style.getClickEvent() != null) {
         this.graphicsAccessor.cnclient$clickStyle(style);
      }

      if (this.styleConsumer != null) {
         this.styleConsumer.accept(style);
      }
   }

   public static class ClickableStyleFinder implements ActiveTextCollector {
      private static final Parameters DEFAULT_PARAMETERS;
      private final float mouseX;
      private final float mouseY;
      private final boolean includeInsertions;
      private Parameters parameters = DEFAULT_PARAMETERS;
      private Style result;
      private final Consumer<Style> clickableStyleConsumer;

      public ClickableStyleFinder(double mouseX, double mouseY, boolean includeInsertions) {
         this.includeInsertions = includeInsertions;
         this.clickableStyleConsumer = style -> {
            if (style.getClickEvent() != null
               || this.includeInsertions && style.getInsertion() != null) {
               this.result = style;
            }
         };
         this.mouseX = (float)mouseX;
         this.mouseY = (float)mouseY;
      }

      @Override
      public Parameters defaultParameters() {
         return this.parameters;
      }

      @Override
      public void defaultParameters(Parameters parameters) {
         this.parameters = parameters;
      }

      @Override
      public void accept(TextAlignment alignment, int x, int y, Parameters parameters, FormattedCharSequence text) {
         float left = FontActiveTextCollector.alignedX(alignment, x, text);
         FontActiveTextCollector.visitHoveredStyle(
            text,
            this.mouseX,
            this.mouseY,
            left,
            y,
            FontRenderer.INSTANCE
               .getWidth(text),
            FontRenderer.INSTANCE
               .getHeight(),
            parameters,
            this.clickableStyleConsumer
         );
      }

      @Override
      public void acceptScrolling(Component text, int centerX, int left, int right, int top, int bottom, Parameters parameters) {
         int width = (int)FontRenderer.INSTANCE
            .getWidth(text);
         int height = FontRenderer.INSTANCE
            .getHeight();
         this.defaultScrollingHelper(text, centerX, left, right, top, bottom, width, height, parameters);
      }

      public Style result() {
         return this.result;
      }

      static {
         DEFAULT_PARAMETERS = new Parameters(new Matrix3x2f());
      }

   }
}

//#endif
