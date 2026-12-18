package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.utils.math.MathConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record CrystalTargetDamage(
   net.minecraft.world.entity.LivingEntity target,
   double damage,
   CrystalPlacementKind kind,
   CrystalLethality lethality
) {
   /**
    * Picks the best target for a candidate crystal base using only snapshot
    * state, so the async scan never reads live entities.
    *
    * @param module AutoCrystal module that owns the damage policy settings
    * @param snapshot Client-thread snapshot for this scan
    * @param base Candidate crystal base
    * @param hasCrystalBase Whether the base is already a crystal base block
    * @return Best target damage, or {@code null} when no target is acceptable
    */
   static CrystalTargetDamage calculateForBase(
      AutoCrystalModule module, AutoCrystalScanSnapshot snapshot, BlockPos base, boolean hasCrystalBase
   ) {
      CrystalTargetDamage bestTargetDamage = null;
      for (AutoCrystalScanSnapshot.LivingSample candidate : snapshot.targets()) {
         if (!candidate.validTarget()) {
            continue;
         }

         double baseY = base.getY();
         double targetY = candidate.position().y;
         if (baseY > targetY + 1.5D && !hasCrystalBase) {
            continue;
         }

         AABB targetBounds = candidate.bounds();

         double minimumDamage = CrystalDamagePolicy.PLACE.getMinimumDamage(candidate.entity(), snapshot);

         double damage = snapshot.calculateExplosionDamage(candidate, base, true);
         CrystalLethality lethality = CrystalLethality.classifyLethality(candidate.entity(), damage, snapshot);

         if (module.ignoreNakedsSetting.getValue() && !candidate.hasArmor() && !candidate.holdingCrystal()) {
            continue;
         }

         Vec3 boundsCenterSnapshot = BoundingBoxUtils.getBottomCenter(targetBounds);
         Vec3 baseCenter = Vec3.atBottomCenterOf(base);
         double distance = boundsCenterSnapshot.distanceTo(baseCenter);

         Float crystalRange = module.crystalRangeSetting.getValue();
         if (distance > crystalRange.floatValue() && !lethality.lethalDamage
            && !module.obsidianDropNearTarget && !module.quiverThreatActive) {
            continue;
         }

         if (candidate.friendEntity() && !candidate.localPlayer()) {
            if (module.antiFriendKillSetting.getValue() && damage > candidate.health()) {
               return null;
            }
            continue;
         }

         if ((minimumDamage > damage || damage < MathConstants.ONE_HALF) && !lethality.lethalDamage) {
            continue;
         }
         if (bestTargetDamage != null && !(damage > bestTargetDamage.damage())) {
            continue;
         }

         bestTargetDamage = new CrystalTargetDamage(candidate.entity(), damage, CrystalPlacementKind.NONE, lethality);
      }

      return bestTargetDamage;
   }
}
