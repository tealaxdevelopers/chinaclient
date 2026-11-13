/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.utils.inventory;

public interface AutoMineProvider {
   void collectCandidates(AutoMineCandidates candidates);

   boolean isEnabled();
}
