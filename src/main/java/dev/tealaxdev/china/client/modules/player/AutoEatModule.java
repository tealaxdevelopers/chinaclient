/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.player;

import java.util.Set;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.inventory.CustomItemRegistries;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.settings.SettingLabelCondition;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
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
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.item.component.SuspiciousStewEffects.Entry;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;

public class AutoEatModule extends Module {
   private static final long USE_RETRY_MILLIS = 100L;
   private static final long SWAP_RETRY_MILLIS = 500L;
   private static final long ESCAPE_COOLDOWN_MILLIS = 1000L;
   private static final double ESCAPE_RADIUS_SQUARED = 12.0D * 12.0D;
   private static final double AVAILABLE_SCORE_RATIO = 0.75D;
   private static final int OFFHAND_SLOT = 40;

   private final Setting<Set<Item>> itemsSetting;
   private final Setting<ListFilterMode> modeSetting;
   private final Setting<Integer> healthSetting;
   private final Setting<Integer> hungerSetting;
   private final Setting<Boolean> untilFullSetting;
   private final Setting<Boolean> pauseBaritoneSetting;
   private final Setting<Boolean> autoSwapSetting;
   private final Setting<Boolean> gapOverrideSetting;
   private final Setting<SortChoice> sortSetting;
   private final Setting<Boolean> swapBackSetting;
   private final Setting<Boolean> autoEscapeSetting;
   private final Setting<Boolean> autoDisableSetting;

   private final ElapsedTimer escapeTimer = new ElapsedTimer();
   private final ElapsedTimer useTimer = new ElapsedTimer();
   private final ElapsedTimer swapTimer = new ElapsedTimer();

   private int previousSelectedSlot = -1;
   private int eatingHotbarSlot = -1;
   private boolean eating;
   private boolean continueUntilFull;
   private boolean gapOverrideEating;
   private boolean wasUsingChorus;
   private boolean disableAfterEscape;

   @Override
   public void onToggle() {
      if (!this.isToggled()) {
         this.releaseOwnedUse();
         this.restoreSelectionAndSwap();
      }
      this.clearState();
   }

   @Override
   public void onDisable() {
      this.releaseOffhandFood();
      this.restoreUseKey();
      ClientContext.baritoneBridge.releasePause(this);
   }

   @EventHandler
   private void onDisconnect(MinecraftDisconnectEvent event) {
      this.clearState();
      this.restoreUseKey();
      ClientContext.baritoneBridge.releasePause(this);
   }

   private void clearState() {
      this.eating = false;
      this.continueUntilFull = false;
      this.previousSelectedSlot = -1;
      this.eatingHotbarSlot = -1;
      this.gapOverrideEating = false;
      this.wasUsingChorus = false;
      this.disableAfterEscape = false;
      this.escapeTimer.clear();
      this.useTimer.clear();
      this.swapTimer.clear();
   }

   public boolean isEating() {
      return this.eating;
   }

