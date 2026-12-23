package dev.tealaxdev.china.client.gui.screens;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.CursorType;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.modules.Keybind;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.PermanentModule;
import dev.tealaxdev.china.client.modules.client.KeybindsModule;
import dev.tealaxdev.china.client.modules.misc.HoldMacro;
import dev.tealaxdev.china.client.modules.misc.Macro;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.render.GuiScaleUtils;
import dev.tealaxdev.china.client.settings.options.SimpleMacro;
import dev.tealaxdev.china.client.utils.KeyUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
//#if MC_1_21_8
//#else
import net.minecraft.client.input.KeyEvent;
//#endif

/**
 * Keyboard and mouse overlay for key binds.
 *
 * Every key shows its state: green = bound, red = shared by more than one
 * action, gray = unused. Clicking a key opens the action panel where module
 * binds and macros on that key can be added, changed, toggled or removed.
 */
public final class KeybindsScreen extends ClientScreen {
   private static final Color PANEL_FILL = new Color(12, 15, 22, 220);
   private static final Color PANEL_BORDER = new Color(64, 70, 88, 220);
   private static final Color KEY_FILL = new Color(34, 37, 48, 225);
   private static final Color KEY_BORDER = new Color(84, 90, 108, 230);
   private static final Color KEY_BOUND_FILL = new Color(28, 46, 38, 235);
   private static final Color KEY_BOUND_BORDER = new Color(86, 196, 128, 255);
   private static final Color KEY_SHARED_FILL = new Color(54, 30, 34, 235);
   private static final Color KEY_SHARED_BORDER = new Color(230, 92, 92, 255);
   private static final Color TEXT = new Color(232, 236, 244);
   private static final Color TEXT_DIM = new Color(150, 158, 176);
   private static final Color BUTTON_FILL = new Color(40, 44, 58, 235);
   private static final Color BUTTON_HOVER = new Color(62, 68, 88, 240);

   private static final int PICKER_NONE = 0;
   private static final int PICKER_MODULES = 1;
   private static final int PICKER_MACROS = 2;

   private final List<KeyBox> keyBoxes = new ArrayList<>();
   private final List<Target> targets = new ArrayList<>();
   private List<Module> frameModules = new ArrayList<>();
   private List<Macro> frameMacros = new ArrayList<>();
   private boolean hasSelection;
   private int selectedCode = -1;
   private boolean selectedMouse;
   private int pickerMode = PICKER_NONE;
   private int pickerScroll;
   private int pickerVisibleRows = 8;
   private Module captureModule;
   private Macro captureMacro;
   private boolean captureSecondary;
   private boolean dismissed;
   private float layoutX;
   private float layoutY;
   private float layoutUnit;

   public KeybindsScreen() {
      super();
      this.setParentScreen(null);
   }

   private boolean capturing() {
      return this.captureModule != null || this.captureMacro != null;
   }

   private void clearCapture() {
      this.captureModule = null;
      this.captureMacro = null;
      this.captureSecondary = false;
   }

   private void beginCaptureModule(Module module, boolean secondary) {
      this.clearCapture();
      this.captureModule = module;
      this.captureSecondary = secondary;
      this.pickerMode = PICKER_NONE;
   }

   private void beginCaptureMacro(Macro macro) {
      this.clearCapture();
      this.captureMacro = macro;
      this.pickerMode = PICKER_NONE;
   }

   private void applyCapture(int code, boolean mouse) {
      if (this.captureModule != null) {
         Module module = this.captureModule;
         if (this.captureSecondary) {
            module.modifySecondaryKeybind(binding -> binding.withCode(code).withMouse(mouse));
         } else {
            module.modifyKeybind(binding -> binding.withCode(code).withMouse(mouse));
         }
         this.clearCapture();
         return;
      }
      if (this.captureMacro != null) {
         this.captureMacro.setKeybind(new Keybind(code, Keybind.Mode.TOGGLE, mouse));
         this.clearCapture();
      }
   }

   private void selectKey(KeyBox box) {
      this.clearCapture();
      this.hasSelection = true;
      this.selectedCode = box.code;
      this.selectedMouse = box.mouse;
      this.pickerMode = PICKER_NONE;
   }

   /** Called by the module when it turns off: leaves the screen without recursion. */
   public void dismissFromModule() {
      if (this.dismissed) {
         return;
      }
      this.dismissed = true;
      Screen parent = this.getParentScreen();
      this.setParentScreen(null);
      if (ClientAccess.mc().screen == this) {
         ClientAccess.mc().setScreen(parent);
      }
   }

