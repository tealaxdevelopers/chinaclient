package dev.tealaxdev.china.client.settings;

import net.minecraft.network.chat.Component;

public interface NamedEntry {
   String getName();

   /**
    * Extra names this entry is known by, matched case-insensitively when a
    * config or command value is resolved (the reference client did the same
    * for mode settings). Keeps old configs readable after a display rename.
    */
   default String[] getAliases() {
      return new String[0];
   }

   default NamedEntry withName(String name) {
      return () -> name;
   }

   default Component getDisplayComponent() {
      return Component.literal(this.getName());
   }
}
