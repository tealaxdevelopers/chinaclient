package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientAccess;

import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

public class InfoServerBrandModule extends InfoMetricModule {
   public InfoServerBrandModule() {
      super("InfoServerBrand");
   }

   @Override
   protected Component buildText() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || player.connection == null) {
         return Component.literal("ServerBrand ");
      }
      ClientPacketListener connection = player.connection;
      String text = "ServerBrand %s%s".formatted(ChatFormatting.WHITE, connection.serverBrand());
      return Component.literal(text);
   }
}
