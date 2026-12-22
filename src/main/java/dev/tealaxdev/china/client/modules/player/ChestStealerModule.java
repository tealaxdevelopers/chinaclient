package dev.tealaxdev.china.client.modules.player;

import java.util.Set;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.AbstractContainerMenuMoveItemStackToEvent;
import dev.tealaxdev.china.client.events.AbstractContainerScreenEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.RotationRequestEvent;
import dev.tealaxdev.china.client.events.ScreenChangeEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeHandleInventoryMouseClickEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeUseItemOnEvent;
import dev.tealaxdev.china.client.gui.screens.ShulkerPreviewScreen;
import dev.tealaxdev.china.client.managers.KitRegistry;
import dev.tealaxdev.china.client.utils.collections.IntPair;
import dev.tealaxdev.china.client.managers.TaskScheduler;
import dev.tealaxdev.china.client.managers.InventoryStateManager;
import dev.tealaxdev.china.client.utils.inventory.ItemUtils;
import dev.tealaxdev.china.client.utils.combat.DamageUtils;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.settings.SettingLabelCondition;
import dev.tealaxdev.china.client.utils.inventory.Kit;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.misc.ChestSearchBarModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.RegistrySetSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetSetting;
import dev.tealaxdev.china.client.settings.options.ChestStealerLookForChoice;
import dev.tealaxdev.china.client.settings.options.ChestStealerModeChoice;
import dev.tealaxdev.china.client.settings.options.ListFilterMode;

