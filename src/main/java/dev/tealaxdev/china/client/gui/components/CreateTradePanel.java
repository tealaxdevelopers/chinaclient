/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.gui.screens.TradeManagerScreen;
import dev.tealaxdev.china.client.gui.screens.TradeEditorScreen;
import dev.tealaxdev.china.client.gui.components.ActionButtonComponent;
import dev.tealaxdev.china.client.gui.CloseState;
import dev.tealaxdev.china.client.gui.components.StringSettingComponent;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetting;

public class CreateTradePanel extends Panel implements ClientAccess {
   private final StringSetting nameSetting = new StringSetting("Name", "");
   private final TradeManagerScreen managerScreen;

   public CreateTradePanel(TradeManagerScreen screen) {
      super("Trade");
      this.setX(
         this.getX()
            + this.getWidth()
            + 4
      );
      this.managerScreen = screen;
      this.registerChild(
         new StringSettingComponent(
            this,
            CloseState.ALWAYS_OPEN,
            this.nameSetting
         )
      );
      this.registerChild(
         new ActionButtonComponent(this, "Create", this::createTrade)
      );
   }

   private void createTrade() {
      if (!(this.nameSetting.getValue()).isBlank()) {
         TradeEditorScreen editorScreen = new TradeEditorScreen(
            this.nameSetting.getValue()
         );
         editorScreen.setParentScreen(
            this.managerScreen
         );
         ClientAccess.cnclientMinecraft.setScreen(editorScreen);
      }
   }

}
