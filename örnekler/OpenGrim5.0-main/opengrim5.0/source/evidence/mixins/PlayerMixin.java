 

















package grim.mixins;

import a.ER;
import a.Jd;
import a.Js;
import a.P2;
import a.TU;
import com.mojang.datafixers.util.Either;
import grim.mixin.Mixin;
import grim.modules.combat.Reach;
import grim.modules.movement.Flight;
import java.util.List;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(target = "net.minecraft.world.entity.player.Player")
public abstract class PlayerMixin {
    
    
    
    private void onStartSleepInBed(BlockPos blockPos, CallbackInfoReturnable callbackInfoReturnable) {
        BedSleepingProblem bedSleepingProblem = ((EntitySleepEvents.AllowSleeping)EntitySleepEvents.ALLOW_SLEEPING.invoker()).allowSleep(this, blockPos);
        if (bedSleepingProblem != null) {
            callbackInfoReturnable.setReturnValue((Object)Either.left((Object)bedSleepingProblem));
        }
    }

    
    
    private void onIsSleepingLongEnough(CallbackInfoReturnable callbackInfoReturnable) {
        if (callbackInfoReturnable.getReturnValueZ()) {
            callbackInfoReturnable.setReturnValue((Object)((EntitySleepEvents.AllowResettingTime)EntitySleepEvents.ALLOW_RESETTING_TIME.invoker()).allowResettingTime(this));
        }
    }

    
    
