 

















package grim.mixins;

import a.J7;
import a.JB;
import a.JG;
import a.P2;
import a.su;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalRefImpl;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import grim.mixin.Mixin;
import grim.modules.movement.Flight;
import grim.modules.movement.NoSlow;
import grim.modules.player.AntiInvisible;
import grim.modules.player.Freecam;
import grim.modules.visuals.Glow;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.registry.fluid.FluidBehavior;
import net.fabricmc.fabric.impl.attachment.sync.AttachmentTargetInfo;
import net.fabricmc.fabric.impl.content.registry.fluid.EntityFluidInteractionRegistryImpl;
import net.fabricmc.fabric.impl.debug.EntityDebugSubscriptionRegistryImpl;
import net.fabricmc.fabric.impl.particle.BlockParticleOptionExtension;
import net.fabricmc.fabric.impl.permission.EntityPermissionContext;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(target = "net.minecraft.world.entity.Entity")
public abstract class EntityMixin {
    
    
    
    private boolean modifyCheckForCustomFluids(boolean bl) {
        return bl || !this.wasTouchingCustomFluid.isEmpty();
    }

    
    
    private void onCreatePermissionContext(EntityType entityType, Level level, CallbackInfo callbackInfo) {
        this.context = new EntityPermissionContext(this);
    }

    
    
    private BlockParticleOption modifyBlockStateParticleOption(BlockParticleOption blockParticleOption, BlockPos blockPos) {
        ((BlockParticleOptionExtension)blockParticleOption).fabric_setBlockPos(blockPos);
        return blockParticleOption;
    }

    
    
    private boolean modifyPreventParticlesInFluids(boolean bl) {
        if (!bl) {
            return false;
        }
        return this.wasTouchingCustomFluid.isEmpty();
    }

    
    
    private boolean wrapCheckIfStandingInSwimmableFluid(FluidState fluidState, TagKey tagKey, Operation operation, LocalRef localRef) {
        if (((Boolean)operation.call(new Object[]{fluidState, tagKey})).booleanValue()) {
            return true;
        }
        for (TagKey tagKey2 : (Set)localRef.get()) {
            if (!fluidState.is(tagKey2)) continue;
            return true;
        }
        return false;
    }

    
    
