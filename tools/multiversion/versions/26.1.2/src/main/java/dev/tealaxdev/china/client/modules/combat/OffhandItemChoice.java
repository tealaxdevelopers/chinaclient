package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.exploit.XCarryModule;
import dev.tealaxdev.china.client.settings.NamedEntry;

import java.util.Set;
import net.minecraft.core.NonNullList;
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
      if (itemToFind == null || ClientAccess.cnclientMinecraft.player == null) return -1;

      if (ClientAccess.cnclientMinecraft.player.getOffhandItem().is(itemToFind)) return -1;
      if (ClientAccess.cnclientMinecraft.player.containerMenu != ClientAccess.cnclientMinecraft.player.inventoryMenu) {
         NonNullList<Slot> containerSlots = ClientAccess.cnclientMinecraft.player.containerMenu.slots;
         for (Slot slot : containerSlots) {
            ItemStack slotStack = slot.getItem();
            if (slotStack.is(itemToFind)) return slot.index;
         }
      }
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
