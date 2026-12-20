package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeStartDestroyBlockEvent;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

public class ItemSaverModule extends Module {
   public static boolean isSafeToUse(ItemStack stack) {
      if (stack.isEmpty() || !stack.isDamageableItem() || stack.has(DataComponents.EQUIPPABLE) || stack.is(Items.ELYTRA)) {
         return true;
      }
      return InventoryUtils.getDurabilityPercent(stack) > 5.0F;
   }

   /**
    * Picks the hotbar slot to switch to before a block break: the safe stack
    * with the highest destroy speed, skipping the nearly broken one.
    *
    * <p>The old code always picked the adjacent slot, which can hold another
    * nearly broken tool (or the same item split in two stacks).
    *
    * @param inventory Player inventory
    * @param excludedSlot Currently selected, unsafe slot
    * @param state Block being mined
    * @return A safe hotbar slot, or -1 when every other slot is unsafe
    */
   private static int findSafeHotbarSlot(Inventory inventory, int excludedSlot, BlockState state) {
      int bestSlot = -1;
      double bestSpeed = -1.0D;
      for (int slot = 0; slot < 9; slot++) {
         if (slot == excludedSlot) {
            continue;
         }
         ItemStack candidate = inventory.getItem(slot);
         if (!isSafeToUse(candidate)) {
            continue;
         }
         double speed = candidate.getDestroySpeed(state);
         if (speed > bestSpeed) {
            bestSpeed = speed;
            bestSlot = slot;
         }
      }
      return bestSlot;
   }

   @EventHandler
   private void onMultiPlayerGameModeStartDestroyBlockEvent(MultiPlayerGameModeStartDestroyBlockEvent event) {
      Inventory inventory = ClientAccess.mc().player.getInventory();
      int selectedSlot = inventory.getSelectedSlot();
      if (isSafeToUse(inventory.getItem(selectedSlot))) {
         return;
      }
      BlockState state = ClientAccess.mc().level.getBlockState(event.getPos());
      int replacementSlot = findSafeHotbarSlot(inventory, selectedSlot, state);
      if (replacementSlot != -1) {
         InventoryUtils.selectHotbarSlotForPlacement(replacementSlot);
      }
      event.cancel();
   }

   public ItemSaverModule() {
      super("ItemSaver", "Prevents your tools from breaking.", ModuleCategory.PLAYER, new String[0]);
   }
}
