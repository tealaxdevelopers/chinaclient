package me.itsmahir.traceware.api.utils.rotations;

import me.itsmahir.traceware.api.utils.IMinecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public class RotationUtils implements IMinecraft {

    public static float[] getRotations(Entity entity) {
        Vec3d eyePos = mc.player.getEyePos();
        Box box = entity.getBoundingBox();

        if (box.contains(eyePos)) {
            return new float[]{mc.player.getYaw(), mc.player.getPitch()};
        }

        return getRotations(entity.getX(), entity.getY() + entity.getEyeHeight(entity.getPose()) / 2.0, entity.getZ());
    }

    public static float[] getRotations(Vec3d vec3d) {
        return getRotations(vec3d.x, vec3d.y, vec3d.z);
    }

    public static float[] getRotations(double x, double y, double z) {
        return getRotations(mc.player, x, y, z);
    }

    public static float[] getRotations(Entity entity, double x, double y, double z) {
        Vec3d vec3d = entity.getPos().add(0, entity.getEyeHeight(entity.getPose()), 0);

        double deltaX = x - vec3d.x;
        double deltaY = (y - vec3d.y) * -1.0;
        double deltaZ = z - vec3d.z;

        double distance = MathHelper.sqrt((float) (deltaX * deltaX + deltaZ * deltaZ));

        float yaw = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0);
        float pitch = (float) MathHelper.clamp(MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(deltaY, distance))), -90f, 90f);

        return new float[]{yaw, pitch};
    }

    /**
     * Gets rotations from one position to another.
     * More accurate than using entity-based calculations when you have exact positions.
     * 
     * @param from Starting position (usually player eye position)
     * @param to Target position
     * @return The yaw and pitch rotations [yaw, pitch]
     */
    public static float[] getRotationsTo(Vec3d from, Vec3d to) {
        double deltaX = to.x - from.x;
        double deltaY = (to.y - from.y) * -1.0;
        double deltaZ = to.z - from.z;

        double distance = MathHelper.sqrt((float) (deltaX * deltaX + deltaZ * deltaZ));

        float yaw = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0);
        float pitch = (float) MathHelper.clamp(MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(deltaY, distance))), -90f, 90f);

        return new float[]{yaw, pitch};
    }

    /**
     * Converts yaw and pitch angles to a directional vector.
     * Essential for raycasting operations.
     * 
     * @param yaw Yaw angle in degrees
     * @param pitch Pitch angle in degrees
     * @return Normalized direction vector
     */
    public static Vec3d getRotationVector(float yaw, float pitch) {
        float yawRadians = yaw * 0.017453292F;
        float pitchRadians = pitch * 0.017453292F;
        
        float cosYaw = MathHelper.cos(-yawRadians - (float) Math.PI);
        float sinYaw = MathHelper.sin(-yawRadians - (float) Math.PI);
        float cosPitch = MathHelper.cos(-pitchRadians);
        float sinPitch = MathHelper.sin(-pitchRadians);
        
        return new Vec3d(sinYaw * cosPitch, sinPitch, cosYaw * cosPitch);
    }

    public static float[] getRotations(Direction direction) {
        return switch (direction) {
            case DOWN -> new float[]{mc.player.getYaw(), 90.0f};
            case UP -> new float[]{mc.player.getYaw(), -90.0f};
            case NORTH -> new float[]{180.0f, mc.player.getPitch()};
            case SOUTH -> new float[]{0.0f, mc.player.getPitch()};
            case WEST -> new float[]{90.0f, mc.player.getPitch()};
            case EAST -> new float[]{-90.0f, mc.player.getPitch()};
        };
    }

    /**
     * Gets rotations to any visible point within a bounding box.
     * This is more flexible than rotating to the center, as it will find
     * any point that is visible to the player.
     * 
     * @param box The bounding box to rotate to
     * @return The yaw and pitch rotations to a visible point
     */
    public static float[] getRotationsToBox(Box box) {
        Vec3d eyePos = mc.player.getEyePos();
        
        // If we're inside the box, return current rotations
        if (box.contains(eyePos)) {
            return new float[]{mc.player.getYaw(), mc.player.getPitch()};
        }

        // Find the closest visible point on the box
        Vec3d visiblePoint = getVisiblePointInBox(box, eyePos);
        
        if (visiblePoint != null) {
            return getRotations(visiblePoint);
        }
        
        // Fallback to center if no visible point found
        return getRotations(box.getCenter());
    }

    /**
     * Gets rotations to any visible point on an entity.
     * 
     * @param entity The entity to rotate to
     * @return The yaw and pitch rotations to a visible point on the entity
     */
    public static float[] getRotationsToEntity(Entity entity) {
        return getRotationsToBox(entity.getBoundingBox());
    }

    /**
     * Finds a visible point within a bounding box by sampling multiple points.
     * If the center is visible, it returns the center for better accuracy.
     * Otherwise, it finds any visible point on the surface of the box.
     * 
     * @param box The bounding box to search
     * @param eyePos The player's eye position
     * @return A visible point, or the center if none found
     */
    private static Vec3d getVisiblePointInBox(Box box, Vec3d eyePos) {
        Vec3d found = findVisiblePoint(box, eyePos);
        return found != null ? found : box.getCenter();
    }

    /**
     * Returns true if any point of the given box is visible from the player's eye.
     * Used for strict raytracing: if even the slightest sliver is visible, this
     * reports success.
     *
     * @param box The bounding box to test
     * @return True if any sampled point on the box is visible
     */
    public static boolean canSeeAnyPoint(Box box) {
        Vec3d eyePos = mc.player.getEyePos();
        if (box.contains(eyePos)) return true;
        return findVisiblePoint(box, eyePos) != null;
    }

    /**
     * Finds the closest visible point on the given box, or null if none is visible.
     */
    private static Vec3d findVisiblePoint(Box box, Vec3d eyePos) {
        // First, check if center is visible (preferred for accuracy)
        Vec3d center = box.getCenter();
        if (canSeePoint(eyePos, center)) {
            return center;
        }

        // Sample points on all faces of the box to find a visible one
        Vec3d closestVisible = null;
        double closestDistance = Double.MAX_VALUE;

        // Sample density: more samples = better coverage but slower
        int samples = 5; // 5x5 grid on each face

        // Check all 6 faces of the box
        for (int face = 0; face < 6; face++) {
            for (int i = 0; i < samples; i++) {
                for (int j = 0; j < samples; j++) {
                    double u = (i + 0.5) / samples;
                    double v = (j + 0.5) / samples;

                    Vec3d point = getSamplePointOnFace(box, face, u, v);

                    if (canSeePoint(eyePos, point)) {
                        double distance = eyePos.squaredDistanceTo(point);
                        if (distance < closestDistance) {
                            closestDistance = distance;
                            closestVisible = point;
                        }
                    }
                }
            }
        }

        // Return the closest visible point, or null if none found
        return closestVisible;
    }

    /**
     * Gets a sample point on a specific face of a bounding box.
     * 
     * @param box The bounding box
     * @param face Face index (0=down, 1=up, 2=north, 3=south, 4=west, 5=east)
     * @param u U coordinate (0-1) on the face
     * @param v V coordinate (0-1) on the face
     * @return The 3D point on the face
     */
    private static Vec3d getSamplePointOnFace(Box box, int face, double u, double v) {
        return switch (face) {
            case 0 -> // Down face
                new Vec3d(
                    box.minX + u * (box.maxX - box.minX),
                    box.minY,
                    box.minZ + v * (box.maxZ - box.minZ)
                );
            case 1 -> // Up face
                new Vec3d(
                    box.minX + u * (box.maxX - box.minX),
                    box.maxY,
                    box.minZ + v * (box.maxZ - box.minZ)
                );
            case 2 -> // North face (negative Z)
                new Vec3d(
                    box.minX + u * (box.maxX - box.minX),
                    box.minY + v * (box.maxY - box.minY),
                    box.minZ
                );
            case 3 -> // South face (positive Z)
                new Vec3d(
                    box.minX + u * (box.maxX - box.minX),
                    box.minY + v * (box.maxY - box.minY),
                    box.maxZ
                );
            case 4 -> // West face (negative X)
                new Vec3d(
                    box.minX,
                    box.minY + v * (box.maxY - box.minY),
                    box.minZ + u * (box.maxZ - box.minZ)
                );
            case 5 -> // East face (positive X)
                new Vec3d(
                    box.maxX,
                    box.minY + v * (box.maxY - box.minY),
                    box.minZ + u * (box.maxZ - box.minZ)
                );
            default -> box.getCenter();
        };
    }

    /**
     * Checks if a point is visible from the eye position using raycasting.
     * 
     * @param from The starting position (player's eye)
     * @param to The target position
     * @return True if the point is visible (no blocks in the way)
     */
    private static boolean canSeePoint(Vec3d from, Vec3d to) {
        HitResult result = mc.world.raycast(
            new RaycastContext(
                from,
                to,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                mc.player
            )
        );
        return result == null || result.getType() == HitResult.Type.MISS;
    }

    /**
     * Gets the exact visible point that was used for rotation calculation.
     * This is useful for debugging rotation issues.
     * 
     * @param box The bounding box to rotate to
     * @return The exact point that was used for rotation, or center if none visible
     */
    public static Vec3d getVisiblePoint(Box box) {
        Vec3d eyePos = mc.player.getEyePos();
        
        if (box.contains(eyePos)) {
            return box.getCenter();
        }

        return getVisiblePointInBox(box, eyePos);
    }

    /**
     * Gets the exact visible point for an entity.
     * 
     * @param entity The entity
     * @return The exact point that was used for rotation
     */
    public static Vec3d getVisiblePointForEntity(Entity entity) {
        return getVisiblePoint(entity.getBoundingBox());
    }
}