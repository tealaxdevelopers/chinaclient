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
      float previousYawBob = ClientAccess.mc().player.yBobO;
      float previousPitchBob = ClientAccess.mc().player.xBobO;
      float pitchBob = ClientAccess.mc().player.xBob;
      float yawBob = ClientAccess.mc().player.yBob;
      LocalPlayer player = ClientAccess.mc().player;

      player.applyInput();
      ClientAccess.mc().player.yBobO = previousYawBob;
      ClientAccess.mc().player.xBobO = previousPitchBob;
      ClientAccess.mc().player.xBob = pitchBob;
      ClientAccess.mc().player.yBob = yawBob;
   }

   public Vec2 normalizeInput(Vec2 input) {
      ProtocolVersionAccess targetVersion = ProtocolCompatibility.getTargetVersion();
      if (targetVersion.olderEq_1_21_4()) {
         return ((LocalPlayerAccessor)ClientAccess.mc().player)
            .cnclient$applyMovementSpeedFactors(input);
      }

      return input.normalized();
   }

   public MovementDirection getRelativeDirection(float movementYaw, float rotationYaw) {
      // Bearing of the movement direction relative to the look direction:
      // positive when the movement is clockwise (to the right) of the look.
      // degreesDifference(from, to) is wrapDegrees(to - from), so the look yaw
      // must be the "from" argument; with the arguments reversed every
      // direction was mirrored (right movement became LEFT keys).
      double difference = (Mth.degreesDifference(rotationYaw, movementYaw) + 360.0D) % 360.0D;
      MovementDirection[] directions = MovementDirection.values();
      return directions[(int)Math.round(difference / 45.0D) % directions.length];
   }
}
