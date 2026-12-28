package dev.tealaxdev.china.client.gui.components;

import java.awt.Color;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;

import dev.tealaxdev.china.client.utils.InterpolatedFloat;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.gui.CloseState;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.gui.CursorType;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.render.FontRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import net.minecraft.util.Mth;
import java.util.regex.Matcher;
public class NumericSettingComponent<N extends Number> extends SettingComponent<N> {
   private static final NumberFormat NUMBER_FORMAT;
   private final InterpolatedFloat sliderFillAnimation = new InterpolatedFloat(
      6.0F,
      false
   );
   private final ElapsedTimer cursorBlinkTimer = new ElapsedTimer();
   private int sliderX;
   private int sliderY;
   private boolean dragging;
   private boolean cursorVisible = false;
   private float fullLiquidSlider;
   private boolean fullLiquidSliderInit;
   private float sliderFillWidth;
   private String inputText = "";

   @Override
   public int getBaseHeight() {
      return GuiStyle.isFullLiquid() ? FullLiquidStyle.SLIDER_ROW_HEIGHT : super.getBaseHeight();
   }

   /** water.wtf DropdownGui slider row: label left, value right, 3px track at the bottom. */
   private void renderFullLiquid(PoseStack poseStack) {
      String unitText = this.numberSetting.getUnit();
      String valueText = ((NUMBER_FORMAT.format((this.setting.getValue()).doubleValue())) + "\u0001")
         .replaceFirst("\u0001", Matcher.quoteReplacement(String.valueOf(unitText)));
      if (this.setting.shouldDisplayBoundaryLabel()) {
         valueText = this.setting.getBoundaryLabel();
      }
      String shownValue = this.editing ? this.inputText + this.getBlinkingCursor() : valueText;
      float x = this.panel.getX();
      float y = this.panel.getY() + this.yOffset;
      float left = x + 8.0F;
      float right = x + this.panel.getWidth() - 8.0F;
      float textY = y + 8.0F - this.getHoverAnimationValue();
      FontRenderer.INSTANCE.drawWithShadow(
         poseStack, this.setting.getName(), left, textY, FullLiquidStyle.TEXT_SETTING
      );
      FontRenderer.INSTANCE.drawWithShadow(
         poseStack, shownValue, right - FontRenderer.INSTANCE.getWidth(shownValue), textY, Color.WHITE
      );
      float trackWidth = right - left;
      double minValue = this.numberSetting.getMinimumValue().doubleValue();
      double maxValue = this.numberSetting.getMaximumValue().doubleValue();
      float frac = maxValue > minValue
         ? (float)((this.setting.getValue().doubleValue() - minValue) / (maxValue - minValue))
         : 0.0F;
      frac = Mth.clamp(frac, 0.0F, 1.0F);
      if (!this.fullLiquidSliderInit) {
         this.fullLiquidSlider = frac;
         this.fullLiquidSliderInit = true;
      } else {
         this.fullLiquidSlider = FullLiquidStyle.approach(this.fullLiquidSlider, frac);
      }
      float shown = Mth.clamp(this.fullLiquidSlider, 0.0F, 1.0F);
      float trackY = y + FullLiquidStyle.SLIDER_ROW_HEIGHT - 7.0F;
      GuiDrawUtils.fillRoundedRect(
         poseStack, left, trackY, right, trackY + 3.0F, 1.0F, FullLiquidStyle.TOGGLE_OFF.hashCode()
      );
      float fillRight = Math.min(right, left + Math.max(2.0F, trackWidth * shown));
      GuiDrawUtils.fillRoundedRect(
         poseStack, left, trackY, fillRight, trackY + 3.0F, 1.0F, GuiStyle.accentSolid().hashCode()
      );
   }

   private String getBlinkingCursor() {
      if (this.cursorBlinkTimer
         .hasElapsed(500L)) {
         this.cursorVisible = !this.cursorVisible;
         this.cursorBlinkTimer.reset();
      }

      return this.cursorVisible
            && this.editing
         ? "_"
         : "";
   }

   @Override
   public void keyPressed(int keyCode) {
      if (this.isUnavailable() || !this.editing || !this.parentCloseState.isOpen()) {
         return;
      }

      switch (keyCode) {
         case 256:
            this.editing = false;
            ClientContext.getClickGui()
               .suppressEscapeClose();
            break;
         case 257:
         case 335:
            this.commitEditedValue();
            break;
         case 86:
            // Ctrl + V: a value copied from chat or a config had to be
            // retyped because the field only handled typed characters.
            if (KeyUtils.isControlDown()) {
               String clipboard = ClientAccess.mc().keyboardHandler.getClipboard();
               if (clipboard != null) {
                  for (int index = 0; index < clipboard.length(); index++) {
                     char pastedCharacter = clipboard.charAt(index);
                     this.appendNumericCharacter(pastedCharacter == ',' ? '.' : pastedCharacter);
                  }
               }
            }
            break;
         case 259:
            if (!this.inputText.isEmpty()) {
               this.inputText = this.inputText
                  .substring(0, this.inputText.length() - 1);
            }
      }
   }

