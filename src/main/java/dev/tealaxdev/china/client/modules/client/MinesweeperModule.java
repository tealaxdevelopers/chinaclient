package dev.tealaxdev.china.client.modules.client;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.screens.GameScreen;
import dev.tealaxdev.china.client.modules.Keybind;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.options.GameType;
import net.minecraft.client.gui.screens.ChatScreen;

/** Opens the games GUI with Minesweeper selected. */
public final class MinesweeperModule extends Module {
   public static MinesweeperModule INSTANCE;

   public MinesweeperModule() {
      super("Minesweeper", "Opens Minesweeper.", ModuleCategory.CLIENT, new String[0]);
      // A menu module: only on while its screen is open, never restored from config.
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
      if (ClientAccess.mc().screen instanceof GameScreen) {
         return;
      }
      Runnable openTask = () -> new GameScreen(GameType.MINESWEEPER).open();
      if (ClientAccess.mc().screen instanceof ChatScreen) {
         ClientContext.taskScheduler.scheduleRotationTask(openTask, 0);
      } else {
         openTask.run();
      }
   }

   @Override
   public void onDisable() {
      if (ClientAccess.mc().screen instanceof GameScreen screen) {
         screen.dismissFromModule();
      }
   }
}
