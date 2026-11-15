/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.access.LocalPlayerTickAccess;

import dev.tealaxdev.china.client.ClientAccess;

import dev.tealaxdev.china.mixin.LivingEntityAccessor;
import net.minecraft.world.phys.Vec3;

public final class PlayerTickExecutor implements ClientAccess {
   private static boolean runningExtraTick;
   private PlayerTickExecutor() {
   }

   public static boolean isRunningExtraTick() {
      return runningExtraTick;
   }

   public static void runExtraTick() {
      boolean previousRunningExtraTick = runningExtraTick;
      runningExtraTick = true;
      try {
         int useItemRemainingTicks = ClientAccess.cnclientMinecraft.player.getUseItemRemainingTicks();
         float moveDistance = ClientAccess.cnclientMinecraft.player.moveDist;
         float walkAnimationSpeed = ClientAccess.cnclientMinecraft.player.walkAnimation.speed();
         float walkDistance = ClientAccess.cnclientMinecraft.player.avatarState().walkDist;
         float previousWalkDistance = ClientAccess.cnclientMinecraft.player.avatarState().walkDistO;
         float verticalBob = ClientAccess.cnclientMinecraft.player.yBob;
         float previousVerticalBob = ClientAccess.cnclientMinecraft.player.yBobO;
         float horizontalBob = ClientAccess.cnclientMinecraft.player.xBob;
         float previousHorizontalBob = ClientAccess.cnclientMinecraft.player.xBobO;
         Vec3 previousPosition = new Vec3(
            ClientAccess.cnclientMinecraft.player.xo,
            ClientAccess.cnclientMinecraft.player.yo,
            ClientAccess.cnclientMinecraft.player.zo
         );
         int attackStrengthTicks = ClientAccess.cnclientMinecraft.player.attackStrengthTicker;
         int swingTime = ClientAccess.cnclientMinecraft.player.swingTime;
         float previousAttackAnimation = ClientAccess.cnclientMinecraft.player.oAttackAnim;
         float attackAnimation = ClientAccess.cnclientMinecraft.player.attackAnim;
         LocalPlayerTickAccess baseTickPlayer = (LocalPlayerTickAccess)ClientAccess.cnclientMinecraft.player;
         baseTickPlayer.superTick();
         LocalPlayerTickAccess eventResetPlayer = (LocalPlayerTickAccess)ClientAccess.cnclientMinecraft.player;
         eventResetPlayer.resetEvent();
         ClientAccess.cnclientMinecraft.player.attackStrengthTicker = attackStrengthTicks;
         ((LivingEntityAccessor)ClientAccess.cnclientMinecraft.player)
            .setItemUseTimeLeft(useItemRemainingTicks);
         ClientAccess.cnclientMinecraft.player.moveDist = moveDistance;
         ClientAccess.cnclientMinecraft.player.walkAnimation.setSpeed(walkAnimationSpeed);
         ClientAccess.cnclientMinecraft.player.avatarState().walkDist = walkDistance;
         ClientAccess.cnclientMinecraft.player.avatarState().walkDistO = previousWalkDistance;
         ClientAccess.cnclientMinecraft.player.yBob = verticalBob;
         ClientAccess.cnclientMinecraft.player.yBobO = previousVerticalBob;
         ClientAccess.cnclientMinecraft.player.xBob = horizontalBob;
         ClientAccess.cnclientMinecraft.player.xBobO = previousHorizontalBob;
         ClientAccess.cnclientMinecraft.player.swingTime = swingTime;
         ClientAccess.cnclientMinecraft.player.oAttackAnim = previousAttackAnimation;
         ClientAccess.cnclientMinecraft.player.attackAnim = attackAnimation;
         LocalPlayerTickAccess movementPacketPlayer = (LocalPlayerTickAccess)ClientAccess.cnclientMinecraft.player;
         movementPacketPlayer.sendMovementPacketsWrapper();
         LocalPlayerTickAccess rotationResetPlayer = (LocalPlayerTickAccess)ClientAccess.cnclientMinecraft.player;
         rotationResetPlayer.resetRotations();
         ClientAccess.cnclientMinecraft.player.xo = previousPosition.x;
         ClientAccess.cnclientMinecraft.player.yo = previousPosition.y;
         ClientAccess.cnclientMinecraft.player.zo = previousPosition.z;
      } finally {
         runningExtraTick = previousRunningExtraTick;
      }
   }

}
