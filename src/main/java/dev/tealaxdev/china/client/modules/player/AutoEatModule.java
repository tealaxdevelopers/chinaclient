package dev.tealaxdev.china.client.modules.player;

import java.util.Set;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.inventory.CustomItemRegistries;
import dev.tealaxdev.china.client.settings.SettingLabelCondition;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.combat.OffhandModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.RegistrySetSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.ListFilterMode;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.item.component.SuspiciousStewEffects.Entry;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;

public class AutoEatModule extends Module {
   private final Setting<Set<Item>> itemsSetting;
   private final Setting<ListFilterMode> modeSetting;
   private final Setting<Integer> healthSetting;
   private final Setting<Integer> hungerSetting;
   private final Setting<Boolean> untilFullSetting;
   private final Setting<Boolean> pauseBaritoneSetting;
   private final Setting<Boolean> autoSwapSetting;
   private final Setting<Boolean> gapOverrideSetting;
   private final Setting<Boolean> ominousSetting;
   private final Setting<SortChoice> sortSetting;
   private final Setting<Boolean> swapBackSetting;
   private final Setting<Boolean> autoEscapeSetting;
   private final Setting<Boolean> autoDisableSetting;
   private final ElapsedTimer escapeTimer;
   private final ElapsedTimer ominousTimer;
   private int previousSelectedSlot;
   private boolean eating;
   private boolean continueUntilFull;
   private int swappedContainerSlot;
   // Hotbar slot the container stack was swapped into; the restore must use
   // this exact slot, not whatever happens to be selected later.
   private int swappedHotbarSlot = -1;
   private boolean gapOverrideEating;
   // Menu slot GapOverride pulled the offhand gapple from; it now holds what
   // the offhand had before (usually a totem).
   private int gapOffhandSourceSlot = -1;
   private boolean ominousDrinking;
   private boolean wasUsingChorus;

   @Override
   public void onToggle() {
      if (!this.isToggled()) {
         this.restoreSwapState();
      }
      this.setEating(false);
      this.continueUntilFull = false;
      this.previousSelectedSlot = -1;
      this.swappedContainerSlot = -1;
      this.swappedHotbarSlot = -1;
      this.gapOverrideEating = false;
      this.gapOffhandSourceSlot = -1;
      this.ominousDrinking = false;
      this.wasUsingChorus = false;
      this.escapeTimer.clear();
      this.ominousTimer.clear();
   }

   private void restoreSwapState() {
      if (this.isWorldUnavailable()) {
         return;
      }
      if (ClientAccess.mc().screen == null) {
         this.restoreOffhandAfterGap(ClientAccess.mc().player);
      }
      if (this.autoSwapSetting.getValue()
         && this.swapBackSetting.getValue()
         && this.previousSelectedSlot != -1) {
         InventoryUtils.selectHotbarSlotForPlacement(this.previousSelectedSlot);
      }
      if (this.swappedContainerSlot != -1 && ClientAccess.mc().screen == null) {
         if (this.swappedHotbarSlot != -1) {
            this.swapContainerSlotWithHotbar(this.swappedContainerSlot, this.swappedHotbarSlot);
            this.swappedHotbarSlot = -1;
         } else {
            this.swapWithSelectedHotbarSlot(this.swappedContainerSlot);
         }
      }
   }

   @Override
   public void onDisable() {
      this.releaseOffhandFood();
      ClientAccess.mc().options.keyUse.setDown(KeyUtils.isPhysicallyDown(ClientAccess.mc().options.keyUse));
      ClientContext.baritoneBridge.releasePause(this);
   }

