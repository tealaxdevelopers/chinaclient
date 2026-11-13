 

















package grim.mixins;

import a.ER;
import a.TU;
import a.mz;
import a.pi;
import grim.mixin.Mixin;
import grim.modules.movement.SuperFirework;
import java.util.OptionalInt;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

@Mixin(target = "net.minecraft.world.entity.projectile.FireworkRocketEntity")
public abstract class FireworkRocketEntityMixin {
    
    
    public void tick() {
        HitResult hitResult;
        Vec3 vec3;
        Vec3 vec32;
        super.tick();
        if (this.isAttachedToEntity()) {
            if (this.attachedToEntity == null) {
                ((OptionalInt)this.entityData.get(DATA_ATTACHED_TO_TARGET)).ifPresent(n -> {
                    Entity entity = this.level().getEntity(n);
                    if (entity instanceof LivingEntity) {
                        LivingEntity livingEntity;
                        this.attachedToEntity = livingEntity = (LivingEntity)entity;
                    }
                });
            }
            if (this.attachedToEntity != null) {
                if (this.attachedToEntity.isFallFlying()) {
                    TU tU;
                    ER eR;
                    Vec3 vec33 = this.attachedToEntity.getLookAngle();
                    vec32 = this.attachedToEntity != Minecraft.getInstance().player ? vec33 : ((eR = GrimBridge.n()) == null ? vec33 : ((tU = eR.I()) == null ? vec33 : pi.m((mz)tU.s())));
                    double d = 1.5;
                    SuperFirework uX2 = (SuperFirework)GrimBridge.H(SuperFirework.class);
                    double d2 = uX2 != null && uX2.L() ? (Double)uX2.n().f() : 1.5;
                    double d3 = 0.1;
                    Vec3 vec34 = this.attachedToEntity.getDeltaMovement();
                    d = 1.5;
                    uX2 = (SuperFirework)GrimBridge.H(SuperFirework.class);
                    double d4 = vec32.x * 0.1 + (vec32.x * (uX2 != null && uX2.L() ? (Double)uX2.n().f() : 1.5) - vec34.x) * 0.5;
                    d = 1.5;
                    uX2 = (SuperFirework)GrimBridge.H(SuperFirework.class);
                    double d5 = vec32.y * 0.1 + (vec32.y * (uX2 != null && uX2.L() ? (Double)uX2.n().f() : 1.5) - vec34.y) * 0.5;
                    d = 1.5;
                    uX2 = (SuperFirework)GrimBridge.H(SuperFirework.class);
                    this.attachedToEntity.setDeltaMovement(vec34.add(d4, d5, vec32.z * 0.1 + (vec32.z * (uX2 != null && uX2.L() ? (Double)uX2.n().f() : 1.5) - vec34.z) * 0.5));
                    vec3 = this.attachedToEntity.getHandHoldingItemAngle(Items.FIREWORK_ROCKET);
                } else {
                    vec3 = Vec3.ZERO;
                }
                this.setPos(this.attachedToEntity.getX() + vec3.x, this.attachedToEntity.getY() + vec3.y, this.attachedToEntity.getZ() + vec3.z);
                this.setDeltaMovement(this.attachedToEntity.getDeltaMovement());
            }
            hitResult = ProjectileUtil.getHitResultOnMoveVector((Entity)((Object)this), arg_0 -> ((FireworkRocketEntity)this).canHitEntity(arg_0));
        } else {
            if (!this.isShotAtAngle()) {
                double d = this.horizontalCollision ? 1.0 : 1.15;
                this.setDeltaMovement(this.getDeltaMovement().multiply(d, 1.0, d).add(0.0, 0.04, 0.0));
            }
            vec3 = this.getDeltaMovement();
            hitResult = ProjectileUtil.getHitResultOnMoveVector((Entity)((Object)this), arg_0 -> ((FireworkRocketEntity)this).canHitEntity(arg_0));
            this.move(MoverType.SELF, vec3);
            this.applyEffectsFromBlocks();
            this.setDeltaMovement(vec3);
        }
        if (!this.noPhysics && this.isAlive() && hitResult.getType() != HitResult.Type.MISS) {
            this.hitTargetOrDeflectSelf(hitResult);
            this.needsSync = true;
        }
        this.updateRotation();
        if (this.life == 0 && !this.isSilent()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.AMBIENT, 3.0f, 1.0f);
        }
        ++this.life;
        if (this.level().isClientSide() && this.life % 2 < 2) {
            this.level().addParticle((ParticleOptions)ParticleTypes.FIREWORK, this.getX(), this.getY(), this.getZ(), this.random.nextGaussian() * 0.05, -this.getDeltaMovement().y * 0.5, this.random.nextGaussian() * 0.05);
        }
        if (this.life > this.lifetime && (vec32 = this.level()) instanceof ServerLevel) {
            vec3 = (ServerLevel)vec32;
            this.explode((ServerLevel)vec3);
        }
    }

}