   private void closeScreen() {
      if (this.dismissed) {
         return;
      }
      this.dismissed = true;
      Screen parent = this.getParentScreen();
      this.setParentScreen(null);
      if (ClientAccess.mc().screen == this) {
         ClientAccess.mc().setScreen(parent);
      }
      KeybindsModule module = KeybindsModule.INSTANCE;
      if (module != null && module.isToggled()) {
         module.disable();
      }
   }

   @Override
   public void removed() {
      super.removed();
      KeybindsModule module = KeybindsModule.INSTANCE;
      if (module != null && module.isToggled()) {
         this.dismissed = true;
         module.disable();
      }
   }

   @Override
   public void onClose() {
      super.onClose();
      KeybindsModule module = KeybindsModule.INSTANCE;
      if (module != null && module.isToggled()) {
         this.dismissed = true;
         module.disable();
      }
   }

   private List<Module> modulesSnapshot() {
      List<Module> list = new ArrayList<>();
      for (Object entry : ClientContext.moduleRegistry.getRegistry()) {
         if (!(entry instanceof Module module)) {
            continue;
         }
         if (module instanceof PermanentModule || module instanceof HudWidgetModule || module instanceof KeybindsModule) {
            continue;
         }
         if (module.getName() == null || module.getName().isBlank()) {
            continue;
         }
         list.add(module);
      }
      list.sort((first, second) -> first.getName().compareToIgnoreCase(second.getName()));
      return list;
   }

   private List<Macro> macrosSnapshot() {
      List<Macro> list = new ArrayList<>();
      for (Object entry : ClientContext.macroRegistry.getRegistry()) {
         if (entry instanceof Macro macro) {
            list.add(macro);
         }
      }
      return list;
   }

   private boolean matchesSelected(Keybind binding) {
      return this.hasSelection
         && !binding.isUnbound()
         && binding.mouse() == this.selectedMouse
         && binding.code() == this.selectedCode;
   }

   private int countBindings(int code, boolean mouse) {
      int count = 0;
      for (Module module : this.frameModules) {
         count += this.bindingMatches(module.getKeybind(), code, mouse) ? 1 : 0;
         count += this.bindingMatches(module.getSecondaryKeybind(), code, mouse) ? 1 : 0;
      }
      for (Macro macro : this.frameMacros) {
         count += this.bindingMatches(macro.getKeybind(), code, mouse) ? 1 : 0;
      }
      return count;
   }

   private boolean bindingMatches(Keybind binding, int code, boolean mouse) {
      return !binding.isUnbound() && binding.mouse() == mouse && binding.code() == code;
   }

   private String selectedKeyName() {
      for (KeyBox box : this.keyBoxes) {
         if (box.code == this.selectedCode && box.mouse == this.selectedMouse) {
            return box.label;
         }
      }
      if (this.selectedMouse) {
         return "Mouse " + this.selectedCode;
      }
      return KeyUtils.getKeyName(this.selectedCode, false);
   }

   private static Keybind.Mode nextMode(Keybind.Mode mode) {
      Keybind.Mode[] values = Keybind.Mode.values();
      return values[(mode.ordinal() + 1) % values.length];
   }

   private static String modeLabel(Keybind.Mode mode) {
      return switch (mode) {
         case HOLD -> "Hold";
         case HOLD_REVERSE -> "RevHold";
         default -> "Toggle";
      };
   }

   private static String bindingLabel(Keybind binding) {
      if (binding.isUnbound()) {
         return "";
      }
      if (binding.mouse()) {
         return switch (binding.code()) {
            case 0 -> "LMB";
            case 1 -> "RMB";
            case 2 -> "MMB";
            default -> "MB" + binding.code();
         };
      }
      return KeyUtils.getKeyName(binding);
   }

   private static Color lighten(Color color) {
      return new Color(
         Math.min(255, color.getRed() + 18),
         Math.min(255, color.getGreen() + 18),
         Math.min(255, color.getBlue() + 18),
         color.getAlpha()
      );
   }

   private float textWidth(String value) {
      return FontRenderer.INSTANCE.getWidth(value);
   }

   private String fit(String value, float maxWidth) {
      if (this.textWidth(value) <= maxWidth) {
         return value;
      }
      String trimmed = value;
      while (trimmed.length() > 1 && this.textWidth(trimmed + "..") > maxWidth) {
         trimmed = trimmed.substring(0, trimmed.length() - 1);
      }
      return trimmed + "..";
   }

