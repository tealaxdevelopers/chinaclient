package dev.tealaxdev.china.client.utils.inventory;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public record ShulkerBoxItemPreview(
   ItemStack containerStack,
   ItemStack previewStack
) {
   public static ShulkerBoxItemPreview create(ItemStack stack) {
      Item containerItem = stack.getItem();

      if (!ItemUtils.isShulkerBox(containerItem)) {
         return null;
      }

      DataComponentType<ItemContainerContents> containerType = DataComponents.CONTAINER;
      ItemContainerContents contents = ((DataComponentHolder)stack).get(containerType);
      if (contents == null) {
         return null;
      }

      Map<Item, Integer> occupiedSlotCounts = new HashMap<>();
//#if MC_1_21_11
      Iterator<ItemStack> stacksIterator = contents.stream().toList().iterator();
//#else
      Iterator<ItemStack> stacksIterator = contents.allItemsCopyStream().toList().iterator();
//#endif

      while (stacksIterator.hasNext()) {
         ItemStack containedStack = stacksIterator.next();
         if (!containedStack.isEmpty()) {
            Item containedItem = containedStack.getItem();
            Integer previousSlotCount = occupiedSlotCounts.getOrDefault(containedItem, 0);
            int nextSlotCount = 1 + previousSlotCount;
            occupiedSlotCounts.put(containedItem, nextSlotCount);
         }
      }

      if (occupiedSlotCounts.isEmpty()) {
         return null;
      }

      // Ties (two items in the same number of slots) resolve by registry id so
      // the preview does not depend on HashMap iteration order.
      Entry<Item, Integer> selectedEntry = occupiedSlotCounts.entrySet().stream()
         .max(Comparator.<Entry<Item, Integer>>comparingInt(Entry::getValue)
            .thenComparingInt(entry -> Item.getId(entry.getKey())))
         .orElse(null);
      if (selectedEntry == null) {
         return null;
      }

      return new ShulkerBoxItemPreview(stack, selectedEntry.getKey().getDefaultInstance());
   }
}

