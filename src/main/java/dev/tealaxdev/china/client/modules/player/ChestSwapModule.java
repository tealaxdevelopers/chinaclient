package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.inventory.ArmorSlot;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Swaps between a chestplate and an elytra. Ported from Meteor Client's
 * ChestSwap module.
 */
public class ChestSwapModule extends Module {
   private final Setting<Chestplate> chestplateSetting;
   private final Setting<Boolean> stayOnSetting;
   private final Setting<Boolean> closeInventorySetting;

   public ChestSwapModule() {
      super("ChestSwap", "Automatically swaps between a chestplate and an elytra.", ModuleCategory.PLAYER, new String[0]);
      this.chestplateSetting = this.add(new EnumSetting<>("Chestplate", Chestplate.PreferNetherite));
      this.stayOnSetting = this.add(new BooleanSetting("StayOn", false));
      this.closeInventorySetting = this.add(new BooleanSetting("CloseInventory", true));
      this.setDrawn(false);
   }

   @Override
   public void onEnable() {
      if (this.isWorldUnavailable() || ClientAccess.mc().player == null || ClientAccess.mc().gameMode == null) {
         this.disable();
         return;
      }
      this.swap();
      if (!this.stayOnSetting.getValue()) {
         this.disable();
      }
   }

   @Override
   public void onDisable() {
      if (this.stayOnSetting.getValue()
         && !this.isWorldUnavailable()
         && ClientAccess.mc().player != null
         && ClientAccess.mc().gameMode != null) {
         this.swap();
      }
   }

   private void swap() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || player.containerMenu != player.inventoryMenu) {
         return;
      }
      ItemStack currentItem = player.getItemBySlot(EquipmentSlot.CHEST);
      if (currentItem.has(DataComponents.GLIDER)) {
         this.equipChestplate();
      } else if (InventoryUtils.canEquip(EquipmentSlot.CHEST, currentItem)) {
         this.equipElytra();
      } else if (!this.equipChestplate()) {
         this.equipElytra();
      }
   }

   private boolean equipChestplate() {
      Inventory inventory = ClientAccess.mc().player.getInventory();
      int bestSlot = -1;
      for (int slot = 0; slot < 36; slot++) {
         ItemStack stack = inventory.getItem(slot);
         if (stack.isEmpty()) {
            continue;
         }
         boolean netherite = stack.is(Items.NETHERITE_CHESTPLATE);
         boolean diamond = stack.is(Items.DIAMOND_CHESTPLATE);
         switch (this.chestplateSetting.getValue()) {
            case Netherite:
               if (netherite) {
                  bestSlot = slot;
                  return this.equip(bestSlot);
               }
               break;
            case Diamond:
               if (diamond) {
                  bestSlot = slot;
                  return this.equip(bestSlot);
               }
               break;
            case PreferNetherite:
               if (netherite) {
                  bestSlot = slot;
                  return this.equip(bestSlot);
               }
               if (diamond) {
                  bestSlot = slot;
               }
               break;
            case PreferDiamond:
               if (diamond) {
                  bestSlot = slot;
                  return this.equip(bestSlot);
               }
               if (netherite) {
                  bestSlot = slot;
               }
               break;
         }
      }
      return bestSlot != -1 && this.equip(bestSlot);
   }

   private void equipElytra() {
      Inventory inventory = ClientAccess.mc().player.getInventory();
      for (int slot = 0; slot < 36; slot++) {
         if (inventory.getItem(slot).has(DataComponents.GLIDER)) {
            this.equip(slot);
            return;
         }
      }
   }

   private boolean equip(int inventorySlot) {
      int menuSlot = InventoryUtils.toMenuSlot(inventorySlot);
      InventoryUtils.swapMenuSlots(menuSlot, ArmorSlot.CHESTPLATE.getContainerSlot());
      if (this.closeInventorySetting.getValue()) {
         // The vanilla client closes the player inventory with window id 0.
         PacketSender.send(new ServerboundContainerClosePacket(0));
      }
      return true;
   }

   public enum Chestplate implements NamedEntry {
      Diamond("Diamond"),
      Netherite("Netherite"),
      PreferDiamond("PreferDiamond"),
      PreferNetherite("PreferNetherite");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      Chestplate(String displayName) {
         this.displayName = displayName;
      }
   }
}
