package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.screens.PresetScreen;
import dev.tealaxdev.china.client.gui.components.ActionButtonComponent;
import dev.tealaxdev.china.client.config.PresetData;
import dev.tealaxdev.china.client.config.PresetUndoAction;
import dev.tealaxdev.china.client.gui.CloseState;
import dev.tealaxdev.china.client.managers.PresetRegistry;
import dev.tealaxdev.china.client.gui.components.EnumSettingComponent;
import dev.tealaxdev.china.client.gui.components.ButtonComponent;
import dev.tealaxdev.china.client.gui.components.StringSettingComponent;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.StringSetting;
import dev.tealaxdev.china.client.settings.options.PresetCategory;

import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import java.nio.file.Path;
import net.minecraft.Util;
import org.apache.commons.lang3.SystemUtils;

public class PresetPanel extends Panel {
   private final StringSetting saveNameSetting = new StringSetting("Save", "");
   private final EnumSetting<PresetCategory> categorySetting = new EnumSetting<>(
      "Category", PresetCategory.MODULES
   );
   private final PresetScreen screen;
   private PresetPanelMode mode = PresetPanelMode.NEW;
   private PresetData selectedPreset;
   private boolean listRefreshPending;
   private boolean controlsRebuildPending;

   public PresetPanel(PresetScreen screen) {
      super("Preset");
      this.screen = screen;
      this.saveNameSetting
         .setChangeCallback(
            () -> {
               String presetName = this.saveNameSetting.getValue().trim();
               if (presetName.isEmpty()) {
                  // Resetting the value from inside its own change callback
                  // re-enters the callback while previousValue is still the
                  // old name, recursing until StackOverflowError. An empty
                  // name has nothing to reset.
                  return;
               }
               if (presetName.contains("/")
                  || presetName.contains("\\")
                  || presetName.contains("..")) {
                  this.saveNameSetting.setValue("");
                  return;
               }
               try {
                  PresetUndoAction action = PresetUndoAction.beforeSave(
                     this.getSelectedCategoryPresets(), presetName
                  );
                  this.getSelectedCategoryPresets()
                     .savePreset(presetName);
                  ClientContext.configurationManager.getPresetUndoState().push(action);
                  this.requestListRefresh();
               } catch (IOException saveFailure) {
                  ClientAccess.logger.warn("Could not save preset {}", presetName, saveFailure);
               } finally {
                  this.requestListRefresh();
               }

               this.saveNameSetting
                  .setValue("");
            }
         );
      this.categorySetting
         .setChangeCallback(
            () -> {
               screen.setSelectedCategory(
                  this.categorySetting.getValue()
               );
               this.requestListRefresh();
            }
         );
   }

   @Override
   public void init() {
      this.rebuildControls();
   }

   @Override
   public void render(PoseStack poses, double mouseX, double mouseY) {
      if (this.controlsRebuildPending) {
         this.rebuildControls();
         this.controlsRebuildPending = false;
      }

      if (this.listRefreshPending) {
         this.screen
            .getListPanel()
            .refreshPresets();
         this.listRefreshPending = false;
      }

      super.render(poses, mouseX, mouseY);
   }

