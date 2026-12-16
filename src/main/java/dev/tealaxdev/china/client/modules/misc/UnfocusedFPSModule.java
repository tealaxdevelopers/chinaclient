package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

public class UnfocusedFPSModule extends Module {
   private final Setting<Integer> fpsSetting;

   public UnfocusedFPSModule() {
      super("UnfocusedFPS", "Lowers your FPS while the game window is in the background.", ModuleCategory.MISC, new String[0]);
      this.fpsSetting = this.add(new NumberSetting<>("FPS", 30, 5, 240));
      this.setDrawn(false);
   }

   /** FPS cap applied while the window is unfocused. */
   public int getFpsLimit() {
      return this.fpsSetting.getValue();
   }
}
