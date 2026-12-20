package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.item.Item;

public class OffhandSwapStrategy implements ActionSwapStrategy {

   @Override
   public SwapSlots findSlots(Item[] items) {
      int inventorySlot = InventoryUtils.findInventorySlot(items);
      if (inventorySlot < 0) {
         return SwapSlots.INVALID;
      }
      return new SwapSlots(InventoryUtils.toMenuSlot(inventorySlot), 40);
   }

   @Override
   public void apply(SwapSlots slots) {
      if (slots == null || slots.isInvalid()) {
         return;
      }
      MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
      if (gameMode == null || ClientAccess.mc().player == null) {
         return;
      }
      int containerId = ClientAccess.mc().player.containerMenu.containerId;
//#if MC_1_21_11
      gameMode.handleInventoryMouseClick(containerId, slots.sourceSlot(), 40, ClickType.SWAP, ClientAccess.mc().player);
//#else
      gameMode.handleContainerInput(containerId, slots.sourceSlot(), 40, ContainerInput.SWAP, ClientAccess.mc().player);
//#endif
   }

   @Override
   public void undo(SwapSlots slots) {
      if (slots == null || slots.isInvalid()) {
         return;
      }
      MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
      if (gameMode == null || ClientAccess.mc().player == null) {
         return;
      }
      int containerId = ClientAccess.mc().player.containerMenu.containerId;
//#if MC_1_21_11
      gameMode.handleInventoryMouseClick(containerId, slots.sourceSlot(), 40, ClickType.SWAP, ClientAccess.mc().player);
//#else
      gameMode.handleContainerInput(containerId, slots.sourceSlot(), 40, ContainerInput.SWAP, ClientAccess.mc().player);
//#endif
   }

}

