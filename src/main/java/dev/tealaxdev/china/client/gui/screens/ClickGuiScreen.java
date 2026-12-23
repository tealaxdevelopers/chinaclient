package dev.tealaxdev.china.client.gui.screens;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.gui.panels.GamePanel;
import dev.tealaxdev.china.client.gui.panels.ModuleCategoryPanel;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.gui.components.SettingComponent;
import dev.tealaxdev.china.client.config.ModulePresetCodec;
import dev.tealaxdev.china.client.render.TextUtils;
import dev.tealaxdev.china.client.utils.FloatAnimation;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.gui.GuiElement;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.gui.components.ModuleComponent;
import dev.tealaxdev.china.client.managers.ConfigurationManager;
import dev.tealaxdev.china.client.render.GuiScaleUtils;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.modules.Keybind;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.modules.client.UIModule;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.TitleScreen;
//#if MC_1_21_8
//#else
import net.minecraft.client.input.KeyEvent;
//#endif
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import org.lwjgl.glfw.GLFW;

public class ClickGuiScreen extends ClientScreen implements ClientAccess {

   private static final int[] GAME_PANEL_UNLOCK_SEQUENCE = {
      GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_UP,
      GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_DOWN,
      GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT,
      GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT,
      GLFW.GLFW_KEY_B, GLFW.GLFW_KEY_A
   };
   // KMP failure table: after a mismatch the already matched prefix can still
   // be the start of the sequence (extra UP presses used to reset the whole
   // match and make the code impossible to enter until starting over).
   private static final int[] GAME_PANEL_UNLOCK_FALLBACK = buildUnlockFallback(GAME_PANEL_UNLOCK_SEQUENCE);

   private static int[] buildUnlockFallback(int[] sequence) {
      int[] fallback = new int[sequence.length];
      int matched = 0;

      for (int index = 1; index < sequence.length; index++) {
         while (matched > 0 && sequence[index] != sequence[matched]) {
            matched = fallback[matched - 1];
         }

         if (sequence[index] == sequence[matched]) {
            matched++;
         }

         fallback[index] = matched;
      }

      return fallback;
   }

   private static final HUDModule HUD = (HUDModule)ClientContext.getModule(HUDModule.class);
   private SettingComponent<?> editingSetting = null;
   private int secretSequenceIndex = 0;
   private boolean gamePanelUnlocked;
   private boolean searchCursorVisible;
   private final FloatAnimation searchFocusAnimation = new FloatAnimation();
   private final ElapsedTimer searchCursorTimer = new ElapsedTimer();
   public EditBox searchBox;
   private String searchCompletion;
   private boolean keybindListening;
   public List openModuleComponents = new ArrayList();

   private void handleSecretSequence(int keyCode) {
      if (this.gamePanelUnlocked) {
         return;
      }

      while (this.secretSequenceIndex > 0
         && GAME_PANEL_UNLOCK_SEQUENCE[this.secretSequenceIndex]
            != keyCode) {
         this.secretSequenceIndex = GAME_PANEL_UNLOCK_FALLBACK[this.secretSequenceIndex - 1];
      }

      if (GAME_PANEL_UNLOCK_SEQUENCE[this.secretSequenceIndex]
         == keyCode) {
         this.secretSequenceIndex++;
      }

      if (this.secretSequenceIndex
         == GAME_PANEL_UNLOCK_SEQUENCE.length) {
         // Reset before any IO: if marker creation throws, an index left at
         // the sequence length would run out of bounds on the next key press.
         this.secretSequenceIndex = 0;
         try {
            Path markerPath = ConfigurationManager.USER_HOME_MARKER_PATH;
            markerPath.toFile().createNewFile();
            java.nio.file.attribute.DosFileAttributeView dos = Files.getFileAttributeView(
               markerPath, java.nio.file.attribute.DosFileAttributeView.class, LinkOption.NOFOLLOW_LINKS
            );
            if (dos != null) {
               try {
                  dos.setHidden(true);
               } catch (UnsupportedOperationException unavailable) {

               }
            }
         } catch (IOException ignoredIoException) {
         }

         this.gamePanelUnlocked = true;
         this.addGamePanel();
         this.resetPanelPositions();
      }
   }