   private void drawButton(
      PoseStack poseStack,
      float x,
      float y,
      float w,
      float h,
      String label,
      int mouseX,
      int mouseY,
      Color accent,
      Runnable action
   ) {
      boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
      GuiDrawUtils.fillRect(poseStack, x, y, x + w, y + h, hovered ? BUTTON_HOVER : BUTTON_FILL);
      GuiDrawUtils.drawRectOutline(poseStack, x, y, x + w, y + h, hovered ? accent : PANEL_BORDER);
      FontRenderer font = FontRenderer.INSTANCE;
      font.drawWithShadow(
         poseStack,
         label,
         x + (w - font.getWidth(label)) / 2.0F,
         y + (h - font.getHeight()) / 2.0F + 1.0F,
         TEXT
      );
      if (hovered) {
         cursor = CursorType.POINTER;
      }
      if (action != null) {
         this.targets.add(new Target(x, y, w, h, action));
      }
   }

   private float buttonWidth(String label) {
      return FontRenderer.INSTANCE.getWidth(label) + 8.0F;
   }

   private void key(float xUnits, float wUnits, int row, int code, String label) {
      float x = this.layoutX + xUnits * this.layoutUnit;
      float y = this.layoutY + row * this.layoutUnit;
      float w = wUnits * this.layoutUnit - 2.0F;
      float h = this.layoutUnit - 2.0F;
      this.keyBoxes.add(new KeyBox(code, false, label, x, y, w, h));
   }

   private void buildKeyboardKeys() {
      // Row 0: Esc, F1-F12, Prt/Scr/Pause
      this.key(0.0F, 1.0F, 0, GLFW.GLFW_KEY_ESCAPE, "Esc");
      for (int index = 0; index < 12; index++) {
         this.key(1.0F + index, 1.0F, 0, GLFW.GLFW_KEY_F1 + index, "F" + (index + 1));
      }
      this.key(15.25F, 1.0F, 0, GLFW.GLFW_KEY_PRINT_SCREEN, "Prt");
      this.key(16.25F, 1.0F, 0, GLFW.GLFW_KEY_SCROLL_LOCK, "Scr");
      this.key(17.25F, 1.0F, 0, GLFW.GLFW_KEY_PAUSE, "Pau");

      // Row 1: ` 1-0 - = Back
      this.key(0.0F, 1.0F, 1, GLFW.GLFW_KEY_GRAVE_ACCENT, "`");
      String digits = "1234567890";
      for (int index = 0; index < digits.length(); index++) {
         // The 0 key closes the row but GLFW_KEY_0 is 48, before 1-9 (49-57),
         // so the offset loop bound the row's last box to an undefined code.
         int digitKey = index == digits.length() - 1 ? GLFW.GLFW_KEY_0 : GLFW.GLFW_KEY_1 + index;
         this.key(1.0F + index, 1.0F, 1, digitKey, String.valueOf(digits.charAt(index)));
      }
      this.key(11.0F, 1.0F, 1, GLFW.GLFW_KEY_MINUS, "-");
      this.key(12.0F, 1.0F, 1, GLFW.GLFW_KEY_EQUAL, "=");
      this.key(13.0F, 2.0F, 1, GLFW.GLFW_KEY_BACKSPACE, "Back");
      this.key(15.25F, 1.0F, 1, GLFW.GLFW_KEY_INSERT, "Ins");
      this.key(16.25F, 1.0F, 1, GLFW.GLFW_KEY_HOME, "Home");
      this.key(17.25F, 1.0F, 1, GLFW.GLFW_KEY_PAGE_UP, "PgU");

      // Row 2: Tab QWERTYUIOP [ ] \
      this.key(0.0F, 1.5F, 2, GLFW.GLFW_KEY_TAB, "Tab");
      int[] qRow = {
         GLFW.GLFW_KEY_Q, GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_E, GLFW.GLFW_KEY_R, GLFW.GLFW_KEY_T,
         GLFW.GLFW_KEY_Y, GLFW.GLFW_KEY_U, GLFW.GLFW_KEY_I, GLFW.GLFW_KEY_O, GLFW.GLFW_KEY_P
      };
      for (int index = 0; index < qRow.length; index++) {
         this.key(1.5F + index, 1.0F, 2, qRow[index], String.valueOf((char)qRow[index]));
      }
      this.key(11.5F, 1.0F, 2, GLFW.GLFW_KEY_LEFT_BRACKET, "[");
      this.key(12.5F, 1.0F, 2, GLFW.GLFW_KEY_RIGHT_BRACKET, "]");
      this.key(13.5F, 1.5F, 2, GLFW.GLFW_KEY_BACKSLASH, "\\");
      this.key(15.25F, 1.0F, 2, GLFW.GLFW_KEY_DELETE, "Del");
      this.key(16.25F, 1.0F, 2, GLFW.GLFW_KEY_END, "End");
      this.key(17.25F, 1.0F, 2, GLFW.GLFW_KEY_PAGE_DOWN, "PgD");

      // Row 3: Caps ASDFGHJKL ; ' Enter
      this.key(0.0F, 1.75F, 3, GLFW.GLFW_KEY_CAPS_LOCK, "Caps");
      int[] aRow = {
         GLFW.GLFW_KEY_A, GLFW.GLFW_KEY_S, GLFW.GLFW_KEY_D, GLFW.GLFW_KEY_F, GLFW.GLFW_KEY_G,
         GLFW.GLFW_KEY_H, GLFW.GLFW_KEY_J, GLFW.GLFW_KEY_K, GLFW.GLFW_KEY_L
      };
      for (int index = 0; index < aRow.length; index++) {
         this.key(1.75F + index, 1.0F, 3, aRow[index], String.valueOf((char)aRow[index]));
      }
      this.key(10.75F, 1.0F, 3, GLFW.GLFW_KEY_SEMICOLON, ";");
      this.key(11.75F, 1.0F, 3, GLFW.GLFW_KEY_APOSTROPHE, "'");
      this.key(12.75F, 2.25F, 3, GLFW.GLFW_KEY_ENTER, "Enter");

      // Row 4: Shift ZXCVBNM , . / Shift
      this.key(0.0F, 2.25F, 4, GLFW.GLFW_KEY_LEFT_SHIFT, "Shift");
      int[] zRow = {
         GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_C, GLFW.GLFW_KEY_V,
         GLFW.GLFW_KEY_B, GLFW.GLFW_KEY_N, GLFW.GLFW_KEY_M
      };
      for (int index = 0; index < zRow.length; index++) {
         this.key(2.25F + index, 1.0F, 4, zRow[index], String.valueOf((char)zRow[index]));
      }
      this.key(9.25F, 1.0F, 4, GLFW.GLFW_KEY_COMMA, ",");
      this.key(10.25F, 1.0F, 4, GLFW.GLFW_KEY_PERIOD, ".");
      this.key(11.25F, 1.0F, 4, GLFW.GLFW_KEY_SLASH, "/");
      this.key(12.25F, 2.75F, 4, GLFW.GLFW_KEY_RIGHT_SHIFT, "Shift");
      this.key(16.25F, 1.0F, 4, GLFW.GLFW_KEY_UP, "Up");

      // Row 5: Ctrl Win Alt Space Alt Win Menu Ctrl
      this.key(0.0F, 1.25F, 5, GLFW.GLFW_KEY_LEFT_CONTROL, "Ctrl");
      this.key(1.25F, 1.25F, 5, GLFW.GLFW_KEY_LEFT_SUPER, "Win");
      this.key(2.5F, 1.25F, 5, GLFW.GLFW_KEY_LEFT_ALT, "Alt");
      this.key(3.75F, 6.25F, 5, GLFW.GLFW_KEY_SPACE, "Space");
      this.key(10.0F, 1.25F, 5, GLFW.GLFW_KEY_RIGHT_ALT, "Alt");
      this.key(11.25F, 1.25F, 5, GLFW.GLFW_KEY_RIGHT_SUPER, "Win");
      this.key(12.5F, 1.25F, 5, GLFW.GLFW_KEY_MENU, "Menu");
      this.key(13.75F, 1.25F, 5, GLFW.GLFW_KEY_RIGHT_CONTROL, "Ctrl");
      this.key(15.25F, 1.0F, 5, GLFW.GLFW_KEY_LEFT, "Left");
      this.key(16.25F, 1.0F, 5, GLFW.GLFW_KEY_DOWN, "Down");
      this.key(17.25F, 1.0F, 5, GLFW.GLFW_KEY_RIGHT, "Right");
   }

