package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.render.GuiDrawUtils;

import dev.tealaxdev.china.client.gui.GuiStyle;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;
import dev.tealaxdev.china.client.audio.FullLiquidSounds;

import dev.tealaxdev.china.client.gui.CursorType;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.gui.components.AbstractComponent;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.modules.Keybind;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Function;

public class KeybindComponent extends AbstractComponent {
   private final ModuleComponent moduleRow;
   private final Setting<Keybind> bindingSetting;
   private boolean listening;
   private boolean listeningSecondary;

   @Override
   public void resetViewState() {
      if (this.listening || this.listeningSecondary) {
         this.listening = false;
         this.listeningSecondary = false;
         ClientContext.getClickGui()
            .setKeybindListening(false);
      }
   }

   @Override
   public void keyPressed(int keyCode) {
      if (!this.moduleRow.isOpen()) {
         this.resetViewState();
         return;
      }

      if (this.listeningSecondary) {
         boolean clearSecondary = keyCode == 261 || keyCode == 256;
         this.modifySecondaryKeybind(
            binding -> binding.withCode(clearSecondary ? -1 : keyCode).withMouse(false)
         );
         this.listeningSecondary = false;
         ClientContext.getClickGui()
            .setKeybindListening(false);
         ClientContext.getClickGui()
            .suppressEscapeClose();
         return;
      }

      if (!this.listening) {
         this.resetViewState();
         return;
      }

      boolean clearBinding = keyCode
            == 261
         || keyCode
            == 256;
      this.modifyKeybind(
         binding -> binding.withCode(clearBinding ? -1 : keyCode).withMouse(false)
      );
      this.listening = false;
      ClientContext.getClickGui()
         .setKeybindListening(false);
      ClientContext.getClickGui()
         .suppressEscapeClose();
   }

   public KeybindComponent(int index, ModuleComponent moduleRow) {
      super(moduleRow.getPanel(), index);
      this.moduleRow = moduleRow;
      this.bindingSetting = null;
   }

   public KeybindComponent(int index, ModuleComponent moduleRow, Setting<Keybind> bindingSetting) {
      super(moduleRow.getPanel(), index);
      this.moduleRow = moduleRow;
      this.bindingSetting = bindingSetting;
   }

   private Keybind getKeybind() {
      return this.bindingSetting == null
         ? this.moduleRow
            .module
            .getKeybind()
         : this.bindingSetting.getValue();
   }

   private Keybind getSecondaryKeybind() {
      return this.moduleRow
         .module
         .getSecondaryKeybind();
   }

   private boolean hasSecondaryWidget() {
      return this.bindingSetting == null;
   }

   private void modifyKeybind(Function<Keybind, Keybind> modifier) {
      if (this.bindingSetting == null) {
         this.moduleRow
            .module
            .modifyKeybind(modifier);
      } else {
         this.bindingSetting
            .setValue(
               modifier.apply(
                  this.bindingSetting.getValue()
               )
            );
      }
   }

   private void modifySecondaryKeybind(Function<Keybind, Keybind> modifier) {
      if (this.bindingSetting == null) {
         this.moduleRow
            .module
            .modifySecondaryKeybind(modifier);
      }
   }

   private float getPlusX() {
      return this.panel.getX() + this.panel.getWidth() - 10.0F;
   }

   private boolean isMouseOverPlus(double mouseX, double mouseY) {
      float plusX = this.getPlusX();
      float rowTop = this.panel.getY() + this.yOffset;
      float rowBottom = rowTop + this.getBaseHeight();
      return mouseX >= plusX - 2.0D
         && mouseX <= plusX + 9.0D
         && mouseY >= rowTop
         && mouseY <= rowBottom;
   }

   @Override
   public int getHeight() {
      return GuiStyle.isFullLiquid() ? this.getBaseHeight() + FullLiquidStyle.ROW_GAP : super.getHeight();
   }