   @EventHandler
   private void onPlayerPreTick(LocalPlayerPreTickEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;

      if (this.eating && !player.isUsingItem()) {
         this.eating = false;
         this.restoreUseKey();
      }
      if (this.eating
         && player.isUsingItem()
         && this.isFood(player.getUseItem())
         && player.getUseItemRemainingTicks() <= 1) {
         // The bite ends this tick. Drop the synthetic key now so vanilla's
         // next keybind pass cannot chain a fresh bite from the held key.
         this.restoreUseKey();
      }
      if (this.continueUntilFull && (!this.isUntilFullEnabled() || !player.getFoodData().needsFood())) {
         this.continueUntilFull = false;
      }

      this.updateGapOverrideState();
      ClientContext.baritoneBridge.releasePause(this);

      if (ClientAccess.cnclientMinecraft.screen != null) {
         this.stopEating();
         return;
      }

      boolean usingChorus = player.isUsingItem() && player.getUseItem().is(Items.CHORUS_FRUIT);
      if (this.wasUsingChorus && !usingChorus) {
         this.escapeTimer.reset();
         if (this.disableAfterEscape) {
            this.disableAfterEscape = false;
            this.stopEating();
            this.disable();
            return;
         }
      }
      this.wasUsingChorus = usingChorus;

      if (this.gapOverrideEating) {
         this.handleGapOverride(player);
         return;
      }

      if (!player.isUsingItem() && this.shouldEscape()) {
         FoodCandidate chorus = this.findChorusFruit();
         if (chorus != null) {
            if (this.tryUseCandidate(chorus)) {
               this.disableAfterEscape = this.autoEscapeSetting.getValue() && this.autoDisableSetting.getValue();
               this.pauseBaritone(player);
            }
            return;
         }
      }

      FoodGoal goal = this.determineGoal(player);
      if (goal == null) {
         if (this.eating && player.isUsingItem() && this.isFood(player.getUseItem())) {
            // Never cancel a bite halfway through. Health regen, absorption
            // or a threshold tick can make the goal vanish mid-use; releasing
            // here re-selects the same food on the next tick and looks like a
            // swap loop that never eats.
            this.pauseBaritone(player);
            return;
         }
         this.stopEating();
         return;
      }

      if (player.isUsingItem() && this.isFood(player.getUseItem())) {
         // Already consuming something edible (possibly started manually);
         // let the consume animation finish instead of restarting it.
         this.eating = true;
         this.pauseBaritone(player);
         return;
      }

      if (!this.useTimer.hasElapsed(USE_RETRY_MILLIS)) {
         return;
      }

      FoodCandidate candidate = this.findFood(goal);
      if (candidate == null) {
         this.stopEating();
         return;
      }

      if (this.tryUseCandidate(candidate)) {
         if (goal.hungry()) {
            this.continueUntilFull = this.isUntilFullEnabled() && player.getFoodData().needsFood();
         }
         this.pauseBaritone(player);
      }
   }

   private FoodGoal determineGoal(LocalPlayer player) {
      int foodLevel = player.getFoodData().getFoodLevel();
      Integer hungerThreshold = this.hungerSetting.getValue();
      boolean hungry = this.continueUntilFull || (hungerThreshold >= 0 && foodLevel <= hungerThreshold);
      Integer healthThreshold = this.healthSetting.getValue();
      boolean lowHealth = healthThreshold > 0
         && EntityUtils.getPlayerHealthWithAbsorption() < healthThreshold;
      if (!hungry && !lowHealth) {
         return null;
      }
      return new FoodGoal(hungry, lowHealth);
   }

   private void handleGapOverride(LocalPlayer player) {
      if (player.isUsingItem()) {
         if (this.isUsingOffhandFood(player)) {
            this.eating = true;
            this.pauseBaritone(player);
         }
         return;
      }
      this.eating = false;
      if (!this.canConsume(player.getOffhandItem()) || !this.useTimer.hasElapsed(USE_RETRY_MILLIS)) {
         return;
      }
      this.useTimer.reset();
      if (this.startUsing(InteractionHand.OFF_HAND)) {
         this.pauseBaritone(player);
      }
   }

   private void updateGapOverrideState() {
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      boolean active = this.gapOverrideSetting.getValue()
         && ClientAccess.cnclientMinecraft.screen == null
         && (this.isUsingOffhandFood(player)
            || KeyUtils.isPhysicallyDown(ClientAccess.cnclientMinecraft.options.keyUse));
      if (active) {
         this.gapOverrideEating = true;
         this.continueUntilFull = false;
         return;
      }
      if (this.gapOverrideEating) {
         this.gapOverrideEating = false;
         this.releaseOffhandFood();
      }
   }

   private boolean isUsingOffhandFood(LocalPlayer player) {
      return player.isUsingItem()
         && player.getUsedItemHand() == InteractionHand.OFF_HAND
         && this.isFood(player.getUseItem());
   }

   private void pauseBaritone(LocalPlayer player) {
      if (this.pauseBaritoneSetting.getValue() && player.isUsingItem()) {
         ClientContext.baritoneBridge.requestPause(this);
      }
   }

