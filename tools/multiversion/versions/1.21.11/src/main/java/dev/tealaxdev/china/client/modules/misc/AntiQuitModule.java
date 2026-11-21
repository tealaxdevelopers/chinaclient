/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;

public class AntiQuitModule extends Module {
   public final Setting<Boolean> disconnectSetting;
   public final Setting<Boolean> gameCloseSetting;

   public AntiQuitModule() {
      super("AntiQuit", "Prevents you from quitting the game/server accidentally.", ModuleCategory.MISC, new String[]{"antidisconnect"});
      this.disconnectSetting = this.add(new BooleanSetting("Disconnect", false));
      this.gameCloseSetting = this.add(new BooleanSetting("GameClose", false));
   }
}
