package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;

import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.Equippable;

public class ArmorSwapStrategy implements ActionSwapStrategy {

   @Override
   public SwapSlots findSlots(Item[] items) {
      for (Item item : items) {
         if (!ActionCommand.canEquip(item)) {
            return SwapSlots.INVALID;
         }

         DataComponentGetter components = item.components();
         DataComponentType<?> componentType = DataComponents.EQUIPPABLE;
         Object component = components.get(componentType);
         if (!(component instanceof Equippable equippable)) {
            continue;
         }
         // Only the four humanoid armor slots map onto InventoryMenu slots
         // (5 head, 6 chest, 7 legs, 8 feet). EquipmentSlot.getIndex() is not
         // armor-only: OFFHAND, BODY and SADDLE share indexes 0/1 with FEET
         // and LEGS, so "8 - index" swapped a shield into the leggings slot.
         int targetSlot = switch (equippable.slot()) {
            case HEAD -> 5;
            case CHEST -> 6;
            case LEGS -> 7;
            case FEET -> 8;
            default -> -1;
         };
         if (targetSlot == -1) {
            continue;
         }
         // findInventorySlot returns a raw inventory index; the swap clicks
         // menu slots (hotbar 0-8 lives at 36-44 in InventoryMenu).
         int sourceSlot = InventoryUtils.toMenuSlot(InventoryUtils.findInventorySlot(item));
         if (sourceSlot == -1) {
            continue;
         }
         return new SwapSlots(sourceSlot, targetSlot);
      }
      return SwapSlots.INVALID;
   }

   @Override
   public void apply(SwapSlots slots) {
      InventoryUtils.swapSlotsWithPickup(slots.sourceSlot(), slots.targetSlot());
   }

   @Override
   public void undo(SwapSlots slots) {
      InventoryUtils.swapSlotsWithPickup(slots.targetSlot(), slots.sourceSlot());
   }

}
