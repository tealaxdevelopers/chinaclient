package me.itsmahir.traceware.api.utils.raytrace;

import me.itsmahir.traceware.api.utils.IMinecraft;
import me.itsmahir.traceware.api.utils.rotations.RotationUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;
import net.minecraft.world.RaycastContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Advanced Raytrace Utility with smart visibility detection.
 * Provides professional-grade raycasting for block and entity interaction.
 * 
 * Features:
 * - Smart block raycasting with configurable distance and shape types
 * - Entity targeting with bounding box collision
 * - Direction-based visible point detection with 0.1 step resolution
 * - Wall range and regular range support
 * - Proper NaN handling for rotations
 */
public class RaytraceUtil implements IMinecraft {

    /**
     * Gets a block hit result for a specific world position.
     * Calculates rotations from player's eye to the position and performs raytrace.
     * More accurate than direct coordinate-based rotation calculation.
     * 
     * @param vec Target position in world
     * @return BlockHitResult for the target position
     */
    public static BlockHitResult getResult(Vec3d vec) {
        float[] rotation = RotationUtils.getRotationsTo(mc.player.getEyePos(), vec);
        return getBlockHitResult(rotation[0], rotation[1], 7);
    }

    /**
     * Gets the player's block interaction range.
     * In 1.21.4, this is dynamic based on game mode:
     * - Survival/Adventure: 4.5 blocks
     * - Creative: 5.0 blocks (via attribute modifier)
     * 
     * @return The player's current block interaction range
     */
    private static float getPlayerBlockInteractionRange() {
        // In creative mode, players get +0.5 bonus to block interaction range
        // This is handled via the "minecraft:creative_mode_block_range" attribute modifier
        return mc.player.isCreative() ? 5.0f : 4.5f;
    }

    /**
     * Gets a block hit result using visual shape type.
     * Uses player's current block interaction range (varies by game mode).
     * 
     * @param yaw Yaw rotation in degrees
     * @param pitch Pitch rotation in degrees
     * @return BlockHitResult at the given rotation
     */
    public static BlockHitResult getBlockHitResult(float yaw, float pitch) {
        return getBlockHitResult(yaw, pitch, getPlayerBlockInteractionRange());
    }

    /**
     * Gets a block hit result with custom shape type.
     * 
     * @param yaw Yaw rotation in degrees
     * @param pitch Pitch rotation in degrees
     * @param type The raycasting shape type (VISUAL, COLLIDER, OUTLINE)
     * @return BlockHitResult at the given rotation
     */
    public static BlockHitResult getBlockHitResult(float yaw, float pitch, RaycastContext.ShapeType type) {
        return getBlockHitResult(yaw, pitch, getPlayerBlockInteractionRange(), mc.player, type);
    }

    /**
     * Gets a block hit result from a specific entity's perspective.
     * 
     * @param yaw Yaw rotation in degrees
     * @param pitch Pitch rotation in degrees
     * @param from The entity to raycast from
     * @return BlockHitResult from the entity's perspective
     */
    public static BlockHitResult getBlockHitResultWithEntity(float yaw, float pitch, Entity from) {
        return getBlockHitResult(yaw, pitch, getPlayerBlockInteractionRange(), from, RaycastContext.ShapeType.VISUAL);
    }

    /**
     * Gets a block hit result with custom distance.
     * 
     * @param yaw Yaw rotation in degrees
     * @param pitch Pitch rotation in degrees
     * @param distance Maximum raycast distance
     * @return BlockHitResult within the given distance
     */
    public static BlockHitResult getBlockHitResult(float yaw, float pitch, float distance) {
        return getBlockHitResult(yaw, pitch, distance, mc.player, RaycastContext.ShapeType.VISUAL);
    }

    /**
     * Core block raycasting method with full customization.
     * 
     * @param yaw Yaw rotation in degrees
     * @param pitch Pitch rotation in degrees
     * @param distance Maximum raycast distance
     * @param from Entity to raycast from
     * @param shapeType Shape type for raycasting (VISUAL, COLLIDER, OUTLINE)
     * @return BlockHitResult with hit information, or origin if no hit
     */
    public static BlockHitResult getBlockHitResult(float yaw, float pitch, float distance, Entity from, RaycastContext.ShapeType shapeType) {
        Vec3d eyePos = from.getEyePos();
        Vec3d lookVec = RotationUtils.getRotationVector(yaw, pitch);
        Vec3d target = eyePos.add(lookVec.x * distance, lookVec.y * distance, lookVec.z * distance);

        return Optional.ofNullable(
                mc.world.raycast(new RaycastContext(eyePos, target, shapeType, RaycastContext.FluidHandling.NONE, from))
        ).orElseGet(() ->
                new BlockHitResult(new Vec3d(0.5, 1.0, 0.5), Direction.UP, BlockPos.ORIGIN, false)
        );
    }

