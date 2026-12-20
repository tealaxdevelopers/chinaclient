package dev.tealaxdev.china.client.modules.player;

import java.util.Set;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.utils.movement.MovementPhysics;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.combat.AutoCrystalModule;
import dev.tealaxdev.china.client.modules.exploit.MultiTaskModule;
import dev.tealaxdev.china.client.modules.exploit.XCarryModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.RegistrySetSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.ListFilterMode;

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ReplenishModule extends Module {
   private static MultiTaskModule multiTaskModule;
   private static XCarryModule xCarryModule;
   private static AutoCrystalModule autoCrystalModule;
   private final Setting<Set<Item>> itemsSetting;
   private final Setting<ListFilterMode> selectionSetting;
   private final Setting<Integer> delaySetting;
   private final Setting<Integer> thresholdSetting;
   private final Setting<Boolean> sortSetting;
   private final Setting<Boolean> unstackableSetting;
   private final Setting<Boolean> renamedSetting;
   final Setting<Boolean> limitSetting;
   private final Setting<Boolean> motionSetting;
   private final Setting<Boolean> fallingSetting;
   private final List<RememberedStack> rememberedHotbar;
   private final ElapsedTimer replenishTimer;

   private static MultiTaskModule getMultiTaskModule() {
      if (multiTaskModule == null) {
         multiTaskModule = ClientContext.getModule(MultiTaskModule.class);
      }
      return multiTaskModule;
   }

   private static XCarryModule getXCarryModule() {
      if (xCarryModule == null) {
         xCarryModule = ClientContext.getModule(XCarryModule.class);
      }
      return xCarryModule;
   }

   private static AutoCrystalModule getAutoCrystalModule() {
      if (autoCrystalModule == null) {
         autoCrystalModule = ClientContext.getModule(AutoCrystalModule.class);
      }
      return autoCrystalModule;
   }

   private boolean replenishStack(int hotbarSlot) {
      LocalPlayer player = ClientAccess.mc().player;
      // Menu slot indices below (hotbar 36-44, crafting 1-4) are only valid
      // for the player inventory menu; another open menu numbers its slots
      // differently and a click would hit the wrong item.
      if (player == null || player.containerMenu != player.inventoryMenu) return false;
      Inventory inventory = player.getInventory();
      ItemStack target = inventory.getItem(hotbarSlot);
      if (!ListFilterMode.matches(this.selectionSetting.getValue(), target.getItem(),
            this.itemsSetting.getValue()) || target.isEmpty() || !target.isStackable()) return false;
      float threshold = (this.thresholdSetting.getValue()).floatValue() / 64.0F;
      if ((float)target.getCount() / target.getMaxStackSize() >= threshold) return false;
      int sourceSlot = -1;
      ItemStack source = ItemStack.EMPTY;
      for (int slot = 9; slot < 36; slot++) {
         ItemStack candidate = inventory.getItem(slot);
         if (!candidate.isEmpty() && ItemStack.isSameItemSameComponents(candidate, target) && candidate.getCount() > source.getCount()) {
            sourceSlot = slot;
            source = candidate;
         }
      }
      XCarryModule xc = getXCarryModule();
      if (xc != null && xc.isToggled() && !(ClientAccess.mc().screen instanceof InventoryScreen)) {
         CraftingContainer crafting = player.inventoryMenu.getCraftSlots();
         for (int slot = 0; slot < 4; slot++) {
            ItemStack candidate = crafting.getItem(slot);
            if (!candidate.isEmpty() && ItemStack.isSameItemSameComponents(candidate, target) && candidate.getCount() > source.getCount()) {
               sourceSlot = InventoryMenu.CRAFT_SLOT_START + slot;
               source = candidate;
            }
         }
      }
      if (sourceSlot == -1) return false;
      int count = source.getCount();
      boolean useSwap = count > source.getMaxStackSize() * threshold * 1.5D || count == source.getMaxStackSize();
      ClientContext.inventoryStateManager.setClickBatching(true);
      try {
         if (this.sortSetting.getValue() && count != 1 && target.getMaxStackSize() - target.getCount() > count) {
//#if MC_1_21_11
            InventoryUtils.clickSlot(sourceSlot, 0, ClickType.PICKUP);
            InventoryUtils.clickSlot(sourceSlot, 1, ClickType.PICKUP);
            InventoryUtils.clickSlot(InventoryUtils.toMenuSlot(hotbarSlot), 0, ClickType.PICKUP);
//#else
            InventoryUtils.clickSlot(sourceSlot, 0, ContainerInput.PICKUP);
            InventoryUtils.clickSlot(sourceSlot, 1, ContainerInput.PICKUP);
            InventoryUtils.clickSlot(InventoryUtils.toMenuSlot(hotbarSlot), 0, ContainerInput.PICKUP);
//#endif
         } else if (InventoryUtils.isHotbarFull()) {
//#if MC_1_21_11
            InventoryUtils.clickSlot(sourceSlot, 0, ClickType.QUICK_MOVE);
//#else
            InventoryUtils.clickSlot(sourceSlot, 0, ContainerInput.QUICK_MOVE);
//#endif
         } else if (useSwap) {
//#if MC_1_21_11
            InventoryUtils.clickSlot(sourceSlot, hotbarSlot, ClickType.SWAP);
//#else
            InventoryUtils.clickSlot(sourceSlot, hotbarSlot, ContainerInput.SWAP);
//#endif
         } else {
            InventoryUtils.swapSlotsWithPickup(sourceSlot, InventoryUtils.toMenuSlot(hotbarSlot));
         }
      } finally {
         ClientContext.inventoryStateManager.setClickBatching(false);
      }
      return true;
   }

   /**
    * Whether an empty hotbar slot should be refilled from the remembered
    * stack. Max-stack-1 items are always eligible; a renamed stackable item
    * only when its last count was below Threshold, the same rule
    * replenishStack applies, instead of refilling it regardless of Threshold.
    */
   private boolean shouldRestore(RememberedStack remembered) {
      if (remembered.item() == Items.AIR) {
         return false;
      }
      if (remembered.item().getDefaultMaxStackSize() == 1) {
         return true;
      }
      if (!this.renamedSetting.getValue() || !remembered.customNamePresent()) {
         return false;
      }
      float threshold = (this.thresholdSetting.getValue()).floatValue() / 64.0F;
      return (float)remembered.count() / remembered.item().getDefaultMaxStackSize() < threshold;
   }

   private boolean areOtherScannedSlotsOccupied(int excludedSlot) {
      Inventory inventory = ClientAccess.mc().player.getInventory();
      for (int slot = 0; slot < 9; slot++) {
         if (slot != excludedSlot && inventory.getItem(slot).isEmpty()) return false;
      }
      return true;
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      if (this.isWorldUnavailable() || !this.replenishTimer.hasElapsed((this.delaySetting.getValue()).longValue())) return;
      LocalPlayer player = ClientAccess.mc().player;
      if (!player.containerMenu.getCarried().isEmpty()) return;
      if (MovementPhysics.isLocalPlayerMoving() && this.motionSetting.getValue()) return;
      // Falling means downward motion; y > 0 is rising (jump / elytra boost).
      if (player.getDeltaMovement().y() < 0.0D && this.fallingSetting.getValue()) return;
      MultiTaskModule mt = getMultiTaskModule();
      if (mt != null && mt.isItemUseRestricted()) return;
      boolean containerOpen = ClientAccess.mc().screen instanceof AbstractContainerScreen;
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = player.getInventory().getItem(slot);
         RememberedStack remembered = this.rememberedHotbar.get(slot);
         if (this.unstackableSetting.getValue() && stack.isEmpty() && this.shouldRestore(remembered)) {
            if (!containerOpen && this.restoreMissingItem(remembered.item(), slot)) {
               this.replenishTimer.reset();
               return;
            }
            // Keep the entry: the restore can succeed later, and Threshold
            // still has to be checked against the last non-empty count.
            continue;
         }
         this.rememberedHotbar.set(slot, RememberedStack.from(stack));
      }
      if (containerOpen && !(ClientAccess.mc().screen instanceof InventoryScreen)) return;
      for (int slot = 0; slot < 9; slot++) {
         if (this.replenishStack(slot)) {
            this.replenishTimer.reset();
            return;
         }
      }
   }

   private boolean restoreMissingItem(Item item, int hotbarSlot) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || player.containerMenu != player.inventoryMenu) return false;
      ListFilterMode selectionMode = this.selectionSetting.getValue();
      Collection selectedItemValues = this.itemsSetting.getValue();
      if (!ListFilterMode.matches(selectionMode, item, selectedItemValues)) {
         return false;
      }

      AutoCrystalModule ac = getAutoCrystalModule();
      boolean forceSuicide = ac != null && ac.isToggled() && ac.forceSuicideSetting.getValue();
      Predicate<ItemStack> restorePredicate = candidateStack -> {
         LocalPlayer offhandPlayer = ClientAccess.mc().player;
         return candidateStack != offhandPlayer.getOffhandItem()
            && (!forceSuicide || candidateStack.getItem() != Items.TOTEM_OF_UNDYING);
      };
      int sourceSlot = InventoryUtils.findMenuSlot(item, restorePredicate, true);
      if (sourceSlot == -1 && item == Items.TOTEM_OF_UNDYING && !forceSuicide) {
         Predicate<ItemStack> fallbackPredicate = candidateStack -> {
            Item fallbackItem = candidateStack.getItem();
            if (fallbackItem == Items.ENCHANTED_GOLDEN_APPLE || fallbackItem == Items.GOLDEN_APPLE) {
               LocalPlayer offhandPlayer = ClientAccess.mc().player;
               return candidateStack != offhandPlayer.getOffhandItem();
            }

            return false;
         };
//#if MC_1_21_11
         sourceSlot = InventoryUtils.findInventorySlot(fallbackPredicate, true);
//#else
         int fallbackInventorySlot = InventoryUtils.findInventorySlot(fallbackPredicate, true);
         sourceSlot = fallbackInventorySlot == -1 ? -1 : InventoryUtils.toMenuSlot(fallbackInventorySlot);
//#endif
      }