   public void rebuildControls() {
      // The rows below are discarded: drop the screen-wide editor pointer
      // first, or a text field that was mid-edit stays "active" and keeps
      // suppressing preset paste and the secret sequence.
      if (ClientContext.clickGui != null
         && this.children.contains(ClientContext.clickGui.getEditingSetting())) {
         ClientContext.clickGui.setEditingSetting(null);
      }
      this.children.clear();
      switch (this.mode) {
         case NEW:
            this.addChild(
               new EnumSettingComponent<>(
                  this,
                  CloseState.ALWAYS_OPEN,
                  this.categorySetting
               )
            );
            this.addChild(
               new StringSettingComponent(
                  this,
                  CloseState.ALWAYS_OPEN,
                  this.saveNameSetting
               )
            );
            this.addChild(
               new ActionButtonComponent(this, "Refresh", this::requestListRefresh)
            );
            this.addChild(
               new ActionButtonComponent(
                  this,
                  "Undo",
                  () -> {
                     try {
                        ClientContext.configurationManager.getPresetUndoState().undo();
                        this.requestListRefresh();
                     } catch (IOException undoFailure) {
                        ClientAccess.logger.warn("Could not undo preset action", undoFailure);
                     }
                  }
               )
            );
            break;
         case EDIT:
            this.addChild(
               new ButtonComponent(
                  this,
                  "Preset " + this.selectedPreset.getName()
               )
            );
            this.addChild(
               new ActionButtonComponent(
                  this,
                  "Load",
                  () -> {
                     PresetUndoAction action = PresetUndoAction.beforeLoad(this.selectedPreset.getName());
                     if (this.getSelectedCategoryPresets().applyPreset(this.selectedPreset.getName())) {
                        ClientContext.configurationManager.getPresetUndoState().push(action);
                     }
                  }
               )
            );
            this.addChild(
               new ActionButtonComponent(
                  this,
                  "Save",
                  () -> {
                     try {
                        PresetUndoAction action = PresetUndoAction.beforeSave(
                           this.getSelectedCategoryPresets(), this.selectedPreset.getName()
                        );
                        this.getSelectedCategoryPresets()
                           .savePreset(
                              this.selectedPreset.getName()
                           );
                        ClientContext.configurationManager.getPresetUndoState().push(action);
                        this.selectedPreset = this.getSelectedCategoryPresets()
                           .getPreset(this.selectedPreset.getName());
                         this.requestListRefresh();
                      } catch (IOException saveFailure) {
                         ClientAccess.logger.warn("Could not save preset {}", this.selectedPreset.getName(), saveFailure);
                      } finally {
                         this.requestListRefresh();
                     }
                  }
               )
            );
            this.addChild(
               new ActionButtonComponent(
                  this,
                  "Delete",
                  () -> {
                     PresetUndoAction action = PresetUndoAction.beforeDelete(
                        this.getSelectedCategoryPresets(), this.selectedPreset.getName()
                     );
                     if (this.getSelectedCategoryPresets().deletePreset(this.selectedPreset.getName())) {
                        ClientContext.configurationManager.getPresetUndoState().push(action);
                     }
                     this.setMode(PresetPanelMode.NEW);
                  }
               )
            );
            this.addChild(
               new ActionButtonComponent(this, "Open", this::openPresetLocation)
            );
            this.addChild(
               new ActionButtonComponent(
                  this,
                  "Back",
                  () -> this.setMode(PresetPanelMode.NEW)
               )
            );
      }

      // Rows were rebuilt from scratch: lay them out now so the first frame
      // after a mode switch does not draw every button stacked at offset 0.
      this.updateLayout();
      this.requestListRefresh();
   }

   private void requestListRefresh() {
      this.listRefreshPending = true;
   }

   private PresetRegistry getSelectedCategoryPresets() {
      return ClientContext.configurationManager
         .getPresetRegistry(
            this.screen
               .getSelectedCategory()
         );
   }

   public void editPreset(PresetData preset) {
      this.selectedPreset = preset;
      this.setMode(PresetPanelMode.EDIT);
   }

   public PresetData getSelectedPreset() {
      return this.mode != PresetPanelMode.EDIT
         ? null
         : this.selectedPreset;
   }

   public void setMode(PresetPanelMode mode) {
      this.mode = mode;
      this.controlsRebuildPending = true;
   }

   private void openPresetLocation() {
      try {
         if (!SystemUtils.IS_OS_WINDOWS_10 && !SystemUtils.OS_NAME.startsWith("Windows 11")) {
            Util.getPlatform().openPath(this.screen.getSelectedCategory().getDirectory());
         } else {
            Path path = this.screen
               .getSelectedCategory()
               .getDirectory()
               .toAbsolutePath();
            PresetData preset = this.selectedPreset;
            path = path.resolve(
               preset.getName() + ".json"
            );
            new ProcessBuilder(createExplorerCommand(path)).start();
         }
      } catch (Throwable openFailure) {
         ClientAccess.logger.warn("Could not open preset location", openFailure);
      }
   }

   private static String[] createExplorerCommand(Path path) {
      String[] command = new String[3];
      command[0] = "explorer.exe";
      command[1] = "/select,";
      command[2] = path.toString();
      return command;
   }

}
