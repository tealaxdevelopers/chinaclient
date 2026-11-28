package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetting;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;

public class NoPeekModule extends Module {
   public static NoPeekModule INSTANCE;
   private final Setting<Boolean> loginSetting;
   private final Setting<Boolean> registerSetting;
   private final Setting<Boolean> lSetting;
   private final Setting<String> markerSetting;

   public NoPeekModule() {
      super("NoPeek", "Obfuscates login/register passwords in the chat input.", ModuleCategory.MISC, new String[0]);
      this.loginSetting = this.add(new BooleanSetting("Login", true));
      this.registerSetting = this.add(new BooleanSetting("Register", true));
      this.lSetting = this.add(new BooleanSetting("L", true));
      this.markerSetting = this.add(new StringSetting("Marker", "*"));
      INSTANCE = this;
   }

   public static String maskForChat(Object editBox, String text) {
      if (text == null || text.isEmpty()) {
         return text;
      }
      NoPeekModule module = INSTANCE;
      if (module == null || !module.isToggled()) {
         return text;
      }
      if (!(Minecraft.getInstance().screen instanceof ChatScreen)) {
         return text;
      }
      return module.mask(text);
   }

   private String mask(String text) {
      String[] parts = text.split(" ", -1);
      int firstWordIndex = 0;
      while (firstWordIndex < parts.length && parts[firstWordIndex].isEmpty()) {
         firstWordIndex++;
      }
      if (firstWordIndex >= parts.length
         || !parts[firstWordIndex].startsWith("/")
         || !this.shouldObfuscate(parts[firstWordIndex])) {
         return text;
      }

      String marker = this.obfuscationChar();
      StringBuilder masked = new StringBuilder();
      for (int index = 0; index < firstWordIndex; index++) {
         masked.append(' ');
      }
      masked.append(parts[firstWordIndex]);
      for (int index = firstWordIndex + 1; index < parts.length; index++) {
         masked.append(' ');
         masked.append(marker.repeat(parts[index].length()));
      }
      return masked.toString();
   }

   private boolean shouldObfuscate(String command) {
      // Minecraft commands are case-insensitive; an uppercase "/LOGIN" left the
      // password fully visible before this normalization.
      String normalized = command.toLowerCase(Locale.ROOT);
      return (normalized.equals("/login") && this.loginSetting.getValue())
         || (normalized.equals("/l") && this.lSetting.getValue())
         || ((normalized.equals("/register") || normalized.equals("/reg")) && this.registerSetting.getValue());
   }

   private String obfuscationChar() {
      String marker = this.markerSetting.getValue();
      return marker == null || marker.isEmpty() ? "*" : marker.substring(0, 1);
   }
}
