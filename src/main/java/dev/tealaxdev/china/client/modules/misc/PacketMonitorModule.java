package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetting;
import dev.tealaxdev.china.client.utils.network.PacketRateMonitor;

public class PacketMonitorModule extends Module {
   public static final String DEFAULT_FILE = "logs/packet-monitor.log";
   public final Setting<Integer> levelSetting;
   public final Setting<Integer> historySetting;
   public final Setting<String> fileSetting;

   public PacketMonitorModule() {
      super("PacketMonitor", "Logs outgoing packet rates to a file to find kick reasons.", ModuleCategory.MISC, new String[0]);
      this.levelSetting = this.add(new NumberSetting<>("Level", 300, 0, 2000));
      this.historySetting = this.add(new NumberSetting<>("History", 30, 5, 120).withUnit("s"));
      this.fileSetting = this.add(new StringSetting("File", DEFAULT_FILE));
      this.setDrawn(false);
      PacketRateMonitor.bind(this);
   }

   @Override
   public void onDisable() {
      PacketRateMonitor.reset();
   }
}
