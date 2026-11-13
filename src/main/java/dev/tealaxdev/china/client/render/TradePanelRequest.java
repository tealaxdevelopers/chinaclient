/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.utils.inventory.TradeDefinition;

public record TradePanelRequest(
   TradeDefinition trade,
   TradePanelMode mode
) {
   public static TradePanelRequest forCreate() {
      return new TradePanelRequest(null, TradePanelMode.CREATE);
   }

   public static TradePanelRequest forEdit(
      TradeDefinition selectedTrade
   ) {
      return new TradePanelRequest(selectedTrade, TradePanelMode.EDIT);
   }

}
