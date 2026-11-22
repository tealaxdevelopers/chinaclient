package dev.tealaxdev.china.client.settings.options;

import dev.tealaxdev.china.client.settings.NamedEntry;

public enum AntiCheatMiningChoice implements NamedEntry {
   VANILLA("Vanilla"),
   GRIM("Grim"),
   GRIM_STRICT("GrimStrict");

   private final String displayName;

   @Override
   public String getName() {
      return this.displayName;
   }

   AntiCheatMiningChoice(String displayName) {
      this.displayName = displayName;
   }
}
