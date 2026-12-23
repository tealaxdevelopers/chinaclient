package dev.tealaxdev.china.client.utils.inventory;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.player.ItemSaverModule;

import dev.tealaxdev.china.mixin.MultiPlayerGameModeAccessor;
import java.util.function.Predicate;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.state.BlockState;

public final class InventoryUtils implements ClientAccess {
//#if MC_1_21_11
   private static final ItemSaverModule itemSaver;
//#else
   private static ItemSaverModule itemSaver;
   private static ItemSaverModule getItemSaver() {
      if (itemSaver == null) {
         itemSaver = (ItemSaverModule)ClientContext.getModule(ItemSaverModule.class);
      }
      return itemSaver;
   }
//#endif
   private static final Component enderChestScreenTitle;

   private InventoryUtils() {
   }

   public static void selectHotbarSlot(int slot) {
      if (slot < 0 || slot >= 9) return;
      if (ClientAccess.mc().player == null || ClientAccess.mc().gameMode == null) return;
      ClientAccess.mc().player.getInventory().setSelectedSlot(slot);
      ((MultiPlayerGameModeAccessor)ClientAccess.mc().gameMode).sync();
   }

   public static void swapIntoSelectedSlot(int slot) {
      if (slot >= 0) swapWithHotbarSlot(toMenuSlot(slot), getSelectedSlot());
   }

   public static void swapWithHotbarSlot(int menuSlot, int hotbarSlot) {
      if (menuSlot >= 0 && hotbarSlot >= 0) {
//#if MC_1_21_11
         ClickType clickType = ClickType.SWAP;
//#else
         ContainerInput clickType = ContainerInput.SWAP;
//#endif
         clickSlot(menuSlot, hotbarSlot, clickType);
      }
   }

   public static void swapMenuSlots(int firstSlot, int secondSlot) {
      if (firstSlot < 0 || secondSlot < 0) return;
      // Swapping a slot with itself must stay a no-op: the three-way sequence
      // below would otherwise end with the temp hotbar item left in firstSlot.
      if (firstSlot == secondSlot) return;
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || player.containerMenu != player.inventoryMenu) return;
      if (firstSlot < 36 || firstSlot > 44) {
         // Three-way swap through a temp hotbar slot. The temp must differ
         // from secondSlot: with secondSlot on hotbar 0 the middle click
         // swapped the temp slot with itself and the whole sequence was a
         // no-op that put both items back where they started. The SWAP
         // button is a hotbar index (0-8), not a menu slot: AbstractContainerMenu
         // silently rejects anything else, so 36/37 made this a no-op.
         int tempHotbar = secondSlot == 36 ? 1 : 0;
//#if MC_1_21_11
         clickSlot(firstSlot, tempHotbar, ClickType.SWAP);
         clickSlot(secondSlot, tempHotbar, ClickType.SWAP);
         clickSlot(firstSlot, tempHotbar, ClickType.SWAP);
//#else
         clickSlot(firstSlot, tempHotbar, ContainerInput.SWAP);
         clickSlot(secondSlot, tempHotbar, ContainerInput.SWAP);
         clickSlot(firstSlot, tempHotbar, ContainerInput.SWAP);
//#endif
      } else {
//#if MC_1_21_11
         clickSlot(secondSlot, firstSlot - 36, ClickType.SWAP);
//#else
         clickSlot(secondSlot, firstSlot - 36, ContainerInput.SWAP);
//#endif
      }
   }

   public static void swapSlotsWithPickup(int firstSlot, int secondSlot) {
      if (firstSlot != -1 && secondSlot != -1) {
         LocalPlayer player = ClientAccess.mc().player;
         if (player == null || player.containerMenu != player.inventoryMenu) return;
//#if MC_1_21_11
         clickSlot(firstSlot, 0, ClickType.PICKUP);
         clickSlot(secondSlot, 0, ClickType.PICKUP);
//#else
         clickSlot(firstSlot, 0, ContainerInput.PICKUP);
         clickSlot(secondSlot, 0, ContainerInput.PICKUP);
//#endif
         ItemStack carriedStack = ClientAccess.mc().player.containerMenu.getCarried();
         if (!carriedStack.isEmpty()) {
//#if MC_1_21_11
            clickSlot(firstSlot, 0, ClickType.PICKUP);
//#else
            clickSlot(firstSlot, 0, ContainerInput.PICKUP);
//#endif
         }
      }
   }