   private void releaseOffhandFood() {
      if (this.isWorldUnavailable()) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player.isUsingItem()
         && player.getUsedItemHand() == InteractionHand.OFF_HAND
         && player.getUseItem().has(DataComponents.FOOD)) {
         ClientAccess.mc().gameMode.releaseUsingItem(player);
      }
   }

   private void swapWithSelectedHotbarSlot(int containerSlot) {
      MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
      int containerId = ClientAccess.mc().player.containerMenu.containerId;
      int selectedHotbarSlot = ClientAccess.mc().player.getInventory().getSelectedSlot();
//#if MC_1_21_11
      ClickType clickType = ClickType.SWAP;
//#else
      ContainerInput clickType = ContainerInput.SWAP;
//#endif
      LocalPlayer clickPlayer = ClientAccess.mc().player;
//#if MC_1_21_11
      gameMode.handleInventoryMouseClick(containerId, containerSlot, selectedHotbarSlot, clickType, clickPlayer);
//#else
      gameMode.handleContainerInput(containerId, containerSlot, selectedHotbarSlot, clickType, clickPlayer);
//#endif
   }

   private void swapContainerSlotWithHotbar(int containerSlot, int hotbarSlot) {
      MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
      int containerId = ClientAccess.mc().player.containerMenu.containerId;
      LocalPlayer clickPlayer = ClientAccess.mc().player;
//#if MC_1_21_11
      gameMode.handleInventoryMouseClick(containerId, containerSlot, hotbarSlot, ClickType.SWAP, clickPlayer);
//#else
      gameMode.handleContainerInput(containerId, containerSlot, hotbarSlot, ContainerInput.SWAP, clickPlayer);
//#endif
   }

   @EventHandler
   private void onLocalPlayerPreTickGapOverride(LocalPlayerPreTickEvent event) {
      if (this.isWorldUnavailable() || ClientAccess.mc().screen != null) {
         return;
      }
      this.manageOffhandGap();
      if (!this.gapOverrideSetting.getValue() || !this.updateGapOverrideState()) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || ClientAccess.mc().gameMode == null) {
         return;
      }
      if (player.isUsingItem()) {
         if (player.getUsedItemHand() == InteractionHand.OFF_HAND && this.canGapOverrideEat(player.getUseItem())) {
            this.eating = true;
         }
         return;
      }
      if (this.canGapOverrideEat(player.getOffhandItem())) {
         ClientAccess.mc().gameMode.useItem(player, InteractionHand.OFF_HAND);
         this.eating = true;
      }
   }

   private boolean needsGap(LocalPlayer player) {
      return (this.hungerSetting.getValue() != -1 && player.getFoodData().getFoodLevel() <= this.hungerSetting.getValue())
         || (this.healthSetting.getValue() > 0 && EntityUtils.getPlayerHealthWithAbsorption() <= this.healthSetting.getValue().floatValue());
   }

   /** Puts a gapple in the offhand while one is needed, and undoes it afterwards. */
   private void manageOffhandGap() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || ClientAccess.mc().gameMode == null || player.isUsingItem()) {
         return;
      }
      boolean wanted = this.gapOverrideSetting.getValue() && this.needsGap(player);
      if (this.gapOffhandSourceSlot != -1) {
         // Also restore when the stack ran out, so the next one is fetched cleanly.
         if (!wanted || player.getOffhandItem().isEmpty()) {
            this.restoreOffhandAfterGap(player);
         } else if (!this.canGapOverrideEat(player.getOffhandItem())) {
            this.gapOffhandSourceSlot = -1; // something else took the offhand over
         }
         return;
      }
      if (!wanted || this.canGapOverrideEat(player.getOffhandItem())
         || player.containerMenu != player.inventoryMenu) {
         return;
      }
      OffhandModule offhand = ClientContext.getModule(OffhandModule.class);
      if (offhand != null && offhand.isHoldingTotemForLethal()) {
         return;
      }
      int slot = InventoryUtils.findInventorySlot(Items.GOLDEN_APPLE);
      if (slot == -1) {
         slot = InventoryUtils.findInventorySlot(Items.ENCHANTED_GOLDEN_APPLE);
      }
      if (slot == -1) {
         return;
      }
      this.gapOffhandSourceSlot = InventoryUtils.toMenuSlot(slot);
      InventoryUtils.swapWithHotbarSlot(this.gapOffhandSourceSlot, 40);
   }

   private void restoreOffhandAfterGap(LocalPlayer player) {
      if (this.gapOffhandSourceSlot == -1 || player.containerMenu != player.inventoryMenu) {
         return;
      }
      ItemStack offhandStack = player.getOffhandItem();
      if (offhandStack.isEmpty() || this.canGapOverrideEat(offhandStack)) {
         InventoryUtils.swapWithHotbarSlot(this.gapOffhandSourceSlot, 40);
      }
      this.gapOffhandSourceSlot = -1;
   }

   @EventHandler
   private void onLocalPlayerSendPositionEvent(LocalPlayerSendPositionEvent event) {
      EventStage postStage = EventStage.Post;
      if (event.getStage() == postStage) {
         return;
      }
      if (this.isWorldUnavailable()) {
         return;
      }
      if (this.continueUntilFull) {
         FoodData foodData = ClientAccess.mc().player.getFoodData();
         if (!foodData.needsFood()) {
            this.continueUntilFull = false;
         }
      }

      boolean gapOverrideActive = this.updateGapOverrideState();
      ClientContext.baritoneBridge.releasePause(this);
      if (ClientAccess.mc().screen != null) {
         return;
      }
      if (this.handleOminous(ClientAccess.mc().player)) {
         return;
      }
      boolean usingChorus = ClientAccess.mc().player.isUsingItem()
         && ClientAccess.mc().player.getUseItem().is(Items.CHORUS_FRUIT);
      if (this.wasUsingChorus && !usingChorus) {
         this.escapeTimer.reset();
      }
      this.wasUsingChorus = usingChorus;
      Boolean initialAutoSwapEnabled = this.autoSwapSetting.getValue();
      if (!initialAutoSwapEnabled && this.eating && !this.gapOverrideEating) {
         LocalPlayer heldPlayer = ClientAccess.mc().player;
         if (!this.canEat(heldPlayer.getMainHandItem()) && !this.canEat(heldPlayer.getOffhandItem())) {
            MultiPlayerGameMode invalidStackGameMode = ClientAccess.mc().gameMode;
            LocalPlayer invalidStackPlayer = ClientAccess.mc().player;
            invalidStackGameMode.releaseUsingItem(invalidStackPlayer);
            this.setEating(false);
            return;
         }
      }

      if (this.shouldStopEating()) {
         if (!this.shouldEscape()) {
            boolean useTicksAtThreshold = ClientAccess.mc().player.getTicksUsingItem() >= (2);
            if (this.eating && !useTicksAtThreshold) {
               MultiPlayerGameMode stopUseGameMode = ClientAccess.mc().gameMode;
               LocalPlayer stopUsePlayer = ClientAccess.mc().player;
               stopUseGameMode.releaseUsingItem(stopUsePlayer);
               this.setEating(false);
               if (this.autoSwapSetting.getValue()) {
                  if ((this.swapBackSetting.getValue()) && this.previousSelectedSlot != -1) {
                     int previousHotbarSlot = this.previousSelectedSlot;
                     InventoryUtils.selectHotbarSlotForPlacement(previousHotbarSlot);
                     this.previousSelectedSlot = -1;
                  }
               }

               if (this.swappedContainerSlot != -1) {
                  int restoredContainerSlot = this.swappedContainerSlot;
                  if (this.swappedHotbarSlot != -1) {
                     this.swapContainerSlotWithHotbar(restoredContainerSlot, this.swappedHotbarSlot);
                     this.swappedHotbarSlot = -1;
                  } else {
                     this.swapWithSelectedHotbarSlot(restoredContainerSlot);
                  }
                  this.swappedContainerSlot = -1;
               }

               if (this.autoDisableSetting.getValue()) {
                  if (this.autoEscapeSetting.getValue()) {
                     this.disable();
                  }
               }
            }
            return;
         }
      }

      int foodSlot;
      if (gapOverrideActive) {
         foodSlot = this.findGapOverrideFoodSlot();
      } else {
         escapeFoodSelection: {
            foodSlot = this.findFoodSlot();
            if (foodSlot != -1) {
               ItemStack candidateStack = ClientAccess.mc().player.getInventory().getItem(foodSlot);
               Item chorusFruitToCompare = Items.CHORUS_FRUIT;
               if (candidateStack.is(chorusFruitToCompare)) {
                  break escapeFoodSelection;
               }
            }

            if (this.shouldEscape() && !ClientAccess.mc().player.isUsingItem()) {
               Item chorusFruitToFind = Items.CHORUS_FRUIT;
               int chorusContainerSlot = InventoryUtils.findMenuSlot(chorusFruitToFind);
               if (chorusContainerSlot != -1) {
                  foodSlot = -1;
                  this.swappedContainerSlot = chorusContainerSlot;
                  this.swappedHotbarSlot = ClientAccess.mc().player.getInventory().getSelectedSlot();
                  int escapeContainerSlot = this.swappedContainerSlot;
                  this.swapWithSelectedHotbarSlot(escapeContainerSlot);
               }
            }
         }
      }

      boolean useOffHand = foodSlot == (40);
      if ((this.autoSwapSetting.getValue()) && !useOffHand && foodSlot != -1) {
         if (ClientAccess.mc().player.getInventory().getSelectedSlot() != foodSlot) {
            this.previousSelectedSlot = ClientAccess.mc().player.getInventory().getSelectedSlot();
            InventoryUtils.selectHotbarSlotForPlacement(foodSlot);
         }
      }

      ItemStack mainHandStack = ClientAccess.mc().player.getMainHandItem();
      LocalPlayer useStatePlayer = ClientAccess.mc().player;
      boolean hasUseTarget = gapOverrideActive
         ? useOffHand
         : useOffHand || this.canEat(mainHandStack);
      if (!useStatePlayer.isUsingItem() && hasUseTarget) {
         MultiPlayerGameMode useItemGameMode = ClientAccess.mc().gameMode;
         LocalPlayer useItemPlayer = ClientAccess.mc().player;
         InteractionHand useHand = useOffHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
         useItemGameMode.useItem(useItemPlayer, useHand);
         this.setEating(true);
      }

      if (this.pauseBaritoneSetting.getValue()) {
         if (ClientAccess.mc().player.isUsingItem()) {
            ClientContext.baritoneBridge.requestPause(this);
         }
      }
   }

   public boolean isEating() {
      return this.eating;
   }

   /**
    * Drinks an Ominous Bottle while no Bad Omen / Raid Omen is active, so raid
    * farms can chain raids without a manual bottle every time. Returns whether
    * it owns the current item use.
    */
   private boolean handleOminous(LocalPlayer player) {
      if (!this.ominousSetting.getValue() || this.gapOverrideEating) {
         return false;
      }
      if (player.isUsingItem()) {
         if (!player.getUseItem().is(Items.OMINOUS_BOTTLE)) {
            return false;
         }
         this.ominousDrinking = true;
         this.eating = true;
         return true;
      }
      if (this.ominousDrinking) {
         this.ominousDrinking = false;
         this.eating = false;
         // The 1s re-drink guard must start when the use ENDS: a potion-style
         // drink lasts ~1.6s, so a timer reset at the start is already elapsed
         // before the Bad Omen effect arrives and a second bottle gets drunk.
         this.ominousTimer.reset();
      }
      if (player.hasEffect(MobEffects.BAD_OMEN) || player.hasEffect(MobEffects.RAID_OMEN)) {
         return false;
      }
      // The bottle's effect arrives a moment after the use ends; do not drink
      // a second one in that window.
      if (!this.ominousTimer.hasElapsed(1000L)) {
         return false;
      }
      int bottleSlot = this.findOminousBottleSlot(player);
      if (bottleSlot == -1) {
         return false;
      }
      boolean useOffHand = bottleSlot == 40;
      if (!useOffHand && player.getInventory().getSelectedSlot() != bottleSlot) {
         if (!this.autoSwapSetting.getValue()) {
            return false;
         }
         this.previousSelectedSlot = player.getInventory().getSelectedSlot();
         InventoryUtils.selectHotbarSlotForPlacement(bottleSlot);
      }
      InteractionHand hand = useOffHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
      ClientAccess.mc().gameMode.useItem(player, hand);
      this.ominousTimer.reset();
      this.ominousDrinking = true;
      this.eating = true;
      return true;
   }

   private int findOminousBottleSlot(LocalPlayer player) {
      Inventory inventory = player.getInventory();
      for (int slot = 0; slot < 9; slot++) {
         if (inventory.getItem(slot).is(Items.OMINOUS_BOTTLE)) {
            return slot;
         }
      }
      if (inventory.getItem(40).is(Items.OMINOUS_BOTTLE)) {
         return 40;
      }
      if (!this.autoSwapSetting.getValue() || player.isUsingItem()) {
         return -1;
      }
      for (int slot = 9; slot < 36; slot++) {
         if (!inventory.getItem(slot).is(Items.OMINOUS_BOTTLE)) {
            continue;
         }
         int targetHotbarSlot = -1;
         for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
            if (inventory.getItem(hotbarSlot).isEmpty()) {
               targetHotbarSlot = hotbarSlot;
               break;
            }
         }
         if (targetHotbarSlot == -1) {
            return -1;
         }
         this.swapContainerSlotWithHotbar(InventoryUtils.toMenuSlot(slot), targetHotbarSlot);
         return targetHotbarSlot;
      }
      return -1;
   }

   private boolean updateGapOverrideState() {
      if (!this.gapOverrideSetting.getValue()
         || this.isWorldUnavailable()
         || ClientAccess.mc().screen != null) {
         if (this.gapOverrideEating) {
            this.finishGapOverride();
         }
         return false;
      }

      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return false;
      }

      boolean usingOffhandFood = player.isUsingItem()
         && player.getUsedItemHand() == InteractionHand.OFF_HAND
         && this.canGapOverrideEat(player.getUseItem());

      if (usingOffhandFood) {
         this.gapOverrideEating = true;
         this.continueUntilFull = false;
         this.eating = true;
         return true;
      }

      if (!this.canGapOverrideEat(player.getOffhandItem())) {
         if (this.gapOverrideEating) {
            this.finishGapOverride();
         }
         return false;
      }

      boolean useDown = KeyUtils.isPhysicallyDown(ClientAccess.mc().options.keyUse);
      if (!useDown && !this.needsGap(player)) {
         if (this.gapOverrideEating) {
            this.finishGapOverride();
         }
         return false;
      }

      this.gapOverrideEating = true;
      this.continueUntilFull = false;
      this.eating = true;
      return true;
   }

   private int findGapOverrideFoodSlot() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player.isUsingItem()) {
         return player.getUsedItemHand() == InteractionHand.OFF_HAND
            && this.canGapOverrideEat(player.getUseItem())
            ? 40
            : -1;
      }
      return this.canGapOverrideEat(player.getOffhandItem()) ? 40 : -1;
   }

   /**
    * Automatic offhand gap path: it bypasses the normal AutoEat item filter and
    * only ever consumes real golden apples, never chorus fruit or other food.
    */
   private boolean canGapOverrideEat(ItemStack stack) {
      return stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE);
   }

   private void finishGapOverride() {
      this.gapOverrideEating = false;
      this.eating = false;
      this.continueUntilFull = false;
      this.releaseOffhandFood();
   }

   private void setEating(boolean requestedEating) {
      if (this.eating == requestedEating) {
         return;
      }
      if (requestedEating && this.isUntilFullEnabled()) {
         if (ClientAccess.mc().player.getFoodData().needsFood()) {
            this.continueUntilFull = true;
         }
      }
      this.eating = requestedEating;
   }

   private int findFoodSlot() {
      double bestScore = -1.0D;
      int bestSlot = -1;
      boolean escape = this.shouldEscape();
      boolean chorusSelected = false;
      Inventory inventory = ClientAccess.mc().player.getInventory();

      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = inventory.getItem(slot);
         if (!this.canEat(stack)) {
            continue;
         }
         FoodProperties foodProperties = stack.get(DataComponents.FOOD);
         if (foodProperties == null) {
            continue;
         }
         double candidateScore = this.sortSetting.getValue().score(stack, foodProperties);
         boolean betterScore = candidateScore > bestScore;
         if (!betterScore && candidateScore == bestScore) {
            betterScore = slot == inventory.getSelectedSlot();
         }
         if (betterScore) {
            bestScore = candidateScore;
            bestSlot = slot;
         }
         if (stack.is(Items.CHORUS_FRUIT) && escape) {
            bestSlot = slot;
            chorusSelected = true;
            break;
         }
      }

      if (!chorusSelected) {
         ItemStack offhandStack = inventory.getItem(40);
         if (this.canEat(offhandStack)) {
            FoodProperties foodProperties = offhandStack.get(DataComponents.FOOD);
            if (foodProperties != null) {
               double candidateScore = this.sortSetting.getValue().score(offhandStack, foodProperties);
               if (candidateScore > bestScore) {
                  bestScore = candidateScore;
                  bestSlot = 40;
               }
            }
            if (offhandStack.is(Items.CHORUS_FRUIT) && escape) {
               bestSlot = 40;
               chorusSelected = true;
            }
         }
      }

      if (!chorusSelected && this.autoSwapSetting.getValue()) {
         for (int slot = 9; slot < 36; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!this.canEat(stack)) {
               continue;
            }
            FoodProperties foodProperties = stack.get(DataComponents.FOOD);
            if (foodProperties == null) {
               continue;
            }
            double candidateScore = this.sortSetting.getValue().score(stack, foodProperties);
            if (candidateScore > bestScore) {
               bestScore = candidateScore;
               bestSlot = slot;
            }
            if (stack.is(Items.CHORUS_FRUIT) && escape) {
               bestSlot = slot;
               chorusSelected = true;
               break;
            }
         }
      }

      if (bestSlot < 9 || bestSlot == 40) {
         return bestSlot;
      }
      if (ClientAccess.mc().player.isUsingItem()) {
         return -1;
      }
      int targetHotbarSlot = -1;
      for (int slot = 0; slot < 9; slot++) {
         if (inventory.getItem(slot).isEmpty()) {
            targetHotbarSlot = slot;
            break;
         }
      }
      if (targetHotbarSlot == -1) {
         return -1;
      }
      this.swapContainerSlotWithHotbar(InventoryUtils.toMenuSlot(bestSlot), targetHotbarSlot);
      return targetHotbarSlot;
   }

   private boolean canEat(ItemStack stack) {
      FoodProperties foodProperties = (FoodProperties)stack.get(DataComponents.FOOD);
      if (foodProperties == null) {
         return false;
      }
      if (!foodProperties.canAlwaysEat()) {
         if (ClientAccess.mc().player.getFoodData().getFoodLevel() >= (20)) {
            return false;
         }
      }
      Item chorusFruit = Items.CHORUS_FRUIT;
      if (stack.is(chorusFruit)) {
         if (!this.shouldEscape()) {
            return false;
         }
      }
      ListFilterMode selectionMode = this.modeSetting.getValue();
      Item item = stack.getItem();
      if (!ListFilterMode.matches(selectionMode, item, this.itemsSetting.getValue())) {
         return false;
      }
      SuspiciousStewEffects stewEffects = (SuspiciousStewEffects)stack.get(DataComponents.SUSPICIOUS_STEW_EFFECTS);
      if (stewEffects != null) {
         for (Entry stewEffect : stewEffects.effects()) {
            MobEffect mobEffect = (MobEffect)stewEffect.effect().value();
            if (!mobEffect.isBeneficial()) {
               return false;
            }
         }
      }
      return true;
   }

   private boolean shouldEscape() {
      if (!this.autoEscapeSetting.getValue() || !this.escapeTimer.hasElapsed(1000L)) {
         return false;
      }
      int healthThreshold = this.healthSetting.getValue();
      if (healthThreshold <= 0 || EntityUtils.getPlayerHealthWithAbsorption() > healthThreshold) {
         return false;
      }
      ClientLevel level = ClientAccess.mc().level;
      for (Player candidatePlayer : level.players()) {
         LocalPlayer localPlayer = ClientAccess.mc().player;
         float distanceToLocalPlayer = candidatePlayer.distanceTo(localPlayer);
         float escapeRadius = 12.0F;
         if (distanceToLocalPlayer <= escapeRadius) {
            SocialRegistry playerExclusionFilter = ClientContext.socialRegistry;
            if (!playerExclusionFilter.isFriendPlayer(candidatePlayer)
               && candidatePlayer != ClientAccess.mc().player) {
               return true;
            }
         }
      }
      return false;
   }

   private boolean isUntilFullEnabled() {
      return this.untilFullSetting.getValue() && this.untilFullSetting.isVisible();
   }

   private boolean shouldStopEating() {
      if (this.gapOverrideEating) {
         if (KeyUtils.isPhysicallyDown(ClientAccess.mc().options.keyUse)) {
            return false;
         }
         LocalPlayer player = ClientAccess.mc().player;
         if (player != null) {
            if ((this.hungerSetting.getValue()) != -1) {
               int foodLevel = player.getFoodData().getFoodLevel();
               if (foodLevel <= this.hungerSetting.getValue()) {
                  return false;
               }
            }
            if ((this.healthSetting.getValue()) > 0) {
               float healthAndAbsorption = EntityUtils.getPlayerHealthWithAbsorption();
               if (healthAndAbsorption <= this.healthSetting.getValue().floatValue()) {
                  return false;
               }
            }
         }
         return true;
      }
      if (this.continueUntilFull && this.isUntilFullEnabled()) {
         return false;
      }
      if ((this.hungerSetting.getValue()) != -1) {
         int foodLevel = ClientAccess.mc().player.getFoodData().getFoodLevel();
         Integer hungerThreshold = this.hungerSetting.getValue();
         if (foodLevel <= hungerThreshold) {
            return false;
         }
      }
      if ((this.healthSetting.getValue()) == 0) {
         return true;
      }
      float healthAndAbsorption = EntityUtils.getPlayerHealthWithAbsorption();
      Integer healthThreshold = this.healthSetting.getValue();
      return healthAndAbsorption > healthThreshold.intValue();
   }

   public AutoEatModule() {
      super("AutoEat", "Eats your food for you.", ModuleCategory.PLAYER, new String[0]);
      DefaultedRegistry itemRegistry = CustomItemRegistries.foodItems;
      Item[] defaultItems = new Item[]{Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE};
      this.itemsSetting = this.add(new RegistrySetSetting<>("Items", itemRegistry, (Object[]) defaultItems));
      this.modeSetting = this.add(new EnumSetting<>("Mode", ListFilterMode.ANY));
      NumberSetting<Integer> health = new NumberSetting<>("Health", 16, 0, 36);
      SettingLabelCondition healthOffBound = SettingLabelCondition.MIN;
      this.healthSetting = this.add(health.setBoundaryLabel("Off", healthOffBound));
      NumberSetting<Integer> hunger = new NumberSetting<>("Hunger", 6, -1, 20);
      SettingLabelCondition hungerOffBound = SettingLabelCondition.MIN;
      this.hungerSetting = this.add(hunger.setBoundaryLabel("Off", hungerOffBound));
      this.untilFullSetting = this.add(new BooleanSetting("UntilFull", false));
      this.pauseBaritoneSetting = this.add(new BooleanSetting("PauseBaritone", false));
      this.gapOverrideSetting = this.add(new BooleanSetting("GapOverride", false));
      this.ominousSetting = this.add(new BooleanSetting("Ominous", false));
      this.autoSwapSetting = this.add(new BooleanSetting("AutoSwap", true).markVisibilityDependency());
      AutoEatModule.SortChoice defaultSort = AutoEatModule.SortChoice.SATURATION;
      this.sortSetting = this.add(new EnumSetting<>("Sort", defaultSort).dependsOn(this.autoSwapSetting));
      this.swapBackSetting = this.add(new BooleanSetting("SwapBack", false).dependsOn(this.autoSwapSetting));
      this.autoEscapeSetting = this.add(new BooleanSetting("AutoEscape", false).markVisibilityDependency());
      this.autoDisableSetting = this.add(new BooleanSetting("AutoDisable", false).dependsOn(this.autoEscapeSetting));
      this.escapeTimer = new ElapsedTimer();
      this.ominousTimer = new ElapsedTimer();
      this.untilFullSetting.addVisibilityPredicate(ignored -> !this.hungerSetting.isAtMinimum());
      this.pauseBaritoneSetting.hideWithoutBaritone();
   }

   private enum SortChoice implements NamedEntry {
      HUNGER("Hunger") {
         @Override
         public double score(ItemStack unusedStack, FoodProperties foodProperties) {
            return foodProperties.nutrition();
         }
      },
      SATURATION("Saturation") {
         @Override
         public double score(ItemStack unusedStack, FoodProperties foodProperties) {
            return foodProperties.saturation();
         }
      },
      HEALTH("Health") {
         @Override
         public double score(ItemStack stack, FoodProperties unusedFoodProperties) {
            if ((Object)stack.get(DataComponents.CONSUMABLE) instanceof Consumable consumable) {
               for (ConsumeEffect consumeEffect : consumable.onConsumeEffects()) {
                  if (consumeEffect instanceof ApplyStatusEffectsConsumeEffect statusEffects) {
                     int regenerationAmplifier = getRegenerationAmplifier(statusEffects);
                     if (regenerationAmplifier >= 0) {
                        return regenerationAmplifier + 1.0D;
                     }
                  }
               }
            }

            return 0.0;
         }

         static int getRegenerationAmplifier(ApplyStatusEffectsConsumeEffect statusEffects) {
            for (MobEffectInstance effect : statusEffects.effects()) {
               if (effect.getEffect() == MobEffects.REGENERATION) {
                  return effect.getAmplifier();
               }
            }

            return -1;
         }
      };

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      SortChoice(String displayName) {
         this.displayName = displayName;
      }

      public abstract double score(
         ItemStack stack, FoodProperties foodProperties
      );
   }
}

