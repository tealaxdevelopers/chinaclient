package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.panels.ModuleCategoryPanel;
import dev.tealaxdev.china.client.gui.GuiElement;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import java.util.function.Predicate;

public class HudModulePanel extends ModuleCategoryPanel {

   @Override
   protected int getHeightLimit() {
      // Panel.updateLayout computes contentHeight starting below the header
      // (headerHeight + 1 + children), then clamps it to this limit. Returning
      // only the children height made the panel shorter than its content by
      // one header, so the last module row was always clipped.
      int height = this.getHeaderHeight() + 1;

      for (Object childElement : this.children) {
         GuiElement child = (GuiElement)childElement;
         height += child.getBaseHeight() + 1;
      }

      return height;
   }

   public HudModulePanel(String name, Predicate<Module> filter) {
      super(name, ModuleCategory.HUD, filter);
   }

}
