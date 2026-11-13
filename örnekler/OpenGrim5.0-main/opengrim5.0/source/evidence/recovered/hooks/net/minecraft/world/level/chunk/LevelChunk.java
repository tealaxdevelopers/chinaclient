 

















package net.minecraft.world.level.chunk;

import a.FJ;
import a.Yt;
import a.pi;
import b.b;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.impl.attachment.AttachmentTargetImpl;
import net.fabricmc.fabric.impl.attachment.AttachmentTypeImpl;
import net.fabricmc.fabric.impl.attachment.sync.AttachmentChange;
import net.fabricmc.fabric.impl.attachment.sync.AttachmentSync;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.debug.DebugStructureInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.gameevent.EuclideanGameEventListenerRegistry;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.GameEventListenerRegistry;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.TickContainerAccess;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class LevelChunk
extends ChunkAccess
implements DebugValueSource,
AttachmentTargetImpl {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final TickingBlockEntity NULL_TICKER = new  ;
    private final Map<BlockPos, RebindableTickingBlockEntityWrapper> tickersInLevel = Maps.newHashMap();
    private boolean loaded;
    private final Level level;
    private Supplier<FullChunkStatus> fullStatus;
    private PostLoadProcessor postLoad;
    private final Int2ObjectMap<GameEventListenerRegistry> gameEventListenerRegistrySections;
    private final LevelChunkTicks<Block> blockTicks;
    private final LevelChunkTicks<Fluid> fluidTicks;
    private UnsavedListener unsavedListener = chunkPos -> {};

    public LevelChunk(ServerLevel serverLevel, ProtoChunk protoChunk, PostLoadProcessor postLoadProcessor) {
        this((Level)serverLevel, protoChunk.getPos(), protoChunk.getUpgradeData(), (LevelChunkTicks<Block>)protoChunk.unpackBlockTicks(), (LevelChunkTicks<Fluid>)protoChunk.unpackFluidTicks(), protoChunk.getInhabitedTime(), protoChunk.getSections(), postLoadProcessor, protoChunk.getBlendingData());
        if (!Collections.disjoint(protoChunk.pendingBlockEntities.keySet(), protoChunk.blockEntities.keySet())) {
            LOGGER.error("Chunk at {} contains duplicated block entities", (Object)protoChunk.getPos());
        }
        for (Object object : protoChunk.getBlockEntities().values()) {
            this.setBlockEntity((BlockEntity)object);
        }
        this.pendingBlockEntities.putAll(protoChunk.getBlockEntityNbts());
        for (int i = 0; i < protoChunk.getPostProcessing().length; ++i) {
            this.postProcessing[i] = protoChunk.getPostProcessing()[i];
        }
        this.setAllStarts(protoChunk.getAllStarts());
        this.setAllReferences(protoChunk.getAllReferences());
        for (Object object : protoChunk.getHeightmaps()) {
            if (!ChunkStatus.FULL.heightmapsAfter().contains(object.getKey())) continue;
            this.setHeightmap((Heightmap.Types)object.getKey(), ((Heightmap)object.getValue()).getRawData());
        }
        this.skyLightSources = protoChunk.skyLightSources;
        this.setLightCorrect(protoChunk.isLightCorrect());
        this.markUnsaved();
        this.handler$zdc000$fabric-data-attachment-api-v1$transferProtoChunkAttachment(serverLevel, protoChunk, postLoadProcessor, null);
    }

    public LevelChunk(Level level, ChunkPos chunkPos2, UpgradeData upgradeData, LevelChunkTicks<Block> levelChunkTicks, LevelChunkTicks<Fluid> levelChunkTicks2, long l, LevelChunkSection[] levelChunkSectionArray, PostLoadProcessor postLoadProcessor, BlendingData blendingData) {
        super(chunkPos2, upgradeData, (LevelHeightAccessor)level, level.palettedContainerFactory(), l, levelChunkSectionArray, blendingData);
        this.level = level;
        this.gameEventListenerRegistrySections = new Int2ObjectOpenHashMap();
        for (Heightmap.Types types : Heightmap.Types.values()) {
            if (!ChunkStatus.FULL.heightmapsAfter().contains(types)) continue;
            this.heightmaps.put(types, new Heightmap((ChunkAccess)this, types));
        }
        this.postLoad = postLoadProcessor;
        this.blockTicks = levelChunkTicks;
        this.fluidTicks = levelChunkTicks2;
    }

    public LevelChunk(Level level, ChunkPos chunkPos) {
        this(level, chunkPos, UpgradeData.EMPTY, (LevelChunkTicks<Block>)new LevelChunkTicks(), (LevelChunkTicks<Fluid>)new LevelChunkTicks(), 0L, null, null, null);
    }

    public boolean isEmpty() {
        return false;
    }

    private boolean isTicking(BlockPos blockPos) {
        if (!this.level.getWorldBorder().isWithinBounds(blockPos)) {
            return false;
        }
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            return this.getFullStatus().isOrAfter(FullChunkStatus.BLOCK_TICKING) && serverLevel.areEntitiesLoaded(ChunkPos.pack((BlockPos)blockPos));
        }
        return true;
    }

    public Level getLevel() {
        return this.level;
    }

    public void removeBlockEntity(BlockPos blockPos) {
        BlockEntity blockEntity;
        if (this.isInLevel() && (blockEntity = (BlockEntity)this.blockEntities.remove(blockPos)) != null) {
            Level level = this.level;
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel)level;
                this.removeGameEventListener(blockEntity, serverLevel);
                serverLevel.debugSynchronizers().dropBlockEntity(blockPos);
            }
            this.handler$zim000$fabric-lifecycle-events-v1$onRemoveBlockEntity(blockPos, null, blockEntity);
            blockEntity.setRemoved();
        }
        this.removeBlockEntityTicker(blockPos);
    }

    public TickContainerAccess<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }

    public TickContainerAccess<Block> getBlockTicks() {
        return this.blockTicks;
    }

    
    private void handler$zim000$fabric-lifecycle-events-v1$onRemoveBlockEntity(BlockPos blockPos, CallbackInfo callbackInfo, BlockEntity blockEntity) {
        if (blockEntity != null) {
            if (this.getLevel() instanceof ServerLevel) {
                ((ServerBlockEntityEvents.Unload)ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.invoker()).onUnload(blockEntity, (ServerLevel)this.getLevel());
            } else if (this.getLevel() instanceof ClientLevel) {
                ((ClientBlockEntityEvents.Unload)ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.invoker()).onUnload(blockEntity, (ClientLevel)this.getLevel());
            }
        }
    }

    
    private void handler$zim000$fabric-lifecycle-events-v1$onRemoveBlockEntity(BlockEntity blockEntity, CallbackInfo callbackInfo, BlockEntity blockEntity2) {
        if (blockEntity2 != null) {
            if (this.getLevel() instanceof ServerLevel) {
                ((ServerBlockEntityEvents.Unload)ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.invoker()).onUnload(blockEntity2, (ServerLevel)this.getLevel());
            } else if (this.getLevel() instanceof ClientLevel) {
                ((ClientBlockEntityEvents.Unload)ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.invoker()).onUnload(blockEntity2, (ClientLevel)this.getLevel());
            }
        }
    }

    
    private void handler$zdc000$fabric-data-attachment-api-v1$transferProtoChunkAttachment(ServerLevel serverLevel, ProtoChunk protoChunk, PostLoadProcessor postLoadProcessor, CallbackInfo callbackInfo) {
        AttachmentTargetImpl.transfer((AttachmentTarget)protoChunk, (AttachmentTarget)this, (boolean)false);
    }

    
    private Object modifyExpressionValue$zim000$fabric-lifecycle-events-v1$onLoadBlockEntity(Object object, BlockEntity blockEntity) {
        if (blockEntity != null && blockEntity != object) {
            if (this.getLevel() instanceof ServerLevel) {
                ((ServerBlockEntityEvents.Load)ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.invoker()).onLoad(blockEntity, (ServerLevel)this.getLevel());
            } else if (this.getLevel() instanceof ClientLevel) {
                ((ClientBlockEntityEvents.Load)ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.invoker()).onLoad(blockEntity, (ClientLevel)this.getLevel());
            }
        }
        return object;
    }

    
    private Object redirect$zim000$fabric-lifecycle-events-v1$onRemoveBlockEntity(Map map, Object object) {
        Object v = map.remove(object);
        if (v != null) {
            if (this.getLevel() instanceof ServerLevel) {
                ((ServerBlockEntityEvents.Unload)ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.invoker()).onUnload((BlockEntity)v, (ServerLevel)this.getLevel());
            } else if (this.getLevel() instanceof ClientLevel) {
                ((ClientBlockEntityEvents.Unload)ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.invoker()).onUnload((BlockEntity)v, (ClientLevel)this.getLevel());
            }
        }
        return v;
    }

    private <T extends BlockEntity> TickingBlockEntity createTicker(T t, BlockEntityTicker<T> blockEntityTicker) {
        return new BoundTickingBlockEntity(this, t, blockEntityTicker);
    }

    public void registerTickContainerInLevel(ServerLevel serverLevel) {
        serverLevel.getBlockTicks().addContainer(this.chunkPos, this.blockTicks);
        serverLevel.getFluidTicks().addContainer(this.chunkPos, this.fluidTicks);
    }

    public void registerAllBlockEntitiesAfterLevelLoad() {
        this.blockEntities.values().forEach(blockEntity -> {
            Level level = this.level;
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel)level;
                this.addGameEventListener(blockEntity, serverLevel);
            }
            this.level.onBlockEntityAdded(blockEntity);
            this.updateBlockEntityTicker(blockEntity);
        });
    }

    private void removeGameEventListenerRegistry(int n) {
        this.gameEventListenerRegistrySections.remove(n);
    }

    public void fabric_computeInitialSyncChanges(ServerPlayer serverPlayer, Consumer consumer) {
        super.fabric_computeInitialSyncChanges(serverPlayer, consumer);
        for (BlockEntity blockEntity : this.getBlockEntities().values()) {
            ((AttachmentTargetImpl)blockEntity).fabric_computeInitialSyncChanges(serverPlayer, consumer);
        }
    }

    public void unpackTicks(long l) {
        this.blockTicks.unpack(l);
        this.fluidTicks.unpack(l);
    }

    public BlockState getBlockState(BlockPos blockPos) {
        int n = blockPos.getX();
        int n2 = blockPos.getY();
        int n3 = blockPos.getZ();
        if (this.level.isDebug()) {
            BlockState blockState = null;
            if (n2 == 60) {
                blockState = Blocks.BARRIER.defaultBlockState();
            }
            if (n2 == 70) {
                blockState = DebugLevelSource.getBlockStateFor((int)n, (int)n3);
            }
            return blockState == null ? Blocks.AIR.defaultBlockState() : blockState;
        }
        try {
            LevelChunkSection levelChunkSection;
            int n4 = this.getSectionIndex(n2);
            if (n4 >= 0 && n4 < this.sections.length && !(levelChunkSection = this.sections[n4]).hasOnlyAir()) {
                return levelChunkSection.getBlockState(n & 0xF, n2 & 0xF, n3 & 0xF);
            }
            return Blocks.AIR.defaultBlockState();
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"Getting block state");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block being got");
            crashReportCategory.setDetail("Location", () -> CrashReportCategory.formatLocation((LevelHeightAccessor)this, (int)n, (int)n2, (int)n3));
            throw new ReportedException(crashReport);
        }
    }

    public FluidState getFluidState(BlockPos blockPos) {
        return this.getFluidState(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    public FluidState getFluidState(int n, int n2, int n3) {
        try {
            LevelChunkSection levelChunkSection;
            int n4 = this.getSectionIndex(n2);
            if (n4 >= 0 && n4 < this.sections.length && !(levelChunkSection = this.sections[n4]).hasOnlyAir()) {
                return levelChunkSection.getFluidState(n & 0xF, n2 & 0xF, n3 & 0xF);
            }
            return Fluids.EMPTY.defaultFluidState();
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"Getting fluid state");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block being got");
            crashReportCategory.setDetail("Location", () -> CrashReportCategory.formatLocation((LevelHeightAccessor)this, (int)n, (int)n2, (int)n3));
            throw new ReportedException(crashReport);
        }
    }

    public BlockEntity getBlockEntity(BlockPos blockPos, EntityCreationType entityCreationType) {
        BlockEntity blockEntity;
        CompoundTag compoundTag;
        BlockEntity blockEntity2 = (BlockEntity)this.blockEntities.get(blockPos);
        if (blockEntity2 == null && (compoundTag = (CompoundTag)this.pendingBlockEntities.remove(blockPos)) != null && (blockEntity = this.promotePendingBlockEntity(blockPos, compoundTag)) != null) {
            return blockEntity;
        }
        if (blockEntity2 == null) {
            if (entityCreationType == EntityCreationType.IMMEDIATE && (blockEntity2 = this.createBlockEntity(blockPos)) != null) {
                this.addAndRegisterBlockEntity(blockEntity2);
            }
        } else if (blockEntity2.isRemoved()) {
            BlockPos blockPos2 = blockPos;
            Map map = this.blockEntities;
            this.redirect$zim000$fabric-lifecycle-events-v1$onRemoveBlockEntity(map, blockPos2);
            return null;
        }
        return blockEntity2;
    }

    public BlockEntity getBlockEntity(BlockPos blockPos) {
        return this.getBlockEntity(blockPos, EntityCreationType.CHECK);
    }

    public boolean fabric_shouldTryToSync() {
        return !this.level.isClientSide();
    }

    public void fabric_syncChange(AttachmentType attachmentType, AttachmentChange attachmentChange) {
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            PlayerLookup.tracking((ServerLevel)serverLevel, (ChunkPos)((ChunkAccess)this).getPos()).forEach(serverPlayer -> {
                if (((AttachmentTypeImpl)attachmentType).syncPredicate().test((Object)this, serverPlayer)) {
                    AttachmentSync.trySync((AttachmentChange)attachmentChange, (ServerPlayer)serverPlayer);
                }
            });
        }
    }

    public void registerDebugValues(ServerLevel serverLevel, DebugValueSource.Registration registration) {
        if (!this.getAllStarts().isEmpty()) {
            registration.register(DebugSubscriptions.STRUCTURES, () -> {
                ArrayList<DebugStructureInfo> arrayList = new ArrayList<DebugStructureInfo>();
                for (StructureStart structureStart : this.getAllStarts().values()) {
                    BoundingBox boundingBox = structureStart.getBoundingBox();
                    List list = structureStart.getPieces();
                    ArrayList<DebugStructureInfo.Piece> arrayList2 = new ArrayList<DebugStructureInfo.Piece>(list.size());
                    for (int i = 0; i < list.size(); ++i) {
                        boolean bl = i == 0;
                        arrayList2.add(new DebugStructureInfo.Piece(((StructurePiece)list.get(i)).getBoundingBox(), bl));
                    }
                    arrayList.add(new DebugStructureInfo(boundingBox, arrayList2));
                }
                return arrayList;
            });
        }
        registration.register(DebugSubscriptions.RAIDS, () -> serverLevel.getRaids().getRaidCentersInChunk(this.chunkPos));
    }

    public RegistryAccess fabric_getRegistryAccess() {
        return this.level.registryAccess();
    }

    public FullChunkStatus getFullStatus() {
        if (this.fullStatus == null) {
            return FullChunkStatus.FULL;
        }
        return this.fullStatus.get();
    }

    public BlockState setBlockState(BlockPos blockPos, BlockState blockState, int n) {
        Level level;
        ServerLevel serverLevel;
        boolean bl;
        int n2;
        int n3;
        b b2 = new b(false);
        Yt yt = new Yt(pi.B((BlockPos)blockPos), FJ.I((BlockState)blockState));
        yt.R();
        int n4 = blockPos.getY();
        LevelChunkSection levelChunkSection = this.getSection(this.getSectionIndex(n4));
        boolean bl2 = levelChunkSection.hasOnlyAir();
        if (bl2 && blockState.isAir()) {
            return null;
        }
        int n5 = blockPos.getX() & 0xF;
        BlockState blockState2 = levelChunkSection.setBlockState(n5, n3 = n4 & 0xF, n2 = blockPos.getZ() & 0xF, blockState);
        if (blockState2 == blockState) {
            return null;
        }
        Block block = blockState.getBlock();
        ((Heightmap)this.heightmaps.get(Heightmap.Types.MOTION_BLOCKING)).update(n5, n4, n2, blockState);
        ((Heightmap)this.heightmaps.get(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES)).update(n5, n4, n2, blockState);
        ((Heightmap)this.heightmaps.get(Heightmap.Types.OCEAN_FLOOR)).update(n5, n4, n2, blockState);
        ((Heightmap)this.heightmaps.get(Heightmap.Types.WORLD_SURFACE)).update(n5, n4, n2, blockState);
        boolean bl3 = levelChunkSection.hasOnlyAir();
        if (bl2 != bl3) {
            this.level.getChunkSource().getLightEngine().updateSectionStatus(blockPos, bl3);
            this.level.getChunkSource().onSectionEmptinessChanged(this.chunkPos.x(), SectionPos.blockToSectionCoord((int)n4), this.chunkPos.z(), bl3);
        }
        if (LightEngine.hasDifferentLightProperties((BlockState)blockState2, (BlockState)blockState)) {
            ProfilerFiller profilerFiller = Profiler.get();
            profilerFiller.push("updateSkyLightSources");
            this.skyLightSources.update((BlockGetter)((Object)this), n5, n4, n2);
            profilerFiller.popPush("queueCheckLight");
            this.level.getChunkSource().getLightEngine().checkBlock(blockPos);
            profilerFiller.pop();
        }
        boolean bl4 = !blockState2.is((Object)block);
        boolean bl5 = (n & 0x40) != 0;
        boolean bl6 = bl = (n & 0x100) == 0;
        if (bl4 && blockState2.hasBlockEntity() && !blockState.shouldChangedStateKeepBlockEntity(blockState2)) {
            if (!this.level.isClientSide() && bl && (serverLevel = this.level.getBlockEntity(blockPos)) != null) {
                serverLevel.preRemoveSideEffects(blockPos, blockState2);
            }
            this.removeBlockEntity(blockPos);
        }
        if ((bl4 || block instanceof BaseRailBlock) && (level = this.level) instanceof ServerLevel) {
            serverLevel = (ServerLevel)level;
            if ((n & 1) != 0 || bl5) {
                blockState2.affectNeighborsAfterRemoval(serverLevel, blockPos, bl5);
            }
        }
        if (!levelChunkSection.getBlockState(n5, n3, n2).is((Object)block)) {
            return null;
        }
        if (!this.level.isClientSide() && (n & 0x200) == 0) {
            blockState.onPlace(this.level, blockPos, blockState2, bl5);
        }
        if (blockState.hasBlockEntity() && levelChunkSection.getBlockState(n5, n3, n2).is((Object)block)) {
            serverLevel = this.getBlockEntity(blockPos, EntityCreationType.CHECK);
            if (serverLevel != null && !serverLevel.isValidBlockState(blockState)) {
                LOGGER.warn("Found mismatched block entity @ {}: type = {}, state = {}", new Object[]{blockPos, serverLevel.typeHolder().getRegisteredName(), blockState});
                this.removeBlockEntity(blockPos);
                serverLevel = null;
            }
            if (serverLevel == null) {
                serverLevel = ((EntityBlock)block).newBlockEntity(blockPos, blockState);
                if (serverLevel != null) {
                    this.addAndRegisterBlockEntity((BlockEntity)serverLevel);
                }
            } else {
                serverLevel.setBlockState(blockState);
                this.updateBlockEntityTicker(serverLevel);
            }
        }
        this.markUnsaved();
        return blockState2;
    }

    public void addAndRegisterBlockEntity(BlockEntity blockEntity) {
        this.setBlockEntity(blockEntity);
        if (this.isInLevel()) {
            Level level = this.level;
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel)level;
                this.addGameEventListener(blockEntity, serverLevel);
            }
            this.level.onBlockEntityAdded(blockEntity);
            this.updateBlockEntityTicker(blockEntity);
        }
    }

    public void setBlockEntity(BlockEntity blockEntity) {
        BlockPos blockPos = blockEntity.getBlockPos();
        BlockState blockState = this.getBlockState(blockPos);
        if (!blockState.hasBlockEntity()) {
            LOGGER.warn("Trying to set block entity {} at position {}, but state {} does not allow it", new Object[]{blockEntity, blockPos, blockState});
            return;
        }
        BlockState blockState2 = blockEntity.getBlockState();
        if (blockState != blockState2) {
            if (!blockEntity.getType().isValid(blockState)) {
                LOGGER.warn("Trying to set block entity {} at position {}, but state {} does not allow it", new Object[]{blockEntity, blockPos, blockState});
                return;
            }
            if (blockState.getBlock() != blockState2.getBlock()) {
                LOGGER.warn("Block state mismatch on block entity {} in position {}, {} != {}, updating", new Object[]{blockEntity, blockPos, blockState, blockState2});
            }
            blockEntity.setBlockState(blockState);
        }
        blockEntity.setLevel(this.level);
        blockEntity.clearRemoved();
        BlockEntity blockEntity2 = (BlockEntity)this.modifyExpressionValue$zim000$fabric-lifecycle-events-v1$onLoadBlockEntity(this.blockEntities.put(blockPos.immutable(), blockEntity), blockEntity);
        if (blockEntity2 != null && blockEntity2 != blockEntity) {
            blockEntity2.setRemoved();
            this.handler$zim000$fabric-lifecycle-events-v1$onRemoveBlockEntity(blockEntity, null, blockEntity2);
        }
    }

    public void markUnsaved() {
        boolean bl = this.isUnsaved();
        super.markUnsaved();
        if (!bl) {
            this.unsavedListener.setUnsaved(this.chunkPos);
        }
    }

    public void unregisterTickContainerFromLevel(ServerLevel serverLevel) {
        serverLevel.getBlockTicks().removeContainer(this.chunkPos);
        serverLevel.getFluidTicks().removeContainer(this.chunkPos);
    }

    public void clearAllBlockEntities() {
        this.blockEntities.values().forEach(BlockEntity::setRemoved);
        this.blockEntities.clear();
        this.tickersInLevel.values().forEach(rebindableTickingBlockEntityWrapper -> rebindableTickingBlockEntityWrapper.rebind(NULL_TICKER));
        this.tickersInLevel.clear();
    }

    @Deprecated
    public void addEntity(Entity entity) {
    }

    private boolean isInLevel() {
        return this.loaded || this.level.isClientSide();
    }

    public void setLoaded(boolean bl) {
        this.loaded = bl;
    }

    public Map<BlockPos, BlockEntity> getBlockEntities() {
        return this.blockEntities;
    }

    private BlockEntity createBlockEntity(BlockPos blockPos) {
        BlockState blockState = this.getBlockState(blockPos);
        if (!blockState.hasBlockEntity()) {
            return null;
        }
        return ((EntityBlock)blockState.getBlock()).newBlockEntity(blockPos, blockState);
    }

    public GameEventListenerRegistry getListenerRegistry(int n) {
        Level level = this.level;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            return (GameEventListenerRegistry)this.gameEventListenerRegistrySections.computeIfAbsent(n, n2 -> new EuclideanGameEventListenerRegistry(serverLevel, n, this::removeGameEventListenerRegistry));
        }
        return super.getListenerRegistry(n);
    }

    private <T extends BlockEntity> void removeGameEventListener(T t, ServerLevel serverLevel) {
        EntityBlock entityBlock;
        GameEventListener gameEventListener;
        Block block = t.getBlockState().getBlock();
        if (block instanceof EntityBlock && (gameEventListener = (entityBlock = (EntityBlock)block).getListener(serverLevel, t)) != null) {
            int n = SectionPos.blockToSectionCoord((int)t.getBlockPos().getY());
            GameEventListenerRegistry gameEventListenerRegistry = this.getListenerRegistry(n);
            gameEventListenerRegistry.unregister(gameEventListener);
        }
    }

    public void runPostLoad() {
        if (this.postLoad != null) {
            this.postLoad.run(this);
            this.postLoad = null;
        }
    }

    public ChunkStatus getPersistedStatus() {
        return ChunkStatus.FULL;
    }

    public void setFullStatus(Supplier<FullChunkStatus> supplier) {
        this.fullStatus = supplier;
    }

    public void setUnsavedListener(UnsavedListener unsavedListener) {
        this.unsavedListener = unsavedListener;
        if (this.isUnsaved()) {
            unsavedListener.setUnsaved(this.chunkPos);
        }
    }

    private void removeBlockEntityTicker(BlockPos blockPos) {
        RebindableTickingBlockEntityWrapper rebindableTickingBlockEntityWrapper = this.tickersInLevel.remove(blockPos);
        if (rebindableTickingBlockEntityWrapper != null) {
            rebindableTickingBlockEntityWrapper.rebind(NULL_TICKER);
        }
    }

    public ChunkAccess.PackedTicks getTicksForSerialization(long l) {
        return new ChunkAccess.PackedTicks(this.blockTicks.pack(l), this.fluidTicks.pack(l));
    }

    public void replaceBiomes(FriendlyByteBuf friendlyByteBuf) {
        for (LevelChunkSection levelChunkSection : this.sections) {
            levelChunkSection.readBiomes(friendlyByteBuf);
        }
    }

    public CompoundTag getBlockEntityNbtForSaving(BlockPos blockPos, HolderLookup.Provider provider) {
        BlockEntity blockEntity = this.getBlockEntity(blockPos);
        if (blockEntity != null && !blockEntity.isRemoved()) {
            CompoundTag compoundTag = blockEntity.saveWithFullMetadata((HolderLookup.Provider)this.level.registryAccess());
            compoundTag.putBoolean("keepPacked", false);
            return compoundTag;
        }
        CompoundTag compoundTag = (CompoundTag)this.pendingBlockEntities.get(blockPos);
        if (compoundTag != null) {
            compoundTag = compoundTag.copy();
            compoundTag.putBoolean("keepPacked", true);
        }
        return compoundTag;
    }

    public void postProcessGeneration(ServerLevel serverLevel) {
        ChunkPos chunkPos = this.getPos();
        for (int i = 0; i < this.postProcessing.length; ++i) {
            ShortList shortList = this.postProcessing[i];
            if (shortList == null) continue;
            for (Short s : shortList) {
                BlockPos blockPos = ProtoChunk.unpackOffsetCoordinates((short)s, (int)this.getSectionYFromSectionIndex(i), (ChunkPos)chunkPos);
                BlockState blockState = this.getBlockState(blockPos);
                FluidState fluidState = blockState.getFluidState();
                if (!fluidState.isEmpty()) {
                    fluidState.tick(serverLevel, blockPos, blockState);
                }
                if (blockState.getBlock() instanceof LiquidBlock) {
                    blockState.tick(serverLevel, blockPos, serverLevel.getRandom());
                    continue;
                }
                BlockState blockState2 = Block.updateFromNeighbourShapes(blockState, (LevelAccessor)serverLevel, blockPos);
                if (blockState2 == blockState) continue;
                serverLevel.setBlock(blockPos, blockState2, 276);
            }
            shortList.clear();
        }
        for (ShortList shortList : ImmutableList.copyOf(this.pendingBlockEntities.keySet())) {
            this.getBlockEntity((BlockPos)shortList);
        }
        this.pendingBlockEntities.clear();
        this.upgradeData.upgrade(this);
    }

    private BlockEntity promotePendingBlockEntity(BlockPos blockPos, CompoundTag compoundTag) {
        BlockEntity blockEntity;
        BlockState blockState = this.getBlockState(blockPos);
        if ("DUMMY".equals(compoundTag.getStringOr("id", ""))) {
            if (blockState.hasBlockEntity()) {
                blockEntity = ((EntityBlock)blockState.getBlock()).newBlockEntity(blockPos, blockState);
            } else {
                blockEntity = null;
                LOGGER.warn("Tried to load a DUMMY block entity @ {} but found not block entity block {} at location", (Object)blockPos, (Object)blockState);
            }
        } else {
            blockEntity = BlockEntity.loadStatic((BlockPos)blockPos, (BlockState)blockState, (CompoundTag)compoundTag, (HolderLookup.Provider)this.level.registryAccess());
        }
        if (blockEntity != null) {
            blockEntity.setLevel(this.level);
            this.addAndRegisterBlockEntity(blockEntity);
        } else {
            LOGGER.warn("Tried to load a block entity for block {} but failed at location {}", (Object)blockState, (Object)blockPos);
        }
        return blockEntity;
    }

    private <T extends BlockEntity> void addGameEventListener(T t, ServerLevel serverLevel) {
        EntityBlock entityBlock;
        GameEventListener gameEventListener;
        Block block = t.getBlockState().getBlock();
        if (block instanceof EntityBlock && (gameEventListener = (entityBlock = (EntityBlock)block).getListener(serverLevel, t)) != null) {
            this.getListenerRegistry(SectionPos.blockToSectionCoord((int)t.getBlockPos().getY())).register(gameEventListener);
        }
    }

    public void replaceWithPacketData(FriendlyByteBuf friendlyByteBuf, Map<Heightmap.Types, long[]> map, Consumer<ClientboundLevelChunkPacketData.BlockEntityTagOutput> consumer) {
        this.clearAllBlockEntities();
        for (LevelChunkSection levelChunkSection : this.sections) {
            levelChunkSection.read(friendlyByteBuf);
        }
        map.forEach((arg_0, arg_1) -> ((LevelChunk)this).setHeightmap(arg_0, arg_1));
        this.initializeLightSources();
        try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this.problemPath(), LOGGER);){
            consumer.accept((blockPos, blockEntityType, compoundTag) -> {
                BlockEntity blockEntity = this.getBlockEntity(blockPos, EntityCreationType.IMMEDIATE);
                if (blockEntity != null && compoundTag != null && blockEntity.getType() == blockEntityType) {
                    blockEntity.loadWithComponents(TagValueInput.create((ProblemReporter)scopedCollector.forChild(blockEntity.problemPath()), (HolderLookup.Provider)this.level.registryAccess(), (CompoundTag)compoundTag));
                }
            });
        }
    }

    private <T extends BlockEntity> void updateBlockEntityTicker(T t) {
        BlockState blockState = t.getBlockState();
        BlockEntityTicker blockEntityTicker = blockState.getTicker(this.level, t.getType());
        if (blockEntityTicker == null) {
            this.removeBlockEntityTicker(t.getBlockPos());
        } else {
            this.tickersInLevel.compute(t.getBlockPos(), (blockPos, rebindableTickingBlockEntityWrapper) -> {
                TickingBlockEntity tickingBlockEntity = this.createTicker(t, blockEntityTicker);
                if (rebindableTickingBlockEntityWrapper != null) {
                    rebindableTickingBlockEntityWrapper.rebind(tickingBlockEntity);
                    return rebindableTickingBlockEntityWrapper;
                }
                if (this.isInLevel()) {
                    RebindableTickingBlockEntityWrapper rebindableTickingBlockEntityWrapper2 = new RebindableTickingBlockEntityWrapper(tickingBlockEntity);
                    this.level.addBlockEntityTicker((TickingBlockEntity)rebindableTickingBlockEntityWrapper2);
                    return rebindableTickingBlockEntityWrapper2;
                }
                return null;
            });
        }
    }
}