    /**
     * Performs a raycast from player's eye position using given angles.
     * 
     * @param reach Maximum reach distance
     * @param angles Rotation angles [yaw, pitch] in degrees
     * @return HitResult containing block or entity hit information, null if angles are invalid
     */
    public static @Nullable HitResult rayCast(final double reach, final float[] angles) {
        final double eyeHeight = mc.player.getStandingEyeHeight();
        final Vec3d eyes = new Vec3d(mc.player.getX(), mc.player.getY() + eyeHeight, mc.player.getZ());
        return rayCast(reach, eyes, angles);
    }

    /**
     * Performs a raycast from a custom position using given angles.
     * 
     * @param reach Maximum reach distance
     * @param position Starting position for raycast
     * @param angles Rotation angles [yaw, pitch] in degrees
     * @return HitResult containing block hit information, null if angles are invalid (NaN)
     */
    public static @Nullable HitResult rayCast(final double reach, Vec3d position, final float[] angles) {
        // Validate rotations - prevent crashes from NaN values
        if (Float.isNaN(angles[0]) || Float.isNaN(angles[1])) {
            return null;
        }

        final Vec3d rotationVector = RotationUtils.getRotationVector(angles[0], angles[1]);
        return mc.world.raycast(new RaycastContext(
                position,
                position.add(rotationVector.x * reach, rotationVector.y * reach, rotationVector.z * reach),
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                mc.player
        ));
    }

    /**
     * Checks if a camera entity is looking at a specific target entity.
     * Uses ProjectileUtil for precise entity collision detection.
     * 
     * @param camera The entity doing the looking (usually player)
     * @param target The target entity to check
     * @param position Starting position for raycast
     * @param angles Rotation angles [yaw, pitch] in degrees
     * @param reach Maximum reach distance
     * @return HitResult if looking at target, null otherwise
     */
    public static @Nullable HitResult isLookingAt(Entity camera, Entity target, Vec3d position, final float[] angles, float reach) {
        double maxReach = Math.max(reach, reach);
        double reachSquared = MathHelper.square(maxReach);

        Vec3d rotationVec = RotationUtils.getRotationVector(angles[0], angles[1]);
        Vec3d endPos = position.add(rotationVec.x * maxReach, rotationVec.y * maxReach, rotationVec.z * maxReach);
        Box searchBox = camera.getBoundingBox().stretch(rotationVec.multiply(maxReach)).expand(1.0, 1.0, 1.0);
        
        return ProjectileUtil.raycast(
                camera,
                position,
                endPos,
                searchBox,
                (entity) -> entity.canHit() && entity.equals(target),
                reachSquared
        );
    }

    /**
     * Finds the first visible point on a block face in a specific direction.
     * Uses 0.1 step resolution for precise detection.
     * Supports wall range and regular range checks.
     * 
     * @param dir Direction to check (UP, DOWN, NORTH, SOUTH, EAST, WEST)
     * @param bp Block position to check
     * @param wallRange Maximum distance through walls
     * @param range Maximum visible distance
     * @return First visible point on the face, or null if none found
     */
    public static @Nullable Vec3d getVisibleDirectionPoint(@NotNull Direction dir, @NotNull BlockPos bp, float wallRange, float range) {
        Box faceBox = getDirectionBox(dir);

        // EAST, WEST - X is fixed
        if (faceBox.maxX - faceBox.minX == 0) {
            for (double y = faceBox.minY; y < faceBox.maxY; y += 0.1f) {
                for (double z = faceBox.minZ; z < faceBox.maxZ; z += 0.1f) {
                    Vec3d point = new Vec3d(bp.getX() + faceBox.minX, bp.getY() + y, bp.getZ() + z);

                    if (shouldSkipPoint(point, bp, wallRange, range)) {
                        continue;
                    }

                    return point;
                }
            }
        }

        // DOWN, UP - Y is fixed
        if (faceBox.maxY - faceBox.minY == 0) {
            for (double x = faceBox.minX; x < faceBox.maxX; x += 0.1f) {
                for (double z = faceBox.minZ; z < faceBox.maxZ; z += 0.1f) {
                    Vec3d point = new Vec3d(bp.getX() + x, bp.getY() + faceBox.minY, bp.getZ() + z);

                    if (shouldSkipPoint(point, bp, wallRange, range)) {
                        continue;
                    }

                    return point;
                }
            }
        }

        // NORTH, SOUTH - Z is fixed
        if (faceBox.maxZ - faceBox.minZ == 0) {
            for (double x = faceBox.minX; x < faceBox.maxX; x += 0.1f) {
                for (double y = faceBox.minY; y < faceBox.maxY; y += 0.1f) {
                    Vec3d point = new Vec3d(bp.getX() + x, bp.getY() + y, bp.getZ() + faceBox.minZ);

                    if (shouldSkipPoint(point, bp, wallRange, range)) {
                        continue;
                    }

                    return point;
                }
            }
        }

        return null;
    }

