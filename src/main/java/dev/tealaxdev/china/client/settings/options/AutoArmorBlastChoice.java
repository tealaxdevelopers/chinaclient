package dev.tealaxdev.china.client.settings.options;

import dev.tealaxdev.china.client.settings.NamedEntry;

public enum AutoArmorBlastChoice implements NamedEntry {
   NONE("None"),
   LEGS("Legs"),
   SMART("Smart", "1.21"),
   ALL("All");

   private final String displayName;
   private final String[] aliases;

   AutoArmorBlastChoice(String displayName, String... aliases) {
      this.displayName = displayName;
      this.aliases = aliases;
   }

   @Override
   public String getName() {
      return this.displayName;
   }

   @Override
   public String[] getAliases() {
      return this.aliases;
   }
}