   private FoodCandidate findFood(FoodGoal goal) {
      Inventory inventory = ClientAccess.cnclientMinecraft.player.getInventory();
      int selected = inventory.getSelectedSlot();
      FoodCandidate best = null;
      FoodCandidate available = null;

      for (int slot = 0; slot < 9; slot++) {
         FoodCandidate candidate = this.evaluateFood(inventory, slot, goal, selected);
         if (candidate == null) {
            continue;
         }
         if (this.isBetter(candidate, best)) {
            best = candidate;
         }
         if (this.isBetter(candidate, available)) {
            available = candidate;
         }
      }

      FoodCandidate offhand = this.evaluateFood(inventory, OFFHAND_SLOT, goal, selected);
      if (offhand != null) {
         if (this.isBetter(offhand, best)) {
            best = offhand;
         }
         if (this.isBetter(offhand, available)) {
            available = offhand;
         }
      }

      if (this.autoSwapSetting.getValue() && this.findFreeHotbarSlot(selected) != -1) {
         for (int slot = 9; slot < 36; slot++) {
            FoodCandidate candidate = this.evaluateFood(inventory, slot, goal, selected);
            if (candidate != null && this.isBetter(candidate, best)) {
               best = candidate;
            }
         }
      }

      if (best == null) {
         return null;
      }
      // A hotbar or offhand item can be consumed right now; a comparable
      // inventory item would cost a swap round trip, so eat the ready one.
      if (best.fromInventory() && available != null && this.acceptAvailable(available, best)) {
         return available;
      }
      return best;
   }

   private boolean acceptAvailable(FoodCandidate available, FoodCandidate best) {
      if (available.priority() != best.priority()) {
         return false;
      }
      if (best.score() > 0.0D) {
         return available.score() >= best.score() * AVAILABLE_SCORE_RATIO;
      }
      // With a zero-score sort (for example Health on normal food) compare the
      // actual hunger value so a ready snack does not replace a real meal.
      return available.nutrition() >= best.nutrition() - 2;
   }

   private FoodCandidate evaluateFood(Inventory inventory, int slot, FoodGoal goal, int selected) {
      ItemStack stack = inventory.getItem(slot);
      if (!this.canConsume(stack)) {
         return null;
      }
      FoodProperties foodProperties = stack.get(DataComponents.FOOD);
      if (foodProperties == null) {
         return null;
      }

      double priority;
      if (goal.lowHealth() && this.isHealthFood(stack)) {
         // A health emergency outranks hunger: eat the gap before the steak
         // even while both thresholds are crossed.
         priority = 2.0D;
      } else if (goal.hungry()) {
         // When hungry, real food beats always-edible items such as gapples;
         // otherwise hunger never fills and gapples are burned for nothing.
         priority = foodProperties.canAlwaysEat() ? 0.0D : 1.0D;
      } else {
         return null;
      }

      double score = this.sortSetting.getValue().score(stack, foodProperties);
      boolean fromInventory = slot >= 9 && slot < 36;
      return new FoodCandidate(slot, fromInventory, priority, score, foodProperties.nutrition(), slot == selected);
   }

   private boolean isBetter(FoodCandidate candidate, FoodCandidate current) {
      if (current == null) {
         return true;
      }
      if (candidate.priority() != current.priority()) {
         return candidate.priority() > current.priority();
      }
      if (candidate.score() != current.score()) {
         return candidate.score() > current.score();
      }
      if (candidate.nutrition() != current.nutrition()) {
         return candidate.nutrition() > current.nutrition();
      }
      if (candidate.fromInventory() != current.fromInventory()) {
         return !candidate.fromInventory();
      }
      if ((candidate.slot() == OFFHAND_SLOT) != (current.slot() == OFFHAND_SLOT)) {
         return candidate.slot() == OFFHAND_SLOT;
      }
      return candidate.selected() && !current.selected();
   }

