package dev.tealaxdev.china.client.settings;

import dev.tealaxdev.china.client.render.TextUtils;

public interface CyclingTextSetting {
   boolean matchesText(String text);

   void setValueFromText(String text);

   default void parseValue(String text) {
      if (text == null) {
         this.setValueFromText("");
         return;
      }
      String[] values = TextUtils.splitQuotedArguments(text);
      if (values.length > 1) {
         this.cycleValues(values);
      } else if (values.length == 1) {
         // Hand the unquoted token to the setting: passing the raw text would
         // keep the surrounding quotes ("my value") and break enum/number
         // parsing for every quoted single argument.
         this.setValueFromText(values[0]);
      }
   }

   private void cycleValues(String[] values) {
      for (int index = 0; index < values.length; index++) {
         String candidate = values[index];
         if (this.matchesText(candidate)) {
            this.setValueFromText(values[(index + 1) % values.length]);
            return;
         }
      }

      this.setValueFromText(values[0]);
   }
}
