 
















package net.minecraft.world.entity.projectile;

import a.J_;
import a.Li;
import a.su;
import b.b;
import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class ProjectileUtil {
    public static final float DEFAULT_ENTITY_HIT_RESULT_MARGIN = 0.3f;

    public static EntityHitResult getEntityHitResult(Entity entity, Vec3 vec3, Vec3 vec32, AABB aABB, Predicate<Entity> predicate, double d) {
        Level level = entity.level();
        double d2 = d;
        Entity entity2 = null;
        Vec3 vec33 = null;
        Iterator iterator = level.getEntities(entity, aABB, predicate).iterator();
        while (iterator.hasNext()) {
            Vec3 vec34;
            double d3;
            Entity entity3;
            Entity entity4 = entity3 = (Entity)iterator.next();
            AABB aABB2 = Li.h(entity, entity4).inflate((double)entity3.getPickRadius());
            Optional optional = aABB2.clip(vec3, vec32);
            if (aABB2.contains(vec3)) {
                if (!(d2 >= 0.0) || !entity3.canBePickedFromInside()) continue;
                entity2 = entity3;
                vec33 = optional.orElse(vec3);
                d2 = 0.0;
                continue;
            }
            if (!optional.isPresent() || !((d3 = vec3.distanceToSqr(vec34 = (Vec3)optional.get())) < d2) && d2 != 0.0) continue;
            if (entity3.getRootVehicle() == entity.getRootVehicle()) {
                if (d2 != 0.0) continue;
                entity2 = entity3;
                vec33 = vec34;
                continue;
            }
            entity2 = entity3;
            vec33 = vec34;
            d2 = d3;
        }
        if (entity2 == null) {
            EntityHitResult entityHitResult = null;
            b b2 = new b(true, entityHitResult);
            EntityHitResult entityHitResult2 = (EntityHitResult)b2.b();
            if (entityHitResult2 != null) {
                Entity entity5 = entityHitResult2.getEntity();
                J_ j_ = new J_(su.f((Entity)entity5));
                j_.R();
                if (j_.w()) {
                    b2.d(null);
                }
            }
            return b2.a() ? (EntityHitResult)b2.b() : entityHitResult;
        }
        EntityHitResult entityHitResult = new EntityHitResult(entity2, vec33);
        b b3 = new b(true, (Object)entityHitResult);
        EntityHitResult entityHitResult3 = (EntityHitResult)b3.b();
        if (entityHitResult3 != null) {
            Entity entity6 = entityHitResult3.getEntity();
            J_ j_ = new J_(su.f((Entity)entity6));
            j_.R();
            if (j_.w()) {
                b3.d(null);
            }
        }
        return b3.a() ? (EntityHitResult)b3.b() : entityHitResult;
    }

    public static EntityHitResult getEntityHitResult(Level level, Projectile projectile, Vec3 vec3, Vec3 vec32, AABB aABB, Predicate<Entity> predicate) {
        return ProjectileUtil.getEntityHitResult(level, (Entity)projectile, vec3, vec32, aABB, predicate, ProjectileUtil.computeMargin((Entity)projectile));
    }

    public static EntityHitResult getEntityHitResult(Level level, Entity entity, Vec3 vec3, Vec3 vec32, AABB aABB, Predicate<Entity> predicate, float f) {
        double d = Double.MAX_VALUE;
        Optional optional = Optional.empty();
        Entity entity2 = null;
        for (Entity entity3 : level.getEntities(entity, aABB, predicate)) {
            double d2;
            Entity entity4 = entity3;
            AABB aABB2 = Li.h(entity, entity4).inflate((double)f);
            Optional optional2 = aABB2.clip(vec3, vec32);
            if (!optional2.isPresent() || !((d2 = vec3.distanceToSqr((Vec3)optional2.get())) < d)) continue;
            entity2 = entity3;
            d = d2;
            optional = optional2;
        }
        if (entity2 == null) {
            return null;
        }
        return new EntityHitResult(entity2, (Vec3)optional.get());
    }

    public static Collection<EntityHitResult> getManyEntityHitResult(Level level, Entity entity, Vec3 vec3, Vec3 vec32, AABB aABB, Predicate<Entity> predicate, boolean bl) {
        return ProjectileUtil.getManyEntityHitResult(level, entity, vec3, vec32, aABB, predicate, ProjectileUtil.computeMargin(entity), ClipContext.Block.COLLIDER, bl);
    }

    public static Collection<EntityHitResult> getManyEntityHitResult(Level level, Entity entity, Vec3 vec3, Vec3 vec32, AABB aABB, Predicate<Entity> predicate, float f, ClipContext.Block block, boolean bl) {
        ArrayList<EntityHitResult> arrayList = new ArrayList<EntityHitResult>();
        Iterator iterator = level.getEntities(entity, aABB, predicate).iterator();
        while (iterator.hasNext()) {
            Optional optional;
            Vec3 vec33;
            Optional optional2;
            Entity entity2;
            Entity entity3 = entity2 = (Entity)iterator.next();
            AABB aABB2 = Li.h(entity, entity3);
            if (bl && aABB2.contains(vec3)) {
                arrayList.add(new EntityHitResult(entity2, vec3));
                continue;
            }
            Optional optional3 = aABB2.clip(vec3, vec32);
            if (optional3.isPresent()) {
                arrayList.add(new EntityHitResult(entity2, (Vec3)optional3.get()));
                continue;
            }
            if ((double)f <= 0.0 || (optional2 = aABB2.inflate((double)f).clip(vec3, vec32)).isEmpty()) continue;
            Vec3 vec34 = (Vec3)optional2.get();
            BlockHitResult blockHitResult = level.clipIncludingBorder(new ClipContext(vec34, vec33 = aABB2.getCenter(), block, ClipContext.Fluid.NONE, entity));
            if (blockHitResult.getType() != HitResult.Type.MISS) {
                vec33 = blockHitResult.getLocation();
            }
            if (!(optional = Li.h(entity, entity3 = entity2).clip(vec34, vec33)).isPresent()) continue;
            arrayList.add(new EntityHitResult(entity2, (Vec3)optional.get()));
        }
        return arrayList;
    }

    public static InteractionHand getWeaponHoldingHand(LivingEntity livingEntity, Item item) {
        return livingEntity.getMainHandItem().is(item) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    public static AbstractArrow getMobArrow(LivingEntity livingEntity, ItemStack itemStack, float f, ItemStack itemStack2) {
        ArrowItem arrowItem = (ArrowItem)(itemStack.getItem() instanceof ArrowItem ? itemStack.getItem() : Items.ARROW);
        AbstractArrow abstractArrow = arrowItem.createArrow(livingEntity.level(), itemStack, livingEntity, itemStack2);
        abstractArrow.setBaseDamageFromMob(f);
        return abstractArrow;
    }

    public static void rotateTowardsMovement(Entity entity, float f) {
        Vec3 vec3 = entity.getDeltaMovement();
        if (vec3.lengthSqr() == 0.0) {
            return;
        }
        double d = vec3.horizontalDistance();
        entity.setYRot((float)(Mth.atan2((double)vec3.z, (double)vec3.x) * 57.2957763671875) + 90.0f);
        entity.setXRot((float)(Mth.atan2((double)d, (double)vec3.y) * 57.2957763671875) - 90.0f);
        while (entity.getXRot() - entity.xRotO < -180.0f) {
            entity.xRotO -= 360.0f;
        }
        while (entity.getXRot() - entity.xRotO >= 180.0f) {
            entity.xRotO += 360.0f;
        }
        while (entity.getYRot() - entity.yRotO < -180.0f) {
            entity.yRotO -= 360.0f;
        }
        while (entity.getYRot() - entity.yRotO >= 180.0f) {
            entity.yRotO += 360.0f;
        }
        entity.setXRot(Mth.lerp((float)f, (float)entity.xRotO, (float)entity.getXRot()));
        entity.setYRot(Mth.lerp((float)f, (float)entity.yRotO, (float)entity.getYRot()));
    }

    public static HitResult getHitResultOnMoveVector(Entity entity, Predicate<Entity> predicate) {
        Vec3 vec3 = entity.getDeltaMovement();
        Level level = entity.level();
        Vec3 vec32 = entity.position();
        return ProjectileUtil.getHitResult(vec32, entity, predicate, vec3, level, ProjectileUtil.computeMargin(entity), ClipContext.Block.COLLIDER);
    }

    public static HitResult getHitResultOnMoveVector(Entity entity, Predicate<Entity> predicate, ClipContext.Block block) {
        Vec3 vec3 = entity.getDeltaMovement();
        Level level = entity.level();
        Vec3 vec32 = entity.position();
        return ProjectileUtil.getHitResult(vec32, entity, predicate, vec3, level, ProjectileUtil.computeMargin(entity), block);
    }

    public static float computeMargin(Entity entity) {
        return Math.max(0.0f, Math.min(0.3f, (float)(entity.tickCount - 2) / 20.0f));
    }

    private static Either<BlockHitResult, Collection<EntityHitResult>> getHitEntitiesAlong(Entity entity, Vec3 vec3, Vec3 vec32, Predicate<Entity> predicate, Vec3 vec33, float f, ClipContext.Block block) {
        Level level = entity.level();
        BlockHitResult blockHitResult = level.clipIncludingBorder(new ClipContext(vec3, vec33, block, ClipContext.Fluid.NONE, entity));
        if (blockHitResult.getType() != HitResult.Type.MISS && vec3.distanceToSqr(vec33 = blockHitResult.getLocation()) < vec3.distanceToSqr(vec32)) {
            return Either.left((Object)blockHitResult);
        }
        AABB aABB = AABB.ofSize((Vec3)vec32, (double)f, (double)f, (double)f).expandTowards(vec33.subtract(vec32)).inflate(1.0);
        Collection<EntityHitResult> collection = ProjectileUtil.getManyEntityHitResult(level, entity, vec32, vec33, aABB, predicate, f, block, true);
        if (!collection.isEmpty()) {
            return Either.right(collection);
        }
        return Either.left((Object)blockHitResult);
    }

    public static Either<BlockHitResult, Collection<EntityHitResult>> getHitEntitiesAlong(Entity entity, AttackRange attackRange, Predicate<Entity> predicate, ClipContext.Block block) {
        Vec3 vec3 = entity.getHeadLookAngle();
        Vec3 vec32 = entity.getEyePosition();
        Vec3 vec33 = vec32.add(vec3.scale((double)attackRange.effectiveMinRange(entity)));
        double d = entity.getKnownMovement().dot(vec3);
        Vec3 vec34 = vec32.add(vec3.scale((double)attackRange.effectiveMaxRange(entity) + Math.max(0.0, d)));
        return ProjectileUtil.getHitEntitiesAlong(entity, vec32, vec33, predicate, vec34, attackRange.hitboxMargin(), block);
    }

    private static HitResult getHitResult(Vec3 vec3, Entity entity, Predicate<Entity> predicate, Vec3 vec32, Level level, float f, ClipContext.Block block) {
        EntityHitResult entityHitResult;
        Vec3 vec33 = vec3.add(vec32);
        BlockHitResult blockHitResult = level.clipIncludingBorder(new ClipContext(vec3, vec33, block, ClipContext.Fluid.NONE, entity));
        if (blockHitResult.getType() != HitResult.Type.MISS) {
            vec33 = blockHitResult.getLocation();
        }
        if ((entityHitResult = ProjectileUtil.getEntityHitResult(level, entity, vec3, vec33, entity.getBoundingBox().expandTowards(vec32).inflate(1.0), predicate, f)) != null) {
            blockHitResult = entityHitResult;
        }
        return blockHitResult;
    }

    public static HitResult getHitResultOnViewVector(Entity entity, Predicate<Entity> predicate, double d) {
        Vec3 vec3 = entity.getViewVector(0.0f).scale(d);
        Level level = entity.level();
        Vec3 vec32 = entity.getEyePosition();
        return ProjectileUtil.getHitResult(vec32, entity, predicate, vec3, level, 0.0f, ClipContext.Block.COLLIDER);
    }
}
