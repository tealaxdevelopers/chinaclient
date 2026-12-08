package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.MinecraftRunTickEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeUseItemOnEvent;
import dev.tealaxdev.china.client.utils.inventory.ItemUtils;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.player.AutoEatModule;
import dev.tealaxdev.china.client.modules.player.NoInteractModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import java.util.function.Predicate;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class MainhandModule extends Module implements LethalDamageTracker.LethalCheckPolicy {
   private static NoInteractModule noInteractModule;
   private static AutoCrystalModule autoCrystalModule;
   private static AutoEatModule autoEatModule;
   private static AutoExpModule autoExpModule;
   private static OffhandModule offhandModule;

   private static NoInteractModule getNoInteract() {
      if (noInteractModule == null) {
         noInteractModule = ClientContext.getModule(NoInteractModule.class);
      }
      return noInteractModule;
   }

   private static AutoCrystalModule getAutoCrystal() {
      if (autoCrystalModule == null) {
         autoCrystalModule = ClientContext.getModule(AutoCrystalModule.class);
      }
      return autoCrystalModule;
   }

   private static AutoEatModule getAutoEat() {
      if (autoEatModule == null) {
         autoEatModule = ClientContext.getModule(AutoEatModule.class);
      }
      return autoEatModule;
   }

   private static AutoExpModule getAutoExp() {
      if (autoExpModule == null) {
         autoExpModule = ClientContext.getModule(AutoExpModule.class);
      }
      return autoExpModule;
   }

   private static OffhandModule getOffhand() {
      if (offhandModule == null) {
         offhandModule = ClientContext.getModule(OffhandModule.class);
      }
      return offhandModule;
   }
   private Setting<SlotChoice> slotSetting;
   private final Setting<MainhandItemChoice> itemSetting;
   final Setting<Integer> delaySetting;
   private final Setting<Float> safeSetting;
   private final Setting<Boolean> autoSelectSetting;
   private final Setting<Integer> autoSelectDelaySetting;
   private final Setting<Boolean> lethalSetting;
   private final Setting<Float> healthSetting;
   private final Setting<Boolean> gappleBindSetting;
   private final Setting<Boolean> fallbackSetting;
   private final Setting<Boolean> crappleSetting;
   private final Setting<Boolean> hotbarSetting;
   private final Setting<Boolean> weaponSetting;
   private final Setting<Boolean> totemSetting;
   private final ElapsedTimer replacementTimer;
   private final ElapsedTimer autoSelectTimer;
   private final ElapsedTimer interactionCooldownTimer;
   private boolean tickReady;
   private int previousReplacementSlot;
   private boolean temporaryHotbarSelection;
   private int previousSelectedHotbarSlot;
   private final LethalDamageTracker lethalDamageTracker;

   @Override
   public String getInfo() {
      int itemCount = ClientAccess.cnclientMinecraft.player.getInventory().getNonEquipmentItems().stream().filter(stack -> {
         Item stackItem = stack.getItem();
         return stackItem == getDesiredItem();
      }).mapToInt(ItemStack::getCount).sum();
      return String.valueOf(itemCount);
   }

   @Override
   public void onEnable() {
      this.previousSelectedHotbarSlot = this.previousReplacementSlot = -1;
   }

   @Override
   public void onDisable() {
      // A temporary gapple selection is restored by the tick handler while the
      // module is enabled. If it is disabled mid-selection, restore it here so
      // the player is not left holding the gapple and the original slot is not
      // lost when onEnable() resets previousSelectedHotbarSlot to -1.
      if (this.temporaryHotbarSelection) {
         this.temporaryHotbarSelection = false;
         int originalSlot = this.previousSelectedHotbarSlot;
         this.previousSelectedHotbarSlot = -1;
         if (originalSlot >= 0 && originalSlot < 9 && !this.isWorldUnavailable()) {
            InventoryUtils.selectHotbarSlotForPlacement(originalSlot);
         }
      }
      this.previousReplacementSlot = -1;
   }

   private boolean shouldTemporarilySelectGapple() {
      ItemStack mainhandStack = ClientAccess.cnclientMinecraft.player.getMainHandItem();

      OffhandModule off = getOffhand();
      if (off != null && off.isToggled()) {
         if (off.isGappleBindSafeInBlocks()) {
            Item heldItem = mainhandStack.getItem();
            if (off.canUseGappleBind(heldItem)) {
               return false;
            }
         }
      }
      if (!canUseGappleBind()) {
         return false;
      }
      TagKey swords = ItemTags.SWORDS;
      if (mainhandStack.is(swords) || mainhandStack.is(Items.MACE)) {
         if (this.weaponSetting.getValue()) {
            return true;
         }
      }
      Item totem = Items.TOTEM_OF_UNDYING;
      if (mainhandStack.is(totem)) {
         if (this.totemSetting.getValue()) {
            return true;
         }
      }
      return this.temporaryHotbarSelection;
   }

   public int getConfiguredHotbarSlot() {
      return this.slotSetting.getValue().getHotbarIndex();
   }

   private boolean canUseGappleBind() {
      HitResult hitResult = ClientAccess.cnclientMinecraft.hitResult;
      if (WorldUtils.isInteractive(hitResult)) {
         if (ClientAccess.cnclientMinecraft.player != null && !ClientAccess.cnclientMinecraft.player.isShiftKeyDown()) {
            NoInteractModule ni = getNoInteract();
            if (ni == null || !ni.isToggled()) {
               if (!ClientAccess.cnclientMinecraft.player.isUsingItem()) return false;

               if (ClientAccess.cnclientMinecraft.player.getUsedItemHand() != InteractionHand.MAIN_HAND) return false;

               if (!ItemUtils.isFood(ClientAccess.cnclientMinecraft.player.getMainHandItem())) return false;
            }
         }
      }
      KeyMapping useKey = ClientAccess.cnclientMinecraft.options.keyUse;
      if (!useKey.isDown()) return false;
      float health = EntityUtils.getPlayerHealthWithAbsorption();
      Float safeHealth = this.safeSetting.getValue();
      return health >= safeHealth;
   }

   private void autoSelectTotem() {
      if (this.autoSelectSetting.getValue()) {
         if (getConfiguredHotbarSlot() < 0) {
            return;
         }
         ItemStack configuredStack = ClientAccess.cnclientMinecraft.player.getInventory().getItem(getConfiguredHotbarSlot());
         Item configuredItem = configuredStack.getItem();
         if (configuredItem == Items.TOTEM_OF_UNDYING) {
            if (ClientAccess.cnclientMinecraft.player.isUsingItem()) {
               if (ClientAccess.cnclientMinecraft.player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
                  return;
               }
            }

            if (!this.lethalDamageTracker.shouldHoldTotem()) {
               float health = EntityUtils.getPlayerHealthWithAbsorption();
               Float requiredHealth = this.healthSetting.getValue();
               if (!(health <= requiredHealth)) {
                  return;
               }
            }
            ElapsedTimer selectTimer = this.autoSelectTimer;

            long delayMillis = (this.autoSelectDelaySetting.getValue()).intValue();
            if (selectTimer.hasElapsedAndReset(delayMillis)) {
               InventoryUtils.selectHotbarSlotForPlacement(getConfiguredHotbarSlot());
            }
         }
      }
   }

   private Item getGappleItem() {
      return this.crappleSetting.getValue() ? Items.GOLDEN_APPLE : Items.ENCHANTED_GOLDEN_APPLE;
   }

   private Item getDesiredItem() {
      if (this.itemSetting.getValue() == MainhandItemChoice.Crystal) {
         return Items.END_CRYSTAL;
      }
      int selectedSlot = ClientAccess.cnclientMinecraft.player.getInventory().getSelectedSlot();
      if (selectedSlot == getConfiguredHotbarSlot()) {
         if (this.gappleBindSetting.getValue()) {
            if (canStartGappleBind()) {
               if (canUseGappleBind()) {
                  return getGappleItem();
               }
            }
         }
      }

      if (this.gappleBindSetting.getValue()) {
         if (this.fallbackSetting.getValue()) {
            if (!hasTotemAvailable()) {
               return getGappleItem();
            }
         }
      }
      return Items.TOTEM_OF_UNDYING;
   }

   private boolean hasTotemAvailable() {
      if (getConfiguredHotbarSlot() < 0) {
         return false;
      }
      ItemStack configuredStack = ClientAccess.cnclientMinecraft.player.getInventory().getItem(getConfiguredHotbarSlot());
      Item totem = Items.TOTEM_OF_UNDYING;
      if (configuredStack.is(totem)) {
         return true;
      }
      int totemSlot = InventoryUtils.findInventorySlot((Predicate<ItemStack>)stack -> {
         Item searchedTotem = Items.TOTEM_OF_UNDYING;
         return stack.is(searchedTotem);
      }, true);
      return totemSlot != -1;
   }

   private void selectGappleTemporarily() {
      if (!ClientAccess.cnclientMinecraft.player.isUsingItem()) {
         if (!ClientAccess.cnclientMinecraft.player.getMainHandItem().is(getGappleItem())) {
            int gappleSlot = InventoryUtils.findHotbarSlot(getGappleItem());
            if (gappleSlot < 0) {
               // No gapple to hold: selecting slot -1 is a no-op, but setting the
               // flag would make the tick handler return early forever and stop
               // totem replacement. Leave the flag unchanged so normal flow resumes.
               return;
            }
            this.previousSelectedHotbarSlot = InventoryUtils.getSelectedSlot();
            InventoryUtils.selectHotbarSlotForPlacement(gappleSlot);
            this.temporaryHotbarSelection = true;
            return;
         }
      }
   }

   private boolean canStartGappleBind() {
      ItemStack mainhandStack = ClientAccess.cnclientMinecraft.player.getMainHandItem();

      if (ItemUtils.isFood(ClientAccess.cnclientMinecraft.player.getOffhandItem())) {
         return false;
      }
      Item totem = Items.TOTEM_OF_UNDYING;
      if (!mainhandStack.is(totem)) {
         if (!mainhandStack.is(getGappleItem())) {
            return false;
         }
      }
      return true;
   }

   @EventHandler(priority = 100)
   private void onMinecraftRunTickEvent(MinecraftRunTickEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      this.tickReady = event.hasPendingTicks();

      this.lethalDamageTracker.update();
      if (ClientAccess.cnclientMinecraft.player.containerMenu != ClientAccess.cnclientMinecraft.player.inventoryMenu) {
         return;
      }

      AutoCrystalModule ac = getAutoCrystal();
      if (ac != null && ac.isToggled()) {
         if (ac.forceSuicideSetting != null && ac.forceSuicideSetting.getValue()) {
            return;
         }
      }

      AutoEatModule ae = getAutoEat();
      if (ae != null && ae.isToggled()) {
         if (ae.isEating()) {
            return;
         }
      }

      AutoExpModule ax = getAutoExp();
      if (ax != null && ax.isToggled()) {
         if (ax.isActive()) {
            return;
         }
      }

      if (this.hotbarSetting.getValue() && this.tickReady) {
         if (shouldTemporarilySelectGapple()) {
            selectGappleTemporarily();
            return;
         }
         if (this.temporaryHotbarSelection) {
            InventoryUtils.selectHotbarSlotForPlacement(this.previousSelectedHotbarSlot);
            this.temporaryHotbarSelection = false;
            return;
         }
      }
      if (getConfiguredHotbarSlot() < 0) {
         return;
      }
      if (this.tickReady) {
         autoSelectTotem();
      }
      Item desiredItem = getDesiredItem();

      ItemStack configuredStack = ClientAccess.cnclientMinecraft.player.getInventory().getItem(getConfiguredHotbarSlot());
      if (desiredItem != configuredStack.getItem()) {
         replaceConfiguredSlot(desiredItem);
      }
   }

   @EventHandler
   private void onMultiPlayerGameModeUseItemOnEvent(MultiPlayerGameModeUseItemOnEvent event) {
      BlockHitResult hitResult = event.getHitResult();
      if (!WorldUtils.isInteractive(hitResult)) {
         return;
      }

      if (ClientAccess.cnclientMinecraft.player != null && ClientAccess.cnclientMinecraft.player.isShiftKeyDown()) {
         return;
      }

      NoInteractModule ni = getNoInteract();
      if ((ni == null || !ni.isToggled()) && !event.isCancelled()) {
         this.interactionCooldownTimer.reset();
      }
   }

   private void replaceConfiguredSlot(Item desiredItem) {
      int replacementSlot = InventoryUtils.findInventorySlot((Predicate<ItemStack>)stack -> {
         return stack.is(desiredItem);
      }, true);
      if (replacementSlot < 9) {
         replacementSlot = InventoryUtils.toMenuSlot(replacementSlot);
      }
      if (this.previousReplacementSlot != -1) {
         ItemStack previousStack = ClientAccess.cnclientMinecraft.player.getInventory().getItem(this.previousReplacementSlot);
         if (previousStack.is(desiredItem) && replacementSlot != -1) {
            replacementSlot = this.previousReplacementSlot;
         }
      }
      if (replacementSlot != -1) {
         NonNullList menuSlots = ClientAccess.cnclientMinecraft.player.containerMenu.slots;
         if (replacementSlot < menuSlots.size()) {
            AbstractContainerMenu menu = ClientAccess.cnclientMinecraft.player.containerMenu;
            Slot slot = menu.getSlot(replacementSlot);
            ItemStack replacementStack = slot.getItem();
            if (!replacementStack.has(DataComponents.FOOD) || this.tickReady) {
               ElapsedTimer swapTimer = this.replacementTimer;

               long delayMillis = (this.delaySetting.getValue()).intValue();
               if (swapTimer.hasElapsedAndReset(delayMillis)) {
                  if (this.interactionCooldownTimer.hasElapsed(200L)) {
                     int configuredSlot = getConfiguredHotbarSlot();
                     InventoryUtils.swapWithHotbarSlot(replacementSlot, configuredSlot);

                     ClientContext.inventoryStateManager.close();
                     this.previousReplacementSlot = replacementSlot;
                  }
               }
               KeyMapping useKey = ClientAccess.cnclientMinecraft.options.keyUse;
               if (KeyUtils.isPhysicallyDown(useKey) && replacementStack.has(DataComponents.FOOD)) {
                  LocalPlayer playerForUse = ClientAccess.cnclientMinecraft.player;
                  // The gapple was swapped into the configured hotbar slot above, so
                  // use whichever hand actually holds it instead of assuming offhand.
                  InteractionHand foodHand;
                  if (playerForUse.getMainHandItem().is(replacementStack.getItem())) {
                     foodHand = InteractionHand.MAIN_HAND;
                  } else if (playerForUse.getOffhandItem().is(replacementStack.getItem())) {
                     foodHand = InteractionHand.OFF_HAND;
                  } else {
                     foodHand = null;
                  }

                  if (foodHand != null) {
                     if (playerForUse.isUsingItem()) {
                        if (playerForUse.getUsedItemHand() == foodHand) {
                           playerForUse.releaseUsingItem();
                        }
                     }

                     MultiPlayerGameMode gameModeForUse = ClientAccess.cnclientMinecraft.gameMode;
                     gameModeForUse.useItem(playerForUse, foodHand);
                  }
               }
            }
         }
      }
   }

   @Override
   public boolean isLethalCheckEnabled() {
      if (!this.lethalSetting.getValue()) {
         return false;
      }

      return this.autoSelectSetting.getValue();
   }

   public static void bindModuleConnections(ModuleRegistry registry) {
      noInteractModule = (NoInteractModule)registry.getModule(
         NoInteractModule.class
      );
      autoCrystalModule = (AutoCrystalModule)registry.getModule(
         AutoCrystalModule.class
      );
      autoEatModule = (AutoEatModule)registry.getModule(
         AutoEatModule.class
      );
      autoExpModule = (AutoExpModule)registry.getModule(
         AutoExpModule.class
      );
      offhandModule = (OffhandModule)registry.getModule(
         OffhandModule.class
      );
   }

   public MainhandModule() {
      super("Mainhand", "Auto totem for main hand.", ModuleCategory.COMBAT, new String[0]);
      this.itemSetting = this.add(new EnumSetting<>("Item", MainhandItemChoice.Totem));
      this.slotSetting = this.add(new EnumSetting<>("Slot", SlotChoice.Slot1));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 25, 0, 500).withUnit("ms"));
      this.safeSetting = this.add(new NumberSetting<>("Safe", 8.0F, 0.0F, 36.0F).withUnit("hp"));
      Setting<Boolean> autoSelectOption = this.add(new BooleanSetting("AutoSelect", false).markVisibilityDependency());
      this.autoSelectSetting = autoSelectOption;
      this.autoSelectDelaySetting = this.add(new NumberSetting<>("Delay", 25, 0, 500).withUnit("ms").dependsOn(autoSelectOption));
      this.lethalSetting = this.add(new BooleanSetting("Lethal", true).dependsOn(autoSelectOption));
      this.healthSetting = this.add(new NumberSetting<>("Health", 8.0F, 0.0F, 36.0F).withUnit("hp").dependsOn(autoSelectOption));
      Setting<Boolean> gappleBindOption = this.add(new BooleanSetting("GappleBind", true).markVisibilityDependency());
      this.gappleBindSetting = gappleBindOption;
      this.fallbackSetting = this.add(new BooleanSetting("Fallback", true).dependsOn(gappleBindOption));
      this.crappleSetting = this.add(new BooleanSetting("Crapple", false).dependsOn(gappleBindOption));
      Setting<Boolean> hotbarOption = this.add(new BooleanSetting("Hotbar", false).markVisibilityDependency());
      this.hotbarSetting = hotbarOption;
      this.weaponSetting = this.add(new BooleanSetting("Weapon", false).dependsOn(hotbarOption));
      this.totemSetting = this.add(new BooleanSetting("Totem", false).dependsOn(hotbarOption));
      this.replacementTimer = new ElapsedTimer();
      this.autoSelectTimer = new ElapsedTimer();
      this.interactionCooldownTimer = new ElapsedTimer();
      this.lethalDamageTracker = new LethalDamageTracker(this);
      this.autoSelectDelaySetting.setConfigName("SwapDelay");
   }

   private enum MainhandItemChoice implements NamedEntry {
      Totem("Totem"),
      Crystal("Crystal");

      private final String displayName;

      MainhandItemChoice(String displayName) {
         this.displayName = displayName;
      }

      @Override
      public String getName() {
         return this.displayName;
      }
   }

   private enum SlotChoice implements NamedEntry {
      None("None", -1),
      Slot1("1", 0),
      Slot2("2", 1),
      Slot3("3", 2),
      Slot4("4", 3),
      Slot5("5", 4),
      Slot6("6", 5),
      Slot7("7", 6),
      Slot8("8", 7),
      Slot9("9", 8);

      private final String displayName;
      private final int hotbarIndex;

      SlotChoice(String displayName, int hotbarIndex) {
         this.displayName = displayName;
         this.hotbarIndex = hotbarIndex;
      }

      public int getHotbarIndex() {
         return this.hotbarIndex;
      }

      @Override
      public String getName() {
         return this.displayName;
      }
   }
}
