package dev.tealaxdev.china.client.settings.options;

import dev.tealaxdev.china.client.settings.NamedEntry;

public enum WatermarkMode implements NamedEntry {
   DEFAULT("Default"),
   CUSTOM("Custom");

   private final String displayName;

   WatermarkMode(String displayName) {
      this.displayName = displayName;
   }

   @Override
   public String getName() {
      return this.displayName;
   }
}
