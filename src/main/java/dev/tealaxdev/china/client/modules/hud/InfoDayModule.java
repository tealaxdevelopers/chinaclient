package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientAccess;

import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class InfoDayModule extends InfoMetricModule {
   public InfoDayModule() {
      super("InfoDay");
   }

   @Override
   protected boolean isVisible() {
      return ClientAccess.mc().level != null;
   }

   @Override
   protected Component buildText() {
      if (ClientAccess.mc().level == null) {
         return Component.literal("Day ");
      }
      long dayTime;
//#if MC_1_21_11
      dayTime = ClientAccess.mc().level.getDayTime();
//#else
      dayTime = ClientAccess.mc().level.getOverworldClockTime();
//#endif
      long day = dayTime / 24000L;
      long ticksOfDay = Math.floorMod(dayTime, 24000L);
      // Tick 0 is 06:00 in Minecraft time.
      int totalMinutes = (int)((ticksOfDay * 1440L) / 24000L);
      int hour = (totalMinutes / 60 + 6) % 24;
      int minute = totalMinutes % 60;
      String timeText = String.format(Locale.ROOT, "%02d:%02d", hour, minute);
      String text = "Day %s%d %s%s".formatted(ChatFormatting.WHITE, day, ChatFormatting.WHITE, timeText);
      return Component.literal(text);
   }
}
