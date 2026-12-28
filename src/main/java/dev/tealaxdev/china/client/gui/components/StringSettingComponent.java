package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;
import dev.tealaxdev.china.client.audio.FullLiquidSounds;

import dev.tealaxdev.china.client.gui.CursorType;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.render.GuiDrawUtils;

import dev.tealaxdev.china.client.gui.CloseState;
import dev.tealaxdev.china.client.gui.components.SettingComponent;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetting;
import dev.tealaxdev.china.client.utils.KeyUtils;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.regex.Matcher;
import net.minecraft.util.Mth;

public class StringSettingComponent extends SettingComponent<String> {
   private final ElapsedTimer cursorBlinkTimer = new ElapsedTimer();
   private boolean cursorVisible = false;
   private String editingText;
   private int cursorIndex = 0;

   public String getCursorMarker() {
      if (this.cursorBlinkTimer
         .hasElapsed(500L)) {
         this.cursorVisible = !this.cursorVisible;
         this.cursorBlinkTimer
            .reset();
      }

      return this.cursorVisible ? "_" : "";
   }

   @Override
   public void keyPressed(int key) {
      if (this.isUnavailable()) {
         this.endEditing();
         return;
      }

      if (!this.editing) {
         return;
      }
      ClientContext.getClickGui()
         .suppressEscapeClose();
      switch (key) {
         case 86:
            // Both control keys count: querying only the left one made paste
            // dead for users holding the right ctrl.
            if (KeyUtils.isControlDown()) {
               String clipboard = ClientAccess.mc().keyboardHandler.getClipboard();
               if (clipboard != null && !clipboard.isEmpty()) {
                  this.editingText = new StringBuilder(
                        this.editingText
                     )
                     .insert(
                        this.cursorIndex,
                        clipboard
                     )
                     .toString();
                  // Keep the caret after the pasted text; otherwise the next
                  // typed character lands in front of the pasted content.
                  this.cursorIndex = this.cursorIndex + clipboard.length();
               }
            }
            break;
         case 256:
            this.editing = false;
            break;
         case 257:
            this.editing = false;
            this.setting
               .setValue(
                  this.editingText
               );
            this.cursorIndex = this.editingText
               .length();
            break;
         case 259:
            if (this.editingText.length() == 0
               || this.cursorIndex == 0) {
               return;
            }

            int deletionIndex = this.cursorIndex - 1;
            if (this.cursorIndex
               == this.editingText.length()) {
               this.editingText = this.editingText
                  .substring(0, this.editingText.length() - 1);
            } else if (deletionIndex >= 0
               && deletionIndex <= this.editingText.length()) {
               this.editingText = new StringBuilder(
                     this.editingText
                  )
                  .deleteCharAt(deletionIndex)
                  .toString();
            }

            this.cursorIndex--;
            break;
         case 261:
            // Delete removes the character under the caret, unlike backspace.
            if (this.editingText != null
               && this.cursorIndex < this.editingText.length()) {
               this.editingText = new StringBuilder(
                     this.editingText
                  )
                  .deleteCharAt(this.cursorIndex)
                  .toString();
            }
            break;
         case 262:
            if (this.cursorIndex
               < this.editingText.length()) {
               this.cursorIndex++;
            }
            break;
         case 263:
            if (this.cursorIndex > 0) {
               this.cursorIndex--;
            }
            break;
         case 268:
            this.cursorIndex = 0;
            break;
         case 269:
            if (this.editingText != null) {
               this.cursorIndex = this.editingText.length();
            }
      }
   }

   public String getText() {
      return this.editing
         ? this.editingText
         : this.setting.getValue();
   }

   public StringSettingComponent(Panel panel, CloseState closeState, Setting<String> setting) {
      super(panel, closeState, (StringSetting)setting);
   }

   public void beginEditing() {
      if (!this.editing) {
         this.editing = true;
         String value = this.setting.getValue();
         this.editingText = value == null ? "" : value;
         // Same resync as mouseClicked: a stale caret from a previous edit made
         // typed characters land at the front (or past the end) of the text.
         this.cursorIndex = this.editingText
            .length();
      }
   }

   /**
    * Drops the edit and the screen-wide editor registration. A row hidden by a
    * collapsed module never renders again, so without this the ClickGui keeps
    * the dead editor as its active one and keeps suppressing preset paste and
    * the secret sequence.
    */
   private void endEditing() {
      if (this.editing
         && this.getClickGui()
               .getEditingSetting()
            == this) {
         this.getClickGui()
            .setEditingSetting(null);
      }

      this.editing = false;
   }

