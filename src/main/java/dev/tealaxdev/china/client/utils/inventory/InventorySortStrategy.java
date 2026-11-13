/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.utils.inventory;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.settings.options.InventorySorterScopeChoice;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

public interface InventorySortStrategy {
   static ItemStack getInventoryStack(int inventorySlot) {
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      return player.getInventory().getItem(inventorySlot);
   }

   Integer[] getSourceSlots(InventorySorterScopeChoice scope);
}
