package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.BypassProfileChoice;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;

public class SlotLockModule extends Module {
   private final Setting<Boolean> blockDropSetting;
   private final Setting<Boolean> blockSwitchSetting;
   private final Setting<Boolean> ignoreEmptySetting;
   private final Setting<Boolean>[] slotSettings;
   private final Setting<BypassProfileChoice> profileSetting;
   private int blockedActions;

   @SuppressWarnings("unchecked")
   public SlotLockModule() {
      super("SlotLock", "Locks chosen hotbar slots against drop and switch.", ModuleCategory.PLAYER, new String[0]);
      this.blockDropSetting = this.add(new BooleanSetting("BlockDrop", true));
      this.blockSwitchSetting = this.add(new BooleanSetting("BlockSwitch", false));
      this.ignoreEmptySetting = this.add(new BooleanSetting("IgnoreEmpty", true));
      Setting<Boolean> slotsGroup = this.add(
         new BooleanSetting("Slots", true).markAsGroup().markVisibilityDependency()
      );
      this.slotSettings = new Setting[9];
      for (int index = 0; index < 9; index++) {
         this.slotSettings[index] = this.add(
            new BooleanSetting("Slot" + (index + 1), false).dependsOn(slotsGroup)
         );
      }
      this.profileSetting = this.add(new EnumSetting<>("Profile", BypassProfileChoice.VANILLA));
   }

   @EventHandler
   private void onPacketSend(PacketEvent.Send event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return;
      }
      if (event.getPacket() instanceof ServerboundSetCarriedItemPacket switchPacket) {
         if (this.blockSwitchSetting.getValue() && this.isLocked(player, switchPacket.getSlot())) {
            event.cancel();
            this.blockedActions++;
         }
         return;
      }
      if (!(event.getPacket() instanceof ServerboundPlayerActionPacket actionPacket)) {
         return;
      }
      ServerboundPlayerActionPacket.Action action = actionPacket.getAction();
      if (action != ServerboundPlayerActionPacket.Action.DROP_ITEM
         && action != ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS) {
         return;
      }
      if (!this.blockDropSetting.getValue()) {
         return;
      }
      int selectedSlot = player.getInventory().getSelectedSlot();
      if (this.isLocked(player, selectedSlot)) {
         event.cancel();
         this.blockedActions++;
      }
   }

   private boolean isLocked(LocalPlayer player, int slot) {
      if (slot < 0 || slot > 8) {
         return false;
      }
      if (!this.slotSettings[slot].getValue()) {
         return false;
      }
      return !(this.ignoreEmptySetting.getValue() && player.getInventory().getItem(slot).isEmpty());
   }

   public int getBlockedActions() {
      return this.blockedActions;
   }

   @Override
   public String getInfo() {
      return this.profileSetting.getValue().getName();
   }

   @Override
   public void onDisable() {
      this.blockedActions = 0;
   }
}