    /**
     * Gets the bounding box for a specific block face direction.
     * Uses 0.15-0.85 range to avoid edges (more stable raycasting).
     * 
     * @param dir Direction to get box for
     * @return Box representing the face area
     */
    private static @NotNull Box getDirectionBox(Direction dir) {
        return switch (dir) {
            case UP -> new Box(.15f, 1f, .15f, .85f, 1f, .85f);
            case DOWN -> new Box(.15f, 0f, .15f, .85f, 0f, .85f);
            case EAST -> new Box(1f, .15f, .15f, 1f, .85f, .85f);
            case WEST -> new Box(0f, .15f, .15f, 0f, .85f, .85f);
            case NORTH -> new Box(.15f, .15f, 0f, .85f, .85f, 0f);
            case SOUTH -> new Box(.15f, .15f, 1f, .85f, .85f, 1f);
        };
    }

    /**
     * Checks if a point should be skipped during visibility detection.
     * Performs wall range and regular range checks.
     * 
     * @param point Point to check
     * @param bp Original block position
     * @param wallRange Maximum distance through walls
     * @param range Maximum visible distance
     * @return True if point should be skipped, false if it's valid
     */
    private static boolean shouldSkipPoint(Vec3d point, BlockPos bp, float wallRange, float range) {
        RaycastContext context = new RaycastContext(
                getEyesPos(mc.player),
                point,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                mc.player
        );
        BlockHitResult result = mc.world.raycast(context);

        float distSq = squaredDistanceFromEyes(point);

        // Check if blocked by another block and outside wall range
        if (result != null
                && result.getType() == HitResult.Type.BLOCK
                && !result.getBlockPos().equals(bp)
                && distSq > wallRange * wallRange) {
            return true;
        }

        // Check if outside regular range
        return distSq > range * range;
    }

    /**
     * Calculates squared distance from player's eye position to a point.
     * More efficient than regular distance (no sqrt needed).
     * 
     * @param vec Target position
     * @return Squared distance from eyes
     */
    public static float squaredDistanceFromEyes(@NotNull Vec3d vec) {
        double dx = vec.x - mc.player.getX();
        double dz = vec.z - mc.player.getZ();
        double dy = vec.y - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
        return (float) (dx * dx + dz * dz + dy * dy);
    }

    /**
     * Gets the eye position of an entity.
     * 
     * @param entity Entity to get eye position from
     * @return Vec3d representing the entity's eye position
     */
    public static Vec3d getEyesPos(@NotNull Entity entity) {
        return entity.getPos().add(0, entity.getEyeHeight(entity.getPose()), 0);
    }

    /**
     * Simple visibility check for a block position.
     * Uses COLLIDER shape for accurate detection.
     * 
     * @param position Block position to check
     * @return True if position is visible from player
     */
    public static boolean canSee(BlockPos position) {
        return canSee(Vec3d.ofCenter(position));
    }

    /**
     * Simple visibility check for a world position.
     * 
     * @param position World position to check
     * @return True if position is visible from player
     */
    public static boolean canSee(Vec3d position) {
        RaycastContext context = new RaycastContext(
                mc.player.getEyePos(),
                position,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                mc.player
        );
        HitResult result = mc.world.raycast(context);
        return result == null || result.getType() == HitResult.Type.MISS;
    }

    /**
     * Simple visibility check for an entity.
     * Checks center of entity's bounding box.
     * 
     * @param entity Entity to check
     * @return True if entity is visible from player
     */
    public static boolean canSee(Entity entity) {
        return canSee(entity.getBoundingBox().getCenter());
    }