   private static boolean isControlDown() {
      long window = ClientAccess.mc().getWindow().handle();
      return GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
         || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
   }

   private void handleSearchKey(int keyCode) {
      if (this.searchBox.isFocused()) {
         this.searchBox.moveCursorToEnd(false);
      }
      String searchText = this.searchBox.getValue();
      switch (keyCode) {
         case GLFW.GLFW_KEY_F:
            if (isControlDown()) {
               if (this.searchBox.isFocused()) {
                  this.clearSearch();
               } else {
                  // charTyped is forwarded to the panels regardless of the
                  // search focus, so an open editor would receive the query
                  // text twice; close it before searching.
                  this.closeActiveSettingEditor();
                  this.setInitialFocus(this.searchBox);
               }
            }
            break;
         case GLFW.GLFW_KEY_ENTER:
         case GLFW.GLFW_KEY_KP_ENTER:
            if (!this.searchBox.isFocused()) {
               break;
            }
            boolean foundModule = false;
             String searchValue = TextUtils.normalizeKeyboardLayout(
                searchText + this.searchCompletion
             );
            // An empty query must not "match" the first module through the
            // startsWith fallback below; Enter on an empty box is a no-op.
            if (searchValue.isEmpty()) {
               break;
            }
            for (Panel panel : this.panels) {
               for (Object childEntry : panel.getChildren()) {
                  GuiElement element = (GuiElement)childEntry;
                  if (element instanceof ModuleComponent moduleComponent) {
                     String moduleName = moduleComponent.getModule()
                        .getName();
                     if (moduleName.equalsIgnoreCase(searchValue)) {
                        this.openModuleComponentFromSearch(moduleComponent);
                        foundModule = true;
                        break;
                     }
                  }
               }
               if (foundModule) {
                  break;
               }
            }

             // 2. If no exact match, open the first module starting with the search text
             if (!foundModule) {
                String lowerSearch = searchValue.toLowerCase(Locale.ROOT);
                for (Panel panel : this.panels) {
                   for (Object childEntry : panel.getChildren()) {
                      GuiElement element = (GuiElement)childEntry;
                      if (element instanceof ModuleComponent moduleComponent) {
                         String moduleName = moduleComponent.getModule().getName();
                         if (moduleName.toLowerCase(Locale.ROOT).startsWith(lowerSearch)) {
                            this.openModuleComponentFromSearch(moduleComponent);
                            foundModule = true;
                            break;
                         }
                      }
                   }
                   if (foundModule) {
                      break;
                   }
                }
             }


            this.clearSearch();
            break;
         case GLFW.GLFW_KEY_TAB:
            if (this.searchBox.isFocused()) {
               EditBox completionBox = this.searchBox;
               String currentCompletion = this.searchCompletion;
               completionBox.setValue(TextUtils.normalizeKeyboardLayout(
                  searchText + currentCompletion
               ));
            }
            break;
         case GLFW.GLFW_KEY_BACKSPACE:
         case GLFW.GLFW_KEY_DELETE:
            if (this.searchBox.isFocused()
               && !searchText.isEmpty()) {
               this.searchBox
                  .setValue(
                     isControlDown()
                        ? ""
                        : searchText.substring(0, searchText.length() - 1)
                  );
            }
      }
   }

   /**
    * Opens a module from the search box through the same bookkeeping as a
    * mouse click: track it, enforce the three-panel cap and refresh layout.
    */
   private void openModuleComponentFromSearch(ModuleComponent moduleComponent) {
      moduleComponent.setOpen(true);
      if (!this.openModuleComponents.contains(moduleComponent)) {
         this.openModuleComponents.add(moduleComponent);
      }
      moduleComponent.startSearchHighlight();
      this.pruneOpenModuleComponents();
      moduleComponent.getPanel().updateLayout();
   }

