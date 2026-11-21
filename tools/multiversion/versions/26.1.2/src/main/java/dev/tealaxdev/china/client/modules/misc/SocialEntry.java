package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.options.SocialRole;

public record SocialEntry(
   String name,
   SocialRole role
) implements NamedEntry {

   @Override
   public String getName() {
      return this.name;
   }
}
