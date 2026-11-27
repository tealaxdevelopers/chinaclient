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

      return new SwapSlots(InventoryUtils.toMenuSlot(InventoryUtils.findInventorySlot(items)), 40);
   }

   @Override
   public void apply(SwapSlots slots) {
      MultiPlayerGameMode gameMode = ClientAccess.cnclientMinecraft.gameMode;
      int containerId = ClientAccess.cnclientMinecraft.player.containerMenu.containerId;
//#if MC_1_21_11
      gameMode.handleInventoryMouseClick(containerId, slots.sourceSlot(), 40, ClickType.SWAP, ClientAccess.cnclientMinecraft.player);
//#else
      gameMode.handleContainerInput(containerId, slots.sourceSlot(), 40, ContainerInput.SWAP, ClientAccess.cnclientMinecraft.player);
//#endif
   }

   @Override
   public void undo(SwapSlots slots) {
      MultiPlayerGameMode gameMode = ClientAccess.cnclientMinecraft.gameMode;
      int containerId = ClientAccess.cnclientMinecraft.player.containerMenu.containerId;
//#if MC_1_21_11
      gameMode.handleInventoryMouseClick(containerId, slots.sourceSlot(), 40, ClickType.SWAP, ClientAccess.cnclientMinecraft.player);
//#else
      gameMode.handleContainerInput(containerId, slots.sourceSlot(), 40, ContainerInput.SWAP, ClientAccess.cnclientMinecraft.player);
//#endif
   }

}

