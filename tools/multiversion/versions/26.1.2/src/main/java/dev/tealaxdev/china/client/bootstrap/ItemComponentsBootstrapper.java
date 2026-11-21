package dev.tealaxdev.china.client.bootstrap;

import dev.tealaxdev.china.client.CNClient;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/**
 * MC 26.1.2: los data components de los elementos de registro ya no viven en un
 * campo del Item (1.21.11) sino en el Holder del registro, y vanilla los bindea
 * al cargar los registros de juego (RegistryDataCollector#updateComponents),
 * es decir, al conectarse a un mundo.
 * <p>
 * Los filtros de CustomItemRegistries consultan Item.components() durante
 * initializeClient para llenar las registries custom antes de cargar la
 * configuracion, como el campo estatico de 1.21.11 lo permitia. Aqui se replica
 * la porcion del bootstrap con un provider seguro que provee tags fallback si
 * aun no estan disponibles (p. ej. minecraft:is_fire), evitando IllegalStateException.
 */
public final class ItemComponentsBootstrapper {
   private ItemComponentsBootstrapper() {
   }

   public static HolderLookup.Provider createSafeLookupProvider(HolderLookup.Provider originalProvider) {
      return new HolderLookup.Provider() {
         @Override
         public java.util.stream.Stream<ResourceKey<? extends Registry<?>>> listRegistryKeys() {
            return originalProvider.listRegistryKeys();
         }

         @Override
         public <T> Optional<? extends HolderLookup.RegistryLookup<T>> lookup(ResourceKey<? extends Registry<? extends T>> registryKey) {
            Optional<? extends HolderLookup.RegistryLookup<T>> original = originalProvider.lookup(registryKey);
            if (original.isEmpty()) {
               return original;
            }
            HolderLookup.RegistryLookup<T> delegate = original.get();
            return Optional.of(new HolderLookup.RegistryLookup.Delegate<T>() {
               @Override
               public HolderLookup.RegistryLookup<T> parent() {
                  return delegate;
               }

               @Override
               public Optional<HolderSet.Named<T>> get(TagKey<T> tagKey) {
                  Optional<HolderSet.Named<T>> tag = delegate.get(tagKey);
                  if (tag.isPresent()) {
                     return tag;
                  }
                  return Optional.of(HolderSet.emptyNamed(delegate, tagKey));
               }
            });
         }
      };
   }

   public static void bindItemComponents() {
      try {
         RegistryAccess.Frozen access = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
         HolderLookup.Provider provider = createSafeLookupProvider(access);
         for (DataComponentInitializers.PendingComponents<?> pending : BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(provider)) {
            if (!BuiltInRegistries.ITEM.key().equals(pending.key())) {
               continue;
            }

            pending.apply();
            return;
         }
      } catch (Throwable unboundComponents) {
         CNClient.LOGGER.info(
            "Built-in item components could not be fully bound during client initialization; custom registries will retry at join.",
            unboundComponents
         );
      }
   }
}
