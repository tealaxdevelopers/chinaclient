 

















package net.minecraft.world.entity.player;

import a.ER;
import a.Jd;
import a.Js;
import a.P2;
import a.TU;
import a.V3;
import a._P;
import a.hv;
import a.uE;
import b.b;
import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.math.IntMath;
import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.server.players.NameAndId;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;
import net.minecraft.world.Container;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.warden.WardenSpawnTracker;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.vehicle.minecart.MinecartCommandBlock;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.entity.TestBlockEntity;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.entity.UniquelyIdentifyable;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public abstract class Player
extends Avatar
implements ContainerUser {
    public static final int MAX_HEALTH = 20;
    public static final int SLEEP_DURATION = 100;
    public static final int WAKE_UP_DURATION = 10;
    public static final int ENDER_SLOT_OFFSET = 200;
    public static final int HELD_ITEM_SLOT = 499;
    public static final int CRAFTING_SLOT_OFFSET = 500;
    public static final float DEFAULT_BLOCK_INTERACTION_RANGE = 4.5f;
    public static final float DEFAULT_ENTITY_INTERACTION_RANGE = 3.0f;
    private static final EntityDataAccessor<Float> DATA_PLAYER_ABSORPTION_ID = SynchedEntityData.defineId(Player.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_SCORE_ID = SynchedEntityData.defineId(Player.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<OptionalInt> DATA_SHOULDER_PARROT_LEFT = SynchedEntityData.defineId(Player.class, (EntityDataSerializer)EntityDataSerializers.OPTIONAL_UNSIGNED_INT);
    private static final EntityDataAccessor<OptionalInt> DATA_SHOULDER_PARROT_RIGHT = SynchedEntityData.defineId(Player.class, (EntityDataSerializer)EntityDataSerializers.OPTIONAL_UNSIGNED_INT);
    private static final short DEFAULT_SLEEP_TIMER = 0;
    private static final float DEFAULT_EXPERIENCE_PROGRESS = 0.0f;
    private static final int DEFAULT_EXPERIENCE_LEVEL = 0;
    private static final int DEFAULT_TOTAL_EXPERIENCE = 0;
    private static final int NO_ENCHANTMENT_SEED = 0;
    private static final int DEFAULT_SELECTED_SLOT = 0;
    private static final int DEFAULT_SCORE = 0;
    public static final float CREATIVE_ENTITY_INTERACTION_RANGE_MODIFIER_VALUE = 2.0f;
    private final Inventory inventory;
    protected PlayerEnderChestContainer enderChestInventory = new PlayerEnderChestContainer();
    public final InventoryMenu inventoryMenu;
    public AbstractContainerMenu containerMenu;
    protected FoodData foodData = new FoodData();
    protected int jumpTriggerTime;
    public int takeXpDelay;
    private int sleepCounter = 0;
    protected boolean wasUnderwater;
    private final Abilities abilities = new Abilities();
    public int experienceLevel = 0;
    public int totalExperience = 0;
    public float experienceProgress = 0.0f;
    protected int enchantmentSeed = 0;
    protected final float defaultFlySpeed;
    private int lastLevelUpTime;
    private final GameProfile gameProfile;
    private boolean reducedDebugInfo;
    private ItemStack lastItemInMainHand = ItemStack.EMPTY;
    private final ItemCooldowns cooldowns = this.createItemCooldowns();
    private Optional<GlobalPos> lastDeathLocation = Optional.empty();
    public FishingHook fishing;
    protected float hurtDir;

    public Component getName() {
        return Component.literal((String)this.gameProfile.name());
    }

    public Player(Level level, GameProfile gameProfile) {
        super(EntityTypes.PLAYER, level);
        this.defaultFlySpeed = 0.02f;
        this.setUUID(gameProfile.id());
        this.gameProfile = gameProfile;
        this.inventory = new Inventory(this, this.equipment);
        this.inventoryMenu = new InventoryMenu(this.inventory, !level.isClientSide(), this);
        this.containerMenu = this.inventoryMenu;
    }

    public void remove(Entity.RemovalReason removalReason) {
        super.remove(removalReason);
        this.inventoryMenu.removed(this);
        if (this.hasContainerOpen()) {
            this.doCloseContainer();
        }
    }

    public NameAndId nameAndId() {
        return new NameAndId(this.gameProfile);
    }

    public PermissionSet permissions() {
        return PermissionSet.NO_PERMISSIONS;
    }

    public SlotAccess getSlot(int n) {
        if (n == 499) {
            return new  ;
        }
        int n2 = n - 500;
        if (n2 >= 0 && n2 < 4) {
            return new  ;
        }
        if (n >= 0 && n < this.inventory.getNonEquipmentItems().size()) {
            return this.inventory.getSlot(n);
        }
        int n3 = n - 200;
        if (n3 >= 0 && n3 < this.enderChestInventory.getContainerSize()) {
            return this.enderChestInventory.getSlot(n3);
        }
        return super.getSlot(n);
    }

    public Component getDisplayName() {
        MutableComponent mutableComponent = PlayerTeam.formatNameForTeam((Team)this.getTeam(), (Component)this.getName());
        return this.decorateDisplayNameComponent(mutableComponent);
    }

    public void tick() {
        this.noPhysics = this.isSpectator();
        if (this.isSpectator() || this.isPassenger()) {
            this.setOnGround(false);
        }
        if (this.takeXpDelay > 0) {
            --this.takeXpDelay;
        }
        if (this.isSleeping()) {
            ++this.sleepCounter;
            if (this.sleepCounter > 100) {
                this.sleepCounter = 100;
            }
            if (!this.level().isClientSide() && !((BedRule)this.level().environmentAttributes().getValue(EnvironmentAttributes.BED_RULE, this.position())).canSleep(this.level())) {
                this.stopSleepInBed(false, true);
            }
        } else if (this.sleepCounter > 0) {
            ++this.sleepCounter;
            if (this.sleepCounter >= 110) {
                this.sleepCounter = 0;
            }
        }
        this.updateIsUnderwater();
        super.tick();
        int n = 29999999;
        double d = Mth.clamp((double)this.getX(), (double)-2.9999999E7, (double)2.9999999E7);
        double d2 = Mth.clamp((double)this.getZ(), (double)-2.9999999E7, (double)2.9999999E7);
        if (d != this.getX() || d2 != this.getZ()) {
            this.setPos(d, this.getY(), d2);
        }
        ++this.attackStrengthTicker;
        ++this.itemSwapTicker;
        ItemStack itemStack = this.getMainHandItem();
        if (!ItemStack.matches(this.lastItemInMainHand, itemStack)) {
            if (!ItemStack.isSameItem(this.lastItemInMainHand, itemStack)) {
                this.resetAttackStrengthTicker();
            }
            this.lastItemInMainHand = itemStack.copy();
        }
        if (!this.isEyeInFluid(FluidTags.WATER) && this.isEquipped(Items.TURTLE_HELMET)) {
            this.turtleHelmetTick();
        }
        this.cooldowns.tick();
        this.updatePlayerPose();
    }

    public boolean addItem(ItemStack itemStack) {
        return this.inventory.add(itemStack);
    }

    public ItemEntity drop(ItemStack itemStack, boolean bl) {
        return this.drop(itemStack, false, bl);
    }

    public PlayerEnderChestContainer getEnderChestInventory() {
        return this.enderChestInventory;
    }

    public void openCommandBlock(CommandBlockEntity commandBlockEntity) {
    }

    public boolean canUseGameMasterBlocks() {
        return this.abilities.instabuild && this.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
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

    public boolean mayBuild() {
        return this.abilities.mayBuild;
    }

    public boolean canEat(boolean bl) {
        return this.abilities.invulnerable || bl || this.foodData.needsFood();
    }

    public void sendOverlayMessage(Component component) {
    }

    public void giveExperiencePoints(int n) {
        this.increaseScore(n);
        this.experienceProgress += (float)n / (float)this.getXpNeededForNextLevel();
        this.totalExperience = Mth.clamp((int)(this.totalExperience + n), (int)0, (int)Integer.MAX_VALUE);
        while (this.experienceProgress < 0.0f) {
            float f = this.experienceProgress * (float)this.getXpNeededForNextLevel();
            if (this.experienceLevel > 0) {
                this.giveExperienceLevels(-1);
                this.experienceProgress = 1.0f + f / (float)this.getXpNeededForNextLevel();
                continue;
            }
            this.giveExperienceLevels(-1);
            this.experienceProgress = 0.0f;
        }
        while (this.experienceProgress >= 1.0f) {
            this.experienceProgress = (this.experienceProgress - 1.0f) * (float)this.getXpNeededForNextLevel();
            this.giveExperienceLevels(1);
            this.experienceProgress /= (float)this.getXpNeededForNextLevel();
        }
    }

    public boolean hasContainerOpen() {
        return this.containerMenu != this.inventoryMenu;
    }

    public boolean hasContainerOpen(ContainerOpenersCounter containerOpenersCounter, BlockPos blockPos) {
        return containerOpenersCounter.isOwnContainer(this);
    }

    public void openMinecartCommandBlock(MinecartCommandBlock minecartCommandBlock) {
    }

    public boolean shouldRotateWithMinecart() {
        return false;
    }

    public void openNautilusInventory(AbstractNautilus abstractNautilus, Container container) {
    }

    public void sendMerchantOffers(int n, MerchantOffers merchantOffers, int n2, int n3, boolean bl, boolean bl2) {
    }

    
    private void handler$zfb000$fabric-entity-events-v1$onStartSleepInBed(BlockPos blockPos, CallbackInfoReturnable callbackInfoReturnable) {
        BedSleepingProblem bedSleepingProblem = ((EntitySleepEvents.AllowSleeping)EntitySleepEvents.ALLOW_SLEEPING.invoker()).allowSleep(this, blockPos);
        if (bedSleepingProblem != null) {
            callbackInfoReturnable.setReturnValue((Object)Either.left((Object)bedSleepingProblem));
        }
    }

    protected SoundEvent getSwimHighSpeedSplashSound() {
        return SoundEvents.PLAYER_SPLASH_HIGH_SPEED;
    }

    public void stopSleepInBed(boolean bl, boolean bl2) {
        super.stopSleeping();
        if (this.level() instanceof ServerLevel && bl2) {
            ((ServerLevel)this.level()).updateSleepingPlayerList();
        }
        this.sleepCounter = bl ? 0 : 100;
    }

    public void setRemainingFireTicks(int n) {
        super.setRemainingFireTicks(this.abilities.invulnerable ? Math.min(n, 1) : n);
    }

    public boolean causeFallDamage(double d, float f, DamageSource damageSource) {
        if (this.abilities.mayfly) {
            return false;
        }
        if (d >= 2.0) {
            this.awardStat(Stats.FALL_ONE_CM, (int)Math.round(d * 100.0));
        }
        return super.causeFallDamage(d, f, damageSource);
    }

    public void causeFoodExhaustion(float f) {
        if (this.abilities.invulnerable) {
            return;
        }
        if (!this.level().isClientSide()) {
            this.foodData.addExhaustion(f);
        }
    }

    public boolean hasCorrectToolForDrops(BlockState blockState) {
        return !blockState.requiresCorrectToolForDrops() || this.inventory.getSelectedItem().isCorrectToolForDrops(blockState);
    }

    public float getDestroySpeed(BlockState blockState) {
        float f = this.inventory.getSelectedItem().getDestroySpeed(blockState);
        if (f > 1.0f) {
            f += (float)this.getAttributeValue(Attributes.MINING_EFFICIENCY);
        }
        if (MobEffectUtil.hasDigSpeed((LivingEntity)((Object)this))) {
            f *= 1.0f + (float)(MobEffectUtil.getDigSpeedAmplification((LivingEntity)((Object)this)) + 1) * 0.2f;
        }
        if (this.hasEffect(MobEffects.MINING_FATIGUE)) {
            float f2 = switch (this.getEffect(MobEffects.MINING_FATIGUE).getAmplifier()) {
                case 0 -> 0.3f;
                case 1 -> 0.09f;
                case 2 -> 0.0027f;
                default -> 8.1E-4f;
            };
            f *= f2;
        }
        f *= (float)this.getAttributeValue(Attributes.BLOCK_BREAK_SPEED);
        if (this.isEyeInFluid(FluidTags.WATER)) {
            f *= (float)this.getAttribute(Attributes.SUBMERGED_MINING_SPEED).getValue();
        }
        if (!this.onGround()) {
            f /= 5.0f;
        }
        return f;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes().add(Attributes.ATTACK_DAMAGE, 1.0).add(Attributes.MOVEMENT_SPEED, (double)0.1f).add(Attributes.ATTACK_SPEED).add(Attributes.LUCK).add(Attributes.BLOCK_INTERACTION_RANGE).add(Attributes.BLOCK_BREAK_SPEED).add(Attributes.SUBMERGED_MINING_SPEED).add(Attributes.SNEAKING_SPEED).add(Attributes.MINING_EFFICIENCY).add(Attributes.SWEEPING_DAMAGE_RATIO).add(Attributes.WAYPOINT_TRANSMIT_RANGE, 6.0E7).add(Attributes.WAYPOINT_RECEIVE_RANGE, 6.0E7);
    }

    public double blockInteractionRange() {
        b b2 = new b(true);
        hv hv2 = (hv)_P.H(hv.class);
        if (hv2 != null && hv2.L()) {
            b2.d((Object)hv2.c());
        }
        if (b2.a()) {
            return (Double)b2.b();
        }
        return this.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE);
    }

    public ItemCooldowns getCooldowns() {
        return this.cooldowns;
    }

    public boolean canHarmPlayer(Player player) {
        PlayerTeam playerTeam = this.getTeam();
        PlayerTeam playerTeam2 = player.getTeam();
        if (playerTeam == null) {
            return true;
        }
        if (!playerTeam.isAlliedTo((Team)playerTeam2)) {
            return true;
        }
        return playerTeam.isAllowFriendlyFire();
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PLAYER_ABSORPTION_ID, (Object)Float.valueOf(0.0f));
        builder.define(DATA_SCORE_ID, (Object)0);
        builder.define(DATA_SHOULDER_PARROT_LEFT, (Object)OptionalInt.empty());
        builder.define(DATA_SHOULDER_PARROT_RIGHT, (Object)OptionalInt.empty());
    }

    public SoundSource getSoundSource() {
        return SoundSource.PLAYERS;
    }

    protected Vec3 maybeBackOffFromEdge(Vec3 vec3, MoverType moverType) {
        double d;
        float f = this.maxUpStep();
        if (this.abilities.flying || vec3.y > 0.0 || moverType != MoverType.SELF && moverType != MoverType.PLAYER || !this.isStayingOnGroundSurface() || !this.isAboveGround(f)) {
            return vec3;
        }
        double d2 = vec3.z;
        double d3 = 0.05;
        double d4 = Math.signum(d) * 0.05;
        double d5 = Math.signum(d2) * 0.05;
        for (d = vec3.x; d != 0.0 && this.canFallAtLeast(d, 0.0, f); d -= d4) {
            if (!(Math.abs(d) <= 0.05)) continue;
            d = 0.0;
            break;
        }
        while (d2 != 0.0 && this.canFallAtLeast(0.0, d2, f)) {
            if (Math.abs(d2) <= 0.05) {
                d2 = 0.0;
                break;
            }
            d2 -= d5;
        }
        while (d != 0.0 && d2 != 0.0 && this.canFallAtLeast(d, d2, f)) {
            d = Math.abs(d) <= 0.05 ? 0.0 : (d -= d4);
            if (Math.abs(d2) <= 0.05) {
                d2 = 0.0;
                continue;
            }
            d2 -= d5;
        }
        return new Vec3(d, vec3.y, d2);
    }

    public void updateSwimming() {
        if (this.abilities.flying) {
            this.setSwimming(false);
        } else {
            super.updateSwimming();
        }
    }

    public boolean isSpectator() {
        return this.gameMode() == GameType.SPECTATOR;
    }

    public boolean canSimulateMovement() {
        return !this.level().isClientSide() || this.isLocalPlayer();
    }

    protected Entity.MovementEmission getMovementEmission() {
        return !this.abilities.flying && (!this.onGround() || !this.isDiscrete()) ? Entity.MovementEmission.ALL : Entity.MovementEmission.NONE;
    }

    protected float getBlockSpeedFactor() {
        return this.abilities.flying || this.isFallFlying() ? 1.0f : super.getBlockSpeedFactor();
    }

    public int getDimensionChangingDelay() {
        return 10;
    }

    protected int getFireImmuneTicks() {
        return 20;
    }

    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
        if (this.isInWater()) {
            this.waterSwimSound();
            this.playMuffledStepSound(blockState);
        } else {
            BlockPos blockPos2 = this.getPrimaryStepSoundBlockPos(blockPos);
            if (!blockPos.equals((Object)blockPos2)) {
                BlockState blockState2 = this.level().getBlockState(blockPos2);
                if (blockState2.is(BlockTags.COMBINATION_STEP_SOUND_BLOCKS)) {
                    this.playCombinationStepSounds(blockState2, blockState);
                } else {
                    super.playStepSound(blockPos2, blockState2);
                }
            } else {
                super.playStepSound(blockPos, blockState);
            }
        }
    }

    protected SoundEvent getSwimSound() {
        return SoundEvents.PLAYER_SWIM;
    }

    protected SoundEvent getSwimSplashSound() {
        return SoundEvents.PLAYER_SPLASH;
    }

    protected void doWaterSplashEffect() {
        if (!this.isSpectator()) {
            super.doWaterSplashEffect();
        }
    }

    protected void addAdditionalSaveData(ValueOutput valueOutput) {
        super.addAdditionalSaveData(valueOutput);
        NbtUtils.addCurrentDataVersion((ValueOutput)valueOutput);
        this.inventory.save((ValueOutput.TypedOutputList<ItemStackWithSlot>)valueOutput.list("Inventory", ItemStackWithSlot.CODEC));
        valueOutput.putInt("SelectedItemSlot", this.inventory.getSelectedSlot());
        valueOutput.putShort("SleepTimer", (short)this.sleepCounter);
        valueOutput.putFloat("XpP", this.experienceProgress);
        valueOutput.putInt("XpLevel", this.experienceLevel);
        valueOutput.putInt("XpTotal", this.totalExperience);
        valueOutput.putInt("XpSeed", this.enchantmentSeed);
        valueOutput.putInt("Score", this.getScore());
        this.foodData.addAdditionalSaveData(valueOutput);
        valueOutput.store("abilities", Abilities.Packed.CODEC, (Object)this.abilities.pack());
        this.enderChestInventory.storeAsSlots(valueOutput.list("EnderItems", ItemStackWithSlot.CODEC));
        this.lastDeathLocation.ifPresent(globalPos -> valueOutput.store("LastDeathLocation", GlobalPos.CODEC, globalPos));
    }

    public boolean isPushedByFluid() {
        return !this.abilities.flying;
    }

    public boolean isSecondaryUseActive() {
        return this.isShiftKeyDown();
    }

    public boolean hasInfiniteMaterials() {
        return this.abilities.instabuild;
    }

    protected void readAdditionalSaveData(ValueInput valueInput) {
        super.readAdditionalSaveData(valueInput);
        this.setUUID(this.gameProfile.id());
        this.inventory.load((ValueInput.TypedInputList<ItemStackWithSlot>)valueInput.listOrEmpty("Inventory", ItemStackWithSlot.CODEC));
        this.inventory.setSelectedSlot(valueInput.getIntOr("SelectedItemSlot", 0));
        this.sleepCounter = valueInput.getShortOr("SleepTimer", (short)0);
        this.experienceProgress = valueInput.getFloatOr("XpP", 0.0f);
        this.experienceLevel = valueInput.getIntOr("XpLevel", 0);
        this.totalExperience = valueInput.getIntOr("XpTotal", 0);
        this.enchantmentSeed = valueInput.getIntOr("XpSeed", 0);
        if (this.enchantmentSeed == 0) {
            this.enchantmentSeed = this.random.nextInt();
        }
        this.setScore(valueInput.getIntOr("Score", 0));
        this.foodData.readAdditionalSaveData(valueInput);
        valueInput.read("abilities", Abilities.Packed.CODEC).ifPresent(arg_0 -> ((Abilities)this.abilities).apply(arg_0));
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue((double)this.abilities.getWalkingSpeed());
        this.enderChestInventory.fromSlots(valueInput.listOrEmpty("EnderItems", ItemStackWithSlot.CODEC));
        this.setLastDeathLocation(valueInput.read("LastDeathLocation", GlobalPos.CODEC));
    }

    public void handleEntityEvent(byte by) {
        if (by == 9) {
            this.completeUsingItem();
        } else if (by == 23) {
            this.setReducedDebugInfo(false);
        } else if (by == 22) {
            this.setReducedDebugInfo(true);
        } else {
            super.handleEntityEvent(by);
        }
    }

    public void animateHurt(float f) {
        super.animateHurt(f);
        this.hurtDir = f;
    }

    public void removeVehicle() {
        super.removeVehicle();
        this.boardingCooldown = 0;
    }

    public String getScoreboardName() {
        return this.getGameProfile().name();
    }

    public String getPlainTextName() {
        return this.gameProfile.name();
    }

    public void makeStuckInBlock(BlockState blockState, Vec3 vec3) {
        if (!this.abilities.flying) {
            super.makeStuckInBlock(blockState, vec3);
        }
        this.tryResetCurrentImpulseContext();
    }

    public boolean killedEntity(ServerLevel serverLevel, LivingEntity livingEntity, DamageSource damageSource) {
        this.awardStat(Stats.ENTITY_KILLED.get(livingEntity.getType()));
        return true;
    }

    public void onInsideBubbleColumn(boolean bl) {
        if (!this.getAbilities().flying) {
            super.onInsideBubbleColumn(bl);
        }
    }

    public void onAboveBubbleColumn(boolean bl, BlockPos blockPos) {
        if (!this.getAbilities().flying) {
            super.onAboveBubbleColumn(bl, blockPos);
        }
    }

    public boolean shouldShowName() {
        return true;
    }

    protected boolean isLocalClientAuthoritative() {
        return this.isLocalPlayer();
    }

    public boolean isClientAuthoritative() {
        return true;
    }

    public boolean isEffectiveAi() {
        return !this.level().isClientSide() || this.isLocalPlayer();
    }

    public Vec3 getRopeHoldPosition(float f) {
        double d = 0.22 * (this.getMainArm() == HumanoidArm.RIGHT ? -1.0 : 1.0);
        float f2 = Mth.lerp((float)(f * 0.5f), (float)this.getXRot(), (float)this.xRotO) * ((float)Math.PI / 180);
        float f3 = Mth.lerp((float)f, (float)this.yBodyRotO, (float)this.yBodyRot) * ((float)Math.PI / 180);
        if (this.isFallFlying() || this.isAutoSpinAttack()) {
            float f4;
            Vec3 vec3 = this.getViewVector(f);
            Vec3 vec32 = this.getDeltaMovement();
            double d2 = vec32.horizontalDistanceSqr();
            double d3 = vec3.horizontalDistanceSqr();
            if (d2 > 0.0 && d3 > 0.0) {
                double d4 = (vec32.x * vec3.x + vec32.z * vec3.z) / Math.sqrt(d2 * d3);
                double d5 = vec32.x * vec3.z - vec32.z * vec3.x;
                f4 = (float)(Math.signum(d5) * Math.acos(d4));
            } else {
                f4 = 0.0f;
            }
            return this.getPosition(f).add(new Vec3(d, -0.11, 0.85).zRot(-f4).xRot(-f2).yRot(-f3));
        }
        if (this.isVisuallySwimming()) {
            return this.getPosition(f).add(new Vec3(d, 0.2, -0.15).xRot(-f2).yRot(-f3));
        }
        double d6 = this.getBoundingBox().getYsize() - 1.0;
        double d7 = this.isCrouching() ? -0.2 : 0.07;
        return this.getPosition(f).add(new Vec3(d, d6, d7).yRot(-f3));
    }

    public ItemStack getWeaponItem() {
        if (this.isAutoSpinAttack() && this.autoSpinAttackItemStack != null) {
            return this.autoSpinAttackItemStack;
        }
        return super.getWeaponItem();
    }

    public boolean isAlwaysTicking() {
        return true;
    }

    public boolean shouldBeSaved() {
        return false;
    }

    public abstract GameType gameMode();

    public boolean isWithinBlockInteractionRange(BlockPos blockPos, double d) {
        double d2 = this.blockInteractionRange() + d;
        return new AABB(blockPos).distanceToSqr(this.getEyePosition()) < d2 * d2;
    }

    public boolean isWithinEntityInteractionRange(AABB aABB, double d) {
        double d2 = this.entityInteractionRange() + d;
        double d3 = aABB.distanceToSqr(this.getEyePosition());
        return d3 < d2 * d2;
    }

    public boolean isWithinEntityInteractionRange(Entity entity, double d) {
        if (entity.isRemoved()) {
            return false;
        }
        return this.isWithinEntityInteractionRange(entity.getBoundingBox(), d);
    }

    public void openTextEdit(SignBlockEntity signBlockEntity, boolean bl) {
    }

    public boolean isTextFilteringEnabled() {
        return false;
    }

    public Either<BedSleepingProblem, Unit> startSleepInBed(BlockPos blockPos) {
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("startSleepInBed", true);
        this.handler$zfb000$fabric-entity-events-v1$onStartSleepInBed(blockPos, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return (Either)callbackInfoReturnable.getReturnValue();
        }
        this.startSleeping(blockPos);
        this.sleepCounter = 0;
        return Either.right((Object)Unit.INSTANCE);
    }

    public void stopSleeping() {
        this.stopSleepInBed(true, true);
    }

    public boolean preventsBlockDrops() {
        return this.abilities.instabuild;
    }

    protected void hurtHelmet(DamageSource damageSource, float f) {
        this.doHurtEquipment(damageSource, f, new EquipmentSlot[]{EquipmentSlot.HEAD});
    }

    protected void hurtArmor(DamageSource damageSource, float f) {
        this.doHurtEquipment(damageSource, f, new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD});
    }

    public float getLuck() {
        return (float)this.getAttributeValue(Attributes.LUCK);
    }

    public float getHurtDir() {
        return this.hurtDir;
    }

    public void die(DamageSource damageSource) {
        Level level;
        super.die(damageSource);
        this.reapplyPosition();
        if (!this.isSpectator() && (level = this.level()) instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            this.dropAllDeathLoot(serverLevel, damageSource);
        }
        if (damageSource != null) {
            this.setDeltaMovement(-Mth.cos((double)((this.getHurtDir() + this.getYRot()) * ((float)Math.PI / 180))) * 0.1f, 0.1f, -Mth.sin((double)((this.getHurtDir() + this.getYRot()) * ((float)Math.PI / 180))) * 0.1f);
        } else {
            this.setDeltaMovement(0.0, 0.1, 0.0);
        }
        this.awardStat(Stats.DEATHS);
        this.resetStat(Stats.CUSTOM.get((Object)Stats.TIME_SINCE_DEATH));
        this.resetStat(Stats.CUSTOM.get((Object)Stats.TIME_SINCE_REST));
        this.clearFire();
        this.setSharedFlagOnFire(false);
        this.setLastDeathLocation(Optional.of(GlobalPos.of((ResourceKey)this.level().dimension(), (BlockPos)this.blockPosition())));
    }

    protected boolean isImmobile() {
        return super.isImmobile() || this.isSleeping();
    }

    public float getSpeed() {
        return (float)this.getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    public void onAttack() {
        this.resetOnlyAttackStrengthTicker();
        super.onAttack();
    }

    public boolean stabAttack(EquipmentSlot equipmentSlot, Entity entity, float f, boolean bl, boolean bl2, boolean bl3) {
        boolean bl4;
        LivingEntity livingEntity;
        if (this.cannotAttack(entity)) {
            return false;
        }
        ItemStack itemStack = this.getItemBySlot(equipmentSlot);
        DamageSource damageSource = this.createAttackSource(itemStack);
        float f2 = this.getEnchantedDamage(entity, f, damageSource) - f;
        if (!this.isUsingItem() || this.getUsedItemHand().asEquipmentSlot() != equipmentSlot) {
            f2 *= this.getAttackStrengthScale(0.5f);
            f *= this.baseDamageScaleFactor();
        }
        if (bl2 && this.deflectProjectile(entity)) {
            return true;
        }
        float f3 = bl ? f + f2 : 0.0f;
        float f4 = 0.0f;
        if (entity instanceof LivingEntity) {
            livingEntity = (LivingEntity)entity;
            f4 = livingEntity.getHealth();
        }
        livingEntity = entity.getDeltaMovement();
        boolean bl5 = bl4 = bl && entity.hurtOrSimulate(damageSource, f3);
        if (bl2) {
            this.causeExtraKnockback(entity, 0.4f, (Vec3)livingEntity, damageSource, f3, false);
            this.causeExtraKnockback(entity, this.getKnockback(entity, damageSource), (Vec3)livingEntity, damageSource, f3, true);
        }
        boolean bl6 = false;
        if (bl3 && entity.isPassenger()) {
            bl6 = true;
            entity.stopRiding();
        }
        if (!(bl4 || bl2 || bl6)) {
            return false;
        }
        this.attackVisualEffects(entity, false, false, bl, true, f2);
        this.setLastHurtMob(entity);
        this.itemAttackInteraction(entity, itemStack, damageSource, bl4);
        this.damageStatsAndHearts(entity, f4);
        this.causeFoodExhaustion(0.1f);
        return true;
    }

    public void aiStep() {
        if (this.jumpTriggerTime > 0) {
            --this.jumpTriggerTime;
        }
        this.tickRegeneration();
        this.inventory.tick();
        if (this.abilities.flying && !this.isPassenger()) {
            this.resetFallDistance();
        }
        super.aiStep();
        this.updateSwingTime();
        this.yHeadRot = this.getYRot();
        this.setSpeed((float)this.getAttributeValue(Attributes.MOVEMENT_SPEED));
        if (this.getHealth() > 0.0f && !this.isSpectator()) {
            AABB aABB = this.isPassenger() && !this.getVehicle().isRemoved() ? this.getBoundingBox().minmax(this.getVehicle().getBoundingBox()).inflate(1.0, 0.0, 1.0) : this.getBoundingBox().inflate(1.0, 0.5, 1.0);
            List list = this.level().getEntities((Entity)((Object)this), aABB);
            ArrayList arrayList = Lists.newArrayList();
            for (Entity entity : list) {
                if (entity.is(EntityTypes.EXPERIENCE_ORB)) {
                    arrayList.add(entity);
                    continue;
                }
                if (entity.isRemoved()) continue;
                this.touch(entity);
            }
            if (!arrayList.isEmpty()) {
                this.touch((Entity)Util.getRandom((List)arrayList, (RandomSource)this.random));
            }
        }
        this.handleShoulderEntities();
    }

    protected boolean canGlide() {
        return !this.abilities.flying && super.canGlide();
    }

    public float getAbsorptionAmount() {
        return ((Float)this.getEntityData().get(DATA_PLAYER_ABSORPTION_ID)).floatValue();
    }

    public Inventory getInventory() {
        return this.inventory;
    }

    public Abilities getAbilities() {
        return this.abilities;
    }

    public FoodData getFoodData() {
        return this.foodData;
    }

    public boolean isInvulnerableTo(ServerLevel serverLevel, DamageSource damageSource) {
        if (super.isInvulnerableTo(serverLevel, damageSource)) {
            return true;
        }
        if (damageSource.is(DamageTypeTags.IS_DROWNING)) {
            return (Boolean)serverLevel.getGameRules().get(GameRules.DROWNING_DAMAGE) == false;
        }
        if (damageSource.is(DamageTypeTags.IS_FALL)) {
            return (Boolean)serverLevel.getGameRules().get(GameRules.FALL_DAMAGE) == false;
        }
        if (damageSource.is(DamageTypeTags.IS_FIRE)) {
            return (Boolean)serverLevel.getGameRules().get(GameRules.FIRE_DAMAGE) == false;
        }
        if (damageSource.is(DamageTypeTags.IS_FREEZING)) {
            return (Boolean)serverLevel.getGameRules().get(GameRules.FREEZE_DAMAGE) == false;
        }
        return false;
    }

    public void openTestBlock(TestBlockEntity testBlockEntity) {
    }

    public void openTestInstanceBlock(TestInstanceBlockEntity testInstanceBlockEntity) {
    }

    public void openJigsawBlock(JigsawBlockEntity jigsawBlockEntity) {
    }

    public LivingEntity.Fallsounds getFallSounds() {
        return new LivingEntity.Fallsounds(SoundEvents.PLAYER_SMALL_FALL, SoundEvents.PLAYER_BIG_FALL);
    }

    public void causeExtraKnockback(Entity entity, float f, Vec3 vec3, DamageSource damageSource, float f2, boolean bl) {
        LivingEntity livingEntity;
        if (f > 0.0f) {
            if (entity instanceof LivingEntity) {
                TU tU;
                ER eR;
                livingEntity = (LivingEntity)entity;
                float f3 = this.getYRot();
                double d = Mth.sin((double)((this != V3.p.player ? f3 : ((eR = _P.n()) == null ? f3 : ((tU = eR.I()) == null ? f3 : tU.b()))) * ((float)Math.PI / 180)));
                f3 = this.getYRot();
                livingEntity.knockback(f, d, -Mth.cos((double)((this != V3.p.player ? f3 : ((eR = _P.n()) == null ? f3 : ((tU = eR.I()) == null ? f3 : tU.b()))) * ((float)Math.PI / 180))), damageSource, f2, bl);
            } else {
                TU tU;
                ER eR;
                float f4 = this.getYRot();
                double d = -Mth.sin((double)((this != V3.p.player ? f4 : ((eR = _P.n()) == null ? f4 : ((tU = eR.I()) == null ? f4 : tU.b()))) * ((float)Math.PI / 180))) * f;
                f4 = this.getYRot();
                entity.push(d, 0.1, Mth.cos((double)((this != V3.p.player ? f4 : ((eR = _P.n()) == null ? f4 : ((tU = eR.I()) == null ? f4 : tU.b()))) * ((float)Math.PI / 180))) * f);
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
        uE uE2;
        b b2 = new b(true);
        if (this.level().isClientSide() && (uE2 = (uE)_P.H(uE.class)) != null && uE2.L() && (f = uE2.A()) != -1.0f) {
            b2.d((Object)Float.valueOf(f));
        }
        if (b2.a()) {
            return ((Float)b2.b()).floatValue();
        }
        if (this.abilities.flying && !this.isPassenger()) {
            return this.isSprinting() ? this.abilities.getFlyingSpeed() * 2.0f : this.abilities.getFlyingSpeed();
        }
        return this.isSprinting() ? 0.025999999f : 0.02f;
    }

    protected void doAutoAttackOnTouch(LivingEntity livingEntity) {
        this.attack(livingEntity);
    }

    public ItemStack getProjectile(ItemStack itemStack) {
        if (!(itemStack.getItem() instanceof ProjectileWeaponItem)) {
            return ItemStack.EMPTY;
        }
        Predicate predicate = ((ProjectileWeaponItem)itemStack.getItem()).getSupportedHeldProjectiles();
        ItemStack itemStack2 = ProjectileWeaponItem.getHeldProjectile((LivingEntity)((Object)this), (Predicate)predicate);
        if (!itemStack2.isEmpty()) {
            return itemStack2;
        }
        predicate = ((ProjectileWeaponItem)itemStack.getItem()).getAllSupportedProjectiles();
        for (int i = 0; i < this.inventory.getContainerSize(); ++i) {
            ItemStack itemStack3 = this.inventory.getItem(i);
            if (!predicate.test(itemStack3)) continue;
            return itemStack3;
        }
        return this.hasInfiniteMaterials() ? new ItemStack(Items.ARROW) : ItemStack.EMPTY;
    }

    public ImmutableList<Pose> getDismountPoses() {
        return ImmutableList.of((Object)Pose.STANDING, (Object)Pose.CROUCHING, (Object)Pose.SWIMMING);
    }

    public boolean isAffectedByFluids() {
        return !this.abilities.flying;
    }

    protected int getBaseExperienceReward(ServerLevel serverLevel) {
        if (((Boolean)serverLevel.getGameRules().get(GameRules.KEEP_INVENTORY)).booleanValue() || this.isSpectator()) {
            return 0;
        }
        return Math.min(this.experienceLevel * 7, 100);
    }

    protected boolean isAlwaysExperienceDropper() {
        return true;
    }

    protected EntityEquipment createEquipment() {
        return new PlayerEquipment(this);
    }

    protected boolean doesEmitEquipEvent(EquipmentSlot equipmentSlot) {
        return equipmentSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }

    protected void actuallyHurt(ServerLevel serverLevel, DamageSource damageSource, float f) {
        if (this.isInvulnerableTo(serverLevel, damageSource)) {
            return;
        }
        f = this.getDamageAfterArmorAbsorb(damageSource, f);
        float f2 = f = this.getDamageAfterMagicAbsorb(damageSource, f);
        f = Math.max(f - this.getAbsorptionAmount(), 0.0f);
        this.setAbsorptionAmount(this.getAbsorptionAmount() - (f2 - f));
        float f3 = f2 - f;
        if (f3 > 0.0f && f3 < 3.4028235E37f) {
            this.awardStat(Stats.DAMAGE_ABSORBED, Math.round(f3 * 10.0f));
        }
        if (f == 0.0f) {
            return;
        }
        this.causeFoodExhaustion(damageSource.getFoodExhaustion());
        this.getCombatTracker().recordDamage(damageSource, f);
        this.setHealth(this.getHealth() - f);
        if (f < 3.4028235E37f) {
            this.awardStat(Stats.DAMAGE_TAKEN, Math.round(f * 10.0f));
        }
        this.gameEvent((Holder)GameEvent.ENTITY_DAMAGE);
    }

    public boolean canBeSeenAsEnemy() {
        return !this.getAbilities().invulnerable && super.canBeSeenAsEnemy();
    }

    protected void dropEquipment(ServerLevel serverLevel) {
        super.dropEquipment(serverLevel);
        if (!((Boolean)serverLevel.getGameRules().get(GameRules.KEEP_INVENTORY)).booleanValue()) {
            this.destroyVanishingCursedItems();
            this.inventory.dropAll();
        }
    }

    protected void blockUsingItem(ServerLevel serverLevel, LivingEntity livingEntity, DamageSource damageSource, float f) {
        super.blockUsingItem(serverLevel, livingEntity, damageSource, f);
        ItemStack itemStack = this.getItemBlockingWith();
        BlocksAttacks blocksAttacks = itemStack != null ? (BlocksAttacks)itemStack.get(DataComponents.BLOCKS_ATTACKS) : null;
        float f2 = livingEntity.getSecondsToDisableBlocking();
        if (f2 > 0.0f && blocksAttacks != null) {
            blocksAttacks.disable(serverLevel, (LivingEntity)((Object)this), f2, itemStack);
        }
    }

    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return damageSource.type().effects().sound();
    }

    public float getVoicePitch() {
        return 1.0f;
    }

    public boolean onClimbable() {
        if (this.abilities.flying) {
            return false;
        }
        return super.onClimbable();
    }

    public void sendSystemMessage(Component component) {
    }

    public void openHorseInventory(AbstractHorse abstractHorse, Container container) {
    }

    public OptionalInt openMenu(MenuProvider menuProvider) {
        return OptionalInt.empty();
    }

    public boolean isCreative() {
        return this.gameMode() == GameType.CREATIVE;
    }

    public String debugInfo() {
        return MoreObjects.toStringHelper((Object)((Object)this)).add("name", (Object)this.getPlainTextName()).add("id", this.getId()).add("pos", (Object)this.position()).add("mode", (Object)this.gameMode()).add("permission", (Object)Player.printPlayerPermissions(this.permissions())).toString();
    }

    public boolean hurtServer(ServerLevel serverLevel, DamageSource damageSource, float f) {
        if (this.isInvulnerableTo(serverLevel, damageSource)) {
            return false;
        }
        if (this.abilities.invulnerable && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        this.noActionTime = 0;
        if (this.isDeadOrDying()) {
            return false;
        }
        this.removeEntitiesOnShoulder();
        if (damageSource.scalesWithDifficulty()) {
            if (serverLevel.getDifficulty() == Difficulty.PEACEFUL) {
                f = 0.0f;
            }
            if (serverLevel.getDifficulty() == Difficulty.EASY) {
                f = Math.min(f / 2.0f + 1.0f, f);
            }
            if (serverLevel.getDifficulty() == Difficulty.HARD) {
                f = f * 3.0f / 2.0f;
            }
        }
        if (f == 0.0f) {
            return false;
        }
        return super.hurtServer(serverLevel, damageSource, f);
    }

    public void playSound(SoundEvent soundEvent, float f, float f2) {
        this.level().playSound((Entity)((Object)this), this.getX(), this.getY(), this.getZ(), soundEvent, this.getSoundSource(), f, f2);
    }

    public boolean isSwimming() {
        return !this.abilities.flying && !this.isSpectator() && super.isSwimming();
    }

    public boolean isPickable() {
        return !this.isSpectator() && super.isPickable();
    }

    public void rideTick() {
        if (!this.level().isClientSide() && this.wantsToStopRiding() && this.isPassenger()) {
            this.stopRiding();
            return;
        }
        super.rideTick();
    }

    public boolean canSprint() {
        return true;
    }

    public void awardStat(Stat<?> stat) {
        this.awardStat(stat, 1);
    }

    public void awardStat(Stat<?> stat, int n) {
    }

    public void awardStat(Identifier identifier) {
        this.awardStat(Stats.CUSTOM.get((Object)identifier));
    }

    public void awardStat(Identifier identifier, int n) {
        this.awardStat(Stats.CUSTOM.get((Object)identifier), n);
    }

    public void attack(Entity entity) {
        CallbackInfo callbackInfo = new CallbackInfo("attack", true);
        this.handler$zfk000$fabric-events-interaction-v0$onPlayerInteractEntity(entity, callbackInfo);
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
                b b2 = new b(false);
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

    private void touch(Entity entity) {
        entity.playerTouch(this);
    }

    public void resetStat(Stat<?> stat) {
    }

    public void setScore(int n) {
        this.entityData.set(DATA_SCORE_ID, (Object)n);
    }

    private boolean isEquipped(Item item) {
        for (EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
            ItemStack itemStack = this.getItemBySlot(equipmentSlot);
            Equippable equippable = (Equippable)itemStack.get(DataComponents.EQUIPPABLE);
            if (!itemStack.is(item) || equippable == null || equippable.slot() != equipmentSlot) continue;
            return true;
        }
        return false;
    }

    public int getScore() {
        return (Integer)this.entityData.get(DATA_SCORE_ID);
    }

    public InteractionResult interactOn(Entity entity, InteractionHand interactionHand, Vec3 vec3) {
        if (this.isSpectator()) {
            if (entity instanceof MenuProvider) {
                MenuProvider menuProvider = (MenuProvider)entity;
                this.openMenu(menuProvider);
            }
            return InteractionResult.PASS;
        }
        ItemStack itemStack = this.getItemInHand(interactionHand);
        ItemStack itemStack2 = itemStack.copy();
        InteractionResult interactionResult = entity.interact(this, interactionHand, vec3);
        if (interactionResult.consumesAction()) {
            if (this.hasInfiniteMaterials() && itemStack == this.getItemInHand(interactionHand) && itemStack.getCount() < itemStack2.getCount()) {
                itemStack.setCount(itemStack2.getCount());
            }
            return interactionResult;
        }
        if (!itemStack.isEmpty() && entity instanceof LivingEntity) {
            InteractionResult interactionResult2;
            LivingEntity livingEntity = (LivingEntity)entity;
            if (this.hasInfiniteMaterials()) {
                itemStack = itemStack2;
            }
            if ((interactionResult2 = itemStack.interactLivingEntity(this, livingEntity, interactionHand)).consumesAction()) {
                this.level().gameEvent((Holder)GameEvent.ENTITY_INTERACT, entity.position(), GameEvent.Context.of((Entity)((Object)this)));
                if (itemStack.isEmpty() && !this.hasInfiniteMaterials()) {
                    this.setItemInHand(interactionHand, ItemStack.EMPTY);
                }
                return interactionResult2;
            }
        }
        return InteractionResult.PASS;
    }

    public void magicCrit(Entity entity) {
    }

    public void openDialog(Holder<Dialog> holder) {
    }

    protected boolean freeAt(BlockPos blockPos) {
        return !this.level().getBlockState(blockPos).isSuffocating((BlockGetter)this.level(), blockPos);
    }

    public boolean isHurt() {
        return this.getHealth() > 0.0f && this.getHealth() < this.getMaxHealth();
    }

    public boolean isScoping() {
        return this.isUsingItem() && this.getUseItem().is(Items.SPYGLASS);
    }

    public double getContainerInteractionRange() {
        return this.blockInteractionRange();
    }

    public ResolvableProfile getProfile() {
        return ResolvableProfile.createResolved((GameProfile)this.gameProfile);
    }

    public void crit(Entity entity) {
    }

    private static Optional<Parrot.Variant> convertParrotVariant(OptionalInt optionalInt) {
        if (optionalInt.isPresent()) {
            return Optional.of(Parrot.Variant.byId((int)optionalInt.getAsInt()));
        }
        return Optional.empty();
    }

    protected static OptionalInt convertParrotVariant(Optional<Parrot.Variant> optional) {
        return optional.map(variant -> OptionalInt.of(variant.getId())).orElse(OptionalInt.empty());
    }

    private static String printPlayerPermissions(PermissionSet permissionSet) {
        if (permissionSet.hasPermission(Permissions.COMMANDS_OWNER)) {
            return "owner";
        }
        if (permissionSet.hasPermission(Permissions.COMMANDS_ADMIN)) {
            return "admin";
        }
        if (permissionSet.hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            return "gamemaster";
        }
        if (permissionSet.hasPermission(Permissions.COMMANDS_MODERATOR)) {
            return "moderator";
        }
        return "none";
    }

    public int getSleepTimer() {
        return this.sleepCounter;
    }

    public void onUpdateAbilities() {
    }

    public boolean cannotAttackWithItem(ItemStack itemStack, int n) {
        float f = ((Float)itemStack.getOrDefault(DataComponents.MINIMUM_ATTACK_CHARGE, Float.valueOf(0.0f))).floatValue();
        float f2 = (float)(this.attackStrengthTicker + n) / this.getCurrentItemAttackStrengthDelay();
        return f > 0.0f && f2 < f;
    }

    protected static Optional<Parrot.Variant> extractParrotVariant(CompoundTag compoundTag) {
        EntityType entityType;
        if (!compoundTag.isEmpty() && (entityType = (EntityType)compoundTag.read("id", EntityType.CODEC).orElse(null)) == EntityTypes.PARROT) {
            return compoundTag.read("Variant", Parrot.Variant.LEGACY_CODEC);
        }
        return Optional.empty();
    }

    public void startFallFlying() {
        this.setSharedFlag(7, true);
    }

    public Optional<Parrot.Variant> getShoulderParrotLeft() {
        return Player.convertParrotVariant((OptionalInt)this.entityData.get(DATA_SHOULDER_PARROT_LEFT));
    }

    public boolean isSleepingLongEnough() {
        boolean bl = this.isSleeping() && this.sleepCounter >= 100;
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("isSleepingLongEnough", true, bl);
        this.handler$zfb000$fabric-entity-events-v1$onIsSleepingLongEnough(callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return callbackInfoReturnable.getReturnValueZ();
        }
        return bl;
    }

    public int resetRecipes(Collection<RecipeHolder<?>> collection) {
        return 0;
    }

    public Optional<WardenSpawnTracker> getWardenSpawnTracker() {
        return Optional.empty();
    }

    public Optional<Parrot.Variant> getShoulderParrotRight() {
        return Player.convertParrotVariant((OptionalInt)this.entityData.get(DATA_SHOULDER_PARROT_RIGHT));
    }

    public float getItemSwapScale(float f) {
        return Mth.clamp((float)(((float)this.itemSwapTicker + f) / this.getCurrentItemAttackStrengthDelay()), (float)0.0f, (float)1.0f);
    }

    public boolean tryToStartFallFlying() {
        if (!this.isFallFlying() && this.canGlide() && !this.isInWater()) {
            this.startFallFlying();
            return true;
        }
        return false;
    }

    public Optional<GlobalPos> getLastDeathLocation() {
        return this.lastDeathLocation;
    }

    public double entityInteractionRange() {
        b b2 = new b(true);
        hv hv2 = (hv)_P.H(hv.class);
        if (hv2 != null && hv2.L()) {
            b2.d((Object)hv2.C());
        }
        if (b2.a()) {
            return (Double)b2.b();
        }
        return this.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
    }

    public int getXpNeededForNextLevel() {
        if (this.experienceLevel >= 30) {
            return 112 + (this.experienceLevel - 30) * 9;
        }
        if (this.experienceLevel >= 15) {
            return 37 + (this.experienceLevel - 15) * 5;
        }
        return 7 + this.experienceLevel * 2;
    }

    public void giveExperienceLevels(int n) {
        this.experienceLevel = IntMath.saturatedAdd((int)this.experienceLevel, (int)n);
        if (this.experienceLevel < 0) {
            this.experienceLevel = 0;
            this.experienceProgress = 0.0f;
            this.totalExperience = 0;
        }
        if (n > 0 && this.experienceLevel % 5 == 0 && (float)this.lastLevelUpTime < (float)this.tickCount - 100.0f) {
            float f = this.experienceLevel > 30 ? 1.0f : (float)this.experienceLevel / 30.0f;
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_LEVELUP, this.getSoundSource(), f * 0.75f, 1.0f);
            this.lastLevelUpTime = this.tickCount;
        }
    }

    public void awardRecipesByKey(List<ResourceKey<Recipe<?>>> list) {
    }

    public boolean isReducedDebugInfo() {
        return this.reducedDebugInfo;
    }

    public int getEnchantmentSeed() {
        return this.enchantmentSeed;
    }

    public void triggerRecipeCrafted(RecipeHolder<?> recipeHolder, List<ItemStack> list) {
    }

    public void onEnchantmentPerformed(ItemStack itemStack, int n) {
        this.experienceLevel -= n;
        if (this.experienceLevel < 0) {
            this.experienceLevel = 0;
            this.experienceProgress = 0.0f;
            this.totalExperience = 0;
        }
        this.enchantmentSeed = this.random.nextInt();
    }

    public void setShoulderParrotRight(Optional<Parrot.Variant> optional) {
        this.entityData.set(DATA_SHOULDER_PARROT_RIGHT, (Object)Player.convertParrotVariant(optional));
    }

    public boolean isWithinAttackRange(ItemStack itemStack, AABB aABB, double d) {
        return this.getAttackRangeWith(itemStack).isInRange((LivingEntity)((Object)this), aABB, d);
    }

    public void setShoulderParrotLeft(Optional<Parrot.Variant> optional) {
        this.entityData.set(DATA_SHOULDER_PARROT_LEFT, (Object)Player.convertParrotVariant(optional));
    }

    public boolean isLocalPlayer() {
        return false;
    }

    public boolean mayUseItemAt(BlockPos blockPos, Direction direction, ItemStack itemStack) {
        if (this.abilities.mayBuild) {
            return true;
        }
        BlockPos blockPos2 = blockPos.relative(direction.getOpposite());
        BlockInWorld blockInWorld = new BlockInWorld((LevelReader)this.level(), blockPos2, false);
        return itemStack.canPlaceOnBlockInAdventureMode(blockInWorld);
    }

    public void openItemGui(ItemStack itemStack, InteractionHand interactionHand) {
    }

    public void startAutoSpinAttack(int n, float f, ItemStack itemStack) {
        this.autoSpinAttackTicks = n;
        this.autoSpinAttackDmg = f;
        this.autoSpinAttackItemStack = itemStack;
        if (!this.level().isClientSide()) {
            this.removeEntitiesOnShoulder();
            this.setLivingEntityFlag(4, true);
        }
    }

    public int awardRecipes(Collection<RecipeHolder<?>> collection) {
        return 0;
    }

    public void resetAttackStrengthTicker() {
        this.attackStrengthTicker = 0;
        this.itemSwapTicker = 0;
    }

    protected boolean wantsToStopRiding() {
        return this.isShiftKeyDown();
    }

    public void setReducedDebugInfo(boolean bl) {
        this.reducedDebugInfo = bl;
    }

    protected void closeContainer() {
        this.containerMenu = this.inventoryMenu;
    }

    private Pose getDesiredPose() {
        if (this.isSleeping()) {
            return Pose.SLEEPING;
        }
        if (this.isSwimming()) {
            return Pose.SWIMMING;
        }
        if (this.isFallFlying()) {
            return Pose.FALL_FLYING;
        }
        if (this.isAutoSpinAttack()) {
            return Pose.SPIN_ATTACK;
        }
        if (this.isShiftKeyDown() && !this.abilities.flying) {
            return Pose.CROUCHING;
        }
        return Pose.STANDING;
    }

    protected void tickRegeneration() {
    }

    public void handleShoulderEntities() {
    }

    protected void removeEntitiesOnShoulder() {
    }

    protected boolean isStayingOnGroundSurface() {
        boolean bl;
        boolean bl2 = this.isShiftKeyDown();
        if (this != V3.p.player) {
            bl = bl2;
        } else {
            Jd jd = new Jd();
            jd.R();
            bl = bl2 || jd.j();
        }
        return bl;
    }

    protected boolean updateIsUnderwater() {
        this.wasUnderwater = this.isEyeInFluid(FluidTags.WATER);
        return this.wasUnderwater;
    }

    private void turtleHelmetTick() {
        this.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 200, 0, false, false, true));
    }

    protected void doCloseContainer() {
    }

    public void increaseScore(int n) {
        int n2 = this.getScore();
        this.entityData.set(DATA_SCORE_ID, (Object)(n2 + n));
    }

    public void setLastDeathLocation(Optional<GlobalPos> optional) {
        this.lastDeathLocation = optional;
    }

    public void handleCreativeModeItemDrop(ItemStack itemStack) {
    }

    public boolean blockActionRestricted(Level level, BlockPos blockPos, GameType gameType) {
        if (!gameType.isBlockPlacingRestricted()) {
            return false;
        }
        if (gameType == GameType.SPECTATOR) {
            return true;
        }
        if (this.mayBuild()) {
            return false;
        }
        ItemStack itemStack = this.getMainHandItem();
        return itemStack.isEmpty() || !itemStack.canBreakBlockInAdventureMode(new BlockInWorld((LevelReader)level, blockPos, false));
    }

    protected ItemCooldowns createItemCooldowns() {
        return new ItemCooldowns();
    }

    protected void updatePlayerPose() {
        if (!this.canPlayerFitWithinBlocksAndEntitiesWhen(Pose.SWIMMING)) {
            return;
        }
        Pose pose = this.getDesiredPose();
        Pose pose2 = this.isSpectator() || this.isPassenger() || this.canPlayerFitWithinBlocksAndEntitiesWhen(pose) ? pose : (this.canPlayerFitWithinBlocksAndEntitiesWhen(Pose.CROUCHING) ? Pose.CROUCHING : Pose.SWIMMING);
        this.setPose(pose2);
    }

    public boolean isMobilityRestricted() {
        return this.hasEffect(MobEffects.BLINDNESS);
    }

    private boolean canCriticalAttack(Entity entity) {
        return this.fallDistance > 0.0 && !this.onGround() && !this.onClimbable() && !this.isInWater() && !this.isMobilityRestricted() && !this.isPassenger() && entity instanceof LivingEntity && !this.isSprinting();
    }

    public GameProfile getGameProfile() {
        return this.gameProfile;
    }

    public boolean canDropItems() {
        return true;
    }

    private void damageStatsAndHearts(Entity entity, float f) {
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)entity;
            float f2 = f - livingEntity.getHealth();
            this.awardStat(Stats.DAMAGE_DEALT, Math.round(f2 * 10.0f));
            if (this.level() instanceof ServerLevel && f2 > 2.0f) {
                int n = (int)((double)f2 * 0.5);
                ((ServerLevel)this.level()).sendParticles((ParticleOptions)ParticleTypes.DAMAGE_INDICATOR, entity.getX(), entity.getY(0.5), entity.getZ(), n, 0.1, 0.0, 0.1, 0.2);
            }
        }
    }

    private boolean cannotAttack(Entity entity) {
        if (!entity.isAttackable()) {
            return true;
        }
        return entity.skipAttackInteraction((Entity)((Object)this));
    }

    private void itemAttackInteraction(Entity entity, ItemStack itemStack, DamageSource damageSource, boolean bl) {
        Entity entity2 = entity;
        if (entity instanceof EnderDragonPart) {
            EnderDragonPart enderDragonPart = (EnderDragonPart)entity;
            entity2 = enderDragonPart.parentMob;
        }
        boolean bl2 = false;
        Object object = this.level();
        if (object instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)object;
            if (entity2 instanceof LivingEntity) {
                object = (LivingEntity)entity2;
                bl2 = itemStack.hurtEnemy((LivingEntity)object, (LivingEntity)((Object)this));
            }
            if (bl) {
                EnchantmentHelper.doPostAttackEffectsWithItemSource((ServerLevel)serverLevel, (Entity)entity, (DamageSource)damageSource, (ItemStack)itemStack);
            }
        }
        if (!this.level().isClientSide() && !itemStack.isEmpty() && entity2 instanceof LivingEntity) {
            if (bl2) {
                itemStack.postHurtEnemy((LivingEntity)entity2, (LivingEntity)((Object)this));
            }
            if (itemStack.isEmpty()) {
                if (itemStack == this.getMainHandItem()) {
                    this.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                } else {
                    this.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                }
            }
        }
    }

    private void playServerSideSound(SoundEvent soundEvent) {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), soundEvent, this.getSoundSource(), 1.0f, 1.0f);
    }

    private boolean isSweepAttack(boolean bl, boolean bl2, boolean bl3) {
        double d;
        double d2;
        if (bl && !bl2 && !bl3 && this.onGround() && (d2 = this.getKnownMovement().horizontalDistanceSqr()) < Mth.square((double)(d = (double)this.getSpeed() * 2.5))) {
            return this.getItemInHand(InteractionHand.MAIN_HAND).is(ItemTags.SWORDS);
        }
        return false;
    }

    public float getAttackStrengthScale(float f) {
        return Mth.clamp((float)(((float)this.attackStrengthTicker + f) / this.getCurrentItemAttackStrengthDelay()), (float)0.0f, (float)1.0f);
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
            double d = Mth.sin((double)((this != V3.p.player ? f3 : ((eR = _P.n()) == null ? f3 : ((tU = eR.I()) == null ? f3 : tU.b()))) * ((float)Math.PI / 180)));
            f3 = this.getYRot();
            livingEntity.knockback(0.4f, d, -Mth.cos((double)((this != V3.p.player ? f3 : ((eR = _P.n()) == null ? f3 : ((tU = eR.I()) == null ? f3 : tU.b()))) * ((float)Math.PI / 180))), damageSource, f5);
            EnchantmentHelper.doPostAttackEffects((ServerLevel)serverLevel, (Entity)livingEntity, (DamageSource)damageSource);
        }
        f3 = this.getYRot();
        double d = -Mth.sin((double)((this != V3.p.player ? f3 : ((eR = _P.n()) == null ? f3 : ((tU = eR.I()) == null ? f3 : tU.b()))) * ((float)Math.PI / 180)));
        f3 = this.getYRot();
        double d2 = Mth.cos((double)((this != V3.p.player ? f3 : ((eR = _P.n()) == null ? f3 : ((tU = eR.I()) == null ? f3 : tU.b()))) * ((float)Math.PI / 180)));
        serverLevel.sendParticles((ParticleOptions)ParticleTypes.SWEEP_ATTACK, this.getX() + d, this.getY(0.5), this.getZ() + d2, 0, d, 0.0, d2, 0.0);
    }

    private void attackVisualEffects(Entity entity, boolean bl, boolean bl2, boolean bl3, boolean bl4, float f) {
        if (bl) {
            this.playServerSideSound(SoundEvents.PLAYER_ATTACK_CRIT);
            this.crit(entity);
        }
        if (!(bl || bl2 || bl4)) {
            this.playServerSideSound(bl3 ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_WEAK);
        }
        if (f > 0.0f) {
            this.magicCrit(entity);
        }
    }

    private boolean isAboveGround(float f) {
        return this.onGround() || this.fallDistance < (double)f && !this.canFallAtLeast(0.0, 0.0, (double)f - this.fallDistance);
    }

    private boolean canFallAtLeast(double d, double d2, double d3) {
        AABB aABB = this.getBoundingBox();
        return this.level().noCollision((Entity)((Object)this), new AABB(aABB.minX + 1.0E-7 + d, aABB.minY - d3 - 1.0E-7, aABB.minZ + 1.0E-7 + d2, aABB.maxX - 1.0E-7 + d, aABB.minY, aABB.maxZ - 1.0E-7 + d2));
    }

    private DamageSource createAttackSource(ItemStack itemStack) {
        return itemStack.getDamageSource((LivingEntity)((Object)this));
    }

    public void openStructureBlock(StructureBlockEntity structureBlockEntity) {
    }

    protected float getEnchantedDamage(Entity entity, float f, DamageSource damageSource) {
        return f;
    }

    private boolean deflectProjectile(Entity entity) {
        Projectile projectile;
        if (entity.is(EntityTypeTags.REDIRECTABLE_PROJECTILE) && entity instanceof Projectile && (projectile = (Projectile)entity).deflect(ProjectileDeflection.AIM_DEFLECT, (Entity)((Object)this), EntityReference.of((UniquelyIdentifyable)this), true)) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, this.getSoundSource());
            return true;
        }
        return false;
    }

    private float baseDamageScaleFactor() {
        float f = this.getAttackStrengthScale(0.5f);
        return 0.2f + f * f * 0.8f;
    }

    public DamageSource createDamageSource() {
        return this.damageSources().playerAttack(this);
    }

    protected void internalSetAbsorptionAmount(float f) {
        this.getEntityData().set(DATA_PLAYER_ABSORPTION_ID, (Object)Float.valueOf(f));
    }

    protected float getMaxHeadRotationRelativeToBody() {
        if (this.isBlocking()) {
            return 15.0f;
        }
        return super.getMaxHeadRotationRelativeToBody();
    }

    private MutableComponent decorateDisplayNameComponent(MutableComponent mutableComponent) {
        String string = this.getGameProfile().name();
        return mutableComponent.withStyle(style -> style.withClickEvent((ClickEvent)new ClickEvent.SuggestCommand("/tell " + string + " ")).withHoverEvent(this.createHoverEvent()).withInsertion(string));
    }

    public float getCurrentItemAttackStrengthDelay() {
        return (float)(1.0 / this.getAttributeValue(Attributes.ATTACK_SPEED) * 20.0);
    }

    public void resetOnlyAttackStrengthTicker() {
        this.attackStrengthTicker = 0;
    }

    protected boolean canPlayerFitWithinBlocksAndEntitiesWhen(Pose pose) {
        return this.level().noCollision((Entity)((Object)this), this.getDimensions(pose).makeBoundingBox(this.position()).deflate(1.0E-7));
    }

    protected void destroyVanishingCursedItems() {
        for (int i = 0; i < this.inventory.getContainerSize(); ++i) {
            ItemStack itemStack = this.inventory.getItem(i);
            if (itemStack.isEmpty() || !EnchantmentHelper.has((ItemStack)itemStack, (DataComponentType)EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) continue;
            this.inventory.removeItemNoUpdate(i);
        }
    }

    public void updateTutorialInventoryAction(ItemStack itemStack, ItemStack itemStack2, ClickAction clickAction) {
    }

    protected boolean hasEnoughFoodToDoExhaustiveManoeuvres() {
        return this.getFoodData().hasEnoughFood() || this.getAbilities().mayfly;
    }

    
    private void handler$zfb000$fabric-entity-events-v1$onIsSleepingLongEnough(CallbackInfoReturnable callbackInfoReturnable) {
        if (callbackInfoReturnable.getReturnValueZ()) {
            callbackInfoReturnable.setReturnValue((Object)((EntitySleepEvents.AllowResettingTime)EntitySleepEvents.ALLOW_RESETTING_TIME.invoker()).allowResettingTime(this));
        }
    }

    
    public void handler$zfk000$fabric-events-interaction-v0$onPlayerInteractEntity(Entity entity, CallbackInfo callbackInfo) {
        Player player = this;
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            player = ((AttackEntityCallback)AttackEntityCallback.EVENT.invoker()).interact((Player)serverPlayer, (Level)serverPlayer.level(), InteractionHand.MAIN_HAND, entity, null);
            if (player != InteractionResult.PASS) {
                callbackInfo.cancel();
            }
        }
    }
}
