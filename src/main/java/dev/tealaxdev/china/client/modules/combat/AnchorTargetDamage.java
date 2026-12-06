package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.utils.combat.DamageUtils;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.math.MathConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.network.ServerSideDeathState;

import net.minecraft.world.entity.player.Player;

public record AnchorTargetDamage(
   Player target,
   double damage
) implements ClientAccess {
   /**
    * Client-thread snapshot of one candidate target. The async anchor scan must
    * not read live entity state from a worker thread, so bounds and health are
    * captured before the scan is dispatched.
    */
   public record PlayerSample(
      Player player,
      AABB bounds,
      float health
   ) {
   }

   static List<PlayerSample> snapshotPlayers(AnchorAuraModule module) {
      List<PlayerSample> samples = new ArrayList<>();
      ClientLevel level = ClientAccess.cnclientMinecraft.level;
      if (level == null) {
         return samples;
      }
      double validationRange = (module.targetRangeSetting.getValue()).floatValue();
      for (Player candidate : level.players()) {
         if (AnchorTargetDamage.isInvalidTarget(candidate, validationRange)) {
            continue;
         }
         samples.add(new PlayerSample(
            candidate, candidate.getBoundingBox(), EntityUtils.getHealthWithAbsorption(candidate)
         ));
      }
      return samples;
   }

   static AnchorTargetDamage calculateForBase(AnchorAuraModule module, BlockPos position) {
      return calculateForBase(module, position, snapshotPlayers(module));
   }

   static AnchorTargetDamage calculateForBase(
      AnchorAuraModule module, BlockPos position, List<PlayerSample> players
   ) {
      boolean ignoreMiningBlock = module.shouldIgnoreMiningBlock();
      AnchorTargetDamage bestDamage = null;

      for (PlayerSample sample : players) {
         Player candidate = sample.player();

         Vec3 explosionPositionSnapshot = position.getCenter();
         AABB boundsSnapshot = sample.bounds();

         BlockPos ignoredBaseSnapshot = !module.isAnchorBlock(position)
               && !ignoreMiningBlock
            ? null
            : position;
         double damage = DamageUtils.getExplosionDamage(
            explosionPositionSnapshot, candidate, boundsSnapshot, 5.0D, true, ignoredBaseSnapshot, (BlockPos)null
         );

         if (!((module.minDamageSetting.getValue()).floatValue() > damage)
            && !(damage < MathConstants.ONE_HALF)) {
            if (bestDamage != null) {
               if (!(damage > bestDamage.damage())) {
                  continue;
               }
            }

            bestDamage = new AnchorTargetDamage(candidate, damage);
         }
      }

      return bestDamage;
   }

   public static boolean isInvalidTarget(Player target, double range) {
      if (target == null || target == ClientAccess.cnclientMinecraft.player || !target.isAlive()) {
         return true;
      }

      if (ClientContext.socialRegistry.isFriendPlayer(target) || ((ServerSideDeathState)target).isServerSideDead()) {
         return true;
      }
      if (target.isSpectator() || target.getAbilities().instabuild) {
         return true;
      }

      return ClientAccess.cnclientMinecraft.player.distanceTo(target) > range;
   }
}
