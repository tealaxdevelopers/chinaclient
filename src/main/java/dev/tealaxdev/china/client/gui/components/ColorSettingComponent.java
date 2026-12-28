package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.gui.CloseState;
import dev.tealaxdev.china.client.gui.GuiElement;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.gui.components.ColorActionButton;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.gui.CursorType;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.ClampedInterpolatedFloat;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.InterpolatedFloat;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public class ColorSettingComponent extends SettingComponent<Color> implements CloseState {
   private static final int SLIDER_HEIGHT = 6;
   private static final int CONTROL_GAP = 5;
   private final List<GuiElement> controls = new ArrayList<>(4);
   public final ElapsedTimer invalidPasteTimer = new ElapsedTimer();
   public final ElapsedTimer pasteTimer = new ElapsedTimer();
   public final ElapsedTimer copyTimer = new ElapsedTimer();
   private boolean expanded;
   private boolean draggingSaturationBrightness;
   private boolean draggingHue;
   private boolean draggingAlpha;
   private final float[] hsb = new float[3];
   protected final InterpolatedFloat saturationMarkerX = new InterpolatedFloat(0.35F, true);
   protected final InterpolatedFloat brightnessMarkerY = new InterpolatedFloat(0.35F, true);
   protected final InterpolatedFloat hueMarkerX = new InterpolatedFloat(0.35F, true);
   protected final InterpolatedFloat alphaMarkerX = new InterpolatedFloat(0.35F, true);
   private final ClampedInterpolatedFloat markerContrast = new ClampedInterpolatedFloat(0.35F, false);
   private final ClampedInterpolatedFloat markerExpansion = new ClampedInterpolatedFloat(0.35F, true);
   // Last stored colour the picker saw or wrote: a different base value means
   // something outside the picker changed the setting.
   private Color lastObservedBaseColor;

   public ColorSettingComponent(Panel panel, CloseState parent, Setting<Color> setting) {
      super(panel, parent, (ColorSetting)setting);
      int controlsY = this.yOffset + this.getBaseHeight() + 3 + this.pickerSize() + this.getControlSectionOffset();
      this.controls.add(new CopyControl(controlsY, this));
      this.controls.add(new PasteControl(controlsY, this));
      if (!((ColorSetting)setting).isThemeColor()) {
         this.controls.add(new SyncControl(this));
      }
      this.controls.add(new RainbowControl(this));
   }

   @Override
   public void init() {
      // Seed from the stored colour, not the derived display value: hsb is the
      // picker's edit buffer and the render loop adopts base changes into it.
      // Seeding from a synced/rainbow value made turning Sync off overwrite the
      // user's saved colour with the theme colour on the next frame.
      Color baseColor = ((ColorSetting)this.setting).getBaseValue();
      this.updateHsbFromColor(baseColor != null ? baseColor : this.setting.getValue());
      this.lastObservedBaseColor = baseColor;
      this.controls.forEach(GuiElement::init);
   }

   @Override
   public void resetViewState() {
      super.resetViewState();
      this.expanded = false;
      this.draggingSaturationBrightness = false;
      this.draggingHue = false;
      this.draggingAlpha = false;
   }

   @Override
   public boolean isClosed() {
      return this.parentCloseState.isClosed() || !this.expanded;
   }

   private Color getSelectedColor() {
      int alpha = (this.setting.getValue()).getAlpha();
      return ColorUtils.withAlpha(Color.getHSBColor(this.hsb[0], this.hsb[1], this.hsb[2]), alpha);
   }

   @Override
   public int getHeight() {
      if (!this.expanded || this.isUnavailable()) {
         return super.getHeight();
      }
      int toggleRows = this.controls.size() - 2;
      int controlsHeight = this.getBaseHeight() + toggleRows * (this.getBaseHeight() + 3);
      return this.getBaseHeight() + 3 + this.pickerSize() + this.getControlSectionOffset() + controlsHeight;
   }

   @Override
   public void keyPressed(int keyCode) {
      if (this.isUnavailable()) {
         return;
      }
      this.controls.forEach(control -> control.keyPressed(keyCode));
      super.keyPressed(keyCode);
   }

   private float getPickerY() {
      return this.panel.getY() + this.yOffset;
   }

   private float getPickerX() {
      return this.panel.getX();
   }

   private int pickerSize() {
      return Math.max(0, this.panel.getWidth() - 10);
   }

   private int getControlSectionOffset() {
      int hueAndGap = CONTROL_GAP + SLIDER_HEIGHT;
      int alphaAndGap = this.setting.opaqueColor ? 0 : CONTROL_GAP + SLIDER_HEIGHT;
      return hueAndGap + alphaAndGap + CONTROL_GAP;
   }

   private Color getAccentColor() {
      return ColorUtils.withAlpha(GuiStyle.accentSolid(), 255);
   }

   private void renderPreviewCheckerboard(PoseStack poses) {
      int x = (int)this.getPickerX() + this.panel.getWidth() - (GuiStyle.isFullLiquid() ? 12 : 11);
      int y = (int)this.getPickerY() + 2;
      int light = 0xFFFFFFFF;
      int dark = 0xFFAAAAAA;
      for (int row = 0; row < 2; row++) {
         for (int column = 0; column < 2; column++) {
            int color = (row + column) % 2 == 0 ? light : dark;
            GuiDrawUtils.fillRect(poses, x + column * 4, y + row * 4, x + column * 4 + 4, y + row * 4 + 4, color);
         }
      }
   }

   private int squareY() {
      return (int)this.getPickerY() + this.getBaseHeight() + 3;
   }

   private int hueY() {
      return this.squareY() + this.pickerSize() + CONTROL_GAP;
   }

   private int alphaY() {
      return this.hueY() + SLIDER_HEIGHT + CONTROL_GAP;
   }

   private int controlsY() {
      int lastSliderBottom = this.setting.opaqueColor
         ? this.hueY() + SLIDER_HEIGHT
         : this.alphaY() + SLIDER_HEIGHT;
      return lastSliderBottom + CONTROL_GAP;
   }

   private void renderAlphaSlider(PoseStack poses, int x, int y, int width, Color color, float alpha) {
      int cell = 4;
      for (int left = 0; left < width; left += cell) {
         for (int top = 0; top < SLIDER_HEIGHT; top += cell) {
            int checker = ((left / cell + top / cell) & 1) == 0 ? 0xFFFFFFFF : 0xFF999999;
            GuiDrawUtils.fillRect(poses, x + left, y + top, Math.min(x + width, x + left + cell),
               Math.min(y + SLIDER_HEIGHT, y + top + cell), checker);
         }
      }
      int rgb = color.getRGB() & 0x00FFFFFF;
      GuiDrawUtils.fillHorizontalGradient(poses, x, y, width, SLIDER_HEIGHT, rgb | 0xFF000000, rgb);
      this.alphaMarkerX.setTarget((width - 1) * (1.0F - alpha));
      float markerX = x + this.alphaMarkerX.updateAndGet();
      Color outline = this.draggingAlpha ? Color.WHITE : this.getAccentColor();
      GuiDrawUtils.fillRect(poses, markerX - 1.0F, y - 1.0F, markerX + 2.0F, y + SLIDER_HEIGHT + 1.0F, outline);
      GuiDrawUtils.fillRect(poses, markerX, y, markerX + 1.0F, y + SLIDER_HEIGHT, Color.WHITE);
   }

   private void updateControls(double mouseX, double mouseY) {
      int controlY = this.controlsY();
      for (GuiElement control : this.controls) {
         if (!(control instanceof ColorActionButton)) {
            controlY += this.getBaseHeight() + 3;
         }
         control.setYOffset(controlY - this.panel.getY());
         control.update(mouseX, mouseY);
      }
   }

   @Override
   public void render(PoseStack poses, double mouseX, double mouseY) {
      super.render(poses, mouseX, mouseY);
      if (this.isUnavailable() || !this.expanded) {
         this.saturationMarkerX.setValue(0.0F);
         this.brightnessMarkerY.setValue(0.0F);
         this.hueMarkerX.setValue(0.0F);
         this.alphaMarkerX.setValue(0.0F);
      }
      if (this.isUnavailable()) {
         return;
      }

      this.renderWithTextScroll(poses, this.setting.getName(), () -> FontRenderer.INSTANCE.drawWithShadow(
         poses, this.setting.getName(), this.getContentX(),
         this.panel.getY() + this.getTextYOffset() - this.getHoverAnimationValue() + this.yOffset,
         (GuiStyle.isFullLiquid() ? FullLiquidStyle.TEXT_SETTING : this.getUiModule().textColorSetting.getValue())
      ));
      float previewX = this.getPickerX() + this.panel.getWidth() - (GuiStyle.isFullLiquid() ? 12 : 11);
      float previewY = this.getPickerY() + 2;
      if (!this.setting.opaqueColor) {
         this.renderPreviewCheckerboard(poses);
      }
      GuiDrawUtils.fillRect(poses, previewX, previewY, previewX + 8, previewY + 8, this.setting.getValue());
      if (!this.expanded) {
         return;
      }

      int size = this.pickerSize();
      int squareX = (int)this.getPickerX() + 5;
      int squareY = this.squareY();
      int alpha = (this.setting.getValue()).getAlpha();
      ColorSetting colorSetting = (ColorSetting)this.setting;
      boolean draggingPicker = this.draggingSaturationBrightness || this.draggingHue || this.draggingAlpha;
      Color currentBaseColor = colorSetting.getBaseValue();
      if (!draggingPicker
         && this.lastObservedBaseColor != null
         && currentBaseColor != null
         && !this.lastObservedBaseColor.equals(currentBaseColor)) {
         // The stored colour changed outside the picker (config or preset load,
         // command, another screen). Adopt it into the hue/saturation cache
         // instead of overwriting it with the stale picker state below.
         this.updateHsbFromColor(currentBaseColor);
      }
      if (this.draggingSaturationBrightness) {
         ClientScreen.cursor = CursorType.POINTER;
         this.hsb[1] = (float)Mth.clamp((mouseX - squareX) / Math.max(size - 1, 1), 0.0, 1.0);
         this.hsb[2] = 1.0F - (float)Mth.clamp((mouseY - squareY) / Math.max(size - 1, 1), 0.0, 1.0);
      } else if (this.draggingHue) {
         ClientScreen.cursor = CursorType.POINTER;
         this.hsb[0] = (float)Mth.clamp((mouseX - squareX) / Math.max(size - 1, 1), 0.0, 1.0);
      } else if (this.draggingAlpha && !this.setting.opaqueColor) {
         ClientScreen.cursor = CursorType.POINTER;
         alpha = Math.round((1.0F - (float)Mth.clamp((mouseX - squareX) / Math.max(size - 1, 1), 0.0, 1.0)) * 255.0F);
      }

      int hueColor = Color.HSBtoRGB(this.hsb[0], 1.0F, 1.0F);
      GuiDrawUtils.fillRect(poses, squareX, squareY, squareX + size, squareY + size, hueColor);
      GuiDrawUtils.fillGradientRect(poses.last().pose(), squareX, squareY, size, size,
         0xFFFFFFFF, hueColor, 0xFF000000, 0xFF000000);
      Matrix4f matrix = poses.last().pose();
      int hueX = squareX;
      int hueY = this.hueY();
      int[] hueColors = {
         0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF,
         0xFF0000FF, 0xFFFF00FF, 0xFFFF0000
      };
      GuiDrawUtils.fillHorizontalGradient(matrix, hueX, hueY, size, SLIDER_HEIGHT, hueColors);
      this.hueMarkerX.setTarget(this.hsb[0] * Math.max(size - 1, 0));
      float hueMarker = hueX + this.hueMarkerX.updateAndGet();
      Color hueOutline = this.draggingHue ? Color.WHITE : this.getAccentColor();
      GuiDrawUtils.fillRect(poses, hueMarker - 1.0F, hueY - 1.0F, hueMarker + 2.0F,
         hueY + SLIDER_HEIGHT + 1.0F, hueOutline);
      GuiDrawUtils.fillRect(poses, hueMarker, hueY, hueMarker + 1.0F, hueY + SLIDER_HEIGHT, Color.WHITE);

      Color selectedColor = Color.getHSBColor(this.hsb[0], this.hsb[1], this.hsb[2]);
      if (!this.setting.opaqueColor) {
         this.renderAlphaSlider(poses, hueX, this.alphaY(), size, selectedColor, alpha / 255.0F);
      }

      this.saturationMarkerX.setTarget(this.hsb[1] * Math.max(size - 1, 0));
      this.brightnessMarkerY.setTarget((1.0F - this.hsb[2]) * Math.max(size - 1, 0));
      float markerX = squareX + this.saturationMarkerX.updateAndGet();
      float markerY = squareY + this.brightnessMarkerY.updateAndGet();
      this.markerExpansion.setTarget(this.draggingSaturationBrightness ? 1.0F : 0.0F);
      float markerSize = 3.0F + this.markerExpansion.updateAndGet();
      float luminance = (0.2126F * selectedColor.getRed() + 0.7152F * selectedColor.getGreen()
         + 0.0722F * selectedColor.getBlue()) / 255.0F;
      this.markerContrast.setTarget(luminance > 0.5F ? 1.0F : 0.0F);
      int markerOutline = this.markerContrast.updateAndGet() > 0.5F ? Color.BLACK.getRGB() : Color.WHITE.getRGB();
      GuiDrawUtils.fillRect(poses, markerX - markerSize, markerY - markerSize,
         markerX + markerSize + 1.0F, markerY + markerSize + 1.0F, markerOutline);
      GuiDrawUtils.fillRect(poses, markerX - markerSize + 1.0F, markerY - markerSize + 1.0F,
         markerX + markerSize, markerY + markerSize, selectedColor.darker());

      this.updateControls(mouseX, mouseY);
      this.controls.forEach(control -> control.render(poses, mouseX, mouseY));
      boolean rainbow = colorSetting.isRainbow();
      boolean derivedColor = rainbow || colorSetting.isSynced();
      Color value = ColorUtils.withAlpha(selectedColor, this.setting.opaqueColor ? 255 : alpha);
      // Setting compares by reference, so writing a fresh Color every frame
      // would fire the change callback (and config churn) continuously.
      // getValue() is time-dependent while rainbow is active (and theme-derived
      // while synced), so the equality check never settles: write only on
      // interaction, otherwise the animated colour overwrites the base colour
      // the user picked every single frame.
      if ((!derivedColor || draggingPicker)
         && !value.equals(colorSetting.getBaseValue())) {
         this.setting.setValue(value);
      }
      if (rainbow && !draggingPicker) {
         Color displayed = this.setting.getValue();
         this.hsb[0] = Color.RGBtoHSB(displayed.getRed(), displayed.getGreen(), displayed.getBlue(), null)[0];
      }
      this.lastObservedBaseColor = colorSetting.getBaseValue();
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      return super.isMouseOver(mouseX, mouseY) || this.draggingHue || this.draggingSaturationBrightness || this.draggingAlpha;
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (this.isUnavailable()) {
         return;
      }
      if (button == 1 && this.isHeaderHovered(mouseX, mouseY)) {
         this.expanded = !this.expanded;
      }
      if (!this.expanded) {
         super.mouseClicked(mouseX, mouseY, button);
         return;
      }
      this.controls.forEach(control -> control.mouseClicked(mouseX, mouseY, button));
      if (button == 0) {
         int left = (int)this.getPickerX() + 5;
         int top = this.squareY();
         int size = this.pickerSize();
         if (inside(mouseX, mouseY, left, top, size, size)) {
            this.draggingSaturationBrightness = true;
         } else if (inside(mouseX, mouseY, left, this.hueY(), size, SLIDER_HEIGHT)) {
            this.draggingHue = true;
         } else if (!this.setting.opaqueColor && inside(mouseX, mouseY, left, this.alphaY(), size, SLIDER_HEIGHT)) {
            this.draggingAlpha = true;
         }
      }
      super.mouseClicked(mouseX, mouseY, button);
   }

   private static boolean inside(double x, double y, int left, int top, int width, int height) {
      return x >= left && x < left + width && y >= top && y < top + height;
   }

   public boolean isHeaderHovered(double mouseX, double mouseY) {
      return mouseX > this.panel.getX() && mouseX < this.panel.getX() + this.panel.getWidth()
         && mouseY > this.panel.getY() + this.yOffset
         && mouseY < this.panel.getY() + this.yOffset + this.getBaseHeight();
   }

   @Override
   public void charTyped(char character) {
      if (this.isUnavailable()) {
         return;
      }
      this.controls.forEach(control -> control.charTyped(character));
      super.charTyped(character);
   }

   @Override
   public void mouseReleased(double mouseX, double mouseY, int button) {
      this.draggingSaturationBrightness = false;
      this.draggingHue = false;
      this.draggingAlpha = false;
      if (this.isUnavailable()) {
         return;
      }
      this.controls.forEach(control -> control.mouseReleased(mouseX, mouseY, button));
      super.mouseReleased(mouseX, mouseY, button);
   }

   private void updateHsbFromColor(Color color) {
      float[] components = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
      System.arraycopy(components, 0, this.hsb, 0, this.hsb.length);
   }

   private static class SyncControl extends BooleanSettingComponent {
      SyncControl(ColorSettingComponent editor) {
         super(editor.panel, editor, new BooleanSetting("", ((ColorSetting)editor.setting).isSynced()));
         this.setting.setChangeCallback(() -> ((ColorSetting)editor.setting).setSynced(this.setting.getValue()));
         this.addFlags(ComponentFlag.PADDING_SHIFT);
      }

      @Override
      public void init() {
         ColorSettingComponent editor = (ColorSettingComponent)this.parentCloseState;
         this.setting.setValue(((ColorSetting)editor.getSetting()).isSynced());
      }

      @Override
      public void render(PoseStack poses, double mouseX, double mouseY) {
         super.render(poses, mouseX, mouseY);
         drawCenteredLabel(poses, "Sync", this.panel, this.yOffset, this.getTextYOffset(), this.getHoverAnimationValue(),
            (GuiStyle.isFullLiquid() ? FullLiquidStyle.TEXT_SETTING : this.getUiModule().textColorSetting.getValue()));
      }
   }

   private static class PasteControl extends ColorActionButton {
      PasteControl(int yOffset, ColorSettingComponent editor) {
         super(yOffset, editor, "Paste", () -> {
            try {
               Color pasted = ColorUtils.parseHexColor(ClientAccess.mc().keyboardHandler.getClipboard().trim());
               editor.updateHsbFromColor(pasted);
               editor.setting.setValue(pasted);
               editor.pasteTimer.reset();
            } catch (RuntimeException failure) {
               editor.invalidPasteTimer.reset();
            }
         });
      }

      @Override
      public float getLabelOffsetX() {
         return this.panel.getWidth() * 0.75F - FontRenderer.INSTANCE.getWidth(this.getName()) / 2.0F;
      }

      @Override
      public String getName() {
         if (!this.editor.invalidPasteTimer.hasElapsed(1000L)) {
            return "Invalid";
         }
         return this.editor.pasteTimer.hasElapsed(1000L) ? super.getName() : "Pasted";
      }

      @Override
      public void render(PoseStack poses, double mouseX, double mouseY) {
         if (this.editor.isUnavailable()) {
            return;
         }
         GuiDrawUtils.fillRect(poses, this.panel.getX() + this.panel.getWidth() / 2.0F,
            this.panel.getY() + this.yOffset, this.panel.getX() + this.panel.getWidth(),
            this.panel.getY() + this.yOffset + this.getHeight(), GuiStyle.accentFill());
         super.render(poses, mouseX, mouseY);
      }
   }

   private static class CopyControl extends ColorActionButton {
      CopyControl(int yOffset, ColorSettingComponent editor) {
         super(yOffset, editor, "Copy", () -> {
            ClientAccess.mc().keyboardHandler.setClipboard(ColorUtils.toHex(editor.getSelectedColor(), true));
            editor.copyTimer.reset();
         });
      }

      @Override
      public float getLabelOffsetX() {
         return this.panel.getWidth() * 0.25F - FontRenderer.INSTANCE.getWidth(this.getName()) / 2.0F;
      }

      @Override
      public String getName() {
         return this.editor.copyTimer.hasElapsed(1000L) ? super.getName() : "Copied";
      }

      @Override
      public void render(PoseStack poses, double mouseX, double mouseY) {
         if (this.editor.isUnavailable()) {
            return;
         }
         GuiDrawUtils.fillRect(poses, this.panel.getX(), this.panel.getY() + this.yOffset,
            this.panel.getX() + this.panel.getWidth() / 2.0F,
            this.panel.getY() + this.yOffset + this.getHeight(), GuiStyle.accentFill());
         super.render(poses, mouseX, mouseY);
      }
   }

   private static class RainbowControl extends BooleanSettingComponent {
      RainbowControl(ColorSettingComponent editor) {
         super(editor.panel, editor, new BooleanSetting("", ((ColorSetting)editor.setting).isRainbow()));
         this.setting.setChangeCallback(() -> ((ColorSetting)editor.setting).setRainbow(this.setting.getValue()));
         this.addFlags(ComponentFlag.PADDING_SHIFT);
      }

      @Override
      public void init() {
         // Resync like SyncControl: a config, preset or /defaults can change
         // the flag while this toggle already exists.
         ColorSettingComponent editor = (ColorSettingComponent)this.parentCloseState;
         this.setting.setValue(((ColorSetting)editor.getSetting()).isRainbow());
      }

      @Override
      public void render(PoseStack poses, double mouseX, double mouseY) {
         super.render(poses, mouseX, mouseY);
         drawCenteredLabel(poses, "Rainbow", this.panel, this.yOffset, this.getTextYOffset(), this.getHoverAnimationValue(),
            (GuiStyle.isFullLiquid() ? FullLiquidStyle.TEXT_SETTING : this.getUiModule().textColorSetting.getValue()));
      }
   }

   private static void drawCenteredLabel(PoseStack poses, String text, Panel panel, int yOffset,
      float textYOffset, float hoverOffset, Color color) {
      FontRenderer.INSTANCE.drawWithShadow(poses, text,
         panel.getX() + panel.getWidth() / 2.0F - FontRenderer.INSTANCE.getWidth(text) / 2.0F,
         panel.getY() + textYOffset - hoverOffset + yOffset, color);
   }
}
