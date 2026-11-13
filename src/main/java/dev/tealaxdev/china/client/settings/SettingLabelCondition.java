/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.settings;

import dev.tealaxdev.china.client.settings.Setting;

public enum SettingLabelCondition {
   MIN {
      @Override
      public boolean matches(Setting<?> setting) {
         Object value = setting.getValue();
         return value.equals(setting.getMinimumValue());
      }
   },
   MAX {
      @Override
      public boolean matches(Setting<?> setting) {
         Object value = setting.getValue();
         return value.equals(setting.getMaximumValue());
      }
   };

   public boolean matches(Setting<?> setting) {
      return false;
   }
}
