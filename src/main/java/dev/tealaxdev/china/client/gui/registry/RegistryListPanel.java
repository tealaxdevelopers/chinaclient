/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.gui.registry;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.gui.panels.Panel;

class RegistryListPanel extends Panel {

   public RegistryListPanel(String title) {
      super(title);
   }

   @Override
   protected int getHeightLimit() {
      return ClientAccess.cnclientMinecraft.getWindow().getGuiScaledHeight() / 2 + 10;
   }

}
