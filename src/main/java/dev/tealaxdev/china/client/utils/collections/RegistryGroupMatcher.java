package dev.tealaxdev.china.client.utils.collections;

import dev.tealaxdev.china.client.utils.inventory.ItemRegistryGroupMatcher;
import dev.tealaxdev.china.client.utils.world.BlockRegistryGroupMatcher;

import java.util.Collection;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public interface RegistryGroupMatcher {
   List<RegistryGroupMatcher> MATCHERS = createDefaultMatchers();
   EmptyRegistryGroupMatcher EMPTY = new EmptyRegistryGroupMatcher();

   Identifier getRegistryId();

   Collection getGroupNames();

   Collection getGroupEntries(String groupName);

   static RegistryGroupMatcher forRegistry(Registry registry) {
      ResourceKey registryKey = registry.key();
      Identifier registryId = registryKey.identifier();
      for (RegistryGroupMatcher matcher : MATCHERS) {
         if (registryId.equals(matcher.getRegistryId())) {
            return matcher;
         }
      }
      return EMPTY;
   }

   private static List<RegistryGroupMatcher> createDefaultMatchers() {
      BlockRegistryGroupMatcher blocks = new BlockRegistryGroupMatcher();
      ItemRegistryGroupMatcher items = new ItemRegistryGroupMatcher();
      return List.of(blocks, items);
   }
}
