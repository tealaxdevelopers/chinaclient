/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.utils.inventory;

import net.minecraft.util.BitStorage;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;

public interface PalettedContainerDataAccess {
   static BitStorage getStorage(PalettedContainer container) {
      PalettedContainerDataAccess data = ((PalettedContainerAccess)container).cnclient$data();
      return data.cnclient$storage();
   }

   static Palette getPalette(PalettedContainer container) {
      PalettedContainerDataAccess data = ((PalettedContainerAccess)container).cnclient$data();
      return data.cnclient$palette();
   }

   BitStorage cnclient$storage();

   Palette cnclient$palette();
}
