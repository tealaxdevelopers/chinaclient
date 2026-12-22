package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetting;
import dev.tealaxdev.china.client.utils.ElapsedTimer;

import java.util.Locale;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;

public class AutoLoginModule extends Module {
   private final Setting<Boolean> loginSetting;
   private final Setting<Boolean> registerSetting;
   private final Setting<String> passwordSetting;
   private final ElapsedTimer messageTimer;

   public AutoLoginModule() {
      super("AutoLogin", "Auto-sends login/register commands when the server asks for them.", ModuleCategory.MISC, new String[0]);
      this.loginSetting = this.add(new BooleanSetting("Login", true));
      this.registerSetting = this.add(new BooleanSetting("Register", true));
      this.passwordSetting = this.add(new StringSetting("Password", ""));
      // Şifre asla diske yazılmamalı: hem yerel configten hem de paylaşılan presetlerden dışla.
      this.passwordSetting.setExcludedFromConfig(true);
      this.messageTimer = new ElapsedTimer();
   }

   @EventHandler
   private void onChatReceive(PacketEvent.Receive event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      String message;
      if (event.getPacket() instanceof ClientboundSystemChatPacket packet) {
         message = packet.content().getString();
      } else if (event.getPacket() instanceof ClientboundSetActionBarTextPacket packet) {
         message = packet.text().getString();
      } else {
         return;
      }

      // Receive is posted from the network thread (ConnectionMixin), but the
      // connection, the timer and the command sending path are client-thread
      // state. Hop over before touching any of them.
      if (!ClientAccess.mc().isSameThread()) {
         ClientAccess.mc().execute(() -> this.handleServerMessage(message));
         return;
      }
      this.handleServerMessage(message);
   }

   private void handleServerMessage(String message) {
      String password = this.passwordSetting.getValue();
      if (password == null || password.isEmpty()) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || player.connection == null) {
         return;
      }
      if (!this.messageTimer.hasElapsed(2000L)) {
         return;
      }

      String text = message.toLowerCase(Locale.ROOT);
      if (this.loginSetting.getValue() && (
         text.contains("/login")
            || text.contains("enter your password")
            || text.contains("type your password")
            || text.contains("use /login")
            || text.contains("please log in")
            || text.contains("please login")
      )) {
         player.connection.sendCommand("login " + password);
         this.messageTimer.reset();
      } else if (this.registerSetting.getValue() && (
         text.contains("/register")
            || text.contains("use /register")
            || text.contains("not registered")
      )) {
         player.connection.sendCommand("register " + password + " " + password);
         this.messageTimer.reset();
      }
   }
}