   @Override
   public void render(PoseStack stack, double mouseX, double mouseY) {
      if (GuiStyle.isFullLiquid()) {
         float keyX = this.panel.getX();
         float keyY = this.panel.getY() + this.yOffset;
         GuiDrawUtils.fillRoundedRect(
            stack, keyX + 4.0F, keyY, keyX + this.panel.getWidth() - 4.0F,
            keyY + FullLiquidStyle.ROW_HEIGHT, 4.0F, FullLiquidStyle.SETTING_BOX.hashCode()
         );
      }
      super.render(stack, mouseX, mouseY);
      if (this.hovered) {
         ClientScreen.cursor = CursorType.INPUT;
      }

      String modeLabel = "Key";
      if (this.hovered
         || this.getKeybind()
               .mode()
            != Keybind.Mode.TOGGLE) {
         modeLabel = this.getKeybind()
            .mode()
            .getName();
      }

      String keyLabel = this.getKeybind()
         .getDisplayName();
      if (this.listening) {
         keyLabel = "...";
      }

      if (this.hasSecondaryWidget()) {
         Keybind secondary = this.getSecondaryKeybind();
         if (this.listeningSecondary) {
            keyLabel = keyLabel + " + ...";
         } else if (!secondary.isUnbound()) {
            keyLabel = keyLabel + " + " + secondary.getDisplayName();
         }
      }

      float textY = this.panel
            .getY()
         + this.getTextYOffset()
         - this.getHoverAnimationValue()
         + this.yOffset;
      FontRenderer.INSTANCE
         .drawWithShadow(
            stack,
            modeLabel + " " + keyLabel,
            this.getContentX(),
            textY,
            (GuiStyle.isFullLiquid() ? FullLiquidStyle.TEXT_SETTING : this.getUiModule().textColorSetting.getValue())
         );

      if (this.hasSecondaryWidget()) {
         String plus = "+";
         FontRenderer.INSTANCE
            .drawWithShadow(
               stack,
               plus,
               this.getPlusX(),
               textY,
               this.listeningSecondary
                  ? this.getUiModule().enabledColorSetting.getValue()
                  : (GuiStyle.isFullLiquid() ? FullLiquidStyle.TEXT_SETTING : this.getUiModule().textColorSetting.getValue())
            );
      }
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (!this.moduleRow.isOpen()) {
         return;
      }

      super.mouseClicked(mouseX, mouseY, button);
      if (!this.isMouseOver(mouseX, mouseY)
         || !this.moduleRow
            .isOpen()) {
         return;
      }
      if (GuiStyle.isFullLiquid()) {
         FullLiquidSounds.play(FullLiquidSounds.Sound.CLICK);
      }

      if (this.hasSecondaryWidget() && this.isMouseOverPlus(mouseX, mouseY)) {
         if (button == 0) {
            this.listening = false;
            this.listeningSecondary = !this.listeningSecondary;
            ClientContext.getClickGui()
               .setKeybindListening(this.listeningSecondary);
            return;
         }

         if (this.listeningSecondary) {
            this.modifySecondaryKeybind(
               binding -> binding.withCode(button).withMouse(true)
            );
            this.listeningSecondary = false;
            ClientContext.getClickGui()
               .setKeybindListening(false);
            ClientContext.getClickGui()
               .suppressEscapeClose();
            return;
         }

         if (button == 1) {
            this.modifySecondaryKeybind(
               binding -> binding.withMode(
                  Keybind.Mode.values()[(
                        binding.mode()
                              .ordinal()
                           + 1
                     )
                     % Keybind.Mode.values().length]
               )
            );
         }
         return;
      }

      if (button == 0) {
         this.listeningSecondary = false;
         this.listening = !this.listening;
         ClientContext.getClickGui()
            .setKeybindListening(this.listening);
         return;
      }

      if (this.listening) {
         this.modifyKeybind(
            binding -> binding.withCode(button).withMouse(true)
         );
         this.listening = !this.listening;
         ClientContext.getClickGui()
            .setKeybindListening(this.listening);
         return;
      }

      if (button == 1) {
         this.modifyKeybind(
            binding -> binding.withMode(
               Keybind.Mode.values()[(
                     binding.mode()
                           .ordinal()
                        + 1
                  )
                  % Keybind.Mode.values().length]
            )
         );
      }
   }

}
