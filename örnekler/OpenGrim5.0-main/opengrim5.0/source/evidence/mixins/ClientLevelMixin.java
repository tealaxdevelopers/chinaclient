 

















package grim.mixins;

import a.JC;
import a.Jm;
import a.Yr;
import a.Yv;
import a.pi;
import a.su;
import a.tf;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import grim.mixin.Mixin;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintCache;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.EndFlashState;
import net.minecraft.client.renderer.LevelEventHandler;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.resources.sounds.DirectionalSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.Zone;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.entity.LevelCallback;
import net.minecraft.world.level.entity.TransientEntitySectionManager;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.WritableLevelData;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(target = "net.minecraft.client.multiplayer.ClientLevel")
public abstract class ClientLevelMixin {
    
    
    
    public void onEndLevelTick(CallbackInfo callbackInfo) {
        ((ClientTickEvents.EndLevelTick)ClientTickEvents.END_LEVEL_TICK.invoker()).onEndTick(this);
    }

    
    
    private void onReloadColor(CallbackInfo callbackInfo) {
        for (BlockTintCache blockTintCache : this.customColorCache.values()) {
            blockTintCache.invalidateAll();
        }
    }

    
    
    private void onResetChunkColor(ChunkPos chunkPos, CallbackInfo callbackInfo) {
        for (BlockTintCache blockTintCache : this.customColorCache.values()) {
            blockTintCache.invalidateForChunk(chunkPos.x(), chunkPos.z());
        }
    }

    
    
    private void onStartLevelTick(CallbackInfo callbackInfo) {
        ((ClientTickEvents.StartLevelTick)ClientTickEvents.START_LEVEL_TICK.invoker()).onStartTick(this);
    }

    
    
    private Object modifyNullCache(Object object, BlockPos blockPos, ColorResolver colorResolver) {
        if (object == null && (object = this.customColorCache.get((Object)colorResolver)) == null) {
            throw new UnsupportedOperationException("ClientLevel.getColor called with unregistered ColorResolver " + String.valueOf(colorResolver));
        }
        return object;
    }

    
    
    private void onCaptureSeed(ClientPacketListener clientPacketListener, ClientLevelData clientLevelData, ResourceKey resourceKey, Holder holder, int n, int n2, LevelExtractor levelExtractor, boolean bl, long l, int n3, CallbackInfo callbackInfo) {
        this.biomeZoomSeed = l;
    }

    
    
    private void onTrackChunkUnload(LevelChunk levelChunk, CallbackInfo callbackInfo) {
        ChunkPos chunkPos = levelChunk.getPos();
        this.chunkTracker.onChunkStatusRemoved(chunkPos.x(), chunkPos.z(), 3);
    }

    
    
    private void recovered$init(ClientPacketListener clientPacketListener, ClientLevelData clientLevelData, ResourceKey<Level> resourceKey, Holder<DimensionType> holder, int n, int n2, LevelExtractor levelExtractor, boolean bl, long l, int n3) {
        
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
        this.onCaptureSeed(clientPacketListener, clientLevelData, resourceKey, holder, n, n2, levelExtractor, bl, l, n3, null);
    }

    
    public void unload(LevelChunk levelChunk) {
        this.onTrackChunkUnload(levelChunk, null);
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
        this.onEndLevelTick(null);
    }

    
    public void disconnect(Component component) {
        CancellableEvent event = new CancellableEvent(false);
        Yr yr = new Yr();
        yr.R();
        this.connection.getConnection().disconnect(component);
        this.minecraft.getPlayerSocialManager().getPresenceHandler().tryUpdatePresence();
    }

    
    public void tickEntities() {
        this.onStartLevelTick(null);
        this.tickingEntities.forEach(entity -> {
            if (entity.isRemoved() || entity.isPassenger() || this.tickRateManager.isEntityFrozen(entity)) {
                return;
            }
            this.guardEntityTick(this::tickNonPassenger, (Entity)entity);
        });
    }

    
    public CrashReportCategory fillReportDetails(CrashReport crashReport) {
        CrashReportCategory crashReportCategory = super.fillReportDetails(crashReport);
        crashReportCategory.setDetail("Server brand", () -> this.minecraft.player.connection.serverBrand());
        crashReportCategory.setDetail("Server type", () -> this.minecraft.getSingleplayerServer() == null ? "Non-integrated multiplayer server" : "Integrated singleplayer server");
        crashReportCategory.setDetail("Tracked entity count", () -> String.valueOf(this.getEntityCount()));
        crashReportCategory.setDetail("Client weather", () -> String.format(Locale.ROOT, "Raining: %b, thundering: %b", this.isRaining(), this.isThundering()));
        return crashReportCategory;
    }

    
    public void addEntity(Entity entity) {
        CancellableEvent event = new CancellableEvent(false);
        JC jC = new JC(su.f((Entity)entity));
        jC.R();
        this.removeEntity(entity.getId(), Entity.RemovalReason.DISCARDED);
        this.entityStorage.addEntity((EntityAccess)entity);
    }

    
    public void onChunkLoaded(ChunkPos chunkPos) {
        CancellableEvent event = new CancellableEvent(false);
        Yv yv = new Yv(pi.l((ChunkPos)chunkPos));
        yv.R();
        this.tintCaches.forEach((colorResolver, blockTintCache) -> blockTintCache.invalidateForChunk(chunkPos.x(), chunkPos.z()));
        this.entityStorage.startTicking(chunkPos);
        this.onResetChunkColor(chunkPos, null);
    }

    
    public void clearTintCaches() {
        this.tintCaches.forEach((colorResolver, blockTintCache) -> blockTintCache.invalidateAll());
        this.onReloadColor(null);
    }

    
    public void removeEntity(int n, Entity.RemovalReason removalReason) {
        CancellableEvent event = new CancellableEvent(false);
        Entity entity = this.getEntity(n);
        Jm jm = new Jm(su.f((Entity)entity), tf.n((Entity.RemovalReason)removalReason));
        jm.R();
        Entity entity2 = (Entity)this.getEntities().get(n);
        if (entity2 != null) {
            entity2.setRemoved(removalReason);
            entity2.onClientRemoval();
        }
    }

    
    public int getBlockTint(BlockPos blockPos, ColorResolver colorResolver) {
        BlockTintCache blockTintCache = (BlockTintCache)this.modifyNullCache(this.tintCaches.get((Object)colorResolver), blockPos, colorResolver);
        return blockTintCache.getColor(blockPos);
    }

}
