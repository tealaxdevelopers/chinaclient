package dev.tealaxdev.china.client.settings.options;

import dev.tealaxdev.china.client.settings.NamedEntry;

public enum AutoArmorBlastChoice implements NamedEntry {
   NONE("None"),
   LEGS("Legs"),
   SMART("1.21"),
   ALL("All");

   private final String displayName;

   @Override
   public String getName() {
      return this.displayName;
   }

   AutoArmorBlastChoice(String displayName) {
      this.displayName = displayName;
   }
}
