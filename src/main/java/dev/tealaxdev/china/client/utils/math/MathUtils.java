package dev.tealaxdev.china.client.utils.math;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.render.RenderUtils;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Camera;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class MathUtils implements ClientAccess {
   public static double distanceToBlockCenter(BlockPos blockPosition) {
      Vec3 blockCenter = blockPosition.getCenter();
      return distanceToCamera(blockCenter);
   }

   /**
    * Centre of a block position. 26.2 moved BlockPos#getCenter to Vec3; the
    * overloads keep BlockPos and AABB call sites source-compatible.
    *
    * @param position block position
    * @return centre of the block
    */
   public static Vec3 center(Vec3i position) {
      return new Vec3(position.getX() + 0.5D, position.getY() + 0.5D, position.getZ() + 0.5D);
   }

   /**
    * Centre of a bounding box.
    *
    * @param box bounding box
    * @return centre of the box
    */
   public static Vec3 center(AABB box) {
      return new Vec3((box.minX + box.maxX) * 0.5D, (box.minY + box.maxY) * 0.5D, (box.minZ + box.maxZ) * 0.5D);
   }

   /**
    * Bottom centre of a block position.
    *
    * @param position block position
    * @return bottom centre of the block
    */
   public static Vec3 bottomCenter(Vec3i position) {
      return new Vec3(position.getX() + 0.5D, position.getY(), position.getZ() + 0.5D);
   }

   /**
    * Bottom centre of a bounding box.
    *
    * @param box bounding box
    * @return bottom centre of the box
    */
   public static Vec3 bottomCenter(AABB box) {
      Vec3 center = box.getCenter();
      return new Vec3(center.x, center.y - box.getYsize() / 2.0D, center.z);
   }

   public static Vec3 getPositionDelta(Entity entity) {
      double deltaX = entity.getX() - entity.xo;
      double deltaY = entity.getY() - entity.yo;
      double deltaZ = entity.getZ() - entity.zo;
      return new Vec3(deltaX, deltaY, deltaZ);
   }

   private MathUtils() {
   }

   public static float cameraRotationDifference(Vec3 targetPosition) {
      GameRenderer renderer = ClientAccess.mc().gameRenderer;

      Camera camera = renderer.getMainCamera();
      float[] targetRotations = RotationManager.getRotationsToPosition(targetPosition);
      float cameraYaw = camera.yaw();
      float targetYaw = targetRotations[0];
      float yawDifference = Mth.degreesDifferenceAbs(cameraYaw, targetYaw);
      float cameraPitch = camera.xRot();
      float targetPitch = targetRotations[1];
      float pitchDifference = Mth.degreesDifferenceAbs(cameraPitch, targetPitch);
      return (float)Math.hypot(yawDifference, pitchDifference);
   }

   public static float toRadians(float angle) {
      return angle * MathConstants.RADIANS_PER_DEGREE;
   }

   public static boolean passesRandomThreshold(int threshold) {
      if (threshold <= 0) {
         return false;
      }
      if (threshold >= 100) {
         return true;
      }
      // nextInt(100) yields 0..99: "< threshold" is exactly threshold percent,
      // the old "<=" made every roll one percent more likely than configured.
      return ThreadLocalRandom.current().nextInt(100) < threshold;
   }

   public static double floorToDecimals(double value, int decimalPlaces) {
      if (decimalPlaces < 0) {
         throw new IllegalArgumentException();
      }

      return BigDecimal.valueOf(value).setScale(decimalPlaces, RoundingMode.FLOOR).doubleValue();
   }

   public static float randomFloat(float minimum, float maximum) {
      if (minimum >= maximum) {
         return minimum;
      }
      return minimum + ThreadLocalRandom.current().nextFloat() * (maximum - minimum);
   }

   public static float rangeProgress(float value, float lowerBound, float upperBound) {
      if (lowerBound > upperBound) {
         float previousUpperBound = upperBound;
         upperBound = lowerBound;
         lowerBound = previousUpperBound;
      }

      if (lowerBound == upperBound) {
         return value >= upperBound ? 1.0F : 0.0F;
      }
      if (value < lowerBound) {
         return 0.0F;
      } else if (value > upperBound) {
         return 1.0F;
      } else {
         return (value - lowerBound) / (upperBound - lowerBound);
      }
   }

   public static double interpolateFrame(double start, double end) {
      double frameDelta = RenderUtils.getPartialTick();
      return Mth.lerp(frameDelta, start, end);
   }

   public static double getDistanceScale(
      Vec3 origin, Vec3 targetPosition, double scale
   ) {
      double distance = origin.distanceTo(targetPosition);
      Options clientOptions = ClientAccess.mc().options;

      OptionInstance fovOption = clientOptions.fov();

      double scaleWorkValue = ((Integer)fovOption.get()).intValue();
      double fovScale = scaleWorkValue / 110.0D;
      if (fovScale < 1.0D) {
         fovScale = 1.0D;
      }

      // Reference (PingSpoofHelper.get377): the near/far boundary is 10 / scale
      // and the far branch is distance * scale * 0.1 * fovScale. Clamping the
      // scale or dividing it out again distorted every label whose scale was
      // below 1.0 (the far result became scale-independent and the boundary
      // flipped from 10/scale to 10*scale).
      return distance <= 10.0D / scale
         ? Math.min(1.0D, scale) * fovScale
         : distance * scale * 0.1D * fovScale;
   }

   private static Vec3 faceCorner(
      double x, double y, double z, Axis firstAxis, Axis secondAxis, int firstOffset, int secondOffset
   ) {
      return new Vec3(
         x + (firstAxis == Axis.X ? firstOffset : 0) + (secondAxis == Axis.X ? secondOffset : 0),
         y + (firstAxis == Axis.Y ? firstOffset : 0) + (secondAxis == Axis.Y ? secondOffset : 0),
         z + (firstAxis == Axis.Z ? firstOffset : 0) + (secondAxis == Axis.Z ? secondOffset : 0)
      );
   }

   public static double lerp(
      double start, double end, double delta
   ) {
      return start + (end - start) * delta;
   }

   public static float floorToDecimals(float value, int decimalPlaces) {
      if (decimalPlaces < 0) {
         throw new IllegalArgumentException();
      }

      return BigDecimal.valueOf(value).setScale(decimalPlaces, RoundingMode.FLOOR).floatValue();
   }

   public static double getDistanceScale(Vec3 targetPosition, double scale) {
      GameRenderer renderer = ClientAccess.mc().gameRenderer;

      Camera camera = renderer.getMainCamera();
      Vec3 cameraPosition = camera.position();
      return getDistanceScale(cameraPosition, targetPosition, scale);
   }

   public static int randomInt(int minimum, int maximum) {
      if (minimum >= maximum) {
         return minimum;
      }
      return ThreadLocalRandom.current().nextInt(minimum, maximum);
   }

   public static double nearestBound(
      double value, double lowerBound, double upperBound
   ) {
      // Tolerate reversed bounds exactly like rangeProgress() does; without the
      // swap a caller passing (max, min) silently gets the far bound back.
      double lower = Math.min(lowerBound, upperBound);
      double upper = Math.max(lowerBound, upperBound);
      double distanceFromLower = value - lower;
      double distanceFromUpper = upper - value;
      return distanceFromUpper > distanceFromLower ? lower : upper;
   }

   public static Vec3 directionFromPitchYaw(float pitch, float yaw) {
      float scaledPitch = toRadians(pitch);
      float negatedYaw = -yaw;
      float scaledNegatedYaw = toRadians(negatedYaw);
      float cosineYaw = Mth.cos((double)scaledNegatedYaw);
      float sineYaw = Mth.sin((double)scaledNegatedYaw);
      float cosinePitch = Mth.cos((double)scaledPitch);
      float sinePitch = Mth.sin((double)scaledPitch);
      return new Vec3(sineYaw * cosinePitch, -sinePitch, cosineYaw * cosinePitch);
   }

   public static double distanceToCamera(Vec3 targetPosition) {
      GameRenderer renderer = ClientAccess.mc().gameRenderer;

      Camera camera = renderer.getMainCamera();
      Vec3 cameraPosition = camera.position();
      return cameraPosition.distanceTo(targetPosition);
   }

   public static List<Vec3> faceCorners(
      BlockPos blockPosition, Direction direction
   ) {
      Axis faceAxis = direction.getAxis();

      double x = blockPosition.getX();
      double y = blockPosition.getY();
      double z = blockPosition.getZ();
      double faceOffset;
      if (direction.getAxisDirection() == AxisDirection.POSITIVE) {
         faceOffset = 1.0D;
      } else {
         faceOffset = 0.0;
      }

      if (faceAxis == Axis.X) {
         x += faceOffset;
      }

      if (faceAxis == Axis.Y) {
         y += faceOffset;
      }

      if (faceAxis == Axis.Z) {
         z += faceOffset;
      }

      Axis firstAxis = faceAxis == Axis.X ? Axis.Y : Axis.X;
      Axis secondAxis = faceAxis == Axis.Z ? Axis.Y : Axis.Z;
      Vec3 firstCorner = faceCorner(x, y, z, firstAxis, secondAxis, 0, 0);
      Vec3 secondCorner = faceCorner(x, y, z, firstAxis, secondAxis, 1, 0);
      Vec3 thirdCorner = faceCorner(x, y, z, firstAxis, secondAxis, 1, 1);
      Vec3 fourthCorner = faceCorner(x, y, z, firstAxis, secondAxis, 0, 1);
      return List.of(firstCorner, secondCorner, thirdCorner, fourthCorner);
   }

   public static float interpolateFrame(float start, float end) {
      float frameDelta = RenderUtils.getPartialTick();
      return Mth.lerp(frameDelta, start, end);
   }

   public static float yawDifferenceToPlayer(Player targetPlayer) {
      float[] targetRotations = RotationManager.getRotationsToPosition(targetPlayer.position());

      float localYaw = ClientAccess.mc().player.getYRot();
      float targetYaw = targetRotations[0];
      return Mth.degreesDifferenceAbs(localYaw, targetYaw);
   }

   public static float wrapAngle(float angle) {
      float wrapped = angle % MathConstants.FULL_TURN_DEGREES;
      return wrapped < 0.0F ? wrapped + MathConstants.FULL_TURN_DEGREES : wrapped;
   }
}
