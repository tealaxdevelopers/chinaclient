package dev.tealaxdev.china.client.settings.options;

import dev.tealaxdev.china.client.settings.NamedEntry;

public enum FeetPlaceModeChoice implements NamedEntry {
   NORMAL("Normal"),
   SKID("Skid");

   private final String displayName;

   @Override
   public String getName() {
      return this.displayName;
   }

   FeetPlaceModeChoice(String displayName) {
      this.displayName = displayName;
   }

   public boolean isSkid() {
      return this == SKID;
   }
}