   private FoodCandidate findChorusFruit() {
      Inventory inventory = ClientAccess.cnclientMinecraft.player.getInventory();
      int selected = inventory.getSelectedSlot();
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = inventory.getItem(slot);
         if (stack.is(Items.CHORUS_FRUIT) && this.canConsume(stack)) {
            return new FoodCandidate(slot, false, 1.0D, 0.0D, 0, slot == selected);
         }
      }
      ItemStack offhandStack = inventory.getItem(OFFHAND_SLOT);
      if (offhandStack.is(Items.CHORUS_FRUIT) && this.canConsume(offhandStack)) {
         return new FoodCandidate(OFFHAND_SLOT, false, 1.0D, 0.0D, 0, false);
      }
      if (this.autoSwapSetting.getValue()) {
         for (int slot = 9; slot < 36; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(Items.CHORUS_FRUIT) && this.canConsume(stack)) {
               return new FoodCandidate(slot, true, 1.0D, 0.0D, 0, false);
            }
         }
      }
      return null;
   }

   private boolean tryUseCandidate(FoodCandidate candidate) {
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      Inventory inventory = player.getInventory();
      if (candidate.slot() == OFFHAND_SLOT) {
         if (!this.canConsume(player.getOffhandItem())) {
            return false;
         }
         this.releaseActiveUse(player);
         return this.startUsing(InteractionHand.OFF_HAND);
      }
      if (!candidate.fromInventory()) {
         if (!this.canConsume(inventory.getItem(candidate.slot()))) {
            return false;
         }
         this.selectHotbar(candidate.slot());
         this.releaseActiveUse(player);
         return this.startUsing(InteractionHand.MAIN_HAND);
      }
      if (!this.autoSwapSetting.getValue() || !this.swapTimer.hasElapsed(SWAP_RETRY_MILLIS)) {
         return false;
      }

      int selected = inventory.getSelectedSlot();
      int containerSlot = InventoryUtils.toMenuSlot(candidate.slot());
      int freeHotbarSlot = this.findFreeHotbarSlot(selected);
      if (freeHotbarSlot == -1) {
         // Match the old swap behaviour: never replace the held item just to
         // eat. With no free hotbar slot the inventory item is skipped, which
         // also prevents the constant swap-back-and-forth loop.
         if (!this.shouldEscape()) {
            return false;
         }
         this.swapContainerSlotWithHotbar(containerSlot, selected);
         this.swapTimer.reset();
         this.releaseActiveUse(player);
         return this.startUsing(InteractionHand.MAIN_HAND);
      }

      this.swapContainerSlotWithHotbar(containerSlot, freeHotbarSlot);
      this.selectHotbar(freeHotbarSlot);
      this.swapTimer.reset();
      // Container clicks are applied to the local menu immediately, so the
      // food is already in the hotbar. Use it in the same tick; otherwise
      // the module idles with eating=false and other modules can steal the
      // slot, which turns into an endless swap fight.
      this.releaseActiveUse(player);
      return this.startUsing(InteractionHand.MAIN_HAND);
   }

   private void releaseActiveUse(LocalPlayer player) {
      // Only drop the current use when the bite is actually starting. The old
      // call site released the held shield/bow/block before the swap timer
      // check, so a cooling-down swap cancelled the use every tick without
      // ever producing a bite.
      if (player.isUsingItem()) {
         ClientAccess.cnclientMinecraft.gameMode.releaseUsingItem(player);
      }
   }

   private int findFreeHotbarSlot(int selected) {
      Inventory inventory = ClientAccess.cnclientMinecraft.player.getInventory();
      if (inventory.getItem(selected).isEmpty()) {
         return selected;
      }
      for (int slot = 0; slot < 9; slot++) {
         if (slot != selected && inventory.getItem(slot).isEmpty()) {
            return slot;
         }
      }
      return -1;
   }

   private void selectHotbar(int slot) {
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      int selected = player.getInventory().getSelectedSlot();
      if (selected == slot) {
         return;
      }
      if (this.eatingHotbarSlot == -1 || selected != this.eatingHotbarSlot) {
         // A manual slot change between two bites becomes the new restore
         // target; otherwise SwapBack would jump to a slot the player left.
         this.previousSelectedSlot = selected;
      }
      this.eatingHotbarSlot = slot;
      InventoryUtils.selectHotbarSlotForPlacement(slot);
   }

   private boolean startUsing(InteractionHand hand) {
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (player.isUsingItem() || !this.canConsume(player.getItemInHand(hand))) {
         return false;
      }
      InteractionResult result = ClientAccess.cnclientMinecraft.gameMode.useItem(player, hand);
      this.useTimer.reset();
      if (result.consumesAction() && player.isUsingItem()) {
         this.eating = true;
         this.holdUseKey();
         return true;
      }
      return false;
   }

   private void holdUseKey() {
      // Vanilla's handleKeybinds releases the bite on the next tick when the
      // use key is up. A module-started bite must therefore hold the key, or
      // the use restarts every tick and the food is never consumed.
      ClientAccess.cnclientMinecraft.options.keyUse.setDown(true);
      // Drop the synthetic click so restoring the key never starts a stray
      // use of whatever happens to be in the hand.
      ClientAccess.cnclientMinecraft.options.keyUse.consumeClick();
   }

   private void restoreUseKey() {
      ClientAccess.cnclientMinecraft.options.keyUse.setDown(
         KeyUtils.isPhysicallyDown(ClientAccess.cnclientMinecraft.options.keyUse)
      );
   }

   private void stopEating() {
      this.releaseOwnedUse();
      this.eating = false;
      this.continueUntilFull = false;
      this.restoreSelectionAndSwap();
   }

   private void releaseOwnedUse() {
      this.restoreUseKey();
      if (this.isWorldUnavailable()) {
         return;
      }
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (this.eating && player.isUsingItem() && this.isFood(player.getUseItem())) {
         ClientAccess.cnclientMinecraft.gameMode.releaseUsingItem(player);
      }
   }

   private void releaseOffhandFood() {
      if (this.isWorldUnavailable()) {
         return;
      }
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (player.isUsingItem()
         && player.getUsedItemHand() == InteractionHand.OFF_HAND
         && this.isFood(player.getUseItem())) {
         ClientAccess.cnclientMinecraft.gameMode.releaseUsingItem(player);
      }
   }

   private void restoreSelectionAndSwap() {
      if (this.isWorldUnavailable() || ClientAccess.cnclientMinecraft.screen != null) {
         this.clearSwapState();
         return;
      }
      if (!this.swapBackSetting.getValue()) {
         this.clearSwapState();
         return;
      }

      int selected = ClientAccess.cnclientMinecraft.player.getInventory().getSelectedSlot();
      if (this.eatingHotbarSlot != -1
         && selected == this.eatingHotbarSlot
         && this.previousSelectedSlot != -1) {
         InventoryUtils.selectHotbarSlotForPlacement(this.previousSelectedSlot);
      }
      this.clearSwapState();
   }

   private void clearSwapState() {
      this.previousSelectedSlot = -1;
      this.eatingHotbarSlot = -1;
   }

   private void swapContainerSlotWithHotbar(int containerSlot, int hotbarSlot) {
      MultiPlayerGameMode gameMode = ClientAccess.cnclientMinecraft.gameMode;
      int containerId = ClientAccess.cnclientMinecraft.player.containerMenu.containerId;
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      gameMode.handleContainerInput(containerId, containerSlot, hotbarSlot, ContainerInput.SWAP, player);
   }

   private boolean canConsume(ItemStack stack) {
      FoodProperties foodProperties = stack.get(DataComponents.FOOD);
      if (foodProperties == null) {
         return false;
      }
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      // Use the vanilla gate so creative mode behaves like a real bite.
      if (!player.canEat(foodProperties.canAlwaysEat())) {
         return false;
      }
      if (stack.is(Items.CHORUS_FRUIT)) {
         // Chorus is the escape item, not a meal: it is never gated by the
         // food whitelist, but an explicit blacklist still vetoes it.
         return this.shouldEscape() && !this.isBlacklisted(stack);
      }
      if (!ListFilterMode.matches(this.modeSetting.getValue(), stack.getItem(), this.itemsSetting.getValue())) {
         return false;
      }
      // Rotten flesh, spider eyes, pufferfish, chicken and poisonous potatoes
      // all hide a debuff in their consume effects. With Mode=Any the old
      // check ate them; an explicit whitelist is the only opt-in.
      if (this.hasHarmfulConsumeEffect(stack) && !this.isExplicitlyWhitelisted(stack)) {
         return false;
      }
      return true;
   }

   private boolean isBlacklisted(ItemStack stack) {
      return this.modeSetting.getValue() == ListFilterMode.BLACKLIST
         && this.itemsSetting.getValue().contains(stack.getItem());
   }

   private boolean isExplicitlyWhitelisted(ItemStack stack) {
      return this.modeSetting.getValue() == ListFilterMode.WHITELIST
         && this.itemsSetting.getValue().contains(stack.getItem());
   }

   private boolean hasHarmfulConsumeEffect(ItemStack stack) {
      Consumable consumable = stack.get(DataComponents.CONSUMABLE);
      if (consumable != null) {
         for (ConsumeEffect consumeEffect : consumable.onConsumeEffects()) {
            if (consumeEffect instanceof ApplyStatusEffectsConsumeEffect statusEffects) {
               for (MobEffectInstance effect : statusEffects.effects()) {
                  if (!effect.getEffect().value().isBeneficial()) {
                     return true;
                  }
               }
            }
         }
      }
      SuspiciousStewEffects stewEffects = stack.get(DataComponents.SUSPICIOUS_STEW_EFFECTS);
      if (stewEffects != null) {
         for (Entry stewEffect : stewEffects.effects()) {
            if (!stewEffect.effect().value().isBeneficial()) {
               return true;
            }
         }
      }
      return false;
   }

   private boolean isFood(ItemStack stack) {
      return stack.has(DataComponents.FOOD);
   }

   private boolean isHealthFood(ItemStack stack) {
      Consumable consumable = stack.get(DataComponents.CONSUMABLE);
      if (consumable == null) {
         return false;
      }
      for (ConsumeEffect consumeEffect : consumable.onConsumeEffects()) {
         if (consumeEffect instanceof ApplyStatusEffectsConsumeEffect statusEffects) {
            for (MobEffectInstance effect : statusEffects.effects()) {
               Holder<MobEffect> effectType = effect.getEffect();
               if (effectType.is(MobEffects.REGENERATION)
                  || effectType.is(MobEffects.ABSORPTION)
                  || effectType.is(MobEffects.INSTANT_HEALTH)) {
                  return true;
               }
            }
         }
      }
      return false;
   }

   private boolean shouldEscape() {
      if (!this.autoEscapeSetting.getValue() || !this.escapeTimer.hasElapsed(ESCAPE_COOLDOWN_MILLIS)) {
         return false;
      }
      int healthThreshold = this.healthSetting.getValue();
      if (healthThreshold <= 0 || EntityUtils.getPlayerHealthWithAbsorption() > healthThreshold) {
         return false;
      }
      LocalPlayer localPlayer = ClientAccess.cnclientMinecraft.player;
      if (!localPlayer.isAlive() || localPlayer.isSpectator()) {
         return false;
      }
      ClientLevel level = ClientAccess.cnclientMinecraft.level;
      SocialRegistry socialRegistry = ClientContext.socialRegistry;
      for (Player candidatePlayer : level.players()) {
         if (candidatePlayer == localPlayer
            || candidatePlayer.isSpectator()
            || !candidatePlayer.isAlive()
            || localPlayer.isAlliedTo(candidatePlayer)
            || socialRegistry.isFriendPlayer(candidatePlayer)) {
            continue;
         }
         if (candidatePlayer.distanceToSqr(localPlayer) <= ESCAPE_RADIUS_SQUARED) {
            return true;
         }
      }
      return false;
   }

   private boolean isUntilFullEnabled() {
      return this.untilFullSetting.getValue() && this.untilFullSetting.isVisible();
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
      this.autoSwapSetting = this.add(new BooleanSetting("AutoSwap", true).markVisibilityDependency());
      AutoEatModule.SortChoice defaultSort = AutoEatModule.SortChoice.SATURATION;
      this.sortSetting = this.add(new EnumSetting<>("Sort", defaultSort).dependsOn(this.autoSwapSetting));
      this.swapBackSetting = this.add(new BooleanSetting("SwapBack", false).dependsOn(this.autoSwapSetting));
      this.autoEscapeSetting = this.add(new BooleanSetting("AutoEscape", false).markVisibilityDependency());
      this.autoDisableSetting = this.add(new BooleanSetting("AutoDisable", false).dependsOn(this.autoEscapeSetting));
      this.untilFullSetting.addVisibilityPredicate(ignored -> !this.hungerSetting.isAtMinimum());
      this.pauseBaritoneSetting.hideWithoutBaritone();
   }

   private record FoodGoal(boolean hungry, boolean lowHealth) {
   }

   private record FoodCandidate(
      int slot,
      boolean fromInventory,
      double priority,
      double score,
      int nutrition,
      boolean selected
   ) {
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
