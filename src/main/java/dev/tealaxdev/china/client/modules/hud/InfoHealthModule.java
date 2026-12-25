package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;

import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

public class InfoHealthModule extends InfoMetricModule {
   private final Setting<Boolean> absorptionSetting;

   public InfoHealthModule() {
      super("InfoHealth");
      this.absorptionSetting = this.add(new BooleanSetting("Absorption", true));
   }

   @Override
   protected boolean isVisible() {
      return ClientAccess.mc().player != null;
   }

   @Override
   protected Component buildText() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return Component.literal("Health ");
      }
      String healthText = String.format(Locale.ROOT, "%.1f", player.getHealth());
      String text = "Health %s%s".formatted(ChatFormatting.WHITE, healthText);
      float absorption = player.getAbsorptionAmount();
      if (this.absorptionSetting.getValue() && absorption > 0.0F) {
         text = text + " +" + String.format(Locale.ROOT, "%.1f", absorption);
      }
      return Component.literal(text);
   }
}
