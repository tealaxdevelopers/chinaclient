package dev.tealaxdev.china.client.gui.screens;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.gui.components.ActionButtonComponent;
import dev.tealaxdev.china.client.gui.components.ButtonComponent;
import dev.tealaxdev.china.client.config.EnumJsonConverter;
import dev.tealaxdev.china.client.settings.options.PresetCategory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
//#if MC_1_21_8
//#else
import net.minecraft.client.input.KeyEvent;
//#endif

public final class PresetImportScreen extends ClientScreen {
   private final PresetCategory detectedCategory;
   private final Panel importPanel;
   private final Screen returnScreen;
   private final Path sourceFile;

   public PresetImportScreen(Screen previousScreen, Path sourcePath) {
      this.returnScreen = previousScreen;
      this.detectedCategory = this.readPresetCategory(
         sourcePath
      );
      this.importPanel = new Panel(
         this.getCategoryTitle(
            this.detectedCategory
         )
      );
      this.sourceFile = sourcePath;
      this.importPanel
         .getChildren()
         .add(
            new ButtonComponent(
               this.importPanel,
               "Preset: " + this.getPresetName(sourcePath)
            )
         );
      if (this.detectedCategory != null) {
         this.importPanel
            .registerChild(
               new ActionButtonComponent(
                  this.importPanel,
                  "Import",
                  () -> this.importPreset(
                     sourcePath, this.detectedCategory
                  )
               )
            );
      } else {
         for (PresetCategory category : PresetCategory.values()) {
            this.importPanel
               .registerChild(
                  new ActionButtonComponent(
                     this.importPanel,
                     EnumJsonConverter.getName(category),
                     () -> this.importPreset(sourcePath, category)
                  )
               );
         }
      }

      this.importPanel
         .registerChild(
            new ActionButtonComponent(
               this.importPanel,
               "Cancel",
               this::closeWithTransition
            )
         );
      this.getPanels()
         .add(this.importPanel);
   }

   @Override
   //#if MC_1_21_8
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode
            == 257
         && this.detectedCategory != null) {
         this.importPreset(
            this.sourceFile,
            this.detectedCategory
         );
      }

      return super.keyPressed(keyCode, scanCode, modifiers);
   }
   //#else
   public boolean keyPressed(KeyEvent event) {
      if (event.key()
            == 257
         && this.detectedCategory != null) {
         this.importPreset(
            this.sourceFile,
            this.detectedCategory
         );
      }

      return super.keyPressed(event);
   }
   //#endif

   @Override
   public void closeWithTransition() {
      ClientAccess.mc().setScreen(
         this.returnScreen
      );
   }

   private String getPresetName(Path sourcePath) {
      return sourcePath.toFile().getName().replace(".json", "");
   }

   private void importPreset(Path sourcePath, PresetCategory targetCategory) {
      String fileName = sourcePath.toFile().getName();
      Path destination = targetCategory.getDirectory().resolve(fileName);

      try {
         // Importing a preset that already lives in this category copied the
         // file onto itself, which truncates it on POSIX file systems.
         if (!sourcePath.toAbsolutePath()
               .normalize()
               .equals(
                  destination.toAbsolutePath()
                     .normalize()
               )) {
            Files.copy(
               sourcePath,
               destination,
               StandardCopyOption.REPLACE_EXISTING
            );
         }
      } catch (IOException copyFailure) {
         ClientAccess.logger.warn("Could not import preset {}", fileName, copyFailure);
      }

      ClientContext.configurationManager
         .getPresetRegistry(targetCategory)
         .loadPresets();
      ClientAccess.mc().setScreen(
         this.returnScreen
      );
   }

   private PresetCategory readPresetCategory(Path sourcePath) {
      try {
         String jsonText = Files.readString(sourcePath);
         JsonElement parsedJson = JsonParser.parseString(jsonText);
         if (!parsedJson.isJsonObject()) {
            return null;
         }

         JsonObject jsonObject = parsedJson.getAsJsonObject();
         if (!jsonObject.has("category")) {
            return null;
         }

         String categoryName = jsonObject.get("category").getAsString();
         return PresetCategory.findByName(categoryName);
      } catch (IOException | RuntimeException readFailure) {
         // A malformed dropped file must fall back to the manual category
         // picker instead of crashing the game while opening the screen.
         return null;
      }
   }

   public static boolean openForDroppedFiles(Screen previousScreen, List droppedPaths) {
      ArrayList jsonPaths = new ArrayList();
      droppedPaths.stream().filter(path -> path.toString().toLowerCase(java.util.Locale.ROOT).endsWith(".json")).forEach(jsonPaths::add);
      if (jsonPaths.size() != 1) {
         return false;
      }

      ClientAccess.mc().setScreen(
         new PresetImportScreen(previousScreen, (Path)jsonPaths.getFirst())
      );
      return true;
   }

   private String getCategoryTitle(PresetCategory category) {
      return category == null ? "Unknown" : category.getName();
   }

}
