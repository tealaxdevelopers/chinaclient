/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.render;

import java.util.function.Supplier;
import net.minecraft.network.chat.Style;

public interface DynamicColorStyle {
   Style cnclient$withColor(Supplier colorSupplier);
}
