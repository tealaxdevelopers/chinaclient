/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.settings.options;

import dev.tealaxdev.china.client.settings.NamedEntry;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum AntiPhaseMaterialChoice implements NamedEntry {
   LADDER("Ladder", Items.LADDER),
   VINE("Vine", Items.VINE),
   SCAFFOLDING("Scaffolding", Items.SCAFFOLDING),
   ITEMFRAME("ItemFrame", Items.ITEM_FRAME);

   private final String displayName;
   private final Item item;

   @Override
   public String getName() {
      return this.displayName;
   }

   AntiPhaseMaterialChoice(String displayName, Item item) {
      this.displayName = displayName;
      this.item = item;
   }

   public Item getItem() {
      return this.item;
   }
}