   /** Drops closed entries and keeps at most three module panels open. */
   private void pruneOpenModuleComponents() {
      this.openModuleComponents.removeIf((java.util.function.Predicate<dev.tealaxdev.china.client.gui.components.ModuleComponent>)ModuleComponent::isClosed);
      while (this.openModuleComponents.size() > 3) {
         ModuleComponent oldest = (ModuleComponent)this.openModuleComponents.remove(0);
         oldest.setOpen(false);
      }
   }

   private String getSearchCursor() {
      if (this.searchCursorTimer
         .hasElapsed(500L)) {
         this.searchCursorVisible = !this.searchCursorVisible;
         this.searchCursorTimer
            .reset();
      }

      return this.searchCursorVisible ? "_" : "";
   }

   private void handlePresetPaste(int keyCode) {
      if (isControlDown() && keyCode == GLFW.GLFW_KEY_V) {
         ModulePresetCodec presetCodec = ClientContext.configurationManager
            .getModulePresetCodec();

         try {
            ModulePresetCodec.DecodedPreset decodedPreset = presetCodec.decode(
               ClientAccess.mc().keyboardHandler.getClipboard()
            );
            ModuleImportConfirmationScreen presetScreen = new ModuleImportConfirmationScreen(
               ClientContext.getClickGui(),
               decodedPreset.module(),
               decodedPreset.json()
            );
            presetScreen.open();
         } catch (Exception pasteException) {
            // Ctrl+V with anything that is not a preset is normal; ignore it
            // instead of printing a stack trace on every paste.
         }
      }
   }

   public EditBox getSearchBox() {
      return this.searchBox;
   }

   public SettingComponent<?> getEditingSetting() {
      return this.editingSetting;
   }

   public ClickGuiScreen() {
      this.gamePanelUnlocked = ConfigurationManager.USER_HOME_MARKER_PATH
         .toFile()
         .exists();
      int panelX = 10;

      for (ModuleCategory category : ModuleCategory.values()) {
         if (category != ModuleCategory.HUD) {
            ModuleCategoryPanel categoryPanel = new ModuleCategoryPanel(category);
            categoryPanel.setX(
               panelX
            );
            this.panels.add(categoryPanel);
            panelX += categoryPanel.getWidth()
               + 3;
         }
      }

      if (this.gamePanelUnlocked) {
         this.addGamePanel();
      }
   }

   @Override
   protected void reset() {
      super.reset();
      this.setFocused(null);
      if (this.searchBox != null) {
         this.searchBox.setFocused(false);
      }
      this.searchCompletion = "";
   }

   @Override
   public void onClose() {
      // The screen instance is reused: without this the old query (and its filter) survives a reopen.
      if (this.searchBox != null) {
         this.clearSearch();
      }
      super.onClose();
   }

   private void clearSearch() {
      this.reset();
      this.searchBox.setValue("");
      this.searchBox.setSuggestion("");
   }

   public void setKeybindListening(boolean listening) {
      if (listening) {
         // A keybind capture and an open setting editor both consume the next
         // keystrokes; the capture must take over exclusively.
         this.closeActiveSettingEditor();
      }
      this.keybindListening = listening;
   }

   public boolean isKeybindListening() {
      return this.keybindListening;
   }

   @Override
   public void onFilesDrop(List paths) {
      PresetImportScreen.openForDroppedFiles(this, paths);
   }

   public void setEditingSetting(SettingComponent<?> component) {
      this.editingSetting = component;
   }

   /**
    * Drops a finished edit reference. Components stop editing on Enter/Escape but
    * do not clear the screen-wide pointer; while it stays set, preset paste and
    * the secret unlock sequence are suppressed even though nothing is editing.
    */
   private void discardFinishedEditingSetting() {
      if (this.editingSetting != null && !this.editingSetting.editing) {
         this.editingSetting = null;
      }
   }

   /**
    * Forcibly ends an in-progress setting edit. Used when another consumer
    * (search box, keybind capture) takes the keyboard focus: charTyped is
    * forwarded to every panel, so the editor would otherwise keep inserting
    * the same characters.
    */
   private void closeActiveSettingEditor() {
      if (this.editingSetting != null) {
         this.editingSetting.editing = false;
         this.editingSetting = null;
      }
   }

