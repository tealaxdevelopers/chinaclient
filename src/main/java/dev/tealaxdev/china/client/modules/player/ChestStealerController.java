/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.ClientAccess;

public abstract class ChestStealerController implements ClientAccess {
   protected final ChestStealerModule module;

   public ChestStealerController(ChestStealerModule module) {
      this.module = module;
   }

}
