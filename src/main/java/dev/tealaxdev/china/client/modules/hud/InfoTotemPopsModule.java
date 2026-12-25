package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.combat.TotemPopTracker;

import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

public class InfoTotemPopsModule extends InfoMetricModule {
   public InfoTotemPopsModule() {
      super("InfoTotemPops");
   }

   @Override
   protected boolean isVisible() {
      return ClientAccess.mc().player != null;
   }

   @Override
   protected Component buildText() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return Component.literal("TotemPops ");
      }
      TotemPopTracker tracker = ClientContext.totemPopTracker;
      int popCount = tracker == null ? 0 : tracker.getPopCount(player);
      String text = "TotemPops %s%d".formatted(ChatFormatting.WHITE, popCount);
      return Component.literal(text);
   }
}
