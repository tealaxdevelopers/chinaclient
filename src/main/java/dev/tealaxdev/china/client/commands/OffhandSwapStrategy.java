/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.network.PacketSender;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.item.Item;

public class OffhandSwapStrategy implements ActionSwapStrategy {

   @Override
   public SwapSlots findSlots(Item[] items) {
      return new SwapSlots(InventoryUtils.findHotbarSlot(items), 0);
   }

   private void swapWithOffhand(SwapSlots slots) {
      if (slots.sourceSlot() < 0 || slots.sourceSlot() > 8) {
         return;
      }
      InventoryUtils.selectHotbarSlot(slots.sourceSlot());
      PacketSender.sendPlayerAction(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN);
   }

   @Override
   public void apply(SwapSlots slots) {
      this.swapWithOffhand(slots);
   }

   @Override
   public void undo(SwapSlots slots) {
      this.swapWithOffhand(slots);
   }

}
