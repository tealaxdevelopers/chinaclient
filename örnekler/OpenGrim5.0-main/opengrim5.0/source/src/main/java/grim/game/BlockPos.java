package grim.game;

import grim.render.Vec3d;

public record BlockPos(int x, int y, int z) {
    public BlockPos down() {
        return new BlockPos(x, y - 1, z);
    }

    public BlockPos up() {
        return new BlockPos(x, y + 1, z);
    }

    public BlockPos north() {
        return new BlockPos(x, y, z - 1);
    }

    public BlockPos south() {
        return new BlockPos(x, y, z + 1);
    }

    public BlockPos west() {
        return new BlockPos(x - 1, y, z);
    }

    public BlockPos east() {
        return new BlockPos(x + 1, y, z);
    }

    public BlockPos add(int dx, int dy, int dz) {
        return new BlockPos(x + dx, y + dy, z + dz);
    }

    public BlockPos offset(int dx, int dy, int dz) {
        return add(dx, dy, dz);
    }

    public BlockPos up(int distance) {
        return new BlockPos(x, y + distance, z);
    }

    public BlockPos down(int distance) {
        return new BlockPos(x, y - distance, z);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    public Vec3d center() {
        return new Vec3d(x + 0.5, y + 0.5, z + 0.5);
    }

    public double squaredDistanceTo(BlockPos other) {
        double dx = x - other.x;
        double dy = y - other.y;
        double dz = z - other.z;
        return dx * dx + dy * dy + dz * dz;
    }

    public double distanceTo(BlockPos other) {
        return Math.sqrt(squaredDistanceTo(other));
    }

    public Vec3d toVec3d() {
        return new Vec3d(x, y, z);
    }

    public double distanceTo(Vec3d point) {
        return center().distanceTo(point);
    }
}
