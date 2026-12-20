package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.managers.KitRegistry;
import dev.tealaxdev.china.client.utils.inventory.InventorySortStrategy;
import dev.tealaxdev.china.client.managers.InventoryStateManager;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.combat.MainhandModule;
import dev.tealaxdev.china.client.modules.exploit.MultiTaskModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.InventorySorterModeChoice;
import dev.tealaxdev.china.client.settings.options.InventorySorterScopeChoice;

import java.util.stream.IntStream;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;

public class InventorySorterModule extends Module {
   private static MultiTaskModule multiTaskModule;
   private static MainhandModule mainhandModule;
   private final Setting<InventorySorterScopeChoice> scopeSetting;
   private final Setting<InventorySorterModeChoice> modeSetting;
   private final Setting<Integer> delaySetting;
   private final Setting<Integer> frequencySetting;
   private final Setting<Boolean> silentSetting;
   private final Setting<Boolean> autoDisableSetting;
   private final ElapsedTimer sortTimer;

   private IntStream getTargetSlots(InventorySorterScopeChoice scope, InventorySorterModeChoice mode) {
      if (scope == InventorySorterScopeChoice.BOTH && mode != InventorySorterModeChoice.KIT) {
         int firstStart = scope.getStartInclusive();
         int firstEnd = scope.getEndExclusive();
         IntStream inventoryFirst = IntStream.range(firstStart, firstEnd).skip(9L);
         int secondStart = scope.getStartInclusive();
         int secondEnd = scope.getEndExclusive();
         IntStream hotbarLast = IntStream.range(secondStart, secondEnd).limit(9L);
         return IntStream.concat(inventoryFirst, hotbarLast);
      }
      int startInclusive = scope.getStartInclusive();
      int endExclusive = scope.getEndExclusive();
      return IntStream.range(startInclusive, endExclusive);
   }

   @EventHandler
   private void onLocalPlayerTick(LocalPlayerPreTickEvent event) {
      if (shouldSkipSorting()) {
         return;
      }

      int protectedSlot = mainhandModule.getConfiguredHotbarSlot();
      InventorySorterModeChoice mode = this.modeSetting.getValue();
      InventorySorterScopeChoice scope = this.scopeSetting.getValue();
      Integer[] sourceSlots = mode.getStrategy().getSourceSlots(scope);
      int[] targetSlots = getTargetSlots(scope, mode).toArray();
      int attemptedSwaps = 0;
      for (int pairIndex = 0; ; pairIndex++) {
         int sourceCount = sourceSlots.length;
         int targetCount = targetSlots.length;
         if (pairIndex >= Math.min(sourceCount, targetCount)) {
            break;
         }
         if (mainhandModule.isToggled()) {
            Integer protectedSource = sourceSlots[pairIndex];
            if (protectedSlot == protectedSource || protectedSlot == targetSlots[pairIndex]) {
               continue;
            }
         }

         int sourceSlot = (sourceSlots[pairIndex]);
         ItemStack sourceStack = InventorySortStrategy.getInventoryStack(sourceSlot);
         int targetSlot = targetSlots[pairIndex];
         ItemStack targetStack = InventorySortStrategy.getInventoryStack(targetSlot);
         // isSameItem only compared the item id: two stacks of the same item
         // but different components (potion contents, damage) never swapped,
         // which defeated the Kit potion ordering and the damage/count
         // tie-breakers of the Type/Name comparators. Identical components
         // still skip, so a pickup swap never merges two stacks.
         if ((sourceSlots[pairIndex]) != targetSlots[pairIndex] && !ItemStack.isSameItemSameComponents(sourceStack, targetStack)) {
            int targetInventorySlot = targetSlots[pairIndex];
            int targetMenuSlot = InventoryUtils.toMenuSlot(targetInventorySlot);
            int sourceInventorySlot = (sourceSlots[pairIndex]);
            int sourceMenuSlot = InventoryUtils.toMenuSlot(sourceInventorySlot);
            if (executeSlotSwap(targetMenuSlot, sourceMenuSlot)) {
               attemptedSwaps++;
            }
         }

         Integer frequency = this.frequencySetting.getValue();
         if (attemptedSwaps >= frequency) {
            break;
         }
         sourceSlots = mode.getStrategy().getSourceSlots(scope);
      }
      if (attemptedSwaps == 0) {
         if (this.autoDisableSetting.getValue()) {
            disable();
         }
      }
   }

