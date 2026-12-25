package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class ClockModule extends InfoMetricModule {
   private static final DateTimeFormatter HOUR_MINUTE = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT);
   private static final DateTimeFormatter HOUR_MINUTE_SECOND = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT);
   private final Setting<Boolean> secondsSetting;

   public ClockModule() {
      super("Clock");
      this.secondsSetting = this.add(new BooleanSetting("Seconds", false));
   }

   @Override
   protected Component buildText() {
      DateTimeFormatter formatter = this.secondsSetting.getValue() ? HOUR_MINUTE_SECOND : HOUR_MINUTE;
      String timeText = LocalTime.now().format(formatter);
      String text = "Time %s%s".formatted(ChatFormatting.WHITE, timeText);
      return Component.literal(text);
   }
}