   private static double roundSliderValue(double value) {
      return new BigDecimal(value).setScale(4,
         RoundingMode.HALF_UP
      ).doubleValue();
   }

   public NumericSettingComponent(Panel panel, CloseState parentCloseState, NumberSetting<N> setting) {
      super(panel, parentCloseState, setting);
      this.numberSetting = setting;
   }

   @Override
   public void resetViewState() {
      super.resetViewState();
      // A close mid-drag never delivers mouseReleased; stale dragging would
      // mutate the setting from the cursor position on the next reopen.
      this.dragging = false;
      this.inputText = "";
      this.cursorVisible = false;
      this.cursorBlinkTimer.reset();
   }

   static {
      NUMBER_FORMAT = NumberFormat.getNumberInstance();
      NUMBER_FORMAT.setMinimumFractionDigits(1);
      NUMBER_FORMAT.setMaximumFractionDigits(4);
      NUMBER_FORMAT.setGroupingUsed(false);
   }

   private final NumberSetting<N> numberSetting;

   private void commitEditedValue() {
      this.editing = false;
      if (this.inputText.isBlank()) {
         return;
      }

      try {
         // Dispatch on the declared type (from the bounds), not the current
         // value's class: a stale config can box the value differently, and
         // Long/Short/Byte settings fell through the old switch and silently
         // discarded the typed input.
         Class<?> valueType = this.numberSetting.getDeclaredNumberType();
         if (valueType == Integer.class) {
            this.numberSetting
               .setNumber(
                  Math.round(
                     Double.parseDouble(this.inputText)
                  )
               );
         } else if (valueType == Float.class) {
            this.numberSetting
               .setNumber(
                  Float.parseFloat(this.inputText + "f")
               );
         } else if (valueType == Double.class) {
            this.numberSetting
               .setNumber(
                  Double.parseDouble(this.inputText + "d")
               );
         } else {
            // Long/Short/Byte: setNumber converts the parsed double.
            this.numberSetting
               .setNumber(
                  Double.parseDouble(this.inputText)
               );
         }
      } catch (Exception ignoredException) {
      }
   }

   @Override
   public void render(PoseStack poseStack, double mouseX, double mouseY) {
      if (this.isUnavailable()) {
         if (this.editing
            && this.getClickGui()
                  .getEditingSetting()
               == this) {
            this.getClickGui()
               .setEditingSetting(null);
         }

         this.editing = false;
         return;
      }

      super.render(poseStack, mouseX, mouseY);
      if (this.hovered
         && this.editing) {
         ClientScreen.cursor = CursorType.INPUT;
      }
      if (GuiStyle.isFullLiquid()) {
         this.renderFullLiquid(poseStack);
         return;
      }

      GuiDrawUtils.fillRect(
         poseStack,
         this.sliderX
            + this.getHorizontalPadding(),
         this.sliderY
            + 0.5F,
         (int)(
            this.sliderX
               + Mth.clamp(
                  this.sliderFillAnimation
                     .updateAndGet(),
                  0.0F,
                  this.panel
                        .getWidth()
                     - (3)
               )
               + 2.0F
         ),
         this.sliderY
               + this.getHeight()
            - 0.5F,
         GuiStyle.accentFill()
      );
      String unitText = this.numberSetting.getUnit();
      String valueText = ((NUMBER_FORMAT.format((this.setting.getValue()).doubleValue())) + "\u0001")
         .replaceFirst("\u0001", Matcher.quoteReplacement(String.valueOf(unitText)));
      if (this.setting
         .shouldDisplayBoundaryLabel()) {
         valueText = this.setting
            .getBoundaryLabel();
      }

      String displayText;
      if (this.editing) {
         displayText = this.inputText;
      } else {
         displayText = String.format("%s: %s", this.setting.getName(), valueText);
      }

      String editingCursorText = this.editing ? "_" : "";

      this.renderWithTextScroll(
         poseStack,
         (String.valueOf(displayText) + "\u0001").replaceFirst("\u0001", editingCursorText),
         () -> FontRenderer.INSTANCE
            .drawWithShadow(
               poseStack,
               (displayText + "\u0001").replaceFirst("\u0001", this.getBlinkingCursor()),
               this.panel
                     .getX()
                  + (4),
               this.panel
                     .getY()
                  + this.getTextYOffset()
                  - this.getHoverAnimationValue()
                  + this.yOffset,
               this.getUiModule()
                  .textColorSetting
                  .getValue()
            )
      );
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (this.isUnavailable()) {
         this.editing = false;
         return;
      }

      super.mouseClicked(mouseX, mouseY, button);
      if (this.isMouseOver(mouseX, mouseY)
         && button == 0
         && this.parentCloseState
            .isOpen()) {
         if (this.editing) {
            this.commitEditedValue();
         } else {
            this.dragging = true;
         }
      }

      if (this.isMouseOver(mouseX, mouseY)
         && button == 1
         && this.parentCloseState
            .isOpen()) {
         this.editing = !this.editing;
         if (this.editing) {
            if (this.getClickGui()
                     .getEditingSetting()
                  != null
               && this.getClickGui()
                     .getEditingSetting()
                  != this) {
               this.getClickGui()
                  .getEditingSetting()
                  .editing = false;
            }

            this.getClickGui()
               .setEditingSetting(this);
            this.inputText = (this.setting
                  .getValue())
               .toString();
         } else if (this.getClickGui()
               .getEditingSetting()
            == this) {
            this.commitEditedValue();
            this.getClickGui()
               .setEditingSetting(null);
         }
      }
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      return super.isMouseOver(mouseX, mouseY)
         || this.dragging;
   }