   private boolean executeSlotSwap(int firstSlot, int secondSlot) {
      InventoryStateManager initialManager = ClientContext.inventoryStateManager;
      if (InventoryStateManager.wouldReachClickLimit(initialManager, (byte)1)) {
         return false;
      }
      this.sortTimer.reset();

      if (firstSlot >= (36)) {
         if (secondSlot >= (36)) {
            int hotbarButton = secondSlot - (36);
            InventoryUtils.swapWithHotbarSlot(firstSlot, hotbarButton);
            return true;
         }
      }

      if (firstSlot >= (36)) {
         int firstButton = firstSlot - (36);
         InventoryUtils.swapWithHotbarSlot(secondSlot, firstButton);
      } else {
         if (secondSlot >= (36)) {
            int secondButton = secondSlot - (36);
            InventoryUtils.swapWithHotbarSlot(firstSlot, secondButton);
         } else {
            InventoryStateManager fallbackManager = ClientContext.inventoryStateManager;
            if (!InventoryStateManager.wouldReachClickLimit(fallbackManager, 3)) {
               InventoryUtils.swapSlotsWithPickup(firstSlot, secondSlot);
            } else {
               return false;
            }
         }
      }
      return true;
   }

   private boolean shouldSkipSorting() {
      ItemStack carriedStack = InventoryUtils.getCarriedStack();
      if (!carriedStack.isEmpty()) {
         return true;
      }
      if (multiTaskModule.shouldPauseModule(this)) {
         return true;
      }
      if (ClientAccess.mc().player.inventoryMenu != ClientAccess.mc().player.containerMenu) {
         return true;
      }
      if (this.modeSetting.getValue() == InventorySorterModeChoice.KIT) {
         KitRegistry kitOwner = ClientContext.kitRegistry;
         if (KitRegistry.getCurrentKit(kitOwner) == null) {
            return true;
         }
      }
      Boolean silent = this.silentSetting.getValue();
      if (!silent && !(ClientAccess.mc().screen instanceof AbstractContainerScreen)) {
         return true;
      }
      ElapsedTimer timer = this.sortTimer;
      long delayMillis = (this.delaySetting.getValue()).intValue();
      return !timer.hasElapsed(delayMillis);
   }

   public static void bindModules(ModuleRegistry moduleRegistry) {
      multiTaskModule = (MultiTaskModule)moduleRegistry.getModule(
         MultiTaskModule.class
      );
      mainhandModule = (MainhandModule)moduleRegistry.getModule(
         MainhandModule.class
      );
   }

   public InventorySorterModule() {
      super("InventorySorter", "Sorts items in your inventory.", ModuleCategory.PLAYER, new String[0]);
      InventorySorterScopeChoice defaultScope = InventorySorterScopeChoice.INVENTORY;
      this.scopeSetting = this.add(new EnumSetting<>("Scope", defaultScope));
      InventorySorterModeChoice defaultMode = InventorySorterModeChoice.TYPE;
      this.modeSetting = this.add(new EnumSetting<>("Mode", defaultMode));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 50, 50, 500).withUnit("ms"));
      this.frequencySetting = this.add(new NumberSetting<>("Frequency", 1, 1, 3));
      this.silentSetting = this.add(new BooleanSetting("Silent", false));
      this.autoDisableSetting = this.add(new BooleanSetting("AutoDisable", false));
      this.sortTimer = new ElapsedTimer();
   }

}
