 




















package net.minecraft.world.entity;

import a.Av;
import a.Dr;
import a.ER;
import a.J4;
import a.JS;
import a.JV;
import a.Li;
import a.OM;
import a.P2;
import a.Pg;
import a.SI;
import a.TU;
import a.UP;
import a.V3;
import a._P;
import a.su;
import a.uC;
import a.u_;
import a.xB;
import a.zd;
import b.b;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalRefImpl;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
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
import net.fabricmc.fabric.mixin.content.registry.fluid.LivingEntityAccessor;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.DeathProtection;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HoneyBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.entity.UniquelyIdentifyable;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.waypoints.Waypoint;
import net.minecraft.world.waypoints.WaypointTransmitter;
import org.jetbrains.annotations.Contract;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public abstract class LivingEntity
extends Entity
implements Attackable,
WaypointTransmitter,
LivingEntityAccessor {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String TAG_ACTIVE_EFFECTS = "active_effects";
    public static final String TAG_ATTRIBUTES = "attributes";
    public static final String TAG_SLEEPING_POS = "sleeping_pos";
    public static final String TAG_EQUIPMENT = "equipment";
    public static final String TAG_BRAIN = "Brain";
    public static final String TAG_FALL_FLYING = "FallFlying";
    public static final String TAG_HURT_TIME = "HurtTime";
    public static final String TAG_DEATH_TIME = "DeathTime";
    public static final String TAG_HEALTH = "Health";
    private static final Identifier SPEED_MODIFIER_POWDER_SNOW_ID = Identifier.withDefaultNamespace((String)"powder_snow");
    private static final Identifier SPRINTING_MODIFIER_ID = Identifier.withDefaultNamespace((String)"sprinting");
    private static final AttributeModifier SPEED_MODIFIER_SPRINTING = new AttributeModifier(SPRINTING_MODIFIER_ID, (double)0.3f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    public static final int EQUIPMENT_SLOT_OFFSET = 98;
    public static final int ARMOR_SLOT_OFFSET = 100;
    public static final int BODY_ARMOR_OFFSET = 105;
    public static final int SADDLE_OFFSET = 106;
    public static final int PLAYER_HURT_EXPERIENCE_TIME = 100;
    private static final int DAMAGE_SOURCE_TIMEOUT = 40;
    public static final double MIN_MOVEMENT_DISTANCE = 0.003;
    public static final double DEFAULT_BASE_GRAVITY = 0.08;
    public static final int DEATH_DURATION = 20;
    protected static final float INPUT_FRICTION = 0.98f;
    private static final int TICKS_PER_ELYTRA_FREE_FALL_EVENT = 10;
    private static final int FREE_FALL_EVENTS_PER_ELYTRA_BREAK = 2;
    public static final float BASE_JUMP_POWER = 0.42f;
    protected static final float DEFAULT_KNOCKBACK = 0.4f;
    protected static final int INVULNERABLE_DURATION = 20;
    protected static final int HURT_DURATION_TICKS = 10;
    private static final double CLIMBING_VERTICAL_SPEED = 0.2;
    private static final float SWIM_AMOUNT_PER_TICK = 0.09f;
    private static final double MAX_LINE_OF_SIGHT_TEST_RANGE = 128.0;
    protected static final int LIVING_ENTITY_FLAG_IS_USING = 1;
    protected static final int LIVING_ENTITY_FLAG_OFF_HAND = 2;
    protected static final int LIVING_ENTITY_FLAG_SPIN_ATTACK = 4;
    protected static final EntityDataAccessor<Byte> DATA_LIVING_ENTITY_FLAGS = SynchedEntityData.defineId(LivingEntity.class, (EntityDataSerializer)EntityDataSerializers.BYTE);
    public static EntityDataAccessor<Float> DATA_HEALTH_ID = SynchedEntityData.defineId(LivingEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<List<ParticleOptions>> DATA_EFFECT_PARTICLES = SynchedEntityData.defineId(LivingEntity.class, (EntityDataSerializer)EntityDataSerializers.PARTICLES);
    private static final EntityDataAccessor<Boolean> DATA_EFFECT_AMBIENCE_ID = SynchedEntityData.defineId(LivingEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_ARROW_COUNT_ID = SynchedEntityData.defineId(LivingEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_STINGER_COUNT_ID = SynchedEntityData.defineId(LivingEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<BlockPos>> SLEEPING_POS_ID = SynchedEntityData.defineId(LivingEntity.class, (EntityDataSerializer)EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final int PARTICLE_FREQUENCY_WHEN_INVISIBLE = 15;
    protected static final EntityDimensions SLEEPING_DIMENSIONS = EntityDimensions.fixed((float)0.2f, (float)0.2f).withEyeHeight(0.2f);
    public static final float EXTRA_RENDER_CULLING_SIZE_WITH_BIG_HAT = 0.5f;
    public static final float DEFAULT_BABY_SCALE = 0.5f;
    protected static final float SWIMMING_VERTICAL_SPEED = 0.04f;
    private static final int CURRENT_IMPULSE_CONTEXT_RESET_GRACE_TIME_TICKS = 40;
    private static final int DEFAULT_CURRENT_IMPULSE_CONTEXT_RESET_GRACE_TIME = 0;
    public static final float BASE_HORIZONTAL_AIR_DRAG = 0.91f;
    public static final float BASE_VERTICAL_AIR_DRAG = 0.98f;
    public static final float WATER_DRAG = 0.8f;
    public static final float SPRINTING_WATER_DRAG = 0.9f;
    public static final float LAVA_DRAG = 0.5f;
    public static final float LAVA_SHALLOW_VERTICAL_DRAG = 0.8f;
    public static final float DOLPHINS_GRACE_WATER_DRAG = 0.96f;
    public static final float FLYING_AIR_DRAG = 0.91f;
    public static final float FLYING_VERTICAL_AIR_DRAG = 0.91f;
    public static final float FLYING_LAVA_DRAG = 0.5f;
    public static final float FLYING_WATER_DRAG = 0.8f;
    public static final float ELYTRA_HORIZONTAL_AIR_DRAG = 0.99f;
    public static final float ELYTRA_VERTICAL_AIR_DRAG = 0.98f;
    public static final float BASE_SWIM_SPEED = 0.02f;
    private int currentImpulseContextResetGraceTime = 0;
    public static final Predicate<LivingEntity> PLAYER_NOT_WEARING_DISGUISE_ITEM = livingEntity -> {
        if (!(livingEntity instanceof Player)) {
            return true;
        }
        Player player = (Player)((Object)((Object)livingEntity));
        ItemStack itemStack = player.getItemBySlot(EquipmentSlot.HEAD);
        return !itemStack.is(ItemTags.GAZE_DISGUISE_EQUIPMENT);
    };
    private final AttributeMap attributes;
    private final CombatTracker combatTracker = new CombatTracker(this);
    private final Map<Holder<MobEffect>, MobEffectInstance> activeEffects = Maps.newHashMap();
    private final Map<EquipmentSlot, ItemStack> lastEquipmentItems = Util.makeEnumMap(EquipmentSlot.class, equipmentSlot -> ItemStack.EMPTY);
    public boolean swinging;
    private boolean discardFriction = false;
    public InteractionHand swingingArm;
    public int swingTime;
    public int removeArrowTime;
    public int removeStingerTime;
    public int hurtTime;
    public int hurtDuration;
    public int deathTime;
    public float oAttackAnim;
    public float attackAnim;
    public int attackStrengthTicker;
    protected int itemSwapTicker;
    public final WalkAnimationState walkAnimation = new WalkAnimationState();
    public float yBodyRot;
    public float yBodyRotO;
    public float yHeadRot;
    public float yHeadRotO;
    public final ElytraAnimationState elytraAnimationState = new ElytraAnimationState(this);
    protected EntityReference<Player> lastHurtByPlayer;
    protected int lastHurtByPlayerMemoryTime;
    protected boolean dead;
    protected int noActionTime;
    protected float lastHurt;
    protected boolean jumping;
    public float xxa;
    public float yya;
    public float zza;
    protected final InterpolationHandler interpolation = new InterpolationHandler((Entity)this);
    protected double lerpYHeadRot;
    protected int lerpHeadSteps;
    private boolean effectsDirty = true;
    private EntityReference<LivingEntity> lastHurtByMob;
    private int lastHurtByMobTimestamp;
    private LivingEntity lastHurtMob;
    private int lastHurtMobTimestamp;
    private float speed;
    public int noJumpDelay;
    private float absorptionAmount;
    protected ItemStack useItem = ItemStack.EMPTY;
    protected int useItemRemaining;
    protected int fallFlyTicks;
    private long lastKineticHitFeedbackTime = Integer.MIN_VALUE;
    private BlockPos lastPos;
    private Optional<BlockPos> lastClimbablePos = Optional.empty();
    private DamageSource lastDamageSource;
    private long lastDamageStamp;
    protected int autoSpinAttackTicks;
    protected float autoSpinAttackDmg;
    protected ItemStack autoSpinAttackItemStack;
    protected Object2LongMap<Entity> recentKineticEnemies;
    private float swimAmount;
    private float swimAmountO;
    protected Brain<?> brain;
    private boolean skipDropExperience;
    private final EnumMap<EquipmentSlot, Reference2ObjectMap<Enchantment, Set<EnchantmentLocationBasedEffect>>> activeLocationDependentEnchantments = new EnumMap(EquipmentSlot.class);
    protected final EntityEquipment equipment;
    private Waypoint.Icon locatorBarIcon = new Waypoint.Icon();
    public Vec3 currentImpulseImpactPos;

    protected LivingEntity(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
        this.attributes = new AttributeMap(DefaultAttributes.getSupplier(entityType));
        this.setHealth(this.getMaxHealth());
        this.equipment = this.createEquipment();
        this.blocksBuilding = true;
        this.reapplyPosition();
        this.setYRot(this.random.nextFloat() * ((float)Math.PI * 2));
        this.yHeadRot = this.getYRot();
        this.brain = this.makeBrain(Brain.Packed.EMPTY);
    }

    @Override
    public void remove(Entity.RemovalReason removalReason) {
        Level level;
        if ((removalReason == Entity.RemovalReason.KILLED || removalReason == Entity.RemovalReason.DISCARDED) && (level = this.level()) instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            this.triggerOnDeathMobEffects(serverLevel, removalReason);
        }
        super.remove(removalReason);
        this.brain.clearMemories();
    }

    @Override
    public boolean isAlive() {
        return !this.isRemoved() && this.getHealth() > 0.0f;
    }

    @Override
    public SlotAccess getSlot(int n) {
        EquipmentSlot equipmentSlot = LivingEntity.getEquipmentSlot(n);
        if (equipmentSlot != null) {
            return LivingEntity.createEquipmentSlotAccess(this, equipmentSlot);
        }
        return super.getSlot(n);
    }

    private LivingEntity self() {
        return this;
    }

    public AttributeMap getAttributes() {
        return this.attributes;
    }

    public AttributeInstance getAttribute(Holder<Attribute> holder) {
        return this.getAttributes().getInstance(holder);
    }

    @Override
    public void push(Entity entity) {
        if (!this.isSleeping()) {
            super.push(entity);
        }
    }

    @Override
    public void kill(ServerLevel serverLevel) {
        this.hurtServer(serverLevel, this.damageSources().genericKill(), Float.MAX_VALUE);
    }

    public void handleExtraItemsCreatedOnUse(ItemStack itemStack) {
    }

    public boolean isBlocking() {
        return this.getItemBlockingWith() != null;
    }

    public void take(Entity entity, int n) {
        if (!entity.isRemoved() && !this.level().isClientSide() && (entity instanceof ItemEntity || entity instanceof AbstractArrow || entity instanceof ExperienceOrb)) {
            ((ServerLevel)this.level()).getChunkSource().sendToTrackingPlayers(entity, (Packet)new ClientboundTakeItemEntityPacket(entity.getId(), this.getId(), n));
        }
    }

    public double getAttributeValue(Holder<Attribute> holder) {
        return this.getAttributes().getValue(holder);
    }

    @Override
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

    public ItemEntity drop(ItemStack itemStack, boolean bl, boolean bl2) {
        if (itemStack.isEmpty()) {
            return null;
        }
        if (this.level().isClientSide()) {
            this.swing(InteractionHand.MAIN_HAND);
            return null;
        }
        ItemEntity itemEntity = this.createItemStackToDrop(itemStack, bl, bl2);
        if (itemEntity != null) {
            this.level().addFreshEntity((Entity)itemEntity);
        }
        return itemEntity;
    }

    @Override
    public final EntityDimensions getDimensions(Pose pose) {
        EntityDimensions entityDimensions;
        EntityDimensions entityDimensions2;
        return pose == Pose.SLEEPING ? SLEEPING_DIMENSIONS : ((entityDimensions2 = this.getDefaultDimensions(pose)) != null ? entityDimensions2 : (_P.e(xB.class) && (entityDimensions = this.getType().getDimensions()) != null ? entityDimensions.scale(this.getAgeScale()) : EntityDimensions.fixed((float)0.6f, (float)1.8f))).scale(this.getScale());
    }

    public void setItemInHand(InteractionHand interactionHand, ItemStack itemStack) {
        if (interactionHand == InteractionHand.MAIN_HAND) {
            this.setItemSlot(EquipmentSlot.MAINHAND, itemStack);
        } else if (interactionHand == InteractionHand.OFF_HAND) {
            this.setItemSlot(EquipmentSlot.OFFHAND, itemStack);
        } else {
            throw new IllegalArgumentException("Invalid hand " + String.valueOf(interactionHand));
        }
    }

    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return this.getType().getDimensions().scale(this.getAgeScale());
    }

    public void travel(Vec3 vec3) {
        if (this.shouldTravelInFluid(this.level().getFluidState(this.blockPosition()))) {
            this.travelInFluid(vec3);
        } else if (this.isFallFlying()) {
            this.travelFallFlying(vec3);
        } else {
            this.travelInAir(vec3);
        }
    }

    public final float getScale() {
        AttributeMap attributeMap = this.getAttributes();
        if (attributeMap == null) {
            return 1.0f;
        }
        return this.sanitizeScale((float)attributeMap.getValue(Attributes.SCALE));
    }

    @Override
    public void lookAt(EntityAnchorArgument.Anchor anchor, Vec3 vec3) {
        super.lookAt(anchor, vec3);
        this.yHeadRotO = this.yHeadRot;
        this.yBodyRotO = this.yBodyRot = this.yHeadRot;
    }

    @Override
    public float getVisualRotationYInDegrees() {
        return this.yBodyRot;
    }

    public boolean hasEffect(Holder<MobEffect> holder) {
        b b2 = new b(true);
        u_ u_2 = (u_)_P.H(u_.class);
        if (u_2 != null && u_2.L()) {
            if (holder == MobEffects.NAUSEA && u_2.A().P()) {
                b2.d((Object)false);
                b2.c(true);
            } else if (holder == MobEffects.BLINDNESS && u_2.z().P()) {
                b2.d((Object)false);
                b2.c(true);
            } else if (holder == MobEffects.DARKNESS && u_2.N().P()) {
                b2.d((Object)false);
                b2.c(true);
            }
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        return this.activeEffects.containsKey(holder);
    }

    public boolean addEffect(MobEffectInstance mobEffectInstance, Entity entity) {
        if (!this.canBeAffected(mobEffectInstance)) {
            return false;
        }
        Holder holder = mobEffectInstance.getEffect();
        this.handler$zff000$fabric-entity-events-v1$beforeAddEffect(mobEffectInstance, entity, null);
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

    public final boolean addEffect(MobEffectInstance mobEffectInstance) {
        return this.addEffect(mobEffectInstance, null);
    }

    public MobEffectInstance getEffect(Holder<MobEffect> holder) {
        return this.activeEffects.get(holder);
    }

    public void heal(float f) {
        float f2 = this.getHealth();
        if (f2 > 0.0f) {
            this.setHealth(f2 + f);
        }
    }

    public float getHealth() {
        return ((Float)this.entityData.get(DATA_HEALTH_ID)).floatValue();
    }

    @Override
    public boolean causeFallDamage(double d, float f, DamageSource damageSource) {
        boolean bl;
        double d2;
        if (this.isIgnoringFallDamageFromCurrentImpulse()) {
            d2 = Math.min(d, this.currentImpulseImpactPos.y - this.getY());
            boolean bl2 = bl = d2 <= 0.0;
            if (bl) {
                this.resetCurrentImpulseContext();
            } else {
                this.tryResetCurrentImpulseContext();
            }
        } else {
            d2 = d;
        }
        bl = super.causeFallDamage(d2, f, damageSource);
        int n = this.calculateFallDamage(d2, f);
        if (n > 0) {
            this.resetCurrentImpulseContext();
            this.playSound(this.getFallDamageSound(n), 1.0f, 1.0f);
            this.playBlockFallSound();
            this.hurt(damageSource, n);
            return true;
        }
        return bl;
    }

    protected boolean dropFromLootTable(ServerLevel serverLevel, ResourceKey<LootTable> resourceKey, Function<LootParams.Builder, LootParams> function, BiConsumer<ServerLevel, ItemStack> biConsumer) {
        LootParams lootParams;
        LootTable lootTable = serverLevel.getServer().reloadableRegistries().getLootTable(resourceKey);
        ObjectArrayList objectArrayList = lootTable.getRandomItems(lootParams = function.apply(new LootParams.Builder(serverLevel)));
        if (!objectArrayList.isEmpty()) {
            objectArrayList.forEach(itemStack -> biConsumer.accept(serverLevel, (ItemStack)itemStack));
            return true;
        }
        return false;
    }

    protected void dropFromLootTable(ServerLevel serverLevel, DamageSource damageSource, boolean bl) {
        Optional<ResourceKey<LootTable>> optional = this.getLootTable();
        if (optional.isEmpty()) {
            return;
        }
        this.dropFromLootTable(serverLevel, damageSource, bl, optional.get());
    }

    public void dropFromLootTable(ServerLevel serverLevel, DamageSource damageSource, boolean bl, ResourceKey<LootTable> resourceKey) {
        this.dropFromLootTable(serverLevel, damageSource, bl, resourceKey, itemStack -> this.spawnAtLocation(serverLevel, (ItemStack)itemStack));
    }

    public void dropFromLootTable(ServerLevel serverLevel, DamageSource damageSource, boolean bl, ResourceKey<LootTable> resourceKey, Consumer<ItemStack> consumer) {
        LootTable lootTable = serverLevel.getServer().reloadableRegistries().getLootTable(resourceKey);
        LootParams.Builder builder = new LootParams.Builder(serverLevel).withParameter(LootContextParams.THIS_ENTITY, (Object)this).withParameter(LootContextParams.ORIGIN, (Object)this.position()).withParameter(LootContextParams.DAMAGE_SOURCE, (Object)damageSource).withOptionalParameter(LootContextParams.ATTACKING_ENTITY, (Object)damageSource.getEntity()).withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, (Object)damageSource.getDirectEntity());
        Player player = this.getLastHurtByPlayer();
        if (bl && player != null) {
            builder = builder.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, (Object)player).withLuck(player.getLuck());
        }
        LootParams lootParams = builder.create(LootContextParamSets.ENTITY);
        lootTable.getRandomItems(lootParams, this.getLootTableSeed(), consumer);
    }

    public ItemStack getItemInHand(InteractionHand interactionHand) {
        if (interactionHand == InteractionHand.MAIN_HAND) {
            return this.getItemBySlot(EquipmentSlot.MAINHAND);
        }
        if (interactionHand == InteractionHand.OFF_HAND) {
            return this.getItemBySlot(EquipmentSlot.OFFHAND);
        }
        throw new IllegalArgumentException("Invalid hand " + String.valueOf(interactionHand));
    }

    protected void dropExperience(ServerLevel serverLevel, Entity entity) {
        if (!this.wasExperienceConsumed() && (this.isAlwaysExperienceDropper() || this.lastHurtByPlayerMemoryTime > 0 && this.shouldDropExperience() && ((Boolean)serverLevel.getGameRules().get(GameRules.MOB_DROPS)).booleanValue())) {
            ExperienceOrb.award((ServerLevel)serverLevel, (Vec3)this.position(), (int)this.getExperienceReward(serverLevel, entity));
        }
    }

    @Override
    public float getViewYRot(float f) {
        if (f == 1.0f) {
            return this.yHeadRot;
        }
        return Mth.rotLerp((float)f, (float)this.yHeadRotO, (float)this.yHeadRot);
    }

    private boolean wrapMethod$zff000$fabric-entity-events-v1$allowAddEffect(MobEffectInstance mobEffectInstance, Operation operation) {
        if (this.isClient()) {
            return (Boolean)operation.call(new Object[]{mobEffectInstance});
        }
        if (!((ServerMobEffectEvents.AllowAdd)ServerMobEffectEvents.ALLOW_ADD.invoker()).allowAdd(mobEffectInstance, this.self(), net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext())) {
            return false;
        }
        return (Boolean)operation.call(new Object[]{mobEffectInstance});
    }

    private TagKey modify$zcc000$fabric-content-registries-v0$swapFluidTag(TagKey tagKey, LocalRef localRef) {
        TagKey tagKey2 = (TagKey)localRef.get();
        return tagKey2 != null ? tagKey2 : tagKey;
    }

    
    void handler$zfg000$fabric-entity-events-v1$injectElytraCheck(CallbackInfoReturnable callbackInfoReturnable) {
        LivingEntity livingEntity = this;
        if (!((EntityElytraEvents.Allow)EntityElytraEvents.ALLOW.invoker()).allowElytraFlight(livingEntity)) {
            callbackInfoReturnable.setReturnValue((Object)false);
            return;
        }
        if (((EntityElytraEvents.Custom)EntityElytraEvents.CUSTOM.invoker()).useCustomElytra(livingEntity, false)) {
            callbackInfoReturnable.setReturnValue((Object)true);
        }
    }

    
    private boolean redirect$zeo000$fabric-entity-events-v1$setOccupiedState(Level level, BlockPos blockPos, BlockState blockState, int n) {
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

    
    private void handler$zeo000$fabric-entity-events-v1$notifyDeath(DamageSource damageSource, CallbackInfo callbackInfo) {
        ((ServerLivingEntityEvents.AfterDeath)ServerLivingEntityEvents.AFTER_DEATH.invoker()).afterDeath(this, damageSource);
    }

    
    private void handler$zeo000$fabric-entity-events-v1$onWakeUp(CallbackInfo callbackInfo) {
        BlockPos blockPos = this.getSleepingPos().orElse(null);
        if (blockPos != null) {
            ((EntitySleepEvents.StopSleeping)EntitySleepEvents.STOP_SLEEPING.invoker()).onStopSleeping(this, blockPos);
        }
    }

    public static Vec3 resetForwardDirectionOfRelativePortalPosition(Vec3 vec3) {
        return new Vec3(vec3.x, vec3.y, 0.0);
    }

    
    void handler$zfg000$fabric-entity-events-v1$injectElytraTick(CallbackInfo callbackInfo) {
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

    
    private void handler$zff000$fabric-entity-events-v1$afterAddEffect(MobEffectInstance mobEffectInstance, Entity entity, CallbackInfo callbackInfo) {
        if (this.isClient()) {
            return;
        }
        ((ServerMobEffectEvents.AfterAdd)ServerMobEffectEvents.AFTER_ADD.invoker()).afterAdd(mobEffectInstance, this.self(), net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
    }

    
    private void handler$zff000$fabric-entity-events-v1$beforeAddEffect(MobEffectInstance mobEffectInstance, Entity entity, CallbackInfoReturnable callbackInfoReturnable) {
        if (this.isClient()) {
            return;
        }
        ((ServerMobEffectEvents.BeforeAdd)ServerMobEffectEvents.BEFORE_ADD.invoker()).beforeAdd(mobEffectInstance, this.self(), net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
    }

    
    private void handler$zeo000$fabric-entity-events-v1$onIsSleepingInBed(BlockPos blockPos, CallbackInfoReturnable callbackInfoReturnable) {
        BlockState blockState = this.level().getBlockState(blockPos);
        EventResult eventResult = ((EntitySleepEvents.AllowBed)EntitySleepEvents.ALLOW_BED.invoker()).allowBed(this, blockPos, blockState, callbackInfoReturnable.getReturnValueZ());
        if (eventResult != EventResult.PASS) {
            callbackInfoReturnable.setReturnValue((Object)eventResult.allowAction());
        }
    }

    
    private void handler$zeo000$fabric-entity-events-v1$onSleep(BlockPos blockPos, CallbackInfo callbackInfo) {
        ((EntitySleepEvents.StartSleeping)EntitySleepEvents.START_SLEEPING.invoker()).onStartSleeping(this, blockPos);
    }

    
    private void handler$zeo000$fabric-entity-events-v1$beforeDamage(ServerLevel serverLevel, DamageSource damageSource, float f, CallbackInfoReturnable callbackInfoReturnable) {
        if (!((ServerLivingEntityEvents.AllowDamage)ServerLivingEntityEvents.ALLOW_DAMAGE.invoker()).allowDamage(this, damageSource, f)) {
            callbackInfoReturnable.setReturnValue((Object)false);
        }
    }

    
    boolean redirect$zeo000$fabric-entity-events-v1$beforeEntityKilled(LivingEntity livingEntity, ServerLevel serverLevel, DamageSource damageSource, float f) {
        return this.isDeadOrDying() && ((ServerLivingEntityEvents.AllowDeath)ServerLivingEntityEvents.ALLOW_DEATH.invoker()).allowDeath(livingEntity, damageSource, f);
    }

    
    private void handler$zeo000$fabric-entity-events-v1$afterDamage(ServerLevel serverLevel, DamageSource damageSource, float f, CallbackInfoReturnable callbackInfoReturnable, float f2, boolean bl) {
        if (!this.isDeadOrDying()) {
            ((ServerLivingEntityEvents.AfterDamage)ServerLivingEntityEvents.AFTER_DAMAGE.invoker()).afterDamage(this, damageSource, f2, f, bl);
        }
    }

    
    private void handler$zff000$fabric-entity-events-v1$afterRemoveEffect(Collection collection, CallbackInfo callbackInfo) {
        if (this.isClient()) {
            return;
        }
        for (MobEffectInstance mobEffectInstance : collection) {
            ((ServerMobEffectEvents.AfterRemove)ServerMobEffectEvents.AFTER_REMOVE.invoker()).afterRemove(mobEffectInstance, this.self(), net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
        }
    }

    
    private void handler$zff000$fabric-entity-events-v1$beforeRemoveEffect(Holder holder, CallbackInfoReturnable callbackInfoReturnable) {
        if (this.isClient()) {
            return;
        }
        MobEffectInstance mobEffectInstance = this.self().getEffect((Holder<MobEffect>)holder);
        if (mobEffectInstance == null) {
            return;
        }
        ((ServerMobEffectEvents.BeforeRemove)ServerMobEffectEvents.BEFORE_REMOVE.invoker()).beforeRemove(mobEffectInstance, this, net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
    }

    public void callJumpOutOfFluid(double d) {
        this.jumpOutOfFluid(d);
    }

    public float callGetWaterSlowDown() {
        return this.getWaterSlowDown();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_LIVING_ENTITY_FLAGS, (Object)0);
        builder.define(DATA_EFFECT_PARTICLES, List.of());
        builder.define(DATA_EFFECT_AMBIENCE_ID, (Object)false);
        builder.define(DATA_ARROW_COUNT_ID, (Object)0);
        builder.define(DATA_STINGER_COUNT_ID, (Object)0);
        builder.define(DATA_HEALTH_ID, (Object)Float.valueOf(1.0f));
        builder.define(SLEEPING_POS_ID, Optional.empty());
    }

    @Override
    public void updateDataBeforeSync() {
        super.updateDataBeforeSync();
        this.updateDirtyEffects();
    }

    @Override
    protected void onBelowWorld() {
        this.hurt(this.damageSources().fellOutOfWorld(), 4.0f);
    }

    @Override
    public void igniteForTicks(int n) {
        super.igniteForTicks(Mth.ceil((double)((double)n * this.getAttributeValue((Holder<Attribute>)Attributes.BURNING_TIME))));
    }

    @Override
    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
        Level level;
        if (!this.modifyExpressionValue$zcc000$fabric-content-registries-v0$fixDoubleUpdateForCustomFluids(this.isInWater())) {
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
                    serverLevel.sendParticles((ParticleOptions)this.modifyExpressionValue$zlo000$fabric-particles-v1$modifyBlockStateParticleOption(new BlockParticleOption(ParticleTypes.BLOCK, blockState), d, bl, blockState, blockPos), d4, d5, d6, n, 0.0, 0.0, 0.0, (double)0.15f);
                }
            }
        }
        super.checkFallDamage(d, bl, blockState, blockPos);
        if (bl) {
            this.lastClimbablePos = Optional.empty();
        }
    }

    @Override
    protected float getBlockSpeedFactor() {
        return Mth.lerp((float)((float)this.getAttributeValue((Holder<Attribute>)Attributes.MOVEMENT_EFFICIENCY)), (float)super.getBlockSpeedFactor(), (float)1.0f);
    }

    @Override
    protected double getEffectiveGravity() {
        boolean bl;
        boolean bl2 = bl = this.getDeltaMovement().y <= 0.0;
        if (bl && this.hasEffect((Holder<MobEffect>)MobEffects.SLOW_FALLING)) {
            return Math.min(this.getGravity(), 0.01);
        }
        return this.getGravity();
    }

    @Override
    protected double getEntityBounciness() {
        return this.getAttributeValue((Holder<Attribute>)Attributes.BOUNCINESS);
    }

    @Override
    protected double getDefaultGravity() {
        return this.getAttributeValue((Holder<Attribute>)Attributes.GRAVITY);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput valueOutput) {
        valueOutput.putFloat(TAG_HEALTH, this.getHealth());
        valueOutput.putShort(TAG_HURT_TIME, (short)this.hurtTime);
        valueOutput.putShort(TAG_DEATH_TIME, (short)this.deathTime);
        valueOutput.putFloat("AbsorptionAmount", this.getAbsorptionAmount());
        valueOutput.putInt("current_impulse_context_reset_grace_time", this.currentImpulseContextResetGraceTime);
        valueOutput.storeNullable("current_explosion_impact_pos", Vec3.CODEC, (Object)this.currentImpulseImpactPos);
        valueOutput.store(TAG_ATTRIBUTES, AttributeInstance.Packed.LIST_CODEC, (Object)this.getAttributes().pack());
        if (!this.activeEffects.isEmpty()) {
            valueOutput.store(TAG_ACTIVE_EFFECTS, MobEffectInstance.CODEC.listOf(), List.copyOf(this.activeEffects.values()));
        }
        valueOutput.putBoolean(TAG_FALL_FLYING, this.isFallFlying());
        this.getSleepingPos().ifPresent(blockPos -> valueOutput.store(TAG_SLEEPING_POS, BlockPos.CODEC, blockPos));
        valueOutput.store(TAG_BRAIN, Brain.Packed.CODEC, (Object)this.brain.pack());
        if (this.lastHurtByPlayer != null) {
            this.lastHurtByPlayer.store(valueOutput, "last_hurt_by_player");
            valueOutput.putInt("last_hurt_by_player_memory_time", this.lastHurtByPlayerMemoryTime);
        }
        if (this.lastHurtByMob != null) {
            this.lastHurtByMob.store(valueOutput, "last_hurt_by_mob");
            valueOutput.putInt("ticks_since_last_hurt_by_mob", this.tickCount - this.lastHurtByMobTimestamp);
        }
        if (!this.equipment.isEmpty()) {
            valueOutput.store(TAG_EQUIPMENT, EntityEquipment.CODEC, (Object)this.equipment);
        }
        if (this.locatorBarIcon.hasData()) {
            valueOutput.store("locator_bar_icon", Waypoint.Icon.CODEC, (Object)this.locatorBarIcon);
        }
    }

    @Override
    public void setYBodyRot(float f) {
        this.yBodyRot = f;
    }

    @Override
    public void setYHeadRot(float f) {
        this.yHeadRot = f;
    }

    public boolean hasInfiniteMaterials() {
        return false;
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity entity) {
        return this.position().add(this.getPassengerAttachmentPoint(entity, this.getDimensions(this.getPose()), this.getScale() * this.getAgeScale()));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput valueInput) {
        this.internalSetAbsorptionAmount(valueInput.getFloatOr("AbsorptionAmount", 0.0f));
        if (this.level() != null && !this.level().isClientSide()) {
            valueInput.read(TAG_ATTRIBUTES, AttributeInstance.Packed.LIST_CODEC).ifPresent(arg_0 -> ((AttributeMap)this.getAttributes()).apply(arg_0));
        }
        List list = valueInput.read(TAG_ACTIVE_EFFECTS, MobEffectInstance.CODEC.listOf()).orElse(List.of());
        this.activeEffects.clear();
        for (MobEffectInstance mobEffectInstance : list) {
            this.activeEffects.put((Holder<MobEffect>)mobEffectInstance.getEffect(), mobEffectInstance);
            this.effectsDirty = true;
        }
        this.setHealth(valueInput.getFloatOr(TAG_HEALTH, this.getMaxHealth()));
        this.hurtTime = valueInput.getShortOr(TAG_HURT_TIME, (short)0);
        this.deathTime = valueInput.getShortOr(TAG_DEATH_TIME, (short)0);
        valueInput.getString("Team").ifPresent(string -> {
            boolean bl;
            Scoreboard scoreboard = this.level().getScoreboard();
            PlayerTeam playerTeam = scoreboard.getPlayerTeam(string);
            boolean bl2 = bl = playerTeam != null && scoreboard.addPlayerToTeam(this.getStringUUID(), playerTeam);
            if (!bl) {
                LOGGER.warn("Unable to add mob to team \"{}\" (that team probably doesn't exist)", string);
            }
        });
        this.setSharedFlag(7, valueInput.getBooleanOr(TAG_FALL_FLYING, false));
        valueInput.read(TAG_SLEEPING_POS, BlockPos.CODEC).ifPresentOrElse(blockPos -> {
            this.setSleepingPos((BlockPos)blockPos);
            this.entityData.set(DATA_POSE, (Object)Pose.SLEEPING);
            if (!this.firstTick) {
                this.setPosToBed((BlockPos)blockPos);
            }
        }, this::clearSleepingPos);
        valueInput.read(TAG_BRAIN, Brain.Packed.CODEC).ifPresent(packed -> {
            this.brain = this.makeBrain((Brain.Packed)packed);
        });
        this.lastHurtByPlayer = EntityReference.read((ValueInput)valueInput, (String)"last_hurt_by_player");
        this.lastHurtByPlayerMemoryTime = valueInput.getIntOr("last_hurt_by_player_memory_time", 0);
        this.lastHurtByMob = EntityReference.read((ValueInput)valueInput, (String)"last_hurt_by_mob");
        this.lastHurtByMobTimestamp = this.tickCount - valueInput.getIntOr("ticks_since_last_hurt_by_mob", 0);
        this.equipment.setAll(valueInput.read(TAG_EQUIPMENT, EntityEquipment.CODEC).orElseGet(EntityEquipment::new));
        this.locatorBarIcon = valueInput.read("locator_bar_icon", Waypoint.Icon.CODEC).orElseGet(Waypoint.Icon::new);
        this.currentImpulseContextResetGraceTime = valueInput.getIntOr("current_impulse_context_reset_grace_time", 0);
        this.currentImpulseImpactPos = valueInput.read("current_explosion_impact_pos", Vec3.CODEC).orElse(null);
    }

    @Override
    public void handleDamageEvent(DamageSource damageSource) {
        this.walkAnimation.setSpeed(1.5f);
        this.invulnerableTime = 20;
        this.hurtTime = this.hurtDuration = 10;
        SoundEvent soundEvent = this.getHurtSound(damageSource);
        if (soundEvent != null) {
            this.playSound(soundEvent, this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2f + 1.0f);
        }
        this.lastDamageSource = damageSource;
        this.lastDamageStamp = this.level().getGameTime();
    }

    @Override
    public void handleEntityEvent(byte by) {
        switch (by) {
            case 3: {
                SoundEvent soundEvent = this.getDeathSound();
                if (soundEvent != null) {
                    this.playSound(soundEvent, this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2f + 1.0f);
                }
                if (this instanceof Player) break;
                this.setHealth(0.0f);
                this.die(this.damageSources().generic());
                break;
            }
            case 46: {
                int n = 128;
                for (int i = 0; i < 128; ++i) {
                    double d = (double)i / 127.0;
                    float f = (this.random.nextFloat() - 0.5f) * 0.2f;
                    float f2 = (this.random.nextFloat() - 0.5f) * 0.2f;
                    float f3 = (this.random.nextFloat() - 0.5f) * 0.2f;
                    double d2 = Mth.lerp((double)d, (double)this.xo, (double)this.getX()) + (this.random.nextDouble() - 0.5) * (double)this.getBbWidth() * 2.0;
                    double d3 = Mth.lerp((double)d, (double)this.yo, (double)this.getY()) + this.random.nextDouble() * (double)this.getBbHeight();
                    double d4 = Mth.lerp((double)d, (double)this.zo, (double)this.getZ()) + (this.random.nextDouble() - 0.5) * (double)this.getBbWidth() * 2.0;
                    this.level().addParticle((ParticleOptions)ParticleTypes.PORTAL, d2, d3, d4, (double)f, (double)f2, (double)f3);
                }
                break;
            }
            case 47: {
                this.breakItem(this.getItemBySlot(EquipmentSlot.MAINHAND));
                break;
            }
            case 48: {
                this.breakItem(this.getItemBySlot(EquipmentSlot.OFFHAND));
                break;
            }
            case 49: {
                this.breakItem(this.getItemBySlot(EquipmentSlot.HEAD));
                break;
            }
            case 50: {
                this.breakItem(this.getItemBySlot(EquipmentSlot.CHEST));
                break;
            }
            case 51: {
                this.breakItem(this.getItemBySlot(EquipmentSlot.LEGS));
                break;
            }
            case 52: {
                this.breakItem(this.getItemBySlot(EquipmentSlot.FEET));
                break;
            }
            case 65: {
                this.breakItem(this.getItemBySlot(EquipmentSlot.BODY));
                break;
            }
            case 68: {
                this.breakItem(this.getItemBySlot(EquipmentSlot.SADDLE));
                break;
            }
            case 54: {
                HoneyBlock.showJumpParticles((Entity)this);
                break;
            }
            case 55: {
                this.swapHandItems();
                break;
            }
            case 60: {
                this.makePoofParticles();
                break;
            }
            case 67: {
                this.makeDrownParticles();
                break;
            }
            case 2: {
                this.onKineticHit();
                break;
            }
            default: {
                super.handleEntityEvent(by);
            }
        }
    }

    @Override
    public void animateHurt(float f) {
        this.hurtTime = this.hurtDuration = 10;
    }

    @Override
    public boolean isVisuallySwimming() {
        return super.isVisuallySwimming() || !this.isFallFlying() && this.hasPose(Pose.FALL_FLYING);
    }

    public ItemStack getOffhandItem() {
        return this.getItemBySlot(EquipmentSlot.OFFHAND);
    }

    public ItemStack getMainHandItem() {
        return this.getItemBySlot(EquipmentSlot.MAINHAND);
    }

    @Override
    public float getYHeadRot() {
        return this.yHeadRot;
    }

    @Override
    public boolean isCurrentlyGlowing() {
        return !this.level().isClientSide() && this.hasEffect((Holder<MobEffect>)MobEffects.GLOWING) || super.isCurrentlyGlowing();
    }

    @Override
    public void setSprinting(boolean bl) {
        super.setSprinting(bl);
        AttributeInstance attributeInstance = this.getAttribute((Holder<Attribute>)Attributes.MOVEMENT_SPEED);
        attributeInstance.removeModifier(SPEED_MODIFIER_SPRINTING.id());
        if (bl) {
            attributeInstance.addTransientModifier(SPEED_MODIFIER_SPRINTING);
        }
    }

    @Override
    public boolean canUsePortal(boolean bl) {
        return super.canUsePortal(bl) && !this.isSleeping();
    }

    @Override
    public InterpolationHandler getInterpolation() {
        return this.interpolation;
    }

    @Override
    public Vec3 getRelativePortalPosition(Direction.Axis axis, BlockUtil.FoundRectangle foundRectangle) {
        return LivingEntity.resetForwardDirectionOfRelativePortalPosition(super.getRelativePortalPosition(axis, foundRectangle));
    }

    @Override
    public int getMaxFallDistance() {
        return this.getComfortableFallDistance(0.0f);
    }

    @Override
    public boolean shouldShowName() {
        return this.isCustomNameVisible();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> entityDataAccessor) {
        super.onSyncedDataUpdated(entityDataAccessor);
        if (SLEEPING_POS_ID.equals(entityDataAccessor)) {
            if (this.level().isClientSide()) {
                this.getSleepingPos().ifPresent(this::setPosToBed);
            }
        } else if (DATA_LIVING_ENTITY_FLAGS.equals(entityDataAccessor) && this.level().isClientSide()) {
            if (this.isUsingItem() && this.useItem.isEmpty()) {
                this.useItem = this.getItemInHand(this.getUsedItemHand());
                if (!this.useItem.isEmpty()) {
                    this.useItemRemaining = this.useItem.getUseDuration(this);
                }
            } else if (!this.isUsingItem() && !this.useItem.isEmpty()) {
                this.useItem = ItemStack.EMPTY;
                this.useItemRemaining = 0;
            }
        }
    }

    @Override
    public float getPreciseBodyRotation(float f) {
        return Mth.lerp((float)f, (float)this.yBodyRotO, (float)this.yBodyRot);
    }

    @Override
    public ItemStack getWeaponItem() {
        return this.getMainHandItem();
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket clientboundAddEntityPacket) {
        double d = clientboundAddEntityPacket.getX();
        double d2 = clientboundAddEntityPacket.getY();
        double d3 = clientboundAddEntityPacket.getZ();
        float f = clientboundAddEntityPacket.getYRot();
        float f2 = clientboundAddEntityPacket.getXRot();
        this.syncPacketPositionCodec(d, d2, d3);
        this.yBodyRot = clientboundAddEntityPacket.getYHeadRot();
        this.yHeadRot = clientboundAddEntityPacket.getYHeadRot();
        this.yBodyRotO = this.yBodyRot;
        this.yHeadRotO = this.yHeadRot;
        this.setId(clientboundAddEntityPacket.getId());
        this.setUUID(clientboundAddEntityPacket.getUUID());
        this.absSnapTo(d, d2, d3, f, f2);
        this.setDeltaMovement(clientboundAddEntityPacket.getMovement());
    }

    public boolean isTransmittingWaypoint() {
        return this.getAttributeValue((Holder<Attribute>)Attributes.WAYPOINT_TRANSMIT_RANGE) > 0.0;
    }

    public LivingEntity asLivingEntity() {
        return this;
    }

    public Direction getBedOrientation() {
        Direction direction;
        BlockPos blockPos = this.getSleepingPos().orElse(null);
        if (blockPos != null) {
            BlockPos blockPos2 = blockPos;
            Level level = this.level();
            direction = this.wrapOperation$zeo000$fabric-entity-events-v1$onGetSleepingDirection((BlockGetter)level, blockPos2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos]");
                return BedBlock.getBedOrientation((BlockGetter)((BlockGetter)objectArray[0]), (BlockPos)((BlockPos)objectArray[1]));
            });
        } else {
            direction = null;
        }
        return direction;
    }

    public void stopSleeping() {
        this.handler$zeo000$fabric-entity-events-v1$onWakeUp(null);
        this.getSleepingPos().filter(arg_0 -> ((Level)this.level()).hasChunkAt(arg_0)).ifPresent(blockPos -> {
            BlockState blockState = this.level().getBlockState(blockPos);
            if ((blockState = this.localvar$zeo000$fabric-entity-events-v1$modifyBedForOccupiedState(blockState, (BlockPos)blockPos)).getBlock() instanceof BedBlock) {
                Direction direction = (Direction)((Object)((Object)blockState.getValue((Property)BedBlock.FACING)));
                int n = 3;
                BlockState blockState2 = (BlockState)blockState.setValue((Property)BedBlock.OCCUPIED, (Comparable)Boolean.valueOf(false));
                BlockPos blockPos2 = blockPos;
                EntityType<?> entityType = this.level();
                this.redirect$zeo000$fabric-entity-events-v1$setOccupiedState((Level)entityType, blockPos2, blockState2, n);
                float f = this.getYRot();
                Direction direction2 = direction;
                blockState2 = blockPos;
                blockPos2 = this.level();
                entityType = this.getType();
                Vec3 vec3 = this.redirect$zeo000$fabric-entity-events-v1$modifyWakeUpPosition(entityType, (CollisionGetter)blockPos2, (BlockPos)blockState2, direction2, f).orElseGet(() -> {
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

    public boolean canStandOnFluid(FluidState fluidState) {
        return false;
    }

    public VoxelShape getLiquidCollisionShape() {
        return Shapes.empty();
    }

    public void setHealth(float f) {
        this.entityData.set(DATA_HEALTH_ID, (Object)Float.valueOf(Mth.clamp((float)f, (float)0.0f, (float)this.getMaxHealth())));
    }

    public ItemStack getUseItem() {
        return this.useItem;
    }

    public void hurtHelmet(DamageSource damageSource, float f) {
    }

    public void hurtArmor(DamageSource damageSource, float f) {
    }

    public Brain<? extends LivingEntity> getBrain() {
        return this.brain;
    }

    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime >= 20 && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent((Entity)this, (byte)60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    public float getLuck() {
        return 0.0f;
    }

    public boolean canAttack(LivingEntity livingEntity) {
        if (livingEntity instanceof Player && this.level().getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        return livingEntity.canBeSeenAsEnemy();
    }

    public void swing(InteractionHand interactionHand, boolean bl) {
        if (!this.swinging || this.swingTime >= this.getCurrentSwingDuration() / 2 || this.swingTime < 0) {
            this.swingTime = -1;
            this.swinging = true;
            this.swingingArm = interactionHand;
            if (this.level() instanceof ServerLevel) {
                ClientboundAnimatePacket clientboundAnimatePacket = new ClientboundAnimatePacket((Entity)this, interactionHand == InteractionHand.MAIN_HAND ? 0 : 3);
                ServerChunkCache serverChunkCache = ((ServerLevel)this.level()).getChunkSource();
                if (bl) {
                    serverChunkCache.sendToTrackingPlayersAndSelf((Entity)this, (Packet)clientboundAnimatePacket);
                } else {
                    serverChunkCache.sendToTrackingPlayers((Entity)this, (Packet)clientboundAnimatePacket);
                }
            }
        }
    }

    public void swing(InteractionHand interactionHand) {
        this.swing(interactionHand, false);
    }

    protected AABB getHitbox() {
        AABB aABB = this.getBoundingBox();
        Entity entity = this.getVehicle();
        if (entity != null) {
            Vec3 vec3 = entity.getPassengerRidingPosition(this);
            return aABB.setMinY(Math.max(vec3.y, aABB.minY));
        }
        return aABB;
    }

    public float getHurtDir() {
        return 0.0f;
    }

    protected Brain<? extends LivingEntity> makeBrain(Brain.Packed packed) {
        return new Brain();
    }

    public void makeSound(SoundEvent soundEvent) {
        if (soundEvent != null) {
            this.playSound(soundEvent, this.getSoundVolume(), this.getVoicePitch());
        }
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
            if (entity == null || this.wrapOperation$zeo000$fabric-entity-events-v1$onEntityKilledOther(entity2 = entity, serverLevel = serverLevel2, livingEntity2 = this, damageSource2 = damageSource, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)4, (String)"[net.minecraft.world.entity.Entity, net.minecraft.server.level.ServerLevel, net.minecraft.world.entity.LivingEntity, net.minecraft.world.damagesource.DamageSource]");
                Object[] objectArray2 = objectArray;
                return ((Entity)objectArray[0]).killedEntity((ServerLevel)objectArray2[1], (LivingEntity)objectArray2[2], (DamageSource)objectArray2[3]);
            })) {
                this.gameEvent((Holder<GameEvent>)GameEvent.ENTITY_DIE);
                this.dropAllDeathLoot(serverLevel2, damageSource);
                this.createWitherRose(livingEntity);
            }
            Level level2 = this.level();
            this.handler$zeo000$fabric-entity-events-v1$notifyDeath(damageSource, null);
            level2.broadcastEntityEvent((Entity)this, (byte)3);
        }
        this.setPose(Pose.DYING);
        b b2 = new b(false);
        JV jV = new JV((SI)su.P((LivingEntity)this), Av.n((DamageSource)damageSource));
        jV.R();
        if (b2.a()) {
            return;
        }
    }

    private void breakItem(ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            Holder holder = (Holder)itemStack.get(DataComponents.BREAK_SOUND);
            if (holder != null && !this.isSilent()) {
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), (SoundEvent)holder.value(), this.getSoundSource(), 0.8f, 0.8f + this.random.nextFloat() * 0.4f, false);
            }
            this.spawnItemParticles(itemStack, 5);
        }
    }

    public void setSpeed(float f) {
        this.speed = f;
    }

    public boolean attackable() {
        return true;
    }

    protected boolean isImmobile() {
        return this.isDeadOrDying();
    }

    protected void applyInput() {
        this.xxa *= 0.98f;
        this.zza *= 0.98f;
    }

    public void setJumping(boolean bl) {
        this.jumping = bl;
    }

    public boolean isHolding(Item item) {
        return this.isHolding((ItemStack itemStack) -> itemStack.is(item));
    }

    public boolean isHolding(Predicate<ItemStack> predicate) {
        return predicate.test(this.getMainHandItem()) || predicate.test(this.getOffhandItem());
    }

    public boolean isJumping() {
        return this.jumping;
    }

    public float getSpeed() {
        return this.speed;
    }

    public void onAttack() {
    }

    public boolean canUseSlot(EquipmentSlot equipmentSlot) {
        return true;
    }

    protected void tickRidden(Player player, Vec3 vec3) {
    }

    public boolean stabAttack(EquipmentSlot equipmentSlot, Entity entity, float f, boolean bl, boolean bl2, boolean bl3) {
        Object object = this.level();
        if (!(object instanceof ServerLevel)) {
            return false;
        }
        ServerLevel serverLevel = (ServerLevel)object;
        object = this.getItemBySlot(equipmentSlot);
        DamageSource damageSource = ((ItemStack)object).getDamageSource(this);
        float f2 = EnchantmentHelper.modifyDamage((ServerLevel)serverLevel, (ItemStack)object, (Entity)entity, (DamageSource)damageSource, (float)f);
        Vec3 vec3 = entity.getDeltaMovement();
        boolean bl4 = bl2;
        boolean bl5 = bl && entity.hurtServer(serverLevel, damageSource, f2);
        bl4 |= bl5;
        if (bl2) {
            this.causeExtraKnockback(entity, 0.4f, vec3, damageSource, f2, false);
            this.causeExtraKnockback(entity, this.getKnockback(entity, damageSource), vec3, damageSource, f2, true);
        }
        if (bl3 && entity.isPassenger()) {
            bl4 = true;
            entity.stopRiding();
        }
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)entity;
            ((ItemStack)object).hurtEnemy(livingEntity, this);
        }
        if (bl5) {
            EnchantmentHelper.doPostAttackEffects((ServerLevel)serverLevel, (Entity)entity, (DamageSource)damageSource);
        }
        if (!bl4) {
            return false;
        }
        this.setLastHurtMob(entity);
        this.playAttackSound();
        return true;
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
            local9_7 = this.isInLava() ? this.getFluidHeight((TagKey<Fluid>)FluidTags.LAVA) : this.modifyExpressionValue$zcc000$fabric-content-registries-v0$tryOtherFluidsForFluidJumping(this.getFluidHeight((TagKey<Fluid>)FluidTags.WATER), (LocalRef)local15_1);
            local11_9 = this.isInWater() != false && local9_7 > 0.0;
            local12_13 = this.getFluidJumpThreshold();
            if (local11_9 && (!this.onGround() || local9_7 > local12_13)) {
                this.jumpInLiquid((TagKey<Fluid>)FluidTags.WATER);
            } else if (!(!this.modifyExpressionValue$zcc000$fabric-content-registries-v0$jumpInCustomFluid(this.isInLava(), (LocalRef)local15_1) || this.onGround() && this.isInShallowFluid((TagKey<Fluid>)this.modify$zcc000$fabric-content-registries-v0$swapFluidForShallowCheck(local14_15 = FluidTags.LAVA, (LocalRef)local15_1)))) {
                local14_15 = FluidTags.LAVA;
                this.jumpInLiquid((TagKey<Fluid>)this.modify$zcc000$fabric-content-registries-v0$swapFluidTag(local14_15, (LocalRef)local15_1));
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
        this.handler$zfg000$fabric-entity-events-v1$injectElytraCheck(callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return callbackInfoReturnable.getReturnValueZ();
        }
        for (EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
            if (!LivingEntity.canGlideUsing(this.getItemBySlot(equipmentSlot), equipmentSlot)) continue;
            return true;
        }
        return false;
    }

    protected void doPush(Entity entity) {
        entity.push(this);
    }

    private boolean isClient() {
        return this.level().isClientSide();
    }

    
    private double modifyExpressionValue$zcc000$fabric-content-registries-v0$tryOtherFluidsForFluidJumping(double d, LocalRef localRef) {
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

    
    private boolean modifyExpressionValue$zcc000$fabric-content-registries-v0$jumpInCustomFluid(boolean bl, LocalRef localRef) {
        return bl || localRef.get() != null;
    }

    public boolean isInvertedHealAndHarm() {
        return this.is(EntityTypeTags.INVERTED_HEALING_AND_HARM);
    }

    public final float getMaxHealth() {
        return (float)this.getAttributeValue((Holder<Attribute>)Attributes.MAX_HEALTH);
    }

    public float getAbsorptionAmount() {
        return this.absorptionAmount;
    }

    public final void setAbsorptionAmount(float f) {
        this.internalSetAbsorptionAmount(Mth.clamp((float)f, (float)0.0f, (float)this.getMaxAbsorption()));
    }

    public boolean isInvulnerableTo(ServerLevel serverLevel, DamageSource damageSource) {
        return this.isInvulnerableToBase(damageSource) || EnchantmentHelper.isImmuneToDamage((ServerLevel)serverLevel, (LivingEntity)this, (DamageSource)damageSource);
    }

    protected void onEffectAdded(MobEffectInstance mobEffectInstance, Entity entity) {
        if (!this.level().isClientSide()) {
            this.effectsDirty = true;
            ((MobEffect)mobEffectInstance.getEffect().value()).addAttributeModifiers(this.getAttributes(), mobEffectInstance.getAmplifier());
            this.sendEffectToPassengers(mobEffectInstance);
        }
        this.handler$zff000$fabric-entity-events-v1$afterAddEffect(mobEffectInstance, entity, null);
    }

    
    private void handler$zff000$fabric-entity-events-v1$beforeForceAddEffect(MobEffectInstance mobEffectInstance, Entity entity, CallbackInfo callbackInfo) {
        if (this.isClient()) {
            return;
        }
        ((ServerMobEffectEvents.BeforeAdd)ServerMobEffectEvents.BEFORE_ADD.invoker()).beforeAdd(mobEffectInstance, this.self(), net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
    }

    private boolean wrapMethod$zff000$fabric-entity-events-v1$allowRemoveEffect(Holder holder, Operation operation) {
        boolean bl;
        if (this.isClient()) {
            return (Boolean)operation.call(new Object[]{holder});
        }
        MobEffectInstance mobEffectInstance = this.self().getEffect((Holder<MobEffect>)holder);
        if (mobEffectInstance == null) {
            return (Boolean)operation.call(new Object[]{holder});
        }
        boolean bl2 = bl = !((ServerMobEffectEvents.AllowEarlyRemove)ServerMobEffectEvents.ALLOW_EARLY_REMOVE.invoker()).allowEarlyRemove(mobEffectInstance, this.self(), net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
        if (bl) {
            return false;
        }
        return (Boolean)operation.call(new Object[]{holder});
    }

    
    private void handler$zff000$fabric-entity-events-v1$beforeExpireRemoveEffect(CallbackInfo callbackInfo, MobEffectInstance mobEffectInstance) {
        if (this.isClient()) {
            return;
        }
        ((ServerMobEffectEvents.BeforeRemove)ServerMobEffectEvents.BEFORE_REMOVE.invoker()).beforeRemove(mobEffectInstance, this.self(), net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
    }

    
    private void handler$zff000$fabric-entity-events-v1$beforeRemoveAllEffects(CallbackInfoReturnable callbackInfoReturnable) {
        if (this.isClient()) {
            return;
        }
        for (MobEffectInstance mobEffectInstance : this.self().getActiveEffects()) {
            ((ServerMobEffectEvents.BeforeRemove)ServerMobEffectEvents.BEFORE_REMOVE.invoker()).beforeRemove(mobEffectInstance, this.self(), net.fabricmc.fabric.impl.entity.event.effect.MobEffectUtil.getCommandContext());
        }
    }

    
    private void wrapOperation$zff000$fabric-entity-events-v1$allowRemoveAllEffects(Map map, Operation operation) {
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

    
    private void handler$zba000$fabric-block-api-v1$allowTaggedBlocksForTrapdoorClimbing(BlockPos blockPos, BlockState blockState, CallbackInfoReturnable callbackInfoReturnable, BlockState blockState2) {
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

    
    private boolean wrapOperation$zeo000$fabric-entity-events-v1$onEntityKilledOther(Entity entity, ServerLevel serverLevel, LivingEntity livingEntity, DamageSource damageSource, Operation operation) {
        boolean bl = (Boolean)operation.call(new Object[]{entity, serverLevel, livingEntity, damageSource});
        ((ServerEntityCombatEvents.AfterKilledOtherEntity)ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.invoker()).afterKilledOtherEntity(serverLevel, entity, livingEntity, damageSource);
        return bl;
    }

    
    private Direction wrapOperation$zeo000$fabric-entity-events-v1$onGetSleepingDirection(BlockGetter blockGetter, BlockPos blockPos, Operation operation) {
        Direction direction = (Direction)((Object)operation.call(new Object[]{blockGetter, blockPos}));
        return ((EntitySleepEvents.ModifySleepingDirection)EntitySleepEvents.MODIFY_SLEEPING_DIRECTION.invoker()).modifySleepDirection(this, blockPos, direction);
    }

    
    private void handler$zhe000$fabric-item-api-v1$onGetPreferredEquipmentSlot(ItemStack itemStack, CallbackInfoReturnable callbackInfoReturnable) {
        EquipmentSlotProvider equipmentSlotProvider = ((ItemExtensions)itemStack.getItem()).fabric_getEquipmentSlotProvider();
        if (equipmentSlotProvider != null) {
            callbackInfoReturnable.setReturnValue((Object)equipmentSlotProvider.getEquipmentSlotForItem(this, itemStack));
        }
    }

    
    private Optional redirect$zeo000$fabric-entity-events-v1$modifyWakeUpPosition(EntityType entityType, CollisionGetter collisionGetter, BlockPos blockPos, Direction direction, float f) {
        Optional optional = Optional.empty();
        BlockState blockState = collisionGetter.getBlockState(blockPos);
        if (blockState.getBlock() instanceof BedBlock) {
            optional = BedBlock.findStandUpPosition((EntityType)entityType, (CollisionGetter)collisionGetter, (BlockPos)blockPos, (Direction)direction, (float)f);
        }
        Vec3 vec3 = ((EntitySleepEvents.ModifyWakeUpPosition)EntitySleepEvents.MODIFY_WAKE_UP_POSITION.invoker()).modifyWakeUpPosition(this, blockPos, blockState, (Vec3)optional.orElse(null));
        return Optional.ofNullable(vec3);
    }

    
    private void handler$zcc000$fabric-content-registries-v0$travelFlyingInCustomFluid(Vec3 vec3, float f, float f2, float f3, CallbackInfo callbackInfo) {
        for (TagKey tagKey : ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids()) {
            EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey).travelFlyingInFluid(tagKey, this, vec3, f, f2, f3);
            callbackInfo.cancel();
        }
    }

    private boolean wrapWithCondition$zcc000$fabric-content-registries-v0$travelInCustomFluid(LivingEntity livingEntity, Vec3 vec3, double d, boolean bl, double d2) {
        Iterator iterator = ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids().iterator();
        if (iterator.hasNext()) {
            TagKey tagKey = (TagKey)iterator.next();
            EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey).travelInFluid(tagKey, this, vec3, d, bl, d2);
            return false;
        }
        return true;
    }

    
    private void handler$zhp000$fabric-lifecycle-events-v1$getEquipmentChanges(CallbackInfoReturnable callbackInfoReturnable, EquipmentSlot equipmentSlot, ItemStack itemStack, ItemStack itemStack2) {
        ((ServerEntityEvents.EquipmentChange)ServerEntityEvents.EQUIPMENT_CHANGE.invoker()).onChange(this, equipmentSlot, itemStack, itemStack2);
    }

    private BlockState localvar$zeo000$fabric-entity-events-v1$modifyBedForOccupiedState(BlockState blockState, BlockPos blockPos) {
        EventResult eventResult = ((EntitySleepEvents.AllowBed)EntitySleepEvents.ALLOW_BED.invoker()).allowBed(this, blockPos, blockState, blockState.getBlock() instanceof BedBlock);
        return eventResult.allowAction(false) ? ((Block)Blocks.BED.red()).defaultBlockState() : blockState;
    }

    
    private boolean modifyExpressionValue$zcc000$fabric-content-registries-v0$isInCustomFluid(boolean bl) {
        if (bl) {
            return true;
        }
        return !((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids().isEmpty();
    }

    private TagKey modify$zcc000$fabric-content-registries-v0$swapFluidForShallowCheck(TagKey tagKey, LocalRef localRef) {
        TagKey tagKey2 = (TagKey)localRef.get();
        return tagKey2 != null ? tagKey2 : tagKey;
    }

    public Fallsounds getFallSounds() {
        return new Fallsounds(SoundEvents.GENERIC_SMALL_FALL, SoundEvents.GENERIC_BIG_FALL);
    }

    public ItemStack getItemBySlot(EquipmentSlot equipmentSlot) {
        return this.equipment.get(equipmentSlot);
    }

    private void handleFallFlyingCollisions(double d, double d2) {
        double d3;
        float f;
        if (this.horizontalCollision && (f = (float)((d3 = d - d2) * 10.0 - 3.0)) > 0.0f) {
            this.playSound(this.getFallDamageSound((int)f), 1.0f, 1.0f);
            this.hurt(this.damageSources().flyIntoWall(), f);
        }
    }

    private void travelRidden(Player player, Vec3 vec3) {
        Vec3 vec32 = this.getRiddenInput(player, vec3);
        this.tickRidden(player, vec32);
        if (this.canSimulateMovement()) {
            this.setSpeed(this.getRiddenSpeed(player));
            this.travel(vec32);
        } else {
            this.setDeltaMovement(Vec3.ZERO);
        }
    }

    protected Vec3 getRiddenInput(Player player, Vec3 vec3) {
        return vec3;
    }

    private void swapHandItems() {
        ItemStack itemStack = this.getItemBySlot(EquipmentSlot.OFFHAND);
        this.setItemSlot(EquipmentSlot.OFFHAND, this.getItemBySlot(EquipmentSlot.MAINHAND));
        this.setItemSlot(EquipmentSlot.MAINHAND, itemStack);
    }

    public ItemStack getActiveItem() {
        if (this.isSpectator()) {
            return ItemStack.EMPTY;
        }
        if (this.isUsingItem()) {
            return this.getUseItem();
        }
        return this.getMainHandItem();
    }

    public boolean isUsingItem() {
        return ((Byte)this.entityData.get(DATA_LIVING_ENTITY_FLAGS) & 1) > 0;
    }

    protected void travelFlying(Vec3 vec3, float f, float f2, float f3) {
        CallbackInfo callbackInfo = new CallbackInfo("travelFlying", true);
        this.handler$zcc000$fabric-content-registries-v0$travelFlyingInCustomFluid(vec3, f, f2, f3, callbackInfo);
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

    protected void travelFlying(Vec3 vec3, float f) {
        this.travelFlying(vec3, 0.02f, 0.02f, f);
    }

    public void stopFallFlying() {
        this.setSharedFlag(7, true);
        this.setSharedFlag(7, false);
    }

    public float getJumpBoostPower() {
        return this.hasEffect((Holder<MobEffect>)MobEffects.JUMP_BOOST) ? 0.1f * ((float)this.getEffect((Holder<MobEffect>)MobEffects.JUMP_BOOST).getAmplifier() + 1.0f) : 0.0f;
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

    private void jumpOutOfFluid(double d) {
        Vec3 vec3 = this.getDeltaMovement();
        if (this.horizontalCollision && this.isFree(vec3.x, vec3.y + (double)0.6f - this.getY() + d, vec3.z)) {
            this.setDeltaMovement(vec3.x, 0.3f, vec3.z);
        }
    }

    public ItemStack getItemHeldByArm(HumanoidArm humanoidArm) {
        return this.getMainArm() == humanoidArm ? this.getMainHandItem() : this.getOffhandItem();
    }

    protected void goDownInWater() {
        this.setDeltaMovement(this.getDeltaMovement().add(0.0, (double)-0.04f, 0.0));
    }

    public boolean hasItemInSlot(EquipmentSlot equipmentSlot) {
        return !this.getItemBySlot(equipmentSlot).isEmpty();
    }

    protected float getRiddenSpeed(Player player) {
        return this.getSpeed();
    }

    protected void jumpInLiquid(TagKey<Fluid> tagKey) {
        this.setDeltaMovement(this.getDeltaMovement().add(0.0, (double)0.04f, 0.0));
    }

    private void makeDrownParticles() {
        Vec3 vec3 = this.getDeltaMovement();
        for (int i = 0; i < 8; ++i) {
            double d = this.random.triangle(0.0, 1.0);
            double d2 = this.random.triangle(0.0, 1.0);
            double d3 = this.random.triangle(0.0, 1.0);
            this.level().addParticle((ParticleOptions)ParticleTypes.BUBBLE, this.getX() + d, this.getY() + d2, this.getZ() + d3, vec3.x, vec3.y, vec3.z);
        }
    }

    public AttackRange getAttackRangeWith(ItemStack itemStack) {
        AttackRange attackRange = (AttackRange)itemStack.get(DataComponents.ATTACK_RANGE);
        return attackRange != null ? attackRange : AttackRange.defaultFor((LivingEntity)this);
    }

    protected void travelInFluid(Vec3 vec3) {
        block1: {
            double d;
            double d2;
            boolean bl;
            block0: {
                bl = this.getDeltaMovement().y <= 0.0;
                d2 = this.getY();
                d = this.getEffectiveGravity();
                if (!this.isInWater()) break block0;
                this.travelInWater(vec3, d, bl, d2);
                this.floatInWaterWhileRidden();
                break block1;
            }
            LivingEntity livingEntity = this;
            Vec3 vec32 = vec3;
            double d3 = d;
            boolean bl2 = bl;
            double d4 = d2;
            if (!this.wrapWithCondition$zcc000$fabric-content-registries-v0$travelInCustomFluid(livingEntity, vec32, d3, bl2, d4)) break block1;
            livingEntity.travelInLava(vec32, d3, bl2, d4);
        }
    }

    private void travelFallFlying(Vec3 vec3) {
        if (this.onClimbable()) {
            this.travelInAir(vec3);
            this.stopFallFlying();
            return;
        }
        Vec3 vec32 = this.getDeltaMovement();
        double d = vec32.horizontalDistance();
        this.setDeltaMovement(this.updateFallFlyingMovement(vec32));
        this.move(MoverType.SELF, this.getDeltaMovement());
        if (!this.level().isClientSide()) {
            double d2 = this.getDeltaMovement().horizontalDistance();
            this.handleFallFlyingCollisions(d, d2);
        }
    }

    protected void travelInWater(Vec3 vec3, double d, boolean bl, double d2) {
        float f = this.isSprinting() ? 0.9f : this.getWaterSlowDown();
        float f2 = 0.02f;
        float f3 = (float)this.getAttributeValue((Holder<Attribute>)Attributes.WATER_MOVEMENT_EFFICIENCY);
        if (!this.onGround()) {
            f3 *= 0.5f;
        }
        if (f3 > 0.0f) {
            f += (0.54600006f - f) * f3;
            f2 += (this.getSpeed() - f2) * f3;
        }
        if (this.hasEffect((Holder<MobEffect>)MobEffects.DOLPHINS_GRACE)) {
            f = 0.96f;
        }
        this.moveRelative(f2, vec3);
        this.move(MoverType.SELF, this.getDeltaMovement());
        Vec3 vec32 = this.getDeltaMovement();
        if (this.horizontalCollision && this.onClimbable()) {
            vec32 = new Vec3(vec32.x, 0.2, vec32.z);
        }
        vec32 = vec32.multiply((double)f, (double)0.8f, (double)f);
        this.setDeltaMovement(this.getFluidFallingAdjustedMovement(d, bl, vec32));
        this.jumpOutOfFluid(d2);
    }

    protected void updateSwingTime() {
        int n = this.getCurrentSwingDuration();
        if (this.swinging) {
            ++this.swingTime;
            if (this.swingTime >= n) {
                this.swingTime = 0;
                this.swinging = false;
            }
        } else {
            this.swingTime = 0;
        }
        this.attackAnim = (float)this.swingTime / (float)n;
    }

    private void dismountVehicle(Entity entity) {
        Vec3 vec32;
        if (this.isRemoved()) {
            vec32 = this.position();
        } else if (entity.isRemoved() || this.level().getBlockState(entity.blockPosition()).is(BlockTags.PORTALS)) {
            boolean bl;
            double d = Math.max(this.getY(), entity.getY());
            vec32 = new Vec3(this.getX(), d, this.getZ());
            boolean bl2 = bl = this.getBbWidth() <= 4.0f && this.getBbHeight() <= 4.0f;
            if (bl) {
                double d2 = (double)this.getBbHeight() / 2.0;
                Vec3 vec33 = vec32.add(0.0, d2, 0.0);
                VoxelShape voxelShape = Shapes.create((AABB)AABB.ofSize((Vec3)vec33, (double)this.getBbWidth(), (double)this.getBbHeight(), (double)this.getBbWidth()));
                vec32 = this.level().findFreePosition((Entity)this, voxelShape, vec33, (double)this.getBbWidth(), (double)this.getBbHeight(), (double)this.getBbWidth()).map(vec3 -> vec3.add(0.0, -d2, 0.0)).orElse(vec32);
            }
        } else {
            vec32 = entity.getDismountLocationForPassenger(this);
        }
        this.dismountTo(vec32.x, vec32.y, vec32.z);
    }

    private void travelInLava(Vec3 vec3, double d, boolean bl, double d2) {
        this.moveRelative(0.02f, vec3);
        this.move(MoverType.SELF, this.getDeltaMovement());
        if (this.isInShallowFluid((TagKey<Fluid>)FluidTags.LAVA)) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, (double)0.8f, 0.5));
            Vec3 vec32 = this.getFluidFallingAdjustedMovement(d, bl, this.getDeltaMovement());
            this.setDeltaMovement(vec32);
        } else {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
        }
        if (d != 0.0) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -d / 4.0, 0.0));
        }
        this.jumpOutOfFluid(d2);
    }

    private void travelInAir(Vec3 vec3) {
        BlockPos blockPos = this.getBlockPosBelowThatAffectsMyMovement();
        float f = this.onGround() ? LivingEntity.computeModifiedFriction(this.level().getBlockState(blockPos).getBlock().getFriction(), (float)this.getAttributeValue((Holder<Attribute>)Attributes.FRICTION_MODIFIER)) : 1.0f;
        Vec3 vec32 = this.handleRelativeFrictionAndCalculateMovement(vec3, f);
        double d = vec32.y;
        MobEffectInstance mobEffectInstance = this.getEffect((Holder<MobEffect>)MobEffects.LEVITATION);
        d = mobEffectInstance != null ? (d += (0.05 * (double)(mobEffectInstance.getAmplifier() + 1) - vec32.y) * 0.2) : (!this.level().isClientSide() || this.level().hasChunkAt(blockPos) ? (d -= this.getEffectiveGravity()) : (this.getY() > (double)this.level().getMinY() ? -0.1 : 0.0));
        if (this.shouldDiscardFriction()) {
            this.setDeltaMovement(vec32.x, d, vec32.z);
        } else {
            float f2 = (float)this.getAttributeValue((Holder<Attribute>)Attributes.AIR_DRAG_MODIFIER);
            float f3 = LivingEntity.computeModifiedFriction(0.91f, f2);
            float f4 = f * f3;
            float f5 = this.omnidirectionalAirMover() ? f3 : LivingEntity.computeModifiedFriction(0.98f, f2);
            this.setDeltaMovement(vec32.x * (double)f4, d * (double)f5, vec32.z * (double)f4);
        }
    }

    protected boolean isInShallowFluid(TagKey<Fluid> tagKey) {
        return this.getFluidHeight(tagKey) <= this.getFluidJumpThreshold();
    }

    private void onKineticHit() {
        if (this.level().getGameTime() - this.lastKineticHitFeedbackTime <= 10L) {
            return;
        }
        this.lastKineticHitFeedbackTime = this.level().getGameTime();
        KineticWeapon kineticWeapon = (KineticWeapon)this.useItem.get(DataComponents.KINETIC_WEAPON);
        if (kineticWeapon == null) {
            return;
        }
        kineticWeapon.makeLocalHitSound((Entity)this);
    }

    public void setItemSlot(EquipmentSlot equipmentSlot, ItemStack itemStack) {
        this.onEquipItem(equipmentSlot, this.equipment.set(equipmentSlot, itemStack), itemStack);
    }

    protected float getWaterSlowDown() {
        return 0.8f;
    }

    @VisibleForTesting
    public void jumpFromGround() {
        float f;
        b b2 = new b(true);
        LivingEntity livingEntity = this;
        JS jS = new JS(su.P((LivingEntity)livingEntity), this.getJumpPower(), this.getYRot());
        Dr.u((Object)this, (JS)jS);
        jS.R();
        if (jS.w()) {
            Dr.e((Object)this);
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        float f2 = this.getJumpPower();
        JS jS2 = Dr.Z((Object)this);
        float f3 = f = jS2 != null ? jS2.W() : f2;
        if (f <= 1.0E-5f) {
            b b3 = new b(false);
            new J4(su.P((LivingEntity)this)).R();
            Dr.e((Object)this);
            if (b3.a()) {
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
            ER eR = _P.n();
            if (eR == null) {
                vec32 = vec33;
            } else if (this != V3.p.player) {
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
        b b4 = new b(false);
        new J4(su.P((LivingEntity)this)).R();
        Dr.e((Object)this);
        if (b4.a()) {
            return;
        }
    }

    protected boolean shouldTravelInFluid(FluidState fluidState) {
        return (this.isInWater() || this.modifyExpressionValue$zcc000$fabric-content-registries-v0$isInCustomFluid(this.isInLava())) && this.isAffectedByFluids() && !this.canStandOnFluid(fluidState);
    }

    public double getAttributeBaseValue(Holder<Attribute> holder) {
        return this.getAttributes().getBaseValue(holder);
    }

    public void makePoofParticles() {
        for (int i = 0; i < 20; ++i) {
            double d = this.random.nextGaussian() * 0.02;
            double d2 = this.random.nextGaussian() * 0.02;
            double d3 = this.random.nextGaussian() * 0.02;
            double d4 = 10.0;
            this.level().addParticle((ParticleOptions)ParticleTypes.POOF, this.getRandomX(1.0) - d * 10.0, this.getRandomY() - d2 * 10.0, this.getRandomZ(1.0) - d3 * 10.0, d, d2, d3);
        }
    }

    public float getJumpPower() {
        return this.getJumpPower(1.0f);
    }

    protected float getJumpPower(float f) {
        return (float)this.getAttributeValue((Holder<Attribute>)Attributes.JUMP_STRENGTH) * f * this.getBlockJumpFactor() + this.getJumpBoostPower();
    }

    private void floatInWaterWhileRidden() {
        boolean bl = this.is(EntityTypeTags.CAN_FLOAT_WHILE_RIDDEN);
        if (bl && this.isVehicle() && this.getFluidHeight((TagKey<Fluid>)FluidTags.WATER) > this.getFluidJumpThreshold()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, (double)0.04f, 0.0));
        }
    }

    public void calculateEntityAnimation(boolean bl) {
        float f = (float)Mth.length((double)(this.getX() - this.xo), (double)(bl ? this.getY() - this.yo : 0.0), (double)(this.getZ() - this.zo));
        if (this.isPassenger() || !this.isAlive()) {
            this.walkAnimation.stop();
        } else {
            this.updateWalkAnimation(f);
        }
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
            this.handler$zhp000$fabric-lifecycle-events-v1$getEquipmentChanges(null, object, itemStack2, itemStack);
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

    public boolean doHurtTarget(ServerLevel serverLevel, Entity entity) {
        this.setLastHurtMob(entity);
        return false;
    }

    private void handleEquipmentChanges(Map<EquipmentSlot, ItemStack> map) {
        ArrayList arrayList = Lists.newArrayListWithCapacity((int)map.size());
        map.forEach((equipmentSlot, itemStack) -> {
            ItemStack itemStack2 = itemStack.copy();
            arrayList.add(Pair.of((Object)equipmentSlot, (Object)itemStack2));
            this.lastEquipmentItems.put((EquipmentSlot)equipmentSlot, itemStack2);
        });
        ((ServerLevel)this.level()).getChunkSource().sendToTrackingPlayers((Entity)this, (Packet)new ClientboundSetEquipmentPacket(this.getId(), (List)arrayList));
    }

    public boolean wasRecentlyStabbed(Entity entity, int n) {
        if (this.recentKineticEnemies == null) {
            return false;
        }
        if (this.recentKineticEnemies.containsKey((Object)entity)) {
            return this.level().getGameTime() - this.recentKineticEnemies.getLong((Object)entity) < (long)n;
        }
        return false;
    }

    protected void playAttackSound() {
    }

    public int stabbedEntities(Predicate<Entity> predicate) {
        if (this.recentKineticEnemies == null) {
            return 0;
        }
        return (int)this.recentKineticEnemies.keySet().stream().filter(predicate).count();
    }

    private boolean checkBedExists() {
        return this.getSleepingPos().map(blockPos -> {
            Boolean bl = this.level().getBlockState(blockPos).getBlock() instanceof BedBlock;
            Boolean bl2 = bl;
            bl2 = new CallbackInfoReturnable("lambda$checkBedExists$0", true, (Object)bl2);
            this.handler$zeo000$fabric-entity-events-v1$onIsSleepingInBed((BlockPos)blockPos, (CallbackInfoReturnable)bl2);
            if (bl2.isCancelled()) {
                return (Boolean)bl2.getReturnValue();
            }
            return bl;
        }).orElse(false);
    }

    protected void checkAutoSpinAttack(AABB aABB, AABB aABB2) {
        AABB aABB3 = aABB.minmax(aABB2);
        List list = this.level().getEntities((Entity)this, aABB3);
        if (!list.isEmpty()) {
            for (Entity entity : list) {
                if (!(entity instanceof LivingEntity)) continue;
                LivingEntity livingEntity = (LivingEntity)entity;
                this.doAutoAttackOnTouch(livingEntity);
                this.autoSpinAttackTicks = 0;
                this.setDeltaMovement(this.getDeltaMovement().scale(-0.2));
                break;
            }
        } else if (this.horizontalCollision) {
            this.autoSpinAttackTicks = 0;
        }
        if (!this.level().isClientSide() && this.autoSpinAttackTicks <= 0) {
            this.setLivingEntityFlag(4, false);
            this.autoSpinAttackDmg = 0.0f;
            this.autoSpinAttackItemStack = null;
        }
    }

    private void updatingUsingItem() {
        if (this.isUsingItem()) {
            if (ItemStack.isSameItem(this.getItemInHand(this.getUsedItemHand()), this.useItem)) {
                this.useItem = this.getItemInHand(this.getUsedItemHand());
                this.updateUsingItem(this.useItem);
            } else {
                Object local2_1 = null;
                LivingEntity livingEntity = this;
                ItemStack itemStack = Li.m(livingEntity);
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

    private void stopLocationBasedEffects(ItemStack itemStack, EquipmentSlot equipmentSlot, AttributeMap attributeMap) {
        itemStack.forEachModifier(equipmentSlot, (holder, attributeModifier) -> {
            AttributeInstance attributeInstance = attributeMap.getInstance(holder);
            if (attributeInstance != null) {
                attributeInstance.removeModifier(attributeModifier);
            }
        });
        EnchantmentHelper.stopLocationBasedEffects((ItemStack)itemStack, (LivingEntity)this, (EquipmentSlot)equipmentSlot);
    }

    private void detectEquipmentUpdates() {
        Map<EquipmentSlot, ItemStack> map = this.collectEquipmentChanges(this.lastEquipmentItems);
        if (map != null) {
            this.handleHandSwap(map);
            if (!map.isEmpty()) {
                this.handleEquipmentChanges(map);
            }
        }
    }

    private float getFrictionInfluencedSpeed(float f) {
        if (this.onGround()) {
            if ((double)f > 0.6) {
                return this.getSpeed() * (0.21600002f / (f * f * f));
            }
            return this.getSpeed();
        }
        return this.getFlyingSpeed();
    }

    private Vec3 handleOnClimbable(Vec3 vec3) {
        if (this.onClimbable()) {
            this.resetFallDistance();
            float f = 0.15f;
            double d = Mth.clamp((double)vec3.x, (double)-0.15f, (double)0.15f);
            double d2 = Mth.clamp((double)vec3.z, (double)-0.15f, (double)0.15f);
            double d3 = Math.max(vec3.y, (double)-0.15f);
            if (d3 < 0.0 && !this.getInBlockState().is((Object)Blocks.SCAFFOLDING) && this.isSuppressingSlidingDownLadder() && this instanceof Player) {
                d3 = 0.0;
            }
            vec3 = new Vec3(d, d3, d2);
        }
        return vec3;
    }

    public void causeExtraKnockback(Entity entity, float f, Vec3 vec3, DamageSource damageSource, float f2, boolean bl) {
        if (f > 0.0f && entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)entity;
            livingEntity.knockback(f, Mth.sin((double)(this.getYRot() * ((float)Math.PI / 180))), -Mth.cos((double)(this.getYRot() * ((float)Math.PI / 180))), damageSource, f2, bl);
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 1.0, 0.6));
        }
    }

    private void handleHandSwap(Map<EquipmentSlot, ItemStack> map) {
        ItemStack itemStack = map.get(EquipmentSlot.MAINHAND);
        ItemStack itemStack2 = map.get(EquipmentSlot.OFFHAND);
        if (itemStack != null && itemStack2 != null && ItemStack.matches(itemStack, this.lastEquipmentItems.get(EquipmentSlot.OFFHAND)) && ItemStack.matches(itemStack2, this.lastEquipmentItems.get(EquipmentSlot.MAINHAND))) {
            ((ServerLevel)this.level()).getChunkSource().sendToTrackingPlayers((Entity)this, (Packet)new ClientboundEntityEventPacket((Entity)this, 55));
            map.remove(EquipmentSlot.MAINHAND);
            map.remove(EquipmentSlot.OFFHAND);
            this.lastEquipmentItems.put(EquipmentSlot.MAINHAND, itemStack.copy());
            this.lastEquipmentItems.put(EquipmentSlot.OFFHAND, itemStack2.copy());
        }
    }

    public static boolean canGlideUsing(ItemStack itemStack, EquipmentSlot equipmentSlot) {
        if (!itemStack.has(DataComponents.GLIDER)) {
            return false;
        }
        Equippable equippable = (Equippable)itemStack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equipmentSlot == equippable.slot() && !itemStack.nextDamageWillBreak();
    }

    public boolean isAutoSpinAttack() {
        return ((Byte)this.entityData.get(DATA_LIVING_ENTITY_FLAGS) & 4) != 0;
    }

    protected void pushEntities() {
        Object object;
        int n;
        List list = this.level().getPushableEntities((Entity)this, this.getBoundingBox());
        if (list.isEmpty()) {
            return;
        }
        Object object22 = this.level();
        if (object22 instanceof ServerLevel && (n = ((Integer)(object = (ServerLevel)object22).getGameRules().get(GameRules.MAX_ENTITY_CRAMMING)).intValue()) > 0 && list.size() > n - 1 && this.random.nextInt(4) == 0) {
            int n2 = 0;
            for (Entity entity : list) {
                if (entity.isPassenger()) continue;
                ++n2;
            }
            if (n2 > n - 1) {
                this.hurtServer((ServerLevel)object, this.damageSources().cramming(), 6.0f);
            }
        }
        for (Object object22 : list) {
            this.doPush((Entity)object22);
        }
    }

    protected float getFlyingSpeed() {
        return this.getControllingPassenger() instanceof Player ? this.getSpeed() * 0.1f : 0.02f;
    }

    public void onItemPickup(ItemEntity itemEntity) {
        Entity entity = itemEntity.getOwner();
        if (entity instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)entity;
            CriteriaTriggers.THROWN_ITEM_PICKED_UP_BY_ENTITY.trigger(serverPlayer, itemEntity.getItem(), (Entity)this);
        }
    }

    public void setLivingEntityFlag(int n, boolean bl) {
        int n2 = ((Byte)this.entityData.get(DATA_LIVING_ENTITY_FLAGS)).byteValue();
        n2 = bl ? (n2 |= n) : (n2 &= ~n);
        this.entityData.set(DATA_LIVING_ENTITY_FLAGS, (Object)((byte)n2));
    }

    protected void serverAiStep() {
    }

    public float getAttackAnim(float f) {
        float f2 = this.attackAnim - this.oAttackAnim;
        if (f2 < 0.0f) {
            f2 += 1.0f;
        }
        return this.oAttackAnim + f2 * f;
    }

    public boolean isSensitiveToWater() {
        return false;
    }

    public void rememberStabbedEntity(Entity entity) {
        if (this.recentKineticEnemies != null) {
            this.recentKineticEnemies.put((Object)entity, this.level().getGameTime());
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
                    this.handler$zfg000$fabric-entity-events-v1$injectElytraTick(callbackInfo);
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

    private void updateSwimAmount() {
        this.swimAmountO = this.swimAmount;
        this.swimAmount = this.isVisuallySwimming() ? Math.min(1.0f, this.swimAmount + 0.09f) : Math.max(0.0f, this.swimAmount - 0.09f);
    }

    protected void updateWalkAnimation(float f) {
        float f2 = Math.min(f * 4.0f, 1.0f);
        this.walkAnimation.update(f2, 0.4f, this.isBaby() ? 3.0f : 1.0f);
    }

    public boolean equipmentHasChanged(ItemStack itemStack, ItemStack itemStack2) {
        return !ItemStack.matches(itemStack2, itemStack);
    }

    protected void lerpHeadRotationStep(int n, double d) {
        this.yHeadRot = (float)Mth.rotLerp((double)(1.0 / (double)n), (double)this.yHeadRot, (double)d);
    }

    protected void doAutoAttackOnTouch(LivingEntity livingEntity) {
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

    public boolean isAffectedByPotions() {
        return !this.isDeadOrDying();
    }

    public void startSleeping(BlockPos blockPos) {
        if (this.isPassenger()) {
            this.stopRiding();
        }
        BlockState blockState = this.level().getBlockState(blockPos);
        if ((blockState = this.localvar$zeo000$fabric-entity-events-v1$modifyBedForOccupiedState(blockState, blockPos)).getBlock() instanceof BedBlock) {
            int n = 3;
            BlockState blockState2 = (BlockState)blockState.setValue((Property)BedBlock.OCCUPIED, (Comparable)Boolean.valueOf(true));
            BlockPos blockPos2 = blockPos;
            Level level = this.level();
            this.redirect$zeo000$fabric-entity-events-v1$setOccupiedState(level, blockPos2, blockState2, n);
        }
        this.setPose(Pose.SLEEPING);
        this.setPosToBed(blockPos);
        this.setSleepingPos(blockPos);
        this.setDeltaMovement(Vec3.ZERO);
        this.needsSync = true;
        this.handler$zeo000$fabric-entity-events-v1$onSleep(blockPos, null);
    }

    protected void updateUsingItem(ItemStack itemStack) {
        itemStack.onUseTick(this.level(), this, this.getUseItemRemainingTicks());
        if (--this.useItemRemaining == 0 && !this.level().isClientSide() && !itemStack.useOnRelease()) {
            this.completeUsingItem();
        }
    }

    public int getUseItemRemainingTicks() {
        return this.useItemRemaining;
    }

    protected void updateEffectVisibility() {
        this.effectsDirty = true;
    }

    public Waypoint.Icon waypointIcon() {
        return this.locatorBarIcon;
    }

    public boolean canPickUpLoot() {
        return false;
    }

    public void onEnterCombat() {
    }

    public int getTicksUsingItem() {
        if (this.isUsingItem()) {
            return this.useItem.getUseDuration(this) - this.getUseItemRemainingTicks();
        }
        return 0;
    }

    public float getTicksUsingItem(float f) {
        if (!this.isUsingItem()) {
            return 0.0f;
        }
        return (float)this.getTicksUsingItem() + f;
    }

    protected boolean canDispenserEquipIntoSlot(EquipmentSlot equipmentSlot) {
        return true;
    }

    public int getFallFlyingTicks() {
        return this.fallFlyTicks;
    }

    public ItemStack getProjectile(ItemStack itemStack) {
        return ItemStack.EMPTY;
    }

    public final boolean canEquipWithDispenser(ItemStack itemStack) {
        if (!this.isAlive() || this.isSpectator()) {
            return false;
        }
        Equippable equippable = (Equippable)itemStack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || !equippable.dispensable()) {
            return false;
        }
        EquipmentSlot equipmentSlot = equippable.slot();
        if (!this.canUseSlot(equipmentSlot) || !equippable.canBeEquippedBy(this.typeHolder())) {
            return false;
        }
        return this.getItemBySlot(equipmentSlot).isEmpty() && this.canDispenserEquipIntoSlot(equipmentSlot);
    }

    public Optional<WaypointTransmitter.Connection> makeWaypointConnectionWith(ServerPlayer serverPlayer) {
        if (this.firstTick || serverPlayer == this) {
            return Optional.empty();
        }
        if (WaypointTransmitter.doesSourceIgnoreReceiver((LivingEntity)this, (ServerPlayer)serverPlayer)) {
            return Optional.empty();
        }
        Waypoint.Icon icon = this.locatorBarIcon.cloneAndAssignStyle(this);
        if (WaypointTransmitter.isReallyFar((LivingEntity)this, (ServerPlayer)serverPlayer)) {
            return Optional.of(new WaypointTransmitter.EntityAzimuthConnection(this, icon, serverPlayer));
        }
        if (!WaypointTransmitter.isChunkVisible((ChunkPos)this.chunkPosition(), (ServerPlayer)serverPlayer)) {
            return Optional.of(new WaypointTransmitter.EntityChunkConnection(this, icon, serverPlayer));
        }
        return Optional.of(new WaypointTransmitter.EntityBlockConnection(this, icon, serverPlayer));
    }

    public AABB getLocalBoundsForPose(Pose pose) {
        EntityDimensions entityDimensions = this.getDimensions(pose);
        return new AABB((double)(-entityDimensions.width() / 2.0f), 0.0, (double)(-entityDimensions.width() / 2.0f), (double)(entityDimensions.width() / 2.0f), (double)entityDimensions.height(), (double)(entityDimensions.width() / 2.0f));
    }

    public void setRecordPlayingNearby(BlockPos blockPos, boolean bl) {
    }

    public EquipmentSlot getEquipmentSlotForItem(ItemStack itemStack) {
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("getEquipmentSlotForItem", true);
        this.handler$zhe000$fabric-item-api-v1$onGetPreferredEquipmentSlot(itemStack, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return (EquipmentSlot)callbackInfoReturnable.getReturnValue();
        }
        Equippable equippable = (Equippable)itemStack.get(DataComponents.EQUIPPABLE);
        if (equippable != null && this.canUseSlot(equippable.slot())) {
            return equippable.slot();
        }
        return EquipmentSlot.MAINHAND;
    }

    public boolean isEquippableInSlot(ItemStack itemStack, EquipmentSlot equipmentSlot) {
        Equippable equippable = (Equippable)itemStack.get(DataComponents.EQUIPPABLE);
        if (equippable == null) {
            return equipmentSlot == EquipmentSlot.MAINHAND && this.canUseSlot(EquipmentSlot.MAINHAND);
        }
        return equipmentSlot == equippable.slot() && this.canUseSlot(equippable.slot()) && equippable.canBeEquippedBy(this.typeHolder());
    }

    private static SlotAccess createEquipmentSlotAccess(LivingEntity livingEntity, EquipmentSlot equipmentSlot) {
        if (equipmentSlot == EquipmentSlot.HEAD || equipmentSlot == EquipmentSlot.MAINHAND || equipmentSlot == EquipmentSlot.OFFHAND) {
            return SlotAccess.forEquipmentSlot((LivingEntity)livingEntity, (EquipmentSlot)equipmentSlot);
        }
        return SlotAccess.forEquipmentSlot((LivingEntity)livingEntity, (EquipmentSlot)equipmentSlot, itemStack -> itemStack.isEmpty() || livingEntity.getEquipmentSlotForItem((ItemStack)itemStack) == equipmentSlot);
    }

    public void onLeaveCombat() {
    }

    public void releaseUsingItem() {
        ItemStack itemStack = this.getItemInHand(this.getUsedItemHand());
        if (!this.useItem.isEmpty() && ItemStack.isSameItem(itemStack, this.useItem)) {
            this.useItem = itemStack;
            this.useItem.releaseUsing(this.level(), this, this.getUseItemRemainingTicks());
            if (this.useItem.useOnRelease()) {
                this.updatingUsingItem();
            }
        }
        this.stopUsingItem();
    }

    private static EquipmentSlot getEquipmentSlot(int n) {
        if (n == 100 + EquipmentSlot.HEAD.getIndex()) {
            return EquipmentSlot.HEAD;
        }
        if (n == 100 + EquipmentSlot.CHEST.getIndex()) {
            return EquipmentSlot.CHEST;
        }
        if (n == 100 + EquipmentSlot.LEGS.getIndex()) {
            return EquipmentSlot.LEGS;
        }
        if (n == 100 + EquipmentSlot.FEET.getIndex()) {
            return EquipmentSlot.FEET;
        }
        if (n == 98) {
            return EquipmentSlot.MAINHAND;
        }
        if (n == 99) {
            return EquipmentSlot.OFFHAND;
        }
        if (n == 105) {
            return EquipmentSlot.BODY;
        }
        if (n == 106) {
            return EquipmentSlot.SADDLE;
        }
        return null;
    }

    protected void completeUsingItem() {
        if (this.level().isClientSide() && !this.isUsingItem()) {
            return;
        }
        InteractionHand interactionHand = this.getUsedItemHand();
        if (!this.useItem.equals(this.getItemInHand(interactionHand))) {
            this.releaseUsingItem();
            return;
        }
        if (!this.useItem.isEmpty() && this.isUsingItem()) {
            ItemStack itemStack = this.useItem.finishUsingItem(this.level(), this);
            if (itemStack != this.useItem) {
                this.setItemInHand(interactionHand, itemStack);
            }
            this.stopUsingItem();
        }
    }

    public boolean randomTeleport(double d, double d2, double d3, boolean bl) {
        LivingEntity livingEntity;
        double d4 = this.getX();
        double d5 = this.getY();
        double d6 = this.getZ();
        double d7 = d2;
        boolean bl2 = false;
        Object object = BlockPos.containing((double)d, (double)d7, (double)d3);
        Level level = this.level();
        if (level.hasChunkAt(object)) {
            boolean bl3 = false;
            while (!bl3 && object.getY() > level.getMinY()) {
                livingEntity = object.below();
                BlockState blockState = level.getBlockState((BlockPos)livingEntity);
                if (blockState.blocksMotion()) {
                    bl3 = true;
                    continue;
                }
                d7 -= 1.0;
                object = livingEntity;
            }
            if (bl3) {
                this.teleportTo(d, d7, d3);
                if (level.noCollision((Entity)this) && !level.containsAnyLiquid(this.getBoundingBox())) {
                    bl2 = true;
                }
            }
        }
        if (!bl2) {
            this.teleportTo(d4, d5, d6);
            return false;
        }
        if (bl) {
            level.broadcastEntityEvent((Entity)this, (byte)46);
        }
        if ((livingEntity = this) instanceof PathfinderMob) {
            PathfinderMob pathfinderMob = (PathfinderMob)livingEntity;
            pathfinderMob.getNavigation().stop();
        }
        return true;
    }

    public ImmutableList<Pose> getDismountPoses() {
        return ImmutableList.of((Object)Pose.STANDING);
    }

    public void setSleepingPos(BlockPos blockPos) {
        this.entityData.set(SLEEPING_POS_ID, Optional.of(blockPos));
    }

    public void startUsingItem(InteractionHand interactionHand) {
        ItemStack itemStack = this.getItemInHand(interactionHand);
        if (itemStack.isEmpty() || this.isUsingItem()) {
            return;
        }
        this.useItem = itemStack;
        this.useItemRemaining = itemStack.getUseDuration(this);
        if (!this.level().isClientSide()) {
            this.setLivingEntityFlag(1, true);
            this.setLivingEntityFlag(2, interactionHand == InteractionHand.OFF_HAND);
            this.useItem.causeUseVibration(this, (Holder.Reference<GameEvent>)GameEvent.ITEM_INTERACT_START);
            if (this.useItem.has(DataComponents.KINETIC_WEAPON)) {
                this.recentKineticEnemies = new Object2LongOpenHashMap();
            }
        }
    }

    public void skipDropExperience() {
        this.skipDropExperience = true;
    }

    protected void triggerOnDeathMobEffects(ServerLevel serverLevel, Entity.RemovalReason removalReason) {
        for (MobEffectInstance mobEffectInstance : this.getActiveEffects()) {
            mobEffectInstance.onMobRemoved(serverLevel, this, removalReason);
        }
        this.activeEffects.clear();
    }

    public Collection<MobEffectInstance> getActiveEffects() {
        return this.activeEffects.values();
    }

    public boolean canBreatheUnderwater() {
        return this.is(EntityTypeTags.CAN_BREATHE_UNDER_WATER);
    }

    public boolean isDeadOrDying() {
        return this.getHealth() <= 0.0f || this.dead;
    }

    public void setLastHurtByMob(LivingEntity livingEntity) {
        this.lastHurtByMob = EntityReference.of((UniquelyIdentifyable)livingEntity);
        this.lastHurtByMobTimestamp = this.tickCount;
    }

    protected int increaseAirSupply(int n) {
        return Math.min(n + 4, this.getMaxAirSupply());
    }

    public Player getLastHurtByPlayer() {
        return EntityReference.getPlayer(this.lastHurtByPlayer, (Level)this.level());
    }

    public float getAgeScale() {
        return this.isBaby() ? 0.5f : 1.0f;
    }

    private double calculateFallPower(double d) {
        return d + 1.0E-6 - this.getAttributeValue((Holder<Attribute>)Attributes.SAFE_FALL_DISTANCE);
    }

    public LivingEntity getLastHurtMob() {
        return this.lastHurtMob;
    }

    public static AttributeSupplier.Builder createLivingAttributes() {
        return AttributeSupplier.builder().add(Attributes.MAX_HEALTH).add(Attributes.KNOCKBACK_RESISTANCE).add(Attributes.MOVEMENT_SPEED).add(Attributes.ARMOR).add(Attributes.ARMOR_TOUGHNESS).add(Attributes.MAX_ABSORPTION).add(Attributes.STEP_HEIGHT).add(Attributes.SCALE).add(Attributes.GRAVITY).add(Attributes.SAFE_FALL_DISTANCE).add(Attributes.FALL_DAMAGE_MULTIPLIER).add(Attributes.JUMP_STRENGTH).add(Attributes.ENTITY_INTERACTION_RANGE).add(Attributes.OXYGEN_BONUS).add(Attributes.BURNING_TIME).add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE).add(Attributes.WATER_MOVEMENT_EFFICIENCY).add(Attributes.MOVEMENT_EFFICIENCY).add(Attributes.ATTACK_KNOCKBACK).add(Attributes.CAMERA_DISTANCE).add(Attributes.WAYPOINT_TRANSMIT_RANGE).add(Attributes.BOUNCINESS).add(Attributes.AIR_DRAG_MODIFIER).add(Attributes.FRICTION_MODIFIER).add(Attributes.NAME_TAG_DISTANCE).add(Attributes.BELOW_NAME_DISTANCE);
    }

    public boolean shouldDropExperience() {
        return !this.isBaby();
    }

    protected boolean shouldDropLoot(ServerLevel serverLevel) {
        return !this.isBaby() && (Boolean)serverLevel.getGameRules().get(GameRules.MOB_DROPS) != false;
    }

    public int getNoActionTime() {
        return this.noActionTime;
    }

    public LivingEntity getLastHurtByMob() {
        return EntityReference.getLivingEntity(this.lastHurtByMob, (Level)this.level());
    }

    public void setLastHurtByPlayer(UUID uUID, int n) {
        this.setLastHurtByPlayer((EntityReference<Player>)EntityReference.of((UUID)uUID), n);
    }

    private void setLastHurtByPlayer(EntityReference<Player> entityReference, int n) {
        this.lastHurtByPlayer = entityReference;
        this.lastHurtByPlayerMemoryTime = n;
    }

    public void setLastHurtByPlayer(Player player, int n) {
        this.setLastHurtByPlayer((EntityReference<Player>)EntityReference.of((UniquelyIdentifyable)player), n);
    }

    public boolean isAffectedByFluids() {
        return true;
    }

    public void onEquipItem(EquipmentSlot equipmentSlot, ItemStack itemStack, ItemStack itemStack2) {
        if (this.level().isClientSide() || this.isSpectator()) {
            return;
        }
        if (ItemStack.isSameItemSameComponents(itemStack, itemStack2) || this.firstTick) {
            return;
        }
        Equippable equippable = (Equippable)itemStack2.get(DataComponents.EQUIPPABLE);
        if (!this.isSilent() && equippable != null && equipmentSlot == equippable.slot()) {
            this.level().playSeededSound(null, this.getX(), this.getY(), this.getZ(), this.getEquipSound(equipmentSlot, itemStack2, equippable), this.getSoundSource(), 1.0f, 1.0f, this.random.nextLong());
        }
        if (this.doesEmitEquipEvent(equipmentSlot)) {
            this.gameEvent((Holder<GameEvent>)(equippable != null ? GameEvent.EQUIP : GameEvent.UNEQUIP));
        }
    }

    private void setPosToBed(BlockPos blockPos) {
        this.setPos((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.6875, (double)blockPos.getZ() + 0.5);
    }

    protected void removeFrost() {
        AttributeInstance attributeInstance = this.getAttribute((Holder<Attribute>)Attributes.MOVEMENT_SPEED);
        if (attributeInstance == null) {
            return;
        }
        if (attributeInstance.getModifier(SPEED_MODIFIER_POWDER_SNOW_ID) != null) {
            attributeInstance.removeModifier(SPEED_MODIFIER_POWDER_SNOW_ID);
        }
    }

    protected float sanitizeScale(float f) {
        return f;
    }

    protected boolean shouldTakeDrowningDamage() {
        return this.getAirSupply() <= -20;
    }

    protected int decreaseAirSupply(int n) {
        AttributeInstance attributeInstance = this.getAttribute((Holder<Attribute>)Attributes.OXYGEN_BONUS);
        double d = attributeInstance != null ? attributeInstance.getValue() : 0.0;
        if (d > 0.0 && this.random.nextDouble() >= 1.0 / (d + 1.0)) {
            return n;
        }
        return n - 1;
    }

    private static float computeModifiedFriction(float f, float f2) {
        return Mth.clamp((float)(1.0f - (1.0f - f) * f2), (float)0.0f, (float)1.0f);
    }

    public final int getExperienceReward(ServerLevel serverLevel, Entity entity) {
        return EnchantmentHelper.processMobExperience((ServerLevel)serverLevel, (Entity)entity, (Entity)this, (int)this.getBaseExperienceReward(serverLevel));
    }

    protected int getBaseExperienceReward(ServerLevel serverLevel) {
        return 0;
    }

    public void setLastHurtMob(Entity entity) {
        LivingEntity livingEntity;
        this.lastHurtMob = entity instanceof LivingEntity ? (livingEntity = (LivingEntity)entity) : null;
        this.lastHurtMobTimestamp = this.tickCount;
    }

    public boolean shouldDiscardFriction() {
        return this.discardFriction;
    }

    public int getLastHurtByMobTimestamp() {
        return this.lastHurtByMobTimestamp;
    }

    public float getSwimAmount(float f) {
        return Mth.lerp((float)f, (float)this.swimAmountO, (float)this.swimAmount);
    }

    protected boolean isAlwaysExperienceDropper() {
        return false;
    }

    public Optional<BlockPos> getSleepingPos() {
        return (Optional)this.entityData.get(SLEEPING_POS_ID);
    }

    public LivingEntity getLastAttacker() {
        return this.getLastHurtByMob();
    }

    protected void tryAddFrost() {
        int n;
        if (!this.getBlockStateOnLegacy().isAir() && (n = this.getTicksFrozen()) > 0) {
            AttributeInstance attributeInstance = this.getAttribute((Holder<Attribute>)Attributes.MOVEMENT_SPEED);
            if (attributeInstance == null) {
                return;
            }
            float f = -0.05f * this.getPercentFrozen();
            attributeInstance.addTransientModifier(new AttributeModifier(SPEED_MODIFIER_POWDER_SNOW_ID, (double)f, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    @Contract(pure=true)
    protected EntityEquipment createEquipment() {
        return new EntityEquipment();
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
                        this.handler$zff000$fabric-entity-events-v1$beforeExpireRemoveEffect(null, mobEffectInstance);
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

    public int getLastHurtMobTimestamp() {
        return this.lastHurtMobTimestamp;
    }

    public boolean hasLandedInLiquid() {
        return this.getDeltaMovement().y() < (double)1.0E-5f && this.isInLiquid();
    }

    public void setDiscardFriction(boolean bl) {
        this.discardFriction = bl;
    }

    public void setNoActionTime(int n) {
        this.noActionTime = n;
    }

    protected boolean doesEmitEquipEvent(EquipmentSlot equipmentSlot) {
        return true;
    }

    protected Holder<SoundEvent> getEquipSound(EquipmentSlot equipmentSlot, ItemStack itemStack, Equippable equippable) {
        return equippable.equipSound();
    }

    public boolean canBeSeenByAnyone() {
        return !this.isSpectator() && this.isAlive();
    }

    protected void removeEffectParticles() {
        this.entityData.set(DATA_EFFECT_PARTICLES, List.of());
    }

    public static boolean areAllEffectsAmbient(Collection<MobEffectInstance> collection) {
        for (MobEffectInstance mobEffectInstance : collection) {
            if (!mobEffectInstance.isVisible() || mobEffectInstance.isAmbient()) continue;
            return false;
        }
        return true;
    }

    private void updateDirtyEffects() {
        if (this.effectsDirty) {
            this.updateInvisibilityStatus();
            this.updateGlowingStatus();
            this.effectsDirty = false;
        }
    }

    public void dealDefaultKnockback(DamageSource damageSource, float f, boolean bl) {
        double d = 0.0;
        double d2 = 0.0;
        Entity entity = damageSource.getDirectEntity();
        if (entity instanceof Projectile) {
            Projectile projectile = (Projectile)entity;
            entity = projectile.calculateHorizontalHurtKnockbackDirection(this, damageSource);
            d = -entity.leftDouble();
            d2 = -entity.rightDouble();
        } else if (damageSource.getSourcePosition() != null) {
            d = damageSource.getSourcePosition().x() - this.getX();
            d2 = damageSource.getSourcePosition().z() - this.getZ();
        }
        this.knockback(0.4f, d, d2, damageSource, f);
        if (!bl) {
            this.indicateDamage(d, d2);
        }
    }

    private void refreshDirtyAttributes() {
        Set set = this.getAttributes().getAttributesToUpdate();
        for (AttributeInstance attributeInstance : set) {
            this.onAttributeUpdated((Holder<Attribute>)attributeInstance.getAttribute());
        }
        set.clear();
    }

    public boolean removeEffect(Holder<MobEffect> holder) {
        return this.wrapMethod$zff000$fabric-entity-events-v1$allowRemoveEffect(holder, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)1, (String)"[net.minecraft.core.Holder]");
            return this.removeEffect$mixinextras$wrapped$445((Holder)objectArray[0]);
        });
    }

    private void playSecondaryHurtSound(DamageSource damageSource) {
        if (damageSource.is(DamageTypes.THORNS)) {
            SoundSource soundSource = this instanceof Player ? SoundSource.PLAYERS : SoundSource.HOSTILE;
            this.level().playSound(null, this.position().x, this.position().y, this.position().z, SoundEvents.THORNS_HIT, soundSource);
        }
    }

    public double getVisibilityPercent(Entity entity) {
        double d = 1.0;
        if (this.isDiscrete()) {
            d *= 0.8;
        }
        if (this.isInvisible()) {
            float f = this.getArmorCoverPercentage();
            if (f < 0.1f) {
                f = 0.1f;
            }
            d *= 0.7 * (double)f;
        }
        if (entity != null) {
            ItemStack itemStack = this.getItemBySlot(EquipmentSlot.HEAD);
            if (entity.is(EntityTypes.SKELETON) && itemStack.is(Items.SKELETON_SKULL) || entity.is(EntityTypes.ZOMBIE) && itemStack.is(Items.ZOMBIE_HEAD) || entity.is(EntityTypes.PIGLIN) && itemStack.is(Items.PIGLIN_HEAD) || entity.is(EntityTypes.PIGLIN_BRUTE) && itemStack.is(Items.PIGLIN_HEAD) || entity.is(EntityTypes.CREEPER) && itemStack.is(Items.CREEPER_HEAD)) {
                d *= 0.5;
            }
        }
        return d;
    }

    protected void onEffectsRemoved(Collection<MobEffectInstance> collection) {
        if (this.level().isClientSide()) {
            this.handler$zff000$fabric-entity-events-v1$afterRemoveEffect(collection, null);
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
        this.handler$zff000$fabric-entity-events-v1$afterRemoveEffect(collection, null);
    }

    public Map<Holder<MobEffect>, MobEffectInstance> getActiveEffectsMap() {
        return this.activeEffects;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.GENERIC_DEATH;
    }

    public float applyItemBlocking(ServerLevel serverLevel, DamageSource damageSource, float f) {
        double d;
        Object object;
        AbstractArrow abstractArrow;
        if (f <= 0.0f) {
            return 0.0f;
        }
        ItemStack itemStack = this.getItemBlockingWith();
        if (itemStack == null) {
            return 0.0f;
        }
        BlocksAttacks blocksAttacks = (BlocksAttacks)itemStack.get(DataComponents.BLOCKS_ATTACKS);
        if (blocksAttacks == null || blocksAttacks.bypassedBy().map(holderSet -> holderSet.contains(damageSource.typeHolder())).orElse(false).booleanValue()) {
            return 0.0f;
        }
        Entity entity = damageSource.getDirectEntity();
        if (entity instanceof AbstractArrow && (abstractArrow = (AbstractArrow)entity).getPierceLevel() > 0) {
            return 0.0f;
        }
        Vec3 vec3 = damageSource.getSourcePosition();
        if (vec3 != null) {
            Vec3 vec32 = this.calculateViewVector(0.0f, this.getYHeadRot());
            object = vec3.subtract(this.position());
            object = new Vec3(object.x, 0.0, object.z).normalize();
            d = Math.acos(object.dot(vec32));
        } else {
            d = 3.1415927410125732;
        }
        float f2 = blocksAttacks.resolveBlockedDamage(damageSource, f, d);
        blocksAttacks.hurtBlockingItem(this.level(), itemStack, this, this.getUsedItemHand(), f2);
        if (f2 > 0.0f && !damageSource.is(DamageTypeTags.IS_PROJECTILE) && (object = damageSource.getDirectEntity()) instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)object;
            this.blockUsingItem(serverLevel, livingEntity, damageSource, f);
        }
        return f2;
    }

    public void clearSleepingPos() {
        this.entityData.set(SLEEPING_POS_ID, Optional.empty());
    }

    public boolean isFallFlying() {
        return this.getSharedFlag(7);
    }

    public boolean removeAllEffects() {
        if (this.level().isClientSide()) {
            return false;
        }
        if (this.activeEffects.isEmpty()) {
            return false;
        }
        this.handler$zff000$fabric-entity-events-v1$beforeRemoveAllEffects(null);
        HashMap hashMap = Maps.newHashMap(this.activeEffects);
        Map<Holder<MobEffect>, MobEffectInstance> map = this.activeEffects;
        this.wrapOperation$zff000$fabric-entity-events-v1$allowRemoveAllEffects(map, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)1, (String)"[java.util.Map]");
            ((Map)objectArray[0]).clear();
            return null;
        });
        this.onEffectsRemoved(hashMap.values());
        return true;
    }

    public void forceAddEffect(MobEffectInstance mobEffectInstance, Entity entity) {
        boolean bl = this.canBeAffected(mobEffectInstance);
        this.handler$zff000$fabric-entity-events-v1$beforeForceAddEffect(mobEffectInstance, entity, null);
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

    private ItemEntity createItemStackToDrop(ItemStack itemStack, boolean bl, boolean bl2) {
        if (itemStack.isEmpty()) {
            return null;
        }
        double d = this.getEyeY() - (double)0.3f;
        ItemEntity itemEntity = new ItemEntity(this.level(), this.getX(), d, this.getZ(), itemStack);
        itemEntity.setPickUpDelay(40);
        if (bl2) {
            itemEntity.setThrower((Entity)this);
        }
        if (bl) {
            float f = this.random.nextFloat() * 0.5f;
            float f2 = this.random.nextFloat() * ((float)Math.PI * 2);
            itemEntity.setDeltaMovement((double)(-Mth.sin((double)f2) * f), (double)0.2f, (double)(Mth.cos((double)f2) * f));
        } else {
            float f = 0.3f;
            float f3 = Mth.sin((double)(this.getXRot() * ((float)Math.PI / 180)));
            float f4 = Mth.cos((double)(this.getXRot() * ((float)Math.PI / 180)));
            float f5 = Mth.sin((double)(this.getYRot() * ((float)Math.PI / 180)));
            float f6 = Mth.cos((double)(this.getYRot() * ((float)Math.PI / 180)));
            float f7 = this.random.nextFloat() * ((float)Math.PI * 2);
            float f8 = 0.02f * this.random.nextFloat();
            itemEntity.setDeltaMovement((double)(-f5 * f4 * 0.3f) + Math.cos(f7) * (double)f8, (double)(-f3 * 0.3f + 0.1f + (this.random.nextFloat() - this.random.nextFloat()) * 0.1f), (double)(f6 * f4 * 0.3f) + Math.sin(f7) * (double)f8);
        }
        return itemEntity;
    }

    protected void onAttributeUpdated(Holder<Attribute> holder) {
        Level level;
        if (holder.is(Attributes.MAX_HEALTH)) {
            float f = this.getMaxHealth();
            if (this.getHealth() > f) {
                this.setHealth(f);
            }
        } else if (holder.is(Attributes.MAX_ABSORPTION)) {
            float f = this.getMaxAbsorption();
            if (this.getAbsorptionAmount() > f) {
                this.setAbsorptionAmount(f);
            }
        } else if (holder.is(Attributes.SCALE)) {
            this.refreshDimensions();
        } else if (holder.is(Attributes.WAYPOINT_TRANSMIT_RANGE) && (level = this.level()) instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            level = serverLevel.getWaypointManager();
            if (this.attributes.getValue(holder) > 0.0) {
                level.trackWaypoint((WaypointTransmitter)this);
            } else {
                level.untrackWaypoint((WaypointTransmitter)this);
            }
        }
    }

    private boolean checkTotemDeathProtection(DamageSource damageSource) {
        if (damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        ItemStack itemStack = null;
        DeathProtection deathProtection = null;
        for (InteractionHand interactionHand : InteractionHand.values()) {
            ItemStack itemStack2 = this.getItemInHand(interactionHand);
            deathProtection = (DeathProtection)itemStack2.get(DataComponents.DEATH_PROTECTION);
            if (deathProtection == null) continue;
            itemStack = itemStack2.copy();
            itemStack2.shrink(1);
            break;
        }
        if (itemStack != null) {
            LivingEntity livingEntity = this;
            if (livingEntity instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer)livingEntity;
                serverPlayer.awardStat(Stats.ITEM_USED.get((Object)itemStack.getItem()));
                CriteriaTriggers.USED_TOTEM.trigger(serverPlayer, itemStack);
                itemStack.causeUseVibration(this, (Holder.Reference<GameEvent>)GameEvent.ITEM_INTERACT_FINISH);
            }
            this.setHealth(1.0f);
            deathProtection.applyEffects(itemStack, this);
            this.level().broadcastEntityEvent((Entity)this, (byte)35);
        }
        return deathProtection != null;
    }

    protected void playHurtSound(DamageSource damageSource) {
        this.makeSound(this.getHurtSound(damageSource));
    }

    protected void updateInvisibilityStatus() {
        if (this.activeEffects.isEmpty()) {
            this.removeEffectParticles();
            this.setInvisible(false);
            return;
        }
        this.setInvisible(this.hasEffect((Holder<MobEffect>)MobEffects.INVISIBILITY));
        this.updateSynchronizedMobEffectParticles();
    }

    public float getEffectBlendFactor(Holder<MobEffect> holder, float f) {
        MobEffectInstance mobEffectInstance = this.getEffect(holder);
        if (mobEffectInstance != null) {
            return mobEffectInstance.getBlendFactor(this, f);
        }
        return 0.0f;
    }

    public boolean canBeAffected(MobEffectInstance mobEffectInstance) {
        return this.wrapMethod$zff000$fabric-entity-events-v1$allowAddEffect(mobEffectInstance, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)1, (String)"[net.minecraft.world.effect.MobEffectInstance]");
            return this.canBeAffected$mixinextras$wrapped$443((MobEffectInstance)objectArray[0]);
        });
    }

    protected void onEffectUpdated(MobEffectInstance mobEffectInstance, boolean bl, Entity entity) {
        if (this.level().isClientSide()) {
            return;
        }
        this.effectsDirty = true;
        if (bl) {
            MobEffect mobEffect = (MobEffect)mobEffectInstance.getEffect().value();
            mobEffect.removeAttributeModifiers(this.getAttributes());
            mobEffect.addAttributeModifiers(this.getAttributes(), mobEffectInstance.getAmplifier());
            this.refreshDirtyAttributes();
        }
        this.sendEffectToPassengers(mobEffectInstance);
    }

    public void sendEffectToPassengers(MobEffectInstance mobEffectInstance) {
        for (Entity entity : this.getPassengers()) {
            if (!(entity instanceof ServerPlayer)) continue;
            ServerPlayer serverPlayer = (ServerPlayer)entity;
            serverPlayer.connection.send((Packet)new ClientboundUpdateMobEffectPacket(this.getId(), mobEffectInstance, false));
        }
    }

    private void updateGlowingStatus() {
        boolean bl = this.isCurrentlyGlowing();
        if (this.getSharedFlag(6) != bl) {
            this.setSharedFlag(6, bl);
        }
    }

    public final MobEffectInstance removeEffectNoUpdate(Holder<MobEffect> holder) {
        return this.activeEffects.remove(holder);
    }

    public float getArmorCoverPercentage() {
        int n = 0;
        int n2 = 0;
        for (EquipmentSlot equipmentSlot : EquipmentSlotGroup.ARMOR) {
            if (equipmentSlot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) continue;
            ItemStack itemStack = this.getItemBySlot(equipmentSlot);
            if (!itemStack.isEmpty()) {
                ++n2;
            }
            ++n;
        }
        return n > 0 ? (float)n2 / (float)n : 0.0f;
    }

    protected void actuallyHurt(ServerLevel serverLevel, DamageSource damageSource, float f) {
        Entity entity;
        if (this.isInvulnerableTo(serverLevel, damageSource)) {
            return;
        }
        f = this.getDamageAfterArmorAbsorb(damageSource, f);
        float f2 = f = this.getDamageAfterMagicAbsorb(damageSource, f);
        f = Math.max(f - this.getAbsorptionAmount(), 0.0f);
        this.setAbsorptionAmount(this.getAbsorptionAmount() - (f2 - f));
        float f3 = f2 - f;
        if (f3 > 0.0f && f3 < 3.4028235E37f && (entity = damageSource.getEntity()) instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)entity;
            serverPlayer.awardStat(Stats.DAMAGE_DEALT_ABSORBED, Math.round(f3 * 10.0f));
        }
        if (f == 0.0f) {
            return;
        }
        this.getCombatTracker().recordDamage(damageSource, f);
        this.setHealth(this.getHealth() - f);
        this.setAbsorptionAmount(this.getAbsorptionAmount() - f);
        this.gameEvent((Holder<GameEvent>)GameEvent.ENTITY_DAMAGE);
    }

    public boolean canBeSeenAsEnemy() {
        return !this.isInvulnerable() && this.canBeSeenByAnyone();
    }

    public final float getMaxAbsorption() {
        return (float)this.getAttributeValue((Holder<Attribute>)Attributes.MAX_ABSORPTION);
    }

    protected float getSoundVolume() {
        return 1.0f;
    }

    public boolean dropFromGiftLootTable(ServerLevel serverLevel, ResourceKey<LootTable> resourceKey, BiConsumer<ServerLevel, ItemStack> biConsumer) {
        return this.dropFromLootTable(serverLevel, resourceKey, builder -> builder.withParameter(LootContextParams.ORIGIN, (Object)this.position()).withParameter(LootContextParams.THIS_ENTITY, (Object)this).create(LootContextParamSets.GIFT), biConsumer);
    }

    public LivingEntity getKillCredit() {
        if (this.lastHurtByPlayer != null) {
            return (LivingEntity)this.lastHurtByPlayer.getEntity(this.level(), Player.class);
        }
        if (this.lastHurtByMob != null) {
            return (LivingEntity)this.lastHurtByMob.getEntity(this.level(), LivingEntity.class);
        }
        return null;
    }

    protected void dropEquipment(ServerLevel serverLevel) {
    }

    protected void createWitherRose(LivingEntity livingEntity) {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        boolean bl = false;
        if (livingEntity instanceof WitherBoss) {
            BlockPos blockPos;
            if (((Boolean)serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue()) {
                blockPos = this.blockPosition();
                BlockState blockState = Blocks.WITHER_ROSE.defaultBlockState();
                if (this.level().getBlockState(blockPos).isAir() && blockState.canSurvive((LevelReader)this.level(), blockPos)) {
                    this.level().setBlock(blockPos, blockState, 3);
                    bl = true;
                }
            }
            if (!bl) {
                blockPos = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), new ItemStack(Items.WITHER_ROSE));
                this.level().addFreshEntity((Entity)blockPos);
            }
        }
    }

    private SoundEvent getFallDamageSound(int n) {
        return n > 4 ? this.getFallSounds().big() : this.getFallSounds().small();
    }

    public Optional<BlockPos> getLastClimbablePos() {
        return this.lastClimbablePos;
    }

    private boolean trapdoorUsableAsLadder(BlockPos blockPos, BlockState blockState) {
        if (((Boolean)blockState.getValue((Property)TrapDoorBlock.OPEN)).booleanValue()) {
            BlockState blockState2 = this.level().getBlockState(blockPos.below());
            CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("trapdoorUsableAsLadder", true);
            this.handler$zba000$fabric-block-api-v1$allowTaggedBlocksForTrapdoorClimbing(blockPos, blockState, callbackInfoReturnable, blockState2);
            if (callbackInfoReturnable.isCancelled()) {
                return callbackInfoReturnable.getReturnValueZ();
            }
            return blockState2.is((Object)Blocks.LADDER) && blockState2.getValue((Property)LadderBlock.FACING) == blockState.getValue((Property)TrapDoorBlock.FACING);
        }
        return false;
    }

    protected void blockUsingItem(ServerLevel serverLevel, LivingEntity livingEntity, DamageSource damageSource, float f) {
        livingEntity.blockedByItem(this, damageSource, f);
    }

    public DamageSource getLastDamageSource() {
        if (this.level().getGameTime() - this.lastDamageStamp > 40L) {
            this.lastDamageSource = null;
        }
        return this.lastDamageSource;
    }

    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.GENERIC_HURT;
    }

    public float getVoicePitch() {
        if (this.isBaby()) {
            return (this.random.nextFloat() - this.random.nextFloat()) * 0.2f + 1.5f;
        }
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.2f + 1.0f;
    }

    public void stopUsingItem() {
        if (!this.level().isClientSide()) {
            boolean bl = this.isUsingItem();
            this.recentKineticEnemies = null;
            this.setLivingEntityFlag(1, false);
            if (bl) {
                this.useItem.causeUseVibration(this, (Holder.Reference<GameEvent>)GameEvent.ITEM_INTERACT_FINISH);
            }
        }
        this.useItem = ItemStack.EMPTY;
        this.useItemRemaining = 0;
    }

    public CombatTracker getCombatTracker() {
        return this.combatTracker;
    }

    protected float getKnockback(Entity entity, DamageSource damageSource) {
        float f = (float)this.getAttributeValue((Holder<Attribute>)Attributes.ATTACK_KNOCKBACK);
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            return EnchantmentHelper.modifyKnockback((ServerLevel)serverLevel, (ItemStack)this.getWeaponItem(), (Entity)entity, (DamageSource)damageSource, (float)f) / 2.0f;
        }
        return f / 2.0f;
    }

    public ItemStack getItemBlockingWith() {
        int n;
        if (!this.isUsingItem()) {
            return null;
        }
        BlocksAttacks blocksAttacks = (BlocksAttacks)this.useItem.get(DataComponents.BLOCKS_ATTACKS);
        if (blocksAttacks != null && (n = this.useItem.getItem().getUseDuration(this.useItem, this) - this.useItemRemaining) >= blocksAttacks.blockDelayTicks()) {
            return this.useItem;
        }
        return null;
    }

    public boolean wasExperienceConsumed() {
        return this.skipDropExperience;
    }

    public void indicateDamage(double d, double d2) {
    }

    protected void blockedByItem(LivingEntity livingEntity, DamageSource damageSource, float f) {
        livingEntity.knockback(0.5, livingEntity.getX() - this.getX(), livingEntity.getZ() - this.getZ(), damageSource, f);
    }

    protected void handleKillingBlow() {
        this.dead = true;
    }

    public void postPiercingAttack() {
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            EnchantmentHelper.doPostPiercingAttackEffects((ServerLevel)serverLevel, (LivingEntity)this);
        }
    }

    public boolean onClimbable() {
        if (this.isSpectator()) {
            return false;
        }
        BlockPos blockPos = this.blockPosition();
        BlockState blockState = this.getInBlockState();
        if (this.isFallFlying() && blockState.is(BlockTags.CAN_GLIDE_THROUGH)) {
            return false;
        }
        if (blockState.is(BlockTags.CLIMBABLE)) {
            this.lastClimbablePos = Optional.of(blockPos);
            return true;
        }
        if (blockState.getBlock() instanceof TrapDoorBlock && this.trapdoorUsableAsLadder(blockPos, blockState)) {
            this.lastClimbablePos = Optional.of(blockPos);
            return true;
        }
        return false;
    }

    protected void dropCustomDeathLoot(ServerLevel serverLevel, DamageSource damageSource, boolean bl) {
    }

    public void spawnItemParticles(ItemStack itemStack, int n) {
        if (itemStack.isEmpty()) {
            return;
        }
        ItemParticleOption itemParticleOption = new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack((ItemStack)itemStack));
        for (int i = 0; i < n; ++i) {
            Vec3 vec3 = new Vec3(((double)this.random.nextFloat() - 0.5) * 0.1, (double)this.random.nextFloat() * 0.1 + 0.1, 0.0);
            vec3 = vec3.xRot(-this.getXRot() * ((float)Math.PI / 180));
            vec3 = vec3.yRot(-this.getYRot() * ((float)Math.PI / 180));
            double d = (double)(-this.random.nextFloat()) * 0.6 - 0.3;
            Vec3 vec32 = new Vec3(((double)this.random.nextFloat() - 0.5) * 0.3, d, 0.6);
            vec32 = vec32.xRot(-this.getXRot() * ((float)Math.PI / 180));
            vec32 = vec32.yRot(-this.getYRot() * ((float)Math.PI / 180));
            vec32 = vec32.add(this.getX(), this.getEyeY(), this.getZ());
            this.level().addParticle((ParticleOptions)itemParticleOption, vec32.x, vec32.y, vec32.z, vec3.x, vec3.y + 0.05, vec3.z);
        }
    }

    protected void dropFromShearingLootTable(ServerLevel serverLevel, ResourceKey<LootTable> resourceKey, ItemInstance itemInstance, BiConsumer<ServerLevel, ItemStack> biConsumer) {
        this.dropFromLootTable(serverLevel, resourceKey, builder -> builder.withParameter(LootContextParams.ORIGIN, (Object)this.position()).withParameter(LootContextParams.THIS_ENTITY, (Object)this).withParameter(LootContextParams.TOOL, (Object)itemInstance).create(LootContextParamSets.SHEARING), biConsumer);
    }

    protected void dropAllDeathLoot(ServerLevel serverLevel, DamageSource damageSource) {
        boolean bl;
        boolean bl2 = bl = this.lastHurtByPlayerMemoryTime > 0;
        if (this.shouldDropLoot(serverLevel)) {
            this.dropFromLootTable(serverLevel, damageSource, bl);
            this.dropCustomDeathLoot(serverLevel, damageSource, bl);
        }
        this.dropEquipment(serverLevel);
        this.dropExperience(serverLevel, damageSource.getEntity());
    }

    public long getLootTableSeed() {
        return 0L;
    }

    public final int getArrowCount() {
        return (Integer)this.entityData.get(DATA_ARROW_COUNT_ID);
    }

    public final void setArrowCount(int n) {
        this.entityData.set(DATA_ARROW_COUNT_ID, (Object)n);
    }

    public boolean isInPostImpulseGraceTime() {
        return this.currentImpulseContextResetGraceTime > 0;
    }

    public final int getStingerCount() {
        return (Integer)this.entityData.get(DATA_STINGER_COUNT_ID);
    }

    public int getArmorValue() {
        return Mth.floor((double)this.getAttributeValue((Holder<Attribute>)Attributes.ARMOR));
    }

    private int getCurrentSwingDuration() {
        InteractionHand interactionHand = this.swingingArm != null ? this.swingingArm : InteractionHand.MAIN_HAND;
        ItemStack itemStack = this.getItemInHand(interactionHand);
        int n = itemStack.getSwingAnimation().duration();
        if (MobEffectUtil.hasDigSpeed((LivingEntity)this)) {
            int n2 = n - (1 + MobEffectUtil.getDigSpeedAmplification((LivingEntity)this));
            uC uC2 = (uC)_P.H(uC.class);
            UP uP = (UP)_P.H(UP.class);
            InteractionHand interactionHand2 = this.swingingArm != null ? this.swingingArm : InteractionHand.MAIN_HAND;
            ItemStack itemStack2 = this.getItemInHand(interactionHand2);
            OM oM = _P.q();
            return (uC2 == null || !uC2.L()) && uP != null && uP.L() && uP.C((Pg)new zd(itemStack2)) && oM != null ? (int)((float)n2 * oM.X().L()) : n2;
        }
        if (this.hasEffect((Holder<MobEffect>)MobEffects.MINING_FATIGUE)) {
            int n3 = n + (1 + this.getEffect((Holder<MobEffect>)MobEffects.MINING_FATIGUE).getAmplifier()) * 2;
            uC uC3 = (uC)_P.H(uC.class);
            UP uP = (UP)_P.H(UP.class);
            InteractionHand interactionHand3 = this.swingingArm != null ? this.swingingArm : InteractionHand.MAIN_HAND;
            ItemStack itemStack3 = this.getItemInHand(interactionHand3);
            OM oM = _P.q();
            return (uC3 == null || !uC3.L()) && uP != null && uP.L() && uP.C((Pg)new zd(itemStack3)) && oM != null ? (int)((float)n3 * oM.X().L()) : n3;
        }
        int n4 = n;
        uC uC4 = (uC)_P.H(uC.class);
        UP uP = (UP)_P.H(UP.class);
        InteractionHand interactionHand4 = this.swingingArm != null ? this.swingingArm : InteractionHand.MAIN_HAND;
        ItemStack itemStack4 = this.getItemInHand(interactionHand4);
        OM oM = _P.q();
        return (uC4 == null || !uC4.L()) && uP != null && uP.L() && uP.C((Pg)new zd(itemStack4)) && oM != null ? (int)((float)n4 * oM.X().L()) : n4;
    }

    protected int calculateFallDamage(double d, float f) {
        if (this.is(EntityTypeTags.FALL_DAMAGE_IMMUNE)) {
            return 0;
        }
        double d2 = this.calculateFallPower(d);
        return Mth.floor((double)(d2 * (double)f * this.getAttributeValue((Holder<Attribute>)Attributes.FALL_DAMAGE_MULTIPLIER)));
    }

    public final void setStingerCount(int n) {
        this.entityData.set(DATA_STINGER_COUNT_ID, (Object)n);
    }

    public void applyPostImpulseGraceTime(int n) {
        this.currentImpulseContextResetGraceTime = Math.max(this.currentImpulseContextResetGraceTime, n);
    }

    public boolean isLookingAtMe(LivingEntity livingEntity, double d, boolean bl, boolean bl2, double ... dArray) {
        Vec3 vec3 = livingEntity.getViewVector(1.0f).normalize();
        for (double d2 : dArray) {
            Vec3 vec32 = new Vec3(this.getX() - livingEntity.getX(), d2 - livingEntity.getEyeY(), this.getZ() - livingEntity.getZ());
            double d3 = vec32.length();
            vec32 = vec32.normalize();
            double d4 = vec3.dot(vec32);
            double d5 = bl ? d3 : 1.0;
            if (!(d4 > 1.0 - d / d5) || !livingEntity.hasLineOfSight(this, bl2 ? ClipContext.Block.VISUAL : ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, d2)) continue;
            return true;
        }
        return false;
    }

    public boolean hasLineOfSight(Entity entity, ClipContext.Block block, ClipContext.Fluid fluid, double d) {
        if (entity.level() != this.level()) {
            return false;
        }
        Vec3 vec3 = new Vec3(this.getX(), this.getEyeY(), this.getZ());
        Vec3 vec32 = new Vec3(entity.getX(), d, entity.getZ());
        if (vec32.distanceTo(vec3) > 128.0) {
            return false;
        }
        return this.level().clip(new ClipContext(vec3, vec32, block, fluid, (Entity)this)).getType() == HitResult.Type.MISS;
    }

    public boolean hasLineOfSight(Entity entity) {
        return this.hasLineOfSight(entity, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity.getEyeY());
    }

    protected final int getComfortableFallDistance(float f) {
        return Mth.floor((float)(f + 3.0f));
    }

    protected void playBlockFallSound() {
        if (this.isSilent()) {
            return;
        }
        int n = Mth.floor((double)this.getX());
        int n2 = Mth.floor((double)(this.getY() - (double)0.2f));
        int n3 = Mth.floor((double)this.getZ());
        BlockState blockState = this.level().getBlockState(new BlockPos(n, n2, n3));
        if (!blockState.isAir()) {
            SoundType soundType = blockState.getSoundType();
            this.playSound(soundType.getFallSound(), soundType.getVolume() * 0.5f, soundType.getPitch() * 0.75f);
        }
    }

    public void resetCurrentImpulseContext() {
        this.currentImpulseContextResetGraceTime = 0;
        this.currentImpulseImpactPos = null;
    }

    protected void doHurtEquipment(DamageSource damageSource, float f, EquipmentSlot ... equipmentSlotArray) {
        if (f <= 0.0f) {
            return;
        }
        int n = (int)Math.max(1.0f, f / 4.0f);
        for (EquipmentSlot equipmentSlot : equipmentSlotArray) {
            ItemStack itemStack = this.getItemBySlot(equipmentSlot);
            Equippable equippable = (Equippable)itemStack.get(DataComponents.EQUIPPABLE);
            if (equippable == null || !equippable.damageOnHurt() || !itemStack.isDamageableItem() || !itemStack.canBeHurtBy(damageSource)) continue;
            itemStack.hurtAndBreak(n, this, equipmentSlot);
        }
    }

    protected float getDamageAfterArmorAbsorb(DamageSource damageSource, float f) {
        if (!damageSource.is(DamageTypeTags.BYPASSES_ARMOR)) {
            this.hurtArmor(damageSource, f);
            f = CombatRules.getDamageAfterAbsorb((LivingEntity)this, (float)f, (DamageSource)damageSource, (float)this.getArmorValue(), (float)((float)this.getAttributeValue((Holder<Attribute>)Attributes.ARMOR_TOUGHNESS)));
        }
        return f;
    }

    protected float getDamageAfterMagicAbsorb(DamageSource damageSource, float f) {
        float f2;
        int n;
        int n2;
        float f3;
        float f4;
        float f5;
        if (damageSource.is(DamageTypeTags.BYPASSES_EFFECTS)) {
            return f;
        }
        if (this.hasEffect((Holder<MobEffect>)MobEffects.RESISTANCE) && !damageSource.is(DamageTypeTags.BYPASSES_RESISTANCE) && (f5 = (f4 = f) - (f = Math.max((f3 = f * (float)(n2 = 25 - (n = (this.getEffect((Holder<MobEffect>)MobEffects.RESISTANCE).getAmplifier() + 1) * 5))) / 25.0f, 0.0f))) > 0.0f && f5 < 3.4028235E37f) {
            LivingEntity livingEntity = this;
            if (livingEntity instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer)livingEntity;
                serverPlayer.awardStat(Stats.DAMAGE_RESISTED, Math.round(f5 * 10.0f));
            } else if (damageSource.getEntity() instanceof ServerPlayer) {
                ((ServerPlayer)damageSource.getEntity()).awardStat(Stats.DAMAGE_DEALT_RESISTED, Math.round(f5 * 10.0f));
            }
        }
        if (f <= 0.0f) {
            return 0.0f;
        }
        if (damageSource.is(DamageTypeTags.BYPASSES_ENCHANTMENTS)) {
            return f;
        }
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            f2 = EnchantmentHelper.getDamageProtection((ServerLevel)serverLevel, (LivingEntity)this, (DamageSource)damageSource);
        } else {
            f2 = 0.0f;
        }
        if (f2 > 0.0f) {
            f = CombatRules.getDamageAfterMagicAbsorb((float)f, (float)f2);
        }
        return f;
    }

    @Override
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
        this.handler$zeo000$fabric-entity-events-v1$beforeDamage(serverLevel, damageSource, f, callbackInfoReturnable);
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
        if (this.redirect$zeo000$fabric-entity-events-v1$beforeEntityKilled(livingEntity2 = this, serverLevel, damageSource, f)) {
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
        this.handler$zeo000$fabric-entity-events-v1$afterDamage(serverLevel, damageSource, f, null, f2, bl2);
        return bl;
    }

    @Override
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
            if (this.modifyExpressionValue$zcc000$fabric-content-registries-v0$customFluidDrowning(this.isEyeInFluid((TagKey<Fluid>)FluidTags.WATER)) && !object.getBlockState(BlockPos.containing((double)this.getX(), (double)this.getEyeY(), (double)this.getZ())).is((Object)Blocks.BUBBLE_COLUMN)) {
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

    @Override
    protected float getAirDrag() {
        return LivingEntity.computeModifiedFriction(this.omnidirectionalAirMover() ? 0.91f : 0.98f, (float)this.getAttributeValue((Holder<Attribute>)Attributes.AIR_DRAG_MODIFIER));
    }

    @Override
    public void stopRiding() {
        Entity entity = this.getVehicle();
        super.stopRiding();
        if (entity != null && entity != this.getVehicle() && !this.level().isClientSide()) {
            this.dismountVehicle(entity);
        }
    }

    @Override
    public boolean isPushable() {
        return this.isAlive() && !this.isSpectator() && !this.onClimbable();
    }

    @Override
    public float maxUpStep() {
        float f = (float)this.getAttributeValue((Holder<Attribute>)Attributes.STEP_HEIGHT);
        return this.getControllingPassenger() instanceof Player ? Math.max(f, 1.0f) : f;
    }

    public abstract HumanoidArm getMainArm();

    @Override
    public boolean isInWall() {
        return !this.isSleeping() && super.isInWall();
    }

    public boolean isBaby() {
        return false;
    }

    @Override
    public void lerpHeadTo(float f, int n) {
        this.lerpYHeadRot = f;
        this.lerpHeadSteps = n;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public void rideTick() {
        super.rideTick();
        this.resetFallDistance();
    }

    @Override
    public boolean canFreeze() {
        if (this.isSpectator()) {
            return false;
        }
        for (EquipmentSlot equipmentSlot : EquipmentSlotGroup.ARMOR) {
            if (!this.getItemBySlot(equipmentSlot).is(ItemTags.FREEZE_IMMUNE_WEARABLES)) continue;
            return false;
        }
        return super.canFreeze();
    }

    @Override
    public void onRemoval(Entity.RemovalReason removalReason) {
        super.onRemoval(removalReason);
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            serverLevel.getWaypointManager().untrackWaypoint((WaypointTransmitter)this);
        }
    }

    public void knockback(double d, double d2, double d3, DamageSource damageSource, float f, boolean bl) {
        if ((d *= 1.0 - this.getAttributeValue((Holder<Attribute>)Attributes.KNOCKBACK_RESISTANCE)) <= 0.0) {
            return;
        }
        this.needsSync = true;
        Vec3 vec3 = this.getDeltaMovement();
        while (d2 * d2 + d3 * d3 < (double)1.0E-5f) {
            d2 = (this.random.nextDouble() - this.random.nextDouble()) * 0.01;
            d3 = (this.random.nextDouble() - this.random.nextDouble()) * 0.01;
        }
        Vec3 vec32 = new Vec3(d2, 0.0, d3).normalize().scale(d);
        this.setDeltaMovement(vec3.x / 2.0 - vec32.x, this.onGround() ? Math.min(0.4, vec3.y / 2.0 + d) : vec3.y, vec3.z / 2.0 - vec32.z);
    }

    public void knockback(double d, double d2, double d3, DamageSource damageSource, float f) {
        this.knockback(d, d2, d3, damageSource, f, false);
    }

    public boolean isSleeping() {
        return this.getSleepingPos().isPresent();
    }

    protected void onChangedBlock(ServerLevel serverLevel, BlockPos blockPos) {
        EnchantmentHelper.runLocationChangedEffects((ServerLevel)serverLevel, (LivingEntity)this);
    }

    
    private boolean modifyExpressionValue$zcc000$fabric-content-registries-v0$customFluidDrowning(boolean bl) {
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

    
    private boolean modifyExpressionValue$zcc000$fabric-content-registries-v0$fixDoubleUpdateForCustomFluids(boolean bl) {
        if (bl) {
            return true;
        }
        return !((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids().isEmpty();
    }

    
    private BlockParticleOption modifyExpressionValue$zlo000$fabric-particles-v1$modifyBlockStateParticleOption(BlockParticleOption blockParticleOption, double d, boolean bl, BlockState blockState, BlockPos blockPos) {
        ((BlockParticleOptionExtension)blockParticleOption).fabric_setBlockPos(blockPos);
        return blockParticleOption;
    }

    public void onEquippedItemBroken(Item item, EquipmentSlot equipmentSlot) {
        this.level().broadcastEntityEvent((Entity)this, LivingEntity.entityEventForEquipmentBreak(equipmentSlot));
        this.stopLocationBasedEffects(this.getItemBySlot(equipmentSlot), equipmentSlot, this.attributes);
    }

    public DamageSource createDamageSource() {
        return this.damageSources().mobAttack(this);
    }

    public InteractionHand getUsedItemHand() {
        return ((Byte)this.entityData.get(DATA_LIVING_ENTITY_FLAGS) & 2) > 0 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    protected void resolveMobResponsibleForDamage(DamageSource damageSource) {
        Entity entity = damageSource.getEntity();
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)entity;
            if (!(damageSource.is(DamageTypeTags.NO_ANGER) || damageSource.is(DamageTypes.WIND_CHARGE) && this.is(EntityTypeTags.NO_ANGER_FROM_WIND_CHARGE))) {
                this.setLastHurtByMob(livingEntity);
            }
        }
    }

    public Map<Enchantment, Set<EnchantmentLocationBasedEffect>> activeLocationDependentEnchantments(EquipmentSlot equipmentSlot2) {
        return (Map)this.activeLocationDependentEnchantments.computeIfAbsent(equipmentSlot2, equipmentSlot -> new Reference2ObjectArrayMap());
    }

    protected void internalSetAbsorptionAmount(float f) {
        this.absorptionAmount = f;
    }

    public boolean dropFromEntityInteractLootTable(ServerLevel serverLevel, ResourceKey<LootTable> resourceKey, Entity entity, ItemInstance itemInstance, BiConsumer<ServerLevel, ItemStack> biConsumer) {
        return this.dropFromLootTable(serverLevel, resourceKey, builder -> builder.withParameter(LootContextParams.TARGET_ENTITY, (Object)this).withOptionalParameter(LootContextParams.INTERACTING_ENTITY, (Object)entity).withParameter(LootContextParams.TOOL, (Object)itemInstance).create(LootContextParamSets.ENTITY_INTERACT), biConsumer);
    }

    protected Player resolvePlayerResponsibleForDamage(DamageSource damageSource) {
        Wolf wolf;
        Entity entity = damageSource.getEntity();
        if (entity instanceof Player) {
            Player player = (Player)((Object)entity);
            this.setLastHurtByPlayer(player, 100);
        } else if (entity instanceof Wolf && (wolf = (Wolf)entity).isTame()) {
            if (wolf.getOwnerReference() != null) {
                this.setLastHurtByPlayer(wolf.getOwnerReference().getUUID(), 100);
            } else {
                this.lastHurtByPlayer = null;
                this.lastHurtByPlayerMemoryTime = 0;
            }
        }
        return EntityReference.getPlayer(this.lastHurtByPlayer, (Level)this.level());
    }

    private void updateSynchronizedMobEffectParticles() {
        List<ParticleOptions> list = this.activeEffects.values().stream().filter(MobEffectInstance::isVisible).map(MobEffectInstance::getParticleOptions).toList();
        this.entityData.set(DATA_EFFECT_PARTICLES, list);
        this.entityData.set(DATA_EFFECT_AMBIENCE_ID, (Object)LivingEntity.areAllEffectsAmbient(this.activeEffects.values()));
    }

    public Vec3 getFluidFallingAdjustedMovement(double d, boolean bl, Vec3 vec3) {
        if (d != 0.0 && !this.isSprinting()) {
            double d2 = bl && Math.abs(vec3.y - 0.005) >= 0.003 && Math.abs(vec3.y - d / 16.0) < 0.003 ? -0.003 : vec3.y - d / 16.0;
            return new Vec3(vec3.x, d2, vec3.z);
        }
        return vec3;
    }

    public void setIgnoreFallDamageFromCurrentImpulse(boolean bl, Vec3 vec3) {
        if (bl) {
            this.applyPostImpulseGraceTime(40);
            this.currentImpulseImpactPos = vec3;
        } else {
            this.currentImpulseContextResetGraceTime = 0;
        }
    }

    public boolean isSuppressingSlidingDownLadder() {
        return this.isShiftKeyDown();
    }

    private boolean canBeAffected$mixinextras$wrapped$443(MobEffectInstance mobEffectInstance) {
        if (this.is(EntityTypeTags.IMMUNE_TO_INFESTED)) {
            return !mobEffectInstance.is(MobEffects.INFESTED);
        }
        if (this.is(EntityTypeTags.IMMUNE_TO_OOZING)) {
            return !mobEffectInstance.is(MobEffects.OOZING);
        }
        if (this.is(EntityTypeTags.IGNORES_POISON_AND_REGEN)) {
            return !mobEffectInstance.is(MobEffects.REGENERATION) && !mobEffectInstance.is(MobEffects.POISON);
        }
        return true;
    }

    public boolean isIgnoringFallDamageFromCurrentImpulse() {
        return this.currentImpulseImpactPos != null;
    }

    protected boolean wouldNotSuffocateAtTargetPose(Pose pose) {
        AABB aABB = this.getDimensions(pose).makeBoundingBox(this.position());
        return this.level().noBlockCollision((Entity)this, aABB);
    }

    public void tryResetCurrentImpulseContext() {
        if (this.currentImpulseContextResetGraceTime == 0) {
            this.resetCurrentImpulseContext();
        }
    }

    private static byte entityEventForEquipmentBreak(EquipmentSlot equipmentSlot) {
        return switch (1.$SwitchMap$net$minecraft$world$entity$EquipmentSlot[equipmentSlot.ordinal()]) {
            default -> throw new MatchException(null, null);
            case 1 -> 47;
            case 2 -> 48;
            case 3 -> 49;
            case 4 -> 50;
            case 5 -> 52;
            case 6 -> 51;
            case 7 -> 65;
            case 8 -> 68;
        };
    }

    @VisibleForTesting
    public int getLastHurtByPlayerMemoryTime() {
        return this.lastHurtByPlayerMemoryTime;
    }

    public float getTicksSinceLastKineticHitFeedback(float f) {
        if (this.lastKineticHitFeedbackTime < 0L) {
            return 0.0f;
        }
        return (float)(this.level().getGameTime() - this.lastKineticHitFeedbackTime) + f;
    }

    private boolean removeEffect$mixinextras$wrapped$445(Holder holder) {
        this.handler$zff000$fabric-entity-events-v1$beforeRemoveEffect(holder, null);
        MobEffectInstance mobEffectInstance = this.removeEffectNoUpdate((Holder<MobEffect>)holder);
        if (mobEffectInstance != null) {
            this.onEffectsRemoved(List.of(mobEffectInstance));
            return true;
        }
        return false;
    }

    public float getSecondsToDisableBlocking() {
        ItemStack itemStack = this.getWeaponItem();
        Weapon weapon = (Weapon)itemStack.get(DataComponents.WEAPON);
        return weapon != null && itemStack == this.getActiveItem() ? weapon.disableBlockingForSeconds() : 0.0f;
    }

    private Vec3 handleRelativeFrictionAndCalculateMovement(Vec3 vec3, float f) {
        this.moveRelative(this.getFrictionInfluencedSpeed(f), vec3);
        this.setDeltaMovement(this.handleOnClimbable(this.getDeltaMovement()));
        this.move(MoverType.SELF, this.getDeltaMovement());
        Vec3 vec32 = this.getDeltaMovement();
        if ((this.horizontalCollision || this.jumping) && (this.onClimbable() || this.wasInPowderSnow && PowderSnowBlock.canEntityWalkOnPowderSnow((Entity)this))) {
            vec32 = new Vec3(vec32.x, 0.2, vec32.z);
        }
        return vec32;
    }

    protected float getMaxHeadRotationRelativeToBody() {
        return 50.0f;
    }
}