    public void onPlayerInteractEntity(Entity entity, CallbackInfo callbackInfo) {
        Player player = this;
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            player = ((AttackEntityCallback)AttackEntityCallback.EVENT.invoker()).interact((Player)serverPlayer, (Level)serverPlayer.level(), InteractionHand.MAIN_HAND, entity, null);
            if (player != InteractionResult.PASS) {
                callbackInfo.cancel();
            }
        }
    }

    
    
    public void travel(Vec3 vec3) {
        double d;
        if (this.isPassenger()) {
            super.travel(vec3);
            return;
        }
        if (this.isSwimming()) {
            double d2;
            Player player = this;
            d = P2.c((LivingEntity)((Object)player)).y;
            double d3 = d2 = d < -0.2 ? 0.085 : 0.06;
            if (d <= 0.0 || this.jumping || !this.level().getFluidState(BlockPos.containing((double)this.getX(), (double)(this.getY() + 1.0 - 0.1), (double)this.getZ())).isEmpty()) {
                Vec3 vec32 = this.getDeltaMovement();
                this.setDeltaMovement(vec32.add(0.0, (d - vec32.y) * d2, 0.0));
            }
        }
        if (this.getAbilities().flying) {
            d = this.getDeltaMovement().y;
            super.travel(vec3);
            this.setDeltaMovement(this.getDeltaMovement().with(Direction.Axis.Y, d * 0.6));
        } else {
            super.travel(vec3);
        }
    }

    
    public double blockInteractionRange() {
        CancellableEvent event = new CancellableEvent(true);
        Reach hv2 = (Reach)GrimBridge.H(Reach.class);
        if (hv2 != null && hv2.L()) {
            event.setReturnValue((Object)hv2.c());
        }
        if (event.isCancelled()) {
            return (Double)event.getReturnValue();
        }
        return this.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE);
    }

    
    public Either<BedSleepingProblem, Unit> startSleepInBed(BlockPos blockPos) {
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("startSleepInBed", true);
        this.onStartSleepInBed(blockPos, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return (Either)callbackInfoReturnable.getReturnValue();
        }
        this.startSleeping(blockPos);
        this.sleepCounter = 0;
        return Either.right((Object)Unit.INSTANCE);
    }

    
    public void causeExtraKnockback(Entity entity, float f, Vec3 vec3, DamageSource damageSource, float f2, boolean bl) {
        LivingEntity livingEntity;
        if (f > 0.0f) {
            if (entity instanceof LivingEntity) {
                TU tU;
                ER eR;
                livingEntity = (LivingEntity)entity;
                float f3 = this.getYRot();
                double d = Mth.sin((double)((this != Minecraft.getInstance().player ? f3 : ((eR = GrimBridge.n()) == null ? f3 : ((tU = eR.I()) == null ? f3 : tU.b()))) * ((float)Math.PI / 180)));
                f3 = this.getYRot();
                livingEntity.knockback(f, d, -Mth.cos((double)((this != Minecraft.getInstance().player ? f3 : ((eR = GrimBridge.n()) == null ? f3 : ((tU = eR.I()) == null ? f3 : tU.b()))) * ((float)Math.PI / 180))), damageSource, f2, bl);
            } else {
                TU tU;
                ER eR;
                float f4 = this.getYRot();
                double d = -Mth.sin((double)((this != Minecraft.getInstance().player ? f4 : ((eR = GrimBridge.n()) == null ? f4 : ((tU = eR.I()) == null ? f4 : tU.b()))) * ((float)Math.PI / 180))) * f;
                f4 = this.getYRot();
                entity.push(d, 0.1, Mth.cos((double)((this != Minecraft.getInstance().player ? f4 : ((eR = GrimBridge.n()) == null ? f4 : ((tU = eR.I()) == null ? f4 : tU.b()))) * ((float)Math.PI / 180))) * f);
            }
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 1.0, 0.6));
            this.setSprinting(false);
        }
        if (entity instanceof ServerPlayer) {
            livingEntity = (ServerPlayer)entity;
            if (entity.hurtMarked) {
                ((ServerPlayer)livingEntity).connection.send((Packet)new ClientboundSetEntityMotionPacket(entity));
                entity.hurtMarked = false;
                entity.setDeltaMovement(vec3);
            }
        }
    }

    
    protected float getFlyingSpeed() {
        float f;
        Flight uE2;
        CancellableEvent event = new CancellableEvent(true);
        if (this.level().isClientSide() && (uE2 = (Flight)GrimBridge.H(Flight.class)) != null && uE2.L() && (f = uE2.A()) != -1.0f) {
            event.setReturnValue((Object)Float.valueOf(f));
        }
        if (event.isCancelled()) {
            return ((Float)event.getReturnValue()).floatValue();
        }
        if (this.abilities.flying && !this.isPassenger()) {
            return this.isSprinting() ? this.abilities.getFlyingSpeed() * 2.0f : this.abilities.getFlyingSpeed();
        }
        return this.isSprinting() ? 0.025999999f : 0.02f;
    }

    
    public void attack(Entity entity) {
        CallbackInfo callbackInfo = new CallbackInfo("attack", true);
        this.onPlayerInteractEntity(entity, callbackInfo);
        if (callbackInfo.isCancelled()) {
            return;
        }
        if (this.cannotAttack(entity)) {
            return;
        }
        float f = this.isAutoSpinAttack() ? this.autoSpinAttackDmg : (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        ItemStack itemStack = this.getWeaponItem();
        DamageSource damageSource = this.createAttackSource(itemStack);
        float f2 = this.getAttackStrengthScale(0.5f);
        float f3 = f2 * (this.getEnchantedDamage(entity, f, damageSource) - f);
        f *= this.baseDamageScaleFactor();
        this.onAttack();
        if (this.deflectProjectile(entity)) {
            return;
        }
        if (f > 0.0f || f3 > 0.0f) {
            LivingEntity livingEntity;
            boolean bl;
            boolean bl2;
            boolean bl3;
            boolean bl4 = bl3 = f2 > 0.9f;
            if (this.isSprinting() && bl3) {
                this.playServerSideSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK);
                bl2 = true;
            } else {
                bl2 = false;
            }
            f += itemStack.getItem().getAttackDamageBonus(entity, f, damageSource);
            boolean bl5 = bl = bl3 && this.canCriticalAttack(entity);
            if (bl) {
                f *= 1.5f;
            }
            float f4 = f + f3;
            boolean bl6 = this.isSweepAttack(bl3, bl, bl2);
            float f5 = 0.0f;
            if (entity instanceof LivingEntity) {
                livingEntity = (LivingEntity)entity;
                f5 = livingEntity.getHealth();
            }
            livingEntity = entity.getDeltaMovement();
            boolean bl7 = entity.hurtOrSimulate(damageSource, f4);
            if (bl7) {
                this.causeExtraKnockback(entity, this.getKnockback(entity, damageSource) + (bl2 ? 0.5f : 0.0f), (Vec3)livingEntity, damageSource, f4, true);
                CancellableEvent event = new CancellableEvent(false);
                Js js = new Js();
                js.R();
                if (bl6) {
                    this.doSweepAttack(entity, f, damageSource, f2);
                }
                this.attackVisualEffects(entity, bl, bl6, bl3, false, f3);
                this.setLastHurtMob(entity);
                this.itemAttackInteraction(entity, itemStack, damageSource, true);
                this.damageStatsAndHearts(entity, f5);
                this.causeFoodExhaustion(0.1f);
            } else {
                this.playServerSideSound(SoundEvents.PLAYER_ATTACK_NODAMAGE);
            }
        }
        this.postPiercingAttack();
    }

    
    public boolean isSleepingLongEnough() {
        boolean bl = this.isSleeping() && this.sleepCounter >= 100;
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("isSleepingLongEnough", true, bl);
        this.onIsSleepingLongEnough(callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return callbackInfoReturnable.getReturnValueZ();
        }
        return bl;
    }

    
    public double entityInteractionRange() {
        CancellableEvent event = new CancellableEvent(true);
        Reach hv2 = (Reach)GrimBridge.H(Reach.class);
        if (hv2 != null && hv2.L()) {
            event.setReturnValue((Object)hv2.C());
        }
        if (event.isCancelled()) {
            return (Double)event.getReturnValue();
        }
        return this.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
    }

    
    protected boolean isStayingOnGroundSurface() {
        boolean bl;
        boolean bl2 = this.isShiftKeyDown();
        if (this != Minecraft.getInstance().player) {
            bl = bl2;
        } else {
            Jd jd = new Jd();
            jd.R();
            bl = bl2 || jd.j();
        }
        return bl;
    }

    
    private void doSweepAttack(Entity entity, float f, DamageSource damageSource, float f2) {
        TU tU;
        ER eR;
        float f3;
        this.playServerSideSound(SoundEvents.PLAYER_ATTACK_SWEEP);
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        float f4 = 1.0f + (float)this.getAttributeValue(Attributes.SWEEPING_DAMAGE_RATIO) * f;
        List list = this.level().getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(1.0, 0.25, 1.0));
        for (LivingEntity livingEntity : list) {
            float f5;
            ArmorStand armorStand;
            if (livingEntity == this || livingEntity == entity || this.isAlliedTo(livingEntity) || livingEntity instanceof ArmorStand && (armorStand = (ArmorStand)livingEntity).isMarker() || !(this.distanceToSqr(livingEntity) < 9.0) || !livingEntity.hurtServer(serverLevel, damageSource, f5 = this.getEnchantedDamage(livingEntity, f4, damageSource) * f2)) continue;
            f3 = this.getYRot();
            double d = Mth.sin((double)((this != Minecraft.getInstance().player ? f3 : ((eR = GrimBridge.n()) == null ? f3 : ((tU = eR.I()) == null ? f3 : tU.b()))) * ((float)Math.PI / 180)));
            f3 = this.getYRot();
            livingEntity.knockback(0.4f, d, -Mth.cos((double)((this != Minecraft.getInstance().player ? f3 : ((eR = GrimBridge.n()) == null ? f3 : ((tU = eR.I()) == null ? f3 : tU.b()))) * ((float)Math.PI / 180))), damageSource, f5);
            EnchantmentHelper.doPostAttackEffects((ServerLevel)serverLevel, (Entity)livingEntity, (DamageSource)damageSource);
        }
        f3 = this.getYRot();
        double d = -Mth.sin((double)((this != Minecraft.getInstance().player ? f3 : ((eR = GrimBridge.n()) == null ? f3 : ((tU = eR.I()) == null ? f3 : tU.b()))) * ((float)Math.PI / 180)));
        f3 = this.getYRot();
        double d2 = Mth.cos((double)((this != Minecraft.getInstance().player ? f3 : ((eR = GrimBridge.n()) == null ? f3 : ((tU = eR.I()) == null ? f3 : tU.b()))) * ((float)Math.PI / 180)));
        serverLevel.sendParticles((ParticleOptions)ParticleTypes.SWEEP_ATTACK, this.getX() + d, this.getY(0.5), this.getZ() + d2, 0, d, 0.0, d2, 0.0);
    }

}
