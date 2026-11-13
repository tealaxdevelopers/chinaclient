 

















package grim.mixins;

import a.Av;
import a.Dr;
import a.ER;
import a.J4;
import a.JS;
import a.JV;
import a.OM;
import a.P2;
import a.Pg;
import a.SI;
import a.TU;
import a.su;
import a.zd;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Objects;
import com.google.common.collect.Maps;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalRefImpl;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import grim.mixin.Mixin;
import grim.modules.client.AntiPacketKick;
import grim.modules.player.NoSwing;
import grim.modules.visuals.AntiBlind;
import grim.modules.visuals.SwingAnimations;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.block.v1.BlockFunctionalityTags;
import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.item.v1.EquipmentSlotProvider;
import net.fabricmc.fabric.api.util.EventResult;
import net.fabricmc.fabric.impl.content.registry.fluid.EntityFluidInteractionRegistryImpl;
import net.fabricmc.fabric.impl.content.registry.fluid.InternalEntityFluidExtension;
import net.fabricmc.fabric.impl.item.ItemExtensions;
import net.fabricmc.fabric.impl.particle.BlockParticleOptionExtension;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(target = "net.minecraft.world.entity.LivingEntity")
public abstract class LivingEntityMixin {
    
    
    
    private TagKey modifySwapFluidTag(TagKey tagKey, LocalRef localRef) {
        TagKey tagKey2 = (TagKey)localRef.get();
        return tagKey2 != null ? tagKey2 : tagKey;
    }

    
    
    void onInjectElytraCheck(CallbackInfoReturnable callbackInfoReturnable) {
        LivingEntity livingEntity = this;
        if (!((EntityElytraEvents.Allow)EntityElytraEvents.ALLOW.invoker()).allowElytraFlight(livingEntity)) {
            callbackInfoReturnable.setReturnValue((Object)false);
            return;
        }
        if (((EntityElytraEvents.Custom)EntityElytraEvents.CUSTOM.invoker()).useCustomElytra(livingEntity, false)) {
            callbackInfoReturnable.setReturnValue((Object)true);
        }
    }

    
    
    private boolean redirectSetOccupiedState(Level level, BlockPos blockPos, BlockState blockState, int n) {
        BlockState blockState2 = level.getBlockState(blockPos);
        boolean bl = (Boolean)blockState.getValue((Property)BedBlock.OCCUPIED);
        if (((EntitySleepEvents.SetBedOccupationState)EntitySleepEvents.SET_BED_OCCUPATION_STATE.invoker()).setBedOccupationState(this, blockPos, blockState2, bl)) {
            return true;
        }
        if (blockState2.hasProperty((Property)BedBlock.OCCUPIED)) {
            return level.setBlock(blockPos, (BlockState)blockState2.setValue((Property)BedBlock.OCCUPIED, (Comparable)Boolean.valueOf(bl)), n);
        }
        return false;
    }

    
    
    private void onNotifyDeath(DamageSource damageSource, CallbackInfo callbackInfo) {
        ((ServerLivingEntityEvents.AfterDeath)ServerLivingEntityEvents.AFTER_DEATH.invoker()).afterDeath(this, damageSource);
    }

    
    
    private void onWakeUp(CallbackInfo callbackInfo) {
        BlockPos blockPos = this.getSleepingPos().orElse(null);
        if (blockPos != null) {
            ((EntitySleepEvents.StopSleeping)EntitySleepEvents.STOP_SLEEPING.invoker()).onStopSleeping(this, blockPos);
        }
    }

    
    
    void onInjectElytraTick(CallbackInfo callbackInfo) {
        LivingEntity livingEntity = this;
        if (!((EntityElytraEvents.Allow)EntityElytraEvents.ALLOW.invoker()).allowElytraFlight(livingEntity)) {
            if (!this.level().isClientSide()) {
                this.setSharedFlag(7, false);
            }
            callbackInfo.cancel();
        }
        if (((EntityElytraEvents.Custom)EntityElytraEvents.CUSTOM.invoker()).useCustomElytra(livingEntity, true)) {
            callbackInfo.cancel();
        }
    }

    
    