//#if MC_1_21_11
      if (sourceSlot < 36 && sourceSlot != -1) {
//#else
      if (sourceSlot >= 0) {
//#endif
         if (this.areOtherScannedSlotsOccupied(hotbarSlot)) {
            MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
            int containerId = ClientAccess.mc().player.containerMenu.containerId;
            int clickSourceSlot = sourceSlot;
            byte mouseButton = 0;
//#if MC_1_21_11
            ClickType quickMove = ClickType.QUICK_MOVE;
//#else
            ContainerInput quickMove = ContainerInput.QUICK_MOVE;
//#endif
            LocalPlayer clickPlayer = ClientAccess.mc().player;
//#if MC_1_21_11
            gameMode.handleInventoryMouseClick(containerId, clickSourceSlot, mouseButton, quickMove, clickPlayer);
//#else
            gameMode.handleContainerInput(containerId, clickSourceSlot, mouseButton, quickMove, clickPlayer);
//#endif
         } else {
            int conversionHotbarSlot = hotbarSlot;
            int targetSlot = InventoryUtils.toMenuSlot(conversionHotbarSlot);
            InventoryUtils.swapSlotsWithPickup(sourceSlot, targetSlot);
         }

         return true;
      } else {
         return false;
      }
   }

   public static void bindModules(ModuleRegistry registry) {
      multiTaskModule = (MultiTaskModule)registry.getModule(
         MultiTaskModule.class
      );
      xCarryModule = (XCarryModule)registry.getModule(
         XCarryModule.class
      );
      autoCrystalModule = (AutoCrystalModule)registry.getModule(
         AutoCrystalModule.class
      );
   }

   public ReplenishModule() {
      super("Replenish", "Replenishes your hotbar.", ModuleCategory.PLAYER, new String[0]);
      this.itemsSetting = this.add(new RegistrySetSetting<>("Items", BuiltInRegistries.ITEM,
         new Item[]{Items.TOTEM_OF_UNDYING, Items.END_CRYSTAL, Items.EXPERIENCE_BOTTLE, Items.ENCHANTED_GOLDEN_APPLE}));
      this.selectionSetting = this.add(new EnumSetting<>("Selection", ListFilterMode.ANY));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 50, 0, 500).withUnit("ms"));
      this.thresholdSetting = this.add(new NumberSetting<>("Threshold", 32, 16, 63));
      this.sortSetting = this.add(new BooleanSetting("Sort", false));
      this.unstackableSetting = this.add(new BooleanSetting("Unstackable", false).markVisibilityDependency());
      this.renamedSetting = this.add(new BooleanSetting("Renamed", true).dependsOn(this.unstackableSetting));
      this.limitSetting = this.add(new BooleanSetting("Limit", true).markAsGroup());
      Predicate<Object> motionVisibility = ignored -> this.limitSetting.isExpanded();
      this.motionSetting = this.add(new BooleanSetting("Motion", false, motionVisibility));
      Predicate<Object> fallingVisibility = ignored -> this.limitSetting.isExpanded();
      this.fallingSetting = this.add(new BooleanSetting("Falling", false, fallingVisibility));

      ReplenishModule.RememberedStack emptyEntry = ReplenishModule.RememberedStack.EMPTY;
      this.rememberedHotbar = NonNullList.withSize(9, emptyEntry);
      this.replenishTimer = new ElapsedTimer();

      this.setDrawn(false);
   }

   private record RememberedStack(
      Item item,
      boolean customNamePresent,
      int count
   ) {
      public static final ReplenishModule.RememberedStack EMPTY = new ReplenishModule.RememberedStack(Items.AIR, false, 0);

      public static ReplenishModule.RememberedStack from(
         ItemStack stack
      ) {
         return new RememberedStack(stack.getItem(), stack.has(DataComponents.CUSTOM_NAME), stack.getCount());
      }

   }
}