    /**
     * Advanced visibility check with wall range support.
     * 
     * @param position Block position to check
     * @param wallRange Maximum distance through walls
     * @param normalRange Maximum visible distance
     * @return True if position is visible within ranges
     */
    public static boolean canSeeWithRange(BlockPos position, float wallRange, float normalRange) {
        Vec3d target = Vec3d.ofCenter(position);
        float distSq = squaredDistanceFromEyes(target);

        // Outside normal range
        if (distSq > normalRange * normalRange) {
            return false;
        }

        // Check visibility
        if (canSee(target)) {
            return true;
        }

        // Check if within wall range
        return distSq <= wallRange * wallRange;
    }

    /**
     * Advanced visibility check for entities with wall range support.
     * 
     * @param entity Entity to check
     * @param wallRange Maximum distance through walls
     * @param normalRange Maximum visible distance
     * @return True if entity is visible within ranges
     */
    public static boolean canSeeEntityWithRange(Entity entity, float wallRange, float normalRange) {
        Vec3d target = entity.getBoundingBox().getCenter();
        float distSq = squaredDistanceFromEyes(target);

        // Outside normal range
        if (distSq > normalRange * normalRange) {
            return false;
        }

        // Check visibility
        if (canSee(target)) {
            return true;
        }

        // Check if within wall range
        return distSq <= wallRange * wallRange;
    }

    /**
     * Finds the first visible point on a bounding box with wall range support.
     * Uses 0.1 step resolution for precise detection (same as getVisibleDirectionPoint).
     * Scans all 6 faces of the box systematically.
     * 
     * This is THE method that AutoCrystal should use to get the exact point to rotate to.
     * It ensures rotation targets match exactly what raytrace validation finds visible.
     * 
     * @param box Bounding box to check (e.g., crystal placement position)
     * @param wallRange Maximum distance through walls
     * @param normalRange Maximum visible distance
     * @return First visible point on the box, or null if none found
     */
    public static @Nullable Vec3d getVisiblePoint(Box box, float wallRange, float normalRange) {
        // Check all 6 directions in priority order (most likely to be visible first)
        Direction[] directions = {Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN};
        
        for (Direction dir : directions) {
            Vec3d point = getVisiblePointOnFace(box, dir, wallRange, normalRange, null);
            if (point != null) {
                return point;
            }
        }
        
        return null;
    }

    /**
     * Special version for block placement that allows seeing the target block itself.
     * When placing crystals, we raytrace to the obsidian block, and hitting that block is OK.
     * 
     * Uses 0.1 step resolution for precise detection and early termination on first visible point.
     * 
     * @param box Bounding box of the target block
     * @param wallRange Maximum distance through walls
     * @param normalRange Maximum visible distance
     * @param targetBlockPos The block position we're trying to place on (hitting this block is OK)
     * @return First visible point on the box, or null if none found
     */
    public static @Nullable Vec3d getVisiblePointForPlacement(Box box, BlockPos targetBlockPos, float wallRange, float normalRange) {
        // Scan all faces in priority order - early return on first visible point
        Direction[] directions = {Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN};
        
        for (Direction dir : directions) {
            Vec3d point = getVisiblePointOnFace(box, dir, wallRange, normalRange, targetBlockPos);
            if (point != null) {
                return point; // Found visible point, return immediately
            }
        }
        
        return null;
    }