   private void renderKeys(PoseStack poseStack, int mouseX, int mouseY, Color accent) {
      FontRenderer font = FontRenderer.INSTANCE;
      int lineHeight = font.getHeight();
      for (KeyBox box : this.keyBoxes) {
         int binds = this.countBindings(box.code, box.mouse);
         boolean hovered = mouseX >= box.x && mouseX <= box.x + box.w && mouseY >= box.y && mouseY <= box.y + box.h;
         boolean selected = this.hasSelection && this.selectedCode == box.code && this.selectedMouse == box.mouse;
         Color fill;
         Color border;
         if (binds > 1) {
            fill = KEY_SHARED_FILL;
            border = KEY_SHARED_BORDER;
         } else if (binds == 1) {
            fill = KEY_BOUND_FILL;
            border = KEY_BOUND_BORDER;
         } else {
            fill = KEY_FILL;
            border = KEY_BORDER;
         }
         if (hovered) {
            fill = lighten(fill);
            cursor = CursorType.POINTER;
         }
         if (selected) {
            border = accent;
         }
         GuiDrawUtils.fillRect(poseStack, box.x, box.y, box.x + box.w, box.y + box.h, fill);
         GuiDrawUtils.drawRectOutline(poseStack, box.x, box.y, box.x + box.w, box.y + box.h, border);
         float labelWidth = font.getWidth(box.label);
         float scale = 1.0F;
         if (labelWidth > box.w - 2.0F && labelWidth > 0.0F) {
            scale = (box.w - 2.0F) / labelWidth;
         }
         float textX = box.x + (box.w - labelWidth * scale) / 2.0F;
         float textY = box.y + (box.h - lineHeight * scale) / 2.0F;
         font.drawWithShadow(poseStack, box.label, textX, textY, scale, TEXT);
         KeyBox clickedBox = box;
         this.targets.add(new Target(box.x, box.y, box.w, box.h, () -> this.selectKey(clickedBox)));
      }
   }