    private boolean modifyCheckIfUnderSwimmableFluid(boolean bl, LocalRef localRef) {
        HashSet<TagKey> hashSet = new HashSet<TagKey>();
        localRef.set(hashSet);
        for (TagKey tagKey : this.wasTouchingCustomFluid) {
            boolean bl2 = this.fluidInteraction.isEyeInFluid(tagKey);
            if (!bl2 || !EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey).canSwimInFluid(tagKey, this)) continue;
            bl = true;
            hashSet.add(tagKey);
        }
        return bl;
    }

    
    
    private boolean modifyHandleCustomFluidInteractionUpdates(boolean bl) {
        boolean bl2 = this.isPushedByFluid();
        for (TagKey tagKey : EntityFluidInteractionRegistryImpl.getTrackedFluids()) {
            boolean bl3 = this.fluidInteraction.isInFluid(tagKey);
            boolean bl4 = this.wasTouchingCustomFluid.contains(tagKey);
            if (bl3) {
                FluidBehavior fluidBehavior = EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey);
                if (!bl4) {
                    fluidBehavior.onFluidEntered(tagKey, this, this.firstTick);
                    this.wasTouchingCustomFluid.add(tagKey);
                }
                bl = true;
                fluidBehavior.handleFluidInteractionUpdate(tagKey, this, this.fluidInteraction, bl2);
                continue;
            }
            if (!bl4) continue;
            this.wasTouchingCustomFluid.remove(tagKey);
            EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey).onFluidExited(tagKey, this);
        }
        return bl;
    }

    
    
    private boolean modifyCheckCustomFluids(boolean bl) {
        if (bl) {
            return true;
        }
        for (TagKey tagKey : this.wasTouchingCustomFluid) {
            boolean bl2 = this.fluidInteraction.isInFluid(tagKey);
            if (!bl2 || !EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey).canSwimInFluid(tagKey, this)) continue;
            return true;
        }
        return false;
    }

    
    
    private boolean modifyCheckIfInSwimmableFluid(boolean bl) {
        if (bl) {
            return true;
        }
        for (TagKey tagKey : this.wasTouchingCustomFluid) {
            boolean bl2 = this.fluidInteraction.isInFluid(tagKey);
            if (!bl2 || !EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey).canSwimInFluid(tagKey, this)) continue;
            return true;
        }
        return false;
    }

    
    
    private void onWriteEntityAttachments(ValueOutput valueOutput, CallbackInfo callbackInfo) {
        this.fabric_writeAttachmentsToNbt(valueOutput);
    }

    
    
    private void onReadEntityAttachments(ValueInput valueInput, CallbackInfo callbackInfo) {
        this.fabric_readAttachmentsFromNbt(valueInput);
    }

    
    
    private Entity wrapAfterDimensionChanged(Entity entity, ServerLevel serverLevel, ServerLevel serverLevel2, TeleportTransition teleportTransition, Operation operation) {
        Entity entity2 = (Entity)operation.call(new Object[]{entity, serverLevel, serverLevel2, teleportTransition});
        if (entity2 != null) {
            ((ServerEntityLevelChangeEvents.AfterEntityChange)ServerEntityLevelChangeEvents.AFTER_ENTITY_CHANGE_LEVEL.invoker()).afterChangeLevel(this, entity2, (ServerLevel)this.level, (ServerLevel)entity2.level());
        }
        return entity2;
    }

    
    
    private void onAddDebugValues(ServerLevel serverLevel, DebugValueSource.Registration registration, CallbackInfo callbackInfo) {
        EntityDebugSubscriptionRegistryImpl.addDebugValues((Object)this, (DebugValueSource.Registration)registration);
    }

    
    
    private Set modifyAddCustomTags(Set set) {
        HashSet hashSet = new HashSet(set);
        hashSet.addAll(EntityFluidInteractionRegistryImpl.getTrackedFluids());
        return hashSet;
    }

    
    
    private void onSetId(int n, CallbackInfo callbackInfo) {
        AttachmentTargetInfo.EntityTarget entityTarget = new AttachmentTargetInfo.EntityTarget(this.id);
        AttachmentTargetInfo.EntityTarget entityTarget2 = new AttachmentTargetInfo.EntityTarget(n);
        this.fabric_updateSyncTarget((AttachmentTargetInfo)entityTarget, (AttachmentTargetInfo)entityTarget2);
    }

    
    
    private void recovered$init(EntityType<?> entityType, Level level) {
        this.passengers = ImmutableList.of();
        this.deltaMovement = Vec3.ZERO;
        this.bb = INITIAL_AABB;
        this.stuckSpeedMultiplier = Vec3.ZERO;
        this.random = RandomSource.create();
        Set<TagKey> set = Set.of(FluidTags.WATER, FluidTags.LAVA);
        this.fluidInteraction = new EntityFluidInteraction(this.modifyAddCustomTags(set));
        this.firstTick = true;
        this.levelCallback = EntityInLevelCallback.NULL;
        this.packetPositionCodec = new VecDeltaCodec();
        this.uuid = Mth.createInsecureUUID((RandomSource)this.random);
        this.stringUUID = this.uuid.toString();
        this.tags = Sets.newHashSet();
        this.pistonDeltas = new double[]{0.0, 0.0, 0.0};
        this.mainSupportingBlockPos = Optional.empty();
        this.onGroundNoBlocks = false;
        this.lastKnownSpeed = Vec3.ZERO;
        this.inBlockState = null;
        this.movementThisTick = new ArrayDeque(100);
        this.finalMovementsThisTick = new ObjectArrayList();
        this.visitedBlocks = new LongOpenHashSet();
        this.insideEffectCollector = new InsideBlockEffectApplier.StepBasedCollector();
        this.customData = CustomData.EMPTY;
        this.type = entityType;
        this.level = level;
        this.id = level.getNextEntityId();
        this.dimensions = entityType.getDimensions();
        this.position = Vec3.ZERO;
        this.blockPosition = BlockPos.ZERO;
        this.chunkPosition = ChunkPos.ZERO;
        SynchedEntityData.Builder builder = new SynchedEntityData.Builder((SyncedDataHolder)this);
        builder.define(DATA_SHARED_FLAGS_ID, (Object)0);
        builder.define(DATA_AIR_SUPPLY_ID, (Object)this.getMaxAirSupply());
        builder.define(DATA_CUSTOM_NAME_VISIBLE, (Object)false);
        builder.define(DATA_CUSTOM_NAME, Optional.empty());
        builder.define(DATA_SILENT, (Object)false);
        builder.define(DATA_NO_GRAVITY, (Object)false);
        builder.define(DATA_POSE, (Object)Pose.STANDING);
        builder.define(DATA_TICKS_FROZEN, (Object)0);
        this.defineSynchedData(builder);
        this.entityData = builder.build();
        this.setPos(0.0, 0.0, 0.0);
        this.eyeHeight = this.dimensions.eyeHeight();
        this.onCreatePermissionContext(entityType, level, null);
    }

    
    public void load(ValueInput valueInput) {
        try {
            Vec3 vec3 = valueInput.read(TAG_POS, Vec3.CODEC).orElse(Vec3.ZERO);
            Vec3 vec32 = valueInput.read(TAG_MOTION, Vec3.CODEC).orElse(Vec3.ZERO);
            Vec2 vec2 = valueInput.read(TAG_ROTATION, Vec2.CODEC).orElse(Vec2.ZERO);
            this.setDeltaMovement(Math.abs(vec32.x) > 10.0 ? 0.0 : vec32.x, Math.abs(vec32.y) > 10.0 ? 0.0 : vec32.y, Math.abs(vec32.z) > 10.0 ? 0.0 : vec32.z);
            this.needsSync = true;
            double d = 3.0000512E7;
            this.setPosRaw(Mth.clamp((double)vec3.x, (double)-3.0000512E7, (double)3.0000512E7), Mth.clamp((double)vec3.y, (double)-2.0E7, (double)2.0E7), Mth.clamp((double)vec3.z, (double)-3.0000512E7, (double)3.0000512E7));
            this.setYRot(vec2.x);
            this.setXRot(vec2.y);
            this.setOldPosAndRot();
            this.setYHeadRot(this.getYRot());
            this.setYBodyRot(this.getYRot());
            this.fallDistance = valueInput.getDoubleOr(TAG_FALL_DISTANCE, 0.0);
            this.remainingFireTicks = valueInput.getShortOr(TAG_FIRE, (short)0);
            this.setAirSupply(valueInput.getIntOr(TAG_AIR, this.getMaxAirSupply()));
            this.onGround = valueInput.getBooleanOr(TAG_ON_GROUND, false);
            this.invulnerable = valueInput.getBooleanOr(TAG_INVULNERABLE, false);
            this.portalCooldown = valueInput.getIntOr(TAG_PORTAL_COOLDOWN, 0);
            valueInput.read(TAG_UUID, UUIDUtil.CODEC).ifPresent(uUID -> {
                this.uuid = uUID;
                this.stringUUID = this.uuid.toString();
            });
            if (!(Double.isFinite(this.getX()) && Double.isFinite(this.getY()) && Double.isFinite(this.getZ()))) {
                throw new IllegalStateException("Entity has invalid position");
            }
            if (!Double.isFinite(this.getYRot()) || !Double.isFinite(this.getXRot())) {
                throw new IllegalStateException("Entity has invalid rotation");
            }
            this.reapplyPosition();
            this.setRot(this.getYRot(), this.getXRot());
            this.setCustomName(valueInput.read(TAG_CUSTOM_NAME, ComponentSerialization.CODEC).orElse(null));
            this.setCustomNameVisible(valueInput.getBooleanOr("CustomNameVisible", false));
            this.setSilent(valueInput.getBooleanOr(TAG_SILENT, false));
            this.setNoGravity(valueInput.getBooleanOr(TAG_NO_GRAVITY, false));
            this.setGlowingTag(valueInput.getBooleanOr(TAG_GLOWING, false));
            this.setTicksFrozen(valueInput.getIntOr("TicksFrozen", 0));
            this.hasVisualFire = valueInput.getBooleanOr("HasVisualFire", false);
            this.customData = valueInput.read(TAG_DATA, CustomData.CODEC).orElse(CustomData.EMPTY);
            this.tags.clear();
            valueInput.read("Tags", TAG_LIST_CODEC).ifPresent(this.tags::addAll);
            this.onReadEntityAttachments(valueInput, null);
            this.readAdditionalSaveData(valueInput);
            if (this.repositionEntityAfterLoad()) {
                this.reapplyPosition();
            }
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"Loading entity NBT");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being loaded");
            this.fillCrashReportCategory(crashReportCategory);
            throw new ReportedException(crashReport);
        }
    }

    
    public void push(Entity entity) {
        double d;
        if (this.isPassengerOfSameVehicle(entity)) {
            return;
        }
        if (entity.noPhysics || this.noPhysics) {
            return;
        }
        double d2 = entity.getX() - this.getX();
        double d3 = Mth.absMax((double)d2, (double)(d = entity.getZ() - this.getZ()));
        if (d3 >= (double)0.01f) {
            d3 = Math.sqrt(d3);
            d2 /= d3;
            d /= d3;
            double d4 = 1.0 / d3;
            if (d4 > 1.0) {
                d4 = 1.0;
            }
            d2 *= d4;
            d *= d4;
            d2 *= (double)0.05f;
            d *= (double)0.05f;
            if (!this.isVehicle() && this.isPushable()) {
                Object local29_6 = null;
                double d5 = -d;
                double d6 = 0.0;
                double d7 = -d2;
                Entity entity2 = this;
                J7 j7 = new J7(su.f((Entity)entity2));
                j7.R();
                double d8 = j7.b();
                if (d8 > 0.0) {
                    Object[] objectArray = new Object[]{entity2, d7 * d8, d6 * d8, d5 * d8};
                    ((Entity)objectArray[0]).push((Double)objectArray[1], (Double)objectArray[2], (Double)objectArray[3]);
                }
            }
            if (!entity.isVehicle() && entity.isPushable()) {
                Object local17_14 = null;
                double d9 = d;
                double d10 = 0.0;
                double d11 = d2;
                Entity entity3 = entity;
                J7 j7 = new J7(su.f((Entity)entity3));
                j7.R();
                double d12 = j7.b();
                if (d12 > 0.0) {
                    Object[] objectArray = new Object[]{entity3, d11 * d12, d10 * d12, d9 * d12};
                    ((Entity)objectArray[0]).push((Double)objectArray[1], (Double)objectArray[2], (Double)objectArray[3]);
                }
            }
        }
    }

    
    public void setId(int n) {
        this.onSetId(n, null);
        this.id = n;
    }

    
    public Entity teleport(TeleportTransition teleportTransition) {
        boolean bl;
        ServerLevel serverLevel;
        Level level;
        block6: {
            block5: {
                level = this.level();
                if (!(level instanceof ServerLevel)) break block5;
                serverLevel = (ServerLevel)level;
                if (!this.isRemoved()) break block6;
            }
            return null;
        }
        level = teleportTransition.newLevel();
        boolean bl2 = bl = level.dimension() != serverLevel.dimension();
        if (!teleportTransition.asPassenger()) {
            this.stopRiding();
        }
        if (bl) {
            TeleportTransition teleportTransition2 = teleportTransition;
            Level level2 = level;
            ServerLevel serverLevel2 = serverLevel;
            Entity entity = this;
            return this.wrapAfterDimensionChanged(entity, serverLevel2, (ServerLevel)level2, teleportTransition2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)4, (String)"[net.minecraft.world.entity.Entity, net.minecraft.server.level.ServerLevel, net.minecraft.server.level.ServerLevel, net.minecraft.world.level.portal.TeleportTransition]");
                Object[] objectArray2 = objectArray;
                return ((Entity)objectArray[0]).teleportCrossDimension((ServerLevel)objectArray2[1], (ServerLevel)objectArray2[2], (TeleportTransition)objectArray2[3]);
            });
        }
        return this.teleportSameDimension(serverLevel, teleportTransition);
    }

    
    protected boolean updateFluidInteraction() {
        this.fluidInteraction.update(this, !this.isPushedByFluid());
        boolean bl = this.fluidInteraction.isInFluid(FluidTags.WATER);
        boolean bl2 = this.fluidInteraction.isInFluid(FluidTags.LAVA);
        if (bl) {
            this.resetFallDistance();
            if (!this.wasTouchingWater && !this.firstTick) {
                this.doWaterSplashEffect();
            }
        }
        this.wasTouchingWater = bl;
        if (this.isPushedByFluid()) {
            if (bl) {
                this.fluidInteraction.applyCurrentTo(FluidTags.WATER, this, 0.014);
            }
            if (bl2) {
                double d = (Boolean)this.level.environmentAttributes().getDimensionValue(EnvironmentAttributes.FAST_LAVA) != false ? 0.007 : 0.0023333333333333335;
                this.fluidInteraction.applyCurrentTo(FluidTags.LAVA, this, d);
            }
        }
        return this.modifyHandleCustomFluidInteractionUpdates(bl || bl2);
    }

    
    public boolean canSpawnSprintParticle() {
        return this.modifyPreventParticlesInFluids(this.isSprinting() && !this.isInWater() && !this.isSpectator() && !this.isCrouching() && !this.isInLava() && this.isAlive());
    }

    
    protected void spawnSprintParticle() {
        BlockPos blockPos = this.getOnPosLegacy();
        BlockState blockState = this.level().getBlockState(blockPos);
        if (blockState.getRenderShape() != RenderShape.INVISIBLE) {
            Vec3 vec3 = this.getDeltaMovement();
            BlockPos blockPos2 = this.blockPosition();
            double d = this.getX() + (this.random.nextDouble() - 0.5) * (double)this.dimensions.width();
            double d2 = this.getZ() + (this.random.nextDouble() - 0.5) * (double)this.dimensions.width();
            if (blockPos2.getX() != blockPos.getX()) {
                d = Mth.clamp((double)d, (double)blockPos.getX(), (double)((double)blockPos.getX() + 1.0));
            }
            if (blockPos2.getZ() != blockPos.getZ()) {
                d2 = Mth.clamp((double)d2, (double)blockPos.getZ(), (double)((double)blockPos.getZ() + 1.0));
            }
            this.level().addParticle((ParticleOptions)this.modifyBlockStateParticleOption(new BlockParticleOption(ParticleTypes.BLOCK, blockState), blockPos), d, this.getY() + 0.1, d2, vec3.x * -4.0, 1.5, vec3.z * -4.0);
        }
    }

    
    public void updateSwimming() {
        block3: {
            block2: {
                local1_1 = new LocalRefImpl();
                local1_1.init(null);
                if (!this.isSwimming()) break block2;
                this.setSwimming(this.isSprinting() != false && this.modifyCheckIfInSwimmableFluid(this.isInWater()) != false && this.isPassenger() == false);
                break block3;
            }
            if (!this.isSprinting() || !this.modifyCheckIfUnderSwimmableFluid(this.isUnderWater(), (LocalRef)local1_1) || this.isPassenger()) {
                this.setSwimming(false);
                return;
            }
            local3_2 = FluidTags.WATER;
            local2_3 = this.level().getFluidState(this.blockPosition);
            boolean v0 = this.wrapCheckIfStandingInSwimmableFluid(local2_3, local3_2, (Operation)null  );
            this.setSwimming(v0);
        }
    }

    
    public void moveRelative(float f, Vec3 vec3) {
        float f2 = this.getYRot();
        float f3 = f;
        Vec3 vec32 = vec3;
        Vec3 vec33 = HookBridge.v(this, vec32, f3, f2, Entity.getInputVector(vec32, f3, f2));
        this.setDeltaMovement(this.getDeltaMovement().add(vec33));
    }

    
    public boolean shouldRender(double d, double d2, double d3) {
        CancellableEvent event = new CancellableEvent(true);
        JG jG = new JG(su.f((Entity)this));
        jG.R();
        if (jG.w()) {
            event.setReturnValue((Object)false);
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        double d4 = this.getX() - d;
        double d5 = this.getY() - d2;
        double d6 = this.getZ() - d3;
        double d7 = d4 * d4 + d5 * d5 + d6 * d6;
        return this.shouldRenderAtSqrDistance(d7);
    }

    
    public void saveWithoutId(ValueOutput valueOutput) {
        try {
            int n;
            if (this.vehicle != null) {
                valueOutput.store(TAG_POS, Vec3.CODEC, (Object)new Vec3(this.vehicle.getX(), this.getY(), this.vehicle.getZ()));
            } else {
                valueOutput.store(TAG_POS, Vec3.CODEC, (Object)this.position());
            }
            valueOutput.store(TAG_MOTION, Vec3.CODEC, (Object)this.getDeltaMovement());
            valueOutput.store(TAG_ROTATION, Vec2.CODEC, (Object)new Vec2(this.getYRot(), this.getXRot()));
            valueOutput.putDouble(TAG_FALL_DISTANCE, this.fallDistance);
            valueOutput.putShort(TAG_FIRE, (short)this.remainingFireTicks);
            valueOutput.putShort(TAG_AIR, (short)this.getAirSupply());
            valueOutput.putBoolean(TAG_ON_GROUND, this.onGround());
            valueOutput.putBoolean(TAG_INVULNERABLE, this.invulnerable);
            valueOutput.putInt(TAG_PORTAL_COOLDOWN, this.portalCooldown);
            valueOutput.store(TAG_UUID, UUIDUtil.CODEC, (Object)this.getUUID());
            valueOutput.storeNullable(TAG_CUSTOM_NAME, ComponentSerialization.CODEC, (Object)this.getCustomName());
            if (this.isCustomNameVisible()) {
                valueOutput.putBoolean("CustomNameVisible", this.isCustomNameVisible());
            }
            if (this.isSilent()) {
                valueOutput.putBoolean(TAG_SILENT, this.isSilent());
            }
            if (this.isNoGravity()) {
                valueOutput.putBoolean(TAG_NO_GRAVITY, this.isNoGravity());
            }
            if (this.hasGlowingTag) {
                valueOutput.putBoolean(TAG_GLOWING, true);
            }
            if ((n = this.getTicksFrozen()) > 0) {
                valueOutput.putInt("TicksFrozen", this.getTicksFrozen());
            }
            if (this.hasVisualFire) {
                valueOutput.putBoolean("HasVisualFire", this.hasVisualFire);
            }
            if (!this.tags.isEmpty()) {
                valueOutput.store("Tags", TAG_LIST_CODEC, List.copyOf(this.tags));
            }
            if (!this.customData.isEmpty()) {
                valueOutput.store(TAG_DATA, CustomData.CODEC, (Object)this.customData);
            }
            this.onWriteEntityAttachments(valueOutput, null);
            this.addAdditionalSaveData(valueOutput);
            if (this.isVehicle()) {
                ValueOutput.ValueOutputList valueOutputList = valueOutput.childrenList(TAG_PASSENGERS);
                for (Entity entity : this.getPassengers()) {
                    ValueOutput valueOutput2;
                    if (entity.saveAsPassenger(valueOutput2 = valueOutputList.addChild())) continue;
                    valueOutputList.discardLast();
                }
                if (valueOutputList.isEmpty()) {
                    valueOutput.discard(TAG_PASSENGERS);
                }
            }
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"Saving entity NBT");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being saved");
            this.fillCrashReportCategory(crashReportCategory);
            throw new ReportedException(crashReport);
        }
    }

    
    public boolean isInvisible() {
        CancellableEvent event = new CancellableEvent(true);
        AntiInvisible uH2 = (AntiInvisible)GrimBridge.H(AntiInvisible.class);
        Entity entity = this;
        if (uH2 != null && uH2.l(su.f((Entity)entity))) {
            event.setReturnValue((Object)false);
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        return this.getSharedFlag(5);
    }

    
    public boolean isCurrentlyGlowing() {
        CancellableEvent event = new CancellableEvent(true);
        Glow ud2 = (Glow)GrimBridge.H(Glow.class);
        if (ud2 != null && ud2.L()) {
            event.setReturnValue((Object)ud2.P(su.f((Entity)this)));
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        if (this.level().isClientSide()) {
            return this.getSharedFlag(6);
        }
        return this.hasGlowingTag;
    }

    
    public float getPickRadius() {
        CancellableEvent event = new CancellableEvent(true);
        JB jB = new JB(su.f((Entity)this));
        jB.R();
        if (jB.q()) {
            event.setReturnValue((Object)Float.valueOf(jB.G()));
        }
        if (event.isCancelled()) {
            return ((Float)event.getReturnValue()).floatValue();
        }
        return 0.0f;
    }

    
    public boolean isVisuallyCrawling() {
        return this.isVisuallySwimming() && !this.modifyCheckCustomFluids(this.isInWater());
    }

    
    public void makeStuckInBlock(BlockState blockState, Vec3 vec3) {
        NoSlow uM2;
        CancellableEvent event = new CancellableEvent(true);
        if (this == Minecraft.getInstance().player && blockState.is((Object)Blocks.SWEET_BERRY_BUSH) && (uM2 = (NoSlow)GrimBridge.H(NoSlow.class)) != null && uM2.L() && uM2.s().P()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        this.resetFallDistance();
        this.stuckSpeedMultiplier = vec3;
    }

    
    public Direction getDirection() {
        Entity entity = this;
        return Direction.fromYRot(P2.Z((Entity)entity));
    }

    
    public void registerDebugValues(ServerLevel serverLevel, DebugValueSource.Registration registration) {
        this.onAddDebugValues(serverLevel, registration, null);
    }

    
    public void turn(double d, double d2) {
        Freecam u92;
        CancellableEvent event = new CancellableEvent(true);
        if (this == Minecraft.getInstance().player && (u92 = (Freecam)GrimBridge.H(Freecam.class)) != null && u92.L()) {
            u92.w(d, d2);
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        float f = (float)d2 * 0.15f;
        float f2 = (float)d * 0.15f;
        this.setXRot(this.getXRot() + f);
        this.setYRot(this.getYRot() + f2);
        this.setXRot(Mth.clamp((float)this.getXRot(), (float)-90.0f, (float)90.0f));
        this.xRotO += f;
        this.yRotO += f2;
        this.xRotO = Mth.clamp((float)this.xRotO, (float)-90.0f, (float)90.0f);
        if (this.vehicle != null) {
            this.vehicle.onPassengerTurned(this);
        }
    }

    
    public boolean isInLava() {
        CancellableEvent event = new CancellableEvent(true);
        Flight uE2 = (Flight)GrimBridge.H(Flight.class);
        if (this == Minecraft.getInstance().player && uE2 != null && uE2.L()) {
            event.setReturnValue((Object)false);
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        return !this.firstTick && this.fluidInteraction.isInFluid(FluidTags.LAVA);
    }

    
    public boolean isInWater() {
        CancellableEvent event = new CancellableEvent(true);
        Flight uE2 = (Flight)GrimBridge.H(Flight.class);
        if (this == Minecraft.getInstance().player && uE2 != null && uE2.L()) {
            event.setReturnValue((Object)false);
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        return this.wasTouchingWater;
    }

    
    public boolean isInLiquid() {
        return this.modifyCheckForCustomFluids(this.isInWater() || this.isInLava());
    }

}
