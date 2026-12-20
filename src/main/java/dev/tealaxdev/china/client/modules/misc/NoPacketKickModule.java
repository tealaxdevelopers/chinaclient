package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;
import org.slf4j.Logger;

public class NoPacketKickModule extends Module {
   public final Setting<Boolean> messageSetting;

   public NoPacketKickModule() {
      super("NoPacketKick", "Cancels broken packets that may cause you getting kicked.", ModuleCategory.MISC, new String[0]);
      this.messageSetting = this.add(new BooleanSetting("Message", false));
      this.setDrawn(false);
   }

   public void logInterceptedException(Throwable exception) {
      if (this.messageSetting.getValue()) {
         try {
            Logger logger = dev.tealaxdev.china.client.ClientAccess.logger;
            // getLocalizedMessage() birçok netty hatasında null; toString()
            // her zaman sınıf adını da taşır.
            String message = exception.toString();
            logger.warn("Intercepted exception: {}", message);
         } catch (Throwable ignored) {
         }
      }
   }
}
