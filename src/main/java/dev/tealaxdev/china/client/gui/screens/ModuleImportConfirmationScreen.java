package dev.tealaxdev.china.client.gui.screens;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.CNClient;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.gui.components.ActionButtonComponent;
import dev.tealaxdev.china.client.gui.components.ButtonComponent;
import dev.tealaxdev.china.client.gui.GuiElement;
import dev.tealaxdev.china.client.modules.Module;

import com.google.gson.JsonObject;
import net.minecraft.client.gui.screens.Screen;
//#if MC_1_21_8
//#else
import net.minecraft.client.input.KeyEvent;
//#endif

public class ModuleImportConfirmationScreen extends ClientScreen {
   private final Screen returnScreen;
   private final Module module;
   private final JsonObject moduleJson;

   public ModuleImportConfirmationScreen(Screen previousScreen, Module targetModule, JsonObject importedJson) {
      this.returnScreen = previousScreen;
      this.module = targetModule;
      this.moduleJson = importedJson;
      Panel confirmationPanel = new Panel("Confirmation");
      ButtonComponent moduleLabel = new ButtonComponent(
         confirmationPanel,
         "Module: " + targetModule.getName()
      );
      ActionButtonComponent importButton = new ActionButtonComponent(
         confirmationPanel, "Import", this::importModule
      );
      ActionButtonComponent cancelButton = new ActionButtonComponent(
         confirmationPanel, "Cancel", this::closeWithTransition
      );
      GuiElement[] children = {moduleLabel, importButton, cancelButton};
      confirmationPanel.addChildren(children);
      this.getPanels()
         .add(confirmationPanel);
   }

   private void importModule() {
      try {
         this.module.fromJson(this.moduleJson);
      } catch (RuntimeException invalidPreset) {
         // Malformed preset data must not crash the client from a click or
         // Enter: Module.fromJson does not guard the top-level fields.
         CNClient.LOGGER.warn("Failed to import module preset", invalidPreset);
      }
      this.closeWithTransition();
   }

   @Override
   //#if MC_1_21_8
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 257) {
         this.importModule();
      }

      return super.keyPressed(keyCode, scanCode, modifiers);
   }
   //#else
   public boolean keyPressed(KeyEvent event) {
      if (event.key() == 257) {
         this.importModule();
      }

      return super.keyPressed(event);
   }
   //#endif

   @Override
   public void closeWithTransition() {
      if (this.returnScreen instanceof ClientScreen clientScreen) {
         clientScreen.open();
      } else {
         ClientAccess.mc().setScreen(
            this.returnScreen
         );
      }
   }

}
