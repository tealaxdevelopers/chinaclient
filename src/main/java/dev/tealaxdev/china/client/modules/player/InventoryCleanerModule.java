package dev.tealaxdev.china.client.modules.player;

import java.util.Set;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.gui.screens.ShulkerPreviewScreen;
import dev.tealaxdev.china.client.managers.InventoryStateManager;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.RegistrySetSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.ListFilterMode;

import java.util.Iterator;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class InventoryCleanerModule extends Module {
   private final Setting<Set<Item>> itemsSetting;
   private final Setting<ListFilterMode> selectionSetting;
   private final Setting<Integer> delaySetting;
   private final Setting<Integer> frequencySetting;
   private final Setting<Boolean> offhandSetting;
   private final Setting<Boolean> containersSetting;
   private final Setting<Boolean> onlyUISetting;
   private final Setting<Boolean> ignoreHotbarSetting;
   private final ElapsedTimer cleaningTimer;

   @EventHandler(priority = 100)
   private void discardSelectedStacks(LocalPlayerTickEvent event) {
      int discardAttempts = 0;
      ElapsedTimer capturedTimer = this.cleaningTimer;
      long delayMillis = (this.delaySetting.getValue()).intValue();
      if (!capturedTimer.hasElapsed(delayMillis)) {
         return;
      }
      Boolean cleanContainers = this.containersSetting.getValue();
      if (!cleanContainers
         && ClientAccess.mc().player.inventoryMenu
            != ClientAccess.mc().player.containerMenu) {
         return;
      }
      Screen screen = ClientAccess.mc().screen;
      boolean supportedScreen = screen instanceof InventoryScreen || screen instanceof ContainerScreen
         || (screen instanceof ShulkerBoxScreen && !(screen instanceof ShulkerPreviewScreen));
      if ((this.onlyUISetting.getValue()) && !supportedScreen) {
         return;
      }
      boolean playerInventoryMenu = ClientAccess.mc().player.containerMenu instanceof InventoryMenu;
      AbstractContainerMenu menu = ClientAccess.mc().player.containerMenu;
      int menuSlotCount = menu.slots.size();
      int offhandMenuSlot = -1;
      // The offhand lives at container slot 40 of the player inventory
      // (InventoryMenu slot 45). Matching 45 against the *container* slot
      // never found it, which also shifted the hotbar range by one.
      for (int candidateIndex = Math.max(0, menuSlotCount - 10); candidateIndex < menuSlotCount; candidateIndex++) {
         Slot candidateSlot = menu.getSlot(candidateIndex);
         if (candidateSlot.container == ClientAccess.mc().player.getInventory()
            && candidateSlot.getContainerSlot() == 40) {
            offhandMenuSlot = candidateIndex;
            break;
         }
      }
      int slotCountForHotbar = (offhandMenuSlot >= 0 ? offhandMenuSlot : menuSlotCount) - 9;

      Iterator<Slot> slots = ClientAccess.mc().player.containerMenu.slots.iterator();

      while (slots.hasNext()) {
         Slot slot = slots.next();

         ItemStack stack = slot.getItem();
         InventoryStateManager capturedClickManager = ClientContext.inventoryStateManager;

         byte clickGateKind = 1;

         if (InventoryStateManager.wouldReachClickLimit(capturedClickManager, clickGateKind)) {
            break;
         }

         if (stack.isEmpty()) {
            continue;
         }
         // A container screen is open: never throw items out of the storage
         // the player is looking into, only out of their own inventory.
         if (!playerInventoryMenu && slot.container != ClientAccess.mc().player.getInventory()) {
            continue;
         }
         ListFilterMode selectedPolicy = this.selectionSetting.getValue();

         Item selectedItem = stack.getItem();
         Setting<Set<Item>> itemsOption = this.itemsSetting;

         if (!ListFilterMode.matches(selectedPolicy, selectedItem, itemsOption)) {
            continue;
         }

         if (slot.index >= slotCountForHotbar && slot.index < slotCountForHotbar + 9) {
            if (slot.index != offhandMenuSlot && this.ignoreHotbarSetting.getValue()) {
               continue;
            }
         }

         if (offhandMenuSlot != -1 && slot.index == offhandMenuSlot) {
            if (!this.offhandSetting.getValue()) {
               continue;
            }
         }

         if (playerInventoryMenu) {
            if (slot.index >= (5)) {
               if (slot.index <= (8)) {
                  continue;
               }
            }

            if (slot.index == 0) {
               continue;
            }
         }

//#if MC_1_21_11
         ClickType clickType = ClickType.THROW;
//#else
         ContainerInput clickType = ContainerInput.THROW;
//#endif
         byte throwButton = 1;
         int throwSlot = slot.index;
         InventoryUtils.clickSlot(throwSlot, throwButton, clickType);
         capturedTimer = this.cleaningTimer;

         capturedTimer.reset();
         discardAttempts++;
         Integer frequency = this.frequencySetting.getValue();
         if (discardAttempts >= frequency) {
            break;
         }
      }
   }

   public InventoryCleanerModule() {
      super("InventoryCleaner", "Gets rid of the selected items in your inventory.", ModuleCategory.PLAYER, new String[0]);
      DefaultedRegistry itemRegistry = BuiltInRegistries.ITEM;
      Item[] defaultItems = new Item[0];
      this.itemsSetting = this.add(new RegistrySetSetting<>("Items", itemRegistry, (Object[]) defaultItems));
      this.selectionSetting = this.add(new EnumSetting<>("Selection", ListFilterMode.WHITELIST));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 100, 0, 1000).withUnit("ms"));
      this.frequencySetting = this.add(new NumberSetting<>("Frequency", 1, 1, 4));
      this.offhandSetting = this.add(new BooleanSetting("Offhand", false));
      this.containersSetting = this.add(new BooleanSetting("Containers", false));
      this.onlyUISetting = this.add(new BooleanSetting("OnlyUI", false));
      this.ignoreHotbarSetting = this.add(new BooleanSetting("IgnoreHotbar", true));
      this.cleaningTimer = new ElapsedTimer();
   }
}

