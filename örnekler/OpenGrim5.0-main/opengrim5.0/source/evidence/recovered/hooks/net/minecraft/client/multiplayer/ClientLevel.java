 

















package net.minecraft.client.multiplayer;

import a.JC;
import a.Jm;
import a.Yr;
import a.Yv;
import a.pi;
import a.su;
import a.tf;
import b.b;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DynamicOps;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.SortedSet;
import java.util.function.BooleanSupplier;
import net.caffeinemc.mods.sodium.client.render.chunk.map.ChunkTracker;
import net.fabricmc.fabric.api.attachment.v1.GlobalAttachments;
import net.fabricmc.fabric.api.attachment.v1.GlobalAttachmentsProvider;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.impl.client.rendering.ColorResolverRegistryImpl;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.client.Camera;
import net.minecraft.client.ClientClockManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintCache;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.particle.FireworkParticles;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.EndFlashState;
import net.minecraft.client.renderer.LevelEventHandler;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.resources.sounds.DirectionalSoundInstance;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Cursor3D;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Position;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.attribute.AmbientParticle;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.entity.LevelCallback;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.entity.TransientEntitySectionManager;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.ticks.BlackholeTickAccess;
import net.minecraft.world.ticks.LevelTickAccess;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class ClientLevel
extends Level
implements BlockAndTintGetter,
CacheSlot.Cleaner<ClientLevel> {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Component DEFAULT_QUIT_MESSAGE = Component.translatable((String)"multiplayer.status.quitting");
    private static final double FLUID_PARTICLE_SPAWN_OFFSET = 0.05;
    private static final int NORMAL_LIGHT_UPDATES_PER_FRAME = 10;
    private static final int LIGHT_UPDATE_QUEUE_SIZE_THRESHOLD = 1000;
    private static final float RAIN_PARTICLES_PER_BLOCK = 0.225f;
    private static final int RAIN_RADIUS = 10;
    private final EntityTickList tickingEntities;
    private final TransientEntitySectionManager<Entity> entityStorage;
    private final ClientPacketListener connection;
    private final LevelExtractor levelExtractor;
    private final LevelEventHandler levelEventHandler;
    private final ClientLevelData clientLevelData;
    private final TickRateManager tickRateManager;
    private final EndFlashState endFlashState;
    private final Minecraft minecraft;
    private final List<AbstractClientPlayer> players;
    private final List<EnderDragonPart> dragonParts;
    private final Map<MapId, MapItemSavedData> mapData;
    private int skyFlashTime;
    private int rainSoundTime;
    private final Object2ObjectArrayMap<ColorResolver, BlockTintCache> tintCaches;
    private final ClientChunkCache chunkSource;
    private final Deque<Runnable> lightUpdateQueue;
    private int serverSimulationDistance;
    public BlockStatePredictionHandler blockStatePredictionHandler;
    private final Set<BlockEntity> globallyRenderedBlockEntities;
    private final ClientExplosionTracker explosionTracker;
    private final WorldBorder worldBorder;
    private final EnvironmentAttributeSystem environmentAttributes;
    private final Int2ObjectMap<BlockDestructionProgress> destroyingBlocks;
    private final Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress;
    private final int seaLevel;
    private static final Set<Item> MARKER_PARTICLE_ITEMS = Set.of(Items.BARRIER, Items.LIGHT);
    private final Reference2ReferenceMap customColorCache = ColorResolverRegistryImpl.createCustomCacheMap(colorResolver -> new BlockTintCache(blockPos -> this.calculateBlockTint((BlockPos)blockPos, (ColorResolver)colorResolver)));
    private long biomeZoomSeed;
    private final ChunkTracker chunkTracker = new ChunkTracker();

    public ClientLevel(ClientPacketListener clientPacketListener, ClientLevelData clientLevelData, ResourceKey<Level> resourceKey, Holder<DimensionType> holder, int n, int n2, LevelExtractor levelExtractor, boolean bl, long l, int n3) {
        super((WritableLevelData)clientLevelData, resourceKey, (RegistryAccess)clientPacketListener.registryAccess(), holder, true, bl, l, 1000000);
        this.tickingEntities = new EntityTickList();
        this.entityStorage = new TransientEntitySectionManager(Entity.class, (LevelCallback)new EntityCallbacks(this));
        this.minecraft = Minecraft.getInstance();
        this.players = Lists.newArrayList();
        this.dragonParts = Lists.newArrayList();
        this.mapData = Maps.newHashMap();
        this.tintCaches = (Object2ObjectArrayMap)Util.make((Object)new Object2ObjectArrayMap(3), object2ObjectArrayMap -> {
            object2ObjectArrayMap.put((Object)BiomeColors.GRASS_COLOR_RESOLVER, (Object)new BlockTintCache(blockPos -> this.calculateBlockTint((BlockPos)blockPos, BiomeColors.GRASS_COLOR_RESOLVER)));
            object2ObjectArrayMap.put((Object)BiomeColors.FOLIAGE_COLOR_RESOLVER, (Object)new BlockTintCache(blockPos -> this.calculateBlockTint((BlockPos)blockPos, BiomeColors.FOLIAGE_COLOR_RESOLVER)));
            object2ObjectArrayMap.put((Object)BiomeColors.DRY_FOLIAGE_COLOR_RESOLVER, (Object)new BlockTintCache(blockPos -> this.calculateBlockTint((BlockPos)blockPos, BiomeColors.DRY_FOLIAGE_COLOR_RESOLVER)));
            object2ObjectArrayMap.put((Object)BiomeColors.WATER_COLOR_RESOLVER, (Object)new BlockTintCache(blockPos -> this.calculateBlockTint((BlockPos)blockPos, BiomeColors.WATER_COLOR_RESOLVER)));
        });
        this.lightUpdateQueue = Queues.newArrayDeque();
        this.blockStatePredictionHandler = new BlockStatePredictionHandler();
        this.globallyRenderedBlockEntities = new ReferenceOpenHashSet();
        this.explosionTracker = new ClientExplosionTracker();
        this.worldBorder = new WorldBorder();
        this.destroyingBlocks = new Int2ObjectOpenHashMap();
        this.destructionProgress = new Long2ObjectOpenHashMap();
        this.connection = clientPacketListener;
        this.chunkSource = new ClientChunkCache(this, n);
        this.tickRateManager = new TickRateManager();
        this.clientLevelData = clientLevelData;
        this.levelExtractor = levelExtractor;
        this.seaLevel = n3;
        this.levelEventHandler = new LevelEventHandler(this.minecraft, this);
        this.endFlashState = ((DimensionType)holder.value()).hasEndFlashes() ? new EndFlashState() : null;
        this.setRespawnData(LevelData.RespawnData.of(resourceKey, (BlockPos)new BlockPos(8, 64, 8), (float)0.0f, (float)0.0f));
        this.serverSimulationDistance = n2;
        this.environmentAttributes = this.addEnvironmentAttributeLayers(EnvironmentAttributeSystem.builder()).build();
        this.updateSkyBrightness();
        this.handler$bfj000$sodium$captureSeed(clientPacketListener, clientLevelData, resourceKey, holder, n, n2, levelExtractor, bl, l, n3, null);
    }

    public String toString() {
        return "ClientLevel";
    }

    public void update() {
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("populateLightUpdates");
        this.pollLightUpdates();
        profilerFiller.popPush("runLightUpdates");
        this.getChunkSource().getLightEngine().runLightUpdates();
        profilerFiller.pop();
    }

    public void unload(LevelChunk levelChunk) {
        this.handler$bfl000$sodium$trackChunkUnload(levelChunk, null);
        levelChunk.clearAllBlockEntities();
        this.chunkSource.getLightEngine().setLightEnabled(levelChunk.getPos(), false);
        this.entityStorage.stopTicking(levelChunk.getPos());
    }

    public void tick(BooleanSupplier booleanSupplier) {
        this.updateSkyBrightness();
        if (this.tickRateManager().runsNormally()) {
            this.getWorldBorder().tick();
            this.tickTime();
            this.tickWeatherEffects();
            this.removeBlockBreakingProgress();
        }
        if (this.skyFlashTime > 0) {
            this.setSkyFlashTime(this.skyFlashTime - 1);
        }
        if (this.endFlashState != null) {
            this.endFlashState.tick(this.getDefaultClockTime());
            if (this.endFlashState.flashStartedThisTick() && !(this.minecraft.gui.screen() instanceof WinScreen)) {
                this.minecraft.getSoundManager().playDelayed((SoundInstance)new DirectionalSoundInstance(SoundEvents.WEATHER_END_FLASH, SoundSource.WEATHER, this.random, this.minecraft.gameRenderer.mainCamera(), this.endFlashState.getXAngle(), this.endFlashState.getYAngle()), 30);
            }
        }
        this.explosionTracker.tick(this);
        try (Zone zone = Profiler.get().zone("blocks");){
            this.chunkSource.tick(booleanSupplier, true);
        }
        JvmProfiler.INSTANCE.onClientTick(this.minecraft.getFps());
        this.environmentAttributes().invalidateTickCache();
        this.handler$zij000$fabric-lifecycle-events-v1$endLevelTick(null);
    }

    protected LevelEntityGetter<Entity> getEntities() {
        return this.entityStorage.getEntityGetter();
    }

    public Entity getEntity(int n) {
        return (Entity)this.getEntities().get(n);
    }

    
    public void handler$zij000$fabric-lifecycle-events-v1$endLevelTick(CallbackInfo callbackInfo) {
        ((ClientTickEvents.EndLevelTick)ClientTickEvents.END_LEVEL_TICK.invoker()).onEndTick(this);
    }

    
    private void handler$zpa000$fabric-rendering-v1$onReloadColor(CallbackInfo callbackInfo) {
        for (BlockTintCache blockTintCache : this.customColorCache.values()) {
            blockTintCache.invalidateAll();
        }
    }

    
    private void handler$zpa000$fabric-rendering-v1$onResetChunkColor(ChunkPos chunkPos, CallbackInfo callbackInfo) {
        for (BlockTintCache blockTintCache : this.customColorCache.values()) {
            blockTintCache.invalidateForChunk(chunkPos.x(), chunkPos.z());
        }
    }

    
    private void handler$zij000$fabric-lifecycle-events-v1$startLevelTick(CallbackInfo callbackInfo) {
        ((ClientTickEvents.StartLevelTick)ClientTickEvents.START_LEVEL_TICK.invoker()).onStartTick(this);
    }

    public List<AbstractClientPlayer> players() {
        return this.players;
    }

    public FeatureFlagSet enabledFeatures() {
        return this.connection.enabledFeatures();
    }

    public LevelTickAccess<Fluid> getFluidTicks() {
        return BlackholeTickAccess.emptyLevelList();
    }

    public LevelTickAccess<Block> getBlockTicks() {
        return BlackholeTickAccess.emptyLevelList();
    }

    public GlobalAttachments globalAttachments() {
        return ((GlobalAttachmentsProvider)this.connection).globalAttachments();
    }

    
    private Object modifyExpressionValue$zpa000$fabric-rendering-v1$modifyNullCache(Object object, BlockPos blockPos, ColorResolver colorResolver) {
        if (object == null && (object = this.customColorCache.get((Object)colorResolver)) == null) {
            throw new UnsupportedOperationException("ClientLevel.getColor called with unregistered ColorResolver " + String.valueOf(colorResolver));
        }
        return object;
    }

    public void explode(Entity entity, DamageSource damageSource, ExplosionDamageCalculator explosionDamageCalculator, double d, double d2, double d3, float f, boolean bl, Level.ExplosionInteraction explosionInteraction, ParticleOptions particleOptions, ParticleOptions particleOptions2, WeightedList<ExplosionParticleInfo> weightedList, Holder<SoundEvent> holder) {
    }

    public void setServerVerifiedBlockState(BlockPos blockPos, BlockState blockState, int n) {
        if (!this.blockStatePredictionHandler.updateKnownServerState(blockPos, blockState)) {
            super.setBlock(blockPos, blockState, n, 512);
        }
    }

    BlockStatePredictionHandler getBlockStatePredictionHandler() {
        return this.blockStatePredictionHandler;
    }

    private EnvironmentAttributeSystem.Builder addEnvironmentAttributeLayers(EnvironmentAttributeSystem.Builder builder) {
        builder.addDefaultLayers((Level)this);
        int n4 = ARGB.color((int)204, (int)204, (int)255);
        builder.addTimeBasedLayer(EnvironmentAttributes.SKY_COLOR, (n2, n3) -> {
            if (this.getSkyFlashTime() > 0) {
                return ARGB.srgbLerp((float)0.22f, (int)n2, (int)n4);
            }
            return n2;
        });
        builder.addTimeBasedLayer(EnvironmentAttributes.SKY_LIGHT_FACTOR, (f, n) -> Float.valueOf(this.getSkyFlashTime() > 0 ? 1.0f : f.floatValue()));
        return builder;
    }

    
    private void handler$bfj000$sodium$captureSeed(ClientPacketListener clientPacketListener, ClientLevelData clientLevelData, ResourceKey resourceKey, Holder holder, int n, int n2, LevelExtractor levelExtractor, boolean bl, long l, int n3, CallbackInfo callbackInfo) {
        this.biomeZoomSeed = l;
    }

    public Set<BlockEntity> getGloballyRenderedBlockEntities() {
        return this.globallyRenderedBlockEntities;
    }

    public int getServerSimulationDistance() {
        return this.serverSimulationDistance;
    }

    private void removeBlockBreakingProgress() {
        long l = this.getGameTime();
        if (l % 20L != 0L) {
            return;
        }
        ObjectIterator objectIterator = this.destroyingBlocks.values().iterator();
        while (objectIterator.hasNext()) {
            BlockDestructionProgress blockDestructionProgress = (BlockDestructionProgress)objectIterator.next();
            long l2 = blockDestructionProgress.getUpdatedRenderTick();
            if (l - l2 <= 400L) continue;
            objectIterator.remove();
            this.removeProgress(blockDestructionProgress);
        }
    }

    
    private void handler$bfl000$sodium$trackChunkUnload(LevelChunk levelChunk, CallbackInfo callbackInfo) {
        ChunkPos chunkPos = levelChunk.getPos();
        this.chunkTracker.onChunkStatusRemoved(chunkPos.x(), chunkPos.z(), 3);
    }

    public void setServerSimulationDistance(int n) {
        this.serverSimulationDistance = n;
    }

    public void setSectionDirtyWithNeighbors(int n, int n2, int n3) {
        this.levelExtractor.setSectionDirtyWithNeighbors(n, n2, n3);
    }

    public void disconnect(Component component) {
        b b2 = new b(false);
        Yr yr = new Yr();
        yr.R();
        this.connection.getConnection().disconnect(component);
        this.minecraft.getPlayerSocialManager().getPresenceHandler().tryUpdatePresence();
    }

    public Holder<Biome> getUncachedNoiseBiome(int n, int n2, int n3) {
        return this.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS);
    }

    public void addParticle(ParticleOptions particleOptions, boolean bl, boolean bl2, double d, double d2, double d3, double d4, double d5, double d6) {
        this.doAddParticle(particleOptions, particleOptions.getType().getOverrideLimiter() || bl, bl2, d, d2, d3, d4, d5, d6);
    }

    public void addParticle(ParticleOptions particleOptions, double d, double d2, double d3, double d4, double d5, double d6) {
        this.doAddParticle(particleOptions, particleOptions.getType().getOverrideLimiter(), false, d, d2, d3, d4, d5, d6);
    }

    public void playLocalSound(double d, double d2, double d3, SoundEvent soundEvent, SoundSource soundSource, float f, float f2, boolean bl) {
        this.playSound(d, d2, d3, soundEvent, soundSource, f, f2, bl, this.random.nextLong());
    }

    public void playLocalSound(Entity entity, SoundEvent soundEvent, SoundSource soundSource, float f, float f2) {
        this.minecraft.getSoundManager().play((SoundInstance)new EntityBoundSoundInstance(soundEvent, soundSource, f, f2, entity, this.random.nextLong()));
    }

    public EnvironmentAttributeSystem environmentAttributes() {
        return this.environmentAttributes;
    }

    public void animateTick(int n, int n2, int n3) {
        int n4 = 32;
        RandomSource randomSource = RandomSource.createThreadLocalInstance();
        Block block = this.getMarkerParticleTarget();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 667; ++i) {
            this.doAnimateTick(n, n2, n3, 16, randomSource, block, mutableBlockPos);
            this.doAnimateTick(n, n2, n3, 32, randomSource, block, mutableBlockPos);
        }
    }

    public LevelData.RespawnData getRespawnData() {
        return this.levelData.getRespawnData();
    }

    public WorldBorder getWorldBorder() {
        return this.worldBorder;
    }

    public Scoreboard getScoreboard() {
        return this.connection.scoreboard();
    }

    public ClientChunkCache getChunkSource() {
        return this.chunkSource;
    }

    public int getEntityCount() {
        return this.entityStorage.count();
    }

    public void tickEntities() {
        this.handler$zij000$fabric-lifecycle-events-v1$startLevelTick(null);
        this.tickingEntities.forEach(entity -> {
            if (entity.isRemoved() || entity.isPassenger() || this.tickRateManager.isEntityFrozen(entity)) {
                return;
            }
            this.guardEntityTick(this::tickNonPassenger, (Entity)entity);
        });
    }

    public void addBreakingBlockEffect(BlockPos blockPos, Direction direction) {
        BlockState blockState = this.getBlockState(blockPos);
        if (blockState.getRenderShape() == RenderShape.INVISIBLE || !blockState.shouldSpawnTerrainParticles()) {
            return;
        }
        int n = blockPos.getX();
        int n2 = blockPos.getY();
        int n3 = blockPos.getZ();
        float f = 0.1f;
        AABB aABB = blockState.getShape((BlockGetter)((Object)this), blockPos).bounds();
        double d = (double)n + this.random.nextDouble() * (aABB.maxX - aABB.minX - (double)0.2f) + (double)0.1f + aABB.minX;
        double d2 = (double)n2 + this.random.nextDouble() * (aABB.maxY - aABB.minY - (double)0.2f) + (double)0.1f + aABB.minY;
        double d3 = (double)n3 + this.random.nextDouble() * (aABB.maxZ - aABB.minZ - (double)0.2f) + (double)0.1f + aABB.minZ;
        if (direction == Direction.DOWN) {
            d2 = (double)n2 + aABB.minY - (double)0.1f;
        }
        if (direction == Direction.UP) {
            d2 = (double)n2 + aABB.maxY + (double)0.1f;
        }
        if (direction == Direction.NORTH) {
            d3 = (double)n3 + aABB.minZ - (double)0.1f;
        }
        if (direction == Direction.SOUTH) {
            d3 = (double)n3 + aABB.maxZ + (double)0.1f;
        }
        if (direction == Direction.WEST) {
            d = (double)n + aABB.minX - (double)0.1f;
        }
        if (direction == Direction.EAST) {
            d = (double)n + aABB.maxX + (double)0.1f;
        }
        this.minecraft.particleEngine.add(new TerrainParticle(this, d, d2, d3, 0.0, 0.0, 0.0, blockState, blockPos).setPower(0.2f).scale(0.6f));
    }

    private void spawnFluidParticle(double d, double d2, double d3, double d4, double d5, ParticleOptions particleOptions) {
        this.addParticle(particleOptions, Mth.lerp((double)this.random.nextDouble(), (double)d, (double)d2), d5, Mth.lerp((double)this.random.nextDouble(), (double)d3, (double)d4), 0.0, 0.0, 0.0);
    }

    private void trySpawnDripParticles(BlockPos blockPos, BlockState blockState, ParticleOptions particleOptions, boolean bl) {
        if (!blockState.getFluidState().isEmpty()) {
            return;
        }
        VoxelShape voxelShape = blockState.getCollisionShape((BlockGetter)((Object)this), blockPos);
        double d = voxelShape.max(Direction.Axis.Y);
        if (d < 1.0) {
            if (bl) {
                this.spawnFluidParticle(blockPos.getX(), blockPos.getX() + 1, blockPos.getZ(), blockPos.getZ() + 1, (double)(blockPos.getY() + 1) - 0.05, particleOptions);
            }
        } else if (!blockState.is(BlockTags.IMPERMEABLE)) {
            double d2 = voxelShape.min(Direction.Axis.Y);
            if (d2 > 0.0) {
                this.spawnParticle(blockPos, particleOptions, voxelShape, (double)blockPos.getY() + d2 - 0.05);
            } else {
                BlockPos blockPos2 = blockPos.below();
                BlockState blockState2 = this.getBlockState(blockPos2);
                VoxelShape voxelShape2 = blockState2.getCollisionShape((BlockGetter)((Object)this), blockPos2);
                double d3 = voxelShape2.max(Direction.Axis.Y);
                if (d3 < 1.0 && blockState2.getFluidState().isEmpty()) {
                    this.spawnParticle(blockPos, particleOptions, voxelShape, (double)blockPos.getY() - 0.05);
                }
            }
        }
    }

    private void spawnParticle(BlockPos blockPos, ParticleOptions particleOptions, VoxelShape voxelShape, double d) {
        this.spawnFluidParticle((double)blockPos.getX() + voxelShape.min(Direction.Axis.X), (double)blockPos.getX() + voxelShape.max(Direction.Axis.X), (double)blockPos.getZ() + voxelShape.min(Direction.Axis.Z), (double)blockPos.getZ() + voxelShape.max(Direction.Axis.Z), d, particleOptions);
    }

    public int getSeaLevel() {
        return this.seaLevel;
    }

    public void playSeededSound(Entity entity, double d, double d2, double d3, Holder<SoundEvent> holder, SoundSource soundSource, float f, float f2, long l) {
        if (entity == this.minecraft.player) {
            this.playSound(d, d2, d3, (SoundEvent)holder.value(), soundSource, f, f2, false, l);
        }
    }

    public void playSeededSound(Entity entity, Entity entity2, Holder<SoundEvent> holder, SoundSource soundSource, float f, float f2, long l) {
        if (entity == this.minecraft.player) {
            this.minecraft.getSoundManager().play((SoundInstance)new EntityBoundSoundInstance((SoundEvent)holder.value(), soundSource, f, f2, entity2, l));
        }
    }

    public void playPlayerSound(SoundEvent soundEvent, SoundSource soundSource, float f, float f2) {
        if (this.minecraft.player != null) {
            this.minecraft.getSoundManager().play((SoundInstance)new EntityBoundSoundInstance(soundEvent, soundSource, f, f2, (Entity)((Object)this.minecraft.player), this.random.nextLong()));
        }
    }

    public void addDestroyBlockEffect(BlockPos blockPos, BlockState blockState) {
        if (blockState.isAir() || !blockState.shouldSpawnTerrainParticles()) {
            return;
        }
        VoxelShape voxelShape = blockState.getShape((BlockGetter)((Object)this), blockPos);
        double d7 = 0.25;
        voxelShape.forAllBoxes((d, d2, d3, d4, d5, d6) -> {
            double d7 = Math.min(1.0, d4 - d);
            double d8 = Math.min(1.0, d5 - d2);
            double d9 = Math.min(1.0, d6 - d3);
            int n = Math.max(2, Mth.ceil((double)(d7 / 0.25)));
            int n2 = Math.max(2, Mth.ceil((double)(d8 / 0.25)));
            int n3 = Math.max(2, Mth.ceil((double)(d9 / 0.25)));
            for (int i = 0; i < n; ++i) {
                for (int j = 0; j < n2; ++j) {
                    for (int k = 0; k < n3; ++k) {
                        double d10 = ((double)i + 0.5) / (double)n;
                        double d11 = ((double)j + 0.5) / (double)n2;
                        double d12 = ((double)k + 0.5) / (double)n3;
                        double d13 = d10 * d7 + d;
                        double d14 = d11 * d8 + d2;
                        double d15 = d12 * d9 + d3;
                        this.minecraft.particleEngine.add((Particle)new TerrainParticle(this, (double)blockPos.getX() + d13, (double)blockPos.getY() + d14, (double)blockPos.getZ() + d15, d10 - 0.5, d11 - 0.5, d12 - 0.5, blockState, blockPos));
                    }
                }
            }
        });
    }

    public void setBlocksDirty(BlockPos blockPos, BlockState blockState, BlockState blockState2) {
        this.levelExtractor.setBlockDirty(blockPos, blockState, blockState2);
    }

    public void sendBlockUpdated(BlockPos blockPos, BlockState blockState, BlockState blockState2, int n) {
        this.levelExtractor.blockChanged(blockPos, n);
    }

    public ClientLevelData getLevelData() {
        return this.clientLevelData;
    }

    public boolean shouldTickDeath(Entity entity) {
        return entity.chunkPosition().getChessboardDistance(this.minecraft.player.chunkPosition()) <= this.serverSimulationDistance;
    }

    public List<EnderDragonPart> dragonParts() {
        return this.dragonParts;
    }

    public void setRespawnData(LevelData.RespawnData respawnData) {
        this.levelData.setSpawn(this.getWorldBorderAdjustedRespawnData(respawnData));
    }

    public void onBlockEntityAdded(BlockEntity blockEntity) {
        BlockEntityRenderer blockEntityRenderer = this.minecraft.getBlockEntityRenderDispatcher().getRenderer(blockEntity);
        if (blockEntityRenderer != null && blockEntityRenderer.shouldRenderOffScreen()) {
            this.globallyRenderedBlockEntities.add(blockEntity);
        }
    }

    public void addAlwaysVisibleParticle(ParticleOptions particleOptions, double d, double d2, double d3, double d4, double d5, double d6) {
        this.doAddParticle(particleOptions, false, true, d, d2, d3, d4, d5, d6);
    }

    public void addAlwaysVisibleParticle(ParticleOptions particleOptions, boolean bl, double d, double d2, double d3, double d4, double d5, double d6) {
        this.doAddParticle(particleOptions, particleOptions.getType().getOverrideLimiter() || bl, true, d, d2, d3, d4, d5, d6);
    }

    public TickRateManager tickRateManager() {
        return this.tickRateManager;
    }

    public String gatherChunkSourceStats() {
        return "Chunks[C] W: " + this.chunkSource.gatherStats() + " E: " + this.entityStorage.gatherStats();
    }

    public List<Entity> getPushableEntities(Entity entity, AABB aABB) {
        LocalPlayer localPlayer = this.minecraft.player;
        if (localPlayer != null && localPlayer != entity && localPlayer.getBoundingBox().intersects(aABB) && EntitySelector.pushableBy((Entity)entity).test(localPlayer)) {
            return List.of(localPlayer);
        }
        return List.of();
    }

    public void destroyBlockProgress(int n, BlockPos blockPos, int n2) {
        if (n2 < 0 || n2 >= 10) {
            BlockDestructionProgress blockDestructionProgress = (BlockDestructionProgress)this.destroyingBlocks.remove(n);
            if (blockDestructionProgress != null) {
                this.removeProgress(blockDestructionProgress);
            }
        } else {
            BlockDestructionProgress blockDestructionProgress = (BlockDestructionProgress)this.destroyingBlocks.get(n);
            if (blockDestructionProgress != null) {
                this.removeProgress(blockDestructionProgress);
            }
            if (blockDestructionProgress == null || blockDestructionProgress.getPos().getX() != blockPos.getX() || blockDestructionProgress.getPos().getY() != blockPos.getY() || blockDestructionProgress.getPos().getZ() != blockPos.getZ()) {
                blockDestructionProgress = new BlockDestructionProgress(n, blockPos);
                this.destroyingBlocks.put(n, (Object)blockDestructionProgress);
            }
            blockDestructionProgress.setProgress(n2);
            blockDestructionProgress.updateTick(this.getGameTime());
            ((SortedSet)this.destructionProgress.computeIfAbsent(blockDestructionProgress.getPos().asLong(), l -> Sets.newTreeSet())).add(blockDestructionProgress);
        }
    }

    public void setSkyFlashTime(int n) {
        this.skyFlashTime = n;
    }

    public CrashReportCategory fillReportDetails(CrashReport crashReport) {
        CrashReportCategory crashReportCategory = super.fillReportDetails(crashReport);
        crashReportCategory.setDetail("Server brand", () -> this.minecraft.player.connection.serverBrand());
        crashReportCategory.setDetail("Server type", () -> this.minecraft.getSingleplayerServer() == null ? "Non-integrated multiplayer server" : "Integrated singleplayer server");
        crashReportCategory.setDetail("Tracked entity count", () -> String.valueOf(this.getEntityCount()));
        crashReportCategory.setDetail("Client weather", () -> String.format(Locale.ROOT, "Raining: %b, thundering: %b", this.isRaining(), this.isThundering()));
        return crashReportCategory;
    }

    public void createFireworks(double d, double d2, double d3, double d4, double d5, double d6, List<FireworkExplosion> list) {
        if (list.isEmpty()) {
            for (int i = 0; i < this.random.nextInt(3) + 2; ++i) {
                this.addParticle((ParticleOptions)ParticleTypes.POOF, d, d2, d3, this.random.nextGaussian() * 0.05, 0.005, this.random.nextGaussian() * 0.05);
            }
        } else {
            this.minecraft.particleEngine.add((Particle)new FireworkParticles.Starter(this, d, d2, d3, d4, d5, d6, this.minecraft.particleEngine, list));
        }
    }

    public void globalLevelEvent(int n, BlockPos blockPos, int n2) {
        this.levelEventHandler.globalLevelEvent(n, blockPos, n2);
    }

    public Biome.Precipitation getPrecipitationAt(BlockPos blockPos) {
        if (!this.chunkSource.hasChunk(SectionPos.blockToSectionCoord((int)blockPos.getX()), SectionPos.blockToSectionCoord((int)blockPos.getZ()))) {
            return Biome.Precipitation.NONE;
        }
        Biome biome = (Biome)this.getBiome(blockPos).value();
        return biome.getPrecipitationAt(blockPos, this.getSeaLevel());
    }

    public int getClientLeafTintColor(BlockPos blockPos) {
        BlockState blockState = this.getBlockState(blockPos);
        BlockTintSource blockTintSource = Minecraft.getInstance().getBlockColors().getTintSource(blockState, 0);
        return blockTintSource != null ? blockTintSource.colorInWorld(blockState, (BlockAndTintGetter)this, blockPos) : -1;
    }

    public PotionBrewing potionBrewing() {
        return this.connection.potionBrewing();
    }

    public ClientClockManager clockManager() {
        return this.connection.clockManager();
    }

    public void sendPacketToServer(Packet<?> packet) {
        this.connection.send(packet);
    }

    public RecipeAccess recipeAccess() {
        return this.connection.recipes();
    }

    public MapItemSavedData getMapData(MapId mapId) {
        return this.mapData.get(mapId);
    }

    public FuelValues fuelValues() {
        return this.connection.fuelValues();
    }

    public boolean hasChunk(int n, int n2) {
        return true;
    }

    public void tickNonPassenger(Entity entity) {
        entity.setOldPosAndRot();
        ++entity.tickCount;
        Profiler.get().push(() -> entity.typeHolder().getRegisteredName());
        entity.tick();
        Profiler.get().pop();
        for (Entity entity2 : entity.getPassengers()) {
            this.tickPassenger(entity, entity2);
        }
    }

    private void tickPassenger(Entity entity, Entity entity2) {
        if (entity2.isRemoved() || entity2.getVehicle() != entity) {
            entity2.stopRiding();
            return;
        }
        if (!(entity2 instanceof Player) && !this.tickingEntities.contains(entity2)) {
            return;
        }
        entity2.setOldPosAndRot();
        ++entity2.tickCount;
        entity2.rideTick();
        for (Entity entity3 : entity2.getPassengers()) {
            this.tickPassenger(entity2, entity3);
        }
    }

    private void playSound(double d, double d2, double d3, SoundEvent soundEvent, SoundSource soundSource, float f, float f2, boolean bl, long l) {
        double d4 = this.minecraft.gameRenderer.mainCamera().position().distanceToSqr(d, d2, d3);
        SimpleSoundInstance simpleSoundInstance = new SimpleSoundInstance(soundEvent, soundSource, f, f2, RandomSource.create((long)l), d, d2, d3);
        if (bl && d4 > 100.0) {
            double d5 = Math.sqrt(d4) / 40.0;
            this.minecraft.getSoundManager().playDelayed((SoundInstance)simpleSoundInstance, (int)(d5 * 20.0));
        } else {
            this.minecraft.getSoundManager().play((SoundInstance)simpleSoundInstance);
        }
    }

    public boolean setBlock(BlockPos blockPos, BlockState blockState, int n, int n2) {
        if (this.blockStatePredictionHandler.isPredicting()) {
            BlockState blockState2 = this.getBlockState(blockPos);
            boolean bl = super.setBlock(blockPos, blockState, n, n2);
            if (bl) {
                this.blockStatePredictionHandler.retainKnownServerState(blockPos, blockState2, this.minecraft.player);
            }
            return bl;
        }
        return super.setBlock(blockPos, blockState, n, n2);
    }

    public void levelEvent(Entity entity, int n, BlockPos blockPos, int n2) {
        try {
            this.levelEventHandler.levelEvent(n, blockPos, n2);
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"Playing level event");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Level event being played");
            crashReportCategory.setDetail("Block coordinates", (Object)CrashReportCategory.formatLocation((LevelHeightAccessor)this, (BlockPos)blockPos));
            crashReportCategory.setDetail("Event source", (Object)entity);
            crashReportCategory.setDetail("Event type", (Object)n);
            crashReportCategory.setDetail("Event data", (Object)n2);
            throw new ReportedException(crashReport);
        }
    }

    public void gameEvent(Holder<GameEvent> holder, Vec3 vec3, GameEvent.Context context) {
    }

    private void tickTime() {
        long l = this.clientLevelData.getGameTime() + 1L;
        this.clientLevelData.setGameTime(l);
        this.clockManager().tick(l);
    }

    public void addEntity(Entity entity) {
        b b2 = new b(false);
        JC jC = new JC(su.f((Entity)entity));
        jC.R();
        this.removeEntity(entity.getId(), Entity.RemovalReason.DISCARDED);
        this.entityStorage.addEntity((EntityAccess)entity);
    }

    protected void addMapData(Map<MapId, MapItemSavedData> map) {
        this.mapData.putAll(map);
    }

    public void handleBlockChangedAck(int n) {
        if (SharedConstants.DEBUG_BLOCK_BREAK) {
            LOGGER.debug("ACK {}", (Object)n);
        }
        this.blockStatePredictionHandler.endPredictionsUpTo(n, this);
    }

    public void syncBlockState(BlockPos blockPos, BlockState blockState, Vec3 vec3) {
        BlockState blockState2 = this.getBlockState(blockPos);
        if (blockState2 != blockState) {
            this.setBlock(blockPos, blockState, 19);
            LocalPlayer localPlayer = this.minecraft.player;
            if (vec3 != null && this == localPlayer.level() && localPlayer.isColliding(blockPos, blockState)) {
                localPlayer.absSnapTo(vec3.x, vec3.y, vec3.z);
            }
        }
    }

    public EndFlashState endFlashState() {
        return this.endFlashState;
    }

    public Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress() {
        return this.destructionProgress;
    }

    private void removeProgress(BlockDestructionProgress blockDestructionProgress) {
        long l = blockDestructionProgress.getPos().asLong();
        Set set = (Set)this.destructionProgress.get(l);
        set.remove(blockDestructionProgress);
        if (set.isEmpty()) {
            this.destructionProgress.remove(l);
        }
    }

    private void doAddParticle(ParticleOptions particleOptions, boolean bl, boolean bl2, double d, double d2, double d3, double d4, double d5, double d6) {
        try {
            Camera camera = this.minecraft.gameRenderer.mainCamera();
            ParticleStatus particleStatus = this.calculateParticleLevel(bl2);
            if (bl) {
                this.minecraft.particleEngine.createParticle(particleOptions, d, d2, d3, d4, d5, d6);
                return;
            }
            if (camera.position().distanceToSqr(d, d2, d3) > 1024.0) {
                return;
            }
            if (particleStatus == ParticleStatus.MINIMAL) {
                return;
            }
            this.minecraft.particleEngine.createParticle(particleOptions, d, d2, d3, d4, d5, d6);
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"Exception while adding particle");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Particle being added");
            crashReportCategory.setDetail("ID", (Object)BuiltInRegistries.PARTICLE_TYPE.getKey((Object)particleOptions.getType()));
            crashReportCategory.setDetail("Parameters", () -> ParticleTypes.CODEC.encodeStart((DynamicOps)this.registryAccess().createSerializationContext((DynamicOps)NbtOps.INSTANCE), (Object)particleOptions).toString());
            crashReportCategory.setDetail("Position", () -> CrashReportCategory.formatLocation((LevelHeightAccessor)this, (double)d, (double)d2, (double)d3));
            throw new ReportedException(crashReport);
        }
    }

    public void overrideMapData(MapId mapId, MapItemSavedData mapItemSavedData) {
        this.mapData.put(mapId, mapItemSavedData);
    }

    public void onChunkLoaded(ChunkPos chunkPos) {
        b b2 = new b(false);
        Yv yv = new Yv(pi.l((ChunkPos)chunkPos));
        yv.R();
        this.tintCaches.forEach((colorResolver, blockTintCache) -> blockTintCache.invalidateForChunk(chunkPos.x(), chunkPos.z()));
        this.entityStorage.startTicking(chunkPos);
        this.handler$zpa000$fabric-rendering-v1$onResetChunkColor(chunkPos, null);
    }

    public void clearTintCaches() {
        this.tintCaches.forEach((colorResolver, blockTintCache) -> blockTintCache.invalidateAll());
        this.handler$zpa000$fabric-rendering-v1$onReloadColor(null);
    }

    public boolean isTickingEntity(Entity entity) {
        return this.tickingEntities.contains(entity);
    }

    public void doAnimateTick(int n, int n2, int n3, int n4, RandomSource randomSource, Block block, BlockPos.MutableBlockPos mutableBlockPos) {
        int n5 = n + this.random.nextInt(n4) - this.random.nextInt(n4);
        int n6 = n2 + this.random.nextInt(n4) - this.random.nextInt(n4);
        int n7 = n3 + this.random.nextInt(n4) - this.random.nextInt(n4);
        mutableBlockPos.set(n5, n6, n7);
        BlockState blockState = this.getBlockState((BlockPos)mutableBlockPos);
        blockState.getBlock().animateTick(blockState, this, (BlockPos)mutableBlockPos, randomSource);
        FluidState fluidState = this.getFluidState((BlockPos)mutableBlockPos);
        if (!fluidState.isEmpty()) {
            fluidState.animateTick((Level)this, (BlockPos)mutableBlockPos, randomSource);
            ParticleOptions particleOptions = fluidState.getDripParticle();
            if (particleOptions != null && this.random.nextInt(10) == 0) {
                boolean bl = blockState.isFaceSturdy((BlockGetter)((Object)this), (BlockPos)mutableBlockPos, Direction.DOWN);
                BlockPos blockPos = mutableBlockPos.below();
                this.trySpawnDripParticles(blockPos, this.getBlockState(blockPos), particleOptions, bl);
            }
        }
        if (block == blockState.getBlock()) {
            this.addParticle((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK_MARKER, blockState), (double)n5 + 0.5, (double)n6 + 0.5, (double)n7 + 0.5, 0.0, 0.0, 0.0);
        }
        if (!blockState.isCollisionShapeFullBlock((BlockGetter)((Object)this), (BlockPos)mutableBlockPos)) {
            for (AmbientParticle ambientParticle : (List)this.environmentAttributes().getValue(EnvironmentAttributes.AMBIENT_PARTICLES, (BlockPos)mutableBlockPos)) {
                if (!ambientParticle.canSpawn(this.random)) continue;
                this.addParticle(ambientParticle.particle(), (double)mutableBlockPos.getX() + this.random.nextDouble(), (double)mutableBlockPos.getY() + this.random.nextDouble(), (double)mutableBlockPos.getZ() + this.random.nextDouble(), 0.0, 0.0, 0.0);
            }
        }
    }

    public void setTimeFromServer(long l) {
        this.clientLevelData.setGameTime(l);
    }

    public void pollLightUpdates() {
        Runnable runnable;
        int n = this.lightUpdateQueue.size();
        int n2 = n < 1000 ? Math.max(10, n / 10) : n;
        for (int i = 0; i < n2 && (runnable = this.lightUpdateQueue.poll()) != null; ++i) {
            runnable.run();
        }
    }

    private Block getMarkerParticleTarget() {
        ItemStack itemStack;
        Item item;
        if (this.minecraft.gameMode.getPlayerMode() == GameType.CREATIVE && MARKER_PARTICLE_ITEMS.contains(item = (itemStack = this.minecraft.player.getMainHandItem()).getItem()) && item instanceof BlockItem) {
            BlockItem blockItem = (BlockItem)item;
            return blockItem.getBlock();
        }
        return null;
    }

    public Iterable<Entity> entitiesForRendering() {
        return this.getEntities().getAll();
    }

    public void setSectionRangeDirty(int n, int n2, int n3, int n4, int n5, int n6) {
        this.levelExtractor.setSectionRangeDirty(n, n2, n3, n4, n5, n6);
    }

    public void tickWeatherEffects() {
        ParticleStatus particleStatus = (ParticleStatus)this.minecraft.options.particles().get();
        int n = (Integer)this.minecraft.options.weatherRadius().get();
        float f = this.getRainLevel(1.0f);
        if (f <= 0.0f) {
            return;
        }
        RandomSource randomSource = RandomSource.createThreadLocalInstance((long)(this.getGameTime() * 312987231L));
        BlockPos blockPos = BlockPos.containing((Position)this.minecraft.gameRenderer.mainCamera().position());
        BlockPos blockPos2 = null;
        int n2 = 2 * n + 1;
        int n3 = n2 * n2;
        int n4 = (int)(0.225f * (float)n3 * f * f) / (particleStatus == ParticleStatus.DECREASED ? 2 : 1);
        for (int i = 0; i < n4; ++i) {
            int n5;
            int n6 = randomSource.nextInt(n2) - n;
            BlockPos blockPos3 = this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, blockPos.offset(n6, 0, n5 = randomSource.nextInt(n2) - n));
            if (blockPos3.getY() <= this.getMinY() || blockPos3.getY() > blockPos.getY() + 10 || blockPos3.getY() < blockPos.getY() - 10 || this.getPrecipitationAt(blockPos3) != Biome.Precipitation.RAIN) continue;
            blockPos2 = blockPos3.below();
            if (particleStatus == ParticleStatus.MINIMAL) break;
            double d = randomSource.nextDouble();
            double d2 = randomSource.nextDouble();
            BlockState blockState = this.getBlockState(blockPos2);
            FluidState fluidState = this.getFluidState(blockPos2);
            VoxelShape voxelShape = blockState.getCollisionShape((BlockGetter)((Object)this), blockPos2);
            double d3 = voxelShape.max(Direction.Axis.Y, d, d2);
            double d4 = fluidState.getHeight((BlockGetter)((Object)this), blockPos2);
            double d5 = Math.max(d3, d4);
            SimpleParticleType simpleParticleType = fluidState.is(FluidTags.LAVA) || blockState.is((Object)Blocks.MAGMA_BLOCK) || CampfireBlock.isLitCampfire((BlockState)blockState) ? ParticleTypes.SMOKE : ParticleTypes.RAIN;
            this.addParticle((ParticleOptions)simpleParticleType, (double)blockPos2.getX() + d, (double)blockPos2.getY() + d5, (double)blockPos2.getZ() + d2, 0.0, 0.0, 0.0);
        }
        if (blockPos2 != null && randomSource.nextInt(3) < this.rainSoundTime++) {
            this.rainSoundTime = 0;
            if (blockPos2.getY() > blockPos.getY() + 1 && this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, blockPos).getY() > Mth.floor((float)blockPos.getY())) {
                this.playLocalSound(blockPos2, SoundEvents.WEATHER_RAIN_ABOVE, SoundSource.WEATHER, 0.1f, 0.5f, false);
            } else {
                this.playLocalSound(blockPos2, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, 0.2f, 1.0f, false);
            }
        }
    }

    private ParticleStatus calculateParticleLevel(boolean bl) {
        ParticleStatus particleStatus = (ParticleStatus)this.minecraft.options.particles().get();
        if (bl && particleStatus == ParticleStatus.MINIMAL && this.random.nextInt(10) == 0) {
            particleStatus = ParticleStatus.DECREASED;
        }
        if (particleStatus == ParticleStatus.DECREASED && this.random.nextInt(3) == 0) {
            particleStatus = ParticleStatus.MINIMAL;
        }
        return particleStatus;
    }

    public void queueLightUpdate(Runnable runnable) {
        this.lightUpdateQueue.add(runnable);
    }

    public void removeEntity(int n, Entity.RemovalReason removalReason) {
        b b2 = new b(false);
        Entity entity = this.getEntity(n);
        Jm jm = new Jm(su.f((Entity)entity), tf.n((Entity.RemovalReason)removalReason));
        jm.R();
        Entity entity2 = (Entity)this.getEntities().get(n);
        if (entity2 != null) {
            entity2.setRemoved(removalReason);
            entity2.onClientRemoval();
        }
    }

    public int calculateBlockTint(BlockPos blockPos, ColorResolver colorResolver) {
        int n = (Integer)Minecraft.getInstance().options.biomeBlendRadius().get();
        if (n == 0) {
            return colorResolver.getColor((Biome)this.getBiome(blockPos).value(), (double)blockPos.getX(), (double)blockPos.getZ());
        }
        int n2 = (n * 2 + 1) * (n * 2 + 1);
        int n3 = 0;
        int n4 = 0;
        int n5 = 0;
        Cursor3D cursor3D = new Cursor3D(blockPos.getX() - n, blockPos.getY(), blockPos.getZ() - n, blockPos.getX() + n, blockPos.getY(), blockPos.getZ() + n);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        while (cursor3D.advance()) {
            mutableBlockPos.set(cursor3D.nextX(), cursor3D.nextY(), cursor3D.nextZ());
            int n6 = colorResolver.getColor((Biome)this.getBiome((BlockPos)mutableBlockPos).value(), (double)mutableBlockPos.getX(), (double)mutableBlockPos.getZ());
            n3 += ARGB.red((int)n6);
            n4 += ARGB.green((int)n6);
            n5 += ARGB.blue((int)n6);
        }
        return ARGB.color((int)(n3 / n2), (int)(n4 / n2), (int)(n5 / n2));
    }

    public void trackExplosionEffects(Vec3 vec3, float f, int n, WeightedList<ExplosionParticleInfo> weightedList) {
        this.explosionTracker.track(vec3, f, n, weightedList);
    }

    protected Map<MapId, MapItemSavedData> getAllMapData() {
        return ImmutableMap.copyOf(this.mapData);
    }

    public void registerForCleaning(CacheSlot<ClientLevel, ?> cacheSlot) {
        this.connection.registerForCleaning(cacheSlot);
    }

    public ChunkTracker sodium$getTracker() {
        return Objects.requireNonNull(this.chunkTracker);
    }

    public int getBlockTint(BlockPos blockPos, ColorResolver colorResolver) {
        BlockTintCache blockTintCache = (BlockTintCache)this.modifyExpressionValue$zpa000$fabric-rendering-v1$modifyNullCache(this.tintCaches.get((Object)colorResolver), blockPos, colorResolver);
        return blockTintCache.getColor(blockPos);
    }

    public CardinalLighting cardinalLighting() {
        return this.dimensionType().cardinalLightType().get();
    }

    private int getSkyFlashTime() {
        return (Boolean)this.minecraft.options.hideLightningFlash().get() != false ? 0 : this.skyFlashTime;
    }

    public long sodium$getBiomeZoomSeed() {
        return this.biomeZoomSeed;
    }
}