   @Override
   public void update(double mouseX, double mouseY) {
      if (this.isUnavailable()) {
         InterpolatedFloat sliderAnimation = this.sliderFillAnimation;
         sliderAnimation.setValue(0.0F);
      }

      this.sliderY = this.panel
            .getY()
         + this.yOffset;
      this.sliderX = this.panel
         .getX();
      double sliderWidth = this.getPanel()
            .getWidth()
         - (2);
      double mouseOffset = Math.min(
         sliderWidth, Math.max(0.0, mouseX - this.sliderX)
      );
      double minimumValue = (this.setting
            .getMinimumValue())
         .doubleValue();
      double maximumValue = (this.setting
            .getMaximumValue())
         .doubleValue();
      // min == max (or inverted bounds) would divide by zero and feed NaN into
      // the slider animation.
      double valueRange = Math.max(maximumValue - minimumValue, 1.0E-9D);
      double roundingStep = (this.setting.getValue())
            .getClass()
            .getSimpleName()
            .equalsIgnoreCase("Integer")
         ? 1.0D
         : 0.1D;
      this.sliderFillWidth = (float)(
         sliderWidth
            * (
               (
                     roundingStep == 1.0D
                        ? (this.setting.getValue())
                           .intValue()
                        : (this.setting.getValue())
                           .floatValue()
                  )
                  - minimumValue
            )
            / valueRange
      );
      if (this.dragging) {
         if (mouseOffset == 0.0) {
            if (roundingStep == 1.0D) {
               this.numberSetting
                  .setNumber(
                     (int)(this.setting
                           .getMinimumValue())
                        .floatValue()
                  );
            } else {
               this.numberSetting
                  .setNumber(
                     (this.setting
                           .getMinimumValue())
                        .floatValue()
                  );
            }
         } else {
            float mappedValue = (float)(mouseOffset / sliderWidth * valueRange + minimumValue);
            float roundingFactor = (float)(1.0D / roundingStep);
            double clampedValue = Math.max(minimumValue, Math.min(maximumValue, mappedValue));
            if (roundingStep == 0.1D) {
               this.numberSetting
                  .setNumber(
                     roundSliderValue((float)Math.round(clampedValue * roundingFactor) / roundingFactor)
                  );
            } else {
               // Integer setting: convertToValueType() truncates, so a raw
               // 49.99 would land on 49 - snap to the nearest whole step first.
               this.numberSetting
                  .setNumber(
                     Math.round(clampedValue)
                  );
            }
         }
      }

      if ((this.setting.getValue()).floatValue()
         >= (this.setting
               .getMaximumValue())
            .floatValue()) {
         this.sliderFillWidth = this.getPanel()
               .getWidth()
            - (2);
      }

      // The setTarget below would immediately override the reset, so only
      // animate the fill while the slider is actually available.
      if (!this.isUnavailable()) {
         this.sliderFillAnimation
            .setTarget(
               this.sliderFillWidth
            );
      }
   }

   @Override
   public void mouseReleased(double mouseX, double mouseY, int button) {
      this.dragging = false;
   }

   @Override
   public void charTyped(char character) {
      if (this.isUnavailable()
         || !this.editing
         || !this.parentCloseState.isOpen()) {
         return;
      }

      this.appendNumericCharacter(
         character == ',' ? '.' : character
      );
   }

   /**
    * Appends one character when it keeps the text parseable: digits always, a
    * single decimal point, and a minus sign only at the start.
    *
    * @param character character to append
    */
   private void appendNumericCharacter(char character) {
      if (!FontRenderer.containsCharacter("1234567890.-", character)) {
         return;
      }
      if (character == '.' && this.inputText.indexOf('.') >= 0) {
         return;
      }
      if (character == '-' && !this.inputText.isEmpty()) {
         return;
      }

      this.inputText = this.inputText + character;
   }

}
