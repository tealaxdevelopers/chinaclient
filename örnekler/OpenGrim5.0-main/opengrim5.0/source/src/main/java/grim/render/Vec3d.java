package grim.render;

 
public final class Vec3d {
    public final double x;
    public final double y;
    public final double z;

    public Vec3d(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vec3d add(double x, double y, double z) {
        return new Vec3d(this.x + x, this.y + y, this.z + z);
    }

    public Vec3d add(Vec3d other) {
        return add(other.x, other.y, other.z);
    }

    public Vec3d subtract(Vec3d other) {
        return new Vec3d(x - other.x, y - other.y, z - other.z);
    }

    public Vec3d subtract(double x, double y, double z) {
        return new Vec3d(this.x - x, this.y - y, this.z - z);
    }

    public Vec3d multiply(double factor) {
        return new Vec3d(x * factor, y * factor, z * factor);
    }

    public Vec3d scale(double factor) {
        return multiply(factor);
    }

    public double length() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    public double distanceTo(Vec3d other) {
        return subtract(other).length();
    }

    public double squaredDistanceTo(Vec3d other) {
        double dx = x - other.x;
        double dy = y - other.y;
        double dz = z - other.z;
        return dx * dx + dy * dy + dz * dz;
    }

    public Vec3d normalize() {
        double length = length();
        return length < 1.0e-6 ? new Vec3d(0, 0, 0) : multiply(1.0 / length);
    }

    public double dot(Vec3d other) {
        return x * other.x + y * other.y + z * other.z;
    }

    public Vec3d cross(Vec3d other) {
        return new Vec3d(y * other.z - z * other.y, z * other.x - x * other.z, x * other.y - y * other.x);
    }

    public Vec3d withY(double value) {
        return new Vec3d(x, value, z);
    }

    public Vec3d withX(double value) {
        return new Vec3d(value, y, z);
    }

    public Vec3d withZ(double value) {
        return new Vec3d(x, y, value);
    }

    public double horizontalLength() {
        return Math.sqrt(x * x + z * z);
    }
}
