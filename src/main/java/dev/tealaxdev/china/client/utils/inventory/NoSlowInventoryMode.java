/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.utils.inventory;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.InventoryActionEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeHandleInventoryMouseClickEvent;
import dev.tealaxdev.china.client.modules.movement.NoSlowModule;

public class NoSlowInventoryMode implements ClientAccess {
   protected final NoSlowModule noSlow;

   public NoSlowInventoryMode(NoSlowModule noSlow) {
      this.noSlow = noSlow;
   }

   public void onPacketSend(
      PacketEvent.Send event
   ) {
   }

   public void onTickStart(LocalPlayerPreTickEvent event) {
   }

   public void onInventoryAction(InventoryActionEvent event) {
   }

   public void beforeMenuClick(
      MultiPlayerGameModeHandleInventoryMouseClickEvent.BeforeContainerClick event
   ) {
   }

   public void onInventoryClickIntercept(
      MultiPlayerGameModeHandleInventoryMouseClickEvent.AfterStackHash event
   ) {
   }

   public void onPlayerAiStep() {
   }

   public void onTickBeforePassengerCheck() {
   }
}
