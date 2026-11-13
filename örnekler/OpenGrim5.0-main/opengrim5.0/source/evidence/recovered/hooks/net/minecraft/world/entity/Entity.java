 





















package net.minecraft.world.entity;

import a.J7;
import a.JB;
import a.JG;
import a.Li;
import a.P2;
import a.V3;
import a._P;
import a.su;
import a.u9;
import a.uE;
import a.uH;
import a.uM;
import a.ud;
import b.b;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalRefImpl;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleListIterator;
import it.unimi.dsi.fastutil.floats.FloatArraySet;
import it.unimi.dsi.fastutil.floats.FloatArrays;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.lang.invoke.LambdaMetafactory;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.registry.fluid.FluidBehavior;
import net.fabricmc.fabric.impl.attachment.AttachmentSerializingImpl;
import net.fabricmc.fabric.impl.attachment.AttachmentTypeImpl;
import net.fabricmc.fabric.impl.attachment.DataAccessorHandler;
import net.fabricmc.fabric.impl.attachment.sync.AttachmentChange;
import net.fabricmc.fabric.impl.attachment.sync.AttachmentSync;
import net.fabricmc.fabric.impl.attachment.sync.AttachmentTargetInfo;
import net.fabricmc.fabric.impl.content.registry.fluid.EntityFluidInteractionRegistryImpl;
import net.fabricmc.fabric.impl.debug.EntityDebugSubscriptionRegistryImpl;
import net.fabricmc.fabric.impl.particle.BlockParticleOptionExtension;
import net.fabricmc.fabric.impl.permission.EntityPermissionContext;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Position;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.TypedInstance;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.util.debug.DebugEntityBlockIntersection;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Nameable;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.HoneyBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.TeamColor;
import net.minecraft.world.waypoints.WaypointTransmitter;
import org.jetbrains.annotations.Contract;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public abstract class Entity
implements Nameable,
EntityAccess,
ScoreHolder,
SyncedDataHolder,
DataComponentGetter,
ItemOwner,
SlotProvider,
DebugValueSource,
TypedInstance<EntityType<?>> {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String TAG_ID = "id";
    public static final String TAG_UUID = "UUID";
    public static final String TAG_PASSENGERS = "Passengers";
    public static final String TAG_DATA = "data";
    public static final String TAG_POS = "Pos";
    public static final String TAG_MOTION = "Motion";
    public static final String TAG_ROTATION = "Rotation";
    public static final String TAG_PORTAL_COOLDOWN = "PortalCooldown";
    public static final String TAG_NO_GRAVITY = "NoGravity";
    public static final String TAG_AIR = "Air";
    public static final String TAG_ON_GROUND = "OnGround";
    public static final String TAG_FALL_DISTANCE = "fall_distance";
    public static final String TAG_FIRE = "Fire";
    public static final String TAG_SILENT = "Silent";
    public static final String TAG_GLOWING = "Glowing";
    public static final String TAG_INVULNERABLE = "Invulnerable";
    public static final String TAG_CUSTOM_NAME = "CustomName";
    public static final int INVALID_ENTITY_ID = 0;
    public static final int CONTENTS_SLOT_INDEX = 0;
    public static final int BOARDING_COOLDOWN = 60;
    public static final int TOTAL_AIR_SUPPLY = 300;
    public static final int MAX_ENTITY_TAG_COUNT = 1024;
    private static final Codec<List<String>> TAG_LIST_CODEC = Codec.STRING.sizeLimitedListOf(1024);
    public static final double DEFAULT_NAME_TAG_DISTANCE = 64.0;
    public static final double DEFAULT_BELOW_NAME_DISTANCE = 10.0;
    public static final double MAX_NAME_TAG_DISTANCE = 512.0;
    public static final float DELTA_AFFECTED_BY_BLOCKS_BELOW_0_2 = 0.2f;
    public static final double DELTA_AFFECTED_BY_BLOCKS_BELOW_0_5 = 0.500001;
    public static final double DELTA_AFFECTED_BY_BLOCKS_BELOW_1_0 = 0.999999;
    public static final int BASE_TICKS_REQUIRED_TO_FREEZE = 140;
    public static final int FREEZE_HURT_FREQUENCY = 40;
    public static final int BASE_SAFE_FALL_DISTANCE = 3;
    private static final AABB INITIAL_AABB = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    private static final double WATER_FLOW_SCALE = 0.014;
    private static final double LAVA_FAST_FLOW_SCALE = 0.007;
    private static final double LAVA_SLOW_FLOW_SCALE = 0.0023333333333333335;
    private static final int MAX_BLOCK_ITERATIONS_ALONG_TRAVEL_PER_TICK = 16;
    private static final double MAX_MOVEMENT_RESETTING_TRACE_DISTANCE = 8.0;
    private static double viewScale = 1.0;
    private final EntityType<?> type;
    private boolean requiresPrecisePosition;
    public int id = 0;
    public boolean blocksBuilding;
    private ImmutableList<Entity> passengers;
    protected int boardingCooldown;
    private Entity vehicle;
    private Level level;
    public double xo;
    public double yo;
    public double zo;
    private Vec3 position;
    private BlockPos blockPosition;
    private ChunkPos chunkPosition;
    private Vec3 deltaMovement;
    private float yRot;
    private float xRot;
    public float yRotO;
    public float xRotO;
    private AABB bb;
    private boolean onGround;
    public boolean horizontalCollision;
    public boolean verticalCollision;
    public boolean verticalCollisionBelow;
    public boolean minorHorizontalCollision;
    public boolean hurtMarked;
    public Vec3 stuckSpeedMultiplier;
    private RemovalReason removalReason;
    public static final float DEFAULT_BB_WIDTH = 0.6f;
    public static final float DEFAULT_BB_HEIGHT = 1.8f;
    public float moveDist;
    public float flyDist;
    public double fallDistance;
    private float nextStep = 1.0f;
    public double xOld;
    public double yOld;
    public double zOld;
    public boolean noPhysics;
    protected final RandomSource random;
    public int tickCount;
    private int remainingFireTicks;
    private final EntityFluidInteraction fluidInteraction;
    public boolean wasTouchingWater;
    public boolean wasEyeInWater;
    public int invulnerableTime;
    protected boolean firstTick;
    protected final SynchedEntityData entityData;
    public static EntityDataAccessor<Byte> DATA_SHARED_FLAGS_ID = SynchedEntityData.defineId(Entity.class, (EntityDataSerializer)EntityDataSerializers.BYTE);
    protected static final int FLAG_ONFIRE = 0;
    private static final int FLAG_SHIFT_KEY_DOWN = 1;
    private static final int FLAG_SPRINTING = 3;
    private static final int FLAG_SWIMMING = 4;
    private static final int FLAG_INVISIBLE = 5;
    protected static final int FLAG_GLOWING = 6;
    protected static final int FLAG_FALL_FLYING = 7;
    private static final EntityDataAccessor<Integer> DATA_AIR_SUPPLY_ID = SynchedEntityData.defineId(Entity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<Component>> DATA_CUSTOM_NAME = SynchedEntityData.defineId(Entity.class, (EntityDataSerializer)EntityDataSerializers.OPTIONAL_COMPONENT);
    private static final EntityDataAccessor<Boolean> DATA_CUSTOM_NAME_VISIBLE = SynchedEntityData.defineId(Entity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SILENT = SynchedEntityData.defineId(Entity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_NO_GRAVITY = SynchedEntityData.defineId(Entity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Pose> DATA_POSE = SynchedEntityData.defineId(Entity.class, (EntityDataSerializer)EntityDataSerializers.POSE);
    private static final EntityDataAccessor<Integer> DATA_TICKS_FROZEN = SynchedEntityData.defineId(Entity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private EntityInLevelCallback levelCallback;
    private final VecDeltaCodec packetPositionCodec;
    public boolean needsSync;
    public boolean syncPosition;
    public PortalProcessor portalProcess;
    private int portalCooldown;
    private boolean invulnerable;
    protected UUID uuid;
    protected String stringUUID;
    private boolean hasGlowingTag;
    private final Set<String> tags;
    private final double[] pistonDeltas;
    private long pistonDeltasGameTime;
    private EntityDimensions dimensions;
    private float eyeHeight;
    public boolean isInPowderSnow;
    public boolean wasInPowderSnow;
    public Optional<BlockPos> mainSupportingBlockPos;
    private boolean onGroundNoBlocks;
    private float crystalSoundIntensity;
    private int lastCrystalSoundPlayTick;
    private boolean hasVisualFire;
    private Vec3 lastKnownSpeed;
    private Vec3 lastKnownPosition;
    private BlockState inBlockState;
    public static final int MAX_MOVEMENTS_HANDELED_PER_TICK = 100;
    private final ArrayDeque<Movement> movementThisTick;
    private final List<Movement> finalMovementsThisTick;
    private final LongSet visitedBlocks;
    private final InsideBlockEffectApplier.StepBasedCollector insideEffectCollector;
    private CustomData customData;
    private final Set wasTouchingCustomFluid = new HashSet();
    private IdentityHashMap dataAttachments = null;
    private IdentityHashMap syncedAttachments = null;
    private Set deferredSyncedAttachments = null;
    private IdentityHashMap attachedChangedListeners = null;
    private EntitySpawnReason fabric_spawnReason = null;
    private boolean fabric_isLoadedFromDisk = false;
    private PermissionContext context;

    public Component getName() {
        Component component = this.getCustomName();
        if (component != null) {
            return Entity.removeAction(component);
        }
        return this.getTypeName();
    }

    public Entity(EntityType<?> entityType, Level level) {
        this.passengers = ImmutableList.of();
        this.deltaMovement = Vec3.ZERO;
        this.bb = INITIAL_AABB;
        this.stuckSpeedMultiplier = Vec3.ZERO;
        this.random = RandomSource.create();
        Set<TagKey> set = Set.of(FluidTags.WATER, FluidTags.LAVA);
        this.fluidInteraction = new EntityFluidInteraction(this.modify$zca000$fabric-content-registries-v0$addCustomTags(set));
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
        this.handler$zmg000$fabric-permission-api-v1$createPermissionContext(entityType, level, null);
    }

    public void remove(RemovalReason removalReason) {
        this.setRemoved(removalReason);
    }

    public <T> T get(DataComponentType<? extends T> dataComponentType) {
        if (dataComponentType == DataComponents.CUSTOM_NAME) {
            return Entity.castComponentValue(dataComponentType, this.getCustomName());
        }
        if (dataComponentType == DataComponents.CUSTOM_DATA) {
            return Entity.castComponentValue(dataComponentType, this.customData);
        }
        return (T)this.typeHolder().components().get(dataComponentType);
    }

    public boolean equals(Object object) {
        if (object instanceof Entity) {
            Entity entity = (Entity)object;
            return entity.getId() == this.getId();
        }
        return false;
    }

    public String toString() {
        String string;
        String string2 = string = this.level() == null ? "~NULL~" : this.level().toString();
        if (this.removalReason != null) {
            return String.format(Locale.ROOT, "%s['%s'/%d, l='%s', x=%.2f, y=%.2f, z=%.2f, removed=%s]", this.getClass().getSimpleName(), this.getPlainTextName(), this.id, string, this.getX(), this.getY(), this.getZ(), this.removalReason);
        }
        return String.format(Locale.ROOT, "%s['%s'/%d, l='%s', x=%.2f, y=%.2f, z=%.2f]", this.getClass().getSimpleName(), this.getPlainTextName(), this.id, string, this.getX(), this.getY(), this.getZ());
    }

    public int hashCode() {
        return this.getId();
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
            this.handler$zdb000$fabric-data-attachment-api-v1$readEntityAttachments(valueInput, null);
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

    public Vec3 position() {
        return this.position;
    }

    protected Component getTypeName() {
        return this.type.getDescription();
    }

    public boolean is(Entity entity) {
        return this == entity;
    }

    public boolean isAlive() {
        return !this.isRemoved();
    }

    public int getId() {
        if (this.id == 0) {
            throw new IllegalStateException("Tried to access entity ID before ID assignment");
        }
        return this.id;
    }

    public boolean save(ValueOutput valueOutput) {
        if (this.isPassenger()) {
            return false;
        }
        return this.saveAsPassenger(valueOutput);
    }

    public EntityType<?> getType() {
        return this.type;
    }

    public SlotAccess getSlot(int n) {
        return null;
    }

    public HitResult pick(double d, float f, boolean bl) {
        Vec3 vec3 = this.getEyePosition(f);
        Vec3 vec32 = this.getViewVector(f);
        Vec3 vec33 = vec3.add(vec32.x * d, vec32.y * d, vec32.z * d);
        return this.level().clip(new ClipContext(vec3, vec33, ClipContext.Block.OUTLINE, bl ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE, this));
    }

    private Vec3 collide(Vec3 vec3) {
        boolean bl;
        AABB aABB = this.getBoundingBox();
        List list = this.level().getEntityCollisions(this, aABB.expandTowards(vec3));
        Vec3 vec32 = vec3.lengthSqr() == 0.0 ? vec3 : Entity.collideBoundingBox(this, vec3, aABB, this.level(), (List<VoxelShape>)list);
        boolean bl2 = vec3.x != vec32.x;
        boolean bl3 = vec3.y != vec32.y;
        boolean bl4 = vec3.z != vec32.z;
        boolean bl5 = bl = bl3 && vec3.y < 0.0;
        if (this.maxUpStep() > 0.0f && (bl || this.onGround()) && (bl2 || bl4)) {
            float[] fArray;
            AABB aABB2 = bl ? aABB.move(0.0, vec32.y, 0.0) : aABB;
            AABB aABB3 = aABB2.expandTowards(vec3.x, (double)this.maxUpStep(), vec3.z);
            if (!bl) {
                aABB3 = aABB3.expandTowards(0.0, (double)-1.0E-5f, 0.0);
            }
            List<VoxelShape> list2 = Entity.collectCollidersIgnoringWorldBorder(this, this.level, (List<VoxelShape>)list, aABB3);
            float f = (float)vec32.y;
            for (float f2 : fArray = Entity.collectCandidateStepUpHeights(aABB2, list2, this.maxUpStep(), f)) {
                Vec3 vec33 = Entity.collideWithShapes(new Vec3(vec3.x, (double)f2, vec3.z), aABB2, list2);
                if (!(vec33.horizontalDistanceSqr() > vec32.horizontalDistanceSqr())) continue;
                double d = aABB.minY - aABB2.minY;
                return vec33.subtract(0.0, d, 0.0);
            }
        }
        return vec32;
    }

    public float rotate(Rotation rotation) {
        float f = Mth.wrapDegrees((float)this.getYRot());
        return switch (1.$SwitchMap$net$minecraft$world$level$block$Rotation[rotation.ordinal()]) {
            case 1 -> f + 180.0f;
            case 2 -> f + 270.0f;
            case 3 -> f + 90.0f;
            default -> f;
        };
    }

    public void move(MoverType moverType, Vec3 vec3) {
        MovementEmission movementEmission;
        boolean bl;
        BlockHitResult blockHitResult;
        Vec3 vec32;
        double d;
        if (this.noPhysics) {
            this.setPos(this.getX() + vec3.x, this.getY() + vec3.y, this.getZ() + vec3.z);
            this.horizontalCollision = false;
            this.verticalCollision = false;
            this.verticalCollisionBelow = false;
            this.minorHorizontalCollision = false;
            return;
        }
        if (moverType == MoverType.PISTON && (vec3 = this.limitPistonMovement(vec3)).equals((Object)Vec3.ZERO)) {
            return;
        }
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("move");
        if (this.stuckSpeedMultiplier.lengthSqr() > 1.0E-7) {
            if (moverType != MoverType.PISTON) {
                vec3 = vec3.multiply(this.stuckSpeedMultiplier);
            }
            this.stuckSpeedMultiplier = Vec3.ZERO;
            this.setDeltaMovement(Vec3.ZERO);
        }
        if ((d = (vec32 = this.collide(vec3 = this.maybeBackOffFromEdge(vec3, moverType))).lengthSqr()) > 1.0E-7 || vec3.lengthSqr() - d < 1.0E-7) {
            if (this.fallDistance != 0.0 && d >= 1.0) {
                double d2 = Math.min(vec32.length(), 8.0);
                Vec3 vec33 = this.position().add(vec32.normalize().scale(d2));
                blockHitResult = this.level().clip(new ClipContext(this.position(), vec33, ClipContext.Block.FALLDAMAGE_RESETTING, ClipContext.Fluid.WATER, this));
                if (blockHitResult.getType() != HitResult.Type.MISS) {
                    this.resetFallDistance();
                }
            }
            Vec3 vec34 = this.position();
            Vec3 vec35 = vec34.add(vec32);
            this.addMovementThisTick(new Movement(vec34, vec35, vec3));
            this.setPos(vec35);
        }
        profilerFiller.pop();
        profilerFiller.push("rest");
        boolean bl2 = !Mth.equal((double)vec3.x, (double)vec32.x);
        boolean bl3 = !Mth.equal((double)vec3.z, (double)vec32.z);
        this.horizontalCollision = bl2 || bl3;
        boolean bl4 = bl = Math.abs(vec3.y) > 0.0;
        if (bl || this.isLocalInstanceAuthoritative()) {
            this.verticalCollision = vec3.y != vec32.y;
            this.verticalCollisionBelow = this.verticalCollision && vec3.y < 0.0;
            this.setOnGroundWithMovement(this.verticalCollisionBelow, this.horizontalCollision, vec32);
        }
        this.minorHorizontalCollision = this.horizontalCollision ? this.isHorizontalCollisionMinor(vec32) : false;
        blockHitResult = this.getOnPosLegacy();
        BlockState blockState = this.level().getBlockState((BlockPos)blockHitResult);
        if (this.isLocalInstanceAuthoritative()) {
            this.checkFallDamage(vec32.y, this.onGround(), blockState, (BlockPos)blockHitResult);
        }
        if (this.isRemoved()) {
            profilerFiller.pop();
            return;
        }
        if (this.canSimulateMovement() && (bl && this.verticalCollision || this.horizontalCollision)) {
            this.restituteMovementAfterCollisions(blockState, bl2, bl3, vec32);
        }
        if ((!this.level().isClientSide() || this.isLocalInstanceAuthoritative()) && (movementEmission = this.getMovementEmission()).emitsAnything() && !this.isPassenger()) {
            this.applyMovementEmissionAndPlaySound(movementEmission, vec32, (BlockPos)blockHitResult, blockState);
        }
        float f = this.getBlockSpeedFactor();
        this.setDeltaMovement(this.getDeltaMovement().multiply((double)f, 1.0, (double)f));
        profilerFiller.pop();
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

    public void push(double d, double d2, double d3) {
        if (Double.isFinite(d) && Double.isFinite(d2) && Double.isFinite(d3)) {
            this.setDeltaMovement(this.getDeltaMovement().add(d, d2, d3));
            this.needsSync = true;
        }
    }

    public void push(Vec3 vec3) {
        if (vec3.isFinite()) {
            this.push(vec3.x, vec3.y, vec3.z);
        }
    }

    public Level level() {
        return this.level;
    }

    public Component getDisplayName() {
        return PlayerTeam.formatNameForTeam((Team)this.getTeam(), (Component)this.getName()).withStyle(style -> style.withHoverEvent(this.createHoverEvent()).withInsertion(this.getStringUUID()));
    }

    public void kill(ServerLevel serverLevel) {
        this.remove(RemovalReason.KILLED);
        this.gameEvent((Holder<GameEvent>)GameEvent.ENTITY_DIE);
    }

    public final Vec3 getPosition(float f) {
        double d = Mth.lerp((double)f, (double)this.xo, (double)this.getX());
        double d2 = Mth.lerp((double)f, (double)this.yo, (double)this.getY());
        double d3 = Mth.lerp((double)f, (double)this.zo, (double)this.getZ());
        return new Vec3(d, d2, d3);
    }

    public boolean isSupportedBy(BlockPos blockPos) {
        return this.mainSupportingBlockPos.isPresent() && this.mainSupportingBlockPos.get().equals((Object)blockPos);
    }

    public void tick() {
        this.baseTick();
    }

    protected void setLevel(Level level) {
        this.level = level;
    }

    public double getY(double d) {
        return this.position.y + (double)this.getBbHeight() * d;
    }

    public final double getY() {
        return this.position.y;
    }

    public EntityDimensions getDimensions(Pose pose) {
        return this.type.getDimensions();
    }

    public void setId(int n) {
        this.handler$zdb000$fabric-data-attachment-api-v1$setId(n, null);
        this.id = n;
    }

    public final void discard() {
        this.remove(RemovalReason.DISCARDED);
    }

    public void setInvisible(boolean bl) {
        this.setSharedFlag(5, bl);
    }

    public final boolean isRemoved() {
        return this.removalReason != null;
    }

    
    private boolean modifyReturnValue$zca000$fabric-content-registries-v0$checkForCustomFluids(boolean bl) {
        return bl || !this.wasTouchingCustomFluid.isEmpty();
    }

    
    private void handler$zmg000$fabric-permission-api-v1$createPermissionContext(EntityType entityType, Level level, CallbackInfo callbackInfo) {
        this.context = new EntityPermissionContext(this);
    }

    public <T> void setComponent(DataComponentType<T> dataComponentType, T t) {
        this.applyImplicitComponent(dataComponentType, t);
    }

    public void setUUID(UUID uUID) {
        this.uuid = uUID;
        this.stringUUID = this.uuid.toString();
    }

    public RandomSource getRandom() {
        return this.random;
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
            return this.wrapOperation$zen000$fabric-entity-events-v1$afterDimensionChanged(entity, serverLevel2, (ServerLevel)level2, teleportTransition2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)4, (String)"[net.minecraft.world.entity.Entity, net.minecraft.server.level.ServerLevel, net.minecraft.server.level.ServerLevel, net.minecraft.world.level.portal.TeleportTransition]");
                Object[] objectArray2 = objectArray;
                return ((Entity)objectArray[0]).teleportCrossDimension((ServerLevel)objectArray2[1], (ServerLevel)objectArray2[2], (TeleportTransition)objectArray2[3]);
            });
        }
        return this.teleportSameDimension(serverLevel, teleportTransition);
    }

    public boolean removeTag(String string) {
        return this.tags.remove(string);
    }

    public RegistryAccess registryAccess() {
        return this.level().registryAccess();
    }

    
    private BlockParticleOption modifyExpressionValue$zln000$fabric-particles-v1$modifyBlockStateParticleOption(BlockParticleOption blockParticleOption, BlockPos blockPos) {
        ((BlockParticleOptionExtension)blockParticleOption).fabric_setBlockPos(blockPos);
        return blockParticleOption;
    }

    
    private boolean modifyReturnValue$zca000$fabric-content-registries-v0$preventParticlesInFluids(boolean bl) {
        if (!bl) {
            return false;
        }
        return this.wasTouchingCustomFluid.isEmpty();
    }

    
    private boolean wrapOperation$zca000$fabric-content-registries-v0$checkIfStandingInSwimmableFluid(FluidState fluidState, TagKey tagKey, Operation operation, LocalRef localRef) {
        if (((Boolean)operation.call(new Object[]{fluidState, tagKey})).booleanValue()) {
            return true;
        }
        for (TagKey tagKey2 : (Set)localRef.get()) {
            if (!fluidState.is(tagKey2)) continue;
            return true;
        }
        return false;
    }

    
    private boolean modifyExpressionValue$zca000$fabric-content-registries-v0$checkIfUnderSwimmableFluid(boolean bl, LocalRef localRef) {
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

    
    private boolean modifyReturnValue$zca000$fabric-content-registries-v0$handleCustomFluidInteractionUpdates(boolean bl) {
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

    
    private boolean modifyExpressionValue$zca000$fabric-content-registries-v0$checkCustomFluids(boolean bl) {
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

    
    private boolean modifyExpressionValue$zca000$fabric-content-registries-v0$checkIfInSwimmableFluid(boolean bl) {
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

    public void lookAt(EntityAnchorArgument.Anchor anchor, Vec3 vec3) {
        Vec3 vec32 = anchor.apply(this);
        double d = vec3.x - vec32.x;
        double d2 = vec3.y - vec32.y;
        double d3 = vec3.z - vec32.z;
        double d4 = Math.sqrt(d * d + d3 * d3);
        this.setXRot(Mth.wrapDegrees((float)((float)(-(Mth.atan2((double)d2, (double)d4) * 57.2957763671875)))));
        this.setYRot(Mth.wrapDegrees((float)((float)(Mth.atan2((double)d3, (double)d) * 57.2957763671875) - 90.0f)));
        this.setYHeadRot(this.getYRot());
        this.xRotO = this.getXRot();
        this.yRotO = this.getYRot();
    }

    public final double getZ() {
        return this.position.z;
    }

    public double getZ(double d) {
        return this.position.z + (double)this.getBbWidth() * d;
    }

    public double getX(double d) {
        return this.position.x + (double)this.getBbWidth() * d;
    }

    public final double getX() {
        return this.position.x;
    }

    
    private void handler$zdb000$fabric-data-attachment-api-v1$writeEntityAttachments(ValueOutput valueOutput, CallbackInfo callbackInfo) {
        this.fabric_writeAttachmentsToNbt(valueOutput);
    }

    
    private void handler$zdb000$fabric-data-attachment-api-v1$readEntityAttachments(ValueInput valueInput, CallbackInfo callbackInfo) {
        this.fabric_readAttachmentsFromNbt(valueInput);
    }

    
    private Entity wrapOperation$zen000$fabric-entity-events-v1$afterDimensionChanged(Entity entity, ServerLevel serverLevel, ServerLevel serverLevel2, TeleportTransition teleportTransition, Operation operation) {
        Entity entity2 = (Entity)operation.call(new Object[]{entity, serverLevel, serverLevel2, teleportTransition});
        if (entity2 != null) {
            ((ServerEntityLevelChangeEvents.AfterEntityChange)ServerEntityLevelChangeEvents.AFTER_ENTITY_CHANGE_LEVEL.invoker()).afterChangeLevel(this, entity2, (ServerLevel)this.level, (ServerLevel)entity2.level());
        }
        return entity2;
    }

    private boolean shouldPlayAmethystStepSound(BlockState blockState) {
        return blockState.is(BlockTags.CRYSTAL_SOUND_BLOCKS) && this.tickCount >= this.lastCrystalSoundPlayTick + 20;
    }

    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions entityDimensions, float f) {
        return Entity.getDefaultPassengerAttachmentPoint(this, entity, entityDimensions.attachments());
    }

    private Stream<Entity> getIndirectPassengersStream() {
        return this.passengers.stream().flatMap(Entity::getSelfAndPassengers);
    }

    protected static Vec3 getDefaultPassengerAttachmentPoint(Entity entity, Entity entity2, EntityAttachments entityAttachments) {
        int n = entity.getPassengers().indexOf(entity2);
        return entityAttachments.getClamped(EntityAttachment.PASSENGER, n, entity.yRot);
    }

    public boolean shearOffAllLeashConnections(Player player) {
        Level level;
        boolean bl = this.dropAllLeashConnections(player);
        if (bl && (level = this.level()) instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.SHEARS_SNIP, player != null ? player.getSoundSource() : this.getSoundSource());
        }
        return bl;
    }

    protected SoundEvent getSwimHighSpeedSplashSound() {
        return SoundEvents.GENERIC_SPLASH;
    }

    public void checkFallDistanceAccumulation() {
        if (this.getDeltaMovement().y() > -0.5 && this.fallDistance > 1.0) {
            this.fallDistance = 1.0;
        }
    }

    public boolean isInvulnerableToPiercingWeapon() {
        return this.isInvulnerable();
    }

    protected BlockPos getPrimaryStepSoundBlockPos(BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.above();
        BlockState blockState = this.level().getBlockState(blockPos2);
        if (blockState.is(BlockTags.INSIDE_STEP_SOUND_BLOCKS) || blockState.is(BlockTags.COMBINATION_STEP_SOUND_BLOCKS)) {
            return blockPos2;
        }
        return blockPos;
    }

    @Deprecated
    public float getLightLevelDependentMagicValue() {
        if (this.level().hasChunkAt(this.getBlockX(), this.getBlockZ())) {
            return this.level().getLightLevelDependentMagicValue(BlockPos.containing((double)this.getX(), (double)this.getEyeY(), (double)this.getZ()));
        }
        return 0.0f;
    }

    public void updateDynamicGameEventListener(BiConsumer<DynamicGameEventListener<?>, ServerLevel> biConsumer) {
    }

    public boolean collidedWithShapeMovingFrom(Vec3 vec3, Vec3 vec32, List<AABB> list) {
        AABB aABB = this.makeBoundingBox(vec3);
        Vec3 vec33 = vec32.subtract(vec3);
        return aABB.collidedAlongVector(vec33, list);
    }

    public boolean fabric_hasPersistentAttachments() {
        return AttachmentSerializingImpl.hasPersistentAttachments((IdentityHashMap)this.dataAttachments);
    }

    public boolean fudgePositionAfterSizeChange(EntityDimensions entityDimensions) {
        VoxelShape voxelShape;
        Optional optional;
        double d;
        double d2;
        EntityDimensions entityDimensions2 = this.getDimensions(this.getPose());
        Vec3 vec3 = this.position().add(0.0, (double)entityDimensions.height() / 2.0, 0.0);
        VoxelShape voxelShape2 = Shapes.create((AABB)AABB.ofSize((Vec3)vec3, (double)(d2 = (double)Math.max(0.0f, entityDimensions2.width() - entityDimensions.width()) + 1.0E-6), (double)(d = (double)Math.max(0.0f, entityDimensions2.height() - entityDimensions.height()) + 1.0E-6), (double)d2));
        Optional optional2 = this.level.findFreePosition(this, voxelShape2, vec3, (double)entityDimensions2.width(), (double)entityDimensions2.height(), (double)entityDimensions2.width());
        if (optional2.isPresent()) {
            this.setPos(((Vec3)optional2.get()).add(0.0, (double)(-entityDimensions2.height()) / 2.0, 0.0));
            return true;
        }
        if (entityDimensions2.width() > entityDimensions.width() && entityDimensions2.height() > entityDimensions.height() && (optional = this.level.findFreePosition(this, voxelShape = Shapes.create((AABB)AABB.ofSize((Vec3)vec3, (double)d2, (double)1.0E-6, (double)d2)), vec3, (double)entityDimensions2.width(), (double)entityDimensions.height(), (double)entityDimensions2.width())).isPresent()) {
            this.setPos(((Vec3)optional.get()).add(0.0, (double)(-entityDimensions.height()) / 2.0 + 1.0E-6, 0.0));
            return true;
        }
        return false;
    }

    protected static Vec3 getCollisionHorizontalEscapeVector(double d, double d2, float f) {
        double d3 = (d + d2 + (double)1.0E-5f) / 2.0;
        float f2 = -Mth.sin((double)(f * ((float)Math.PI / 180)));
        float f3 = Mth.cos((double)(f * ((float)Math.PI / 180)));
        float f4 = Math.max(Math.abs(f2), Math.abs(f3));
        return new Vec3((double)f2 * d3 / (double)f4, 0.0, (double)f3 * d3 / (double)f4);
    }

    protected void lerpPositionAndRotationStep(int n, double d, double d2, double d3, double d4, double d5) {
        double d6 = 1.0 / (double)n;
        double d7 = Mth.lerp((double)d6, (double)this.getX(), (double)d);
        double d8 = Mth.lerp((double)d6, (double)this.getY(), (double)d2);
        double d9 = Mth.lerp((double)d6, (double)this.getZ(), (double)d3);
        float f = (float)Mth.rotLerp((double)d6, (double)this.getYRot(), (double)d4);
        float f2 = (float)Mth.lerp((double)d6, (double)this.getXRot(), (double)d5);
        this.setPos(d7, d8, d9);
        this.setRot(f, f2);
    }

    public CommandSourceStack createCommandSourceStackForNameResolution(ServerLevel serverLevel) {
        return new CommandSourceStack(CommandSource.NULL, this.position(), this.getRotationVector(), serverLevel, PermissionSet.NO_PERMISSIONS, this.getPlainTextName(), this.getDisplayName(), serverLevel.getServer(), this);
    }

    protected AABB modifyPassengerFluidInteractionBox(AABB aABB) {
        return aABB;
    }

    public Set fabric_api$getTouchedCustomFluids() {
        return this.wasTouchingCustomFluid;
    }

    public Vec3 getDismountLocationForPassenger(LivingEntity livingEntity) {
        return new Vec3(this.getX(), this.getBoundingBox().maxY, this.getZ());
    }

    public void fabric_computeInitialSyncChanges(ServerPlayer serverPlayer, Consumer consumer) {
        if (this.syncedAttachments == null) {
            return;
        }
        for (Map.Entry entry : this.syncedAttachments.entrySet()) {
            if (!((AttachmentTypeImpl)entry.getKey()).syncPredicate().test((Object)this, (Object)serverPlayer)) continue;
            consumer.accept((AttachmentChange)entry.getValue());
        }
    }

    public void fabric_readAttachmentsFromNbt(ValueInput valueInput) {
        if (DataAccessorHandler.APPLYING_DATA_CHANGE.isBound()) {
            return;
        }
        IdentityHashMap identityHashMap = AttachmentSerializingImpl.deserializeAttachmentData((ValueInput)valueInput);
        if (identityHashMap == null) {
            return;
        }
        this.dataAttachments = identityHashMap;
        if (this.fabric_shouldTryToSync() && this.dataAttachments != null) {
            this.dataAttachments.forEach((attachmentType, object) -> {
                if (attachmentType.isSynced()) {
                    this.acknowledgeSynced((AttachmentType)attachmentType, object);
                }
            });
            this.fabric_clearDeferredSyncChanges();
        }
    }

    protected void removeAfterChangingDimensions() {
        Entity entity;
        Leashable leashable;
        this.setRemoved(RemovalReason.CHANGED_DIMENSION);
        Entity entity2 = this;
        if (entity2 instanceof Leashable) {
            leashable = (Leashable)entity2;
            leashable.removeLeash();
        }
        if ((entity = this) instanceof WaypointTransmitter) {
            leashable = (WaypointTransmitter)entity;
            entity = this.level;
            if (entity instanceof ServerLevel) {
                entity2 = (ServerLevel)entity;
                entity2.getWaypointManager().untrackWaypoint((WaypointTransmitter)leashable);
            }
        }
    }

    private TeleportTransition calculatePassengerTransition(TeleportTransition teleportTransition, Entity entity) {
        float f = teleportTransition.yRot() + (teleportTransition.relatives().contains(Relative.Y_ROT) ? 0.0f : entity.getYRot() - this.getYRot());
        float f2 = teleportTransition.xRot() + (teleportTransition.relatives().contains(Relative.X_ROT) ? 0.0f : entity.getXRot() - this.getXRot());
        Vec3 vec3 = entity.position().subtract(this.position());
        Vec3 vec32 = teleportTransition.position().add(teleportTransition.relatives().contains(Relative.X) ? 0.0 : vec3.x(), teleportTransition.relatives().contains(Relative.Y) ? 0.0 : vec3.y(), teleportTransition.relatives().contains(Relative.Z) ? 0.0 : vec3.z());
        return teleportTransition.withPosition(vec32).withRotation(f, f2).transitionAsPassenger();
    }

    public float getVisualRotationYInDegrees() {
        return this.getYRot();
    }

    public void fabric_sendAndClearDeferredSyncChanges(List list) {
        if (this.syncedAttachments == null || this.deferredSyncedAttachments == null || this.deferredSyncedAttachments.isEmpty()) {
            return;
        }
        List<AttachmentChange> list2 = this.deferredSyncedAttachments.stream().map(attachmentType -> {
            AttachmentChange attachmentChange = (AttachmentChange)this.syncedAttachments.get(attachmentType);
            if (attachmentChange == null) {
                attachmentChange = new AttachmentChange(this.fabric_getSyncTargetInfo(), attachmentType, null);
            }
            return attachmentChange;
        }).toList();
        for (ServerPlayer serverPlayer : list) {
            ArrayList<AttachmentChange> arrayList = new ArrayList<AttachmentChange>();
            for (AttachmentChange attachmentChange : list2) {
                if (!((AttachmentTypeImpl)attachmentChange.type()).syncPredicate().test((Object)this, (Object)serverPlayer)) continue;
                arrayList.add(attachmentChange);
            }
            if (arrayList.isEmpty()) continue;
            AttachmentSync.trySync(arrayList, (ServerPlayer)serverPlayer);
        }
        this.deferredSyncedAttachments.clear();
    }

    private void sendTeleportTransitionToRidingPlayers(TeleportTransition teleportTransition) {
        LivingEntity livingEntity = this.getControllingPassenger();
        for (Entity entity : this.getIndirectPassengers()) {
            if (!(entity instanceof ServerPlayer)) continue;
            ServerPlayer serverPlayer = (ServerPlayer)entity;
            if (livingEntity != null && serverPlayer.getId() == livingEntity.getId()) {
                serverPlayer.connection.send((Packet)ClientboundTeleportEntityPacket.teleport((int)this.getId(), (PositionMoveRotation)PositionMoveRotation.of((TeleportTransition)teleportTransition), (Set)teleportTransition.relatives(), (boolean)this.onGround));
                continue;
            }
            serverPlayer.connection.send((Packet)ClientboundTeleportEntityPacket.teleport((int)this.getId(), (PositionMoveRotation)PositionMoveRotation.of((Entity)this), Set.of(), (boolean)this.onGround));
        }
    }

    public final void applyComponentsFromItemStack(ItemStack itemStack) {
        this.applyImplicitComponents((DataComponentGetter)itemStack.getComponents());
    }

    public boolean hasExactlyOnePlayerPassenger() {
        return this.countPlayerPassengers() == 1;
    }

    public void fabric_clearDeferredSyncChanges() {
        if (this.deferredSyncedAttachments != null) {
            this.deferredSyncedAttachments.clear();
        }
    }

    protected <T> boolean applyImplicitComponentIfPresent(DataComponentGetter dataComponentGetter, DataComponentType<T> dataComponentType) {
        Object object = dataComponentGetter.get(dataComponentType);
        if (object != null) {
            return this.applyImplicitComponent(dataComponentType, object);
        }
        return false;
    }

    public void fabric_writeAttachmentsToNbt(ValueOutput valueOutput) {
        AttachmentSerializingImpl.serializeAttachmentData((ValueOutput)valueOutput, (IdentityHashMap)this.dataAttachments);
    }

    public float getBlockExplosionResistance(Explosion explosion, BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, FluidState fluidState, float f) {
        return f;
    }

    public int getRemainingFireTicks() {
        return this.remainingFireTicks;
    }

    public final void igniteForSeconds(float f) {
        this.igniteForTicks(Mth.floor((float)(f * 20.0f)));
    }

    public final AABB getBoundingBox() {
        return this.bb;
    }

    public void teleportRelative(double d, double d2, double d3) {
        this.teleportTo(this.getX() + d, this.getY() + d2, this.getZ() + d3);
    }

    public void setRemainingFireTicks(int n) {
        this.remainingFireTicks = n;
    }

    public DamageSources damageSources() {
        return this.level().damageSources();
    }

    public boolean causeFallDamage(double d, float f, DamageSource damageSource) {
        if (this.is(EntityTypeTags.FALL_DAMAGE_IMMUNE)) {
            return false;
        }
        this.propagateFallToPassengers(d, f, damageSource);
        return false;
    }

    public Optional<ResourceKey<LootTable>> getLootTable() {
        return this.type.getDefaultLootTable();
    }

    public void onExplosionHit(Entity entity) {
    }

    public double distanceToSqr(Entity entity) {
        return this.distanceToSqr(entity.position());
    }

    public double distanceToSqr(double d, double d2, double d3) {
        double d4 = this.getX() - d;
        double d5 = this.getY() - d2;
        double d6 = this.getZ() - d3;
        return d4 * d4 + d5 * d5 + d6 * d6;
    }

    public double distanceToSqr(Vec3 vec3) {
        double d = this.getX() - vec3.x;
        double d2 = this.getY() - vec3.y;
        double d3 = this.getZ() - vec3.z;
        return d * d + d2 * d2 + d3 * d3;
    }

    public float getViewYRot(float f) {
        return this.getYRot(f);
    }

    public float getViewXRot(float f) {
        return this.getXRot(f);
    }

    
    private void handler$zef000$fabric-debug-api-v1$addDebugValues(ServerLevel serverLevel, DebugValueSource.Registration registration, CallbackInfo callbackInfo) {
        EntityDebugSubscriptionRegistryImpl.addDebugValues((Object)this, (DebugValueSource.Registration)registration);
    }

    private Set modify$zca000$fabric-content-registries-v0$addCustomTags(Set set) {
        HashSet hashSet = new HashSet(set);
        hashSet.addAll(EntityFluidInteractionRegistryImpl.getTrackedFluids());
        return hashSet;
    }

    
    private void handler$zdb000$fabric-data-attachment-api-v1$setId(int n, CallbackInfo callbackInfo) {
        AttachmentTargetInfo.EntityTarget entityTarget = new AttachmentTargetInfo.EntityTarget(this.id);
        AttachmentTargetInfo.EntityTarget entityTarget2 = new AttachmentTargetInfo.EntityTarget(n);
        this.fabric_updateSyncTarget((AttachmentTargetInfo)entityTarget, (AttachmentTargetInfo)entityTarget2);
    }

    public BlockPos blockPosition() {
        return this.blockPosition;
    }

    public final boolean hasGlowingTag() {
        return this.hasGlowingTag;
    }

    public int getMaxAirSupply() {
        return 300;
    }

    protected abstract void defineSynchedData(SynchedEntityData.Builder var1);

    public ChunkPos chunkPosition() {
        return this.chunkPosition;
    }

    public boolean isColliding(BlockPos blockPos, BlockState blockState) {
        VoxelShape voxelShape = blockState.getCollisionShape((BlockGetter)this.level(), blockPos, CollisionContext.of((Entity)this)).move((Vec3i)blockPos);
        return Shapes.joinIsNotEmpty((VoxelShape)voxelShape, (VoxelShape)Shapes.create((AABB)this.getBoundingBox()), (BooleanOp)BooleanOp.AND);
    }

    @Deprecated
    public BlockPos getOnPosLegacy() {
        return this.getOnPos(0.2f);
    }

    public void setDeltaMovement(Vec3 vec3) {
        if (vec3.isFinite()) {
            this.deltaMovement = vec3;
        }
    }

    public void setDeltaMovement(double d, double d2, double d3) {
        this.setDeltaMovement(new Vec3(d, d2, d3));
    }

    private void addMovementThisTick(Movement movement) {
        if (this.movementThisTick.size() >= 100) {
            Movement movement2 = this.movementThisTick.removeFirst();
            Movement movement3 = this.movementThisTick.removeFirst();
            Movement movement4 = new Movement(movement2.from(), movement3.to());
            this.movementThisTick.addFirst(movement4);
        }
        this.movementThisTick.add(movement);
    }

    protected Vec3 limitPistonMovement(Vec3 vec3) {
        if (vec3.lengthSqr() <= 1.0E-7) {
            return vec3;
        }
        long l = this.level().getGameTime();
        if (l != this.pistonDeltasGameTime) {
            Arrays.fill(this.pistonDeltas, 0.0);
            this.pistonDeltasGameTime = l;
        }
        if (vec3.x != 0.0) {
            double d = this.applyPistonMovementRestriction(Direction.Axis.X, vec3.x);
            return Math.abs(d) <= (double)1.0E-5f ? Vec3.ZERO : new Vec3(d, 0.0, 0.0);
        }
        if (vec3.y != 0.0) {
            double d = this.applyPistonMovementRestriction(Direction.Axis.Y, vec3.y);
            return Math.abs(d) <= (double)1.0E-5f ? Vec3.ZERO : new Vec3(0.0, d, 0.0);
        }
        if (vec3.z != 0.0) {
            double d = this.applyPistonMovementRestriction(Direction.Axis.Z, vec3.z);
            return Math.abs(d) <= (double)1.0E-5f ? Vec3.ZERO : new Vec3(0.0, 0.0, d);
        }
        return Vec3.ZERO;
    }

    public void setPortalCooldown() {
        this.portalCooldown = this.getDimensionChangingDelay();
    }

    public void setPortalCooldown(int n) {
        this.portalCooldown = n;
    }

    protected AABB makeBoundingBox(Vec3 vec3) {
        return this.dimensions.makeBoundingBox(vec3);
    }

    protected final AABB makeBoundingBox() {
        return this.makeBoundingBox(this.position);
    }

    protected void handlePortal() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        this.processPortalCooldown();
        if (this.portalProcess == null) {
            return;
        }
        if (this.portalProcess.processPortalTeleportation(serverLevel, this, this.canUsePortal(false))) {
            ServerLevel serverLevel2;
            level = Profiler.get();
            level.push("portal");
            this.setPortalCooldown();
            TeleportTransition teleportTransition = this.portalProcess.getPortalDestination(serverLevel, this);
            if (teleportTransition != null && serverLevel.isAllowedToEnterPortal((Level)(serverLevel2 = teleportTransition.newLevel())) && (serverLevel2.dimension() == serverLevel.dimension() || this.canTeleport((Level)serverLevel, (Level)serverLevel2))) {
                this.teleport(teleportTransition);
            }
            level.pop();
        } else if (this.portalProcess.hasExpired()) {
            this.portalProcess = null;
        }
    }

    public boolean isEyeInFluid(TagKey<Fluid> tagKey) {
        return this.fluidInteraction.isEyeInFluid(tagKey);
    }

    public void updateDataBeforeSync() {
    }

    protected void checkSupportingBlock(boolean bl, Vec3 vec3) {
        if (bl) {
            AABB aABB = this.getBoundingBox();
            AABB aABB2 = new AABB(aABB.minX, aABB.minY - 1.0E-6, aABB.minZ, aABB.maxX, aABB.minY, aABB.maxZ);
            Optional optional = this.level.findSupportingBlock(this, aABB2);
            if (optional.isPresent() || this.onGroundNoBlocks) {
                this.mainSupportingBlockPos = optional;
            } else if (vec3 != null) {
                AABB aABB3 = aABB2.move(-vec3.x, 0.0, -vec3.z);
                this.mainSupportingBlockPos = optional = this.level.findSupportingBlock(this, aABB3);
            }
            this.onGroundNoBlocks = optional.isEmpty();
        } else {
            this.onGroundNoBlocks = false;
            if (this.mainSupportingBlockPos.isPresent()) {
                this.mainSupportingBlockPos = Optional.empty();
            }
        }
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
        return this.modifyReturnValue$zca000$fabric-content-registries-v0$handleCustomFluidInteractionUpdates(bl || bl2);
    }

    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }

    protected Vec3 maybeBackOffFromEdge(Vec3 vec3, MoverType moverType) {
        return vec3;
    }

    protected void onBelowWorld() {
        this.discard();
    }

    protected void setSharedFlag(int n, boolean bl) {
        byte by = (Byte)this.entityData.get(DATA_SHARED_FLAGS_ID);
        if (bl) {
            this.entityData.set(DATA_SHARED_FLAGS_ID, (Object)((byte)(by | 1 << n)));
        } else {
            this.entityData.set(DATA_SHARED_FLAGS_ID, (Object)((byte)(by & ~(1 << n))));
        }
    }

    public boolean getRequiresPrecisePosition() {
        return this.requiresPrecisePosition;
    }

    protected void computeSpeed() {
        if (this.lastKnownPosition == null) {
            this.lastKnownPosition = this.position();
        }
        this.lastKnownSpeed = this.position().subtract(this.lastKnownPosition);
        this.lastKnownPosition = this.position();
    }

    public void onPassengerTurned(Entity entity) {
    }

    protected void reapplyPosition() {
        this.lastKnownPosition = null;
        this.setPos(this.position.x, this.position.y, this.position.z);
    }

    public int getPortalCooldown() {
        return this.portalCooldown;
    }

    protected boolean shouldPlayLavaHurtSound() {
        return true;
    }

    public void clearFreeze() {
        this.setTicksFrozen(0);
    }

    public boolean canSpawnSprintParticle() {
        return this.modifyReturnValue$zca000$fabric-content-registries-v0$preventParticlesInFluids(this.isSprinting() && !this.isInWater() && !this.isSpectator() && !this.isCrouching() && !this.isInLava() && this.isAlive());
    }

    public Vec3 getDeltaMovement() {
        return this.deltaMovement;
    }

    public final void setBoundingBox(AABB aABB) {
        this.bb = aABB;
    }

    public VecDeltaCodec getPositionCodec() {
        return this.packetPositionCodec;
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
            this.level().addParticle((ParticleOptions)this.modifyExpressionValue$zln000$fabric-particles-v1$modifyBlockStateParticleOption(new BlockParticleOption(ParticleTypes.BLOCK, blockState), blockPos), d, this.getY() + 0.1, d2, vec3.x * -4.0, 1.5, vec3.z * -4.0);
        }
    }

    public int getTeamColor() {
        PlayerTeam playerTeam = this.getTeam();
        if (playerTeam != null && playerTeam.getColor().isPresent()) {
            return ((TeamColor)playerTeam.getColor().get()).rgb();
        }
        return 0xFFFFFF;
    }

    public void updateSwimming() {
        block3: {
            block2: {
                local1_1 = new LocalRefImpl();
                local1_1.init(null);
                if (!this.isSwimming()) break block2;
                this.setSwimming(this.isSprinting() != false && this.modifyExpressionValue$zca000$fabric-content-registries-v0$checkIfInSwimmableFluid(this.isInWater()) != false && this.isPassenger() == false);
                break block3;
            }
            if (!this.isSprinting() || !this.modifyExpressionValue$zca000$fabric-content-registries-v0$checkIfUnderSwimmableFluid(this.isUnderWater(), (LocalRef)local1_1) || this.isPassenger()) {
                this.setSwimming(false);
                return;
            }
            local3_2 = FluidTags.WATER;
            local2_3 = this.level().getFluidState(this.blockPosition);
            boolean v0 = this.wrapOperation$zca000$fabric-content-registries-v0$checkIfStandingInSwimmableFluid(local2_3, local3_2, (Operation)LambdaMetafactory.metafactory(null, null, null, ([Ljava/lang/Object;)Ljava/lang/Object;, mixinextras$bridge$is$580(java.lang.Object[] ), ([Ljava/lang/Object;)Ljava/lang/Boolean;)(), (LocalRef)local1_1));
            this.setSwimming(v0);
        }
    }

    public void igniteForTicks(int n) {
        if (this.remainingFireTicks < n) {
            this.setRemainingFireTicks(n);
        }
        this.clearFreeze();
    }

    public void ejectPassengers() {
        for (int i = this.passengers.size() - 1; i >= 0; --i) {
            ((Entity)this.passengers.get(i)).stopRiding();
        }
    }

    public SynchedEntityData getEntityData() {
        return this.entityData;
    }

    public boolean isSpectator() {
        return false;
    }

    public void onClientRemoval() {
    }

    public void setOnGroundWithMovement(boolean bl, Vec3 vec3) {
        this.setOnGroundWithMovement(bl, this.horizontalCollision, vec3);
    }

    public void setOnGroundWithMovement(boolean bl, boolean bl2, Vec3 vec3) {
        this.onGround = bl;
        this.horizontalCollision = bl2;
        this.checkSupportingBlock(bl, vec3);
    }

    public void resetFallDistance() {
        this.fallDistance = 0.0;
    }

    protected boolean isHorizontalCollisionMinor(Vec3 vec3) {
        return false;
    }

    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos2) {
        if (!this.isInWater() && d < 0.0) {
            this.fallDistance -= (double)((float)d);
        }
        if (bl) {
            if (this.fallDistance > 0.0) {
                blockState.getBlock().fallOn(this.level(), blockState, blockPos2, this, this.fallDistance);
                this.level().gameEvent((Holder)GameEvent.HIT_GROUND, this.position, GameEvent.Context.of((Entity)this, (BlockState)this.mainSupportingBlockPos.map(blockPos -> this.level().getBlockState(blockPos)).orElse(blockState)));
            }
            this.resetFallDistance();
        }
    }

    public boolean canSimulateMovement() {
        return this.isLocalInstanceAuthoritative();
    }

    protected MovementEmission getMovementEmission() {
        return MovementEmission.ALL;
    }

    public boolean canInteractWithLevel() {
        return this.isAlive() && !this.isRemoved() && !this.isSpectator();
    }

    public void setRequiresPrecisePosition(boolean bl) {
        this.requiresPrecisePosition = bl;
    }

    public boolean isOnPortalCooldown() {
        return this.portalCooldown > 0;
    }

    protected float getBlockSpeedFactor() {
        BlockState blockState = this.level().getBlockState(this.blockPosition());
        float f = blockState.getBlock().getSpeedFactor();
        if (blockState.is((Object)Blocks.WATER) || blockState.is((Object)Blocks.BUBBLE_COLUMN)) {
            return f;
        }
        return (double)f == 1.0 ? this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getSpeedFactor() : f;
    }

    public void setOnGround(boolean bl) {
        this.onGround = bl;
        this.checkSupportingBlock(bl, null);
    }

    public int getDimensionChangingDelay() {
        Entity entity = this.getFirstPassenger();
        return entity instanceof ServerPlayer ? entity.getDimensionChangingDelay() : 300;
    }

    protected void processPortalCooldown() {
        if (this.isOnPortalCooldown()) {
            --this.portalCooldown;
        }
    }

    public void syncPacketPositionCodec(double d, double d2, double d3) {
        this.packetPositionCodec.setBase(new Vec3(d, d2, d3));
    }

    public void checkBelowWorld() {
        if (this.getY() < (double)(this.level().getMinY() - 64)) {
            this.onBelowWorld();
        }
    }

    public void setSharedFlagOnFire(boolean bl) {
        this.setSharedFlag(0, bl || this.hasVisualFire);
    }

    public boolean isPassenger() {
        return this.getVehicle() != null;
    }

    protected void applyEffectsFromBlocks() {
        this.finalMovementsThisTick.clear();
        this.finalMovementsThisTick.addAll(this.movementThisTick);
        this.movementThisTick.clear();
        if (this.finalMovementsThisTick.isEmpty()) {
            this.finalMovementsThisTick.add(new Movement(this.oldPosition(), this.position()));
        } else if (this.finalMovementsThisTick.getLast().to.distanceToSqr(this.position()) > 9.999999439624929E-11) {
            this.finalMovementsThisTick.add(new Movement(this.finalMovementsThisTick.getLast().to, this.position()));
        }
        this.applyEffectsFromBlocks(this.finalMovementsThisTick);
    }

    private void applyEffectsFromBlocks(List<Movement> list) {
        boolean bl;
        if (!this.isAffectedByBlocks()) {
            return;
        }
        if (this.onGround()) {
            BlockPos blockPos = this.getOnPosLegacy();
            BlockState blockState = this.level().getBlockState(blockPos);
            blockState.getBlock().stepOn(this.level(), blockPos, blockState, this);
        }
        boolean bl2 = this.isOnFire();
        boolean bl3 = this.isFreezing();
        int n = this.getRemainingFireTicks();
        this.checkInsideBlocks(list, this.insideEffectCollector);
        this.insideEffectCollector.applyAndClear(this);
        if (this.isInRain()) {
            this.clearFire();
        }
        if (bl2 && !this.isOnFire() || bl3 && !this.isFreezing()) {
            this.playEntityOnFireExtinguishedSound();
        }
        boolean bl4 = bl = this.getRemainingFireTicks() > n;
        if (!(this.level().isClientSide() || this.isOnFire() || bl)) {
            this.setRemainingFireTicks(-this.getFireImmuneTicks());
        }
    }

    public void applyEffectsFromBlocks(Vec3 vec3, Vec3 vec32) {
        this.applyEffectsFromBlocks(List.of(new Movement(vec3, vec32)));
    }

    protected void clearMovementThisTick() {
        this.movementThisTick.clear();
    }

    private int checkInsideBlocks(Vec3 vec3, Vec3 vec32, InsideBlockEffectApplier.StepBasedCollector stepBasedCollector, LongSet longSet, int n) {
        Object object;
        AABB aABB = this.makeBoundingBox(vec32).deflate((double)1.0E-5f);
        boolean bl = vec3.distanceToSqr(vec32) > Mth.square((double)0.9999900000002526);
        Level level = this.level;
        boolean bl2 = level instanceof ServerLevel && (object = (ServerLevel)level).getServer().debugSubscribers().hasAnySubscriberFor(DebugSubscriptions.ENTITY_BLOCK_INTERSECTIONS);
        object = new AtomicInteger();
        BlockGetter.forEachBlockIntersectedBetween(vec3, vec32, aABB, (arg_0, arg_1) -> this.lambda$checkInsideBlocks$0(n, (AtomicInteger)object, bl2, vec3, vec32, longSet, bl, aABB, stepBasedCollector, arg_0, arg_1));
        return ((AtomicInteger)object).get() + 1;
    }

    private void checkInsideBlocks(List<Movement> list, InsideBlockEffectApplier.StepBasedCollector stepBasedCollector) {
        if (!this.isAffectedByBlocks()) {
            return;
        }
        LongSet longSet = this.visitedBlocks;
        for (Movement movement : list) {
            Vec3 vec3 = movement.from;
            Vec3 vec32 = movement.to().subtract(movement.from());
            int n = 16;
            if (movement.axisDependentOriginalMovement().isPresent() && vec32.lengthSqr() > 0.0) {
                for (Direction.Axis axis : Direction.axisStepOrder((Vec3)movement.axisDependentOriginalMovement().get())) {
                    double d = vec32.get(axis);
                    if (d == 0.0) continue;
                    Vec3 vec33 = vec3.relative(axis.getPositive(), d);
                    n -= this.checkInsideBlocks(vec3, vec33, stepBasedCollector, longSet, n);
                    vec3 = vec33;
                }
            } else {
                n -= this.checkInsideBlocks(movement.from(), movement.to(), stepBasedCollector, longSet, 16);
            }
            if (n > 0) continue;
            this.checkInsideBlocks(movement.to(), movement.to(), stepBasedCollector, longSet, 1);
        }
        longSet.clear();
    }

    public void extinguishFire() {
        if (this.isOnFire()) {
            this.playEntityOnFireExtinguishedSound();
        }
        this.clearFire();
    }

    private boolean isStateClimbable(BlockState blockState) {
        return blockState.is(BlockTags.CLIMBABLE) || blockState.is((Object)Blocks.POWDER_SNOW);
    }

    private void walkingStepSound(BlockPos blockPos, BlockState blockState) {
        this.playStepSound(blockPos, blockState);
        if (this.shouldPlayAmethystStepSound(blockState)) {
            this.playAmethystStepSound();
        }
    }

    protected boolean omnidirectionalAirMover() {
        return false;
    }

    protected void processFlappingMovement() {
        if (this.isFlapping()) {
            this.onFlap();
            if (this.getMovementEmission().emitsEvents()) {
                this.gameEvent((Holder<GameEvent>)GameEvent.FLAP);
            }
        }
    }

    protected float getBlockJumpFactor() {
        float f = this.level().getBlockState(this.blockPosition()).getBlock().getJumpFactor();
        float f2 = this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getJumpFactor();
        return (double)f == 1.0 ? f2 : f;
    }

    public double getAvailableSpaceBelow(double d) {
        AABB aABB = this.getBoundingBox();
        AABB aABB2 = aABB.setMinY(aABB.minY - d).setMaxY(aABB.minY);
        List<VoxelShape> list = Entity.collectAllColliders(this, this.level, aABB2);
        if (list.isEmpty()) {
            return d;
        }
        return -Shapes.collide((Direction.Axis)Direction.Axis.Y, (AABB)aABB, list, (double)(-d));
    }

    protected void waterSwimSound() {
        Entity entity = Objects.requireNonNullElse(this.getControllingPassenger(), this);
        float f = entity == this ? 0.35f : 0.4f;
        Vec3 vec3 = entity.getDeltaMovement();
        float f2 = Math.min(1.0f, (float)Math.sqrt(vec3.x * vec3.x * (double)0.2f + vec3.y * vec3.y + vec3.z * vec3.z * (double)0.2f) * f);
        this.playSwimSound(f2);
    }

    protected int getFireImmuneTicks() {
        return 0;
    }

    protected double getEffectiveGravity() {
        return this.getGravity();
    }

    public boolean isCrouching() {
        return this.hasPose(Pose.CROUCHING);
    }

    public boolean isSuppressingBounce() {
        return this.isShiftKeyDown();
    }

    protected double getEntityBounciness() {
        return 0.0;
    }

    private double getBlockBounciness(Block block) {
        float f = block.getBounceRestitution();
        if (!(this instanceof LivingEntity)) {
            f *= 0.8f;
        }
        return f;
    }

    protected boolean isAffectedByBlocks() {
        return !this.isRemoved() && !this.noPhysics;
    }

    public static List<VoxelShape> collectAllColliders(Entity entity, Level level, AABB aABB) {
        List list = level.getEntityCollisions(entity, aABB);
        return Entity.collectCollidersIgnoringWorldBorder(entity, level, (List<VoxelShape>)list, aABB);
    }

    public final Vec3 oldPosition() {
        return new Vec3(this.xOld, this.yOld, this.zOld);
    }

    public static Vec3 collideBoundingBox(CollisionContext collisionContext, Vec3 vec3, AABB aABB, Level level, List<VoxelShape> list) {
        List<VoxelShape> list2 = Entity.collectCollidersIgnoringWorldBorder(collisionContext, level, list, aABB.expandTowards(vec3));
        return Entity.collideWithShapes(vec3, aABB, list2);
    }

    public static Vec3 collideBoundingBox(Entity entity, Vec3 vec3, AABB aABB, Level level, List<VoxelShape> list) {
        List<VoxelShape> list2 = Entity.collectCollidersIgnoringWorldBorder(entity, level, list, aABB.expandTowards(vec3));
        return Entity.collideWithShapes(vec3, aABB, list2);
    }

    private static Vec3 collideWithShapes(Vec3 vec3, AABB aABB, List<VoxelShape> list) {
        if (list.isEmpty()) {
            return vec3;
        }
        Vec3 vec32 = Vec3.ZERO;
        for (Direction.Axis axis : Direction.axisStepOrder(vec3)) {
            double d = vec3.get(axis);
            if (d == 0.0) continue;
            double d2 = Shapes.collide((Direction.Axis)axis, (AABB)aABB.move(vec32), list, (double)d);
            vec32 = vec32.with(axis, d2);
        }
        return vec32;
    }

    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
        SoundType soundType = blockState.getSoundType();
        this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.15f, soundType.getPitch());
    }

    protected void playSwimSound(float f) {
        this.playSound(this.getSwimSound(), f, 1.0f + (this.random.nextFloat() - this.random.nextFloat()) * 0.4f);
    }

    protected SoundEvent getSwimSound() {
        return SoundEvents.GENERIC_SWIM;
    }

    protected void playCombinationStepSounds(BlockState blockState, BlockState blockState2) {
        SoundType soundType = blockState.getSoundType();
        this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.15f, soundType.getPitch());
        this.playMuffledStepSound(blockState2);
    }

    protected void playMuffledStepSound(BlockState blockState) {
        SoundType soundType = blockState.getSoundType();
        this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.05f, soundType.getPitch() * 0.8f);
    }

    public boolean isNoGravity() {
        return (Boolean)this.entityData.get(DATA_NO_GRAVITY);
    }

    protected SoundEvent getSwimSplashSound() {
        return SoundEvents.GENERIC_SPLASH;
    }

    private void playAmethystStepSound() {
        this.crystalSoundIntensity *= (float)Math.pow(0.997, this.tickCount - this.lastCrystalSoundPlayTick);
        this.crystalSoundIntensity = Math.min(1.0f, this.crystalSoundIntensity + 0.07f);
        float f = 0.5f + this.crystalSoundIntensity * this.random.nextFloat() * 1.2f;
        float f2 = 0.1f + this.crystalSoundIntensity * 1.2f;
        this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, f2, f);
        this.lastCrystalSoundPlayTick = this.tickCount;
    }

    public void setNoGravity(boolean bl) {
        this.entityData.set(DATA_NO_GRAVITY, (Object)bl);
    }

    protected double getDefaultGravity() {
        return 0.0;
    }

    protected void applyGravity() {
        double d = this.getGravity();
        if (d != 0.0) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -d, 0.0));
        }
    }

    protected void onInsideBlock(BlockState blockState) {
    }

    public LivingEntity getControllingPassenger() {
        return null;
    }

    private void debugBlockIntersection(ServerLevel serverLevel, BlockPos blockPos, boolean bl, boolean bl2) {
        DebugEntityBlockIntersection debugEntityBlockIntersection = bl2 ? DebugEntityBlockIntersection.IN_FLUID : (bl ? DebugEntityBlockIntersection.IN_BLOCK : DebugEntityBlockIntersection.IN_AIR);
        serverLevel.debugSynchronizers().sendBlockValue(blockPos, DebugSubscriptions.ENTITY_BLOCK_INTERSECTIONS, (Object)debugEntityBlockIntersection);
    }

    public BlockPos adjustSpawnLocation(ServerLevel serverLevel, BlockPos blockPos) {
        BlockPos blockPos2 = serverLevel.getRespawnData().pos();
        Vec3 vec3 = Vec3.atCenterOf((Vec3i)blockPos2);
        int n = serverLevel.getChunkAt(blockPos2).getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos2.getX(), blockPos2.getZ()) + 1;
        return BlockPos.containing((double)vec3.x, (double)n, (double)vec3.z);
    }

    public boolean collidedWithFluid(FluidState fluidState, BlockPos blockPos, Vec3 vec3, Vec3 vec32) {
        AABB aABB = fluidState.getAABB((BlockGetter)this.level(), blockPos);
        return aABB != null && this.collidedWithShapeMovingFrom(vec3, vec32, List.of(aABB));
    }

    private  boolean lambda$checkInsideBlocks$0(int n, AtomicInteger atomicInteger, boolean bl, Vec3 vec3, Vec3 vec32, LongSet longSet, boolean bl2, AABB aABB, InsideBlockEffectApplier.StepBasedCollector stepBasedCollector, BlockPos blockPos, int n2) {
        if (!this.isAlive()) {
            return false;
        }
        if (n2 >= n) {
            return false;
        }
        atomicInteger.set(n2);
        BlockState blockState = this.level().getBlockState(blockPos);
        if (blockState.isAir()) {
            if (bl) {
                this.debugBlockIntersection((ServerLevel)this.level(), blockPos.immutable(), false, false);
            }
            return true;
        }
        VoxelShape voxelShape = blockState.getEntityInsideCollisionShape((BlockGetter)this.level(), blockPos, this);
        boolean bl3 = voxelShape == Shapes.block() || this.collidedWithShapeMovingFrom(vec3, vec32, voxelShape.move(new Vec3((Vec3i)blockPos)).toAabbs());
        boolean bl4 = this.collidedWithFluid(blockState.getFluidState(), blockPos, vec3, vec32);
        if (!bl3 && !bl4 || !longSet.add(blockPos.asLong())) {
            return true;
        }
        if (bl3) {
            try {
                boolean bl5 = bl2 || aABB.intersects(blockPos);
                stepBasedCollector.advanceStep(n2);
                blockState.entityInside(this.level(), blockPos, this, (InsideBlockEffectApplier)stepBasedCollector, bl5);
                this.onInsideBlock(blockState);
            }
            catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"Colliding entity with block");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Block being collided with");
                CrashReportCategory.populateBlockDetails((CrashReportCategory)crashReportCategory, (LevelHeightAccessor)this.level(), (BlockPos)blockPos, (BlockState)blockState);
                CrashReportCategory crashReportCategory2 = crashReport.addCategory("Entity being checked for collision");
                this.fillCrashReportCategory(crashReportCategory2);
                throw new ReportedException(crashReport);
            }
        }
        if (bl4) {
            stepBasedCollector.advanceStep(n2);
            blockState.getFluidState().entityInside(this.level(), blockPos, this, (InsideBlockEffectApplier)stepBasedCollector);
        }
        if (bl) {
            this.debugBlockIntersection((ServerLevel)this.level(), blockPos.immutable(), bl3, bl4);
        }
        return true;
    }

    public boolean isPassengerOfSameVehicle(Entity entity) {
        return this.getRootVehicle() == entity.getRootVehicle();
    }

    protected void doWaterSplashEffect() {
        double d;
        double d2;
        Entity entity = Objects.requireNonNullElse(this.getControllingPassenger(), this);
        float f = entity == this ? 0.2f : 0.9f;
        Vec3 vec3 = entity.getDeltaMovement();
        float f2 = Math.min(1.0f, (float)Math.sqrt(vec3.x * vec3.x * (double)0.2f + vec3.y * vec3.y + vec3.z * vec3.z * (double)0.2f) * f);
        if (f2 < 0.25f) {
            this.playSound(this.getSwimSplashSound(), f2, 1.0f + (this.random.nextFloat() - this.random.nextFloat()) * 0.4f);
        } else {
            this.playSound(this.getSwimHighSpeedSplashSound(), f2, 1.0f + (this.random.nextFloat() - this.random.nextFloat()) * 0.4f);
        }
        float f3 = Mth.floor((double)this.getY());
        int n = 0;
        while ((float)n < 1.0f + this.dimensions.width() * 20.0f) {
            d2 = (this.random.nextDouble() * 2.0 - 1.0) * (double)this.dimensions.width();
            d = (this.random.nextDouble() * 2.0 - 1.0) * (double)this.dimensions.width();
            this.level().addParticle((ParticleOptions)ParticleTypes.BUBBLE, this.getX() + d2, (double)(f3 + 1.0f), this.getZ() + d, vec3.x, vec3.y - this.random.nextDouble() * (double)0.2f, vec3.z);
            ++n;
        }
        n = 0;
        while ((float)n < 1.0f + this.dimensions.width() * 20.0f) {
            d2 = (this.random.nextDouble() * 2.0 - 1.0) * (double)this.dimensions.width();
            d = (this.random.nextDouble() * 2.0 - 1.0) * (double)this.dimensions.width();
            this.level().addParticle((ParticleOptions)ParticleTypes.SPLASH, this.getX() + d2, (double)(f3 + 1.0f), this.getZ() + d, vec3.x, vec3.y, vec3.z);
            ++n;
        }
        this.gameEvent((Holder<GameEvent>)GameEvent.SPLASH);
    }

    public final Vec3 getUpVector(float f) {
        return this.calculateUpVector(this.getViewXRot(f), this.getViewYRot(f));
    }

    public boolean saveAsPassenger(ValueOutput valueOutput) {
        if (this.removalReason != null && !this.removalReason.shouldSave()) {
            return false;
        }
        String string = this.getEncodeId();
        if (string == null) {
            return false;
        }
        valueOutput.putString(TAG_ID, string);
        this.saveWithoutId(valueOutput);
        return true;
    }

    public void absSnapRotationTo(float f, float f2) {
        this.setYRot(f % 360.0f);
        this.setXRot(Mth.clamp((float)f2, (float)-90.0f, (float)90.0f) % 360.0f);
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    public BlockState getBlockStateOn() {
        return this.level().getBlockState(this.getOnPos());
    }

    public boolean dampensVibrations() {
        return false;
    }

    public boolean isInShallowWater() {
        return this.isInWater() && !this.isUnderWater();
    }

    private static  Boolean mixinextras$bridge$is$580(Object[] objectArray) {
        WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.world.level.material.FluidState, net.minecraft.tags.TagKey]");
        return ((FluidState)objectArray[0]).is((TagKey)objectArray[1]);
    }

    public Vec3 getLightProbePosition(float f) {
        return this.getEyePosition(f);
    }

    public boolean canBePickedFromInside() {
        return true;
    }

    protected final String getEncodeId() {
        if (!this.getType().canSerialize()) {
            return null;
        }
        ResourceKey resourceKey = (ResourceKey)this.typeHolder().unwrapKey().orElseThrow(() -> new IllegalStateException("Unregistered entity"));
        return resourceKey.identifier().toString();
    }

    public Component getCustomName() {
        return ((Optional)this.entityData.get(DATA_CUSTOM_NAME)).orElse(null);
    }

    public int getTicksFrozen() {
        return (Integer)this.entityData.get(DATA_TICKS_FROZEN);
    }

    protected abstract void addAdditionalSaveData(ValueOutput var1);

    public final void doCheckFallDamage(double d, double d2, double d3, boolean bl) {
        if (this.touchingUnloadedChunk()) {
            return;
        }
        this.checkSupportingBlock(bl, new Vec3(d, d2, d3));
        BlockPos blockPos = this.getOnPosLegacy();
        BlockState blockState = this.level().getBlockState(blockPos);
        this.checkFallDamage(d2, bl, blockState, blockPos);
    }

    protected static Vec3 getInputVector(Vec3 vec3, float f, float f2) {
        double d = vec3.lengthSqr();
        if (d < 1.0E-7) {
            return Vec3.ZERO;
        }
        Vec3 vec32 = (d > 1.0 ? vec3.normalize() : vec3).scale((double)f);
        float f3 = Mth.sin((double)(f2 * ((float)Math.PI / 180)));
        float f4 = Mth.cos((double)(f2 * ((float)Math.PI / 180)));
        return new Vec3(vec32.x * (double)f4 - vec32.z * (double)f3, vec32.y, vec32.z * (double)f4 + vec32.x * (double)f3);
    }

    public void setSwimming(boolean bl) {
        this.setSharedFlag(4, bl);
    }

    public Direction getNearestViewDirection() {
        return Direction.getApproximateNearest(this.getViewVector(1.0f));
    }

    public final Vec3 getEyePosition() {
        return new Vec3(this.getX(), this.getEyeY(), this.getZ());
    }

    public final Vec3 getEyePosition(float f) {
        double d = Mth.lerp((double)f, (double)this.xo, (double)this.getX());
        double d2 = Mth.lerp((double)f, (double)this.yo, (double)this.getY()) + (double)this.getEyeHeight();
        double d3 = Mth.lerp((double)f, (double)this.zo, (double)this.getZ());
        return new Vec3(d, d2, d3);
    }

    protected void propagateFallToPassengers(double d, float f, DamageSource damageSource) {
        if (this.isVehicle()) {
            for (Entity entity : this.getPassengers()) {
                entity.causeFallDamage(d, f, damageSource);
            }
        }
    }

    public boolean isPushedByFluid() {
        return true;
    }

    public final List<Entity> getPassengers() {
        return this.passengers;
    }

    public boolean isSprinting() {
        return this.getSharedFlag(3);
    }

    @Deprecated
    protected BlockState getBlockStateOnLegacy() {
        return this.level().getBlockState(this.getOnPosLegacy());
    }

    public void moveRelative(float f, Vec3 vec3) {
        float f2 = this.getYRot();
        float f3 = f;
        Vec3 vec32 = vec3;
        Vec3 vec33 = Li.v(this, vec32, f3, f2, Entity.getInputVector(vec32, f3, f2));
        this.setDeltaMovement(this.getDeltaMovement().add(vec33));
    }

    @Deprecated
    public final boolean hurtOrSimulate(DamageSource damageSource, float f) {
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            return this.hurtServer(serverLevel, damageSource, f);
        }
        return this.hurtClient(damageSource);
    }

    public boolean isUnderWater() {
        return this.wasEyeInWater && this.isInWater();
    }

    public void playerTouch(Player player) {
    }

    public boolean canBeHitByProjectile() {
        return this.isAlive() && this.isPickable();
    }

    public boolean shouldRender(double d, double d2, double d3) {
        b b2 = new b(true);
        JG jG = new JG(su.f((Entity)this));
        jG.R();
        if (jG.w()) {
            b2.d((Object)false);
        }
        if (b2.a()) {
            return (Boolean)b2.b();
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
            this.handler$zdb000$fabric-data-attachment-api-v1$writeEntityAttachments(valueOutput, null);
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

    public int getAirSupply() {
        return (Integer)this.entityData.get(DATA_AIR_SUPPLY_ID);
    }

    protected final Vec3 calculateUpVector(float f, float f2) {
        return this.calculateViewVector(f - 90.0f, f2);
    }

    public boolean isCustomNameVisible() {
        return (Boolean)this.entityData.get(DATA_CUSTOM_NAME_VISIBLE);
    }

    public final void setOldPosAndRot() {
        this.setOldPos();
        this.setOldRot();
    }

    public final void setOldPosAndRot(Vec3 vec3, float f, float f2) {
        this.setOldPos(vec3);
        this.setOldRot(f, f2);
    }

    public final Vec3 getViewVector(float f) {
        return this.calculateViewVector(this.getViewXRot(f), this.getViewYRot(f));
    }

    public final float getBbHeight() {
        return this.dimensions.height();
    }

    public boolean touchingUnloadedChunk() {
        AABB aABB = this.getBoundingBox().inflate(1.0);
        int n = Mth.floor((double)aABB.minX);
        int n2 = Mth.ceil((double)aABB.maxX);
        int n3 = Mth.floor((double)aABB.minZ);
        int n4 = Mth.ceil((double)aABB.maxZ);
        return !this.level().hasChunksAt(n, n3, n2, n4);
    }

    public boolean isInWaterOrRain() {
        return this.isInWater() || this.isInRain();
    }

    public final float getEyeHeight() {
        return this.eyeHeight;
    }

    public final float getEyeHeight(Pose pose) {
        return this.getDimensions(pose).eyeHeight();
    }

    public void awardKillScore(Entity entity, DamageSource damageSource) {
        if (entity instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)entity;
            CriteriaTriggers.ENTITY_KILLED_PLAYER.trigger(serverPlayer, this, damageSource);
        }
    }

    public final Vec3 calculateViewVector(float f, float f2) {
        float f3 = f * ((float)Math.PI / 180);
        float f4 = -f2 * ((float)Math.PI / 180);
        float f5 = Mth.cos((double)f4);
        float f6 = Mth.sin((double)f4);
        float f7 = Mth.cos((double)f3);
        float f8 = Mth.sin((double)f3);
        return new Vec3((double)(f6 * f7), (double)(-f8), (double)(f5 * f7));
    }

    public boolean shouldRenderAtSqrDistance(double d) {
        double d2 = this.getBoundingBox().getSize();
        if (Double.isNaN(d2)) {
            d2 = 1.0;
        }
        return d < (d2 *= 64.0 * viewScale) * d2;
    }

    public void setYBodyRot(float f) {
    }

    public boolean canCollideWith(Entity entity) {
        return entity.canBeCollidedWith(this) && !this.isPassengerOfSameVehicle(entity);
    }

    public Vec3 getVehicleAttachmentPoint(Entity entity) {
        return this.getAttachments().get(EntityAttachment.VEHICLE, 0, this.yRot);
    }

    public final boolean startRiding(Entity entity) {
        return this.startRiding(entity, false, true);
    }

    public boolean startRiding(Entity entity2, boolean bl, boolean bl2) {
        if (entity2 == this.vehicle) {
            return false;
        }
        if (!entity2.couldAcceptPassenger()) {
            return false;
        }
        if (!this.level().isClientSide() && !entity2.type.canSerialize()) {
            return false;
        }
        Entity entity3 = entity2;
        while (entity3.vehicle != null) {
            if (entity3.vehicle == this) {
                return false;
            }
            entity3 = entity3.vehicle;
        }
        if (!(bl || this.canRide(entity2) && entity2.canAddPassenger(this))) {
            return false;
        }
        if (this.isPassenger()) {
            this.stopRiding();
        }
        this.setPose(Pose.STANDING);
        this.vehicle = entity2;
        this.vehicle.addPassenger(this);
        if (bl2) {
            this.level().gameEvent(this, (Holder)GameEvent.ENTITY_MOUNT, this.vehicle.position);
            entity2.getIndirectPassengersStream().filter(entity -> entity instanceof ServerPlayer).forEach(entity -> CriteriaTriggers.START_RIDING_TRIGGER.trigger((ServerPlayer)entity));
        }
        return true;
    }

    protected void addPassenger(Entity entity) {
        if (entity.getVehicle() != this) {
            throw new IllegalStateException("Use x.startRiding(y), not y.addPassenger(x)");
        }
        if (this.passengers.isEmpty()) {
            this.passengers = ImmutableList.of((Object)entity);
        } else {
            ArrayList arrayList = Lists.newArrayList(this.passengers);
            if (!this.level().isClientSide() && entity instanceof Player && !(this.getFirstPassenger() instanceof Player)) {
                arrayList.add(0, entity);
            } else {
                arrayList.add(entity);
            }
            this.passengers = ImmutableList.copyOf((Collection)arrayList);
        }
    }

    protected void positionRider(Entity entity, MoveFunction moveFunction) {
        Vec3 vec3 = this.getPassengerRidingPosition(entity);
        Vec3 vec32 = entity.getVehicleAttachmentPoint(this);
        moveFunction.accept(entity, vec3.x - vec32.x, vec3.y - vec32.y, vec3.z - vec32.z);
    }

    public final void positionRider(Entity entity) {
        if (!this.hasPassenger(entity)) {
            return;
        }
        this.positionRider(entity, Entity::setPos);
    }

    public void setCustomNameVisible(boolean bl) {
        this.entityData.set(DATA_CUSTOM_NAME_VISIBLE, (Object)bl);
    }

    public boolean hasPassenger(Entity entity) {
        return this.passengers.contains((Object)entity);
    }

    public boolean hasPassenger(Predicate<Entity> predicate) {
        for (Entity entity : this.passengers) {
            if (!predicate.test(entity)) continue;
            return true;
        }
        return false;
    }

    protected boolean canAddPassenger(Entity entity) {
        return this.passengers.isEmpty();
    }

    public void setTicksFrozen(int n) {
        this.entityData.set(DATA_TICKS_FROZEN, (Object)n);
    }

    public final EntityAttachments getAttachments() {
        return this.dimensions.attachments();
    }

    public void setAirSupply(int n) {
        this.entityData.set(DATA_AIR_SUPPLY_ID, (Object)n);
    }

    public void setYHeadRot(float f) {
    }

    public ItemEntity spawnAtLocation(ServerLevel serverLevel, ItemStack itemStack, float f) {
        return this.spawnAtLocation(serverLevel, itemStack, new Vec3(0.0, (double)f, 0.0));
    }

    public ItemEntity spawnAtLocation(ServerLevel serverLevel, ItemStack itemStack, Vec3 vec3) {
        if (itemStack.isEmpty()) {
            return null;
        }
        ItemEntity itemEntity = new ItemEntity((Level)serverLevel, this.getX() + vec3.x, this.getY() + vec3.y, this.getZ() + vec3.z, itemStack);
        itemEntity.setDefaultPickUpDelay();
        serverLevel.addFreshEntity((Entity)itemEntity);
        return itemEntity;
    }

    public ItemEntity spawnAtLocation(ServerLevel serverLevel, ItemStack itemStack) {
        return this.spawnAtLocation(serverLevel, itemStack, 0.0f);
    }

    public ItemEntity spawnAtLocation(ServerLevel serverLevel, ItemLike itemLike) {
        return this.spawnAtLocation(serverLevel, new ItemStack(itemLike), 0.0f);
    }

    public void setCustomName(Component component) {
        this.entityData.set(DATA_CUSTOM_NAME, Optional.ofNullable(component));
    }

    protected boolean repositionEntityAfterLoad() {
        return true;
    }

    public boolean dropAllLeashConnections(Player player) {
        Object object;
        List list = Leashable.leashableLeashedTo((Entity)this);
        boolean bl = !list.isEmpty();
        Entity entity2 = this;
        if (entity2 instanceof Leashable && (object = (Leashable)entity2).isLeashed()) {
            object.dropLeash();
            bl = true;
        }
        for (Entity entity2 : list) {
            entity2.dropLeash();
        }
        if (bl) {
            this.gameEvent((Holder<GameEvent>)GameEvent.SHEAR, (Entity)((Object)player));
            return true;
        }
        return false;
    }

    public boolean canBeCollidedWith(Entity entity) {
        return false;
    }

    public boolean showVehicleHealth() {
        return this instanceof LivingEntity;
    }

    public void fillCrashReportCategory(CrashReportCategory crashReportCategory) {
        crashReportCategory.setDetail("Entity Type", () -> this.typeHolder().getRegisteredName() + " (" + this.getClass().getCanonicalName() + ")");
        crashReportCategory.setDetail("Entity ID", (Object)this.id);
        crashReportCategory.setDetail("Entity Name", () -> this.getPlainTextName());
        crashReportCategory.setDetail("Entity's Exact location", (Object)String.format(Locale.ROOT, "%.2f, %.2f, %.2f", this.getX(), this.getY(), this.getZ()));
        crashReportCategory.setDetail("Entity's Block location", (Object)CrashReportCategory.formatLocation((LevelHeightAccessor)this.level(), (int)Mth.floor((double)this.getX()), (int)Mth.floor((double)this.getY()), (int)Mth.floor((double)this.getZ())));
        Vec3 vec3 = this.getDeltaMovement();
        crashReportCategory.setDetail("Entity's Momentum", (Object)String.format(Locale.ROOT, "%.2f, %.2f, %.2f", vec3.x, vec3.y, vec3.z));
        crashReportCategory.setDetail("Entity's Passengers", () -> this.getPassengers().toString());
        crashReportCategory.setDetail("Entity's Vehicle", () -> String.valueOf(this.getVehicle()));
    }

    public Vec3 getPassengerRidingPosition(Entity entity) {
        return this.position().add(this.getPassengerAttachmentPoint(entity, this.dimensions, 1.0f));
    }

    protected boolean couldAcceptPassenger() {
        return true;
    }

    protected abstract void readAdditionalSaveData(ValueInput var1);

    public final void setGlowingTag(boolean bl) {
        this.hasGlowingTag = bl;
        this.setSharedFlag(6, this.isCurrentlyGlowing());
    }

    public void setAsInsidePortal(Portal portal, BlockPos blockPos) {
        if (this.isOnPortalCooldown()) {
            this.setPortalCooldown();
            return;
        }
        if (this.portalProcess == null || !this.portalProcess.isSamePortal(portal)) {
            this.portalProcess = new PortalProcessor(portal, blockPos.immutable());
        } else if (!this.portalProcess.isInsidePortalThisTick()) {
            this.portalProcess.updateEntryPosition(blockPos.immutable());
            this.portalProcess.setAsInsidePortalThisTick(true);
        }
    }

    public Vec3 getLookAngle() {
        return this.calculateViewVector(this.getXRot(), this.getYRot());
    }

    public Entity getFirstPassenger() {
        return this.passengers.isEmpty() ? null : (Entity)this.passengers.get(0);
    }

    public void handleDamageEvent(DamageSource damageSource) {
    }

    public void handleEntityEvent(byte by) {
        switch (by) {
            case 53: {
                HoneyBlock.showSlideParticles((Entity)this);
            }
        }
    }

    public boolean dismountsUnderwater() {
        return this.is(EntityTypeTags.DISMOUNTS_UNDERWATER);
    }

    public boolean isInvisible() {
        b b2 = new b(true);
        uH uH2 = (uH)_P.H(uH.class);
        Entity entity = this;
        if (uH2 != null && uH2.l(su.f((Entity)entity))) {
            b2.d((Object)false);
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        return this.getSharedFlag(5);
    }

    public void animateHurt(float f) {
    }

    public Vec3 getHandHoldingItemAngle(Item item) {
        Entity entity = this;
        if (entity instanceof Player) {
            Player player = (Player)((Object)entity);
            boolean bl = player.getOffhandItem().is(item) && !player.getMainHandItem().is(item);
            HumanoidArm humanoidArm = bl ? player.getMainArm().getOpposite() : player.getMainArm();
            return this.calculateViewVector(0.0f, this.getYRot() + (float)(humanoidArm == HumanoidArm.RIGHT ? 80 : -80)).scale(0.5);
        }
        return Vec3.ZERO;
    }

    public boolean getSharedFlag(int n) {
        return ((Byte)this.entityData.get(DATA_SHARED_FLAGS_ID) & 1 << n) != 0;
    }

    public final boolean isInterpolating() {
        return this.getInterpolation() != null && this.getInterpolation().hasActiveInterpolation();
    }

    public boolean canTeleport(Level level, Level level2) {
        if (level.dimension() == Level.END && level2.dimension() == Level.OVERWORLD) {
            for (Entity entity : this.getPassengers()) {
                if (!(entity instanceof ServerPlayer)) continue;
                ServerPlayer serverPlayer = (ServerPlayer)entity;
                if (serverPlayer.seenCredits) continue;
                return false;
            }
        }
        return true;
    }

    public boolean isVisuallySwimming() {
        return this.hasPose(Pose.SWIMMING);
    }

    public boolean canControlVehicle() {
        return !this.is(EntityTypeTags.NON_CONTROLLING_RIDER);
    }

    public boolean isSteppingCarefully() {
        return this.isShiftKeyDown();
    }

    public RemovalReason getRemovalReason() {
        return this.removalReason;
    }

    public void setShiftKeyDown(boolean bl) {
        this.setSharedFlag(1, bl);
    }

    public void removeVehicle() {
        if (this.vehicle != null) {
            Entity entity = this.vehicle;
            this.vehicle = null;
            entity.removePassenger(this);
            RemovalReason removalReason = this.getRemovalReason();
            if (removalReason == null || removalReason.shouldDestroy()) {
                this.level().gameEvent(this, (Holder)GameEvent.ENTITY_DISMOUNT, entity.position);
            }
        }
    }

    public float getYHeadRot() {
        return 0.0f;
    }

    public boolean isDescending() {
        return this.isShiftKeyDown();
    }

    public boolean isCurrentlyGlowing() {
        b b2 = new b(true);
        ud ud2 = (ud)_P.H(ud.class);
        if (ud2 != null && ud2.L()) {
            b2.d((Object)ud2.P(su.f((Entity)this)));
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        if (this.level().isClientSide()) {
            return this.getSharedFlag(6);
        }
        return this.hasGlowingTag;
    }

    public Vec2 getRotationVector() {
        return new Vec2(this.getXRot(), this.getYRot());
    }

    public String getScoreboardName() {
        return this.stringUUID;
    }

    public float getPickRadius() {
        b b2 = new b(true);
        JB jB = new JB(su.f((Entity)this));
        jB.R();
        if (jB.q()) {
            b2.d((Object)Float.valueOf(jB.G()));
        }
        if (b2.a()) {
            return ((Float)b2.b()).floatValue();
        }
        return 0.0f;
    }

    protected boolean considersEntityAsAlly(Entity entity) {
        return this.isAlliedTo((Team)entity.getTeam());
    }

    public float getPercentFrozen() {
        int n = this.getTicksRequiredToFreeze();
        return (float)Math.min(this.getTicksFrozen(), n) / (float)n;
    }

    public boolean isShiftKeyDown() {
        return this.getSharedFlag(1);
    }

    public final void moveOrInterpolateTo(Optional<Vec3> optional, Optional<Float> optional2, Optional<Float> optional3) {
        InterpolationHandler interpolationHandler = this.getInterpolation();
        if (interpolationHandler != null) {
            interpolationHandler.interpolateTo(optional.orElse(interpolationHandler.position()), optional2.orElse(Float.valueOf(interpolationHandler.yRot())).floatValue(), optional3.orElse(Float.valueOf(interpolationHandler.xRot())).floatValue());
        } else {
            optional.ifPresent(this::setPos);
            optional2.ifPresent(f -> this.setYRot(f.floatValue() % 360.0f));
            optional3.ifPresent(f -> this.setXRot(f.floatValue() % 360.0f));
        }
    }

    public final void moveOrInterpolateTo(float f, float f2) {
        this.moveOrInterpolateTo(Optional.empty(), Optional.of(Float.valueOf(f)), Optional.of(Float.valueOf(f2)));
    }

    public final void moveOrInterpolateTo(Vec3 vec3) {
        this.moveOrInterpolateTo(Optional.of(vec3), Optional.empty(), Optional.empty());
    }

    public final void moveOrInterpolateTo(Vec3 vec3, float f, float f2) {
        this.moveOrInterpolateTo(Optional.of(vec3), Optional.of(Float.valueOf(f)), Optional.of(Float.valueOf(f2)));
    }

    public Vec3 getHeadLookAngle() {
        return this.calculateViewVector(this.getXRot(), this.getYHeadRot());
    }

    public void setSprinting(boolean bl) {
        this.setSharedFlag(3, bl);
    }

    public boolean canUsePortal(boolean bl) {
        return (bl || !this.isPassenger()) && this.isAlive();
    }

    public boolean isVisuallyCrawling() {
        return this.isVisuallySwimming() && !this.modifyExpressionValue$zca000$fabric-content-registries-v0$checkCustomFluids(this.isInWater());
    }

    public boolean isInvisibleTo(Player player) {
        if (player.isSpectator()) {
            return false;
        }
        PlayerTeam playerTeam = this.getTeam();
        if (playerTeam != null && player != null && player.getTeam() == playerTeam && playerTeam.canSeeFriendlyInvisibles()) {
            return false;
        }
        return this.isInvisible();
    }

    public int getTicksRequiredToFreeze() {
        return 140;
    }

    protected void removePassenger(Entity entity) {
        if (entity.getVehicle() == this) {
            throw new IllegalStateException("Use x.stopRiding(y), not y.removePassenger(x)");
        }
        this.passengers = this.passengers.size() == 1 && this.passengers.get(0) == entity ? ImmutableList.of() : (ImmutableList)this.passengers.stream().filter(entity2 -> entity2 != entity).collect(ImmutableList.toImmutableList());
        entity.boardingCooldown = 60;
    }

    public boolean isFullyFrozen() {
        return this.getTicksFrozen() >= this.getTicksRequiredToFreeze();
    }

    public InterpolationHandler getInterpolation() {
        return null;
    }

    public void setInvulnerable(boolean bl) {
        this.invulnerable = bl;
    }

    protected static void sendBubbleColumnParticles(Level level, BlockPos blockPos) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            RandomSource randomSource = level.getRandom();
            for (int i = 0; i < 2; ++i) {
                serverLevel.sendParticles((ParticleOptions)ParticleTypes.SPLASH, (double)blockPos.getX() + randomSource.nextDouble(), (double)(blockPos.getY() + 1), (double)blockPos.getZ() + randomSource.nextDouble(), 1, 0.0, 0.0, 0.0, 1.0);
                serverLevel.sendParticles((ParticleOptions)ParticleTypes.BUBBLE, (double)blockPos.getX() + randomSource.nextDouble(), (double)(blockPos.getY() + 1), (double)blockPos.getZ() + randomSource.nextDouble(), 1, 0.0, 0.01, 0.0, 0.2);
            }
        }
    }

    public void copyPosition(Entity entity) {
        this.snapTo(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot());
    }

    public void restoreFrom(Entity entity) {
        try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this.problemPath(), LOGGER);){
            TagValueOutput tagValueOutput = TagValueOutput.createWithContext((ProblemReporter)scopedCollector, (HolderLookup.Provider)entity.registryAccess());
            entity.saveWithoutId((ValueOutput)tagValueOutput);
            this.load(TagValueInput.create((ProblemReporter)scopedCollector, (HolderLookup.Provider)this.registryAccess(), (CompoundTag)tagValueOutput.buildResult()));
        }
        this.portalCooldown = entity.portalCooldown;
        this.portalProcess = entity.portalProcess;
    }

    public ProblemReporter.PathElement problemPath() {
        return new EntityPathElement(this);
    }

    private static Component removeAction(Component component) {
        MutableComponent mutableComponent = component.plainCopy().setStyle(component.getStyle().withClickEvent(null));
        for (Component component2 : component.getSiblings()) {
            mutableComponent.append(Entity.removeAction(component2));
        }
        return mutableComponent;
    }

    public Iterable<Entity> getIndirectPassengers() {
        return () -> this.getIndirectPassengersStream().iterator();
    }

    public Vec3 getRelativePortalPosition(Direction.Axis axis, BlockUtil.FoundRectangle foundRectangle) {
        return PortalShape.getRelativePosition((BlockUtil.FoundRectangle)foundRectangle, (Direction.Axis)axis, (Vec3)this.position(), (EntityDimensions)this.getDimensions(this.getPose()));
    }

    protected static void handleOnAboveBubbleColumn(Entity entity, boolean bl, BlockPos blockPos) {
        Vec3 vec3 = entity.getDeltaMovement();
        double d = bl ? Math.max(-0.9, vec3.y - 0.03) : Math.min(1.8, vec3.y + 0.1);
        entity.setDeltaMovement(vec3.x, d, vec3.z);
        Entity.sendBubbleColumnParticles(entity.level, blockPos);
    }

    public void teleportSetPosition(PositionMoveRotation positionMoveRotation, PositionMoveRotation positionMoveRotation2, Set<Relative> set) {
        PositionMoveRotation positionMoveRotation3 = PositionMoveRotation.calculateAbsolute((PositionMoveRotation)positionMoveRotation, (PositionMoveRotation)positionMoveRotation2, set);
        this.setPosRaw(positionMoveRotation3.position().x, positionMoveRotation3.position().y, positionMoveRotation3.position().z);
        this.setYRot(positionMoveRotation3.yRot());
        this.setYHeadRot(positionMoveRotation3.yRot());
        this.setXRot(positionMoveRotation3.xRot());
        this.reapplyPosition();
        this.setOldPosAndRot();
        this.setDeltaMovement(positionMoveRotation3.deltaMovement());
        this.clearMovementThisTick();
    }

    public void teleportSetPosition(PositionMoveRotation positionMoveRotation, Set<Relative> set) {
        this.teleportSetPosition(PositionMoveRotation.of((Entity)this), positionMoveRotation, set);
    }

    public void forceSetRotation(float f, boolean bl, float f2, boolean bl2) {
        Set set = Relative.rotation((boolean)bl, (boolean)bl2);
        PositionMoveRotation positionMoveRotation = PositionMoveRotation.of((Entity)this);
        PositionMoveRotation positionMoveRotation2 = positionMoveRotation.withRotation(f, f2);
        PositionMoveRotation positionMoveRotation3 = PositionMoveRotation.calculateAbsolute((PositionMoveRotation)positionMoveRotation, (PositionMoveRotation)positionMoveRotation2, (Set)set);
        this.setYRot(positionMoveRotation3.yRot());
        this.setYHeadRot(positionMoveRotation3.yRot());
        this.setXRot(positionMoveRotation3.xRot());
        this.setOldRot();
    }

    public int getMaxFallDistance() {
        return 3;
    }

    public boolean shouldBlockExplode(Explosion explosion, BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, float f) {
        return true;
    }

    protected void moveTowardsClosestSpace(double d, double d2, double d3) {
        BlockPos blockPos = BlockPos.containing((double)d, (double)d2, (double)d3);
        Vec3 vec3 = new Vec3(d - (double)blockPos.getX(), d2 - (double)blockPos.getY(), d3 - (double)blockPos.getZ());
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        Direction direction = Direction.UP;
        double d4 = Double.MAX_VALUE;
        for (Direction direction2 : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP}) {
            double d5;
            mutableBlockPos.setWithOffset((Vec3i)blockPos, direction2);
            if (this.level().getBlockState((BlockPos)mutableBlockPos).isCollisionShapeFullBlock((BlockGetter)this.level(), (BlockPos)mutableBlockPos)) continue;
            double d6 = vec3.get(direction2.getAxis());
            double d7 = d5 = direction2.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1.0 - d6 : d6;
            if (!(d5 < d4)) continue;
            d4 = d5;
            direction = direction2;
        }
        float f = this.random.nextFloat() * 0.2f + 0.1f;
        float f2 = direction.getAxisDirection().getStep();
        Vec3 vec32 = this.getDeltaMovement().scale(0.75);
        if (direction.getAxis() == Direction.Axis.X) {
            this.setDeltaMovement(f2 * f, vec32.y, vec32.z);
        } else if (direction.getAxis() == Direction.Axis.Y) {
            this.setDeltaMovement(vec32.x, f2 * f, vec32.z);
        } else if (direction.getAxis() == Direction.Axis.Z) {
            this.setDeltaMovement(vec32.x, vec32.y, f2 * f);
        }
    }

    public boolean skipAttackInteraction(Entity entity) {
        return false;
    }

    protected static void handleOnInsideBubbleColumn(Entity entity, boolean bl) {
        Vec3 vec3 = entity.getDeltaMovement();
        double d = bl ? Math.max(-0.3, vec3.y - 0.03) : Math.min(0.7, vec3.y + 0.06);
        entity.setDeltaMovement(vec3.x, d, vec3.z);
        entity.resetFallDistance();
    }

    protected final boolean isInvulnerableToBase(DamageSource damageSource) {
        return this.isRemoved() || this.invulnerable && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !damageSource.isCreativePlayer() || damageSource.is(DamageTypeTags.IS_FIRE) && this.fireImmune() || damageSource.is(DamageTypeTags.IS_FALL) && this.is(EntityTypeTags.FALL_DAMAGE_IMMUNE);
    }

    private Entity teleportCrossDimension(ServerLevel serverLevel, ServerLevel serverLevel2, TeleportTransition teleportTransition) {
        Entity entity2;
        List<Entity> list = this.getPassengers();
        ArrayList<Entity> arrayList = new ArrayList<Entity>(list.size());
        this.ejectPassengers();
        for (Entity entity2 : list) {
            Entity entity3 = entity2.teleport(this.calculatePassengerTransition(teleportTransition, entity2));
            if (entity3 == null) continue;
            arrayList.add(entity3);
        }
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("teleportCrossDimension");
        entity2 = this.getType().create((Level)serverLevel2, EntitySpawnReason.DIMENSION_TRAVEL);
        if (entity2 == null) {
            profilerFiller.pop();
            return null;
        }
        entity2.restoreFrom(this);
        this.removeAfterChangingDimensions();
        entity2.teleportSetPosition(PositionMoveRotation.of((Entity)this), PositionMoveRotation.of((TeleportTransition)teleportTransition), teleportTransition.relatives());
        serverLevel2.addDuringTeleport(entity2);
        for (Entity entity4 : arrayList) {
            entity4.startRiding(entity2, true, false);
        }
        serverLevel2.resetEmptyTime();
        teleportTransition.postTeleportTransition().onTransition(entity2);
        this.teleportSpectators(teleportTransition, serverLevel);
        profilerFiller.pop();
        return entity2;
    }

    public void makeStuckInBlock(BlockState blockState, Vec3 vec3) {
        uM uM2;
        b b2 = new b(true);
        if (this == V3.p.player && blockState.is((Object)Blocks.SWEET_BERRY_BUSH) && (uM2 = (uM)_P.H(uM.class)) != null && uM2.L() && uM2.s().P()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        this.resetFallDistance();
        this.stuckSpeedMultiplier = vec3;
    }

    private Entity teleportSameDimension(ServerLevel serverLevel, TeleportTransition teleportTransition) {
        for (Entity entity : this.getPassengers()) {
            entity.teleport(this.calculatePassengerTransition(teleportTransition, entity));
        }
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("teleportSameDimension");
        this.teleportSetPosition(PositionMoveRotation.of((TeleportTransition)teleportTransition), teleportTransition.relatives());
        if (!teleportTransition.asPassenger()) {
            this.sendTeleportTransitionToRidingPlayers(teleportTransition);
        }
        teleportTransition.postTeleportTransition().onTransition(this);
        profilerFiller.pop();
        return this;
    }

    protected void teleportSpectators(TeleportTransition teleportTransition, ServerLevel serverLevel) {
        List<ServerPlayer> list = List.copyOf(serverLevel.players());
        for (ServerPlayer serverPlayer : list) {
            if (serverPlayer.getCamera() != this) continue;
            serverPlayer.teleport(teleportTransition);
            serverPlayer.setCamera(null);
        }
    }

    public boolean killedEntity(ServerLevel serverLevel, LivingEntity livingEntity, DamageSource damageSource) {
        return true;
    }

    public boolean isAttackable() {
        return true;
    }

    public void placePortalTicket(BlockPos blockPos) {
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            serverLevel.getChunkSource().addTicketWithRadius(TicketType.PORTAL, ChunkPos.containing((BlockPos)blockPos), 3);
        }
    }

    public boolean isInvulnerable() {
        return this.invulnerable;
    }

    public void onInsideBubbleColumn(boolean bl) {
        Entity.handleOnInsideBubbleColumn(this, bl);
    }

    public void onAboveBubbleColumn(boolean bl, BlockPos blockPos) {
        Entity.handleOnAboveBubbleColumn(this, bl, blockPos);
    }

    public static double getViewScale() {
        return viewScale;
    }

    public Component belowNameDisplay() {
        ReadOnlyScoreInfo readOnlyScoreInfo;
        Scoreboard scoreboard = this.level().getScoreboard();
        Objective objective = scoreboard.getDisplayObjective(DisplaySlot.BELOW_NAME);
        if (objective != null && (readOnlyScoreInfo = scoreboard.getPlayerScoreInfo((ScoreHolder)this, objective)) != null) {
            MutableComponent mutableComponent = readOnlyScoreInfo.formatValue(objective.numberFormatOrDefault((NumberFormat)StyledFormat.NO_STYLE));
            return Component.empty().append(mutableComponent).append(CommonComponents.SPACE).append(objective.getDisplayName());
        }
        return null;
    }

    public boolean isIgnoringBlockTriggers() {
        return false;
    }

    public boolean displayFireAnimation() {
        return this.isOnFire() && !this.isSpectator();
    }

    public boolean shouldShowName() {
        return this.isCustomNameVisible();
    }

    public Direction getDirection() {
        Entity entity = this;
        return Direction.fromYRot(P2.Z((Entity)entity));
    }

    public void startSeenByPlayer(ServerPlayer serverPlayer) {
    }

    public void refreshDimensions() {
        boolean bl;
        EntityDimensions entityDimensions;
        EntityDimensions entityDimensions2 = this.dimensions;
        Pose pose = this.getPose();
        this.dimensions = entityDimensions = this.getDimensions(pose);
        this.eyeHeight = entityDimensions.eyeHeight();
        this.reapplyPosition();
        boolean bl2 = bl = entityDimensions.width() <= 4.0f && entityDimensions.height() <= 4.0f;
        if (!(this.level.isClientSide() || this.firstTick || this.noPhysics || !bl || !(entityDimensions.width() > entityDimensions2.width()) && !(entityDimensions.height() > entityDimensions2.height()) || this instanceof Player)) {
            this.fudgePositionAfterSizeChange(entityDimensions2);
        }
    }

    public final boolean hasControllingPassenger() {
        return this.getControllingPassenger() != null;
    }

    protected HoverEvent createHoverEvent() {
        return new HoverEvent.ShowEntity(new HoverEvent.EntityTooltipInfo(this.getType(), this.getUUID(), this.getName()));
    }

    public boolean broadcastToPlayer(ServerPlayer serverPlayer) {
        return true;
    }

    public void stopSeenByPlayer(ServerPlayer serverPlayer) {
    }

    public Entity getRootVehicle() {
        Entity entity = this;
        while (entity.isPassenger()) {
            entity = entity.getVehicle();
        }
        return entity;
    }

    @Deprecated
    protected void fixupDimensions() {
        EntityDimensions entityDimensions;
        Pose pose = this.getPose();
        this.dimensions = entityDimensions = this.getDimensions(pose);
        this.eyeHeight = entityDimensions.eyeHeight();
    }

    public boolean hasIndirectPassenger(Entity entity) {
        if (!entity.isPassenger()) {
            return false;
        }
        Entity entity2 = entity.getVehicle();
        if (entity2 == this) {
            return true;
        }
        return this.hasIndirectPassenger(entity2);
    }

    protected boolean isLocalClientAuthoritative() {
        LivingEntity livingEntity = this.getControllingPassenger();
        return livingEntity != null && livingEntity.isLocalClientAuthoritative();
    }

    public boolean isClientAuthoritative() {
        LivingEntity livingEntity = this.getControllingPassenger();
        return livingEntity != null && livingEntity.isClientAuthoritative();
    }

    public int countPlayerPassengers() {
        return (int)this.getIndirectPassengersStream().filter(entity -> entity instanceof Player).count();
    }

    public Stream<Entity> getSelfAndPassengers() {
        return Stream.concat(Stream.of(this), this.getIndirectPassengersStream());
    }

    public String getStringUUID() {
        return this.stringUUID;
    }

    private void teleportPassengers() {
        this.getSelfAndPassengers().forEach(entity -> {
            for (Entity entity2 : entity.passengers) {
                entity.positionRider(entity2, Entity::snapTo);
            }
        });
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> entityDataAccessor) {
        if (DATA_POSE.equals(entityDataAccessor)) {
            this.refreshDimensions();
        }
    }

    public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> list) {
    }

    public Stream<Entity> getPassengersAndSelf() {
        return Stream.concat(this.passengers.stream().flatMap(Entity::getPassengersAndSelf), Stream.of(this));
    }

    public boolean isEffectiveAi() {
        return this.isLocalInstanceAuthoritative();
    }

    public Entity getControlledVehicle() {
        return this.vehicle != null && this.vehicle.getControllingPassenger() == this ? this.vehicle : null;
    }

    public PushReaction getPistonPushReaction() {
        return PushReaction.NORMAL;
    }

    public double getFluidHeight(TagKey<Fluid> tagKey) {
        return this.fluidInteraction.getFluidHeight(tagKey);
    }

    public boolean ignoreExplosion(Explosion explosion) {
        return false;
    }

    public static void setViewScale(double d) {
        viewScale = d;
    }

    public double getFluidJumpThreshold() {
        return (double)this.getEyeHeight() < 0.4 ? 0.0 : 0.4;
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
        return new ClientboundAddEntityPacket(this, serverEntity);
    }

    public Direction getMotionDirection() {
        return this.getDirection();
    }

    public boolean hasCustomName() {
        return ((Optional)this.entityData.get(DATA_CUSTOM_NAME)).isPresent();
    }

    public float getPreciseBodyRotation(float f) {
        return Mth.lerp((float)f, (float)this.yRotO, (float)this.yRot);
    }

    public Event onAttachedSet(AttachmentType attachmentType2) {
        if (this.attachedChangedListeners == null) {
            this.attachedChangedListeners = new IdentityHashMap();
        }
        return this.attachedChangedListeners.computeIfAbsent(attachmentType2, attachmentType -> EventFactory.createArrayBacked(AttachmentTarget.OnAttachedSet.class, onAttachedSetArray -> (object, object2) -> {
            for (AttachmentTarget.OnAttachedSet onAttachedSet : onAttachedSetArray) {
                onAttachedSet.onAttachedSet(object, object2);
            }
        }));
    }

    public boolean fabric_shouldTryToSync() {
        return !this.level().isClientSide();
    }

    public AttachmentTargetInfo fabric_getSyncTargetInfo() {
        return new AttachmentTargetInfo.EntityTarget(this.id);
    }

    private void acknowledgeSyncedEntry(AttachmentType attachmentType, AttachmentChange attachmentChange) {
        if (attachmentChange == null) {
            if (this.syncedAttachments == null) {
                return;
            }
            this.syncedAttachments.remove(attachmentType);
            if (this.fabric_shouldDeferSync()) {
                if (this.deferredSyncedAttachments == null) {
                    this.deferredSyncedAttachments = Collections.newSetFromMap(new IdentityHashMap());
                }
                this.deferredSyncedAttachments.add(attachmentType);
            }
        } else {
            if (this.syncedAttachments == null) {
                this.syncedAttachments = new IdentityHashMap();
            }
            this.syncedAttachments.put(attachmentType, attachmentChange);
            if (this.fabric_shouldDeferSync()) {
                if (this.deferredSyncedAttachments == null) {
                    this.deferredSyncedAttachments = Collections.newSetFromMap(new IdentityHashMap());
                }
                this.deferredSyncedAttachments.add(attachmentType);
            }
        }
    }

    public void fabric_syncChange(AttachmentType attachmentType, AttachmentChange attachmentChange) {
        if (!this.level().isClientSide()) {
            ServerPlayer serverPlayer2;
            AttachmentSyncPredicate attachmentSyncPredicate = ((AttachmentTypeImpl)attachmentType).syncPredicate();
            Entity entity = this;
            if (entity instanceof ServerPlayer && attachmentSyncPredicate.test((Object)this, (Object)(serverPlayer2 = (ServerPlayer)entity))) {
                AttachmentSync.trySync((AttachmentChange)attachmentChange, (ServerPlayer)serverPlayer2);
            }
            PlayerLookup.tracking((Entity)this).forEach(serverPlayer -> {
                if (attachmentSyncPredicate.test((Object)this, serverPlayer)) {
                    AttachmentSync.trySync((AttachmentChange)attachmentChange, (ServerPlayer)serverPlayer);
                }
            });
        }
    }

    public Object setAttached(AttachmentType attachmentType, Object object) {
        Event event;
        Object object2;
        if (object == null) {
            object2 = this.dataAttachments == null ? null : (Object)this.dataAttachments.remove(attachmentType);
        } else {
            if (this.dataAttachments == null) {
                this.dataAttachments = new IdentityHashMap();
            }
            object2 = this.dataAttachments.put(attachmentType, object);
        }
        if (this.attachedChangedListeners != null && (event = (Event)this.attachedChangedListeners.get(attachmentType)) != null) {
            ((AttachmentTarget.OnAttachedSet)event.invoker()).onAttachedSet(object2, object);
        }
        if (!Objects.equals(object2, object)) {
            this.fabric_markChanged(attachmentType);
            if (this.fabric_shouldTryToSync() && attachmentType.isSynced()) {
                event = new AttachmentChange(this.fabric_getSyncTargetInfo(), attachmentType, object);
                this.acknowledgeSyncedEntry(attachmentType, (AttachmentChange)(object == null ? null : event));
                this.fabric_syncChange(attachmentType, (AttachmentChange)event);
            }
        }
        return object2;
    }

    public Vec3 getRopeHoldPosition(float f) {
        return this.getPosition(f).add(0.0, (double)this.eyeHeight * 0.7, 0.0);
    }

    public void notifyLeashHolder(Leashable leashable) {
    }

    public Vec3[] getQuadLeashHolderOffsets() {
        return Leashable.createQuadLeashOffsets((Entity)this, (double)0.0, (double)0.5, (double)0.5, (double)0.0);
    }

    public ItemStack getWeaponItem() {
        return null;
    }

    public Vec3 trackingPosition() {
        return this.position();
    }

    public void recreateFromPacket(ClientboundAddEntityPacket clientboundAddEntityPacket) {
        int n = clientboundAddEntityPacket.getId();
        double d = clientboundAddEntityPacket.getX();
        double d2 = clientboundAddEntityPacket.getY();
        double d3 = clientboundAddEntityPacket.getZ();
        this.syncPacketPositionCodec(d, d2, d3);
        this.snapTo(d, d2, d3, clientboundAddEntityPacket.getYRot(), clientboundAddEntityPacket.getXRot());
        this.setId(n);
        this.setUUID(clientboundAddEntityPacket.getUUID());
        this.setDeltaMovement(clientboundAddEntityPacket.getMovement());
    }

    protected void unsetRemoved() {
        this.removalReason = null;
    }

    public boolean mayInteract(ServerLevel serverLevel, BlockPos blockPos) {
        return true;
    }

    public void setIsInPowderSnow(boolean bl) {
        this.isInPowderSnow = bl;
    }

    public boolean isFlyingVehicle() {
        return false;
    }

    public void notifyLeasheeRemoved(Leashable leashable) {
    }

    public BlockState getInBlockState() {
        if (this.inBlockState == null) {
            this.inBlockState = this.level().getBlockState(this.blockPosition());
        }
        return this.inBlockState;
    }

    public boolean supportQuadLeashAsHolder() {
        return false;
    }

    public ItemStack getPickResult() {
        return null;
    }

    public void addDeltaMovement(Vec3 vec3) {
        if (vec3.isFinite()) {
            this.setDeltaMovement(this.getDeltaMovement().add(vec3));
        }
    }

    public boolean isAlwaysTicking() {
        return false;
    }

    protected void applyImplicitComponents(DataComponentGetter dataComponentGetter) {
        this.applyImplicitComponentIfPresent(dataComponentGetter, DataComponents.CUSTOM_NAME);
        this.applyImplicitComponentIfPresent(dataComponentGetter, DataComponents.CUSTOM_DATA);
    }

    public void setLevelCallback(EntityInLevelCallback entityInLevelCallback) {
        this.levelCallback = entityInLevelCallback;
    }

    @Contract(value="_,!null->!null;_,_->_")
    protected static <T> T castComponentValue(DataComponentType<T> dataComponentType, Object object) {
        return (T)object;
    }

    public void registerDebugValues(ServerLevel serverLevel, DebugValueSource.Registration registration) {
        this.handler$zef000$fabric-debug-api-v1$addDebugValues(serverLevel, registration, null);
    }

    protected <T> boolean applyImplicitComponent(DataComponentType<T> dataComponentType, T t) {
        if (dataComponentType == DataComponents.CUSTOM_NAME) {
            this.setCustomName((Component)Entity.castComponentValue(DataComponents.CUSTOM_NAME, t));
            return true;
        }
        if (dataComponentType == DataComponents.CUSTOM_DATA) {
            this.customData = (CustomData)Entity.castComponentValue(DataComponents.CUSTOM_DATA, t);
            return true;
        }
        return false;
    }

    public AABB getFluidInteractionBox() {
        double d = 0.001;
        AABB aABB = this.getBoundingBox().deflate(0.001);
        Entity entity = this.getVehicle();
        if (entity != null) {
            aABB = entity.modifyPassengerFluidInteractionBox(aABB);
        }
        return aABB;
    }

    public boolean shouldBeSaved() {
        if (this.removalReason != null && !this.removalReason.shouldSave()) {
            return false;
        }
        if (this.isPassenger()) {
            return false;
        }
        return !this.isVehicle() || !this.hasExactlyOnePlayerPassenger();
    }

    public void checkDespawn() {
    }

    public Vec3 getKnownSpeed() {
        LivingEntity livingEntity = this.getControllingPassenger();
        if (livingEntity instanceof Player) {
            Player player = (Player)((Object)livingEntity);
            if (this.isAlive()) {
                return player.getKnownSpeed();
            }
        }
        return this.lastKnownSpeed;
    }

    public Object getAttached(AttachmentType attachmentType) {
        return this.dataAttachments == null ? null : this.dataAttachments.get(attachmentType);
    }

    public Vec3 getKnownMovement() {
        LivingEntity livingEntity = this.getControllingPassenger();
        if (livingEntity instanceof Player) {
            Player player = (Player)((Object)livingEntity);
            if (this.isAlive()) {
                return player.getKnownMovement();
            }
        }
        return this.getDeltaMovement();
    }

    public void fabric_setSpawnReason(EntitySpawnReason entitySpawnReason) {
        this.fabric_spawnReason = entitySpawnReason;
    }

    public Map fabric_getAttachments() {
        return this.dataAttachments;
    }

    public void fabric_setLoadedFromDisk(boolean bl) {
        this.fabric_isLoadedFromDisk = bl;
    }

    public EntitySpawnReason spawnReason() {
        return this.fabric_spawnReason;
    }

    private void acknowledgeSynced(AttachmentType attachmentType, Object object) {
        this.acknowledgeSyncedEntry(attachmentType, new AttachmentChange(this.fabric_getSyncTargetInfo(), attachmentType, object));
    }

    public RegistryAccess fabric_getRegistryAccess() {
        return this.level().registryAccess();
    }

    public boolean hasAttached(AttachmentType attachmentType) {
        return this.dataAttachments != null && this.dataAttachments.containsKey(attachmentType);
    }

    public PermissionContext getPermissionContext() {
        return this.context;
    }

    public void fabric_updateSyncTarget(AttachmentTargetInfo attachmentTargetInfo, AttachmentTargetInfo attachmentTargetInfo2) {
        if (this.syncedAttachments == null) {
            return;
        }
        this.syncedAttachments.replaceAll((attachmentType, attachmentChange) -> {
            if (attachmentChange.targetInfo().equals((Object)attachmentTargetInfo)) {
                return attachmentChange.withNewTarget(attachmentTargetInfo2);
            }
            return attachmentChange;
        });
    }

    public boolean isLoadedFromDisk() {
        return this.fabric_isLoadedFromDisk;
    }

    public void callDoWaterSplashEffect() {
        this.doWaterSplashEffect();
    }

    public boolean hasMovedHorizontallyRecently() {
        return Math.abs(this.lastKnownSpeed.horizontalDistance()) > (double)1.0E-5f;
    }

    private void applyMovementEmissionAndPlaySound(MovementEmission movementEmission, Vec3 vec3, BlockPos blockPos, BlockState blockState) {
        float f = 0.6f;
        float f2 = (float)(vec3.length() * (double)0.6f);
        float f3 = (float)(vec3.horizontalDistance() * (double)0.6f);
        BlockPos blockPos2 = this.getOnPos();
        BlockState blockState2 = this.level().getBlockState(blockPos2);
        boolean bl = this.isStateClimbable(blockState2);
        this.moveDist += bl ? f2 : f3;
        this.flyDist += f2;
        if (this.moveDist > this.nextStep && !blockState2.isAir()) {
            boolean bl2 = blockPos2.equals((Object)blockPos);
            boolean bl3 = this.vibrationAndSoundEffectsFromBlock(blockPos, blockState, movementEmission.emitsSounds(), bl2, vec3);
            if (!bl2) {
                bl3 |= this.vibrationAndSoundEffectsFromBlock(blockPos2, blockState2, false, movementEmission.emitsEvents(), vec3);
            }
            if (bl3) {
                this.nextStep = this.nextStep();
            } else if (this.isInWater()) {
                this.nextStep = this.nextStep();
                if (movementEmission.emitsSounds()) {
                    this.waterSwimSound();
                }
                if (movementEmission.emitsEvents()) {
                    this.gameEvent((Holder<GameEvent>)GameEvent.SWIM);
                }
            }
        } else if (blockState2.isAir()) {
            this.processFlappingMovement();
        }
    }

    protected void applyEffectsFromBlocksForLastMovements() {
        this.applyEffectsFromBlocks(this.finalMovementsThisTick);
    }

    public void removeLatestMovementRecording() {
        if (!this.movementThisTick.isEmpty()) {
            this.movementThisTick.removeLast();
        }
    }

    protected void playEntityOnFireExtinguishedSound() {
        if (!this.level.isClientSide()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXTINGUISH_FIRE, this.getSoundSource(), 0.7f, 1.6f + (this.random.nextFloat() - this.random.nextFloat()) * 0.4f);
        }
    }

    public final boolean isLocalInstanceAuthoritative() {
        if (this.level.isClientSide()) {
            return this.isLocalClientAuthoritative();
        }
        return !this.isClientAuthoritative();
    }

    public BlockPos getBlockPosBelowThatAffectsMyMovement() {
        return this.getOnPos(0.500001f);
    }

    private boolean vibrationAndSoundEffectsFromBlock(BlockPos blockPos, BlockState blockState, boolean bl, boolean bl2, Vec3 vec3) {
        if (blockState.isAir()) {
            return false;
        }
        boolean bl3 = this.isStateClimbable(blockState);
        if ((this.onGround() || bl3 || this.isCrouching() && vec3.y == 0.0 || this.isOnRails()) && !this.isSwimming()) {
            if (bl) {
                this.walkingStepSound(blockPos, blockState);
            }
            if (bl2) {
                this.level().gameEvent((Holder)GameEvent.STEP, this.position(), GameEvent.Context.of((Entity)this, (BlockState)blockState));
            }
            return true;
        }
        return false;
    }

    private double applyPistonMovementRestriction(Direction.Axis axis, double d) {
        int n = axis.ordinal();
        double d2 = Mth.clamp((double)(d + this.pistonDeltas[n]), (double)-0.51, (double)0.51);
        d = d2 - this.pistonDeltas[n];
        this.pistonDeltas[n] = d2;
        return d;
    }

    private static List<VoxelShape> collectCollidersIgnoringWorldBorder(CollisionContext collisionContext, Level level, List<VoxelShape> list, AABB aABB) {
        ImmutableList.Builder builder = ImmutableList.builderWithExpectedSize((int)(list.size() + 1));
        if (!list.isEmpty()) {
            builder.addAll(list);
        }
        builder.addAll(level.getBlockCollisionsFromContext(collisionContext, aABB));
        return builder.build();
    }

    private static List<VoxelShape> collectCollidersIgnoringWorldBorder(Entity entity, Level level, List<VoxelShape> list, AABB aABB) {
        boolean bl;
        ImmutableList.Builder builder = ImmutableList.builderWithExpectedSize((int)(list.size() + 1));
        if (!list.isEmpty()) {
            builder.addAll(list);
        }
        WorldBorder worldBorder = level.getWorldBorder();
        boolean bl2 = bl = entity != null && worldBorder.isInsideCloseToBorder(entity, aABB);
        if (bl) {
            builder.add((Object)worldBorder.getCollisionShape());
        }
        builder.addAll(level.getBlockCollisions(entity, aABB));
        return builder.build();
    }

    private static float[] collectCandidateStepUpHeights(AABB aABB, List<VoxelShape> list, float f, float f2) {
        FloatArraySet floatArraySet = new FloatArraySet(4);
        block0: for (VoxelShape voxelShape : list) {
            DoubleList doubleList = voxelShape.getCoords(Direction.Axis.Y);
            DoubleListIterator doubleListIterator = doubleList.iterator();
            while (doubleListIterator.hasNext()) {
                double d = (Double)doubleListIterator.next();
                float f3 = (float)(d - aABB.minY);
                if (f3 < 0.0f || f3 == f2) continue;
                if (f3 > f) continue block0;
                floatArraySet.add(f3);
            }
        }
        Object object = floatArraySet.toFloatArray();
        FloatArrays.unstableSort((float[])object);
        return object;
    }

    private void restituteMovementAfterCollisions(BlockState blockState, boolean bl, boolean bl2, Vec3 vec3) {
        boolean bl3;
        Vec3 vec32;
        double d = this.isSuppressingBounce() ? 0.0 : this.getEntityBounciness();
        Vec3 vec33 = vec32 = this.getDeltaMovement();
        if (bl) {
            vec33 = vec33.with(Direction.Axis.X, -vec32.x * d);
        }
        if (bl2) {
            vec33 = vec33.with(Direction.Axis.Z, -vec32.z * d);
        }
        boolean bl4 = bl3 = d > 0.0 && (bl || bl2);
        if (this.verticalCollision) {
            double d2;
            double d3;
            if (this.verticalCollisionBelow) {
                double d4 = d = -vec32.y < this.getEffectiveGravity() || this.isSuppressingBounce() || blockState.is(BlockTags.SUPPRESSES_BOUNCE) ? 0.0 : Math.max(d, this.getBlockBounciness(blockState.getBlock()));
            }
            if (d > 0.0) {
                double d5 = vec3.y / vec32.y;
                d3 = d5 * this.getEffectiveGravity();
                d2 = Mth.lerp((double)d5, (double)1.0, (double)this.getAirDrag());
                bl3 = true;
            } else {
                d3 = 0.0;
                d2 = 1.0;
            }
            vec33 = vec33.with(Direction.Axis.Y, (d3 - vec32.y) * d2 * d);
        }
        if (bl3) {
            this.gameEvent((Holder<GameEvent>)GameEvent.BOUNCE);
            this.syncPosition = true;
        }
        this.setDeltaMovement(vec33);
    }

    public boolean onGround() {
        return this.onGround;
    }

    protected float nextStep() {
        return (int)this.moveDist + 1;
    }

    public boolean isOnRails() {
        return false;
    }

    public boolean isVehicle() {
        return !this.passengers.isEmpty();
    }

    public Pose getPose() {
        return (Pose)this.entityData.get(DATA_POSE);
    }

    public final void setRemoved(RemovalReason removalReason) {
        if (this.removalReason == null) {
            this.removalReason = removalReason;
        }
        if (this.removalReason.shouldDestroy()) {
            this.stopRiding();
        }
        this.getPassengers().forEach(Entity::stopRiding);
        this.levelCallback.onRemove(removalReason);
        this.onRemoval(removalReason);
    }

    public void turn(double d, double d2) {
        u9 u92;
        b b2 = new b(true);
        if (this == V3.p.player && (u92 = (u9)_P.H(u9.class)) != null && u92.L()) {
            u92.w(d, d2);
            b2.c(true);
        }
        if (b2.a()) {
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

    public Set<String> entityTags() {
        return this.tags;
    }

    public BlockPos getOnPos() {
        return this.getOnPos(1.0E-5f);
    }

    protected BlockPos getOnPos(float f) {
        if (this.mainSupportingBlockPos.isPresent()) {
            BlockPos blockPos = this.mainSupportingBlockPos.get();
            if (f > 1.0E-5f) {
                BlockState blockState = this.level().getBlockState(blockPos);
                if ((double)f <= 0.5 && blockState.is(BlockTags.FENCES) || blockState.is(BlockTags.WALLS) || blockState.getBlock() instanceof FenceGateBlock) {
                    return blockPos;
                }
                return blockPos.atY(Mth.floor((double)(this.position.y - (double)f)));
            }
            return blockPos;
        }
        int n = Mth.floor((double)this.position.x);
        int n2 = Mth.floor((double)(this.position.y - (double)f));
        int n3 = Mth.floor((double)this.position.z);
        return new BlockPos(n, n2, n3);
    }

    public boolean isOnFire() {
        boolean bl = this.level() != null && this.level().isClientSide();
        return !this.fireImmune() && (this.remainingFireTicks > 0 || bl && this.getSharedFlag(0));
    }

    protected void setRot(float f, float f2) {
        this.setYRot(f % 360.0f);
        this.setXRot(f2 % 360.0f);
    }

    public PlayerTeam getTeam() {
        return this.level().getScoreboard().getPlayersTeam(this.getScoreboardName());
    }

    public boolean addTag(String string) {
        if (this.tags.size() >= 1024) {
            return false;
        }
        return this.tags.add(string);
    }

    public boolean hasPose(Pose pose) {
        return this.getPose() == pose;
    }

    public void clearFire() {
        this.setRemainingFireTicks(Math.min(0, this.getRemainingFireTicks()));
    }

    public boolean isInLava() {
        b b2 = new b(true);
        uE uE2 = (uE)_P.H(uE.class);
        if (this == V3.p.player && uE2 != null && uE2.L()) {
            b2.d((Object)false);
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        return !this.firstTick && this.fluidInteraction.isInFluid(FluidTags.LAVA);
    }

    public void setPos(double d, double d2, double d3) {
        this.setPosRaw(d, d2, d3);
        this.setBoundingBox(this.makeBoundingBox());
    }

    public final void setPos(Vec3 vec3) {
        this.setPos(vec3.x(), vec3.y(), vec3.z());
    }

    public final void setPosRaw(double d, double d2, double d3) {
        if (this.position.x != d || this.position.y != d2 || this.position.z != d3) {
            Level level;
            this.position = new Vec3(d, d2, d3);
            int n = Mth.floor((double)d);
            int n2 = Mth.floor((double)d2);
            int n3 = Mth.floor((double)d3);
            if (n != this.blockPosition.getX() || n2 != this.blockPosition.getY() || n3 != this.blockPosition.getZ()) {
                this.blockPosition = new BlockPos(n, n2, n3);
                this.inBlockState = null;
                if (SectionPos.blockToSectionCoord((int)n) != this.chunkPosition.x() || SectionPos.blockToSectionCoord((int)n3) != this.chunkPosition.z()) {
                    this.chunkPosition = ChunkPos.containing((BlockPos)this.blockPosition);
                }
            }
            this.levelCallback.onMove();
            if (!this.firstTick && (level = this.level) instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel)level;
                if (!this.isRemoved()) {
                    Entity entity = this;
                    if (entity instanceof WaypointTransmitter && (level = (WaypointTransmitter)entity).isTransmittingWaypoint()) {
                        serverLevel.getWaypointManager().updateWaypoint((WaypointTransmitter)level);
                    }
                    if ((entity = this) instanceof ServerPlayer && (level = (ServerPlayer)entity).isReceivingWaypoints() && level.connection != null) {
                        serverLevel.getWaypointManager().updatePlayer((ServerPlayer)level);
                    }
                }
            }
        }
    }

    public Entity getVehicle() {
        return this.vehicle;
    }

    public void lavaHurt() {
        ServerLevel serverLevel;
        if (this.fireImmune()) {
            return;
        }
        Level level = this.level();
        if (level instanceof ServerLevel && this.hurtServer(serverLevel = (ServerLevel)level, this.damageSources().lava(), 4.0f) && this.shouldPlayLavaHurtSound() && !this.isSilent()) {
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_BURN, this.getSoundSource(), 0.4f, 2.0f + this.random.nextFloat() * 0.4f);
        }
    }

    public final double getGravity() {
        return this.isNoGravity() ? 0.0 : this.getDefaultGravity();
    }

    public void setYRot(float f) {
        if (!Float.isFinite(f)) {
            Util.logAndPauseIfInIde((String)("Invalid entity rotation: " + f + ", discarding."));
            return;
        }
        this.yRot = f;
    }

    public abstract boolean hurtServer(ServerLevel var1, DamageSource var2, float var3);

    public void playSound(SoundEvent soundEvent) {
        if (!this.isSilent()) {
            this.playSound(soundEvent, 1.0f, 1.0f);
        }
    }

    public void playSound(SoundEvent soundEvent, float f, float f2) {
        if (!this.isSilent()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), soundEvent, this.getSoundSource(), f, f2);
        }
    }

    public boolean isInWater() {
        b b2 = new b(true);
        uE uE2 = (uE)_P.H(uE.class);
        if (this == V3.p.player && uE2 != null && uE2.L()) {
            b2.d((Object)false);
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        return this.wasTouchingWater;
    }

    public boolean isFreezing() {
        return this.getTicksFrozen() > 0;
    }

    public boolean isSilent() {
        return (Boolean)this.entityData.get(DATA_SILENT);
    }

    public void lavaIgnite() {
        if (this.fireImmune()) {
            return;
        }
        this.igniteForSeconds(15.0f);
    }

    public boolean isFree(double d, double d2, double d3) {
        return this.isFree(this.getBoundingBox().move(d, d2, d3));
    }

    private boolean isFree(AABB aABB) {
        return this.level().noCollision(this, aABB) && !this.level().containsAnyLiquid(aABB);
    }

    public final void unRide() {
        if (this.isVehicle()) {
            this.ejectPassengers();
        }
        if (this.isPassenger()) {
            this.stopRiding();
        }
    }

    public float getXRot(float f) {
        if (f == 1.0f) {
            return this.getXRot();
        }
        return Mth.lerp((float)f, (float)this.xRotO, (float)this.getXRot());
    }

    public float getXRot() {
        return this.xRot;
    }

    public void baseTick() {
        ServerLevel serverLevel;
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("entityBaseTick");
        this.computeSpeed();
        this.inBlockState = null;
        if (this.isPassenger() && this.getVehicle().isRemoved()) {
            this.stopRiding();
        }
        if (this.boardingCooldown > 0) {
            --this.boardingCooldown;
        }
        this.handlePortal();
        if (this.canSpawnSprintParticle()) {
            this.spawnSprintParticle();
        }
        this.wasInPowderSnow = this.isInPowderSnow;
        this.isInPowderSnow = false;
        this.wasEyeInWater = this.isEyeInFluid((TagKey<Fluid>)FluidTags.WATER);
        this.updateFluidInteraction();
        this.updateSwimming();
        Level level = this.level();
        if (level instanceof ServerLevel) {
            serverLevel = (ServerLevel)level;
            if (this.remainingFireTicks > 0) {
                if (this.fireImmune()) {
                    this.clearFire();
                } else {
                    if (this.remainingFireTicks % 20 == 0 && !this.isInLava()) {
                        this.hurtServer(serverLevel, this.damageSources().onFire(), 1.0f);
                    }
                    this.setRemainingFireTicks(this.remainingFireTicks - 1);
                }
            }
        } else {
            this.clearFire();
        }
        if (this.isInLava()) {
            this.fallDistance *= 0.5;
        }
        this.checkBelowWorld();
        if (!this.level().isClientSide()) {
            this.setSharedFlagOnFire(this.remainingFireTicks > 0);
        }
        this.firstTick = false;
        level = this.level();
        if (level instanceof ServerLevel) {
            serverLevel = (ServerLevel)level;
            if (this instanceof Leashable) {
                Leashable.tickLeash((ServerLevel)serverLevel, (Entity)((Entity)((Leashable)this)));
            }
        }
        profilerFiller.pop();
    }

    public void setPose(Pose pose) {
        this.entityData.set(DATA_POSE, (Object)pose);
    }

    public void setXRot(float f) {
        if (!Float.isFinite(f)) {
            Util.logAndPauseIfInIde((String)("Invalid entity rotation: " + f + ", discarding."));
            return;
        }
        this.xRot = Math.clamp(f % 360.0f, -90.0f, 90.0f);
    }

    private boolean isInRain() {
        BlockPos blockPos = this.blockPosition();
        return this.level().isRainingAt(blockPos) || this.level().isRainingAt(BlockPos.containing((double)blockPos.getX(), (double)this.getBoundingBox().maxY, (double)blockPos.getZ()));
    }

    public Holder<EntityType<?>> typeHolder() {
        return this.type.builtInRegistryHolder();
    }

    protected float getAirDrag() {
        return 0.98f;
    }

    public void stopRiding() {
        this.removeVehicle();
    }

    public boolean isInFluid(TagKey tagKey) {
        if (tagKey == FluidTags.WATER) {
            return this.isInWater();
        }
        if (tagKey == FluidTags.LAVA) {
            return this.isInLava();
        }
        return this.wasTouchingCustomFluid.contains(tagKey);
    }

    public void absSnapTo(double d, double d2, double d3, float f, float f2) {
        this.absSnapTo(d, d2, d3);
        this.absSnapRotationTo(f, f2);
    }

    public void absSnapTo(double d, double d2, double d3) {
        double d4 = Mth.clamp((double)d, (double)-3.0E7, (double)3.0E7);
        double d5 = Mth.clamp((double)d3, (double)-3.0E7, (double)3.0E7);
        this.xo = d4;
        this.yo = d2;
        this.zo = d5;
        this.setPos(d4, d2, d5);
    }

    private void setOldPos(Vec3 vec3) {
        this.xo = this.xOld = vec3.x;
        this.yo = this.yOld = vec3.y;
        this.zo = this.zOld = vec3.z;
    }

    protected void setOldPos() {
        this.setOldPos(this.position);
    }

    public boolean isSwimming() {
        return this.getSharedFlag(4);
    }

    public boolean isPushable() {
        return false;
    }

    protected void markHurt() {
        this.hurtMarked = true;
    }

    public boolean isInLiquid() {
        return this.modifyReturnValue$zca000$fabric-content-registries-v0$checkForCustomFluids(this.isInWater() || this.isInLava());
    }

    public boolean hurtClient(DamageSource damageSource) {
        return false;
    }

    public float maxUpStep() {
        return 0.0f;
    }

    public double getEyeY() {
        return this.position.y + (double)this.eyeHeight;
    }

    protected boolean isFlapping() {
        return false;
    }

    public final int getBlockZ() {
        return this.blockPosition.getZ();
    }

    public boolean isInClouds() {
        if (ARGB.alpha((int)((Integer)this.level.environmentAttributes().getValue(EnvironmentAttributes.CLOUD_COLOR, this.position()))) == 0) {
            return false;
        }
        float f = ((Float)this.level.environmentAttributes().getValue(EnvironmentAttributes.CLOUD_HEIGHT, this.position())).floatValue();
        if (this.getY() + (double)this.getBbHeight() < (double)f) {
            return false;
        }
        float f2 = f + 4.0f;
        return this.getY() <= (double)f2;
    }

    public void snapTo(Vec3 vec3) {
        this.snapTo(vec3.x, vec3.y, vec3.z);
    }

    public void snapTo(Vec3 vec3, float f, float f2) {
        this.snapTo(vec3.x, vec3.y, vec3.z, f, f2);
    }

    public void snapTo(BlockPos blockPos, float f, float f2) {
        this.snapTo(Vec3.atBottomCenterOf((Vec3i)blockPos), f, f2);
    }

    public void snapTo(double d, double d2, double d3) {
        this.snapTo(d, d2, d3, this.getYRot(), this.getXRot());
    }

    public void snapTo(double d, double d2, double d3, float f, float f2) {
        this.setPosRaw(d, d2, d3);
        this.setYRot(f);
        this.setXRot(f2);
        this.setOldPosAndRot();
        this.reapplyPosition();
    }

    public void setOldRot() {
        this.setOldRot(this.getYRot(), this.getXRot());
    }

    private void setOldRot(float f, float f2) {
        this.yRotO = f;
        this.xRotO = f2;
    }

    public final int getBlockX() {
        return this.blockPosition.getX();
    }

    protected void onFlap() {
    }

    public void setSilent(boolean bl) {
        this.entityData.set(DATA_SILENT, (Object)bl);
    }

    protected boolean canRide(Entity entity) {
        return !this.isShiftKeyDown() && this.boardingCooldown <= 0;
    }

    public boolean isDiscrete() {
        return this.isShiftKeyDown();
    }

    public boolean isInWall() {
        if (this.noPhysics) {
            return false;
        }
        float f = this.dimensions.width() * 0.8f;
        AABB aABB = AABB.ofSize((Vec3)this.getEyePosition(), (double)f, (double)1.0E-6, (double)f);
        return BlockPos.betweenClosedStream((AABB)aABB).anyMatch(blockPos -> {
            BlockState blockState = this.level().getBlockState(blockPos);
            return !blockState.isAir() && blockState.isSuffocating((BlockGetter)this.level(), blockPos) && Shapes.joinIsNotEmpty((VoxelShape)blockState.getCollisionShape((BlockGetter)this.level(), blockPos).move((Vec3i)blockPos), (VoxelShape)Shapes.create((AABB)aABB), (BooleanOp)BooleanOp.AND);
        });
    }

    public boolean isAlliedTo(Team team) {
        if (this.getTeam() != null) {
            return this.getTeam().isAlliedTo(team);
        }
        return false;
    }

    public final boolean isAlliedTo(Entity entity) {
        if (entity == null) {
            return false;
        }
        return this == entity || this.considersEntityAsAlly(entity) || entity.considersEntityAsAlly(this);
    }

    public void thunderHit(ServerLevel serverLevel, LightningBolt lightningBolt) {
        this.setRemainingFireTicks(this.remainingFireTicks + 1);
        if (this.remainingFireTicks == 0) {
            this.igniteForSeconds(8.0f);
        }
        this.hurtServer(serverLevel, this.damageSources().lightningBolt(), 5.0f);
    }

    public void lerpMotion(Vec3 vec3) {
        this.setDeltaMovement(vec3);
    }

    public void lerpHeadTo(float f, int n) {
        this.setYHeadRot(f);
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public InteractionResult interact(Player player, InteractionHand interactionHand, Vec3 vec3) {
        Object object;
        ItemStack itemStack;
        Entity entity;
        if (!this.level().isClientSide() && player.isSecondaryUseActive() && (entity = this) instanceof Leashable && (itemStack = (Leashable)entity).canBeLeashed() && this.isAlive() && (!((object = this) instanceof LivingEntity) || !((LivingEntity)(entity = (LivingEntity)object)).isBaby()) && !(object = Leashable.leashableInArea((Entity)this, leashable -> leashable.getLeashHolder() == player)).isEmpty()) {
            boolean bl = false;
            Iterator iterator = object.iterator();
            while (iterator.hasNext()) {
                Leashable leashable2 = (Leashable)iterator.next();
                if (!leashable2.canHaveALeashAttachedTo(this)) continue;
                leashable2.setLeashedTo(this, true);
                bl = true;
            }
            if (bl) {
                this.level().gameEvent((Holder)GameEvent.ENTITY_ACTION, this.blockPosition(), GameEvent.Context.of((Entity)((Object)player)));
                this.playSound(SoundEvents.LEAD_TIED);
                return InteractionResult.SUCCESS_SERVER.withoutItem();
            }
        }
        if ((itemStack = player.getItemInHand(interactionHand)).is(Items.SHEARS) && this.shearOffAllLeashConnections(player)) {
            itemStack.hurtAndBreak(1, (LivingEntity)((Object)player), interactionHand);
            return InteractionResult.SUCCESS;
        }
        object = this;
        if (object instanceof Mob) {
            entity = (Mob)object;
            if (itemStack.is(Items.SHEARS) && entity.canShearEquipment(player) && !player.isSecondaryUseActive() && entity.attemptToShearEquipment(player, interactionHand, itemStack)) {
                return InteractionResult.SUCCESS;
            }
        }
        if (this.isAlive() && (object = this) instanceof Leashable) {
            entity = (Leashable)object;
            if (entity.getLeashHolder() == player) {
                if (!this.level().isClientSide()) {
                    if (player.hasInfiniteMaterials()) {
                        entity.removeLeash();
                    } else {
                        entity.dropLeash();
                    }
                    this.gameEvent((Holder<GameEvent>)GameEvent.ENTITY_INTERACT, (Entity)((Object)player));
                    this.playSound(SoundEvents.LEAD_UNTIED);
                }
                return InteractionResult.SUCCESS.withoutItem();
            }
            object = player.getItemInHand(interactionHand);
            if (object.is((Object)Items.LEAD) && !(entity.getLeashHolder() instanceof Player)) {
                if (this.level().isClientSide()) {
                    return InteractionResult.CONSUME;
                }
                if (entity.canHaveALeashAttachedTo((Entity)((Object)player))) {
                    if (entity.isLeashed()) {
                        entity.dropLeash();
                    }
                    entity.setLeashedTo((Entity)((Object)player), true);
                    this.playSound(SoundEvents.LEAD_TIED);
                    ((ItemStack)object).shrink(1);
                    return InteractionResult.SUCCESS_SERVER;
                }
            }
        }
        return InteractionResult.PASS;
    }

    public boolean isPickable() {
        return false;
    }

    public void rideTick() {
        this.setDeltaMovement(Vec3.ZERO);
        this.tick();
        if (!this.isPassenger()) {
            return;
        }
        this.getVehicle().positionRider(this);
    }

    public Vec3 getForward() {
        return Vec3.directionFromRotation((Vec2)this.getRotationVector());
    }

    public final float getBbWidth() {
        return this.dimensions.width();
    }

    public double getRandomX(double d) {
        return this.getX((2.0 * this.random.nextDouble() - 1.0) * d);
    }

    public double getRandomZ(double d) {
        return this.getZ((2.0 * this.random.nextDouble() - 1.0) * d);
    }

    public void dismountTo(double d, double d2, double d3) {
        this.teleportTo(d, d2, d3);
    }

    public ProjectileDeflection deflection(Projectile projectile) {
        return this.is(EntityTypeTags.DEFLECTS_PROJECTILES) ? ProjectileDeflection.REVERSE : ProjectileDeflection.NONE;
    }

    public boolean canFreeze() {
        return !this.is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES);
    }

    public final int getBlockY() {
        return this.blockPosition.getY();
    }

    public boolean canSprint() {
        return false;
    }

    public double getRandomY() {
        return this.getY(this.random.nextDouble());
    }

    public double getRandomY(double d) {
        return this.getY((2.0 * this.random.nextDouble() - 1.0) * d);
    }

    public void teleportTo(double d, double d2, double d3) {
        if (!(this.level() instanceof ServerLevel)) {
            return;
        }
        this.snapTo(d, d2, d3, this.getYRot(), this.getXRot());
        this.teleportPassengers();
    }

    public boolean teleportTo(ServerLevel serverLevel, double d, double d2, double d3, Set<Relative> set, float f, float f2, boolean bl) {
        Entity entity = this.teleport(new TeleportTransition(serverLevel, new Vec3(d, d2, d3), Vec3.ZERO, f, f2, set, TeleportTransition.DO_NOTHING));
        return entity != null;
    }

    public void onRemoval(RemovalReason removalReason) {
    }

    public boolean fireImmune() {
        return this.getType().fireImmune();
    }

    @Deprecated
    public final void hurt(DamageSource damageSource, float f) {
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            this.hurtServer(serverLevel, damageSource, f);
        }
    }

    public float mirror(Mirror mirror) {
        float f = Mth.wrapDegrees((float)this.getYRot());
        return switch (1.$SwitchMap$net$minecraft$world$level$block$Mirror[mirror.ordinal()]) {
            case 1 -> -f;
            case 2 -> 180.0f - f;
            default -> f;
        };
    }

    public void gameEvent(Holder<GameEvent> holder, Entity entity) {
        this.level().gameEvent(entity, holder, this.position);
    }

    public void gameEvent(Holder<GameEvent> holder) {
        this.gameEvent(holder, this);
    }

    public float getYRot(float f) {
        if (f == 1.0f) {
            return this.getYRot();
        }
        return Mth.rotLerp((float)f, (float)this.yRotO, (float)this.getYRot());
    }

    public float getYRot() {
        return this.yRot;
    }

    public float distanceTo(Entity entity) {
        float f = (float)(this.getX() - entity.getX());
        float f2 = (float)(this.getY() - entity.getY());
        float f3 = (float)(this.getZ() - entity.getZ());
        return Mth.sqrt((float)(f * f + f2 * f2 + f3 * f3));
    }

    public boolean closerThan(Entity entity, double d) {
        return this.position().closerThan((Position)entity.position(), d);
    }

    public boolean closerThan(Entity entity, double d, double d2) {
        double d3 = entity.getX() - this.getX();
        double d4 = entity.getY() - this.getY();
        double d5 = entity.getZ() - this.getZ();
        return Mth.lengthSquared((double)d3, (double)d5) < Mth.square((double)d) && Mth.square((double)d4) < Mth.square((double)d2);
    }
}