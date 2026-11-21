package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.movement.MovementPhysics;
import dev.tealaxdev.china.client.utils.math.Vec3Utils;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.managers.HoleManager;
import dev.tealaxdev.china.client.utils.world.HoleInfo;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.settings.Setting;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SmartHoleFillPolicy extends PlainHoleFillPolicy {
   public SmartHoleFillPolicy(HoleFillModule holeFillModule) {
      super(holeFillModule);
   }

   @Override
   public boolean shouldFill(HoleInfo hole) {
      ClientLevel levelSnapshot = ClientAccess.cnclientMinecraft.level;
      if (levelSnapshot == null || ClientAccess.cnclientMinecraft.player == null) {
         return false;
      }

      Setting<Boolean> selfSafetySettingRef = this.holeFillModule.selfSafetySetting;
      if (selfSafetySettingRef.getValue() && !this.isSelfSafetySatisfied(hole)) {
         return false;
      }

      if (!super.shouldFill(hole)) {
         return false;
      }

      for (AbstractClientPlayer player : levelSnapshot.players()) {
         if (player == null || player.isDeadOrDying() || ClientAccess.cnclientMinecraft.player == player) {
            continue;
         }

         Setting<Boolean> ignoreNakedsSettingRef = this.holeFillModule.ignoreNakedsSetting;
         if (ignoreNakedsSettingRef.getValue() && !PlayerStateUtils.hasArmor(player)) {
            continue;
         }

         if (ClientContext.socialRegistry != null && ClientContext.socialRegistry.isFriendPlayer(player)) {
            continue;
         }

         HoleManager holeManagerSnapshot = ClientContext.holeManager;
         Vec3 playerPositionForBlockPos = player.position();
         BlockPos playerBlockPosSnapshot = BlockPos.containing((Position)playerPositionForBlockPos);

         if (holeManagerSnapshot != null && holeManagerSnapshot.intersectsHole(playerBlockPosSnapshot)) {
            continue;
         }

         Setting<Boolean> extrapolationSettingRef = this.holeFillModule.extrapolationSetting;
         if (!extrapolationSettingRef.getValue()) {
            AABB currentBounds = BoundingBoxUtils.getInterpolationBounds(player);
            if (currentBounds != null && !this.shouldIgnorePlayerBounds(hole, player, currentBounds)) {
               return true;
            }
            continue;
         }

         Setting<Integer> ticksSettingRef = this.holeFillModule.ticksSetting;
         int predictionTicks = BoundingBoxUtils.getPredictionTicks(ticksSettingRef);
         for (int t = predictionTicks; t >= 1; t--) {
            AABB predictedBounds = ClientContext.movementPredictionManager != null
               ? ClientContext.movementPredictionManager.getPredictedBoundingBox(player, t)
               : null;
            if (predictedBounds != null && !this.shouldIgnorePlayerBounds(hole, player, predictedBounds)) {
               return true;
            }
         }

         AABB fallbackBounds = BoundingBoxUtils.getInterpolationBounds(player);
         if (fallbackBounds != null && !this.shouldIgnorePlayerBounds(hole, player, fallbackBounds)) {
            return true;
         }
      }
      return false;
   }

   private boolean shouldIgnorePlayerBounds(
      HoleInfo hole, Player player, AABB bounds
   ) {
      if (hole == null || player == null || bounds == null) {
         return true;
      }

      boolean playerConditionResult = true;

      if (MovementPhysics.isMoving(player)) {
         BlockPos conditionHolePos = hole.pos();
         Vec3 conditionHoleCenter = conditionHolePos.getCenter();
         playerConditionResult = MovementPhysics.isMovingToward(player, conditionHoleCenter);
      }

      Vec3 boundsCenter = BoundingBoxUtils.getBottomCenter(bounds);
      BlockPos rangeHolePos = hole.pos();
      Vec3 holeCenterSnapshot = rangeHolePos.getCenter();

      float smartDistance = Vec3Utils.horizontalDistance(holeCenterSnapshot, boundsCenter);
      Setting<Float> smartRangeSettingRef = this.holeFillModule.smartRangeSetting;

      Float smartRange = smartRangeSettingRef.getValue();
      if (smartDistance <= smartRange) {
         double boundsMinY = bounds.minY;
         int holeY = hole.pos().getY();

         if (boundsMinY >= (double) holeY - 0.5D) {
            double heightDifference = boundsMinY - (double) holeY;

            if (heightDifference <= 4.0D && playerConditionResult) {
               return false;
            }
         }
      }

      return true;
   }

   private boolean isSelfSafetySatisfied(HoleInfo hole) {
      if (ClientAccess.cnclientMinecraft.player == null) {
         return true;
      }

      HoleManager holeManagerSnapshot = ClientContext.holeManager;
      if (holeManagerSnapshot == null) {
         return true;
      }

      BlockPos playerBlockPosSnapshot = BlockPos.containing((Position)ClientAccess.cnclientMinecraft.player.position());

      if (!holeManagerSnapshot.intersectsHole(playerBlockPosSnapshot)) {
         Vec3 playerPositionSnapshot = ClientAccess.cnclientMinecraft.player.position();

         BlockPos holePos = hole.pos();
         Vec3 holeCenter = holePos.getCenter();
         double distance = playerPositionSnapshot.distanceTo(holeCenter);

         if (distance < 2.0D) {
            return false;
         }
      }

      return true;
   }
}
