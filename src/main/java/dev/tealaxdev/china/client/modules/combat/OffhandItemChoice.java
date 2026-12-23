package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.exploit.XCarryModule;
import dev.tealaxdev.china.client.settings.NamedEntry;

import java.util.OptionalInt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public enum OffhandItemChoice implements ClientAccess, NamedEntry {
   Totem("Totem", Items.TOTEM_OF_UNDYING),
   Crystal("Crystal", Items.END_CRYSTAL),
   Gapple("Gapple", Items.GOLDEN_APPLE) {
      @Override
      public Item getItem(boolean useCrapple) {
         return useCrapple ? super.getItem(true) : Items.ENCHANTED_GOLDEN_APPLE;
      }
   },
   Custom("Custom", Items.SHIELD) {
      @Override
      public Item getItem(boolean useCrapple) {
         OffhandModule off = OffhandItemChoice.getOffhand();
         if (off == null || off.customSetting == null || off.customSetting.getValue() == null) {
            return null;
         }
         return off.customSetting.getValue().stream().findAny().orElse(null);
      }
   };

   private static XCarryModule xCarryModule;
   private static OffhandModule offhandModule;

   private static XCarryModule getXCarry() {
      if (xCarryModule == null) {
         xCarryModule = ClientContext.getModule(XCarryModule.class);
      }
      return xCarryModule;
   }

   private static OffhandModule getOffhand() {
      if (offhandModule == null) {
         offhandModule = ClientContext.getModule(OffhandModule.class);
      }
      return offhandModule;
   }

   private final String displayName;
   private final Item defaultItem;

   @Override
   public String getName() {
      return this.displayName;
   }

   OffhandItemChoice(String displayName, Item defaultItem) {
      this.displayName = displayName;
      this.defaultItem = defaultItem;
   }

   public Item getItem(boolean useCrapple) {
      return this.defaultItem;
   }

   public int findContainerSlot(boolean useCrapple) {
      Item itemToFind = this.getItem(useCrapple);
      LocalPlayer player = ClientAccess.mc().player;
      if (itemToFind == null || player == null) return -1;

      if (player.getOffhandItem().is(itemToFind)) return -1;
      AbstractContainerMenu menu = player.containerMenu;
      if (menu != player.inventoryMenu) {
         NonNullList<Slot> containerSlots = menu.slots;
         // Slot#index is local to the slot's own container (player inventory
         // slots keep 9-44 even while a chest menu is open), but every click
         // API used by the caller takes the menu slot id. Returning slot.index
         // clicked an unrelated container slot when the item was in the part of
         // the menu that mirrors the player inventory.
         for (int menuSlot = 0; menuSlot < containerSlots.size(); menuSlot++) {
            ItemStack slotStack = menu.getSlot(menuSlot).getItem();
            if (slotStack.is(itemToFind)) return menuSlot;
         }
         // Fall back to the player inventory, translated into the open menu:
         // inventory-menu indices (hotbar 36-44) would click unrelated slots.
         int inventorySlot = InventoryUtils.findInventorySlot(stack -> stack.is(itemToFind), false);
         if (inventorySlot == -1) return -1;
         OptionalInt menuSlot = menu.findSlot(player.getInventory(), inventorySlot);
         return menuSlot.isPresent() ? menuSlot.getAsInt() : -1;
      }
      // Crafting storage only exists in the player inventory menu; searching
      // it while another container is open would return slot ids that belong
      // to that container instead.
      XCarryModule xc = getXCarry();
      boolean includeXCarry = xc != null && xc.isToggled();
      return InventoryUtils.findMenuSlot(itemToFind, includeXCarry);
   }

   public static void bindModuleRegistry(ModuleRegistry modules) {
      xCarryModule = (XCarryModule)modules.getModule(
         XCarryModule.class
      );
      offhandModule = (OffhandModule)modules.getModule(
         OffhandModule.class
      );
   }
}
