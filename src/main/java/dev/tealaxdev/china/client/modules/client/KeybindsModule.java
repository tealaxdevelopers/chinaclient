package dev.tealaxdev.china.client.modules.client;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.screens.KeybindsScreen;
import dev.tealaxdev.china.client.modules.Keybind;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import net.minecraft.client.gui.screens.ChatScreen;

public final class KeybindsModule extends Module {
   public static KeybindsModule INSTANCE;

   public KeybindsModule() {
      super("Keybinds", "Shows the keyboard and mouse overlay to manage module binds and macros.", ModuleCategory.CLIENT, new String[0]);
      // A menu module: it is only on while its screen is open, so it must
      // never be restored as enabled from config on the next launch.
      this.ignoreState();
      this.setDrawn(false);
      INSTANCE = this;
   }

   @Override
   public Keybind getKeybind() {
      Keybind keybind = super.getKeybind();
      if (keybind.mode() != Keybind.Mode.TOGGLE) {
         keybind = keybind.withMode(Keybind.Mode.TOGGLE);
         this.setKeybind(keybind);
      }
      return keybind;
   }

   @Override
   public void onEnable() {
      if (ClientAccess.mc().screen instanceof KeybindsScreen) {
         return;
      }
      Runnable openTask = () -> new KeybindsScreen().open();
      if (ClientAccess.mc().screen instanceof ChatScreen) {
         // Closing the chat screen right now would race with screen handling.
         ClientContext.taskScheduler.scheduleRotationTask(openTask, 0);
      } else {
         openTask.run();
      }
   }

   @Override
   public void onDisable() {
      if (ClientAccess.mc().screen instanceof KeybindsScreen screen) {
         screen.dismissFromModule();
      }
   }
}
