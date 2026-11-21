/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.settings.Setting;
import java.util.HashMap;
import java.util.Objects;

public class EnumSelectionMap<T> {
   private final HashMap<Enum<?>, T> valuesByChoice = new HashMap<>();
   private final Setting<? extends Enum<?>> choiceSetting;

   public EnumSelectionMap(Setting<? extends Enum<?>> choiceSetting) {
      this.choiceSetting = Objects.requireNonNull(choiceSetting);
   }

   public void register(Enum<?> choice, T value) {
      this.valuesByChoice.put(choice, value);
   }

   public T getSelected() {
      return this.valuesByChoice.get((Enum<?>)this.choiceSetting.getValue());
   }
}
