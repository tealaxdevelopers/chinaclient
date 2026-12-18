package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;

import java.util.Comparator;
import java.util.function.Function;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public final class AutoMineTargetSelector implements ClientAccess {
   // The selection score is the yaw difference to the candidate, and mining
   // rotations keep changing the local yaw, so flipping on the raw minimum
   // retargets every tick. A new target must beat the locked one by this much
   // and the lock must be old enough before it replaces it.
   private static final float TARGET_SWITCH_MARGIN_DEGREES = 20.0F;
   private static final int TARGET_SWITCH_HOLD_TICKS = 5;
   private final AutoMineModule module;
   private AbstractClientPlayer lockedTarget;
   private int lockedTargetTick;


   public AABB getTargetFootprintBounds(Player target) {
      AABB boundsSnapshot = target.getBoundingBox();
      double shrink = -BoundingBoxUtils.blockCornerInset;
      boundsSnapshot = boundsSnapshot.inflate(shrink, 0.0, shrink);
      double maximumY = target.getY();
      return boundsSnapshot.setMaxY(maximumY);
   }

   AutoMineTargetSelector(AutoMineModule module) {
      this.module = module;
   }

   private boolean isEligible(AbstractClientPlayer candidate) {
      if (!candidate.isAlive() || candidate == ClientAccess.mc().player) {
         return false;
      }
      if (!ClientAccess.mc().level.players().contains(candidate)) {
         return false;
      }
      if (ClientAccess.mc().player.distanceTo(candidate) > this.module.getRange() + 2.0F) {
         return false;
      }
      if (ClientContext.socialRegistry.isFriendPlayer(candidate)) {
         return false;
      }
      return !this.module.ignoreNakedSetting.getValue() || PlayerStateUtils.hasArmor(candidate);
   }

   private float getYawScore(AbstractClientPlayer candidate) {
      float yawSnapshot = ClientAccess.mc().player.getYRot();
      float candidateYaw = RotationManager.getRotationsToEntity(candidate)[0];
      return Mth.degreesDifferenceAbs(yawSnapshot, candidateYaw);
   }

   private void lockTarget(AbstractClientPlayer target, int tick) {
      this.lockedTarget = target;
      this.lockedTargetTick = tick;
   }

   /**
    * Selects the player AutoMine should work on.
    *
    * <p>The previous target is kept while it is still eligible; another player
    * only replaces it when it is clearly better (by yaw margin) and the lock
    * has been held for a few ticks. This keeps the target stable while the
    * client rotates to mine, instead of re-picking the nearest-by-yaw player
    * every tick.
    *
    * @return The selected player, or {@code null} when no player is eligible.
    */
   public Player selectTarget() {
      AbstractClientPlayer best = ClientAccess.mc().level.players().stream()
         .filter(this::isEligible)
         .min(Comparator.comparing((Function<AbstractClientPlayer, Float>) this::getYawScore)
            .thenComparingDouble(candidate -> ClientAccess.mc().player.distanceTo(candidate)))
         .orElse(null);

      AbstractClientPlayer locked = this.lockedTarget;
      if (locked != null && this.isEligible(locked)) {
         if (best == null || best == locked) {
            return locked;
         }
         boolean clearlyBetter = this.getYawScore(best) + TARGET_SWITCH_MARGIN_DEGREES < this.getYawScore(locked);
         int currentTick = ClientAccess.mc().player.tickCount;
         if (clearlyBetter && currentTick - this.lockedTargetTick >= TARGET_SWITCH_HOLD_TICKS) {
            this.lockTarget(best, currentTick);
         }
         return this.lockedTarget;
      }
      this.lockTarget(best, ClientAccess.mc().player.tickCount);
      return best;
   }
}
