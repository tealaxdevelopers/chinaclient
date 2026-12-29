package dev.tealaxdev.china.client.gui.screens;

import dev.tealaxdev.china.client.gui.GuiStyle;

import dev.tealaxdev.china.client.gui.FullLiquidStyle;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.gui.panels.BoxPanel;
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
import dev.tealaxdev.china.client.render.GuiScaleUtils;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.modules.Keybind;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.modules.client.UIModule;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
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

   private static final HUDModule HUD = (HUDModule)ClientContext.getModule(HUDModule.class);
   private SettingComponent<?> editingSetting = null;
   private boolean searchCursorVisible;
   private final FloatAnimation searchFocusAnimation = new FloatAnimation();
   private final ElapsedTimer searchCursorTimer = new ElapsedTimer();
   public EditBox searchBox;
   private String searchCompletion;
   private boolean keybindListening;
   public List openModuleComponents = new ArrayList();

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
      this.rebuildShapePanels();
      if (UIModule.INSTANCE.shapeSetting.getValue() == UIModule.ShapeChoice.BOX) {
         BoxPanel boxPanel = (BoxPanel)this.panels.get(0);
         boxPanel.updateLayout();
         boxPanel.centerOnScreen();
      } else {
         super.resetPanelPositions();
      }
   }

   /** Builds the panels for the selected UI shape (normal panels or the experimental box). */
   private void rebuildShapePanels() {
      this.panels.clear();
      if (UIModule.INSTANCE.shapeSetting.getValue() == UIModule.ShapeChoice.BOX) {
         this.panels.add(new BoxPanel());
         return;
      }
      int panelX = GuiStyle.isFullLiquid() ? FullLiquidStyle.START_X : 10;
      for (ModuleCategory category : ModuleCategory.values()) {
         if (category != ModuleCategory.HUD) {
            ModuleCategoryPanel categoryPanel = new ModuleCategoryPanel(category);
            categoryPanel.setX(panelX);
            this.panels.add(categoryPanel);
            panelX += categoryPanel.getWidth()
               + (GuiStyle.isFullLiquid() ? FullLiquidStyle.PANEL_GAP : 3);
         }
      }
   }

   @Override
   public void resetPanelPositions() {
      boolean boxShape = UIModule.INSTANCE.shapeSetting.getValue() == UIModule.ShapeChoice.BOX;
      boolean boxPresent = this.panels.size() == 1 && this.panels.get(0) instanceof BoxPanel;
      if (boxShape) {
         this.resetSeasonalParticles();
         if (!boxPresent) {
            this.rebuildShapePanels();
            this.panels.forEach(Panel::init);
         }
         BoxPanel boxPanel = (BoxPanel)this.panels.get(0);
         boxPanel.updateLayout();
         boxPanel.centerOnScreen();
         return;
      }
      if (boxPresent) {
         this.rebuildShapePanels();
         this.panels.forEach(Panel::init);
      }
      super.resetPanelPositions();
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
      this.pruneOpenModuleComponents();
      if (GuiStyle.isFullLiquid()) {
         this.drawFullLiquidSearch(poseStack);
         return;
      }
      this.drawSearchDimmer(poseStack);
      int fontHeight = FontRenderer.INSTANCE
         .getHeight();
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
         if (this.getParentScreen() instanceof TitleScreen || this.getParentScreen() instanceof MainMenuScreen) {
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

   public static final float FULL_LIQUID_SEARCH_WIDTH = 200.0F;
   public static final float FULL_LIQUID_SEARCH_HEIGHT = 18.0F;
   // Gap between the search bar and the bottom edge, about one large letter tall.
   public static final float FULL_LIQUID_SEARCH_BOTTOM_GAP = 9.0F;

   /** Full Liquid search bar rectangle in panel coordinates, centered at the bottom. */
   public float[] getFullLiquidSearchRect() {
      if (!GuiStyle.isFullLiquid()) {
         return null;
      }

      return new float[] {
         (GuiScaleUtils.getScaledWidth() - FULL_LIQUID_SEARCH_WIDTH) / 2.0F,
         GuiScaleUtils.getScaledHeight() - FULL_LIQUID_SEARCH_HEIGHT - FULL_LIQUID_SEARCH_BOTTOM_GAP,
         FULL_LIQUID_SEARCH_WIDTH,
         FULL_LIQUID_SEARCH_HEIGHT
      };
   }

   private boolean handleFullLiquidSearchClick(double mouseX, double mouseY, int button) {
      if (!GuiStyle.isFullLiquid() || button != 0 || this.searchBox == null) {
         return false;
      }

      double scale = GuiScaleUtils.calculateScaleMultiplier(this.guiScale);
      double clickX = mouseX / scale;
      double clickY = mouseY / scale;
      float[] rect = this.getFullLiquidSearchRect();
      if (clickX < rect[0] || clickX >= rect[0] + rect[2] || clickY < rect[1] || clickY >= rect[1] + rect[3]) {
         return false;
      }

      if (!this.searchBox.getValue().isEmpty() && clickX >= rect[0] + rect[2] - 20.0F) {
         this.searchBox.setValue("");
         this.searchBox.setSuggestion("");
         this.searchCompletion = "";
         this.setInitialFocus(this.searchBox);
         return true;
      }

      this.setInitialFocus(this.searchBox);
      return true;
   }

   private static String fitFullLiquidText(String text, float maxWidth) {
      FontRenderer fontRenderer = FontRenderer.INSTANCE;
      if (fontRenderer.getWidth(text) <= maxWidth) {
         return text;
      }

      String trimmed = text;
      while (!trimmed.isEmpty() && fontRenderer.getWidth(trimmed + "...") > maxWidth) {
         trimmed = trimmed.substring(0, trimmed.length() - 1);
      }

      return trimmed + "...";
   }

   private void drawFullLiquidSearch(PoseStack poseStack) {
      float[] rect = this.getFullLiquidSearchRect();
      float sx = rect[0];
      float sy = rect[1];
      float sw = rect[2];
      float sh = rect[3];
      boolean focused = this.searchBox.isFocused();
      float opacity = this.getTransitionOpacity();
      Color barColor = focused
         ? new Color(0x1A, 0x1D, 0x24, Math.round(128.0F * opacity))
         : new Color(0x10, 0x12, 0x16, Math.round(128.0F * opacity));
      GuiDrawUtils.fillRoundedRect(
         poseStack, sx, sy, sx + sw, sy + sh, sh / 2.0F, barColor.getRGB()
      );
      // Magnifier icon drawn with rounded rects, as in water DropdownGui.drawSearch.
      float ix = sx + 10.0F;
      float iy = sy + sh / 2.0F;
      int iconColor = ColorUtils.toArgb(new Color(0x9A, 0x9E, 0xA8), opacity);
      int holeColor = ColorUtils.toArgb(new Color(0x10, 0x12, 0x16), opacity);
      GuiDrawUtils.fillRoundedRect(poseStack, Math.round(ix - 4.0F), Math.round(iy - 4.0F), Math.round(ix - 4.0F) + 7.0F, Math.round(iy - 4.0F) + 7.0F, 4.0F, iconColor);
      GuiDrawUtils.fillRoundedRect(poseStack, Math.round(ix - 3.0F), Math.round(iy - 3.0F), Math.round(ix - 3.0F) + 5.0F, Math.round(iy - 3.0F) + 5.0F, 3.0F, holeColor);
      GuiDrawUtils.fillRoundedRect(poseStack, Math.round(ix + 2.0F), Math.round(iy + 2.0F), Math.round(ix + 2.0F) + 2.0F, Math.round(iy + 2.0F) + 2.0F, 1.0F, iconColor);
      String query = this.searchBox.getValue();
      boolean empty = query.isEmpty();
      boolean caret = focused && (System.currentTimeMillis() / 500L) % 2L == 0L;
      String shown = empty
         ? (focused ? (caret ? "|" : "") : "Search modules...")
         : query + (caret ? "|" : "");
      shown = fitFullLiquidText(shown, sw - 40.0F);
      FontRenderer fontRenderer = FontRenderer.INSTANCE;
      Color textColor = empty && !focused
         ? ColorUtils.withAlpha(new Color(0x7A, 0x7E, 0x88), opacity)
         : ColorUtils.withAlpha(Color.white, opacity);
      fontRenderer.drawWithShadow(
         poseStack,
         shown,
         sx + 20.0F,
         iy - fontRenderer.getHeight() / 2.0F,
         textColor
      );
      if (!empty) {
         fontRenderer.drawWithShadow(
            poseStack,
            "x",
            sx + sw - 12.0F,
            iy - fontRenderer.getHeight() / 2.0F,
            ColorUtils.withAlpha(new Color(0x9A, 0x9E, 0xA8), opacity)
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
   //#if MC_1_21_8
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.handleFullLiquidSearchClick(mouseX, mouseY, button)) {
         return true;
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }
   //#else
   public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
      if (this.handleFullLiquidSearchClick(event.x(), event.y(), event.button())) {
         return true;
      }

      return super.mouseClicked(event, doubleClick);
   }
   //#endif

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

}