import dev.tealaxdev.china.mixin.AbstractContainerScreenAccessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.Minecraft;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class ChestStealerModule extends Module {
   private static ChestSearchBarModule chestSearchBar;
   private final Setting<Set<Item>> itemsSetting;
   private final Setting<Set<String>> namesSetting;
   private final Setting<ChestStealerModeChoice> modeSetting;
   final Setting<ListFilterMode> selectSetting;
   private final Setting<ChestStealerLookForChoice> lookForSetting;
   public final Setting<Boolean> onlyButtonsSetting;
   private final Setting<Boolean> animateSetting;
   private final Setting<Integer> delaySetting;
   private final Setting<Integer> timeoutSetting;
   private final Setting<Integer> frequencySetting;
   public final Setting<Boolean> fullSetting;
   public final Setting<Boolean> closeSetting;
   public final Setting<Boolean> returnSetting;
   private final ShulkerPlacementController placementController;
   private final ShulkerCleanupController cleanupController;
   private final ShulkerReturnController returnController;
   private final ShulkerRefillController refillController;
   public final ShulkerOpenController openController;
   private final List<InventoryTransferAnimation> transferAnimations;
   private final Map<Integer, Long> slotCooldowns;
   private final ElapsedTimer transferDelayTimer;
   private final ElapsedTimer screenOpenTimer;
   private final ElapsedTimer idleCloseTimer;
   private BlockPos lastInteractedBlock;
   private ChestStealerModeChoice requestedMode;
   private boolean trackingQuickMove;
   private boolean hasTransferred;
   private boolean transferredThisTick;
   private Slot quickMoveDestination;

   private static ChestSearchBarModule getChestSearchBar() {
      if (chestSearchBar == null) {
         chestSearchBar = ClientContext.getModule(ChestSearchBarModule.class);
      }
      return chestSearchBar;
   }

   @Override
   public void onDisable() {
      this.requestedMode = null;
      this.trackingQuickMove = false;
      this.hasTransferred = false;
      this.transferredThisTick = false;
      this.quickMoveDestination = null;
      this.lastInteractedBlock = null;
      this.slotCooldowns.clear();
      this.idleCloseTimer.reset();
      this.refillController.reset();
      this.openController.reset();
      this.returnController.reset();
      this.cleanupController.reset();
   }

   public ChestStealerModeChoice getRequestedMode() {
      return this.requestedMode;
   }

   public boolean shouldCloseAutomatically() {
      return this.closeSetting.getValue() || this.fullSetting.getValue();
   }

   public boolean shouldReturnAutomatically() {
      return this.returnSetting.getValue() || this.fullSetting.getValue();
   }

   public boolean hasScreenOpenTimedOut() {
      ElapsedTimer timer = this.screenOpenTimer;
      Integer timeout = this.timeoutSetting.getValue();
      return timer.hasElapsed(timeout.intValue());
   }

   public static BlockPos getLastInteractedBlock(ChestStealerModule module) {
      return module.lastInteractedBlock;
   }

   private void markSlotCoolingDown(int slotIndex) {
      Map<Integer, Long> cooldowns = this.slotCooldowns;
      Integer boxedSlotIndex = slotIndex;

      long expiresAtMillis = System.currentTimeMillis() + 1000L;
      cooldowns.put(boxedSlotIndex, expiresAtMillis);
   }

   private void quickMoveAndRecordCounts(int slotIndex, List<SlotCapacity> capacities, int stackCount) {
//#if MC_1_21_11
      ClickType quickMoveType = ClickType.QUICK_MOVE;
//#else
      ContainerInput quickMoveType = ContainerInput.QUICK_MOVE;
//#endif
      byte button = 0;
      InventoryUtils.clickSlot(slotIndex, button, quickMoveType);
      int remainingCount = stackCount;
      for (SlotCapacity capacityEntry : capacities) {
         if (remainingCount <= 0) {
            break;
         }

         int freeSpace = capacityEntry.getCapacity() - capacityEntry.getCount();
         if (freeSpace > 0) {
            int movedCount = Math.min(freeSpace, remainingCount);

            int updatedCount = capacityEntry.getCount() + movedCount;

            capacityEntry.setCount(updatedCount);
            remainingCount -= movedCount;
         }
      }
   }

   private boolean moveRekitStack(ItemStack stack, int sourceSlotIndex, int containerSlotCount) {
      AbstractContainerMenu menu = ClientAccess.mc().player.containerMenu;
      InventoryStateManager inventoryCoordinator = ClientContext.inventoryStateManager;

      if (InventoryStateManager.wouldReachClickLimit(inventoryCoordinator, 3)) {
         return false;
      }

      if (this.isSlotCoolingDown(sourceSlotIndex)) {
         return false;
      }

      KitRegistry kitRegistry = ClientContext.kitRegistry;

      Kit profile = KitRegistry.getCurrentKit(kitRegistry);
      if (profile == null) {
         return false;
      }

      Slot sourceSlot = menu.getSlot(sourceSlotIndex);
      Iterator profileEntries = profile.getItemsBySlot().entrySet().iterator();

      while (profileEntries.hasNext()) {
         Entry profileEntry = (Entry)profileEntries.next();
         if (((Kit.ItemDescriptor)profileEntry.getValue()).matches(stack)) {
            boolean hotbarSwap = (((Integer)profileEntry.getKey()))
               < (9);
            int destinationOffset;
            if (hotbarSwap) {
               Integer hotbarKey = (Integer)profileEntry.getKey();
               destinationOffset = hotbarKey + (27);
            } else {
               destinationOffset = (((Integer)profileEntry.getKey())) - (9);
            }

            int destinationSlotIndex = containerSlotCount + destinationOffset;

            if (!this.isSlotCoolingDown(destinationSlotIndex)) {
               ItemStack destinationStack = menu.getSlot(destinationSlotIndex).getItem();
               Kit.ItemDescriptor destinationDescriptor = (Kit.ItemDescriptor)profileEntry.getValue();
               if (!destinationDescriptor.matches(destinationStack)) {
                  Item destinationItem = destinationStack.getItem();

                  if (!ItemUtils.isShulkerBox(destinationItem)
                     || !(menu instanceof ShulkerBoxMenu)) {
                     Slot destinationSlot = menu.getSlot(destinationSlotIndex);
                     ItemStack transferredStack = sourceSlot.getItem();
                     this.recordTransferAnimation(sourceSlot, destinationSlot, transferredStack);
                     if (hotbarSwap) {
                        Integer hotbarKey = (Integer)profileEntry.getKey();
                        int hotbarButton = hotbarKey;
//#if MC_1_21_11
                        ClickType swapType = ClickType.SWAP;
//#else
                        ContainerInput swapType = ContainerInput.SWAP;
//#endif
                        InventoryUtils.clickSlot(sourceSlotIndex, hotbarButton, swapType);
                     } else {
                        // InventoryUtils.swapSlotsWithPickup() bails out while the
                        // chest menu is open; drive the pickup swap on the open menu.
//#if MC_1_21_11
                        ClickType pickupType = ClickType.PICKUP;
//#else
                        ContainerInput pickupType = ContainerInput.PICKUP;
//#endif
                        InventoryUtils.clickSlot(menu.containerId, sourceSlotIndex, 0, pickupType);
                        InventoryUtils.clickSlot(menu.containerId, destinationSlotIndex, 0, pickupType);
                        if (!menu.getCarried().isEmpty()) {
                           InventoryUtils.clickSlot(menu.containerId, sourceSlotIndex, 0, pickupType);
                        }
                     }

                     this.markSlotCoolingDown(sourceSlotIndex);

                     this.markSlotCoolingDown(destinationSlotIndex);
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private boolean refillStack(int sourceSlotIndex, List<SlotCapacity> capacities, boolean allowPartial) {
      List<SlotCapacity> availableCapacities = capacities.stream().filter(capacityEntry -> capacityEntry.getCount() < capacityEntry.getCapacity()).toList();
      if (availableCapacities.isEmpty()) {
         return false;
      }
      ItemStack stack = ClientAccess.mc().player.containerMenu.getSlot(sourceSlotIndex).getItem();
      if (!stack.isStackable() || stack.isEmpty()) {
         return false;
      }
      int stackCount = stack.getCount();

      boolean canQuickMove = InventoryUtils.isInventoryFull()
         || allowPartial
         || this.hasEnoughCapacity(availableCapacities, stackCount);
      InventoryStateManager inventoryCoordinator = ClientContext.inventoryStateManager;
      // A pickup distribution clicks once per destination slot plus the
      // initial pickup and the possible return, so check the real budget.
      int clickCount = canQuickMove ? 1 : availableCapacities.size() + 2;

      if (InventoryStateManager.wouldReachClickLimit(inventoryCoordinator, clickCount)) {
         return false;
      }

      if (canQuickMove) {
         this.quickMoveAndRecordCounts(sourceSlotIndex, availableCapacities, stackCount);
      } else {
         this.distributeStackWithPickup(sourceSlotIndex, availableCapacities);
      }
      return true;
   }

   @EventHandler(priority = 200)
   private void onPlayerTick(LocalPlayerPreTickEvent event) {
      this.openController.openPendingShulker();

      if (this.fullSetting.getValue()) {
         this.cleanupController.tick();
      }

      if (this.shouldReturnAutomatically()) {
         ShulkerReturnController returnHelper = this.returnController;

         returnHelper.tick();
         returnHelper = this.returnController;

         if (returnHelper.hasReturnedThisTick()) {
            return;
         }
      }

      if (this.fullSetting.getValue()) {
         this.refillController.tick();
      }
   }

   @EventHandler
   private void onInventoryClick(
      MultiPlayerGameModeHandleInventoryMouseClickEvent event
   ) {
      if (!this.shouldReturnAutomatically()) {
         return;
      }

      this.returnController.onInventoryMouseClick(event);
   }

   @EventHandler
   private void onMoveItemStack(
      AbstractContainerMenuMoveItemStackToEvent event
   ) {
      if (this.trackingQuickMove) {
         ItemStack movedStack = event.getSlot().getItem();
         if (!movedStack.isEmpty()) {
            this.quickMoveDestination = event.getSlot();
            return;
         }
      }
   }

   @EventHandler
   private void onUseItemOn(MultiPlayerGameModeUseItemOnEvent event) {
      ClientLevel world = ClientAccess.mc().level;
      BlockPos blockState = event.getHitResult().getBlockPos();
      BlockState interactedState = world.getBlockState(blockState);
      Block fullOption = Blocks.ENDER_CHEST;
      if (interactedState.is(fullOption)) {
         this.lastInteractedBlock = event.getHitResult().getBlockPos();
      }

      if (this.fullSetting.getValue()) {
         this.placementController.onUseItemOn(event);
      }
   }

   public void recordTransferAnimation(
      Slot sourceSlot, Slot destinationSlot, ItemStack stack
   ) {
      this.transferredThisTick = this.hasTransferred = true;
      // The accessor cast used to run even with animations disabled, so a
      // click recorded while no container screen was open could throw a
      // ClassCastException (or NPE on a null screen) for no reason.
      if (!this.animateSetting.getValue()
         || !(ClientAccess.mc().screen instanceof AbstractContainerScreenAccessor screenAccessor)) {
         return;
      }
      this.transferAnimations.add(new InventoryTransferAnimation(
            stack,
            new IntPair(screenAccessor.getX() + sourceSlot.x, screenAccessor.getY() + sourceSlot.y),
            new IntPair(screenAccessor.getX() + destinationSlot.x, screenAccessor.getY() + destinationSlot.y)
         ));
   }

   private List<SlotStack> collectTransferStacks(
      int startSlot, int endSlot, ChestStealerModeChoice mode
   ) {
      ArrayList<SlotStack> stacks = new ArrayList<>();

      for (int slotIndex = startSlot; slotIndex < endSlot; slotIndex++) {
         ItemStack stack = ClientAccess.mc().player.containerMenu.getSlot(slotIndex).getItem();
         if (!stack.isEmpty()) {
            ChestSearchBarModule searchBar = getChestSearchBar();

            if (searchBar == null || !searchBar.shouldSkip(stack)) {
               if (this.lookForSetting.getValue() == ChestStealerLookForChoice.ITEM) {
                  ListFilterMode itemFilterMode = this.selectSetting.getValue();
                  Item item = stack.getItem();
                  Setting<Set<Item>> itemsOption = this.itemsSetting;
                  if (!ListFilterMode.matches(itemFilterMode, item, itemsOption)) {
                     continue;
                  }
               } else {
                  ListFilterMode nameFilterMode = this.selectSetting.getValue();
                  String itemName = stack.getHoverName().getString();
                  Locale locale = Locale.ROOT;
                  itemName = itemName.toLowerCase(locale);
                  Setting<Set<String>> namesOption = this.namesSetting;
                  if (!ListFilterMode.matches(nameFilterMode, itemName, namesOption)) {
                     continue;
                  }
               }

               stacks.add(new ChestStealerModule.SlotStack(slotIndex, stack));
            }
         }
      }

      if (mode == ChestStealerModeChoice.REFILL || mode == ChestStealerModeChoice.REKIT) {
         stacks.sort(Comparator.comparingDouble(this::transferPriority));
      }

      return stacks;
   }

   public void requestMode(ChestStealerModeChoice mode) {
      this.requestedMode = mode;
   }

   private float transferPriority(ChestStealerModule.SlotStack slotStack) {
      ItemStack stack = slotStack.stack();
      if (!stack.isStackable()) {
         ItemStack weightedStack = slotStack.stack();

         return (-DamageUtils.getDurabilityPercent(weightedStack)) / 1e+02F;
      } else {
         ItemStack countedStack = slotStack.stack();
         return -countedStack.getCount();
      }
   }

   private boolean hasEnoughCapacity(List<SlotCapacity> capacities, int requiredCount) {
      return capacities.stream().mapToInt(capacityEntry -> capacityEntry.getCapacity() - capacityEntry.getCount()).sum() >= requiredCount;
   }

   private void distributeStackWithPickup(int sourceSlotIndex, List<SlotCapacity> capacities) {
//#if MC_1_21_11
      ClickType pickupClickType = ClickType.PICKUP;
//#else
      ContainerInput pickupContainerInput = ContainerInput.PICKUP;
//#endif
      byte pickupButton = 0;
//#if MC_1_21_11
      InventoryUtils.clickSlot(sourceSlotIndex, pickupButton, pickupClickType);
//#else
      InventoryUtils.clickSlot(sourceSlotIndex, pickupButton, pickupContainerInput);
//#endif
      for (SlotCapacity capacityEntry : capacities) {
         ItemStack carriedStack = InventoryUtils.getCarriedStack();
         if (carriedStack.isEmpty()) {
            break;
         }

         int freeSpace = capacityEntry.getCapacity() - capacityEntry.getCount();
         if (freeSpace <= 0) {
            continue;
         }

         AbstractContainerMenu menu = ClientAccess.mc().player.containerMenu;
         Slot sourceSlot = menu.getSlot(sourceSlotIndex);
         Slot destinationSlot = menu.getSlot(capacityEntry.getSlotIndex());
         // The click only moves what fits: using the whole remaining count
         // over-filled the tracked capacity whenever the carried stack was
         // smaller than the free space.
         ItemStack animationStack = carriedStack.copyWithCount(Math.min(freeSpace, carriedStack.getCount()));
//#if MC_1_21_11
         ClickType destinationClickType = ClickType.PICKUP;
//#else
         ContainerInput destinationContainerInput = ContainerInput.PICKUP;
//#endif
//#if MC_1_21_11
         InventoryUtils.clickSlot(capacityEntry.getSlotIndex(), pickupButton, destinationClickType);
//#else
         InventoryUtils.clickSlot(capacityEntry.getSlotIndex(), pickupButton, destinationContainerInput);
//#endif

         capacityEntry.setCount(capacityEntry.getCount() + animationStack.getCount());
         this.recordTransferAnimation(sourceSlot, destinationSlot, animationStack);
      }

      if (!InventoryUtils.getCarriedStack().isEmpty()) {
//#if MC_1_21_11
         ClickType returnClickType = ClickType.PICKUP;
//#else
         ContainerInput returnContainerInput = ContainerInput.PICKUP;
//#endif
//#if MC_1_21_11
         InventoryUtils.clickSlot(sourceSlotIndex, pickupButton, returnClickType);
//#else
         InventoryUtils.clickSlot(sourceSlotIndex, pickupButton, returnContainerInput);
//#endif
      }
   }

   @EventHandler
   private void onRender(AbstractContainerScreenEvent event) {
      synchronized (this.transferAnimations) {
         this.transferAnimations.removeIf(InventoryTransferAnimation::isFinished);
         Iterator<InventoryTransferAnimation> animationIterator = this.transferAnimations.iterator();

         while (animationIterator.hasNext()) {
            InventoryTransferAnimation animation = animationIterator.next();
//#if MC_1_21_11
            GuiGraphics graphics = event.getGraphics();
//#else
            GuiGraphicsExtractor graphics = event.getGraphics();
//#endif

//#if MC_1_21_11
            animation.render(graphics);
//#else
            animation.extractRenderState(graphics);
//#endif
         }
      }
   }

   private Map<StackGroupKey, List<SlotCapacity>> collectDestinationCapacities(int startSlot) {
      HashMap<StackGroupKey, List<SlotCapacity>> capacitiesByStack = new HashMap<>();
      int relativeSlotIndex = 0;

      while (true) {
         if (relativeSlotIndex >= (36)) {
            return capacitiesByStack;
         }

         int candidateSlotIndex = relativeSlotIndex + startSlot;
         NonNullList slots = ClientAccess.mc().player.containerMenu.slots;
         if (candidateSlotIndex < slots.size()) {
            int menuSlotIndex = startSlot + relativeSlotIndex;
            ItemStack stack = ClientAccess.mc().player.containerMenu.getSlot(menuSlotIndex).getItem();
            int stackCount = stack.getCount();
            if (stackCount < stack.getMaxStackSize()) {
               if (!stack.isEmpty()) {
                  if (stack.isStackable()) {
                     DataComponentMap components = stack.getComponents();
                     StackGroupKey key = new StackGroupKey(stack.getItem(), components);
                     capacitiesByStack.putIfAbsent(key, new ArrayList<>());
                     int maxCount = stack.getMaxStackSize();
                     List<SlotCapacity> matchingCapacities = capacitiesByStack.get(key);
                     int capacitySlotIndex = startSlot + relativeSlotIndex;
                     matchingCapacities.add(new SlotCapacity(capacitySlotIndex, maxCount, stack.getCount()));
                  }
               }
            }
         }

         relativeSlotIndex++;
      }
   }

   @EventHandler
   private void onSendPosition(LocalPlayerSendPositionEvent event) {
      if (event.getStage() == EventStage.Post) {
         return;
      }
      this.transferredThisTick = false;
      if (ClientAccess.mc().player.containerMenu == ClientAccess.mc().player.inventoryMenu) {
         return;
      }
      boolean shulkerScreen = ClientAccess.mc().screen instanceof ShulkerBoxScreen;
      Boolean onlyButtonsEnabled = this.onlyButtonsSetting.getValue();
      ChestStealerModeChoice selectedModeValue;
      if (onlyButtonsEnabled) {
         selectedModeValue = this.requestedMode;
      } else {
         selectedModeValue = this.modeSetting.getValue();
      }
      if (!(ClientAccess.mc().screen instanceof ContainerScreen)
         && !(ClientAccess.mc().screen instanceof ShulkerBoxScreen)) {
         return;
      }
      ElapsedTimer delayTimer = this.transferDelayTimer;
      long delayMillis = (this.delaySetting.getValue()).intValue();
      if (!delayTimer.hasElapsed(delayMillis)) {
         return;
      }
      if ((this.onlyButtonsSetting.getValue()) && this.requestedMode == null) {
         return;
      }
      InventoryStateManager inventoryCoordinator = ClientContext.inventoryStateManager;
      if (InventoryStateManager.isClickRateLimited(inventoryCoordinator)) {
         return;
      }
      if (!this.hasScreenOpenTimedOut() || ClientAccess.mc().screen instanceof ShulkerPreviewScreen) {
         return;
      }
      if (!(ClientAccess.mc().screen instanceof ShulkerBoxScreen)
         && selectedModeValue == ChestStealerModeChoice.REKIT) {
         Boolean requireButtons = this.onlyButtonsSetting.getValue();
         if (!requireButtons) {
            return;
         }
      }

      AbstractContainerMenu menu = ClientAccess.mc().player.containerMenu;
      // Never click while a stack is carried on the cursor: every
      // pickup-based sequence below assumes an empty cursor and would merge
      // the carried items into the wrong slot instead of swapping.
      if (!menu.getCarried().isEmpty()) {
         return;
      }
      int startSlot = 0;

      int slotCount = 27;
      int containerId = menu.containerId;
      if (ClientAccess.mc().screen instanceof ContainerScreen chestScreen) {
         ChestMenu chestMenu = (ChestMenu)chestScreen.getMenu();
         slotCount = (9) * chestMenu.getRowCount();
      }

      // Only REFILL and REKIT read destination capacities; collecting them for
      // every mode allocated a map plus per-slot lists every tick.
      Map<StackGroupKey, List<SlotCapacity>> capacitiesByStack = null;
      boolean missingRekitSlot = false;
      if (selectedModeValue == ChestStealerModeChoice.FILL) {
         startSlot = slotCount;

         slotCount = 36;
      } else if (selectedModeValue == ChestStealerModeChoice.REKIT) {
         missingRekitSlot = this.hasFreeRekitSlot(
            startSlot, slotCount);
         capacitiesByStack = this.collectDestinationCapacities(slotCount);
      } else if (selectedModeValue == ChestStealerModeChoice.REFILL) {
         capacitiesByStack = this.collectDestinationCapacities(slotCount);
      }

      int transfers = 0;
      int endSlot = startSlot + slotCount;
      for (SlotStack slotStack : this.collectTransferStacks(startSlot, endSlot, selectedModeValue)) {
         ItemStack stack = slotStack.stack();
         int slotIndex = slotStack.slotIndex();
         Item item = stack.getItem();
         List<SlotCapacity> matchingCapacities = capacitiesByStack == null
            ? null
            : capacitiesByStack.get(new StackGroupKey(item, stack.getComponents()));
         switch (selectedModeValue) {
            case DROP:
               InventoryStateManager dropCoordinator = ClientContext.inventoryStateManager;

               byte dropClickCount = 1;
               if (InventoryStateManager.wouldReachClickLimit(dropCoordinator, dropClickCount)
                  )
                {
                  continue;
               }

               MultiPlayerGameMode throwGameMode = ClientAccess.mc().gameMode;
               byte throwButton = 1;
//#if MC_1_21_11
               ClickType throwType = ClickType.THROW;
//#else
               ContainerInput throwType = ContainerInput.THROW;
//#endif
               LocalPlayer throwPlayer = ClientAccess.mc().player;
//#if MC_1_21_11
               throwGameMode.handleInventoryMouseClick(containerId, slotIndex, throwButton, throwType, throwPlayer);
//#else
               throwGameMode.handleContainerInput(containerId, slotIndex, throwButton, throwType, throwPlayer);
//#endif
               this.transferredThisTick = this.hasTransferred = true;
               break;
            case FILL:
            case STEAL:
               if (shulkerScreen) {
                  Item shulkerItem = stack.getItem();

                  if (ItemUtils.isShulkerBox(shulkerItem)) {
                     continue;
                  }
               }

               InventoryStateManager quickMoveCoordinator = ClientContext.inventoryStateManager;

               byte quickMoveClickCount = 1;
               if (InventoryStateManager.wouldReachClickLimit(quickMoveCoordinator, quickMoveClickCount)
                  )
                {
                  continue;
               }

               this.quickMoveDestination = null;
               this.trackingQuickMove = true;
               MultiPlayerGameMode quickMoveGameMode = ClientAccess.mc().gameMode;
               byte quickMoveButton = 0;
//#if MC_1_21_11
               ClickType quickMoveType = ClickType.QUICK_MOVE;
//#else
               ContainerInput quickMoveType = ContainerInput.QUICK_MOVE;
//#endif
               LocalPlayer quickMovePlayer = ClientAccess.mc().player;
//#if MC_1_21_11
               quickMoveGameMode.handleInventoryMouseClick(containerId, slotIndex, quickMoveButton, quickMoveType, quickMovePlayer);
//#else
               quickMoveGameMode.handleContainerInput(containerId, slotIndex, quickMoveButton, quickMoveType, quickMovePlayer);
//#endif
               this.trackingQuickMove = false;
               if (this.quickMoveDestination != null) {
                  Slot sourceSlot = menu.getSlot(slotIndex);
                  Slot destinationSlot = this.quickMoveDestination;
                  ItemStack movedStack = destinationSlot.getItem();
                  this.recordTransferAnimation(sourceSlot, destinationSlot, movedStack);
               }
               break;
            case REFILL:
               if (matchingCapacities == null
                  || !this.refillStack(slotIndex, matchingCapacities, false)) {
                  continue;
               }
               // Refill clicks never reach recordTransferAnimation, so the
               // transfer is marked here; otherwise idle Close/Return never
               // fired after a refill.
               this.transferredThisTick = this.hasTransferred = true;
               break;
            case REKIT:
               if (matchingCapacities != null && !missingRekitSlot) {
                  if (!this.refillStack(slotIndex, matchingCapacities, false)) {
                     continue;
                  }
                  this.transferredThisTick = this.hasTransferred = true;
               } else {
                  if (!this.moveRekitStack(
                     stack, slotIndex, slotCount
                  )) {
                     continue;
                  }
               }
         }

         this.transferDelayTimer.reset();
         InventoryStateManager postTransferCoordinator = ClientContext.inventoryStateManager;

         if (InventoryStateManager.isClickRateLimited(postTransferCoordinator)) {
            break;
         }

         transfers++;
         Integer frequencyValue = this.frequencySetting.getValue();
         if (transfers >= frequencyValue) {
            Setting<Integer> frequencyOption = this.frequencySetting;

            if (!frequencyOption.isAtMaximum()) {
               break;
            }
         }
      }

      if (this.transferredThisTick) {
         this.idleCloseTimer.reset();
      }

      if (this.idleCloseTimer.hasElapsed(100L)
         && this.hasTransferred) {
         if (this.shouldCloseAutomatically()) {
            int closeDelay = (int)((ClientContext.serverStateManager.getLatencyMillis() / 5e+01F) + 1.0F);
            ClientAccess.mc().setScreen(null);
            TaskScheduler closeScheduler = ClientContext.taskScheduler;
            Runnable closeContainer = () -> {
               if (ClientAccess.mc().player != null
                  && ClientAccess.mc().player.containerMenu == menu) {
                  ClientAccess.mc().player.closeContainer();
               }
            };
            closeScheduler.scheduleRotationTask(closeContainer, closeDelay);
         }
      }

   }

   @EventHandler
   private void onRotationUpdate(RotationRequestEvent event) {
      if (this.shouldReturnAutomatically()) {
         this.returnController.reopenRequestedShulker();
      }

      if (this.fullSetting.getValue()) {
         this.openController.openPendingShulker();
      }
   }

   @EventHandler
   private void onPacketReceive(
      PacketEvent.Receive event
   ) {
      if (event.getPacket() instanceof ClientboundContainerSetSlotPacket packet) {
         if (this.shouldReturnAutomatically()) {
            Minecraft animationMinecraft = ClientAccess.mc();
            Runnable recordAnimation = () -> {
               ShulkerReturnController returnHelper = this.returnController;
               int containerId = packet.getContainerId();
               ItemStack updatedStack = packet.getItem();
               returnHelper.onContainerSlotUpdate(containerId, updatedStack);
            };
            animationMinecraft.execute(recordAnimation);
         }
      }
   }

   @EventHandler
   private void onScreenChange(
      ScreenChangeEvent.AfterInit event
   ) {
      this.hasTransferred = false;

      this.screenOpenTimer.reset();
      this.transferAnimations.clear();
      this.slotCooldowns.clear();
   }

   private boolean isSlotCoolingDown(int slotIndex) {
      Long expiresAtMillis = (Long)this.slotCooldowns.get(slotIndex);
      if (expiresAtMillis != null) {
         if (System.currentTimeMillis() < expiresAtMillis) {
            return true;
         }
      }

      return false;
   }

   private boolean hasFreeRekitSlot(int startSlot, int slotCount) {
      AbstractContainerMenu menu = ClientAccess.mc().player.containerMenu;
      KitRegistry kitRegistry = ClientContext.kitRegistry;

      Kit profile = KitRegistry.getCurrentKit(kitRegistry);
      if (profile == null) {
         return false;
      }

      for (int relativeSlotIndex = startSlot; relativeSlotIndex < startSlot + slotCount; relativeSlotIndex++) {
         if (!this.isSlotCoolingDown(relativeSlotIndex)) {
            ItemStack sourceStack = menu.getSlot(relativeSlotIndex).getItem();

            Iterator profileEntries = profile.getItemsBySlot().entrySet().iterator();

            while (profileEntries.hasNext()) {
               Entry profileEntry = (Entry)profileEntries.next();
               if (((Kit.ItemDescriptor)profileEntry.getValue()).matches(sourceStack)) {
                  boolean hotbarDestination = (((Integer)profileEntry.getKey())) < 9;
                  int destinationOffset;
                  if (hotbarDestination) {
                     destinationOffset = (((Integer)profileEntry.getKey())) + 27;
                  } else {
                     destinationOffset = (((Integer)profileEntry.getKey())) - (9);
                  }

                  int destinationSlotIndex = slotCount + destinationOffset;

                  if (!this.isSlotCoolingDown(destinationSlotIndex)) {
                     ItemStack destinationStack = menu.getSlot(destinationSlotIndex).getItem();
                     Kit.ItemDescriptor destinationDescriptor = (Kit.ItemDescriptor)profileEntry.getValue();
                     if (!destinationDescriptor.matches(destinationStack)) {
                        Item destinationItem = destinationStack.getItem();

                        if (!ItemUtils.isShulkerBox(destinationItem)) {
                           if (((Kit.ItemDescriptor)profileEntry.getValue()).itemId() != 0) {
                              return true;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   public static void bindReferencedModules(ModuleRegistry moduleRegistry) {
      chestSearchBar = (ChestSearchBarModule)moduleRegistry.getModule(
         ChestSearchBarModule.class
      );
   }

   private static String[] createAliases() {
      String[] aliases = new String[3];

      aliases[0] = "stealer";

      aliases[1] = "regear";

      aliases[2] = "autoregear";
      return aliases;
   }

   public ChestStealerModule() {
      super("ChestStealer", "Steals items from the storages you open.", ModuleCategory.PLAYER, createAliases());
      DefaultedRegistry itemRegistry = BuiltInRegistries.ITEM;
      Item[] emptyItems = new Item[0];
      String itemsLabel = "Items";
      RegistrySetSetting<Item> itemsRegistration = new RegistrySetSetting<>(itemsLabel, itemRegistry, (Object[]) emptyItems);
      this.itemsSetting = this.add(itemsRegistration);
      String[] emptyNames = new String[0];
      String namesLabel = "Names";
      StringSetSetting namesRegistration = new StringSetSetting(namesLabel, emptyNames);
      this.namesSetting = this.add(namesRegistration);
      ChestStealerModeChoice defaultMode = ChestStealerModeChoice.STEAL;
      String modeLabel = "Mode";
      EnumSetting<ChestStealerModeChoice> modeRegistration = new EnumSetting<>(modeLabel, defaultMode);
      this.modeSetting = this.add(modeRegistration);
      ListFilterMode defaultSelection = ListFilterMode.ANY;
      String selectLabel = "Select";
      EnumSetting<ListFilterMode> selectRegistration = new EnumSetting<>(selectLabel, defaultSelection);
      this.selectSetting = this.add(selectRegistration);
      Predicate lookForPredicate = ignoredValue -> this.selectSetting.getValue() != ListFilterMode.ANY;
      ChestStealerLookForChoice defaultLookFor = ChestStealerLookForChoice.ITEM;
      String lookForLabel = "LookFor";
      EnumSetting<ChestStealerLookForChoice> lookForRegistration = new EnumSetting<>(lookForLabel, defaultLookFor, lookForPredicate);
      this.lookForSetting = this.add(lookForRegistration);
      Boolean onlyButtonsDefault = false;
      String onlyButtonsLabel = "OnlyButtons";
      BooleanSetting onlyButtonsRegistration = new BooleanSetting(onlyButtonsLabel, onlyButtonsDefault);
      this.onlyButtonsSetting = this.add(onlyButtonsRegistration);
      Boolean animateDefault = true;
      String animateLabel = "Animate";
      BooleanSetting animateRegistration = new BooleanSetting(animateLabel, animateDefault);
      this.animateSetting = this.add(animateRegistration);
      NumberSetting<Integer> delayRegistration = new NumberSetting<>("Delay", 50, 0, 1000);
      String delayUnit = "ms";
      delayRegistration.withUnit(delayUnit);
      this.delaySetting = this.add(delayRegistration);
      NumberSetting<Integer> timeoutRegistration = new NumberSetting<>("Timeout", 200, 0, 750);
      String timeoutUnit = "ms";
      timeoutRegistration.withUnit(timeoutUnit);
      this.timeoutSetting = this.add(timeoutRegistration);
      NumberSetting<Integer> frequencyRegistration = new NumberSetting<>("Frequency", 1, 1, 6);
      this.frequencySetting = this.add(frequencyRegistration);
      Boolean autoDefault = false;
      String autoLabel = "Auto";
      BooleanSetting autoRegistration = new BooleanSetting(autoLabel, autoDefault);
      autoRegistration.markAsGroup();
      autoRegistration.markVisibilityDependency();
      Setting<Boolean> registeredAuto = this.add(autoRegistration);
      Boolean fullDefault = false;
      String fullLabel = "Full";
      Setting<Boolean> fullWithDependency = (new BooleanSetting(fullLabel, fullDefault)).dependsOn(registeredAuto);
      this.fullSetting = this.add(fullWithDependency);
      Predicate closePredicate = ignoredValue -> !this.fullSetting.getValue();
      Boolean closeDefault = false;
      String closeLabel = "Close";
      Setting<Boolean> closeWithDependency = (new BooleanSetting(closeLabel, closeDefault, closePredicate)).dependsOn(registeredAuto);
      this.closeSetting = this.add(closeWithDependency);
      Predicate returnPredicate = ignoredValue -> !this.fullSetting.getValue();
      Boolean returnDefault = false;
      String returnLabel = "Return";
      Setting<Boolean> returnWithDependency = (new BooleanSetting(returnLabel, returnDefault, returnPredicate)).dependsOn(registeredAuto);
      this.returnSetting = this.add(returnWithDependency);
      this.placementController = new ShulkerPlacementController(this);
      this.cleanupController = new ShulkerCleanupController(this);
      this.returnController = new ShulkerReturnController(this);
      this.refillController = new ShulkerRefillController(this);
      this.openController = new ShulkerOpenController(this);
      this.transferAnimations = Collections.synchronizedList(new ArrayList<>());
      this.slotCooldowns = new HashMap<>();
      this.transferDelayTimer = new ElapsedTimer();
      this.screenOpenTimer = new ElapsedTimer();
      this.idleCloseTimer = new ElapsedTimer();
      Setting<?> itemsOption = this.itemsSetting;

      String configName = "Whitelist";
      itemsOption.setConfigName(configName);
      itemsOption = this.frequencySetting;

      SettingLabelCondition maximumLabelCondition = SettingLabelCondition.MAX;
      String maximumLabel = "Max";
      itemsOption.setBoundaryLabel(maximumLabel, maximumLabelCondition);
      itemsOption = this.animateSetting;
      Runnable clearAnimations = this.transferAnimations::clear;
      itemsOption.setChangeCallback(clearAnimations);
      itemsOption = this.modeSetting;
      Predicate modeVisibility = ignoredValue -> {
         Boolean buttonsEnabled = this.onlyButtonsSetting.getValue();
         return !buttonsEnabled;
      };

      itemsOption.addVisibilityPredicate(modeVisibility);
      Event afterInitEvent = ScreenEvents.AFTER_INIT;
      ChestStealerScreenInitializer screenInitializer = new ChestStealerScreenInitializer(this);
      afterInitEvent.register(screenInitializer);
   }

   public record SlotStack(
      int slotIndex,
      ItemStack stack
   ) {
   }
}

