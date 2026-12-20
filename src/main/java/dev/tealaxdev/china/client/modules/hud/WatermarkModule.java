package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetting;
import dev.tealaxdev.china.client.settings.options.HudAnchor;
import dev.tealaxdev.china.client.settings.options.WatermarkMode;
import dev.tealaxdev.china.client.config.LegacyBranding;
import dev.tealaxdev.china.client.CNClient;

import java.time.LocalDate;
import java.time.Month;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class WatermarkModule extends HudWidgetModule {
   private static LocalDate cachedDay;
   private static boolean cachedAprilFoolsDay;
   public final Setting<WatermarkMode> modeSetting;
   public final Setting<Boolean> versionColorSetting;
   public final Setting<String> textSetting;
   public final Setting<String> versionTextSetting;

   private String getDisplayedVersion() {
      if (this.modeSetting != null && this.modeSetting.getValue() == WatermarkMode.CUSTOM) {
         String customVersion = this.versionTextSetting.getValue();
         if (customVersion != null && !customVersion.trim().isEmpty()) {
            return customVersion.trim();
         }
      }
      return ClientAccess.getVersion();
   }

   private String getVersionSuffix() {
      return " v" + this.getDisplayedVersion();
   }

   private static boolean isAprilFoolsDay() {
      LocalDate today = LocalDate.now();
      // Recompute on day change: the client can stay open across midnight.
      if (!today.equals(cachedDay)) {
         cachedDay = today;
         cachedAprilFoolsDay = today.getMonth() == Month.APRIL && today.getDayOfMonth() == 1;
      }
      return cachedAprilFoolsDay;
   }

   public String getVersionText() {
      return "v" + this.getDisplayedVersion();
   }

   public String getClientName() {
      if (this.modeSetting != null && this.modeSetting.getValue() == WatermarkMode.CUSTOM) {
         String customText = this.textSetting.getValue();
         if (customText != null) {
            String canonical = LegacyBranding.canonicalBrandText(customText);
            String trimmed = canonical != null ? canonical.trim() : "";
            if (!trimmed.isEmpty()) {
               return trimmed;
            }
         }
      }
      return CNClient.NAME;
   }

   private Component buildWatermarkText() {
      if (isAprilFoolsDay()) {
         String aprilFoolsText = CNClient.NAME + " v" + CNClient.VERSION;
         return Component.literal(aprilFoolsText);
      }

      String versionSuffix = this.getVersionSuffix();
      MutableComponent versionComponent = Component.literal(versionSuffix);
      Setting<Boolean> versionColorOption = this.versionColorSetting;
      Boolean useWhiteVersion = versionColorOption.getValue();
      if (useWhiteVersion) {
         ChatFormatting versionColor = ChatFormatting.WHITE;
         versionComponent = versionComponent.withStyle(versionColor);
      }

      String clientName = this.getClientName();
      MutableComponent watermark = Component.literal(clientName);
      return watermark.append(versionComponent);
   }

   public WatermarkModule() {
      super("Watermark", new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", WatermarkMode.DEFAULT));
      this.versionColorSetting = this.add(new BooleanSetting("VersionColor", true));
      this.textSetting = this.add(new StringSetting("Text", "cnclient", value -> this.modeSetting.getValue() == WatermarkMode.CUSTOM));
      this.versionTextSetting = this.add(new StringSetting("Version", ClientAccess.getVersion(), value -> this.modeSetting.getValue() == WatermarkMode.CUSTOM));
      HudTextRow textRow = new HudTextRow(this::buildWatermarkText, () -> true);
      this.setRenderer(new HudTextListRenderer(this, textRow));
      this.getRenderer().setAnchor(HudAnchor.TOP_LEFT);
      this.setToggled(true);
   }
}
