package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetting;

import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;

public class AutoRespawnModule extends Module {
   private final ElapsedTimer respawnTimer = new ElapsedTimer();
   private final Setting<Boolean> saySetting;
   private final Setting<String> messageSetting;
   // Set from the netty thread by the respawn packet, consumed on the client
   // thread once the player and its connection exist.
   private volatile boolean sayPending;

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      this.sendPendingMessage();
      if (ClientAccess.mc().screen instanceof DeathScreen) {
         ElapsedTimer timer = this.respawnTimer;
         if (timer.hasElapsed(100L)) {
            LocalPlayer player = ClientAccess.mc().player;
            if (player != null) {
               player.respawn();
               this.respawnTimer.reset();
            }
         }
      }
   }

   private void sendPendingMessage() {
      if (!this.sayPending) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || player.connection == null) {
         return;
      }
      this.sayPending = false;
      if (this.saySetting.getValue()) {
         ChatUtils.sendChatOrCommand(this.messageSetting.getValue());
      }
   }

   @EventHandler
   private void onDisconnect(MinecraftDisconnectEvent event) {
      // Armed by the respawn packet: if the session ends before the next tick
      // consumes it, the first tick on the next server would send the message.
      this.sayPending = false;
   }

   @EventHandler
   private void onPacketReceive(PacketEvent.Receive event) {
      if (event.getPacket() instanceof ClientboundRespawnPacket) {
         // The respawn packet also arrives on login, before the player (and
         // its connection) exists. A queued task silently dropped the message
         // there; a pending flag sent from the tick handler works for both
         // death respawns and login.
         if (this.saySetting.getValue()) {
            this.sayPending = true;
         }
      }

      if (event.getPacket() instanceof ClientboundPlayerCombatKillPacket) {
         this.respawnTimer.reset();
      }
   }

   public AutoRespawnModule() {
      super("AutoRespawn", "Respawns automatically.", ModuleCategory.PLAYER, new String[0]);
      Boolean sayDefault = false;
      BooleanSetting say = new BooleanSetting("Say", sayDefault);
      say.markVisibilityDependency();
      this.saySetting = this.add(say);
      StringSetting message = new StringSetting("Message", "/kit cattyn");
      Setting<?>[] dependencies = new Setting<?>[1];
      dependencies[0] = this.saySetting;
      this.messageSetting = this.add(message.dependsOn(dependencies));

      this.setDrawn(false);
   }

}
