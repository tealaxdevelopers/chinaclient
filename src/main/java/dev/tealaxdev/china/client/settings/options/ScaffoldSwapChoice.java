package dev.tealaxdev.china.client.settings.options;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.settings.NamedEntry;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;

public enum ScaffoldSwapChoice implements ClientAccess, NamedEntry {
   NONE("None"),
   NORMAL("Normal") {
      @Override
      public void runWithSlot(int slot, Runnable action) {
         InventoryUtils.selectHotbarSlotForPlacement(slot);
         action.run();
      }
   },
   SILENT("Silent") {

      @Override
      public void runWithSlot(int slot, Runnable action) {
         LocalPlayer player = ClientAccess.mc().player;
         Inventory inventory = player.getInventory();
         int originalSlot = inventory.getSelectedSlot();

         InventoryUtils.selectHotbarSlotForPlacement(slot);
         try {
            action.run();
         } finally {
            // The action is module code and may throw; the swap must still be undone.
            InventoryUtils.selectHotbarSlotForPlacement(originalSlot);
         }
      }

   };

   private final String displayName;

   @Override
   public String getName() {
      return this.displayName;
   }

   ScaffoldSwapChoice(String displayName) {
      this.displayName = displayName;
   }

   public void runWithSlot(int slot, Runnable action) {
      LocalPlayer player = ClientAccess.mc().player;
      Inventory inventory = player.getInventory();
      if (inventory.getSelectedSlot() == slot) {
         action.run();
      }
   }
}
