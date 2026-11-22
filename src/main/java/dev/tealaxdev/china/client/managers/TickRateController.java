package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.ModuleToggleEvent;
import dev.tealaxdev.china.client.modules.Module;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.util.Mth;

public class TickRateController implements ClientAccess {
   private final Object requestLock = new Object();
   // Insertion order is the request order; the newest still-active request wins.
   private final LinkedHashMap<Module, Float> activeRequests = new LinkedHashMap<>();
   private volatile float multiplier = 1.0F;

   public TickRateController() {
      ClientAccess.eventBus.subscribe(this);
   }

   @EventHandler
   private void onModuleToggle(ModuleToggleEvent event) {
      Module module = event.getModule();
      if (!module.isToggled()) {
         Module moduleToRelease = event.getModule();
         this.releaseMultiplier(moduleToRelease);
      }
   }

   public void requestMultiplier(Module module, float requestedMultiplier) {
      synchronized (this.requestLock) {
         this.activeRequests.remove(module);
         this.activeRequests.put(module, requestedMultiplier);
         this.multiplier = requestedMultiplier;
      }
   }

   public float getMultiplier() {
      return this.multiplier;
   }

   public void releaseMultiplier(Module module) {
      synchronized (this.requestLock) {
         if (this.activeRequests.remove(module) == null) {
            return;
         }
         if (this.activeRequests.isEmpty()) {
            this.multiplier = 1.0F;
         } else {
            Map.Entry<Module, Float> latestRequest = null;
            for (Map.Entry<Module, Float> request : this.activeRequests.entrySet()) {
               latestRequest = request;
            }
            this.multiplier = latestRequest.getValue();
         }
      }
   }

   public static class PlayerTicks extends TickRateController {
      private float fractionalTicks;

      @EventHandler(priority = -200)
      private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
         float rate = this.getMultiplier();
         if (rate <= 1.0F) {
            return;
         }

         this.fractionalTicks += rate - (int)rate;
         for (int extraTicks = 0;
            extraTicks < Math.floor(rate) + Math.floor(this.fractionalTicks) - 1.0D;
            extraTicks++
         ) {
            PlayerTickExecutor.runExtraTick();
         }

         float fractionSnapshot = this.fractionalTicks;
         if (fractionSnapshot >= 1.0F) {
            float fractionToReduce = this.fractionalTicks;
            float reducedFraction = fractionToReduce - 1.0F;
            float maximumFraction = 1.0F;
            this.fractionalTicks = Mth.clamp(reducedFraction, 0.0F, maximumFraction);
         }
      }
   }
}