   @Override
   public void render(PoseStack poseStack, double mouseX, double mouseY) {
      if (this.isUnavailable()) {
         this.endEditing();
         return;
      }

      super.render(poseStack, mouseX, mouseY);
      if (this.hovered) {
         ClientScreen.cursor = CursorType.INPUT;
      }

      if (!GuiStyle.isFullLiquid()) {
         GuiDrawUtils.fillRect(
         poseStack,
         this.panel
               .getX()
            + this.getHorizontalPadding(),
         this.panel
                  .getY()
               + this.yOffset
            + 0.5F,
         this.panel
               .getX()
            + this.panel
               .getWidth()
            - 1,
         this.panel
                  .getY()
               + this.yOffset
               + this.getHeight()
            - 0.5F,
         GuiStyle.accentFill()
      );
      }
      if (this.editingText != null) {
         this.cursorIndex = Mth.clamp(
            this.cursorIndex,
            0,
            this.editingText.length()
         );
      }

      if (this.editing) {
         poseStack.pushPose();
         String cursorMarker = this.getCursorMarker();
         float caretWidth = FontRenderer.INSTANCE
            .getWidth(
               this.editingText.substring(0, this.cursorIndex) + "_"
            );
         if (caretWidth
            > this.getPanel()
                  .getWidth()
               - this.getHorizontalPadding()
                  * (
                     2
                  )) {
            poseStack.translate(
               this.getPanel()
                        .getWidth()
                     - this.getHorizontalPadding()
                        * (
                           2
                        )
                  - caretWidth,
               0.0F,
               0.0F
            );
         }

         if (!this.editingText.isEmpty()) {
            FontRenderer.INSTANCE
               .drawWithShadow(
                  poseStack,
                  this.editingText,
                  this.getContentX(),
                  this.panel
                        .getY()
                     + this.getTextYOffset()
                     - this.getHoverAnimationValue()
                     + this.yOffset,
                  (GuiStyle.isFullLiquid() ? FullLiquidStyle.TEXT_SETTING : this.getUiModule().textColorSetting.getValue())
               );
         }

         if (!cursorMarker.isBlank()) {
            FontRenderer.INSTANCE
               .drawWithShadow(
                  poseStack,
                  cursorMarker,
                  this.getContentX()
                     + FontRenderer.INSTANCE
                        .getWidth(
                           this.editingText
                              .substring(0, this.cursorIndex)
                        ),
                  this.panel
                        .getY()
                     + this.getTextYOffset()
                     - this.getHoverAnimationValue()
                     + this.yOffset,
                  (GuiStyle.isFullLiquid() ? FullLiquidStyle.TEXT_SETTING : this.getUiModule().textColorSetting.getValue())
               );
         }

         poseStack.popPose();
      } else {
         String labelText = this.getDisplayText();
         this.renderWithTextScroll(
            poseStack,
            labelText,
            () -> FontRenderer.INSTANCE
               .drawWithShadow(
                  poseStack,
                  this.getDisplayText(),
                  this.getContentX(),
                  this.panel
                        .getY()
                     + this.getTextYOffset()
                     - this.getHoverAnimationValue()
                     + this.yOffset,
                  (GuiStyle.isFullLiquid() ? FullLiquidStyle.TEXT_SETTING : this.getUiModule().textColorSetting.getValue())
               )
         );
      }
   }

   private String getDisplayText() {
      String name = this.setting.getName();
      String value = this.setting.getValue();
      return "\u0001: \u0001"
         .replaceFirst("\u0001", Matcher.quoteReplacement(String.valueOf(name)))
         .replaceFirst("\u0001", Matcher.quoteReplacement(String.valueOf(value)));
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (this.isUnavailable()) {
         this.editing = false;
         return;
      }

      super.mouseClicked(mouseX, mouseY, button);
      if (this.isMouseOver(mouseX, mouseY) && button == 0) {
         if (GuiStyle.isFullLiquid()) {
            FullLiquidSounds.play(FullLiquidSounds.Sound.CLICK);
         }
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
         } else if (this.getClickGui()
               .getEditingSetting()
            == this) {
            this.getClickGui()
               .setEditingSetting(null);
         }

         String value = this.setting.getValue();
         this.editingText = value == null ? "" : value;
         // Always resync: a stale index from a previous, longer edit makes
         // charTyped insert past the end of the fresh (possibly empty) text.
         this.cursorIndex = this.editingText
            .length();
      }
   }

   @Override
   public void charTyped(char character) {
      if (this.isUnavailable()) {
         this.endEditing();
         return;
      }

      if (this.editing) {
         this.editingText = new StringBuilder(
               this.editingText
            )
            .insert(this.cursorIndex, character)
            .toString();
         this.cursorIndex++;
      }
   }

}
