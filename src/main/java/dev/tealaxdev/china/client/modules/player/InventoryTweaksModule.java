package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.InputPressEvent;
import dev.tealaxdev.china.client.events.MinecraftRunTickEvent;
import dev.tealaxdev.china.client.events.ScreenChangeEvent;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;

import dev.tealaxdev.china.mixin.AbstractContainerScreenAccessor;
import dev.tealaxdev.china.mixin.KeyMappingAccessor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.Type;
import net.minecraft.world.item.ItemStack;

public class InventoryTweaksModule extends Module {
   private final Setting<Boolean> lockSlotSetting;
   private final ElapsedTimer dropTimer = new ElapsedTimer();
   public final Setting<Boolean> fastMoveSetting;
   private final Setting<Boolean> onlyContainerSetting;
   private final Setting<Boolean> spamSetting;
   public final Setting<Boolean> fastArmorSetting;
   public final Setting<Boolean> bundleTweaksSetting;
   // MultiPlayerGameModeInteractionMixin reads this field by name to gate the
   // Shift + right click quick-move into the crafting storage slots. Keep the
   // field name and type in sync with that mixin.
   public final Setting<Boolean> xCarryTweaksSetting;
   private final Setting<Boolean> noOffhandSwapSetting;
   private int lastQuickMovedSlotId = -1;

   @EventHandler
   private void onSwapOffhandKey(InputPressEvent event) {
      if (!this.noOffhandSwapSetting.getValue() || this.isWorldUnavailable() || event.isMouse()) return;
      if (ClientAccess.mc().screen != null) return;
      var swapKey = ((KeyMappingAccessor)ClientAccess.mc().options.keySwapOffhand).getKey();
      if (swapKey.getValue() != event.getCode()) return;
      event.cancel();
   }

   @EventHandler
   private void onDropKey(InputPressEvent event) {
      if (!this.lockSlotSetting.getValue() || this.isWorldUnavailable() || event.isMouse()) return;
      var dropKey = ((KeyMappingAccessor)ClientAccess.mc().options.keyDrop).getKey();
      if (dropKey.getValue() != event.getCode() || ClientAccess.mc().screen != null) return;
      if (ClientAccess.mc().player.getMainHandItem().getMaxStackSize() != 1 || !this.dropTimer.hasElapsed(300L)) return;
      this.dropTimer.reset();
      event.cancel();
   }

   private int getClickSlotId(Slot slot) {
      if (ClientAccess.mc().screen instanceof CreativeModeInventoryScreen) {
         // selectedTab is null until the creative screen has been constructed
         // at least once; reading it in any other container screen NPE'd.
         CreativeModeTab selectedTab = CreativeModeInventoryScreen.selectedTab;
         if (selectedTab != null && Type.INVENTORY == selectedTab.getType()) {
            return slot.getContainerSlot();
         }
      }
      return slot.index;
   }

   public boolean shouldSwapBundleClickButton(Slot slot, int mouseButton) {
      if (!this.isToggled()) {
         return false;
      }
      Boolean bundleTweaksEnabled = this.bundleTweaksSetting.getValue();
      if (!bundleTweaksEnabled || (mouseButton != 1 && mouseButton != 0) || slot == null) {
         return false;
      }
      ItemStack carriedStack = ClientAccess.mc().player.containerMenu.getCarried();
      TagKey bundleTag = ItemTags.BUNDLES;
      if (carriedStack.is(bundleTag)) {
         ItemStack targetStack = slot.getItem();
         if (!targetStack.isEmpty()) {
            return true;
         }
      }
      if (!carriedStack.isEmpty()) {
         ItemStack targetBundleStack = slot.getItem();
         TagKey targetBundleTag = ItemTags.BUNDLES;
         return targetBundleStack.is(targetBundleTag);
      }
      return false;
   }

   @EventHandler
   private void onScreenChange(ScreenChangeEvent.AfterInit event) {
      // Slot ids are relative to the open menu: without this reset, a slot
      // quick-moved in one container stayed blocked in the next one until a
      // different slot was hovered.
      this.lastQuickMovedSlotId = -1;
   }

   @EventHandler
   private void onMinecraftRunTickEvent(MinecraftRunTickEvent unusedEvent) {
      Boolean fastMoveEnabled = this.fastMoveSetting.getValue();
      if (!fastMoveEnabled
         || ClientAccess.mc().player == null
         || !(ClientAccess.mc().screen instanceof AbstractContainerScreen)) {
         return;
      }
      if ((this.onlyContainerSetting.getValue()) && !(ClientAccess.mc().screen instanceof ContainerScreen)
         && !(ClientAccess.mc().screen instanceof ShulkerBoxScreen)) {
         return;
      }
      ItemStack carriedStack = ClientAccess.mc().player.containerMenu.getCarried();
      if (!carriedStack.isEmpty()) {
         return;
      }
      Slot focusedSlot = ((AbstractContainerScreenAccessor)ClientAccess.mc().screen).cnclient$getFocusedSlot();
      if (focusedSlot == null) {
         return;
      }
      if (focusedSlot.getItem().isEmpty()) {
         return;
      }
      Boolean spamEnabled = this.spamSetting.getValue();
      if (!spamEnabled) {
         if (this.getClickSlotId(focusedSlot) == this.lastQuickMovedSlotId) {
            return;
         }
      }
      byte mouseButton = -1;
      byte queriedMouseButton = 0;
      if (KeyUtils.isPhysicalMouseButtonDown(queriedMouseButton)) {
         mouseButton = 0;
      }
      if (KeyUtils.isPhysicalKeyDown(340) && mouseButton != -1) {
         MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
         int containerId = ClientAccess.mc().player.containerMenu.containerId;
         int clickedSlotId = this.getClickSlotId(focusedSlot);
//#if MC_1_21_11
         ClickType clickType = ClickType.QUICK_MOVE;
//#else
         ContainerInput clickType = ContainerInput.QUICK_MOVE;
//#endif
         LocalPlayer clickPlayer = ClientAccess.mc().player;
//#if MC_1_21_11
         gameMode.handleInventoryMouseClick(containerId, clickedSlotId, mouseButton, clickType, clickPlayer);
//#else
         gameMode.handleContainerInput(containerId, clickedSlotId, mouseButton, clickType, clickPlayer);
//#endif
         this.lastQuickMovedSlotId = this.getClickSlotId(focusedSlot);
      }
   }

   public InventoryTweaksModule() {
      super("InventoryTweaks", "Modifies your inventory actions.", ModuleCategory.PLAYER, new String[0]);
      this.lockSlotSetting = this.add(new BooleanSetting("LockSlot", false));
      BooleanSetting fastMoveOption = new BooleanSetting("FastMove", true);
      fastMoveOption.markVisibilityDependency();
      this.fastMoveSetting = this.add(fastMoveOption);
      this.onlyContainerSetting = this.add(new BooleanSetting("OnlyContainer", false).dependsOn(this.fastMoveSetting));
      this.spamSetting = this.add(new BooleanSetting("Spam", false).dependsOn(this.fastMoveSetting));
      this.fastArmorSetting = this.add(new BooleanSetting("FastArmor", false));
      this.bundleTweaksSetting = this.add(new BooleanSetting("BundleTweaks", false));
      this.xCarryTweaksSetting = this.add(new BooleanSetting("XCarryTweaks", true));
      this.noOffhandSwapSetting = this.add(new BooleanSetting("NoOffhandSwap", false));
   }

   @Override
   public void onDisable() {
      this.lastQuickMovedSlotId = -1;
      this.dropTimer.reset();
   }

}

