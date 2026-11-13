 

















package grim.mixins;

import a.J_;
import a.su;
import grim.mixin.Mixin;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

@Mixin(target = "net.minecraft.world.entity.projectile.ProjectileUtil")
public abstract class ProjectileUtilMixin {
    
    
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
            AABB aABB2 = HookBridge.h(entity, entity4).inflate((double)entity3.getPickRadius());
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
            CancellableEvent event = new CancellableEvent(true, entityHitResult);
            EntityHitResult entityHitResult2 = (EntityHitResult)event.getReturnValue();
            if (entityHitResult2 != null) {
                Entity entity5 = entityHitResult2.getEntity();
                J_ j_ = new J_(su.f((Entity)entity5));
                j_.R();
                if (j_.w()) {
                    event.setReturnValue(null);
                }
            }
            return event.isCancelled() ? (EntityHitResult)event.getReturnValue() : entityHitResult;
        }
        EntityHitResult entityHitResult = new EntityHitResult(entity2, vec33);
        CancellableEvent event2 = new CancellableEvent(true, (Object)entityHitResult);
        EntityHitResult entityHitResult3 = (EntityHitResult)event2.getReturnValue();
        if (entityHitResult3 != null) {
            Entity entity6 = entityHitResult3.getEntity();
            J_ j_ = new J_(su.f((Entity)entity6));
            j_.R();
            if (j_.w()) {
                event2.setReturnValue(null);
            }
        }
        return event2.isCancelled() ? (EntityHitResult)event2.getReturnValue() : entityHitResult;
    }

    
    public static EntityHitResult getEntityHitResult(Level level, Entity entity, Vec3 vec3, Vec3 vec32, AABB aABB, Predicate<Entity> predicate, float f) {
        double d = Double.MAX_VALUE;
        Optional optional = Optional.empty();
        Entity entity2 = null;
        for (Entity entity3 : level.getEntities(entity, aABB, predicate)) {
            double d2;
            Entity entity4 = entity3;
            AABB aABB2 = HookBridge.h(entity, entity4).inflate((double)f);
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

    
    public static Collection<EntityHitResult> getManyEntityHitResult(Level level, Entity entity, Vec3 vec3, Vec3 vec32, AABB aABB, Predicate<Entity> predicate, float f, ClipContext.Block block, boolean bl) {
        ArrayList<EntityHitResult> arrayList = new ArrayList<EntityHitResult>();
        Iterator iterator = level.getEntities(entity, aABB, predicate).iterator();
        while (iterator.hasNext()) {
            Optional optional;
            Vec3 vec33;
            Optional optional2;
            Entity entity2;
            Entity entity3 = entity2 = (Entity)iterator.next();
            AABB aABB2 = HookBridge.h(entity, entity3);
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
            if (!(optional = HookBridge.h(entity, entity3 = entity2).clip(vec34, vec33)).isPresent()) continue;
            arrayList.add(new EntityHitResult(entity2, (Vec3)optional.get()));
        }
        return arrayList;
    }

}
