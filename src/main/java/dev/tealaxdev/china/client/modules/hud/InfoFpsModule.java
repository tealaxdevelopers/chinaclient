package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientContext;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class InfoFpsModule extends InfoMetricModule {
   public InfoFpsModule() {
      super("InfoFPS");
   }

   @Override
   protected Component buildText() {
      int framesPerSecond = ClientContext.frameTiming.getFramesPerSecond();
      String text = "FPS %s%d".formatted(ChatFormatting.WHITE, framesPerSecond);
      return Component.literal(text);
   }
}
