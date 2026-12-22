package dev.tealaxdev.china.client.utils.inventory;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.settings.options.InventorySorterScopeChoice;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

public interface InventorySortStrategy {
   static ItemStack getInventoryStack(int inventorySlot) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return ItemStack.EMPTY;
      }
      return player.getInventory().getItem(inventorySlot);
   }

   Integer[] getSourceSlots(InventorySorterScopeChoice scope);
}
