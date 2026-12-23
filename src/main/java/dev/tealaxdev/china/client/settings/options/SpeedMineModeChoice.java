package dev.tealaxdev.china.client.settings.options;

import dev.tealaxdev.china.client.settings.NamedEntry;

public enum SpeedMineModeChoice implements NamedEntry {
   NORMAL("Normal"),
   HAZ("Haz");

   private final String displayName;

   @Override
   public String getName() {
      return this.displayName;
   }

   SpeedMineModeChoice(String displayName) {
      this.displayName = displayName;
   }

   public boolean isHaz() {
      return this == HAZ;
   }
}