   @Override
   //#if MC_1_21_11
   public void renderContents(
      GuiGraphics graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
   ) {
   //#else
   public void renderContents(
      GuiGraphicsExtractor graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
   ) {
   //#endif
      this.targets.clear();
      this.keyBoxes.clear();
      this.frameModules = this.modulesSnapshot();
      this.frameMacros = this.macrosSnapshot();
      FontRenderer font = FontRenderer.INSTANCE;
      int lineHeight = font.getHeight();
      Color accent = GuiStyle.accentSolid();
      int screenWidth = GuiScaleUtils.getScaledWidth();
      int screenHeight = GuiScaleUtils.getScaledHeight();

      String title = "Keyboard";
      String subtitle = "Hover to inspect. Click a key to edit its actions.";
      font.drawWithShadow(poseStack, title, (screenWidth - font.getWidth(title)) / 2.0F, 8.0F, TEXT);
      font.drawWithShadow(
         poseStack, subtitle, (screenWidth - font.getWidth(subtitle)) / 2.0F, 8.0F + lineHeight + 2.0F, TEXT_DIM
      );

      boolean editOpen = this.hasSelection || this.pickerMode != PICKER_NONE;
      float editWidth = 210.0F;
      float rightReserve = editOpen ? editWidth + 12.0F : 0.0F;
      float areaWidth = Math.max(200.0F, screenWidth - 16.0F - rightReserve);
      float unit = Math.min(26.0F, Math.min(areaWidth / 18.25F, (screenHeight - 150.0F) / 6.0F));
      if (unit < 10.0F) {
         unit = 10.0F;
      }
      float panelWidth = 18.25F * unit + 8.0F;
      float panelHeight = 6.0F * unit + 8.0F;
      float panelX = 8.0F + Math.max(0.0F, (areaWidth - panelWidth) / 2.0F);
      float panelY = 46.0F;
      this.layoutX = panelX + 4.0F;
      this.layoutY = panelY + 4.0F;
      this.layoutUnit = unit;
      this.buildKeyboardKeys();

      // Mouse block below the keyboard.
      float mousePanelY = panelY + panelHeight + 8.0F;
      float mousePanelHeight = 30.0F;
      float mouseKeyWidth = (panelWidth - 8.0F - 4.0F * 4.0F) / 5.0F;
      String[] mouseLabels = {"Left", "Right", "Middle", "MB4", "MB5"};
      for (int index = 0; index < mouseLabels.length; index++) {
         this.keyBoxes.add(
            new KeyBox(
               index,
               true,
               mouseLabels[index],
               panelX + 4.0F + index * (mouseKeyWidth + 4.0F),
               mousePanelY + 5.0F,
               mouseKeyWidth,
               20.0F
            )
         );
      }

      GuiDrawUtils.fillRect(poseStack, panelX, panelY, panelX + panelWidth, panelY + panelHeight, PANEL_FILL);
      GuiDrawUtils.drawRectOutline(poseStack, panelX, panelY, panelX + panelWidth, panelY + panelHeight, PANEL_BORDER);
      GuiDrawUtils.fillRect(
         poseStack, panelX, mousePanelY, panelX + panelWidth, mousePanelY + mousePanelHeight, PANEL_FILL
      );
      GuiDrawUtils.drawRectOutline(
         poseStack, panelX, mousePanelY, panelX + panelWidth, mousePanelY + mousePanelHeight, PANEL_BORDER
      );

      this.renderKeys(poseStack, mouseX, mouseY, accent);

      String legend = "Green: bound   Red: shared / conflict   Gray: unused";
      float legendY = mousePanelY + mousePanelHeight + 8.0F;
      font.drawWithShadow(poseStack, legend, (screenWidth - font.getWidth(legend)) / 2.0F, legendY, TEXT_DIM);
      String hint = "Click a key to add, change, toggle or remove module binds and macros.";
      font.drawWithShadow(
         poseStack, hint, (screenWidth - font.getWidth(hint)) / 2.0F, legendY + lineHeight + 2.0F, TEXT_DIM
      );

      float doneWidth = 120.0F;
      float doneHeight = 18.0F;
      float doneX = (screenWidth - doneWidth) / 2.0F;
      float doneY = screenHeight - doneHeight - 10.0F;
      this.drawButton(poseStack, doneX, doneY, doneWidth, doneHeight, "Done", mouseX, mouseY, accent, this::closeScreen);

      if (editOpen) {
         float editX = screenWidth - editWidth - 8.0F;
         float editY = 36.0F;
         float editHeight = Math.max(120.0F, screenHeight - editY - 34.0F);
         GuiDrawUtils.fillRect(poseStack, editX, editY, editX + editWidth, editY + editHeight, PANEL_FILL);
         GuiDrawUtils.drawRectOutline(poseStack, editX, editY, editX + editWidth, editY + editHeight, accent);
         float contentX = editX + 8.0F;
         float contentWidth = editWidth - 16.0F;
         float contentTop = editY + 8.0F;
         if (this.pickerMode != PICKER_NONE) {
            this.renderPicker(
               poseStack, contentX, contentTop, contentWidth, editY + editHeight - 8.0F, mouseX, mouseY, accent
            );
         } else {
            this.renderKeyPanel(
               poseStack, contentX, contentTop, contentWidth, editY + editHeight - 8.0F, mouseX, mouseY, accent
            );
         }
      }
   }

   private void renderKeyPanel(
      PoseStack poseStack,
      float x,
      float top,
      float width,
      float bottom,
      int mouseX,
      int mouseY,
      Color accent
   ) {
      FontRenderer font = FontRenderer.INSTANCE;
      int lineHeight = font.getHeight();
      float y = top;
      font.drawWithShadow(poseStack, this.fit("Key: " + this.selectedKeyName(), width), x, y, TEXT);
      y += lineHeight + 6.0F;
      if (this.capturing()) {
         String message = "Press a key or mouse button (Esc cancels)";
         font.drawWithShadow(poseStack, this.fit(message, width), x, y, accent);
         y += lineHeight + 4.0F;
      }
      float addAreaTop = bottom - 3.0F * 18.0F - 6.0F;
      boolean any = false;

      for (Module module : this.frameModules) {
         boolean primary = this.matchesSelected(module.getKeybind());
         boolean secondary = !primary && this.matchesSelected(module.getSecondaryKeybind());
         if (!primary && !secondary) {
            continue;
         }
         if (y + lineHeight + 20.0F > addAreaTop) {
            break;
         }
         any = true;
         font.drawWithShadow(
            poseStack, this.fit(module.getName(), width), x, y, module.isToggled() ? accent : TEXT_DIM
         );
         y += lineHeight + 1.0F;
         float buttonX = x;
         if (primary) {
            String modeText = modeLabel(module.getKeybind().mode());
            float modeWidth = this.buttonWidth(modeText);
            this.drawButton(
               poseStack, buttonX, y, modeWidth, 13.0F, modeText, mouseX, mouseY, accent,
               () -> module.modifyKeybind(binding -> binding.withMode(nextMode(binding.mode())))
            );
            buttonX += modeWidth + 3.0F;
            float keyWidth = this.buttonWidth("Key");
            this.drawButton(
               poseStack, buttonX, y, keyWidth, 13.0F, "Key", mouseX, mouseY, accent,
               () -> this.beginCaptureModule(module, false)
            );
            buttonX += keyWidth + 3.0F;
            float delWidth = this.buttonWidth("Del");
            this.drawButton(
               poseStack, buttonX, y, delWidth, 13.0F, "Del", mouseX, mouseY, accent,
               () -> module.modifyKeybind(binding -> binding.withCode(-1))
            );
            buttonX += delWidth + 3.0F;
         }
         if (secondary) {
            float keyWidth = this.buttonWidth("Key2");
            this.drawButton(
               poseStack, buttonX, y, keyWidth, 13.0F, "Key2", mouseX, mouseY, accent,
               () -> this.beginCaptureModule(module, true)
            );
            buttonX += keyWidth + 3.0F;
            float delWidth = this.buttonWidth("Del2");
            this.drawButton(
               poseStack, buttonX, y, delWidth, 13.0F, "Del2", mouseX, mouseY, accent,
               () -> module.modifySecondaryKeybind(binding -> binding.withCode(-1))
            );
         }
         y += 19.0F;
      }

      for (Macro macro : this.frameMacros) {
         if (!this.matchesSelected(macro.getKeybind())) {
            continue;
         }
         if (y + lineHeight + 20.0F > addAreaTop) {
            break;
         }
         any = true;
         String name = macro.getName() + (macro.isToggled() ? "" : " (off)");
         font.drawWithShadow(poseStack, this.fit(name, width), x, y, macro.isToggled() ? accent : TEXT_DIM);
         y += lineHeight + 1.0F;
         float buttonX = x;
         String runLabel = macro instanceof HoldMacro ? "Hold" : "Run";
         float runWidth = this.buttonWidth(runLabel);
         this.drawButton(
            poseStack, buttonX, y, runWidth, 13.0F, runLabel, mouseX, mouseY, accent,
            macro instanceof HoldMacro ? null : macro::run
         );
         buttonX += runWidth + 3.0F;
         String stateLabel = macro.isToggled() ? "On" : "Off";
         float stateWidth = this.buttonWidth(stateLabel);
         this.drawButton(
            poseStack, buttonX, y, stateWidth, 13.0F, stateLabel, mouseX, mouseY, accent,
            () -> macro.setToggled(!macro.isToggled())
         );
         buttonX += stateWidth + 3.0F;
         float keyWidth = this.buttonWidth("Key");
         this.drawButton(
            poseStack, buttonX, y, keyWidth, 13.0F, "Key", mouseX, mouseY, accent,
            () -> this.beginCaptureMacro(macro)
         );
         buttonX += keyWidth + 3.0F;
         float delWidth = this.buttonWidth("Del");
         this.drawButton(
            poseStack, buttonX, y, delWidth, 13.0F, "Del", mouseX, mouseY, accent,
            () -> macro.setKeybind(Keybind.UNBOUND)
         );
         y += 19.0F;
      }

      if (!any) {
         font.drawWithShadow(poseStack, "No actions on this key.", x, y, TEXT_DIM);
      }

      float addY = bottom - 3.0F * 18.0F;
      this.drawButton(
         poseStack, x, addY, width, 15.0F, "+ Add module", mouseX, mouseY, accent,
         () -> {
            this.clearCapture();
            this.pickerMode = PICKER_MODULES;
            this.pickerScroll = 0;
         }
      );
      this.drawButton(
         poseStack, x, addY + 18.0F, width, 15.0F, "+ Add macro", mouseX, mouseY, accent,
         () -> {
            this.clearCapture();
            this.pickerMode = PICKER_MACROS;
            this.pickerScroll = 0;
         }
      );
      this.drawButton(
         poseStack, x, addY + 36.0F, width, 15.0F, "+ New macro", mouseX, mouseY, accent,
         this::createMacroOnSelectedKey
      );
   }

   private void renderPicker(
      PoseStack poseStack,
      float x,
      float y,
      float width,
      float bottom,
      int mouseX,
      int mouseY,
      Color accent
   ) {
      FontRenderer font = FontRenderer.INSTANCE;
      int lineHeight = font.getHeight();
      boolean modulesPicker = this.pickerMode == PICKER_MODULES;
      font.drawWithShadow(poseStack, modulesPicker ? "Add module" : "Add macro", x, y, TEXT);
      float backWidth = this.buttonWidth("< Back");
      this.drawButton(
         poseStack, x + width - backWidth, y - 2.0F, backWidth, 13.0F, "< Back", mouseX, mouseY, accent,
         () -> this.pickerMode = PICKER_NONE
      );
      float listY = y + lineHeight + 6.0F;
      float rowHeight = 15.0F;
      int visible = Math.max(1, (int)((bottom - listY - 10.0F) / rowHeight));
      // The scroll handler clamps against the real page size, not a guess.
      this.pickerVisibleRows = visible;
      List<Object> entries = new ArrayList<>();
      if (modulesPicker) {
         entries.addAll(this.frameModules);
      } else {
         entries.addAll(this.frameMacros);
      }
      int maxScroll = Math.max(0, entries.size() - visible);
      if (this.pickerScroll > maxScroll) {
         this.pickerScroll = maxScroll;
      }
      if (this.pickerScroll < 0) {
         this.pickerScroll = 0;
      }
      if (entries.isEmpty()) {
         font.drawWithShadow(poseStack, modulesPicker ? "No bindable modules." : "No macros yet.", x, listY, TEXT_DIM);
         return;
      }
      for (int row = 0; row < visible; row++) {
         int index = this.pickerScroll + row;
         if (index >= entries.size()) {
            break;
         }
         Object entry = entries.get(index);
         float rowY = listY + row * rowHeight;
         boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= rowY && mouseY <= rowY + rowHeight - 1.0F;
         if (hovered) {
            GuiDrawUtils.fillRect(poseStack, x, rowY, x + width, rowY + rowHeight - 1.0F, BUTTON_HOVER);
            cursor = CursorType.POINTER;
         }
         String label;
         Keybind existing;
         if (entry instanceof Module module) {
            label = module.getName();
            existing = module.getKeybind();
         } else {
            Macro macro = (Macro)entry;
            label = macro.getName();
            existing = macro.getKeybind();
         }
         String suffix = existing.isUnbound() ? "" : " [" + bindingLabel(existing) + "]";
         font.drawWithShadow(poseStack, this.fit(label + suffix, width - 4.0F), x + 2.0F, rowY + 3.0F, TEXT);
         Runnable action;
         if (entry instanceof Module module) {
            action = () -> {
               module.modifyKeybind(binding -> {
                  Keybind updated = binding.withCode(this.selectedCode).withMouse(this.selectedMouse);
                  return binding.isUnbound() ? updated.withMode(Keybind.Mode.TOGGLE) : updated;
               });
               this.pickerMode = PICKER_NONE;
            };
         } else {
            Macro macro = (Macro)entry;
            action = () -> {
               macro.setKeybind(Keybind.toggle(this.selectedCode, this.selectedMouse));
               this.pickerMode = PICKER_NONE;
            };
         }
         this.targets.add(new Target(x, rowY, width, rowHeight - 1.0F, action));
      }
      if (entries.size() > visible) {
         String scrollHint = (this.pickerScroll + 1) + "-" + Math.min(entries.size(), this.pickerScroll + visible)
            + " / " + entries.size() + "  (scroll)";
         font.drawWithShadow(poseStack, scrollHint, x, bottom - lineHeight, TEXT_DIM);
      }
   }

   private void createMacroOnSelectedKey() {
      List<Macro> existing = this.macrosSnapshot();
      String name = "Macro";
      int suffix = 1;
      boolean duplicate = true;
      while (duplicate) {
         duplicate = false;
         for (Macro macro : existing) {
            if (macro.getName().equalsIgnoreCase(name)) {
               duplicate = true;
               break;
            }
         }
         if (duplicate) {
            suffix++;
            name = "Macro" + suffix;
         }
      }
      SimpleMacro created = new SimpleMacro(name, Keybind.toggle(this.selectedCode, this.selectedMouse));
      ClientContext.macroRegistry.registerEntry(created);
      this.pickerMode = PICKER_NONE;
   }

   @Override
   public void onMouseClick(double mouseX, double mouseY, int button) {
      if (this.capturing()) {
         if (button >= 0 && button <= 7) {
            this.applyCapture(button, true);
         }
         return;
      }
      for (int index = this.targets.size() - 1; index >= 0; index--) {
         Target target = this.targets.get(index);
         if (mouseX >= target.x
            && mouseX <= target.x + target.w
            && mouseY >= target.y
            && mouseY <= target.y + target.h) {
            if (button == 0) {
               target.action.run();
            }
            return;
         }
      }
   }

   private boolean handleKey(int keyCode) {
      if (this.capturing()) {
         if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.clearCapture();
         } else {
            this.applyCapture(keyCode, false);
         }
         return true;
      }
      if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
         if (this.pickerMode != PICKER_NONE) {
            this.pickerMode = PICKER_NONE;
            return true;
         }
         this.closeScreen();
         return true;
      }
      return false;
   }

   //#if MC_1_21_8
   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.handleKey(keyCode)) {
         return true;
      }
      return super.keyPressed(keyCode, scanCode, modifiers);
   }
   //#else
   @Override
   public boolean keyPressed(KeyEvent event) {
      if (this.handleKey(event.key())) {
         return true;
      }
      return super.keyPressed(event);
   }
   //#endif

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      if (this.pickerMode != PICKER_NONE) {
         int maxScroll = Math.max(
            0, (this.pickerMode == PICKER_MODULES ? this.frameModules.size() : this.frameMacros.size()) - this.pickerVisibleRows
         );
         int next = this.pickerScroll - (int)Math.round(verticalAmount);
         if (next < 0) {
            next = 0;
         }
         if (next > maxScroll) {
            next = maxScroll;
         }
         this.pickerScroll = next;
         return true;
      }
      return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   private static final class KeyBox {
      private final int code;
      private final boolean mouse;
      private final String label;
      private final float x;
      private final float y;
      private final float w;
      private final float h;

      private KeyBox(int code, boolean mouse, String label, float x, float y, float w, float h) {
         this.code = code;
         this.mouse = mouse;
         this.label = label;
         this.x = x;
         this.y = y;
         this.w = w;
         this.h = h;
      }
   }

   private static final class Target {
      private final float x;
      private final float y;
      private final float w;
      private final float h;
      private final Runnable action;

      private Target(float x, float y, float w, float h, Runnable action) {
         this.x = x;
         this.y = y;
         this.w = w;
         this.h = h;
         this.action = action;
      }
   }
}