   @Override
   public void renderContents(
//#if MC_1_21_11
      GuiGraphics graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
//#else
      GuiGraphicsExtractor graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
//#endif
   ) {
      if (this.searchBox.isFocused()) {
         // The box is drawn by hand and edited only through charTyped/backspace here, so the
         // caret must always sit at the end. A stray click or setValue elsewhere used to move
         // it to the start, which made new letters appear in reverse order and corrupted the query.
         this.searchBox.moveCursorToEnd(false);
      }
      this.searchFocusAnimation
         .setTarget(
            this.searchBox.isFocused(), 300L
         );
      this.drawSearchDimmer(poseStack);
      int fontHeight = FontRenderer.INSTANCE
         .getHeight();
      this.pruneOpenModuleComponents();
      if (this.searchBox.isFocused()) {
         FontRenderer fontRenderer = FontRenderer.INSTANCE;
         String searchText = this.searchBox.getValue();
         String completionText = this.searchCompletion;
         float searchTextWidth = fontRenderer.getWidth(searchText + completionText + "_");
         String completionFormatting = String.valueOf(ChatFormatting.GRAY);
         String completionSuffix = this.searchCompletion;
         String cursor = this.getSearchCursor();
         String cursorFormatting = String.valueOf(ChatFormatting.WHITE);
         String searchLabel = searchText + completionFormatting + completionSuffix
            + cursorFormatting + cursor;
         fontRenderer.drawWithShadow(
            poseStack,
            searchLabel,
            GuiScaleUtils.getScaledWidth()
                  / 2.0F
               - searchTextWidth
                  / 2.0F,
            GuiScaleUtils.getScaledHeight()
                  / 2.0F
               - fontHeight
                  / 2.0F,
            Color.white
         );
      } else {
         String searchHint = ClientContext.languageTable
            .getTranslationOrDefault("ui.Search", "Ctrl + F to activate search");
         float hintY = GuiScaleUtils.getScaledHeight()
            - fontHeight
            - 1;
         if (this.getParentScreen() instanceof TitleScreen) {
            hintY -= fontHeight + 1;
         }

         Color hintColor = ColorUtils.pulse(
            Color.GRAY, Color.WHITE, 2000.0D, 250.0D
         );
         int hudMargin = HUD.getSafeX();
         FontRenderer.INSTANCE
            .drawWithShadow(
               poseStack,
               searchHint,
               GuiScaleUtils.getScaledWidth()
                  - FontRenderer.INSTANCE
                     .getWidth(searchHint)
                  - hudMargin,
               hintY - 1.0F,
               hintColor
            );
      }
   }

   private void drawSearchDimmer(PoseStack poseStack) {
      float dimmerOpacity = this.searchFocusAnimation
            .getValue()
         * 0.2F;
      int dimmerColor = ARGB.color(dimmerOpacity, 0);
      // Runs inside the gui-scale pose applied by ClientScreen; raw window
      // dimensions left part of the screen undimmed at any scale but 1.
      GuiDrawUtils.fillRect(
         poseStack,
         0.0F,
         0.0F,
         GuiScaleUtils.getScaledWidth(),
         GuiScaleUtils.getScaledHeight(),
         dimmerColor
      );
   }

   @Override
   public void init() {
      super.init();
      String previousSearch = this.searchBox == null ? "" : this.searchBox.getValue();
      boolean searchWasFocused = this.searchBox != null && this.searchBox.isFocused();
      this.clearWidgets();
      this.searchCompletion = "";
      this.searchBox = new EditBox(
         ClientAccess.mc().font,
         7,
         -100,
         100,
         9,
         Component.literal("Search")
      );
      this.searchBox.setVisible(true);
      this.searchBox.setEditable(true);
      this.searchBox
         .setMaxLength(64);
      this.searchBox
         .setResponder(
            searchText -> {
               if (!searchText.isEmpty()) {
                  for (Object moduleEntry : (List)ClientContext.moduleRegistry
                     .getRegistry()) {
                     Module module = (Module)moduleEntry;
                     if (!(module instanceof HUDModule)
                        && !(module instanceof HudWidgetModule)
                        && module.getName().toLowerCase(Locale.ROOT).startsWith(TextUtils.normalizeKeyboardLayout(searchText.toLowerCase(Locale.ROOT)))) {
                        this.searchCompletion = module.getName()
                           .substring(searchText.length());
                        return;
                     }
                  }
               }

               this.searchCompletion = "";
            }
         );
      this.addRenderableWidget(this.searchBox);
      if (!previousSearch.isEmpty()) {
         this.searchBox.setValue(previousSearch);
      }
      if (searchWasFocused) {
         this.setInitialFocus(this.searchBox);
      }
   }

