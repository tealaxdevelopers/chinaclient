 

















package grim.mixins;

import a.P2;
import grim.mixin.Mixin;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

@Mixin(target = "net.minecraft.core.Direction")
public abstract class DirectionMixin {
    
    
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

}
