package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.access.LocalPlayerTickAccess;

import dev.tealaxdev.china.client.ClientAccess;

import dev.tealaxdev.china.mixin.LivingEntityAccessor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public final class PlayerTickExecutor implements ClientAccess {
   private static boolean runningExtraTick;
   private PlayerTickExecutor() {
   }

   public static boolean isRunningExtraTick() {
      return runningExtraTick;
   }

   public static void runExtraTick() {
      // An extra tick can still be scheduled while the client is leaving a
      // world. Without a player there is nothing to tick; bail out instead of
      // dereferencing a null player across the whole method body.
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return;
      }
      if (runningExtraTick) {
         // A nested request (an extra tick triggered from inside an extra
         // tick) would re-enter superTick() and double-tick movement, attack
         // strength and item usage. The outer tick already covers it.
         return;
      }
      boolean previousRunningExtraTick = runningExtraTick;
      runningExtraTick = true;
      try {
         int useItemRemainingTicks = player.getUseItemRemainingTicks();
         float moveDistance = player.moveDist;
         float walkAnimationSpeed = player.walkAnimation.speed();
         float walkDistance = player.avatarState().walkDist;
         float previousWalkDistance = player.avatarState().walkDistO;
         float verticalBob = player.yBob;
         float previousVerticalBob = player.yBobO;
         float horizontalBob = player.xBob;
         float previousHorizontalBob = player.xBobO;
         Vec3 previousPosition = new Vec3(
            player.xo,
            player.yo,
            player.zo
         );
         int attackStrengthTicks = player.attackStrengthTicker;
         int swingTime = player.swingTime;
         float previousAttackAnimation = player.oAttackAnim;
         float attackAnimation = player.attackAnim;
         LocalPlayerTickAccess baseTickPlayer = (LocalPlayerTickAccess)player;
         baseTickPlayer.superTick();
         LocalPlayerTickAccess eventResetPlayer = (LocalPlayerTickAccess)player;
         eventResetPlayer.resetEvent();
         player.attackStrengthTicker = attackStrengthTicks;
         ((LivingEntityAccessor)player)
            .setItemUseTimeLeft(useItemRemainingTicks);
         player.moveDist = moveDistance;
         player.walkAnimation.setSpeed(walkAnimationSpeed);
         player.avatarState().walkDist = walkDistance;
         player.avatarState().walkDistO = previousWalkDistance;
         player.yBob = verticalBob;
         player.yBobO = previousVerticalBob;
         player.xBob = horizontalBob;
         player.xBobO = previousHorizontalBob;
         player.swingTime = swingTime;
         player.oAttackAnim = previousAttackAnimation;
         player.attackAnim = attackAnimation;
         LocalPlayerTickAccess movementPacketPlayer = (LocalPlayerTickAccess)player;
         movementPacketPlayer.sendMovementPacketsWrapper();
         LocalPlayerTickAccess rotationResetPlayer = (LocalPlayerTickAccess)player;
         rotationResetPlayer.resetRotations();
         player.xo = previousPosition.x;
         player.yo = previousPosition.y;
         player.zo = previousPosition.z;
      } finally {
         runningExtraTick = previousRunningExtraTick;
      }
   }

}
