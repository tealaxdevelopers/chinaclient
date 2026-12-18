package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.inventory.ArmorSlot;
import dev.tealaxdev.china.client.managers.InventoryStateManager;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;

import java.util.Collection;
import java.util.Comparator;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.world.inventory.AbstractContainerMenu;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ArmorSwapAction implements ClientAccess {
   private boolean quickMove;
   private boolean alternative;
   private final ArmorSlot armorKind;
   private final int inventorySlot;

   ArmorSwapAction(ArmorSlot armorKind, int inventorySlot) {
      this.armorKind = armorKind;
      this.inventorySlot = inventorySlot;
   }

   public void setQuickMove(boolean quickMove) {
      this.quickMove = quickMove;
   }

   public void setAlternative(boolean alternative) {
      this.alternative = alternative;
   }

   protected void execute() {
      if (this.quickMove) {
         int armorContainerSlot = 8;
         ArmorSlot armorKindForRemoval = this.armorKind;
         armorContainerSlot -= armorKindForRemoval.getArmorIndex();
//#if MC_1_21_11
         ClickType quickMoveClick = ClickType.QUICK_MOVE;
//#else
         ContainerInput quickMoveClick = ContainerInput.QUICK_MOVE;
//#endif
         InventoryUtils.clickSlot(armorContainerSlot, 0, quickMoveClick);
         return;
      }

      boolean firstModeBlocked = InventoryStateManager.wouldReachClickLimit(ClientContext.inventoryStateManager, 4);

      boolean secondModeBlocked = InventoryStateManager.wouldReachClickLimit(ClientContext.inventoryStateManager, 3);

      int sourceContainerSlot = InventoryUtils.toMenuSlot(this.inventorySlot);

      // Tıklama batching penceresi çağıran (AutoArmorModule) tarafından tüm
      // swap dizisi için tek seferde yönetilir; burada pencere açıp kapatmak
      // Frequency > 1 iken aksiyonlar arasında close() paketi gönderilmesine
      // yol açıyordu.
      if (this.alternative && !firstModeBlocked) {
         boolean canPlaceCarriedStack = true;
         ItemStack carriedBeforePlacement = InventoryUtils.getCarriedStack();
         if (!carriedBeforePlacement.isEmpty()) {
            ItemStack carriedForPlacement = InventoryUtils.getCarriedStack();
            canPlaceCarriedStack = this.returnCarriedStack(carriedForPlacement);
         }
         if (canPlaceCarriedStack) {
            int destinationContainerSlot = 8;
            ArmorSlot destinationArmorKind = this.armorKind;
            destinationContainerSlot -= destinationArmorKind.getArmorIndex();
            InventoryUtils.swapMenuSlots(sourceContainerSlot, destinationContainerSlot);
         }
      } else if (!secondModeBlocked) {
         int destinationContainerSlot = 8;
         ArmorSlot destinationArmorKind = this.armorKind;
         destinationContainerSlot -= destinationArmorKind.getArmorIndex();
         InventoryUtils.swapSlotsWithPickup(sourceContainerSlot, destinationContainerSlot);
      }
   }

   private boolean returnCarriedStack(ItemStack carriedStack) {
      Collection<Slot> slots = ClientAccess.mc().player.containerMenu.slots;
      Stream<Slot> candidates = slots.stream()
         .filter(slot -> {
            int slotIndex = slot.index;
            return slotIndex > 8 && slotIndex < 45;
         })
         .filter(slot -> AbstractContainerMenu.canItemQuickReplace(slot, carriedStack, false));
      Comparator<Slot> slotOrder = Comparator.comparingInt(slot -> slot.index);
      Optional<Slot> destination = candidates.min(slotOrder);
      Consumer<Slot> pickup = slot -> {
         int slotIndex = slot.index;
//#if MC_1_21_11
         ClickType pickupClick = ClickType.PICKUP;
//#else
         ContainerInput pickupClick = ContainerInput.PICKUP;
//#endif
         InventoryUtils.clickSlot(slotIndex, 0, pickupClick);
      };
      destination.ifPresent(pickup);
      return destination.isPresent();
   }
}