    private void onAfterAddEffect(MobEffectInstance mobEffectInstance, Entity entity, CallbackInfo callbackInfo) {
        if (this.isClient()) {
            return;
        }
        ((ServerMobEffectEvents.AfterAdd)ServerMobEffectEvents.AFTER_ADD.invoker()).afterAdd(mobEffectInstance, this.self(), net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
    }

    
    
    private void onBeforeAddEffect(MobEffectInstance mobEffectInstance, Entity entity, CallbackInfoReturnable callbackInfoReturnable) {
        if (this.isClient()) {
            return;
        }
        ((ServerMobEffectEvents.BeforeAdd)ServerMobEffectEvents.BEFORE_ADD.invoker()).beforeAdd(mobEffectInstance, this.self(), net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
    }

    
    
    private void onIsSleepingInBed(BlockPos blockPos, CallbackInfoReturnable callbackInfoReturnable) {
        BlockState blockState = this.level().getBlockState(blockPos);
        EventResult eventResult = ((EntitySleepEvents.AllowBed)EntitySleepEvents.ALLOW_BED.invoker()).allowBed(this, blockPos, blockState, callbackInfoReturnable.getReturnValueZ());
        if (eventResult != EventResult.PASS) {
            callbackInfoReturnable.setReturnValue((Object)eventResult.allowAction());
        }
    }

    
    
    private void onSleep(BlockPos blockPos, CallbackInfo callbackInfo) {
        ((EntitySleepEvents.StartSleeping)EntitySleepEvents.START_SLEEPING.invoker()).onStartSleeping(this, blockPos);
    }

    
    
    private void onBeforeDamage(ServerLevel serverLevel, DamageSource damageSource, float f, CallbackInfoReturnable callbackInfoReturnable) {
        if (!((ServerLivingEntityEvents.AllowDamage)ServerLivingEntityEvents.ALLOW_DAMAGE.invoker()).allowDamage(this, damageSource, f)) {
            callbackInfoReturnable.setReturnValue((Object)false);
        }
    }

    
    
    boolean redirectBeforeEntityKilled(LivingEntity livingEntity, ServerLevel serverLevel, DamageSource damageSource, float f) {
        return this.isDeadOrDying() && ((ServerLivingEntityEvents.AllowDeath)ServerLivingEntityEvents.ALLOW_DEATH.invoker()).allowDeath(livingEntity, damageSource, f);
    }

    
    
    private void onAfterDamage(ServerLevel serverLevel, DamageSource damageSource, float f, CallbackInfoReturnable callbackInfoReturnable, float f2, boolean bl) {
        if (!this.isDeadOrDying()) {
            ((ServerLivingEntityEvents.AfterDamage)ServerLivingEntityEvents.AFTER_DAMAGE.invoker()).afterDamage(this, damageSource, f2, f, bl);
        }
    }

    
    
    private void onAfterRemoveEffect(Collection collection, CallbackInfo callbackInfo) {
        if (this.isClient()) {
            return;
        }
        for (MobEffectInstance mobEffectInstance : collection) {
            ((ServerMobEffectEvents.AfterRemove)ServerMobEffectEvents.AFTER_REMOVE.invoker()).afterRemove(mobEffectInstance, this.self(), net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
        }
    }

    
    
    private void onBeforeRemoveEffect(Holder holder, CallbackInfoReturnable callbackInfoReturnable) {
        if (this.isClient()) {
            return;
        }
        MobEffectInstance mobEffectInstance = this.self().getEffect((Holder<MobEffect>)holder);
        if (mobEffectInstance == null) {
            return;
        }
        ((ServerMobEffectEvents.BeforeRemove)ServerMobEffectEvents.BEFORE_REMOVE.invoker()).beforeRemove(mobEffectInstance, this, net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
    }

    
    
    private double modifyTryOtherFluidsForFluidJumping(double d, LocalRef localRef) {
        if (d != 0.0) {
            return d;
        }
        Iterator iterator = ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids().iterator();
        if (iterator.hasNext()) {
            TagKey tagKey = (TagKey)iterator.next();
            localRef.set((Object)tagKey);
            return this.getFluidHeight((TagKey<Fluid>)tagKey);
        }
        return 0.0;
    }

    
    
    private boolean modifyJumpInCustomFluid(boolean bl, LocalRef localRef) {
        return bl || localRef.get() != null;
    }

    
    
    private void onBeforeForceAddEffect(MobEffectInstance mobEffectInstance, Entity entity, CallbackInfo callbackInfo) {
        if (this.isClient()) {
            return;
        }
        ((ServerMobEffectEvents.BeforeAdd)ServerMobEffectEvents.BEFORE_ADD.invoker()).beforeAdd(mobEffectInstance, this.self(), net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
    }

    
    
    private void onBeforeExpireRemoveEffect(CallbackInfo callbackInfo, MobEffectInstance mobEffectInstance) {
        if (this.isClient()) {
            return;
        }
        ((ServerMobEffectEvents.BeforeRemove)ServerMobEffectEvents.BEFORE_REMOVE.invoker()).beforeRemove(mobEffectInstance, this.self(), net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
    }

    
    
    private void onBeforeRemoveAllEffects(CallbackInfoReturnable callbackInfoReturnable) {
        if (this.isClient()) {
            return;
        }
        for (MobEffectInstance mobEffectInstance : this.self().getActiveEffects()) {
            ((ServerMobEffectEvents.BeforeRemove)ServerMobEffectEvents.BEFORE_REMOVE.invoker()).beforeRemove(mobEffectInstance, this.self(), net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
        }
    }

    
    
    private void wrapAllowRemoveAllEffects(Map map, Operation operation) {
        if (this.isClient()) {
            return;
        }
        Set set = Set.copyOf(map.entrySet());
        operation.call(new Object[]{map});
        for (Map.Entry entry : set) {
            Holder holder = (Holder)entry.getKey();
            MobEffectInstance mobEffectInstance = (MobEffectInstance)entry.getValue();
            boolean bl = !((ServerMobEffectEvents.AllowEarlyRemove)ServerMobEffectEvents.ALLOW_EARLY_REMOVE.invoker()).allowEarlyRemove(mobEffectInstance, this.self(), net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
            if (!bl) continue;
            map.put(holder, mobEffectInstance);
        }
    }

    
    
    private void onAllowTaggedBlocksForTrapdoorClimbing(BlockPos blockPos, BlockState blockState, CallbackInfoReturnable callbackInfoReturnable, BlockState blockState2) {
        if (blockState2.is(BlockFunctionalityTags.CAN_CLIMB_TRAPDOOR_ABOVE)) {
            if (blockState2.getBlock() instanceof LadderBlock) {
                if (blockState2.getValue((Property)LadderBlock.FACING) == blockState.getValue((Property)TrapDoorBlock.FACING)) {
                    callbackInfoReturnable.setReturnValue((Object)true);
                }
            } else {
                callbackInfoReturnable.setReturnValue((Object)true);
            }
        }
    }

    
    
    private boolean wrapOnEntityKilledOther(Entity entity, ServerLevel serverLevel, LivingEntity livingEntity, DamageSource damageSource, Operation operation) {
        boolean bl = (Boolean)operation.call(new Object[]{entity, serverLevel, livingEntity, damageSource});
        ((ServerEntityCombatEvents.AfterKilledOtherEntity)ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.invoker()).afterKilledOtherEntity(serverLevel, entity, livingEntity, damageSource);
        return bl;
    }

    
    
    private Direction wrapOnGetSleepingDirection(BlockGetter blockGetter, BlockPos blockPos, Operation operation) {
        Direction direction = (Direction)((Object)operation.call(new Object[]{blockGetter, blockPos}));
        return ((EntitySleepEvents.ModifySleepingDirection)EntitySleepEvents.MODIFY_SLEEPING_DIRECTION.invoker()).modifySleepDirection(this, blockPos, direction);
    }

    
    
    private void onGetPreferredEquipmentSlot(ItemStack itemStack, CallbackInfoReturnable callbackInfoReturnable) {
        EquipmentSlotProvider equipmentSlotProvider = ((ItemExtensions)itemStack.getItem()).fabric_getEquipmentSlotProvider();
        if (equipmentSlotProvider != null) {
            callbackInfoReturnable.setReturnValue((Object)equipmentSlotProvider.getEquipmentSlotForItem(this, itemStack));
        }
    }

    
    
    private Optional redirectModifyWakeUpPosition(EntityType entityType, CollisionGetter collisionGetter, BlockPos blockPos, Direction direction, float f) {
        Optional optional = Optional.empty();
        BlockState blockState = collisionGetter.getBlockState(blockPos);
        if (blockState.getBlock() instanceof BedBlock) {
            optional = BedBlock.findStandUpPosition((EntityType)entityType, (CollisionGetter)collisionGetter, (BlockPos)blockPos, (Direction)direction, (float)f);
        }
        Vec3 vec3 = ((EntitySleepEvents.ModifyWakeUpPosition)EntitySleepEvents.MODIFY_WAKE_UP_POSITION.invoker()).modifyWakeUpPosition(this, blockPos, blockState, (Vec3)optional.orElse(null));
        return Optional.ofNullable(vec3);
    }

    
    
    private void onTravelFlyingInCustomFluid(Vec3 vec3, float f, float f2, float f3, CallbackInfo callbackInfo) {
        for (TagKey tagKey : ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids()) {
            EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey).travelFlyingInFluid(tagKey, this, vec3, f, f2, f3);
            callbackInfo.cancel();
        }
    }

    
    
    private void onGetEquipmentChanges(CallbackInfoReturnable callbackInfoReturnable, EquipmentSlot equipmentSlot, ItemStack itemStack, ItemStack itemStack2) {
        ((ServerEntityEvents.EquipmentChange)ServerEntityEvents.EQUIPMENT_CHANGE.invoker()).onChange(this, equipmentSlot, itemStack, itemStack2);
    }

    
    
    private boolean modifyIsInCustomFluid(boolean bl) {
        if (bl) {
            return true;
        }
        return !((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids().isEmpty();
    }

    
    
    private TagKey modifySwapFluidForShallowCheck(TagKey tagKey, LocalRef localRef) {
        TagKey tagKey2 = (TagKey)localRef.get();
        return tagKey2 != null ? tagKey2 : tagKey;
    }

    
    
    private boolean modifyCustomFluidDrowning(boolean bl) {
        if (bl) {
            return true;
        }
        for (TagKey tagKey : ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids()) {
            boolean bl2 = this.isEyeInFluid((TagKey<Fluid>)tagKey);
            if (!bl2 || !EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey).canDrownInFluid(tagKey, this)) continue;
            return true;
        }
        return false;
    }

    
    
    private boolean modifyFixDoubleUpdateForCustomFluids(boolean bl) {
        if (bl) {
            return true;
        }
        return !((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids().isEmpty();
    }

    
    
    private BlockParticleOption modifyBlockStateParticleOption(BlockParticleOption blockParticleOption, double d, boolean bl, BlockState blockState, BlockPos blockPos) {
        ((BlockParticleOptionExtension)blockParticleOption).fabric_setBlockPos(blockPos);
        return blockParticleOption;
    }

    
    
    public void tick() {
        float f;
        super.tick();
        this.updatingUsingItem();
        this.updateSwimAmount();
        if (!this.level().isClientSide()) {
            int n;
            int n2 = this.getArrowCount();
            if (n2 > 0) {
                if (this.removeArrowTime <= 0) {
                    this.removeArrowTime = 20 * (30 - n2);
                }
                --this.removeArrowTime;
                if (this.removeArrowTime <= 0) {
                    this.setArrowCount(n2 - 1);
                }
            }
            if ((n = this.getStingerCount()) > 0) {
                if (this.removeStingerTime <= 0) {
                    this.removeStingerTime = 20 * (30 - n);
                }
                --this.removeStingerTime;
                if (this.removeStingerTime <= 0) {
                    this.setStingerCount(n - 1);
                }
            }
            this.detectEquipmentUpdates();
            if (this.tickCount % 20 == 0) {
                this.getCombatTracker().recheckStatus();
            }
            if (!(!this.isSleeping() || this.canInteractWithLevel() && this.checkBedExists())) {
                this.stopSleeping();
            }
        }
        if (!this.isRemoved()) {
            this.aiStep();
        }
        double d = this.getX() - this.xo;
        double d2 = this.getZ() - this.zo;
        float f2 = (float)(d * d + d2 * d2);
        float f3 = this.yBodyRot;
        if (f2 > 0.0025000002f) {
            float f4 = (float)Mth.atan2((double)d2, (double)d) * 57.295776f - 90.0f;
            f = this.getYRot();
            float f5 = Mth.abs((float)(Mth.wrapDegrees((float)Dr.i((LivingEntity)this, (float)f)) - f4));
            f3 = 95.0f < f5 && f5 < 265.0f ? f4 - 180.0f : f4;
        }
        if (this.attackAnim > 0.0f) {
            f = this.getYRot();
            f3 = Dr.i((LivingEntity)this, (float)f);
        }
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("headTurn");
        this.tickHeadTurn(f3);
        profilerFiller.pop();
        profilerFiller.push("rangeChecks");
        while (Dr.i((LivingEntity)this, (float)(f = this.getYRot())) - this.yRotO < -180.0f) {
            this.yRotO -= 360.0f;
        }
        while (Dr.i((LivingEntity)this, (float)(f = this.getYRot())) - this.yRotO >= 180.0f) {
            this.yRotO += 360.0f;
        }
        while (this.yBodyRot - this.yBodyRotO < -180.0f) {
            this.yBodyRotO -= 360.0f;
        }
        while (this.yBodyRot - this.yBodyRotO >= 180.0f) {
            this.yBodyRotO += 360.0f;
        }
        while (this.getXRot() - this.xRotO < -180.0f) {
            this.xRotO -= 360.0f;
        }
        while (this.getXRot() - this.xRotO >= 180.0f) {
            this.xRotO += 360.0f;
        }
        while (this.yHeadRot - this.yHeadRotO < -180.0f) {
            this.yHeadRotO -= 360.0f;
        }
        while (this.yHeadRot - this.yHeadRotO >= 180.0f) {
            this.yHeadRotO += 360.0f;
        }
        profilerFiller.pop();
        this.fallFlyTicks = this.isFallFlying() ? ++this.fallFlyTicks : 0;
        if (this.isSleeping()) {
            this.setXRot(0.0f);
        }
        this.refreshDirtyAttributes();
        this.elytraAnimationState.tick();
        if (this.currentImpulseContextResetGraceTime > 0) {
            --this.currentImpulseContextResetGraceTime;
        }
    }

    
    public final EntityDimensions getDimensions(Pose pose) {
        EntityDimensions entityDimensions;
        EntityDimensions entityDimensions2;
        return pose == Pose.SLEEPING ? SLEEPING_DIMENSIONS : ((entityDimensions2 = this.getDefaultDimensions(pose)) != null ? entityDimensions2 : (GrimBridge.e(AntiPacketKick.class) && (entityDimensions = this.getType().getDimensions()) != null ? entityDimensions.scale(this.getAgeScale()) : EntityDimensions.fixed((float)0.6f, (float)1.8f))).scale(this.getScale());
    }

    
    public boolean hasEffect(Holder<MobEffect> holder) {
        CancellableEvent event = new CancellableEvent(true);
        AntiBlind u_2 = (AntiBlind)GrimBridge.H(AntiBlind.class);
        if (u_2 != null && u_2.L()) {
            if (holder == MobEffects.NAUSEA && u_2.A().P()) {
                event.setReturnValue((Object)false);
                event.setCancelled(true);
            } else if (holder == MobEffects.BLINDNESS && u_2.z().P()) {
                event.setReturnValue((Object)false);
                event.setCancelled(true);
            } else if (holder == MobEffects.DARKNESS && u_2.N().P()) {
                event.setReturnValue((Object)false);
                event.setCancelled(true);
            }
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        return this.activeEffects.containsKey(holder);
    }

    
    public boolean addEffect(MobEffectInstance mobEffectInstance, Entity entity) {
        if (!this.canBeAffected(mobEffectInstance)) {
            return false;
        }
        Holder holder = mobEffectInstance.getEffect();
        this.onBeforeAddEffect(mobEffectInstance, entity, null);
        MobEffectInstance mobEffectInstance2 = this.activeEffects.get(holder);
        boolean bl = false;
        if (mobEffectInstance2 == null) {
            this.activeEffects.put((Holder<MobEffect>)mobEffectInstance.getEffect(), mobEffectInstance);
            this.onEffectAdded(mobEffectInstance, entity);
            bl = true;
            mobEffectInstance.onEffectAdded(this);
        } else if (mobEffectInstance2.update(mobEffectInstance)) {
            this.onEffectUpdated(mobEffectInstance2, true, entity);
            bl = true;
        }
        mobEffectInstance.onEffectStarted(this);
        return bl;
    }

    
    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
        Level level;
        if (!this.modifyFixDoubleUpdateForCustomFluids(this.isInWater())) {
            this.updateFluidInteraction();
        }
        if ((level = this.level()) instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            if (bl && this.fallDistance > 0.0) {
                this.onChangedBlock(serverLevel, blockPos);
                double d2 = Math.max(0, Mth.floor((double)this.calculateFallPower(this.fallDistance)));
                if (d2 > 0.0 && !blockState.isAir()) {
                    double d3;
                    double d4 = this.getX();
                    double d5 = this.getY();
                    double d6 = this.getZ();
                    BlockPos blockPos2 = this.blockPosition();
                    if (blockPos.getX() != blockPos2.getX() || blockPos.getZ() != blockPos2.getZ()) {
                        d3 = d4 - (double)blockPos.getX() - 0.5;
                        double d7 = d6 - (double)blockPos.getZ() - 0.5;
                        double d8 = Math.max(Math.abs(d3), Math.abs(d7));
                        d4 = (double)blockPos.getX() + 0.5 + d3 / d8 * 0.5;
                        d6 = (double)blockPos.getZ() + 0.5 + d7 / d8 * 0.5;
                    }
                    d3 = Math.min((double)0.2f + d2 / 15.0, 2.5);
                    int n = (int)(150.0 * d3);
                    serverLevel.sendParticles((ParticleOptions)this.modifyBlockStateParticleOption(new BlockParticleOption(ParticleTypes.BLOCK, blockState), d, bl, blockState, blockPos), d4, d5, d6, n, 0.0, 0.0, 0.0, (double)0.15f);
                }
            }
        }
        super.checkFallDamage(d, bl, blockState, blockPos);
        if (bl) {
            this.lastClimbablePos = Optional.empty();
        }
    }

    
    public Direction getBedOrientation() {
        Direction direction;
        BlockPos blockPos = this.getSleepingPos().orElse(null);
        if (blockPos != null) {
            BlockPos blockPos2 = blockPos;
            Level level = this.level();
            direction = this.wrapOnGetSleepingDirection((BlockGetter)level, blockPos2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos]");
                return BedBlock.getBedOrientation((BlockGetter)((BlockGetter)objectArray[0]), (BlockPos)((BlockPos)objectArray[1]));
            });
        } else {
            direction = null;
        }
        return direction;
    }

    
    public void stopSleeping() {
        this.onWakeUp(null);
        this.getSleepingPos().filter(arg_0 -> ((Level)this.level()).hasChunkAt(arg_0)).ifPresent(blockPos -> {
            BlockState blockState = this.level().getBlockState(blockPos);
            if ((blockState = this.localvar$zeo000$fabric_entity_events_v1$modifyBedForOccupiedState(blockState, (BlockPos)blockPos)).getBlock() instanceof BedBlock) {
                Direction direction = (Direction)((Object)((Object)blockState.getValue((Property)BedBlock.FACING)));
                int n = 3;
                BlockState blockState2 = (BlockState)blockState.setValue((Property)BedBlock.OCCUPIED, (Comparable)Boolean.valueOf(false));
                BlockPos blockPos2 = blockPos;
                EntityType<?> entityType = this.level();
                this.redirectSetOccupiedState((Level)entityType, blockPos2, blockState2, n);
                float f = this.getYRot();
                Direction direction2 = direction;
                blockState2 = blockPos;
                blockPos2 = this.level();
                entityType = this.getType();
                Vec3 vec3 = this.redirectModifyWakeUpPosition(entityType, (CollisionGetter)blockPos2, (BlockPos)blockState2, direction2, f).orElseGet(() -> {
                    BlockPos blockPos2 = blockPos.above();
                    return new Vec3((double)blockPos2.getX() + 0.5, (double)blockPos2.getY() + 0.1, (double)blockPos2.getZ() + 0.5);
                });
                Vec3 vec32 = Vec3.atBottomCenterOf((Vec3i)blockPos).subtract(vec3).normalize();
                float f2 = (float)Mth.wrapDegrees((double)(Mth.atan2((double)vec32.z, (double)vec32.x) * 57.2957763671875 - 90.0));
                this.setPos(vec3.x, vec3.y, vec3.z);
                this.setYRot(f2);
                this.setXRot(0.0f);
            }
        });
        Vec3 vec3 = this.position();
        this.setPose(Pose.STANDING);
        this.setPos(vec3.x, vec3.y, vec3.z);
        this.clearSleepingPos();
    }

    
    public void die(DamageSource damageSource) {
        if (this.isRemoved() || this.dead) {
            return;
        }
        Entity entity = damageSource.getEntity();
        LivingEntity livingEntity = this.getKillCredit();
        if (livingEntity != null) {
            livingEntity.awardKillScore(this, damageSource);
        }
        if (this.isSleeping()) {
            this.stopSleeping();
        }
        this.stopUsingItem();
        if (!this.level().isClientSide() && this.hasCustomName()) {
            LOGGER.info("Named entity {} died: {}", (Object)this, (Object)this.getCombatTracker().getDeathMessage().getString());
        }
        this.handleKillingBlow();
        this.getCombatTracker().recheckStatus();
        Level level = this.level();
        if (level instanceof ServerLevel) {
            DamageSource damageSource2;
            LivingEntity livingEntity2;
            ServerLevel serverLevel;
            Entity entity2;
            ServerLevel serverLevel2 = (ServerLevel)level;
            if (entity == null || this.wrapOnEntityKilledOther(entity2 = entity, serverLevel = serverLevel2, livingEntity2 = this, damageSource2 = damageSource, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)4, (String)"[net.minecraft.world.entity.Entity, net.minecraft.server.level.ServerLevel, net.minecraft.world.entity.LivingEntity, net.minecraft.world.damagesource.DamageSource]");
                Object[] objectArray2 = objectArray;
                return ((Entity)objectArray[0]).killedEntity((ServerLevel)objectArray2[1], (LivingEntity)objectArray2[2], (DamageSource)objectArray2[3]);
            })) {
                this.gameEvent((Holder<GameEvent>)GameEvent.ENTITY_DIE);
                this.dropAllDeathLoot(serverLevel2, damageSource);
                this.createWitherRose(livingEntity);
            }
            Level level2 = this.level();
            this.onNotifyDeath(damageSource, null);
            level2.broadcastEntityEvent((Entity)this, (byte)3);
        }
        this.setPose(Pose.DYING);
        CancellableEvent event = new CancellableEvent(false);
        JV jV = new JV((SI)su.P((LivingEntity)this), Av.n((DamageSource)damageSource));
        jV.R();
        if (event.isCancelled()) {
            return;
        }
    }

    
    public void aiStep() {
        local15_1 = new LocalRefImpl();
        local15_1.init(null);
        if (this.noJumpDelay > 0) {
            --this.noJumpDelay;
        }
        if (this.isInterpolating()) {
            this.getInterpolation().interpolate();
        } else if (!this.canSimulateMovement()) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
        }
        if (this.lerpHeadSteps > 0) {
            this.lerpHeadRotationStep(this.lerpHeadSteps, this.lerpYHeadRot);
            --this.lerpHeadSteps;
        }
        this.equipment.tick((Entity)this);
        local1_2 = this.getDeltaMovement();
        local2_3 = local1_2.x;
        local4_4 = local1_2.y;
        local6_5 = local1_2.z;
        if (this.is(EntityTypes.PLAYER)) {
            if (local1_2.horizontalDistanceSqr() < 9.0E-6) {
                local2_3 = 0.0;
                local6_5 = 0.0;
            }
        } else {
            if (Math.abs(local1_2.x) < 0.003) {
                local2_3 = 0.0;
            }
            if (Math.abs(local1_2.z) < 0.003) {
                local6_5 = 0.0;
            }
        }
        if (Math.abs(local1_2.y) < 0.003) {
            local4_4 = 0.0;
        }
        this.setDeltaMovement(local2_3, local4_4, local6_5);
        local8_6 = Profiler.get();
        local8_6.push("ai");
        this.applyInput();
        if (this.isImmobile()) {
            this.jumping = false;
            this.xxa = 0.0f;
            this.zza = 0.0f;
        } else if (this.isEffectiveAi() && !this.level().isClientSide()) {
            local8_6.push("newAi");
            this.serverAiStep();
            local8_6.pop();
        }
        local8_6.pop();
        local8_6.push("jump");
        if (this.jumping && this.isAffectedByFluids()) {
            local9_7 = this.isInLava() ? this.getFluidHeight((TagKey<Fluid>)FluidTags.LAVA) : this.modifyTryOtherFluidsForFluidJumping(this.getFluidHeight((TagKey<Fluid>)FluidTags.WATER), (LocalRef)local15_1);
            local11_9 = this.isInWater() != false && local9_7 > 0.0;
            local12_13 = this.getFluidJumpThreshold();
            if (local11_9 && (!this.onGround() || local9_7 > local12_13)) {
                this.jumpInLiquid((TagKey<Fluid>)FluidTags.WATER);
            } else if (!(!this.modifyJumpInCustomFluid(this.isInLava(), (LocalRef)local15_1) || this.onGround() && this.isInShallowFluid((TagKey<Fluid>)this.modifySwapFluidForShallowCheck(local14_15 = FluidTags.LAVA, (LocalRef)local15_1)))) {
                local14_15 = FluidTags.LAVA;
                this.jumpInLiquid((TagKey<Fluid>)this.modifySwapFluidTag(local14_15, (LocalRef)local15_1));
            } else if ((this.onGround() || local11_9 && local9_7 <= local12_13) && this.noJumpDelay == 0) {
                this.jumpFromGround();
                this.noJumpDelay = 10;
            }
        } else {
            this.noJumpDelay = 0;
        }
        local8_6.pop();
        local8_6.push("travel");
        if (this.isFallFlying()) {
            this.updateFallFlying();
        }
        local9_8 = this.getBoundingBox();
        local10_16 = new Vec3((double)this.xxa, (double)this.yya, (double)this.zza);
        if (this.hasEffect((Holder<MobEffect>)MobEffects.SLOW_FALLING) || this.hasEffect((Holder<MobEffect>)MobEffects.LEVITATION)) {
            this.resetFallDistance();
        }
        if (!((local12_14 = this.getControllingPassenger()) instanceof Player)) {
            
        } else {
            local11_10 = (Player)local12_14;
            if (this.isAlive()) {
                this.travelRidden(local11_10, local10_16);
            } else if (this.canSimulateMovement() && this.isEffectiveAi()) {
                this.travel(local10_16);
            }
        }
        if (!this.level().isClientSide() || this.isLocalInstanceAuthoritative()) {
            this.applyEffectsFromBlocks();
        }
        if (this.level().isClientSide()) {
            this.calculateEntityAnimation(this.omnidirectionalAirMover());
        }
        local8_6.pop();
        local12_14 = this.level();
        if (local12_14 instanceof ServerLevel) {
            local11_11 = (ServerLevel)local12_14;
            local8_6.push("freezing");
            if (!this.isInPowderSnow || !this.canFreeze()) {
                this.setTicksFrozen(Math.max(0, this.getTicksFrozen() - 2));
            }
            this.removeFrost();
            this.tryAddFrost();
            if (this.tickCount % 40 == 0 && this.isFullyFrozen() && this.canFreeze()) {
                this.hurtServer(local11_11, this.damageSources().freeze(), 1.0f);
            }
            local8_6.pop();
        }
        local8_6.push("push");
        if (this.autoSpinAttackTicks > 0) {
            --this.autoSpinAttackTicks;
            this.checkAutoSpinAttack(local9_8, this.getBoundingBox());
        }
        this.pushEntities();
        local8_6.pop();
        local12_14 = this.level();
        if (local12_14 instanceof ServerLevel) {
            local11_12 = (ServerLevel)local12_14;
            if (this.isSensitiveToWater() && this.isInWaterOrRain()) {
                this.hurtServer(local11_12, this.damageSources().drown(), 1.0f);
            }
        }
    }

    
    protected boolean canGlide() {
        if (this.onGround() || this.isPassenger() || this.hasEffect((Holder<MobEffect>)MobEffects.LEVITATION)) {
            return false;
        }
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("canGlide", true);
        this.onInjectElytraCheck(callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return callbackInfoReturnable.getReturnValueZ();
        }
        for (EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
            if (!LivingEntity.canGlideUsing(this.getItemBySlot(equipmentSlot), equipmentSlot)) continue;
            return true;
        }
        return false;
    }

    
    protected void onEffectAdded(MobEffectInstance mobEffectInstance, Entity entity) {
        if (!this.level().isClientSide()) {
            this.effectsDirty = true;
            ((MobEffect)mobEffectInstance.getEffect().value()).addAttributeModifiers(this.getAttributes(), mobEffectInstance.getAmplifier());
            this.sendEffectToPassengers(mobEffectInstance);
        }
        this.onAfterAddEffect(mobEffectInstance, entity, null);
    }

    
    protected void travelFlying(Vec3 vec3, float f, float f2, float f3) {
        CallbackInfo callbackInfo = new CallbackInfo("travelFlying", true);
        this.onTravelFlyingInCustomFluid(vec3, f, f2, f3, callbackInfo);
        if (callbackInfo.isCancelled()) {
            return;
        }
        if (this.isInWater()) {
            this.moveRelative(f, vec3);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale((double)0.8f));
        } else if (this.isInLava()) {
            this.moveRelative(f2, vec3);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
        } else {
            this.moveRelative(f3, vec3);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale((double)0.91f));
        }
    }

    
    private Vec3 updateFallFlyingMovement(Vec3 vec3) {
        double d;
        LivingEntity livingEntity = this;
        Vec3 vec32 = P2.c((LivingEntity)livingEntity);
        LivingEntity livingEntity2 = this;
        float f = P2.P((LivingEntity)livingEntity2) * ((float)Math.PI / 180);
        double d2 = Math.sqrt(vec32.x * vec32.x + vec32.z * vec32.z);
        double d3 = vec3.horizontalDistance();
        double d4 = this.getEffectiveGravity();
        double d5 = Mth.square((double)Math.cos(f));
        vec3 = vec3.add(0.0, d4 * (-1.0 + d5 * 0.75), 0.0);
        if (vec3.y < 0.0 && d2 > 0.0) {
            d = vec3.y * -0.1 * d5;
            vec3 = vec3.add(vec32.x * d / d2, d, vec32.z * d / d2);
        }
        if (f < 0.0f && d2 > 0.0) {
            d = d3 * (double)(-Mth.sin((double)f)) * 0.04;
            vec3 = vec3.add(-vec32.x * d / d2, d * 3.2, -vec32.z * d / d2);
        }
        if (d2 > 0.0) {
            vec3 = vec3.add((vec32.x / d2 * d3 - vec3.x) * 0.1, 0.0, (vec32.z / d2 * d3 - vec3.z) * 0.1);
        }
        return vec3.multiply((double)0.99f, (double)0.98f, (double)0.99f);
    }

    
    @VisibleForTesting
    public void jumpFromGround() {
        float f;
        CancellableEvent event = new CancellableEvent(true);
        LivingEntity livingEntity = this;
        JS jS = new JS(su.P((LivingEntity)livingEntity), this.getJumpPower(), this.getYRot());
        Dr.u((Object)this, (JS)jS);
        jS.R();
        if (jS.w()) {
            Dr.e((Object)this);
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        float f2 = this.getJumpPower();
        JS jS2 = Dr.Z((Object)this);
        float f3 = f = jS2 != null ? jS2.W() : f2;
        if (f <= 1.0E-5f) {
            CancellableEvent event2 = new CancellableEvent(false);
            new J4(su.P((LivingEntity)this)).R();
            Dr.e((Object)this);
            if (event2.isCancelled()) {
                return;
            }
            return;
        }
        Vec3 vec3 = this.getDeltaMovement();
        this.setDeltaMovement(vec3.x, Math.max((double)f, vec3.y), vec3.z);
        if (this.isSprinting()) {
            Vec3 vec32;
            float f4 = this.getYRot();
            JS jS3 = Dr.Z((Object)this);
            float f5 = (jS3 != null ? jS3.T() : f4) * ((float)Math.PI / 180);
            Vec3 vec33 = new Vec3((double)(-Mth.sin((double)f5)) * 0.2, 0.0, (double)Mth.cos((double)f5) * 0.2);
            ER eR = GrimBridge.n();
            if (eR == null) {
                vec32 = vec33;
            } else if (this != Minecraft.getInstance().player) {
                vec32 = vec33;
            } else {
                TU tU = eR.I();
                if (tU == null) {
                    vec32 = vec33;
                } else {
                    float f6 = tU.b() * ((float)Math.PI / 180);
                    vec32 = new Vec3((double)(-Mth.sin((double)f6) * 0.2f), 0.0, (double)(Mth.cos((double)f6) * 0.2f));
                }
            }
            this.addDeltaMovement(vec32);
        }
        this.needsSync = true;
        CancellableEvent event3 = new CancellableEvent(false);
        new J4(su.P((LivingEntity)this)).R();
        Dr.e((Object)this);
        if (event3.isCancelled()) {
            return;
        }
    }

    
    protected boolean shouldTravelInFluid(FluidState fluidState) {
        return (this.isInWater() || this.modifyIsInCustomFluid(this.isInLava())) && this.isAffectedByFluids() && !this.canStandOnFluid(fluidState);
    }

    
    protected Map<EquipmentSlot, ItemStack> collectEquipmentChanges(Map<EquipmentSlot, ItemStack> map) {
        AttributeMap attributeMap;
        ItemStack itemStack;
        ItemStack itemStack2;
        Map map2 = null;
        for (EquipmentSlot object : EquipmentSlot.VALUES) {
            itemStack2 = map.get(object);
            if (!this.equipmentHasChanged(itemStack2, itemStack = this.getItemBySlot(object))) continue;
            if (map2 == null) {
                map2 = Maps.newEnumMap(EquipmentSlot.class);
            }
            this.onGetEquipmentChanges(null, object, itemStack2, itemStack);
            map2.put(object, itemStack);
            attributeMap = this.getAttributes();
            if (itemStack2.isEmpty()) continue;
            this.stopLocationBasedEffects(itemStack2, object, attributeMap);
        }
        if (map2 != null) {
            for (Map.Entry entry : map2.entrySet()) {
                itemStack2 = (EquipmentSlot)entry.getKey();
                itemStack = (ItemStack)entry.getValue();
                if (itemStack.isEmpty() || itemStack.isBroken()) continue;
                itemStack.forEachModifier((EquipmentSlot)itemStack2, (holder, attributeModifier) -> {
                    AttributeInstance attributeInstance = this.attributes.getInstance(holder);
                    if (attributeInstance != null) {
                        attributeInstance.removeModifier(attributeModifier.id());
                        attributeInstance.addTransientModifier(attributeModifier);
                    }
                });
                Level level = this.level();
                if (!(level instanceof ServerLevel)) continue;
                attributeMap = (ServerLevel)level;
                EnchantmentHelper.runLocationChangedEffects((ServerLevel)attributeMap, (ItemStack)itemStack, (LivingEntity)this, (EquipmentSlot)itemStack2);
            }
        }
        return map2;
    }

    
    private boolean checkBedExists() {
        return this.getSleepingPos().map(blockPos -> {
            Boolean bl = this.level().getBlockState(blockPos).getBlock() instanceof BedBlock;
            Boolean bl2 = bl;
            bl2 = new CallbackInfoReturnable("lambda$checkBedExists$0", true, (Object)bl2);
            this.onIsSleepingInBed((BlockPos)blockPos, (CallbackInfoReturnable)bl2);
            if (bl2.isCancelled()) {
                return (Boolean)bl2.getReturnValue();
            }
            return bl;
        }).orElse(false);
    }

    
    private void updatingUsingItem() {
        if (this.isUsingItem()) {
            if (ItemStack.isSameItem(this.getItemInHand(this.getUsedItemHand()), this.useItem)) {
                this.useItem = this.getItemInHand(this.getUsedItemHand());
                this.updateUsingItem(this.useItem);
            } else {
                Object local2_1 = null;
                LivingEntity livingEntity = this;
                ItemStack itemStack = HookBridge.m(livingEntity);
                if (itemStack == null) {
                    Object[] objectArray = new Object[]{livingEntity};
                    ((LivingEntity)objectArray[0]).stopUsingItem();
                } else {
                    this.useItem = itemStack;
                    this.useItemRemaining = itemStack.getUseDuration(livingEntity);
                }
            }
        }
    }

    
    protected void updateFallFlying() {
        this.checkFallDistanceAccumulation();
        if (!this.level().isClientSide()) {
            if (!this.canGlide()) {
                this.setSharedFlag(7, false);
                return;
            }
            int n = this.fallFlyTicks + 1;
            if (n % 10 == 0) {
                int n2 = n / 10;
                if (n2 % 2 == 0) {
                    List<EquipmentSlot> list = EquipmentSlot.VALUES.stream().filter(equipmentSlot -> LivingEntity.canGlideUsing(this.getItemBySlot((EquipmentSlot)equipmentSlot), equipmentSlot)).toList();
                    CallbackInfo callbackInfo = new CallbackInfo("updateFallFlying", true);
                    this.onInjectElytraTick(callbackInfo);
                    if (callbackInfo.isCancelled()) {
                        return;
                    }
                    EquipmentSlot equipmentSlot2 = (EquipmentSlot)Util.getRandom(list, (RandomSource)this.random);
                    this.getItemBySlot(equipmentSlot2).hurtAndBreak(1, this, equipmentSlot2);
                }
                this.gameEvent((Holder<GameEvent>)GameEvent.ELYTRA_GLIDE);
            }
        }
    }

    
    protected void tickHeadTurn(float f) {
        float f2 = Mth.wrapDegrees((float)(f - this.yBodyRot));
        this.yBodyRot += f2 * 0.3f;
        float f3 = this.getYRot();
        float f4 = Mth.wrapDegrees((float)(Dr.i((LivingEntity)this, (float)f3) - this.yBodyRot));
        float f5 = this.getMaxHeadRotationRelativeToBody();
        if (Math.abs(f4) > f5) {
            this.yBodyRot += f4 - (float)Mth.sign((double)f4) * f5;
        }
    }

    
    public void startSleeping(BlockPos blockPos) {
        if (this.isPassenger()) {
            this.stopRiding();
        }
        BlockState blockState = this.level().getBlockState(blockPos);
        if ((blockState = this.localvar$zeo000$fabric_entity_events_v1$modifyBedForOccupiedState(blockState, blockPos)).getBlock() instanceof BedBlock) {
            int n = 3;
            BlockState blockState2 = (BlockState)blockState.setValue((Property)BedBlock.OCCUPIED, (Comparable)Boolean.valueOf(true));
            BlockPos blockPos2 = blockPos;
            Level level = this.level();
            this.redirectSetOccupiedState(level, blockPos2, blockState2, n);
        }
        this.setPose(Pose.SLEEPING);
        this.setPosToBed(blockPos);
        this.setSleepingPos(blockPos);
        this.setDeltaMovement(Vec3.ZERO);
        this.needsSync = true;
        this.onSleep(blockPos, null);
    }

    
    public EquipmentSlot getEquipmentSlotForItem(ItemStack itemStack) {
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("getEquipmentSlotForItem", true);
        this.onGetPreferredEquipmentSlot(itemStack, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return (EquipmentSlot)callbackInfoReturnable.getReturnValue();
        }
        Equippable equippable = (Equippable)itemStack.get(DataComponents.EQUIPPABLE);
        if (equippable != null && this.canUseSlot(equippable.slot())) {
            return equippable.slot();
        }
        return EquipmentSlot.MAINHAND;
    }

    
    protected void tickEffects() {
        Object object = this.level();
        if (object instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)object;
            object = this.activeEffects.keySet().iterator();
            try {
                while (object.hasNext()) {
                    Holder holder = (Holder)object.next();
                    MobEffectInstance mobEffectInstance = this.activeEffects.get(holder);
                    if (!mobEffectInstance.tickServer(serverLevel, this, () -> this.onEffectUpdated(mobEffectInstance, true, null))) {
                        this.onBeforeExpireRemoveEffect(null, mobEffectInstance);
                        object.remove();
                        this.onEffectsRemoved(List.of(mobEffectInstance));
                        continue;
                    }
                    if (mobEffectInstance.getDuration() % 600 != 0) continue;
                    this.onEffectUpdated(mobEffectInstance, false, null);
                }
            }

        } else {
            for (MobEffectInstance mobEffectInstance : this.activeEffects.values()) {
                mobEffectInstance.tickClient();
            }
            object = (List)this.entityData.get(DATA_EFFECT_PARTICLES);
            if (!object.isEmpty()) {
                int n;
                boolean bl = (Boolean)this.entityData.get(DATA_EFFECT_AMBIENCE_ID);
                int n2 = this.isInvisible() ? 15 : 4;
                int n3 = n = bl ? 5 : 1;
                if (this.random.nextInt(n2 * n) == 0) {
                    this.level().addParticle((ParticleOptions)Util.getRandom((List)object, (RandomSource)this.random), this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 1.0, 1.0, 1.0);
                }
            }
        }
    }

    
    protected void onEffectsRemoved(Collection<MobEffectInstance> collection) {
        if (this.level().isClientSide()) {
            this.onAfterRemoveEffect(collection, null);
            return;
        }
        this.effectsDirty = true;
        for (MobEffectInstance mobEffectInstance : collection) {
            ((MobEffect)mobEffectInstance.getEffect().value()).removeAttributeModifiers(this.getAttributes());
            for (Entity entity : this.getPassengers()) {
                if (!(entity instanceof ServerPlayer)) continue;
                ServerPlayer serverPlayer = (ServerPlayer)entity;
                serverPlayer.connection.send((Packet)new ClientboundRemoveMobEffectPacket(this.getId(), mobEffectInstance.getEffect()));
            }
        }
        this.refreshDirtyAttributes();
        this.onAfterRemoveEffect(collection, null);
    }

    
    public boolean removeAllEffects() {
        if (this.level().isClientSide()) {
            return false;
        }
        if (this.activeEffects.isEmpty()) {
            return false;
        }
        this.onBeforeRemoveAllEffects(null);
        HashMap hashMap = Maps.newHashMap(this.activeEffects);
        Map<Holder<MobEffect>, MobEffectInstance> map = this.activeEffects;
        this.wrapAllowRemoveAllEffects(map, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)1, (String)"[java.util.Map]");
            ((Map)objectArray[0]).clear();
            return null;
        });
        this.onEffectsRemoved(hashMap.values());
        return true;
    }

    
    public void forceAddEffect(MobEffectInstance mobEffectInstance, Entity entity) {
        boolean bl = this.canBeAffected(mobEffectInstance);
        this.onBeforeForceAddEffect(mobEffectInstance, entity, null);
        if (!bl) {
            return;
        }
        MobEffectInstance mobEffectInstance2 = this.activeEffects.put((Holder<MobEffect>)mobEffectInstance.getEffect(), mobEffectInstance);
        if (mobEffectInstance2 == null) {
            this.onEffectAdded(mobEffectInstance, entity);
        } else {
            mobEffectInstance.copyBlendState(mobEffectInstance2);
            this.onEffectUpdated(mobEffectInstance, true, entity);
        }
    }

    
    private boolean trapdoorUsableAsLadder(BlockPos blockPos, BlockState blockState) {
        if (((Boolean)blockState.getValue((Property)TrapDoorBlock.OPEN)).booleanValue()) {
            BlockState blockState2 = this.level().getBlockState(blockPos.below());
            CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("trapdoorUsableAsLadder", true);
            this.onAllowTaggedBlocksForTrapdoorClimbing(blockPos, blockState, callbackInfoReturnable, blockState2);
            if (callbackInfoReturnable.isCancelled()) {
                return callbackInfoReturnable.getReturnValueZ();
            }
            return blockState2.is((Object)Blocks.LADDER) && blockState2.getValue((Property)LadderBlock.FACING) == blockState.getValue((Property)TrapDoorBlock.FACING);
        }
        return false;
    }

    
    private int getCurrentSwingDuration() {
        InteractionHand interactionHand = this.swingingArm != null ? this.swingingArm : InteractionHand.MAIN_HAND;
        ItemStack itemStack = this.getItemInHand(interactionHand);
        int n = itemStack.getSwingAnimation().duration();
        if (MobEffectUtil.hasDigSpeed((LivingEntity)this)) {
            int n2 = n - (1 + MobEffectUtil.getDigSpeedAmplification((LivingEntity)this));
            NoSwing uC2 = (NoSwing)GrimBridge.H(NoSwing.class);
            SwingAnimations uP = (SwingAnimations)GrimBridge.H(SwingAnimations.class);
            InteractionHand interactionHand2 = this.swingingArm != null ? this.swingingArm : InteractionHand.MAIN_HAND;
            ItemStack itemStack2 = this.getItemInHand(interactionHand2);
            OM oM = GrimBridge.q();
            return (uC2 == null || !uC2.L()) && uP != null && uP.L() && uP.C((Pg)new zd(itemStack2)) && oM != null ? (int)((float)n2 * oM.X().L()) : n2;
        }
        if (this.hasEffect((Holder<MobEffect>)MobEffects.MINING_FATIGUE)) {
            int n3 = n + (1 + this.getEffect((Holder<MobEffect>)MobEffects.MINING_FATIGUE).getAmplifier()) * 2;
            NoSwing uC3 = (NoSwing)GrimBridge.H(NoSwing.class);
            SwingAnimations uP = (SwingAnimations)GrimBridge.H(SwingAnimations.class);
            InteractionHand interactionHand3 = this.swingingArm != null ? this.swingingArm : InteractionHand.MAIN_HAND;
            ItemStack itemStack3 = this.getItemInHand(interactionHand3);
            OM oM = GrimBridge.q();
            return (uC3 == null || !uC3.L()) && uP != null && uP.L() && uP.C((Pg)new zd(itemStack3)) && oM != null ? (int)((float)n3 * oM.X().L()) : n3;
        }
        int n4 = n;
        NoSwing uC4 = (NoSwing)GrimBridge.H(NoSwing.class);
        SwingAnimations uP = (SwingAnimations)GrimBridge.H(SwingAnimations.class);
        InteractionHand interactionHand4 = this.swingingArm != null ? this.swingingArm : InteractionHand.MAIN_HAND;
        ItemStack itemStack4 = this.getItemInHand(interactionHand4);
        OM oM = GrimBridge.q();
        return (uC4 == null || !uC4.L()) && uP != null && uP.L() && uP.C((Pg)new zd(itemStack4)) && oM != null ? (int)((float)n4 * oM.X().L()) : n4;
    }

    
    public boolean hurtServer(ServerLevel serverLevel, DamageSource damageSource, float f) {
        Entity entity;
        Object object;
        LivingEntity livingEntity;
        boolean bl;
        LivingEntity livingEntity2;
        boolean bl2;
        if (this.isInvulnerableTo(serverLevel, damageSource)) {
            return false;
        }
        if (this.isDeadOrDying()) {
            return false;
        }
        if (damageSource.is(DamageTypeTags.IS_FIRE) && this.hasEffect((Holder<MobEffect>)MobEffects.FIRE_RESISTANCE)) {
            return false;
        }
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("hurtServer", true);
        this.onBeforeDamage(serverLevel, damageSource, f, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return callbackInfoReturnable.getReturnValueZ();
        }
        if (this.isSleeping()) {
            this.stopSleeping();
        }
        this.noActionTime = 0;
        if (f < 0.0f) {
            f = 0.0f;
        }
        float f2 = f;
        ItemStack itemStack = this.getUseItem();
        float f3 = this.applyItemBlocking(serverLevel, damageSource, f);
        f -= f3;
        boolean bl3 = bl2 = f3 > 0.0f;
        if (damageSource.is(DamageTypeTags.IS_FREEZING) && this.is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES)) {
            f *= 5.0f;
        }
        if (damageSource.is(DamageTypeTags.DAMAGES_HELMET) && !this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            this.hurtHelmet(damageSource, f);
            f *= 0.75f;
        }
        if (Float.isNaN(f) || Float.isInfinite(f)) {
            f = Float.MAX_VALUE;
        }
        boolean bl4 = true;
        if ((float)this.invulnerableTime > 10.0f && !damageSource.is(DamageTypeTags.BYPASSES_COOLDOWN)) {
            if (f <= this.lastHurt) {
                return false;
            }
            this.actuallyHurt(serverLevel, damageSource, f - this.lastHurt);
            this.lastHurt = f;
            bl4 = false;
        } else {
            this.lastHurt = f;
            this.invulnerableTime = 20;
            this.actuallyHurt(serverLevel, damageSource, f);
            this.hurtTime = this.hurtDuration = 10;
        }
        this.resolveMobResponsibleForDamage(damageSource);
        this.resolvePlayerResponsibleForDamage(damageSource);
        if (bl4) {
            BlocksAttacks blocksAttacks = (BlocksAttacks)itemStack.get(DataComponents.BLOCKS_ATTACKS);
            if (bl2 && blocksAttacks != null) {
                blocksAttacks.onBlocked(serverLevel, this);
            } else {
                serverLevel.broadcastDamageEvent((Entity)this, damageSource);
            }
            if (!(damageSource.is(DamageTypeTags.NO_IMPACT) || bl2 && !(f > 0.0f))) {
                this.markHurt();
            }
            if (!damageSource.is(DamageTypeTags.NO_KNOCKBACK)) {
                this.dealDefaultKnockback(damageSource, f, bl2);
            }
        }
        if (this.redirectBeforeEntityKilled(livingEntity2 = this, serverLevel, damageSource, f)) {
            if (!this.checkTotemDeathProtection(damageSource)) {
                if (bl4) {
                    this.makeSound(this.getDeathSound());
                    this.playSecondaryHurtSound(damageSource);
                }
                this.die(damageSource);
            }
        } else if (bl4) {
            this.playHurtSound(damageSource);
            this.playSecondaryHurtSound(damageSource);
        }
        boolean bl5 = bl = !bl2 || f > 0.0f;
        if (bl) {
            this.lastDamageSource = damageSource;
            this.lastDamageStamp = this.level().getGameTime();
            for (MobEffectInstance entity2 : this.getActiveEffects()) {
                entity2.onMobHurt(serverLevel, this, damageSource, f);
            }
        }
        if ((livingEntity = this) instanceof ServerPlayer) {
            object = (ServerPlayer)livingEntity;
            CriteriaTriggers.ENTITY_HURT_PLAYER.trigger((ServerPlayer)object, damageSource, f2, f, bl2);
            if (f3 > 0.0f && f3 < 3.4028235E37f) {
                object.awardStat(Stats.DAMAGE_BLOCKED_BY_SHIELD, Math.round(f3 * 10.0f));
            }
        }
        if ((entity = damageSource.getEntity()) instanceof ServerPlayer) {
            object = (ServerPlayer)entity;
            CriteriaTriggers.PLAYER_HURT_ENTITY.trigger((ServerPlayer)object, (Entity)this, damageSource, f2, f, bl2);
        }
        this.onAfterDamage(serverLevel, damageSource, f, null, f2, bl2);
        return bl;
    }

    
    public void baseTick() {
        Level level;
        ServerLevel serverLevel;
        Object object;
        this.oAttackAnim = this.attackAnim;
        if (this.firstTick) {
            this.getSleepingPos().ifPresent(this::setPosToBed);
        }
        if ((object = this.level()) instanceof ServerLevel) {
            serverLevel = (ServerLevel)object;
            EnchantmentHelper.tickEffects((ServerLevel)serverLevel, (LivingEntity)this);
        }
        super.baseTick();
        serverLevel = Profiler.get();
        serverLevel.push("livingEntityBaseTick");
        if (this.isAlive() && (level = this.level()) instanceof ServerLevel) {
            double d;
            double d2;
            object = (ServerLevel)level;
            boolean bl = this instanceof Player;
            if (this.isInWall()) {
                this.hurtServer((ServerLevel)object, this.damageSources().inWall(), 1.0f);
            } else if (bl && !object.getWorldBorder().isWithinBounds(this.getBoundingBox()) && (d2 = object.getWorldBorder().getDistanceToBorder((Entity)this) + object.getWorldBorder().getSafeZone()) < 0.0 && (d = object.getWorldBorder().getDamagePerBlock()) > 0.0) {
                this.hurtServer((ServerLevel)object, this.damageSources().outOfBorder(), Math.max(1, Mth.floor((double)(-d2 * d))));
            }
            if (this.modifyCustomFluidDrowning(this.isEyeInFluid((TagKey<Fluid>)FluidTags.WATER)) && !object.getBlockState(BlockPos.containing((double)this.getX(), (double)this.getEyeY(), (double)this.getZ())).is((Object)Blocks.BUBBLE_COLUMN)) {
                boolean bl2;
                boolean bl3 = bl2 = !this.canBreatheUnderwater() && !MobEffectUtil.hasWaterBreathing((LivingEntity)this) && (!bl || !((Player)((Object)this)).getAbilities().invulnerable);
                if (bl2) {
                    this.setAirSupply(this.decreaseAirSupply(this.getAirSupply()));
                    if (this.shouldTakeDrowningDamage()) {
                        this.setAirSupply(0);
                        object.broadcastEntityEvent((Entity)this, (byte)67);
                        this.hurtServer((ServerLevel)object, this.damageSources().drown(), 2.0f);
                    }
                } else if (this.getAirSupply() < this.getMaxAirSupply() && MobEffectUtil.shouldEffectsRefillAirsupply((LivingEntity)this)) {
                    this.setAirSupply(this.increaseAirSupply(this.getAirSupply()));
                }
                if (this.isPassenger() && this.getVehicle() != null && this.getVehicle().dismountsUnderwater()) {
                    this.stopRiding();
                }
            } else if (this.getAirSupply() < this.getMaxAirSupply()) {
                this.setAirSupply(this.increaseAirSupply(this.getAirSupply()));
            }
            BlockPos blockPos = this.blockPosition();
            if (!Objects.equal((Object)this.lastPos, (Object)blockPos)) {
                this.lastPos = blockPos;
                this.onChangedBlock((ServerLevel)object, blockPos);
            }
        }
        if (this.hurtTime > 0) {
            --this.hurtTime;
        }
        if (this.invulnerableTime > 0 && !(this instanceof ServerPlayer)) {
            --this.invulnerableTime;
        }
        if (this.isDeadOrDying() && this.level().shouldTickDeath((Entity)this)) {
            this.tickDeath();
        }
        if (this.lastHurtByPlayerMemoryTime > 0) {
            --this.lastHurtByPlayerMemoryTime;
        } else {
            this.lastHurtByPlayer = null;
        }
        if (this.lastHurtMob != null && !this.lastHurtMob.isAlive()) {
            this.lastHurtMob = null;
        }
        if ((object = this.getLastHurtByMob()) != null) {
            if (!((LivingEntity)object).isAlive()) {
                this.setLastHurtByMob(null);
            } else if (this.tickCount - this.lastHurtByMobTimestamp > 100) {
                this.setLastHurtByMob(null);
            }
        }
        this.tickEffects();
        this.yHeadRotO = this.yHeadRot;
        this.yBodyRotO = this.yBodyRot;
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
        serverLevel.pop();
    }

    
    private boolean removeEffect$mixinextras$wrapped$445(Holder holder) {
        this.onBeforeRemoveEffect(holder, null);
        MobEffectInstance mobEffectInstance = this.removeEffectNoUpdate((Holder<MobEffect>)holder);
        if (mobEffectInstance != null) {
            this.onEffectsRemoved(List.of(mobEffectInstance));
            return true;
        }
        return false;
    }

}
