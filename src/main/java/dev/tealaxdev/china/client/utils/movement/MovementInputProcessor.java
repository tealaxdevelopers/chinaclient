/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.utils.movement;

import dev.tealaxdev.china.client.integrations.ProtocolCompatibility;
import dev.tealaxdev.china.client.integrations.ProtocolVersionAccess;

import dev.tealaxdev.china.client.ClientAccess;

import dev.tealaxdev.china.mixin.LocalPlayerAccessor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;

public final class MovementInputProcessor implements ClientAccess {
   public void applyInputPreservingBobbing() {
      float previousYawBob = ClientAccess.cnclientMinecraft.player.yBobO;
      float previousPitchBob = ClientAccess.cnclientMinecraft.player.xBobO;
      float pitchBob = ClientAccess.cnclientMinecraft.player.xBob;
      float yawBob = ClientAccess.cnclientMinecraft.player.yBob;
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;

      player.applyInput();
      ClientAccess.cnclientMinecraft.player.yBobO = previousYawBob;
      ClientAccess.cnclientMinecraft.player.xBobO = previousPitchBob;
      ClientAccess.cnclientMinecraft.player.xBob = pitchBob;
      ClientAccess.cnclientMinecraft.player.yBob = yawBob;
   }

   public Vec2 normalizeInput(Vec2 input) {
      ProtocolVersionAccess targetVersion = ProtocolCompatibility.getTargetVersion();
      if (targetVersion.olderEq_1_21_4()) {
         return ((LocalPlayerAccessor)ClientAccess.cnclientMinecraft.player)
            .cnclient$applyMovementSpeedFactors(input);
      }

      return input.normalized();
   }

   public MovementDirection getRelativeDirection(float movementYaw, float rotationYaw) {
      double difference = (Mth.degreesDifference(movementYaw, rotationYaw) + 360.0D) % 360.0D;
      MovementDirection[] directions = MovementDirection.values();
      return directions[(int)Math.round(difference / 45.0D) % directions.length];
   }
}
