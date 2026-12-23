package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.combat.DamageUtils;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import java.util.Iterator;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class LethalDamageTracker implements ClientAccess {
   private final ElapsedTimer lethalCrystalTimer = new ElapsedTimer();
   private final LethalCheckPolicy policy;

   public LethalDamageTracker(LethalCheckPolicy checkPolicy) {
      this.policy = checkPolicy;
   }

   public void update() {
      // The scan walks every nearby crystal and predicts damage for several
      // bounding boxes each; skip it entirely while the policy is disabled
      // (update() is called every tick by Offhand and Mainhand).
      if (!this.policy.isLethalCheckEnabled()) {
         return;
      }
      if (hasLethalCrystal()) {
         this.lethalCrystalTimer.reset();
      }
   }

   public boolean isLethalCheckEnabled() {
      return this.policy.isLethalCheckEnabled();
   }

   public boolean isCrystalLethal(Vec3 crystalPosition) {
      if (crystalPosition == null || this.isWorldUnavailable()) {
         return false;
      }
      double squaredDistance = crystalPosition.distanceToSqr(ClientAccess.mc().player.position());
      if (squaredDistance > 144.0D) {
         return false;
      }

      for (int predictionStep = 4; predictionStep >= 0; predictionStep--) {
         var predictionManager = ClientContext.movementPredictionManager;
         AABB predictedPlayerBox = predictionManager != null
            ? predictionManager.getPredictedBoundingBox(ClientAccess.mc().player, predictionStep)
            : ClientAccess.mc().player.getBoundingBox();
         LocalPlayer playerForDamageCheck = ClientAccess.mc().player;

         double predictedDamage = DamageUtils.getCrystalDamage(crystalPosition, playerForDamageCheck, predictedPlayerBox);
         if (predictedDamage >= EntityUtils.getPlayerHealthWithAbsorption()) {
            return true;
         }
      }

      return false;
   }

   private boolean isNearbyCrystal(Entity entity) {
      if (entity instanceof EndCrystal) {
         double squaredDistance = ClientAccess.mc().player.distanceToSqr(entity);
         return squaredDistance <= 144.0D;
      }

      return false;
   }

   public boolean shouldHoldTotem() {
      return isLethalCheckEnabled() && !this.lethalCrystalTimer.hasElapsed(750L);
   }

   public boolean hasLethalCrystal() {
      if (this.isWorldUnavailable()) {
         return false;
      }
      synchronized (ClientAccess.mc().level.entitiesForRendering()) {
         Iterator<Entity> entityIterator = ClientAccess.mc().level.entitiesForRendering().iterator();

         while (entityIterator.hasNext()) {
            Entity entity = entityIterator.next();

            if (isNearbyCrystal(entity)) {
               if (isCrystalLethal(entity.position())) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public interface LethalCheckPolicy {
      boolean isLethalCheckEnabled();
   }
}
