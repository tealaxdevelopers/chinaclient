package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;

import dev.tealaxdev.china.client.gui.GuiStyle;

import dev.tealaxdev.china.client.gui.GuiElement;
import dev.tealaxdev.china.client.gui.components.ComponentFlag;
import dev.tealaxdev.china.client.gui.CursorType;
import dev.tealaxdev.china.client.utils.FloatAnimation;
import dev.tealaxdev.china.client.audio.SoundClip;
import dev.tealaxdev.china.client.audio.FullLiquidSounds;
import dev.tealaxdev.china.client.gui.components.ModuleComponent;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.modules.PermanentModule;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.Mth;

public abstract class AbstractComponent implements ClientAccess, GuiElement {
   protected final FloatAnimation hoverAnimation = new FloatAnimation();
   protected final Panel panel;
   protected int yOffset;
   protected int flags;
   protected boolean hovered = false;
   private float fullLiquidHover;

   @Override
   public int getYOffset() {
      return this.yOffset;
   }

   @Override
   public void setYOffset(int yOffset) {
      this.yOffset = yOffset;
   }

   protected boolean isLeftClickEligible() {
      return !(this instanceof ModuleComponent component)
         || !(component.getModule() instanceof PermanentModule);
   }

   protected float getContentX() {
      return this.panel.getX() + (GuiStyle.isFullLiquid() ? 8.0F : 4.0F);
   }

   protected int getHorizontalPadding() {
      return this.hasFlag(ComponentFlag.PADDING_SHIFT) ? 2 : 1;
   }

   public Panel getPanel() {
      return this.panel;
   }

   protected float getHoverAnimationValue() {
      return GuiStyle.isFullLiquid() ? this.fullLiquidHover : this.hoverAnimation.getValue();
   }

   protected float clampYToPanel(float yCoordinate) {
      return Mth.clamp(
         yCoordinate,
         this.panel.getY() + this.panel.getHeaderHeight() - 2,
         this.panel.getY() + this.panel.getHeight()
      );
   }

   public AbstractComponent(Panel panel) {
      this(panel, 0);
   }

   public AbstractComponent(Panel panel, int yOffset) {
      this.panel = panel;
      this.yOffset = yOffset;
   }

   public boolean hasFlag(ComponentFlag flag) {
      return (this.flags & flag.getMask()) == flag.getMask();
   }

   public void addFlags(ComponentFlag... flagsToAdd) {
      for (ComponentFlag flag : flagsToAdd) {
         this.flags |= flag.getMask();
      }
   }

   @Override
   public void render(PoseStack stack, double mouseX, double mouseY) {
      boolean mouseOver = this.isMouseOver(mouseX, mouseY);
      boolean fullLiquid = GuiStyle.isFullLiquid();
      if (mouseOver) {
         if (!this.hovered
            && this.getUiModule().hoverSetting.getValue()
            && !this.hasFlag(ComponentFlag.SILENT)
            && !this.hasFlag(ComponentFlag.SILENT_HOVER)) {
            if (fullLiquid) {
               FullLiquidSounds.play(FullLiquidSounds.Sound.HOVER);
            } else {
               SoundClip hoverSound = ClientContext.soundManager
                  .getSound(
                     this.getUiModule()
                        .hoverSoundSetting
                        .getValue()
                  );
               if (hoverSound != null) {
                  hoverSound.play(
                     this.getUiModule()
                        .hoverVolumeSetting
                        .getValue()
                  );
               }
            }
         }

         this.hovered = true;
         ClientContext.getClickGui()
            .markHovered();
         ClientScreen.cursor = CursorType.POINTER;
      } else {
         this.hovered = false;
      }

      if (fullLiquid) {
         this.fullLiquidHover = FullLiquidStyle.approach(this.fullLiquidHover, mouseOver ? 1.0F : 0.0F);
      } else {
         this.hoverAnimation
            .setTarget(
               mouseOver, 65L
            );
      }
      GuiElement.super.render(stack, mouseX, mouseY);
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      return mouseX
            > this.panel
               .getX()
         && mouseX
            < this.panel
                  .getX()
               + this.panel
                  .getWidth()
         && mouseY
            > this.clampYToPanel(
               this.panel
                     .getY()
                  + this.yOffset
            )
         && mouseY
            < this.clampYToPanel(
               this.panel
                     .getY()
                  + this.getHeight()
                  + this.yOffset
            );
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (GuiStyle.isFullLiquid()) {
         return;
      }
      if (this.isMouseOver(mouseX, mouseY)
         && !this.hasFlag(ComponentFlag.SILENT)) {
         if (button == 0 && this.isLeftClickEligible()) {
            if (this.getUiModule()
               .leftClickSetting
               .getValue()) {
               SoundClip leftClickSound = ClientContext.soundManager
                  .getSound(
                     this.getUiModule()
                        .leftClickSoundSetting
                        .getValue()
                  );
               if (leftClickSound != null) {
                  leftClickSound.play(
                     this.getUiModule()
                        .leftClickVolumeSetting
                        .getValue()
                  );
               }
            }
         } else if (button == 1
            && this.getUiModule()
               .rightClickSetting
               .getValue()) {
            SoundClip rightClickSound = ClientContext.soundManager
               .getSound(
                  this.getUiModule()
                     .rightClickSoundSetting
                     .getValue()
               );
            if (rightClickSound != null) {
               rightClickSound.play(
                  this.getUiModule()
                     .rightClickVolumeSetting
                     .getValue()
               );
            }
         }
      }
   }

}
