package dev.tealaxdev.china.client.settings;

import dev.tealaxdev.china.client.settings.Setting;

public enum SettingLabelCondition {
   MIN {
      @Override
      public boolean matches(Setting<?> setting) {
         if (setting == null) {
            return false;
         }
         Object value = setting.getValue();
         return value != null && value.equals(setting.getMinimumValue());
      }
   },
   MAX {
      @Override
      public boolean matches(Setting<?> setting) {
         if (setting == null) {
            return false;
         }
         Object value = setting.getValue();
         return value != null && value.equals(setting.getMaximumValue());
      }
   };

   public boolean matches(Setting<?> setting) {
      return false;
   }
}
