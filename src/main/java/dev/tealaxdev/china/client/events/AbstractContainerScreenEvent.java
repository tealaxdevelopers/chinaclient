package dev.tealaxdev.china.client.events;

import dev.tealaxdev.china.client.render.GuiProjectionUtils;

import com.mojang.blaze3d.vertex.PoseStack;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.screens.Screen;

public final class AbstractContainerScreenEvent extends CancellableEvent {
   private final Screen screen;
//#if MC_1_21_11
   private GuiGraphics graphics;
//#else
   private GuiGraphicsExtractor graphics;
//#endif
   private PoseStack poseStack;
   private float mouseX;
   private float mouseY;
   private Runnable tickCallback = null;

   public AbstractContainerScreenEvent(Screen screen) {
      this.screen = screen;
   }

   public Screen getScreen() {
      return this.screen;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public float getMouseX() {
      return this.mouseX;
   }

   public float getMouseY() {
      return this.mouseY;
   }

//#if MC_1_21_11
   public GuiGraphics getGraphics() {
//#else
   public GuiGraphicsExtractor getGraphics() {
//#endif
      return this.graphics;
   }

//#if MC_1_21_11
   public void setGraphics(GuiGraphics graphics) {
//#else
   public void setGraphics(GuiGraphicsExtractor graphics) {
//#endif
      this.graphics = graphics;
      this.poseStack = GuiProjectionUtils.toPoseStack(
         graphics
      );
   }

   public void setMouseX(float mouseX) {
      this.mouseX = mouseX;
   }

   public void setMouseY(float mouseY) {
      this.mouseY = mouseY;
   }

   public void setTickCallback(Runnable tickCallback) {
      this.tickCallback = tickCallback;
   }

   public void runTickCallback() {
      if (this.tickCallback != null) {
         this.tickCallback.run();
      }
   }
}

