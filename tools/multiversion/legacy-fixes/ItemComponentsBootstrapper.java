package dev.tealaxdev.china.client.bootstrap;

import net.minecraft.core.HolderLookup;

/**
 * 1.21.11 compatibility shim.
 *
 * In 1.21.11 item data components still live on the item and are bound at
 * registry load, so the 26.1.2 late-binding bootstrap is unnecessary. The
 * provider is returned unchanged and binding is a no-op, keeping the single
 * source tree compileable against both versions.
 */
public final class ItemComponentsBootstrapper {
   private ItemComponentsBootstrapper() {
   }

   public static HolderLookup.Provider createSafeLookupProvider(HolderLookup.Provider originalProvider) {
      return originalProvider;
   }

   public static void bindItemComponents() {
   }
}
