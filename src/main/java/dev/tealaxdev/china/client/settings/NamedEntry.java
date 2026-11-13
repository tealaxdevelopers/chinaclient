/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.settings;

import net.minecraft.network.chat.Component;

public interface NamedEntry {
   String getName();

   default NamedEntry withName(String name) {
      return () -> name;
   }

   default Component getDisplayComponent() {
      return Component.literal(this.getName());
   }
}
