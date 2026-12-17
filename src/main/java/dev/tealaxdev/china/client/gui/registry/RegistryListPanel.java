package dev.tealaxdev.china.client.gui.registry;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.render.GuiScaleUtils;

class RegistryListPanel extends Panel {

   public RegistryListPanel(String title) {
      super(title);
   }

   @Override
   protected int getHeightLimit() {
      // Panels render inside the gui-scale pose applied by ClientScreen and
      // receive mouse coordinates divided by it, so the raw window height is
      // off by the multiplier (same rule and base value as
      // Panel#getHeightLimit).
      float guiScale = 1.0F;
      if (ClientAccess.mc().screen instanceof ClientScreen clientScreen) {
         guiScale = clientScreen.getGuiScale();
      }
      return (int)(GuiScaleUtils.getBaseScaledHeight() / guiScale) / 2 + 10;
   }

}
