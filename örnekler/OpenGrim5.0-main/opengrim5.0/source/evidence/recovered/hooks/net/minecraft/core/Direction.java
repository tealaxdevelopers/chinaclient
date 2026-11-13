 
















package net.minecraft.core;

import a.P2;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Contract;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public enum Direction implements StringRepresentable
{
    DOWN(0, 1, -1, "down", AxisDirection.NEGATIVE, Axis.Y, new Vec3i(0, -1, 0)),
    UP(1, 0, -1, "up", AxisDirection.POSITIVE, Axis.Y, new Vec3i(0, 1, 0)),
    NORTH(2, 3, 2, "north", AxisDirection.NEGATIVE, Axis.Z, new Vec3i(0, 0, -1)),
    SOUTH(3, 2, 0, "south", AxisDirection.POSITIVE, Axis.Z, new Vec3i(0, 0, 1)),
    WEST(4, 5, 1, "west", AxisDirection.NEGATIVE, Axis.X, new Vec3i(-1, 0, 0)),
    EAST(5, 4, 3, "east", AxisDirection.POSITIVE, Axis.X, new Vec3i(1, 0, 0));

    public static final StringRepresentable.EnumCodec<Direction> CODEC;
    public static final Codec<Direction> VERTICAL_CODEC;
    public static final IntFunction<Direction> BY_ID;
    public static final StreamCodec<ByteBuf, Direction> STREAM_CODEC;
    @Deprecated
    public static final Codec<Direction> LEGACY_ID_CODEC;
    @Deprecated
    public static final Codec<Direction> LEGACY_ID_CODEC_2D;
    private static final ImmutableList<Axis> YXZ_AXIS_ORDER;
    private static final ImmutableList<Axis> YZX_AXIS_ORDER;
    private final int data3d;
    private final int oppositeIndex;
    private final int data2d;
    private final String name;
    private final Axis axis;
    private final AxisDirection axisDirection;
    private final Vec3i normal;
    private final Vec3 normalVec3;
    private final Vector3fc normalVec3f;
    private static final Direction[] VALUES;
    private static final Direction[] BY_3D_DATA;
    private static final Direction[] BY_2D_DATA;

    public String getName() {
        return this.name;
    }

    private Direction(int n2, int n3, int n4, String string2, AxisDirection axisDirection, Axis axis, Vec3i vec3i) {
        this.data3d = n2;
        this.data2d = n4;
        this.oppositeIndex = n3;
        this.name = string2;
        this.axis = axis;
        this.axisDirection = axisDirection;
        this.normal = vec3i;
        this.normalVec3 = Vec3.atLowerCornerOf((Vec3i)vec3i);
        this.normalVec3f = new Vector3f((float)vec3i.getX(), (float)vec3i.getY(), (float)vec3i.getZ());
    }

    static {
        CODEC = StringRepresentable.fromEnum(Direction::values);
        VERTICAL_CODEC = CODEC.validate(Direction::verifyVertical);
        BY_ID = ByIdMap.continuous(Direction::get3DDataValue, (Object[])Direction.values(), (ByIdMap.OutOfBoundsStrategy)ByIdMap.OutOfBoundsStrategy.WRAP);
        STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Direction::get3DDataValue);
        LEGACY_ID_CODEC = Codec.BYTE.xmap(Direction::from3DDataValue, direction -> (byte)direction.get3DDataValue());
        LEGACY_ID_CODEC_2D = Codec.BYTE.xmap(Direction::from2DDataValue, direction -> (byte)direction.get2DDataValue());
        YXZ_AXIS_ORDER = ImmutableList.of((Object)Axis.Y, (Object)Axis.X, (Object)Axis.Z);
        YZX_AXIS_ORDER = ImmutableList.of((Object)Axis.Y, (Object)Axis.Z, (Object)Axis.X);
        VALUES = Direction.values();
        BY_3D_DATA = (Direction[])Arrays.stream(VALUES).sorted(Comparator.comparingInt(direction -> direction.data3d)).toArray(Direction[]::new);
        BY_2D_DATA = (Direction[])Arrays.stream(VALUES).filter(direction -> direction.getAxis().isHorizontal()).sorted(Comparator.comparingInt(direction -> direction.data2d)).toArray(Direction[]::new);
    }

    public static Direction get(AxisDirection axisDirection, Axis axis) {
        for (Direction direction : VALUES) {
            if (direction.getAxisDirection() != axisDirection || direction.getAxis() != axis) continue;
            return direction;
        }
        throw new IllegalArgumentException("No such direction: " + String.valueOf(axisDirection) + " " + String.valueOf(axis));
    }

    public String toString() {
        return this.name;
    }

    public static Stream<Direction> stream() {
        return Stream.of(VALUES);
    }

    public Vector3f step() {
        return new Vector3f(this.normalVec3f);
    }

    public static Direction rotate(Matrix4fc matrix4fc, Direction direction) {
        Vector3f vector3f = matrix4fc.transformDirection(direction.normalVec3f, new Vector3f());
        return Direction.getApproximateNearest(vector3f.x(), vector3f.y(), vector3f.z());
    }

    public static Direction getRandom(RandomSource randomSource) {
        return (Direction)((Object)Util.getRandom((Object[])VALUES, (RandomSource)randomSource));
    }

    public String getSerializedName() {
        return this.name;
    }

    public Quaternionf getRotation() {
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> new Quaternionf().rotationX((float)Math.PI);
            case 1 -> new Quaternionf();
            case 2 -> new Quaternionf().rotationXYZ(1.5707964f, 0.0f, (float)Math.PI);
            case 3 -> new Quaternionf().rotationX(1.5707964f);
            case 4 -> new Quaternionf().rotationXYZ(1.5707964f, 0.0f, 1.5707964f);
            case 5 -> new Quaternionf().rotationXYZ(1.5707964f, 0.0f, -1.5707964f);
        };
    }

    public static Direction byName(String string) {
        return (Direction)CODEC.byName(string);
    }

    public Direction getCounterClockWise(Axis axis) {
        return switch (axis.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (this == WEST || this == EAST) {
                    yield this;
                }
                yield this.getCounterClockWiseX();
            }
            case 1 -> {
                if (this == UP || this == DOWN) {
                    yield this;
                }
                yield this.getCounterClockWise();
            }
            case 2 -> this == NORTH || this == SOUTH ? this : this.getCounterClockWiseZ();
        };
    }

    public Direction getCounterClockWise() {
        return switch (this.ordinal()) {
            case 2 -> WEST;
            case 5 -> NORTH;
            case 3 -> EAST;
            case 4 -> SOUTH;
            default -> throw new IllegalStateException("Unable to get CCW facing of " + String.valueOf((Object)this));
        };
    }

    public Direction getOpposite() {
        return Direction.from3DDataValue(this.oppositeIndex);
    }

    public Vec3i getUnitVec3i() {
        return this.normal;
    }

    public boolean isFacingAngle(float f) {
        float f2 = f * ((float)Math.PI / 180);
        float f3 = -Mth.sin((double)f2);
        float f4 = Mth.cos((double)f2);
        return (float)this.normal.getX() * f3 + (float)this.normal.getZ() * f4 > 0.0f;
    }

    private Direction getCounterClockWiseX() {
        return switch (this.ordinal()) {
            case 1 -> SOUTH;
            case 3 -> DOWN;
            case 0 -> NORTH;
            case 2 -> UP;
            default -> throw new IllegalStateException("Unable to get X-rotated facing of " + String.valueOf((Object)this));
        };
    }

    public int get3DDataValue() {
        return this.data3d;
    }

    public AxisDirection getAxisDirection() {
        return this.axisDirection;
    }

    public static Direction getFacingAxis(Entity entity, Axis axis) {
        return switch (axis.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                float local3_2 = 1.0f;
                Entity local2_4 = entity;
                if (EAST.isFacingAngle(P2.d((Entity)local2_4, (float)local3_2))) {
                    yield EAST;
                }
                yield WEST;
            }
            case 2 -> {
                float local3_3 = 1.0f;
                Entity local2_5 = entity;
                if (SOUTH.isFacingAngle(P2.d((Entity)local2_5, (float)local3_3))) {
                    yield SOUTH;
                }
                yield NORTH;
            }
            case 1 -> {
                float local5_6 = 1.0f;
                Entity local4_7 = entity;
                yield P2.Y((Entity)local4_7, (float)local5_6) < 0.0f ? UP : DOWN;
            }
        };
    }

    public static Direction getApproximateNearest(double d, double d2, double d3) {
        return Direction.getApproximateNearest((float)d, (float)d2, (float)d3);
    }

    public static Direction getApproximateNearest(Vec3 vec3) {
        return Direction.getApproximateNearest(vec3.x, vec3.y, vec3.z);
    }

    public static Direction getApproximateNearest(float f, float f2, float f3) {
        if (f == 0.0f && f2 == 0.0f && f3 == 0.0f) {
            return NORTH;
        }
        float f4 = Math.abs(f2);
        float f5 = Math.abs(f3);
        float f6 = Math.abs(f);
        if (f4 >= f5) {
            if (f4 >= f6) {
                if (f2 <= 0.0f) {
                    return DOWN;
                }
                return UP;
            }
        } else if (f5 >= f6) {
            if (f3 <= 0.0f) {
                return NORTH;
            }
            return SOUTH;
        }
        if (f <= 0.0f) {
            return WEST;
        }
        return EAST;
    }

    public int get2DDataValue() {
        return this.data2d;
    }

    public Vec3 getUnitVec3() {
        return this.normalVec3;
    }

    public static ImmutableList<Axis> axisStepOrder(Vec3 vec3) {
        if (Math.abs(vec3.x) < Math.abs(vec3.z)) {
            return YZX_AXIS_ORDER;
        }
        return YXZ_AXIS_ORDER;
    }

    public static Collection<Direction> allShuffled(RandomSource randomSource) {
        return Util.shuffledCopy((Object[])Direction.values(), (RandomSource)randomSource);
    }

    private static Direction[] makeDirectionArray(Direction direction, Direction direction2, Direction direction3) {
        return new Direction[]{direction, direction2, direction3, direction3.getOpposite(), direction2.getOpposite(), direction.getOpposite()};
    }

    private Direction getClockWiseZ() {
        return switch (this.ordinal()) {
            case 1 -> EAST;
            case 5 -> DOWN;
            case 0 -> WEST;
            case 4 -> UP;
            default -> throw new IllegalStateException("Unable to get Z-rotated facing of " + String.valueOf((Object)this));
        };
    }

    private Direction getCounterClockWiseZ() {
        return switch (this.ordinal()) {
            case 1 -> WEST;
            case 4 -> DOWN;
            case 0 -> EAST;
            case 5 -> UP;
            default -> throw new IllegalStateException("Unable to get Z-rotated facing of " + String.valueOf((Object)this));
        };
    }

    public Vector3fc getUnitVec3f() {
        return this.normalVec3f;
    }

    private Direction getClockWiseX() {
        return switch (this.ordinal()) {
            case 1 -> NORTH;
            case 2 -> DOWN;
            case 0 -> SOUTH;
            case 3 -> UP;
            default -> throw new IllegalStateException("Unable to get X-rotated facing of " + String.valueOf((Object)this));
        };
    }

    public static Direction from3DDataValue(int n) {
        return BY_3D_DATA[Mth.abs((int)(n % BY_3D_DATA.length))];
    }

    public Direction getClockWise(Axis axis) {
        return switch (axis.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (this == WEST || this == EAST) {
                    yield this;
                }
                yield this.getClockWiseX();
            }
            case 1 -> {
                if (this == UP || this == DOWN) {
                    yield this;
                }
                yield this.getClockWise();
            }
            case 2 -> this == NORTH || this == SOUTH ? this : this.getClockWiseZ();
        };
    }

    public Direction getClockWise() {
        return switch (this.ordinal()) {
            case 2 -> EAST;
            case 5 -> SOUTH;
            case 3 -> WEST;
            case 4 -> NORTH;
            default -> throw new IllegalStateException("Unable to get Y-rotated facing of " + String.valueOf((Object)this));
        };
    }

    private static DataResult<Direction> verifyVertical(Direction direction) {
        return direction.getAxis().isVertical() ? DataResult.success((Object)((Object)direction)) : DataResult.error(() -> "Expected a vertical direction");
    }

    public static Direction[] orderedByNearest(Entity entity) {
        Direction direction;
        float f = 1.0f;
        Entity entity2 = entity;
        float f2 = P2.Y((Entity)entity2, (float)f) * ((float)Math.PI / 180);
        float f3 = 1.0f;
        Entity entity3 = entity;
        float f4 = -P2.d((Entity)entity3, (float)f3) * ((float)Math.PI / 180);
        float f5 = Mth.sin((double)f2);
        float f6 = Mth.cos((double)f2);
        float f7 = Mth.sin((double)f4);
        float f8 = Mth.cos((double)f4);
        boolean bl = f7 > 0.0f;
        boolean bl2 = f5 < 0.0f;
        boolean bl3 = f8 > 0.0f;
        float f9 = bl ? f7 : -f7;
        float f10 = bl2 ? -f5 : f5;
        float f11 = bl3 ? f8 : -f8;
        float f12 = f9 * f6;
        float f13 = f11 * f6;
        Direction direction2 = bl ? EAST : WEST;
        Direction direction3 = bl2 ? UP : DOWN;
        Direction direction4 = direction = bl3 ? SOUTH : NORTH;
        if (f9 > f11) {
            if (f10 > f12) {
                return Direction.makeDirectionArray(direction3, direction2, direction);
            }
            if (f13 > f10) {
                return Direction.makeDirectionArray(direction2, direction, direction3);
            }
            return Direction.makeDirectionArray(direction2, direction3, direction);
        }
        if (f10 > f13) {
            return Direction.makeDirectionArray(direction3, direction, direction2);
        }
        if (f12 > f10) {
            return Direction.makeDirectionArray(direction, direction2, direction3);
        }
        return Direction.makeDirectionArray(direction, direction3, direction2);
    }

    public static Direction from2DDataValue(int n) {
        return BY_2D_DATA[Mth.abs((int)(n % BY_2D_DATA.length))];
    }

    public static Direction fromAxisAndDirection(Axis axis, AxisDirection axisDirection) {
        return switch (axis.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (axisDirection == AxisDirection.POSITIVE) {
                    yield EAST;
                }
                yield WEST;
            }
            case 1 -> {
                if (axisDirection == AxisDirection.POSITIVE) {
                    yield UP;
                }
                yield DOWN;
            }
            case 2 -> axisDirection == AxisDirection.POSITIVE ? SOUTH : NORTH;
        };
    }

    public int getStepX() {
        return this.normal.getX();
    }

    public int getStepZ() {
        return this.normal.getZ();
    }

    public Axis getAxis() {
        return this.axis;
    }

    public int getStepY() {
        return this.normal.getY();
    }

    public static Direction fromYRot(double d) {
        return Direction.from2DDataValue(Mth.floor((double)(d / 90.0 + 0.5)) & 3);
    }

    @Contract(value="_,_,_,!null->!null;_,_,_,_->_")
    public static Direction getNearest(int n, int n2, int n3, Direction direction) {
        int n4 = Math.abs(n);
        int n5 = Math.abs(n2);
        int n6 = Math.abs(n3);
        if (n4 > n6 && n4 > n5) {
            return n < 0 ? WEST : EAST;
        }
        if (n6 > n4 && n6 > n5) {
            return n3 < 0 ? NORTH : SOUTH;
        }
        if (n5 > n4 && n5 > n6) {
            return n2 < 0 ? DOWN : UP;
        }
        return direction;
    }

    @Contract(value="_,!null->!null;_,_->_")
    public static Direction getNearest(Vec3i vec3i, Direction direction) {
        return Direction.getNearest(vec3i.getX(), vec3i.getY(), vec3i.getZ(), direction);
    }

    public static float getYRot(Direction direction) {
        return switch (direction.ordinal()) {
            case 2 -> 180.0f;
            case 3 -> 0.0f;
            case 4 -> 90.0f;
            case 5 -> -90.0f;
            default -> throw new IllegalStateException("No y-Rot for vertical axis: " + String.valueOf((Object)direction));
        };
    }

    public float toYRot() {
        return (this.data2d & 3) * 90;
    }
}