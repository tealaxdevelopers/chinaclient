 

















package grim.mixins;

import a.FJ;
import a.Yt;
import a.pi;
import grim.mixin.Mixin;
import java.util.Collections;
import java.util.Map;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.impl.attachment.AttachmentTargetImpl;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.ticks.LevelChunkTicks;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(target = "net.minecraft.world.level.chunk.LevelChunk")
public abstract class LevelChunkMixin {
    
    
    
    private void onRemoveBlockEntity2(BlockPos blockPos, CallbackInfo callbackInfo, BlockEntity blockEntity) {
        if (blockEntity != null) {
            if (this.getLevel() instanceof ServerLevel) {
                ((ServerBlockEntityEvents.Unload)ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.invoker()).onUnload(blockEntity, (ServerLevel)this.getLevel());
            } else if (this.getLevel() instanceof ClientLevel) {
                ((ClientBlockEntityEvents.Unload)ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.invoker()).onUnload(blockEntity, (ClientLevel)this.getLevel());
            }
        }
    }

    
    
    private void onRemoveBlockEntity2(BlockEntity blockEntity, CallbackInfo callbackInfo, BlockEntity blockEntity2) {
        if (blockEntity2 != null) {
            if (this.getLevel() instanceof ServerLevel) {
                ((ServerBlockEntityEvents.Unload)ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.invoker()).onUnload(blockEntity2, (ServerLevel)this.getLevel());
            } else if (this.getLevel() instanceof ClientLevel) {
                ((ClientBlockEntityEvents.Unload)ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.invoker()).onUnload(blockEntity2, (ClientLevel)this.getLevel());
            }
        }
    }

    
    
    private void onTransferProtoChunkAttachment(ServerLevel serverLevel, ProtoChunk protoChunk, PostLoadProcessor postLoadProcessor, CallbackInfo callbackInfo) {
        AttachmentTargetImpl.transfer((AttachmentTarget)protoChunk, (AttachmentTarget)this, (boolean)false);
    }

    
    
    private Object modifyOnLoadBlockEntity(Object object, BlockEntity blockEntity) {
        if (blockEntity != null && blockEntity != object) {
            if (this.getLevel() instanceof ServerLevel) {
                ((ServerBlockEntityEvents.Load)ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.invoker()).onLoad(blockEntity, (ServerLevel)this.getLevel());
            } else if (this.getLevel() instanceof ClientLevel) {
                ((ClientBlockEntityEvents.Load)ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.invoker()).onLoad(blockEntity, (ClientLevel)this.getLevel());
            }
        }
        return object;
    }

    
    
    private Object redirectOnRemoveBlockEntity(Map map, Object object) {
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

    
    
    private void recovered$init(ServerLevel serverLevel, ProtoChunk protoChunk, PostLoadProcessor postLoadProcessor) {
        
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
        this.onTransferProtoChunkAttachment(serverLevel, protoChunk, postLoadProcessor, null);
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
            this.onRemoveBlockEntity2(blockPos, null, blockEntity);
            blockEntity.setRemoved();
        }
        this.removeBlockEntityTicker(blockPos);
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
            this.redirectOnRemoveBlockEntity(map, blockPos2);
            return null;
        }
        return blockEntity2;
    }

    
    public BlockState setBlockState(BlockPos blockPos, BlockState blockState, int n) {
        Level level;
        ServerLevel serverLevel;
        boolean bl;
        int n2;
        int n3;
        CancellableEvent event = new CancellableEvent(false);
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
        BlockEntity blockEntity2 = (BlockEntity)this.modifyOnLoadBlockEntity(this.blockEntities.put(blockPos.immutable(), blockEntity), blockEntity);
        if (blockEntity2 != null && blockEntity2 != blockEntity) {
            blockEntity2.setRemoved();
            this.onRemoveBlockEntity2(blockEntity, null, blockEntity2);
        }
    }

}
