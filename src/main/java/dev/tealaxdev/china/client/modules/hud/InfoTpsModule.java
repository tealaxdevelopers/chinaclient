package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientContext;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class InfoTpsModule extends InfoMetricModule {
   public InfoTpsModule() {
      super("InfoTPS");
   }

   @Override
   protected Component buildText() {
      float ticksPerSecond = ClientContext.serverStateManager.getTickRate();
      String text = "TPS %s%.2f".formatted(ChatFormatting.WHITE, ticksPerSecond).replace(",", ".");
      return Component.literal(text);
   }
}