   @Override
   protected boolean shouldForwardKeyToPanels() {
      return this.searchBox == null || !this.searchBox.isFocused();
   }

   @Override
   //#if MC_1_21_8
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      this.discardFinishedEditingSetting();
      boolean searchFocused = this.searchBox != null && this.searchBox.isFocused();
      // Esc inside the search box clears the query instead of closing the whole GUI.
      if (searchFocused && keyCode == GLFW.GLFW_KEY_ESCAPE) {
         this.clearSearch();
         return true;
      }
      super.keyPressed(keyCode, scanCode, modifiers);
      Keybind toggleKeybind = UIModule.INSTANCE.getKeybind();
      if (toggleKeybind.code()
            == keyCode
         && !toggleKeybind.mouse()
         && this.escapeCloseAllowed
         && !searchFocused
         // A keybind row is capturing the next key: the UI key must be bound,
         // not close the whole menu.
         && !this.keybindListening) {
         this.closeWithTransition();
         return true;
      } else {
         if (!searchFocused
            && this.editingSetting == null
            && !this.keybindListening) {
            this.handleSecretSequence(keyCode);
         }
         this.handleSearchKey(keyCode);
         if (!searchFocused
            && this.editingSetting == null
            && !this.keybindListening) {
            this.handlePresetPaste(keyCode);
         }
         return true;
      }
   }
   //#else
   public boolean keyPressed(KeyEvent event) {
      this.discardFinishedEditingSetting();
      boolean searchFocused = this.searchBox != null && this.searchBox.isFocused();
      // Esc inside the search box clears the query instead of closing the whole GUI.
      if (searchFocused && event.key() == GLFW.GLFW_KEY_ESCAPE) {
         this.clearSearch();
         return true;
      }
      super.keyPressed(event);
      Keybind toggleKeybind = UIModule.INSTANCE.getKeybind();
      if (toggleKeybind.code()
            == event.key()
         && !toggleKeybind.mouse()
         && this.escapeCloseAllowed
         && !searchFocused
         // A keybind row is capturing the next key: the UI key must be bound,
         // not close the whole menu.
         && !this.keybindListening) {
         this.closeWithTransition();
         return true;
      } else {
         if (!searchFocused
            && this.editingSetting == null
            && !this.keybindListening) {
            this.handleSecretSequence(event.key());
         }
         this.handleSearchKey(event.key());
         if (!searchFocused
            && this.editingSetting == null
            && !this.keybindListening) {
            this.handlePresetPaste(event.key());
         }
         return true;
      }
   }
   //#endif

   public void addGamePanel() {
      GamePanel gamePanel = new GamePanel();
      this.panels.add(gamePanel);
      this.resetPanelPositions();
   }

   @Override
//#if MC_1_21_11
//#else
   public void open() {
      this.editingSetting = null;
      this.keybindListening = false;
      this.openModuleComponents.clear();
      // onClose() only runs when the screen has no parent; a reopen after
      // closing onto a parent screen kept the previous query (and its filter).
      if (this.searchBox != null) {
         this.clearSearch();
      }
      for (Panel panel : this.panels) {
         panel.resetViewState();
      }

      super.open();
   }

   @Override
//#endif
   public void closeWithTransition() {
      super.closeWithTransition();
      ClientAccess.executorService.submit(
         () -> ClientContext.configurationManager
            .save()
      );
   }

   public boolean isGamePanelUnlocked() {
      return this.gamePanelUnlocked;
   }

}

