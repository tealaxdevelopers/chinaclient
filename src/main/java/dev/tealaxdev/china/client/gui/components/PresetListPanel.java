package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.screens.PresetScreen;
import dev.tealaxdev.china.client.gui.components.ActionButtonComponent;
import dev.tealaxdev.china.client.config.PresetData;
import dev.tealaxdev.china.client.gui.GuiElement;
import dev.tealaxdev.china.client.managers.PresetRegistry;

import com.mojang.blaze3d.vertex.PoseStack;

public class PresetListPanel extends Panel {
   private final PresetScreen screen;
   private boolean layoutUpdatePending;
   private boolean presetRefreshPending;
   private PresetButton draggedPreset;
   private PresetButton dropTarget;

   public PresetListPanel(PresetScreen screen) {
      super("List");
      this.screen = screen;
   }

   @Override
   public void render(PoseStack poses, double mouseX, double mouseY) {
      if (this.presetRefreshPending) {
         this.presetRefreshPending = false;
         this.refreshPresets();
      }

      if (this.draggedPreset != null) {
         PresetButton hoveredPreset = this.findPresetAt(mouseX, mouseY);
         this.dropTarget = hoveredPreset == this.draggedPreset ? null : hoveredPreset;
      }

      if (this.layoutUpdatePending) {
         for (GuiElement child : this.children) {
            child.update(mouseX, mouseY);
         }

         this.updateLayout();
         this.layoutUpdatePending = false;
      }

      super.render(poses, mouseX, mouseY);
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0) {
         this.draggedPreset = this.findPresetAt(mouseX, mouseY);
         this.dropTarget = null;
      }

      super.mouseClicked(mouseX, mouseY, button);
   }

   @Override
   public void mouseReleased(double mouseX, double mouseY, int button) {
      PresetButton draggedPreset = this.draggedPreset;
      PresetButton targetPreset = this.findPresetAt(mouseX, mouseY);
      this.draggedPreset = null;
      this.dropTarget = null;

      super.mouseReleased(mouseX, mouseY, button);
      if (button != 0
         || draggedPreset == null
         || targetPreset == null
         || targetPreset == draggedPreset
         || targetPreset.preset.getName().equalsIgnoreCase(draggedPreset.preset.getName())) {
         return;
      }

      int targetIndex = this.children.indexOf(targetPreset);
      int draggedIndex = this.children.indexOf(draggedPreset);
      // movePreset inserts after removing the dragged row: when it sat above
      // the target, the target shifts one row up, so an unadjusted index would
      // drop the preset after the target instead of on it.
      if (draggedIndex >= 0 && draggedIndex < targetIndex) {
         targetIndex--;
      }
      PresetRegistry presetRegistry = ClientContext.configurationManager
         .getPresetRegistry(
            this.screen
               .getSelectedCategory()
         );
      presetRegistry.movePreset(
         draggedPreset.preset.getName(), targetIndex
      );
      // Rebuild on the next frame: clearing the child list here would mutate
      // it while Panel.mouseReleased is iterating it.
      this.presetRefreshPending = true;
   }

   private PresetButton findPresetAt(double mouseX, double mouseY) {
      for (GuiElement child : this.children) {
         if (child instanceof PresetButton presetButton
            && child.isMouseOver(mouseX, mouseY)) {
            return presetButton;
         }
      }

      return null;
   }

   public void refreshPresets() {
      this.layoutUpdatePending = true;
      this.children.clear();
      ClientContext.configurationManager
         .getPresetRegistry(
            this.screen
               .getSelectedCategory()
         )
         .forEachPreset(
            (java.util.function.Consumer<dev.tealaxdev.china.client.config.PresetData>)(preset -> this.addChild(
               new PresetListPanel.PresetButton(
                  this.screen, this, preset
               )
            ))
         );
   }

   private static final class PresetButton extends ActionButtonComponent {
      private final PresetScreen screen;
      private final PresetData preset;

      public PresetButton(PresetScreen screen, Panel panel, PresetData preset) {
         super(
            panel,
            preset.getName(),
            () -> {
               screen.getPresetPanel()
                  .editPreset(
                     preset
                  );
               screen.getPresetPanel()
                  .updateLayout();
            }
         );
         this.preset = preset;
         this.screen = screen;
      }

      @Override
      public boolean isHighlighted() {
         PresetListPanel listPanel = (PresetListPanel)this.panel;
         if (listPanel.dropTarget == this) {
            return true;
         }

         return this.preset
            .equals(
               this.screen
                  .getPresetPanel()
                  .getSelectedPreset()
            );
      }

   }
}