//#if MC_1_21_11
   public static void clickSlot(int slot, int button, ClickType clickType) {
//#else
   public static void clickSlot(int slot, int button, ContainerInput clickType) {
//#endif
      if (ClientAccess.mc().player == null || ClientAccess.mc().gameMode == null) return;
      int containerId = ClientAccess.mc().player.containerMenu.containerId;
//#if MC_1_21_11
      ClientAccess.mc().gameMode.handleInventoryMouseClick(
//#else
      ClientAccess.mc().gameMode.handleContainerInput(
//#endif
         containerId, slot, button, clickType, ClientAccess.mc().player
      );
   }

//#if MC_1_21_11
   public static void clickSlot(int containerId, int slot, int button, ClickType clickType) {
//#else
   public static void clickSlot(int containerId, int slot, int button, ContainerInput clickType) {
//#endif
      MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
      LocalPlayer player = ClientAccess.mc().player;
      if (gameMode == null || player == null) return;

//#if MC_1_21_11
      gameMode.handleInventoryMouseClick(containerId, slot, button, clickType, player);
//#else
      gameMode.handleContainerInput(containerId, slot, button, clickType, player);
//#endif
   }

   public static int getSelectedSlot() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return -1;
      }
      return player.getInventory().getSelectedSlot();
   }

   public static int findMenuSlot(Item item, boolean includeCrafting) {
      Predicate<ItemStack> predicate = stack -> true;
      return findMenuSlot(item, predicate, includeCrafting);
   }

   public static int findMenuSlot(Item item) {
      return findMenuSlot(item, false);
   }

   public static int findInventorySlot(Item... items) {
      return findInventorySlot((Predicate<ItemStack>)stack -> {
         Item item = stack.getItem();
         for (Item candidate : items) {
            if (candidate.equals(item)) {
               return true;
            }
         }
         return false;
      }, false);
   }

   public static int findMenuSlot(Item item, Predicate<ItemStack> predicate, boolean includeCrafting) {
      if (ClientAccess.mc().player == null) return -1;
      if (!ClientContext.inventoryStateManager.hasPendingLocalEntityEvent()) {
         ItemStack offhand = ClientAccess.mc().player.getOffhandItem();
         if (offhand.is(item) && predicate.test(offhand)) return -1;
      }
      for (int slot = 35; slot >= 0; slot--) {
         ItemStack stack = ClientAccess.mc().player.getInventory().getItem(slot);
         if (stack.is(item) && predicate.test(stack)) return toMenuSlot(slot);
      }
      if (includeCrafting) {
         InventoryMenu menu = ClientAccess.mc().player.inventoryMenu;
         for (int slot = 0; slot < 4; slot++) {
            ItemStack stack = menu.getCraftSlots().getItems().get(slot);
            if (stack.is(item) && predicate.test(stack)) return slot + 1;
         }
      }
      return -1;
   }

   public static int findInventorySlot(Predicate<ItemStack> predicate, boolean excludeHotbar) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return -1;
      }
      for (int slot = 35; slot >= (excludeHotbar ? 9 : 0); slot--) {
         ItemStack stack = player.getInventory().getItem(slot);
         if (predicate.test(stack)) return slot;
      }
      return -1;
   }

   public static int findHotbarSlotInItemOrder(Item... items) {
      if (ClientAccess.mc().player == null) return -1;
      for (Item item : items) {
         for (int slot = 0; slot < 9; slot++) {
            if (ClientAccess.mc().player.getInventory().getItem(slot).is(item)) return slot;
         }
      }
      return -1;
   }

   public static int findHotbarSlot(Item... items) {
      return findHotbarSlot(stack -> {
         for (Item item : items) if (stack.is(item)) return true;
         return false;
      });
   }

   public static int findHotbarSlot(Item item) {
      return findHotbarSlot(stack -> stack.is(item));
   }

   public static int findHotbarSlot(Predicate<ItemStack> predicate) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return -1;
      }
      if (predicate.test(player.getMainHandItem())) return player.getInventory().getSelectedSlot();
      for (int slot = 0; slot < 9; slot++) {
         if (predicate.test(player.getInventory().getItem(slot))) return slot;
      }
      return -1;
   }

   public static int countItems(Predicate<ItemStack> predicate) {
      int count = 0;
      if (ClientAccess.mc().player == null) return 0;
      Inventory inventory = ClientAccess.mc().player.getInventory();
      for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
         ItemStack stack = inventory.getItem(slot);
         if (predicate.test(stack)) count += stack.getCount();
      }
      for (ItemStack stack : ClientAccess.mc().player.inventoryMenu.getCraftSlots().getItems()) {
         if (predicate.test(stack)) count += stack.getCount();
      }
      return count;
   }

   public static InteractionHand getHandForItem(Item item) {
      if (ClientAccess.mc().player == null) return null;
      if (ClientAccess.mc().player.getOffhandItem().getItem() == item) {
         return InteractionHand.OFF_HAND;
      }

      return ClientAccess.mc().player.getMainHandItem().getItem() == item ? InteractionHand.MAIN_HAND : null;
   }

   public static float getLowestArmorDurabilityPercent(Player player) {
      float lowest = 100.0F;
      for (ItemStack stack : EquipmentUtils.getArmorStacks(player)) {
         lowest = Math.min(lowest, getDurabilityPercent(stack));
      }
      return lowest;
   }

   public static float getDurabilityPercent(ItemStack stack) {
      int maxDamage = stack.getMaxDamage();
      // A "damageable" stack with a zero max damage (malformed data component)
      // would divide by zero here and report NaN/negative durability; the
      // DamageUtils variant already guards this.
      if (!stack.isDamageableItem() || maxDamage <= 0) return 100.0F;
      float remaining = ((float)maxDamage - (float)stack.getDamageValue()) / (float)maxDamage;
      return 100 - (int)((1.0F - remaining) * 100.0F);
   }

   public static int toMenuSlot(int slot) {
      return slot >= 0 && slot < 9 ? slot + 36 : slot;
   }

   public static boolean isInventoryFull() {
      if (ClientAccess.mc().player == null) return false;
      for (int slot = 0; slot < 36; slot++) {
         if (ClientAccess.mc().player.getInventory().getItem(slot).isEmpty()) return false;
      }
      return true;
   }

   public static boolean isHotbarFull() {
      if (ClientAccess.mc().player == null) return false;
      for (int slot = 0; slot < 9; slot++) {
         if (ClientAccess.mc().player.getInventory().getItem(slot).isEmpty()) return false;
      }
      return true;
   }

   public static void selectHotbarSlotForPlacement(int slot) {
      selectHotbarSlot(slot);
   }

   public static boolean canEquip(EquipmentSlot slot, ItemStack stack) {
      if (slot == null) {
         return false;
      }
      DataComponentType<?> equippableType = DataComponents.EQUIPPABLE;
      if (stack.get(equippableType) instanceof Equippable equippable) {
         return equippable.slot() == slot;
      } else {
         return stack.getItem() == Items.ELYTRA && slot == EquipmentSlot.CHEST;
      }
   }

   public static int findBestToolSlot(BlockPos position, boolean includeInventory) {
      var level = ClientAccess.mc().level;
      var player = ClientAccess.mc().player;
      if (level == null || player == null || position == null) return -1;
      BlockState state = level.getBlockState(position);
      int selected = getSelectedSlot();
      int bestSlot = -1;
      double bestSpeed = -1.0;
      for (int slot = 0; slot < (includeInventory ? 36 : 9); slot++) {
         ItemStack stack = ClientAccess.mc().player.getInventory().getItem(slot);
         // Empty stacks report a destroy speed of 1.0 (Items.AIR has no TOOL
         // component), which beats the initial -1 and lets an empty slot win
         // when nothing better is available; callers then select or swap in
         // an empty slot instead of keeping the held item.
         if (stack.isEmpty()) continue;
//#if MC_1_21_11
         if (itemSaver != null && itemSaver.isToggled() && !ItemSaverModule.isSafeToUse(stack)) continue;
//#else
         ItemSaverModule saver = getItemSaver();
         if (saver != null && saver.isToggled() && !ItemSaverModule.isSafeToUse(stack)) continue;
//#endif
         if (ClientAccess.mc().player.isCreative() && stack.is(ItemTags.SWORDS)) continue;
         double speed = stack.getDestroySpeed(state);
         if (speed > bestSpeed || speed == bestSpeed && slot == selected) {
            bestSpeed = speed;
            bestSlot = slot;
         }
      }
      return bestSlot;
   }

   public static ItemStack getCarriedStack() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || player.containerMenu == null) {
         return ItemStack.EMPTY;
      }
      return player.containerMenu.getCarried();
   }

   public static InventoryUtils.SwapSlot findSwapSlot(
      Item item, boolean includeInventory
   ) {
      Predicate<ItemStack> predicate = stack -> stack.is(item);
      return findSwapSlot(predicate, includeInventory);
   }

   public static InventoryUtils.SwapSlot findSwapSlot(Predicate<ItemStack> predicate, boolean includeInventory) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         // A packet may arrive before the local player is attached. Report
         // "not found" so placement callers simply skip instead of throwing.
         return new SwapSlot(-1, true, InteractionHand.MAIN_HAND);
      }
      if (predicate.test(player.getOffhandItem())) {
         return new SwapSlot(-2, false, InteractionHand.OFF_HAND);
      }
      int foundSlot = findHotbarSlot(predicate);
      if (foundSlot == -1 && includeInventory) {
         return new SwapSlot(findInventorySlot(predicate, true), false, InteractionHand.MAIN_HAND);
      }
      return new SwapSlot(foundSlot, true, InteractionHand.MAIN_HAND);
   }

   public static void swapTo(InventoryUtils.SwapSlot slot) {
      if (!slot.isFound() || slot.isInHand()) return;
      if (slot.hotbar()) selectHotbarSlot(slot.slot());
      else swapIntoSelectedSlot(slot.slot());
   }

   public static void swapBack(int previousSlot, InventoryUtils.SwapSlot slot) {
      if (!slot.isFound() || slot.hand() == InteractionHand.OFF_HAND) return;
      if (slot.hotbar()) selectHotbarSlot(previousSlot);
      else swapIntoSelectedSlot(slot.slot());
   }

   public static void runWithSwap(int previousSlot, InventoryUtils.SwapSlot slot, Runnable action) {
      if (!slot.isFound()) return;
      swapTo(slot);
      try {
         action.run();
      } finally {
         swapBack(previousSlot, slot);
      }
   }

   public static boolean isEnderChestScreen(Screen screen) {
      return screen != null && screen.getTitle().equals(enderChestScreenTitle);
   }

   static {
//#if MC_1_21_11
      itemSaver = (ItemSaverModule)ClientContext.getModule(ItemSaverModule.class);
//#else
//#endif
      enderChestScreenTitle = Component.translatable("container.enderchest");
   }

   public record SwapSlot(
      int slot,
      boolean hotbar,
      InteractionHand hand
   ) {
      public boolean isFound() {
         return this.slot != -1;
      }

      public ItemStack getStack() {
         LocalPlayer player = ClientAccess.mc().player;
         if (player == null || !this.isFound()) {
            return ItemStack.EMPTY;
         }
         if (this.hand == InteractionHand.OFF_HAND) {
            return player.getOffhandItem();
         } else {
            Inventory inventory = player.getInventory();
            int inventorySlot = this.slot;
            return inventory.getItem(inventorySlot);
         }
      }

      public boolean isInHand() {
         return this.hand == InteractionHand.OFF_HAND
            || (this.slot == InventoryUtils.getSelectedSlot() && this.hotbar);
      }
   }
}

