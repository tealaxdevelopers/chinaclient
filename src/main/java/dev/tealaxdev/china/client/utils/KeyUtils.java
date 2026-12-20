package dev.tealaxdev.china.client.utils;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.modules.Keybind;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import com.mojang.blaze3d.platform.Window;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class KeyUtils implements ClientAccess {
   private static final Map<String, Integer> KEY_ALIASES;

   public static boolean isControlDown() {
      return isPhysicalKeyDown(GLFW.GLFW_KEY_LEFT_CONTROL) || isPhysicalKeyDown(GLFW.GLFW_KEY_RIGHT_CONTROL);
   }

   public static Map<String, Integer> getKeyAliases() {
      return KEY_ALIASES;
   }

   public static boolean isAltDown() {
      // Both sides, like isShiftDown()/isControlDown(): a user holding right
      // alt could not trigger the alt modifier shortcut in the view-model editor.
      return isPhysicalKeyDown(GLFW.GLFW_KEY_LEFT_ALT) || isPhysicalKeyDown(GLFW.GLFW_KEY_RIGHT_ALT);
   }

   private KeyUtils() {
   }

   static {
      KEY_ALIASES = Map.ofEntries(
         Map.entry("rshift", GLFW.GLFW_KEY_RIGHT_SHIFT),
         Map.entry("rctrl", GLFW.GLFW_KEY_RIGHT_CONTROL),
         Map.entry("ralt", GLFW.GLFW_KEY_RIGHT_ALT),
         Map.entry("lshift", GLFW.GLFW_KEY_LEFT_SHIFT),
         Map.entry("lctrl", GLFW.GLFW_KEY_LEFT_CONTROL),
         Map.entry("lalt", GLFW.GLFW_KEY_LEFT_ALT),
         Map.entry("shift", GLFW.GLFW_KEY_LEFT_SHIFT),
         Map.entry("alt", GLFW.GLFW_KEY_LEFT_ALT),
         Map.entry("ctrl", GLFW.GLFW_KEY_LEFT_CONTROL),
         Map.entry("capslock", GLFW.GLFW_KEY_CAPS_LOCK)
      );
   }

   public static String getKeyName(Keybind binding) {
      int keyCode = binding.code();

      boolean mouse = binding.mouse();
      return getKeyName(keyCode, mouse);
   }

   public static boolean isPhysicallyDown(KeyMapping mapping) {
      Key key = mapping.key;
      if (key.getType() == Type.MOUSE) {
         int button = key.getValue();

         return isPhysicalMouseButtonDown(button);
      } else {
         int keyCode = key.getValue();
         return isPhysicalKeyDown(keyCode);
      }
   }

   public static Keybind parseKeybind(String bindingText) {
      Locale rootLocale = Locale.ROOT;
      String lowerText = bindingText.toLowerCase(rootLocale);

      String mousePrefix = "mouse";
      if (lowerText.startsWith(mousePrefix)) {
         String digits = lowerText.substring(mousePrefix.length());

         try {
            int mouseButton = Integer.parseInt(digits);
            return Keybind.toggle(mouseButton, true);
         } catch (NumberFormatException malformedMouse) {
            throw new IllegalArgumentException("Unknown mouse key: " + digits);
         }
      } else {
         Map<String, Integer> aliases = KEY_ALIASES;
         Integer aliasCode = aliases.get(lowerText);
         if (aliasCode != null) {
            int aliasKeyCode = aliasCode;
            return Keybind.toggle(aliasKeyCode, false);
         } else {
            String normalizedKeyName = lowerText.replace("_", ".");
            String translationKey = "key.keyboard." + normalizedKeyName;
            Key key = InputConstants.getKey(translationKey);
            int resolvedCode = key.getValue();
            return Keybind.toggle(resolvedCode, false);
         }
      }
   }

   public static boolean isPhysicallyDown(Keybind binding) {
      if (binding.mouse()) {
         int button = binding.code();

         return isPhysicalMouseButtonDown(button);
      } else {
         int keyCode = binding.code();
         return isPhysicalKeyDown(keyCode);
      }
   }

   public static String getKeyName(int keyCode, boolean mouse) {
      if (keyCode < 0) {
         return "NONE";
      } else if (mouse) {
         return "MOUSE" + keyCode;
      } else {
          //#if MC_1_21_8
          Key key = InputConstants.getKey(keyCode, 0);
          //#else
          Key key = InputConstants.getKey(new net.minecraft.client.input.KeyEvent(keyCode, 0, 0));
          //#endif
         String translationKey = key.getName();

         String displayName = translationKey.replace("key.keyboard.", "").replace(".", "_");
         return displayName.toUpperCase(java.util.Locale.ROOT);
      }
   }

   public static boolean isPhysicalMouseButtonDown(int button) {
      // Mirrors the guard in isPhysicalKeyDown(): GLFW rejects negative
      // buttons, and a hand-edited config can hold "mouse-1".
      if (button < 0) {
         return false;
      }
      Window window = ClientAccess.mc().getWindow();
      long handle = window.handle();
      return GLFW.glfwGetMouseButton(handle, button) == 1;
   }

    public static boolean isPhysicalKeyDown(int keyCode) {
        if (keyCode <= 7) {
            return false;
        }
        Window window = ClientAccess.mc().getWindow();
        long handle = window.handle();
        return GLFW.glfwGetKey(handle, keyCode) == 1;
    }

   public static boolean isShiftDown() {
      return isPhysicalKeyDown(GLFW.GLFW_KEY_LEFT_SHIFT) || isPhysicalKeyDown(GLFW.GLFW_KEY_RIGHT_SHIFT);
   }

}
