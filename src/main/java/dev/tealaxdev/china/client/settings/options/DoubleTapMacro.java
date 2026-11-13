/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.settings.options;

import dev.tealaxdev.china.client.modules.Keybind;
import dev.tealaxdev.china.client.modules.misc.Macro;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import java.util.Iterator;

public class DoubleTapMacro extends Macro {
   private final ElapsedTimer tapTimer = new ElapsedTimer();

   public DoubleTapMacro(String name, Keybind keybind) {
      super(name, MacroType.DOUBLE_TAP, keybind);
   }

   @Override
   public void run() {
      if (this.tapTimer.hasElapsed(300L)) {
         this.tapTimer.reset();
      } else {
         Iterator commands = this.commands.iterator();
         while (commands.hasNext()) {
            String command = (String)commands.next();
            Macro.executeCommands(command);
         }
         this.tapTimer.clear();
      }
   }

}