    /**
     * Finds the first visible point on a specific face of a bounding box.
     * Uses 0.1 step resolution for precise detection.
     * 
     * @param box Bounding box to check
     * @param dir Direction/face to scan
     * @param wallRange Maximum distance through walls
     * @param normalRange Maximum visible distance
     * @param targetBlockPos If not null, hitting this block position is considered visible (for placement)
     * @return First visible point on the face, or null if none found
     */
    private static @Nullable Vec3d getVisiblePointOnFace(Box box, Direction dir, float wallRange, float normalRange, @Nullable BlockPos targetBlockPos) {
        // Get face bounds (using 0.15-0.85 range to avoid edges, same as getDirectionBox)
        double minU = 0.15, maxU = 0.85;
        double minV = 0.15, maxV = 0.85;
        
        // EAST, WEST - X is fixed
        if (dir == Direction.EAST || dir == Direction.WEST) {
            double x = dir == Direction.EAST ? box.maxX : box.minX;
            for (double y = box.minY + minU * (box.maxY - box.minY); y < box.minY + maxU * (box.maxY - box.minY); y += 0.1) {
                for (double z = box.minZ + minV * (box.maxZ - box.minZ); z < box.minZ + maxV * (box.maxZ - box.minZ); z += 0.1) {
                    Vec3d point = new Vec3d(x, y, z);
                    if (isPointVisibleForPlacement(point, wallRange, normalRange, targetBlockPos)) {
                        return point;
                    }
                }
            }
        }
        
        // DOWN, UP - Y is fixed
        if (dir == Direction.DOWN || dir == Direction.UP) {
            double y = dir == Direction.UP ? box.maxY : box.minY;
            for (double x = box.minX + minU * (box.maxX - box.minX); x < box.minX + maxU * (box.maxX - box.minX); x += 0.1) {
                for (double z = box.minZ + minV * (box.maxZ - box.minZ); z < box.minZ + maxV * (box.maxZ - box.minZ); z += 0.1) {
                    Vec3d point = new Vec3d(x, y, z);
                    if (isPointVisibleForPlacement(point, wallRange, normalRange, targetBlockPos)) {
                        return point;
                    }
                }
            }
        }
        
        // NORTH, SOUTH - Z is fixed
        if (dir == Direction.NORTH || dir == Direction.SOUTH) {
            double z = dir == Direction.SOUTH ? box.maxZ : box.minZ;
            for (double x = box.minX + minU * (box.maxX - box.minX); x < box.minX + maxU * (box.maxX - box.minX); x += 0.1) {
                for (double y = box.minY + minV * (box.maxY - box.minY); y < box.minY + maxV * (box.maxY - box.minY); y += 0.1) {
                    Vec3d point = new Vec3d(x, y, z);
                    if (isPointVisibleForPlacement(point, wallRange, normalRange, targetBlockPos)) {
                        return point;
                    }
                }
            }
        }
        
        return null;
    }

    /**
     * Checks if a specific point is visible within wall range and normal range.
     * Used internally by getVisiblePoint.
     * 
     * @param point Point to check
     * @param wallRange Maximum distance through walls
     * @param normalRange Maximum visible distance
     * @return True if point is visible within ranges
     */
    private static boolean isPointVisible(Vec3d point, float wallRange, float normalRange) {
        return isPointVisibleForPlacement(point, wallRange, normalRange, null);
    }

    /**
     * Checks if a specific point is visible for placement purposes.
     * If targetBlockPos is provided, hitting that specific block is considered visible.
     * 
     * @param point Point to check
     * @param wallRange Maximum distance through walls
     * @param normalRange Maximum visible distance
     * @param targetBlockPos If not null, hitting this block position is OK (for placement)
     * @return True if point is visible within ranges
     */
    private static boolean isPointVisibleForPlacement(Vec3d point, float wallRange, float normalRange, @Nullable BlockPos targetBlockPos) {
        float distSq = squaredDistanceFromEyes(point);
        
        // Outside normal range
        if (distSq > normalRange * normalRange) {
            return false;
        }
        
        // Check direct visibility
        RaycastContext context = new RaycastContext(
                getEyesPos(mc.player),
                point,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                mc.player
        );
        HitResult result = mc.world.raycast(context);
        
        // If no block hit or hit is on the target itself, it's visible
        if (result == null || result.getType() == HitResult.Type.MISS) {
            return true;
        }
        
        // If blocked by a block
        if (result.getType() == HitResult.Type.BLOCK && result instanceof BlockHitResult blockHitResult) {
            BlockPos hitPos = blockHitResult.getBlockPos();
            
            // SPECIAL CASE: If we're checking for placement and hit the target block itself
            if (targetBlockPos != null && hitPos.equals(targetBlockPos)) {
                // Additional check: make sure we actually hit the point's face, not passed through
                // If hit position is significantly different from point, we didn't actually see it
                Vec3d hitVec = blockHitResult.getPos();
                double distanceToHit = point.squaredDistanceTo(hitVec);
                
                // If hit point is very close to our target point, it's visible
                // Otherwise, we hit the block from wrong side (e.g., looking up at bottom of block)
                if (distanceToHit < 0.01) { // Within 0.1 blocks
                    return true;
                }
            }
            
            // Otherwise, check if within wall range
            return distSq <= wallRange * wallRange;
        }
        
        return false;
    }

    /**
     * Finds the first visible point on an entity's bounding box with wall range support.
     * This is THE method that AutoCrystal should use to get the exact point to rotate to when breaking crystals.
     * 
     * @param entity Entity to check (e.g., crystal to break)
     * @param wallRange Maximum distance through walls
     * @param normalRange Maximum visible distance
     * @return First visible point on the entity, or null if none found
     */
    public static @Nullable Vec3d getVisiblePointForEntity(Entity entity, float wallRange, float normalRange) {
        return getVisiblePoint(entity.getBoundingBox(), wallRange, normalRange);
    }
}
