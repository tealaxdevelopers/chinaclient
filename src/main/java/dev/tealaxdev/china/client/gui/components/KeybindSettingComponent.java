package dev.tealaxdev.china.client.gui.components;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.audio.FullLiquidSounds;
import dev.tealaxdev.china.client.gui.CursorType;
import dev.tealaxdev.china.client.gui.FullLiquidStyle;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.gui.CloseState;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.modules.Keybind;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.settings.KeybindSetting;

public class KeybindSettingComponent extends SettingComponent<Keybind> {
   private boolean listening;

   public KeybindSettingComponent(Panel panel, CloseState parentCloseState, KeybindSetting setting) {
      super(panel, parentCloseState, setting);
   }

   @Override
   public void resetViewState() {
      if (this.listening) {
         this.listening = false;
         ClientContext.getClickGui().setKeybindListening(false);
      }
   }

   @Override
   public void keyPressed(int keyCode) {
      if (!this.listening) {
         return;
      }
      if (this.isUnavailable()) {
         this.resetViewState();
         return;
      }
      boolean clear = keyCode == 261 || keyCode == 256;
      this.setBinding(binding -> binding.withCode(clear ? -1 : keyCode).withMouse(false));
      this.listening = false;
      ClientContext.getClickGui().setKeybindListening(false);
      ClientContext.getClickGui().suppressEscapeClose();
   }

   private void setBinding(java.util.function.Function<Keybind, Keybind> modifier) {
      Keybind current = this.setting.getValue() == null ? Keybind.UNBOUND : this.setting.getValue();
      this.setting.setValue(modifier.apply(current));
   }

   @Override
   public void render(PoseStack stack, double mouseX, double mouseY) {
      if (this.isUnavailable()) {
         return;
      }
      super.render(stack, mouseX, mouseY);
      if (this.hovered) {
         ClientScreen.cursor = CursorType.INPUT;
      }

      boolean fullLiquid = GuiStyle.isFullLiquid();
      Keybind binding = this.setting.getValue() == null ? Keybind.UNBOUND : this.setting.getValue();
      String keyLabel = this.listening ? "..." : binding.getDisplayName();

      String name = this.setting.getName();
      if (!name.isEmpty()) {
         FontRenderer.INSTANCE.drawWithShadow(
            stack,
            name,
            this.getContentX(),
            this.panel.getY() + this.getTextYOffset() - this.getHoverAnimationValue() + this.yOffset,
            fullLiquid ? FullLiquidStyle.TEXT_SETTING : this.getUiModule().textColorSetting.getValue()
         );
      }

      float valueX = this.panel.getX() + this.panel.getWidth() - (fullLiquid ? 8.0F : 4.0F)
         - FontRenderer.INSTANCE.getWidth(keyLabel);
      FontRenderer.INSTANCE.drawWithShadow(
         stack,
         keyLabel,
         valueX,
         this.panel.getY() + this.getTextYOffset() - this.getHoverAnimationValue() + this.yOffset,
         fullLiquid ? FullLiquidStyle.TEXT_SETTING : this.getUiModule().textColorSetting.getValue()
      );
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (this.isUnavailable()) {
         return;
      }
      super.mouseClicked(mouseX, mouseY, button);
      if (!this.isMouseOver(mouseX, mouseY)) {
         return;
      }
      if (GuiStyle.isFullLiquid()) {
         FullLiquidSounds.play(FullLiquidSounds.Sound.CLICK);
      }

      if (this.listening) {
         this.setBinding(binding -> binding.withCode(button).withMouse(true));
         this.listening = false;
         ClientContext.getClickGui().setKeybindListening(false);
         ClientContext.getClickGui().suppressEscapeClose();
         return;
      }

      if (button == 0) {
         this.listening = true;
         ClientContext.getClickGui().setKeybindListening(true);
      } else if (button == 1) {
         this.setValue(Keybind.UNBOUND);
      }
   }

   private void setValue(Keybind binding) {
      this.setting.setValue(binding);
   }
}
