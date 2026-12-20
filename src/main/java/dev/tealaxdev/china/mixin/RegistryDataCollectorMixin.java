//#if MC_26_1_2
package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.CNClient;
import dev.tealaxdev.china.client.bootstrap.ClientInitializer;
import dev.tealaxdev.china.client.bootstrap.ItemComponentsBootstrapper;
import net.minecraft.client.multiplayer.RegistryDataCollector;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * MC 26.1.2: vanilla bindea los data components de los registros de juego en
 * updateComponents, que corre al entrar al primer mundo (ClientConfiguration
 * PacketListenerImpl). Protegemos contra Missing tag TagKey (p. ej. minecraft:is_fire)
 * con fallback seguro, y consolidamos el retry de CustomItemRegistries y la
 * resolucion diferida de configuracion.
 */
@Mixin(RegistryDataCollector.class)
public class RegistryDataCollectorMixin {
   @Inject(method = "updateComponents(Lnet/minecraft/core/RegistryAccess$Frozen;Z)V", at = @At("HEAD"), cancellable = true)
   private static void cnclient$safeUpdateComponents(RegistryAccess.Frozen access, boolean memoryConnection, CallbackInfo callback) {
      callback.cancel();
      try {
         HolderLookup.Provider safeProvider = ItemComponentsBootstrapper.createSafeLookupProvider(access);
         BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(safeProvider).forEach(pending -> {
            if (!memoryConnection && !RegistrySynchronization.isNetworkable(pending.key())) {
               return;
            }
            // Isolate every initializer: one missing tag must not abort the
            // binding of all the initializers queued after it.
            try {
               pending.apply();
            } catch (Throwable failure) {
               CNClient.LOGGER.warn(
                  "Skipping data component initializer for {}: {}",
                  pending.key(),
                  failure.getMessage()
               );
            }
         });
      } catch (Throwable t) {
         CNClient.LOGGER.warn("Failed to bind some data component initializers during game join: {}", t.getMessage());
      }
      ClientInitializer.onGameRegistriesComponentsBound();
   }
}
//#endif
