package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientContext;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class InfoPingModule extends InfoMetricModule {
   public InfoPingModule() {
      super("InfoPing");
   }

   @Override
   protected Component buildText() {
      int pingMillis = ClientContext.serverStateManager.getLatencyMillis();
      String text = "Ping %s%dms".formatted(ChatFormatting.WHITE, pingMillis);
      return Component.literal(text);
   }
}
