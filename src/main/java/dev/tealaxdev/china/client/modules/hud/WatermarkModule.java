/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetting;
import dev.tealaxdev.china.client.settings.options.HudAnchor;
import dev.tealaxdev.china.client.config.LegacyBranding;
import dev.tealaxdev.china.client.CNClient;

import java.time.LocalDate;
import java.time.Month;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class WatermarkModule extends HudWidgetModule {
   private static boolean aprilFoolsDay;
   public final Setting<Boolean> versionColorSetting;
   private final Setting<String> textSetting;

   private String getVersionSuffix() {
      return " v" + ClientAccess.getVersion();
   }

   static {
      aprilFoolsDay = false;
      LocalDate today = LocalDate.now();
      aprilFoolsDay = today.getMonth() == Month.APRIL && today.getDayOfMonth() == 1;
   }

   public String getVersionText() {
      String version = ClientAccess.getVersion();
      return "v" + version;
   }

   private Component buildWatermarkText() {
      if (aprilFoolsDay) {
         String aprilFoolsText = CNClient.NAME + " v" + CNClient.VERSION;
         return Component.literal(aprilFoolsText);
      }

      String versionSuffix = this.getVersionSuffix();
      MutableComponent versionComponent = Component.literal(versionSuffix);
      Setting<Boolean> versionColorOption = this.versionColorSetting;
      Boolean useWhiteVersion = versionColorOption.getValue();
      if (useWhiteVersion) {
         ChatFormatting versionColor = ChatFormatting.WHITE;
         versionComponent.withStyle(versionColor);
      }

      // Also normalize at render time: an unmigrated/legacy config must never
      // paint the old cnclient/mio brand in-world.
      String configuredText = LegacyBranding.canonicalBrandText(this.textSetting.getValue());
      String trimmedText = configuredText.trim();
      MutableComponent watermark = Component.literal(trimmedText);
      return watermark.append(versionComponent);
   }

   public WatermarkModule() {
      super("Watermark", new String[0]);
      this.versionColorSetting = this.add(new BooleanSetting("VersionColor", true));
      this.textSetting = this.add(new StringSetting("Text", "cnclient"));
      HudTextRow textRow = new HudTextRow(this::buildWatermarkText, () -> true);
      this.setRenderer(new HudTextListRenderer(this, textRow));
      this.getRenderer().setAnchor(HudAnchor.TOP_LEFT);
      this.setToggled(true);
   }
}
