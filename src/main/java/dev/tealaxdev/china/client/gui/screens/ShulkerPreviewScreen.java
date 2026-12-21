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
import net.minecraft.client.input.MouseButtonEvent;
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

   /**
    * The preview menu wraps a local copy of the shulker contents but shares the
    * real player inventory, so a click would move actual items client-side with
    * no server confirmation. The preview is read-only by design.
    */
   public boolean rejectMouseClick(double mouseX, double mouseY, int button) {
      return true;
   }

   @Override
   //#if MC_1_21_8
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      return this.rejectMouseClick(mouseX, mouseY, button)
         || super.mouseClicked(mouseX, mouseY, button);
   }
   //#else
   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      return this.rejectMouseClick(event.x(), event.y(), event.button())
         || super.mouseClicked(event, doubleClick);
   }
   //#endif

   @Override
   //#if MC_1_21_8
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      // Read-only preview: vanilla's container key handling would run hotbar
      // swaps, pick-item and drop against the local preview menu, which shares
      // the real player inventory while the server ignores the fake container
      // id - a client-side item desync. Only the close paths are honoured.
      if (keyCode == 256
         || ClientAccess.mc().options.keyInventory.matches(keyCode, scanCode)) {
         this.onClose();
      }
      return true;
   }
   //#else
   public boolean keyPressed(KeyEvent event) {
      // Same reason as the legacy branch above: never let hotbar swap, pick
      // item or drop reach the preview menu; closing is all this screen does.
      if (event.key() == 256
         || ClientAccess.mc().options.keyInventory.matches(event)) {
         this.onClose();
      }
      return true;
   }
   //#endif

   @Override
   public void onClose() {
      Screen capturedParent = this.parentScreen;
      if (capturedParent == null) {
         super.onClose();
         return;
      }
      // The preview menu is only a local copy: the vanilla close path
      // (AbstractContainerScreen#onClose) would close the player's real
      // container menu - still the open one - and send a close packet for it,
      // leaving the server and the restored parent screen out of sync.
      ClientAccess.mc().setScreen(capturedParent);
   }

   public static boolean isRenderingPreview() {
      return renderingPreview;
   }

}

