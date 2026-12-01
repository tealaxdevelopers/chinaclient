package dev.tealaxdev.china.client.gui.screens;

import dev.tealaxdev.china.client.ClientAccess;

//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
//#if MC_1_21_8
//#else
import net.minecraft.client.input.KeyEvent;
//#endif
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ShulkerBoxMenu;

public class ShulkerPreviewScreen extends ShulkerBoxScreen implements ClientAccess {
   private static boolean renderingPreview;
   private final Screen parentScreen;

   public ShulkerPreviewScreen(ShulkerBoxMenu menu, Inventory inventory, Component title, Screen parentScreen) {
      super(menu, inventory, title);
      this.parentScreen = parentScreen;
   }

   @Override
//#if MC_1_21_11
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
//#else
   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//#endif
      renderingPreview = true;
      try {
//#if MC_1_21_11
         super.render(graphics, mouseX, mouseY, partialTick);
//#else
         super.extractRenderState(graphics, mouseX, mouseY, partialTick);
//#endif
      } finally {
         renderingPreview = false;
      }
   }

   public boolean rejectMouseClick(double mouseX, double mouseY, int button) {
      return false;
   }

   @Override
   //#if MC_1_21_8
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 256) {
         Screen capturedParent = this.parentScreen;
         ClientAccess.cnclientMinecraft.setScreen(capturedParent);
         return true;
      } else {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }
   //#else
   public boolean keyPressed(KeyEvent event) {
      int keyCode = event.key();
      if (keyCode == 256) {
         Screen capturedParent = this.parentScreen;
         ClientAccess.cnclientMinecraft.setScreen(capturedParent);
         return true;
      } else {
         return super.keyPressed(event);
      }
   }
   //#endif

   public static boolean isRenderingPreview() {
      return renderingPreview;
   }

}

