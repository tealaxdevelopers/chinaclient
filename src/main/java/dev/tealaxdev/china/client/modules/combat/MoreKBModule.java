package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.MinecraftTickEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.utils.network.InteractPacketUtils;
import dev.tealaxdev.china.client.utils.network.PacketSender;

import net.minecraft.client.player.LocalPlayer;
//#if MC_1_21_11
//#else
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
//#endif
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;

public class MoreKBModule extends Module {
   private final Setting<ModeChoice> modeSetting;
   private final Setting<Double> chanceSetting;
   private boolean restoreSprint;

   public MoreKBModule() {
      super("MoreKB", "Exploits sprinting to deal additional knockback.", ModuleCategory.COMBAT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", ModeChoice.LEGIT_FAST));
      this.chanceSetting = this.add(new NumberSetting<>("Chance", 100.0D, 0.0D, 100.0D).withUnit("%"));
   }

   @EventHandler
   private void onAttack(PacketEvent.Send event) {
      if (this.isWorldUnavailable()) {
         return;
      }
//#if MC_1_21_11
      if (!(event.getPacket() instanceof ServerboundInteractPacket packet)) {
         return;
//#else
      // 26.1.2 carries ATTACK in its own packet; older mappings keep it on the interact packet.
      boolean dedicatedAttackPacket = event.getPacket() instanceof ServerboundAttackPacket;
      if (!dedicatedAttackPacket) {
         if (!(event.getPacket() instanceof ServerboundInteractPacket packet)) {
            return;
         }
         if (InteractPacketUtils.getAction(packet) != InteractPacketUtils.Action.ATTACK) {
            return;
         }
//#endif
      }
//#if MC_1_21_11
      if (InteractPacketUtils.getAction(packet) != InteractPacketUtils.Action.ATTACK) {
         return;
      }
//#else
//#endif
      if (Math.random() * 100.0D >= this.chanceSetting.getValue()) {
         return;
      }

      if (this.modeSetting.getValue() == ModeChoice.LEGIT_FAST) {
         ClientAccess.cnclientMinecraft.options.keySprint.setDown(false);
         this.restoreSprint = true;
         return;
      }

      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      PacketSender.send(new ServerboundPlayerCommandPacket(player, ServerboundPlayerCommandPacket.Action.STOP_SPRINTING));
      PacketSender.send(new ServerboundPlayerCommandPacket(player, ServerboundPlayerCommandPacket.Action.START_SPRINTING));
      PacketSender.send(new ServerboundPlayerCommandPacket(player, ServerboundPlayerCommandPacket.Action.STOP_SPRINTING));
      PacketSender.send(new ServerboundPlayerCommandPacket(player, ServerboundPlayerCommandPacket.Action.START_SPRINTING));
   }

   @EventHandler
   private void onTick(MinecraftTickEvent event) {
      this.restoreSprintKey();
   }

   @Override
   public void onDisable() {
      this.restoreSprintKey();
   }

   private void restoreSprintKey() {
      if (!this.restoreSprint) {
         return;
      }
      this.restoreSprint = false;
      ClientAccess.cnclientMinecraft.options.keySprint.setDown(KeyUtils.isPhysicallyDown(ClientAccess.cnclientMinecraft.options.keySprint));
   }

   private enum ModeChoice implements NamedEntry {
      LEGIT_FAST("LegitFast"),
      PACKET("Packet");

      private final String displayName;

      ModeChoice(String displayName) {
         this.displayName = displayName;
      }

      @Override
      public String getName() {
         return this.displayName;
      }
   }
}

