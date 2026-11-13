package grim.game;

import grim.render.Box;
import grim.render.Vec3d;

import java.util.UUID;

public class Entity {
    private final int id;
    private final UUID uuid;
    private String name;
    private Vec3d pos = new Vec3d(0, 0, 0);
    private Vec3d velocity = new Vec3d(0, 0, 0);
    private Box box = new Box(0, 0, 0, 0, 0, 0);
    private boolean alive = true;
    private boolean invisible;
    private boolean sneaking;
    private boolean onGround;
    private float yaw;
    private float pitch;

    public Entity(int id, String name) {
        this.id = id;
        this.uuid = UUID.nameUUIDFromBytes(("entity-" + id).getBytes());
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Vec3d getPos() {
        return pos;
    }

    public void setPos(Vec3d pos) {
        this.pos = pos;
    }

    public Vec3d getVelocity() {
        return velocity;
    }

    public void setVelocity(Vec3d velocity) {
        this.velocity = velocity;
    }

    public Box getBox() {
        return box;
    }

    public Box getBox(float tickDelta) {
        return box;
    }

    public void setBox(Box box) {
        this.box = box;
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    public boolean isPlayer() {
        return false;
    }

    public boolean isInvisible() {
        return invisible;
    }

    public void setInvisible(boolean invisible) {
        this.invisible = invisible;
    }

    public boolean isSneaking() {
        return sneaking;
    }

    public void setSneaking(boolean sneaking) {
        this.sneaking = sneaking;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public double distanceTo(Entity other) {
        return pos.distanceTo(other.pos);
    }

    public double squaredDistanceTo(Entity other) {
        return pos.squaredDistanceTo(other.pos);
    }

    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }
}
