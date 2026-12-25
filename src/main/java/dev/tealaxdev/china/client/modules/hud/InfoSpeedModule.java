package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class InfoSpeedModule extends InfoMetricModule {
   private final Setting<Boolean> bpsSetting;

   public InfoSpeedModule() {
      super("InfoSpeed");
      this.bpsSetting = this.add(new BooleanSetting("BPS", false));
   }

   @Override
   protected Component buildText() {
      boolean useBps = this.bpsSetting.getValue();
      String speedTemplate = "Speed %s%.2f" + (useBps ? "b/s" : "km/h");
      double displaySpeed = ClientContext.movementSpeedTracker.getDisplaySpeed();
      double speedValue = displaySpeed / (useBps ? 3.6D : 1.0D);
      String text = speedTemplate.formatted(ChatFormatting.WHITE, speedValue).replace(",", ".");
      return Component.literal(text);
   }
}
