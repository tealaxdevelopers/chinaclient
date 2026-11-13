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

    public Vec3d center() {
        return new Vec3d(x + 0.5, y + 0.5, z + 0.5);
    }

    public double squaredDistanceTo(BlockPos other) {
        double dx = x - other.x;
        double dy = y - other.y;
        double dz = z - other.z;
        return dx * dx + dy * dy + dz * dz;
    }
}
