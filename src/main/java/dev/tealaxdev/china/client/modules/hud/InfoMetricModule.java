package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.settings.options.HudAnchor;
import net.minecraft.network.chat.Component;

public abstract class InfoMetricModule extends HudWidgetModule {
   protected InfoMetricModule(String name) {
      super(name, new String[0]);
      this.setRenderer(new HudTextListRenderer(this, new HudTextRow(this::buildText, this::isVisible)));
      this.getRenderer().setAnchor(HudAnchor.BOTTOM_RIGHT);
   }

   protected abstract Component buildText();

   protected boolean isVisible() {
      return true;
   }
}
