package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.utils.combat.PendingPlacement;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
import dev.tealaxdev.china.client.utils.world.BlockStateSnapshot;
import dev.tealaxdev.china.client.utils.world.WorldUtils;

import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.BlockCollisionShapeEvent;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.events.BlockUpdateAppliedEvent;
import dev.tealaxdev.china.client.events.ClientChunkCacheReplaceWithPacketDataEvent;
//#endif
import dev.tealaxdev.china.client.events.SelectedSlotChangeEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.modules.combat.AutoCrystalModule;
import dev.tealaxdev.china.client.modules.exploit.GhostBlockModule;
//#endif
import dev.tealaxdev.china.client.settings.options.DimensionType;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.utils.entity.SwingAction;
import dev.tealaxdev.china.client.utils.network.InteractPacketUtils;
import dev.tealaxdev.china.client.utils.network.PacketSender;
//#endif
import dev.tealaxdev.china.mixin.BlockBehaviourAccessor;
import dev.tealaxdev.china.mixin.ClientLevelAccessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
//#if MC_1_21_11
import java.util.Iterator;
//#else
//#endif
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
//#if MC_1_21_11
//#else
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
//#endif
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheRadiusPacket;
//#if MC_1_21_11
//#else
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
//#endif
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
//#if MC_1_21_11
//#else
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
//#endif
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
//#if MC_1_21_11
//#else
import net.minecraft.world.entity.player.Player;
//#endif
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
//#if MC_1_21_11
//#else
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
//#endif
import net.minecraft.world.level.block.Block;
//#if MC_1_21_11
//#else
import net.minecraft.world.level.block.Blocks;
//#endif
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
//#if MC_1_21_11
//#else
import net.minecraft.world.level.chunk.LevelChunk;
//#endif
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
//#if MC_1_21_11
//#else
import net.minecraft.world.phys.Vec3;
//#endif
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class WorldStateManager implements ClientAccess {
   private static final AntiCheatModule antiCheatModule;

   private final List<BlockEntity> blockEntities = Collections.synchronizedList(new ArrayList<>());

   private final Map<BlockPos, PendingPlacement> pendingPlacements = Collections.synchronizedMap(new HashMap<>());

//#if MC_1_21_11
//#else
   private final Map<BlockPos, Long> serverAirPositions = Collections.synchronizedMap(new HashMap<>());

   private final Map<BlockPos, BlockState> ghostBlocks = Collections.synchronizedMap(new HashMap<>());

   private final Map<BlockPos, GhostPlacement> pendingGhostPlacements = Collections.synchronizedMap(new HashMap<>());

//#endif
   private final Set<BlockPos> confirmedPlacements = Collections.synchronizedSet(new HashSet<>());

   private final Set<BlockPos> currentTickPlacements = Collections.synchronizedSet(new HashSet<>());

   private final Map<BlockPos, BlockStateSnapshot> rollbackBlocks = Collections.synchronizedMap(new HashMap<>());

   private final Map<BlockPos, GlassUpdateWindow> glassUpdateWindows = new ConcurrentHashMap<>();
   @Deprecated

   private BlockPos unconfirmedBreak = null;

   private final ElapsedTimer unconfirmedBreakTimer = new ElapsedTimer();

   private BlockPos extraBreak;

   private final ElapsedTimer extraBreakTimer = new ElapsedTimer();

   private DimensionType dimension = DimensionType.OVERWORLD;

   private ItemStack mainHandSnapshot;

   private ItemStack offHandSnapshot;

   private int chunkRadius;

   public DimensionType getDimension() {
      return this.dimension;
   }

   public int nextPredictionSequence() {
//#if MC_1_21_11
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return 0;
      }
      BlockStatePredictionHandler handler = ((ClientLevelAccessor)level).getPendingUpdateManager();
      if (handler == null) {
         return 0;
      }
//#else
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return 0;
      }
      BlockStatePredictionHandler handler = ((ClientLevelAccessor)level).getPendingUpdateManager();
      if (handler == null) {
         return 0;
      }
//#endif
      BlockStatePredictionHandler prediction = handler.startPredicting();
      prediction.close();
      return prediction.currentSequence();
   }

   public int getChunkRadius() {
      return this.chunkRadius;
   }

   public List<BlockEntity> getBlockEntities() {
      return this.blockEntities;
   }

   public Map<BlockPos, PendingPlacement> getPendingPlacements() {
      return this.pendingPlacements;
   }

   public BlockPos getUnconfirmedBreak() {
      return this.unconfirmedBreak;
   }

   public BlockPos getExtraBreak() {
      return this.extraBreak;
   }

   private void refreshHandSnapshots() {
//#if MC_1_21_11
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return;
      }
      this.mainHandSnapshot = player.getMainHandItem().copy();
      this.offHandSnapshot = player.getOffhandItem().copy();
//#else
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return;
      }
      this.mainHandSnapshot = player.getMainHandItem().copy();
      this.offHandSnapshot = player.getOffhandItem().copy();
//#endif
   }

   public boolean hasActiveGlassUpdate(BlockPos position) {
      GlassUpdateWindow window = this.glassUpdateWindows.get(position);
      return window != null && window.isActive();
   }

   public boolean hasPendingPlacement(BlockPos position) {
      return this.pendingPlacements.containsKey(position);
   }

   public WorldStateManager() {
      ClientAccess.eventBus.subscribe(this);
   }

   static {
      antiCheatModule = ClientContext.getModule(AntiCheatModule.class);
      if (antiCheatModule == null) {
         ClientAccess.logger.warn("AntiCheatModule not found during WorldStateManager initialization");
      }
   }

//#if MC_1_21_11
//#else
   /**
    * Returns whether the server should currently see this position as air.
    * Pending placements and breaks are compared by their timestamps so a
    * break after a placement (and vice versa) resolves to the newest action.
    */
   public boolean isServerAir(BlockPos position) {
      BlockPos key = position.immutable();
      if (this.ghostBlocks.containsKey(key)) {
         return false;
      }
      ClientLevel level = ClientAccess.mc().level;
      if (level != null) {
         BlockState clientState = level.getBlockState(key);
         if (clientState.is(Blocks.BEDROCK)) {
            return false;
         }
      }
      PendingPlacement placement = this.pendingPlacements.get(key);
      long placementTime = placement != null ? placement.createdAtMillis() : Long.MIN_VALUE;
      Long breakTimestamp = this.serverAirPositions.get(key);
      long breakTime = breakTimestamp != null ? breakTimestamp : Long.MIN_VALUE;
      if (placementTime > breakTime) {
         Block block = placement.block();
         return block != null && block.defaultBlockState().isAir();
      }
      if (breakTime != Long.MIN_VALUE) {
         if (level != null && level.getBlockState(key).is(Blocks.OBSIDIAN)) {
            return false;
         }
         return true;
      }
      return level != null && level.getBlockState(key).isAir();
   }

   /**
    * Server-side variant of {@link WorldUtils#isBedrockOrObsidian(BlockPos)}
    * that also understands blocks this client placed but has not seen yet.
    */
   public boolean isServerBedrockOrObsidian(BlockPos position) {
      BlockPos key = position.immutable();
      BlockState ghostState = this.ghostBlocks.get(key);
      if (ghostState != null) {
         Block block = ghostState.getBlock();
         return block == Blocks.OBSIDIAN || block == Blocks.BEDROCK;
      }
      PendingPlacement placement = this.pendingPlacements.get(key);
      long placementTime = placement != null ? placement.createdAtMillis() : Long.MIN_VALUE;
      Long breakTimestamp = this.serverAirPositions.get(key);
      long breakTime = breakTimestamp != null ? breakTimestamp : Long.MIN_VALUE;
      if (placementTime > breakTime) {
         Block block = placement.block();
         return block == Blocks.OBSIDIAN || block == Blocks.BEDROCK;
      }
      if (breakTime != Long.MIN_VALUE) {
         return false;
      }
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return false;
      }
      Block block = level.getBlockState(key).getBlock();
      return block == Blocks.OBSIDIAN || block == Blocks.BEDROCK;
   }

   /**
    * Server-side view of a position. Ghost blocks keep the state the server
    * still has, pending placements expose the block that was just placed and a
    * confirmed break exposes air until the server update arrives.
    */
   public BlockState getServerBlockState(BlockPos position) {
      BlockPos key = position.immutable();
      BlockState ghostState = this.ghostBlocks.get(key);
      if (ghostState != null) {
         return ghostState;
      }
      PendingPlacement placement = this.pendingPlacements.get(key);
      long placementTime = placement != null ? placement.createdAtMillis() : Long.MIN_VALUE;
      Long breakTimestamp = this.serverAirPositions.get(key);
      long breakTime = breakTimestamp != null ? breakTimestamp : Long.MIN_VALUE;
      if (placementTime > breakTime) {
         Block block = placement.block();
         return block != null ? block.defaultBlockState() : Blocks.AIR.defaultBlockState();
      }
      if (breakTime != Long.MIN_VALUE) {
         return Blocks.AIR.defaultBlockState();
      }
      ClientLevel level = ClientAccess.mc().level;
      return level != null ? level.getBlockState(key) : Blocks.AIR.defaultBlockState();
   }

   public void addGhostBlock(BlockPos position, BlockState state) {
      this.ghostBlocks.put(position.immutable(), state);
   }

   public void removeGhostBlock(BlockPos position) {
      this.ghostBlocks.remove(position.immutable());
   }

   public BlockState getGhostBlockState(BlockPos position) {
      return this.ghostBlocks.get(position.immutable());
   }

   public boolean isGhostBlock(BlockPos position) {
      return this.ghostBlocks.containsKey(position.immutable());
   }

   public void markGhostPlacement(BlockPos position, Block block) {
      this.pendingGhostPlacements.put(
         position.immutable(), new GhostPlacement(System.currentTimeMillis(), block)
      );
   }

   public void cancelGhostPlacement(BlockPos position) {
      this.pendingGhostPlacements.remove(position.immutable());
   }

//#endif
   public boolean isPlacementOccupied(BlockPos position) {
      if (this.hasActiveGlassUpdate(position) && RotationManager.isMovementSyncEnabled()) {
         return false;
      }
      if (antiCheatModule != null
         && antiCheatModule.assumeBlockBreakingSetting.getValue()
         && this.rollbackBlocks.containsKey(position)) {
         return false;
      }
      ClientLevel level = ClientAccess.mc().level;
//#if MC_1_21_11
      if (level == null) {
         return false;
      }
//#else
      if (level == null) {
         return false;
      }
//#endif
      BlockState state = level.getBlockState(position);
      return !state.canBeReplaced()
         || this.currentTickPlacements.contains(position);
   }

   public void destroyBlockPredicted(BlockPos position) {
      this.saveBlockForRollback(position);
      MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
      if (gameMode == null) {
         return;
      }
      gameMode.destroyBlock(position);
   }

   public void markUnconfirmedBreak(BlockPos position) {
      this.unconfirmedBreak = position;
      this.unconfirmedBreakTimer.reset();
   }

   public void markExtraBreak(BlockPos position) {
      this.extraBreak = position;
      this.extraBreakTimer.reset();
   }

   @EventHandler(priority = -200)
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      this.currentTickPlacements.clear();
//#if MC_1_21_11
//#else
      this.enforceGhostBlocks();
//#endif
      if (this.unconfirmedBreakTimer.hasElapsed(150L)) {
         this.unconfirmedBreak = null;
      }
      if (this.extraBreakTimer.hasElapsed(150L)) {
         this.extraBreak = null;
      }
      // sync: the packet handler adds to this set on the Netty thread while this
      // iterating removeIf runs on the client thread (synchronizedSet does not
      // make the default removeIf atomic).
      synchronized (this.confirmedPlacements) {
         this.confirmedPlacements.removeIf(position -> {
            LocalPlayer player = ClientAccess.mc().player;
//#if MC_1_21_11
            if (player == null) {
               return false;
            }
            BlockPos playerPosition = player.blockPosition();
            return !position.closerThan(playerPosition, 128.0D);
//#else
            return player == null || !position.closerThan(player.blockPosition(), 128.0D);
//#endif
         });
      }
//#if MC_1_21_11
//#else
      int latencyMillis = ClientContext.serverStateManager != null
         ? ClientContext.serverStateManager.getLatencyMillis()
         : 0;
      long placementLifetimeMillis = Math.min(2000L, Math.max(300L, latencyMillis + 150L));
//#endif
      synchronized (this.pendingPlacements) {
//#if MC_1_21_11
         List<BlockPos> expiredPlacements = new ArrayList<>();
         Iterator<Entry<BlockPos, PendingPlacement>> placementsIterator = this.pendingPlacements.entrySet().iterator();
         while (placementsIterator.hasNext()) {
            Entry<BlockPos, PendingPlacement> placementEntry = placementsIterator.next();
            long now = System.currentTimeMillis();
            long createdAtMillis = placementEntry.getValue().createdAtMillis();
            if (now > createdAtMillis + 250L) {
               expiredPlacements.add(placementEntry.getKey());
            }
         }
         for (BlockPos expiredPosition : expiredPlacements) {
            this.pendingPlacements.remove(expiredPosition);
         }
//#else
         long now = System.currentTimeMillis();
         this.pendingPlacements.entrySet().removeIf(
            entry -> now > entry.getValue().createdAtMillis() + placementLifetimeMillis
         );
      }
      synchronized (this.serverAirPositions) {
         long now = System.currentTimeMillis();
         this.serverAirPositions.entrySet().removeIf(entry -> now - entry.getValue() > 1000L);
      }
      synchronized (this.pendingGhostPlacements) {
         long now = System.currentTimeMillis();
         this.pendingGhostPlacements.entrySet().removeIf(
            entry -> now - entry.getValue().createdAtMillis() > 5000L
         );
//#endif
      }
      synchronized (this.getBlockEntities()) {
         this.blockEntities.clear();
         this.blockEntities.addAll(WorldUtils.getLoadedBlockEntities());
         this.blockEntities.removeIf(Objects::isNull);
      }
      synchronized (this.rollbackBlocks) {
         this.rollbackBlocks.forEach((position, snapshot) -> {
            if (snapshot.hasExpired()) {
               ClientLevel level = ClientAccess.mc().level;
               // The level can be gone while an extra tick is still draining
               // after a disconnect or dimension change; skip the restore then.
               if (level != null) {
                  BlockPos savedPosition = snapshot.position();
                  BlockState savedState = snapshot.state();
                  level.setBlockAndUpdate(savedPosition, savedState);
               }
            }
         });
         this.rollbackBlocks.entrySet().removeIf(entry -> {
            BlockStateSnapshot snapshot = entry.getValue();
            return snapshot.hasExpired();
         });
      }
      this.glassUpdateWindows.values().removeIf(GlassUpdateWindow::hasExpired);
   }

//#if MC_1_21_11
//#else
   /**
    * Vanilla applies block updates at the tail of handleBlockUpdate and
    * handleChunkBlocksUpdate, so re-hiding here removes the one-tick flicker
    * that a section update would otherwise cause.
    */
//#endif
   @EventHandler
//#if MC_1_21_11
//#else
   private void onBlockUpdateApplied(BlockUpdateAppliedEvent event) {
      this.enforceGhostBlocks();
   }

   /**
    * A chunk reload carries the real server states. Drop ghost entries whose
    * server block changed while the chunk was unloaded; the remaining ones stay
    * hidden and are re-applied once the chunk is in the level again.
    */
   @EventHandler
   private void onChunkDataReplaced(ClientChunkCacheReplaceWithPacketDataEvent event) {
      if (this.ghostBlocks.isEmpty()) {
         return;
      }
      LevelChunk chunk = event.getChunk();
      ChunkPos chunkPos = chunk.getPos();
      List<BlockPos> invalid = new ArrayList<>();
      synchronized (this.ghostBlocks) {
         for (Entry<BlockPos, BlockState> entry : this.ghostBlocks.entrySet()) {
            BlockPos position = entry.getKey();
            if ((position.getX() >> 4) != chunkPos.x()
               || (position.getZ() >> 4) != chunkPos.z()) {
               continue;
            }
            BlockState loadedState = chunk.getBlockState(position);
            if (!loadedState.equals(entry.getValue())) {
               invalid.add(position);
            }
         }
         for (BlockPos position : invalid) {
            this.ghostBlocks.remove(position);
         }
      }
   }

   @EventHandler
//#endif
   private void onConnectionSendPacketEvent(
      PacketEvent.Send event
   ) {
//#if MC_1_21_11
//#else
      if (event.getPacket() instanceof ServerboundPlayerActionPacket actionPacket) {
         // A STOP means the client finished breaking the block. The server will
         // remove it before it sends the block update back, so keep the position
         // as server-side air until the confirmation arrives.
         if (actionPacket.getAction() == Action.STOP_DESTROY_BLOCK) {
            BlockPos pos = actionPacket.getPos().immutable();
            ClientLevel level = ClientAccess.mc().level;
            if (level != null) {
               BlockState state = level.getBlockState(pos);
               if (state.is(Blocks.OBSIDIAN) || state.is(Blocks.BEDROCK)) {
                  return;
               }
            }
            this.serverAirPositions.put(pos, System.currentTimeMillis());
         }
         return;
      }
      if (event.getPacket() instanceof ServerboundInteractPacket interactPacket
         && this.retargetCrystalInteraction(event, interactPacket)) {
         return;
      }
      if (event.getPacket() instanceof ServerboundUseItemOnPacket crystalPacket
         && this.retargetCrystalPlacement(event, crystalPacket)) {
         return;
      }
      if (event.getPacket() instanceof ServerboundUseItemPacket useItemPacket
         && this.retargetGhostCrystalUse(event, useItemPacket)) {
         return;
      }
//#endif
      if (!(event.getPacket() instanceof ServerboundUseItemOnPacket packet)) {
         return;
      }
      RotationManager rotationManager = ClientContext.rotationManager;
      if (rotationManager.isExecutingAction()) {
         return;
      }
      InteractionHand hand = packet.getHand();
      ItemStack stack = this.resolveHandStack(hand);
      if (!(stack.getItem() instanceof BlockItem item)) {
         return;
      }
      BlockHitResult hit = packet.getHitResult();
      BlockPos placementPosition = hit.getBlockPos();
      Direction face = hit.getDirection();
      BlockPos adjacentPosition = placementPosition.relative(face);
      Block block = item.getBlock();
      boolean replacesClickedBlock = true;
      if (!WorldUtils.isReplaceable(placementPosition)) {
         placementPosition = adjacentPosition;
         replacesClickedBlock = false;
      }
      if (!WorldUtils.isReplaceable(placementPosition)) {
         if (replacesClickedBlock) {
            return;
         }
         if (block != WorldUtils.getBlock(placementPosition)) {
            return;
         }
      }
//#if MC_1_21_11
//#else
      this.serverAirPositions.remove(placementPosition);
//#endif
      this.pendingPlacements.put(placementPosition, new PendingPlacement(System.currentTimeMillis(), block));
      if (!replacesClickedBlock) {
         this.currentTickPlacements.add(placementPosition);
      }
   }

//#if MC_1_21_11
//#else
   /**
    * When a manual crystal click lands on a block that only exists on the
    * client (it was just broken), the server sees air there and rejects the
    * interaction. Re-target the packet to the support block below so the
    * crystal spawns in the freed space. The hit location stays inside the
    * clicked block, which is what the server validates.
    */
   private boolean retargetCrystalPlacement(
      PacketEvent.Send event,
      ServerboundUseItemOnPacket packet
   ) {
      AutoCrystalModule autoCrystal = ClientContext.getModule(AutoCrystalModule.class);
      if (autoCrystal == null || !autoCrystal.isToggled() || !autoCrystal.serverBlockPosSetting.getValue()) {
         return false;
      }
      LocalPlayer player = ClientAccess.mc().player;
      ClientLevel level = ClientAccess.mc().level;
      if (player == null || level == null) {
         return false;
      }
      InteractionHand hand = packet.getHand();
      ItemStack heldStack = hand == InteractionHand.MAIN_HAND ? player.getMainHandItem() : player.getOffhandItem();
      if (!heldStack.is(Items.END_CRYSTAL)) {
         return false;
      }
      BlockPos clicked = packet.getHitResult().getBlockPos();
      if (!level.isLoaded(clicked) || !level.isLoaded(clicked.below())) {
         return false;
      }
      // Never retarget if the clicked block itself is already solid obsidian or bedrock!
      // Clicking obsidian places the crystal ON TOP of it; retargeting to below() puts it INSIDE.
      BlockState clickedState = level.getBlockState(clicked);
      if (clickedState.is(Blocks.OBSIDIAN) || clickedState.is(Blocks.BEDROCK)) {
         return false;
      }
      if (!this.isServerAir(clicked) || !this.isServerBedrockOrObsidian(clicked.below())) {
         return false;
      }
      BlockPos base = clicked.below();
      double range = player.blockInteractionRange() + 1.0D;
      if (new AABB(base).distanceToSqr(player.getEyePosition()) >= range * range) {
         return false;
      }
      Vec3 hitLocation = Vec3.atBottomCenterOf(clicked);
      BlockHitResult retargetedHit = new BlockHitResult(hitLocation, Direction.UP, base, false);
      event.cancel();
      PacketSender.send(new ServerboundUseItemOnPacket(hand, retargetedHit, packet.getSequence()));
      return true;
   }

   /**
    * Manual right-click on a player with an end crystal: send a block
    * interaction at the block under the target instead of the entity
    * interaction. The server does not check entity collisions when spawning
    * the crystal, so it appears inside the target's hole.
    */
   private boolean retargetCrystalInteraction(
      PacketEvent.Send event,
      ServerboundInteractPacket packet
   ) {
      AutoCrystalModule autoCrystal = ClientContext.getModule(AutoCrystalModule.class);
      if (autoCrystal == null || !autoCrystal.isToggled() || !autoCrystal.serverBlockPosSetting.getValue()) {
         return false;
      }
      InteractionHand hand = packet.hand();
      if (hand == null || InteractPacketUtils.getAction(packet) == InteractPacketUtils.Action.ATTACK) {
         return false;
      }
      LocalPlayer player = ClientAccess.mc().player;
      ClientLevel level = ClientAccess.mc().level;
      if (player == null || level == null || !player.getItemInHand(hand).is(Items.END_CRYSTAL)) {
         return false;
      }
      Entity entity = InteractPacketUtils.getEntity(packet);
      if (!(entity instanceof Player target) || target == player || !target.isAlive() || target.isRemoved()) {
         return false;
      }
      if (ClientContext.socialRegistry.isFriendPlayer(target)) {
         return false;
      }
      BlockPos base = this.findEntityCrystalBase(target);
      if (base == null) {
         return false;
      }
      BlockPos space = base.above();
      Vec3 hitLocation = Vec3.atBottomCenterOf(space);
      BlockHitResult hit = new BlockHitResult(hitLocation, Direction.UP, base, false);
      event.cancel();
      PacketSender.sendUseItemOn(hand, hit);
      ClientContext.swingManager.swing(hand, SwingAction.INTERACT);
      return true;
   }

   private BlockPos findEntityCrystalBase(Player target) {
      ClientLevel level = ClientAccess.mc().level;
      LocalPlayer player = ClientAccess.mc().player;
      if (level == null || player == null) {
         return null;
      }
      BlockPos feet = target.blockPosition();
      BlockPos floorBase = feet.below();
      if (this.isUsableEntityCrystalBase(floorBase, level, player)) {
         return floorBase;
      }
      for (Direction direction : Direction.Plane.HORIZONTAL) {
         BlockPos headBase = feet.above().relative(direction);
         if (this.isUsableEntityCrystalBase(headBase, level, player)) {
            return headBase;
         }
      }
      return null;
   }

   private boolean isUsableEntityCrystalBase(
      BlockPos base, ClientLevel level, LocalPlayer player
   ) {
      BlockPos space = base.above();
      if (!level.isLoaded(base) || !level.isLoaded(space)) {
         return false;
      }
      // Deliberately do not test the target's hitbox here: the whole point of
      // ServerBlockPos is to spawn the crystal inside a player standing in the
      // hole. The server does not run that entity collision check.
      if (!this.isServerBedrockOrObsidian(base) || !this.isServerAir(space)) {
         return false;
      }
      double range = player.blockInteractionRange() + 1.0D;
      return new AABB(base).distanceToSqr(player.getEyePosition()) < range * range;
   }

   /**
    * Right-clicking air with an end crystal normally sends a use-item packet.
    * If the look ray passes through a ghost block that is a server-side
    * obsidian/bedrock base, send a block interaction at that base instead.
    */
   private boolean retargetGhostCrystalUse(
      PacketEvent.Send event,
      ServerboundUseItemPacket packet
   ) {
      AutoCrystalModule autoCrystal = ClientContext.getModule(AutoCrystalModule.class);
      boolean crystalActive = autoCrystal != null && autoCrystal.isToggled() && autoCrystal.serverBlockPosSetting.getValue();
      GhostBlockModule ghostBlock = ClientContext.getModule(GhostBlockModule.class);
      boolean ghostActive = ghostBlock != null && ghostBlock.isToggled();
      if (!crystalActive && !ghostActive) {
         return false;
      }
      LocalPlayer player = ClientAccess.mc().player;
      ClientLevel level = ClientAccess.mc().level;
      if (player == null || level == null) {
         return false;
      }
      InteractionHand hand = packet.getHand();
      if (!player.getItemInHand(hand).is(Items.END_CRYSTAL)) {
         return false;
      }
      Vec3 eye = player.getEyePosition();
      Vec3 look = player.getViewVector(1.0F).normalize();
      double reach = player.blockInteractionRange() + 1.0D;
      for (double distance = 0.25D; distance <= reach; distance += 0.1D) {
         BlockPos position = BlockPos.containing(eye.add(look.scale(distance)));
         BlockState ghostState = this.ghostBlocks.get(position);
         if (ghostState == null) {
            if (level.getBlockState(position).isSolidRender()) {
               break;
            }
            continue;
         }
         Block block = ghostState.getBlock();
         if (block != Blocks.OBSIDIAN && block != Blocks.BEDROCK) {
            continue;
         }
         BlockPos space = position.above();
         if (!level.isLoaded(position) || !level.isLoaded(space)) {
            continue;
         }
         if (!this.isServerAir(space)) {
            continue;
         }
         if (new AABB(position).distanceToSqr(eye) >= reach * reach) {
            continue;
         }
         Vec3 hitLocation = Vec3.atBottomCenterOf(space);
         BlockHitResult hit = new BlockHitResult(hitLocation, Direction.UP, position, false);
         event.cancel();
         PacketSender.sendUseItemOn(hand, hit);
         ClientContext.swingManager.swing(hand, SwingAction.INTERACT);
         return true;
      }
      return false;
   }

//#endif
   @EventHandler
   private void onHandSnapshotEvent(SelectedSlotChangeEvent event) {
      this.refreshHandSnapshots();
   }

   @EventHandler
   private void onCollisionShapeEvent(BlockCollisionShapeEvent event) {
      if (event.getPos() == null || ClientAccess.mc().player == null) {
         return;
      }
      Map<BlockPos, PendingPlacement> placements = this.pendingPlacements;
      if (placements.containsKey(event.getPos())) {
         placements = this.pendingPlacements;
         PendingPlacement placement = placements.get(event.getPos());
         if (placement == null) {
            return;
         }
         if (placement.block() == null) {
            return;
         }
         AABB blockBounds = new AABB(event.getPos());
         LocalPlayer player = ClientAccess.mc().player;
//#if MC_1_21_11
         if (player.getBoundingBox().intersects(blockBounds)) {
//#else
         if (player != null && player.getBoundingBox().intersects(blockBounds)) {
//#endif
            return;
         }
         if (!((BlockBehaviourAccessor)placement.block())
            .isCollidable()) {
            return;
         }
         ClientLevel entityLevel = ClientAccess.mc().level;
//#if MC_1_21_11
         if (entityLevel == null) {
            return;
         }
//#else
         if (entityLevel == null) {
            return;
         }
//#endif
         Class<Entity> entityClass = Entity.class;
         Predicate<Entity> collisionEntityFilter = entity -> !(entity instanceof ThrownExperienceBottle)
            && !(entity instanceof ItemEntity)
            && !(entity instanceof ExperienceOrb)
            && !(entity instanceof Arrow)
            && !(entity instanceof ThrownEnderpearl);
         if (!entityLevel.getEntitiesOfClass(entityClass, blockBounds, collisionEntityFilter).isEmpty()) {
            return;
         }
         Block block = placement.block();
         BlockState defaultState = block.defaultBlockState();
//#if MC_1_21_11
         ClientLevel level = ClientAccess.mc().level;
//#else
//#endif
         BlockPos shapePosition = event.getPos();
//#if MC_1_21_11
         VoxelShape shape = defaultState.getShape(level, shapePosition);
//#else
         VoxelShape shape = defaultState.getShape(entityLevel, shapePosition);
//#endif
         event.setShape(shape);
      }
      if (RotationManager.isMovementSyncEnabled()) {
         if (ClientContext.serverStateManager.getSetbackTimer().hasElapsed(300L)) {
            if (event.getPos().equals(this.unconfirmedBreak)) {
               VoxelShape emptyShape = Shapes.empty();
               event.setShape(emptyShape);
            }
         }
      }
   }

   @EventHandler
   private void onMinecraftDisconnectEvent(MinecraftDisconnectEvent event) {
//#if MC_1_21_11
      this.pendingPlacements.clear();
      this.confirmedPlacements.clear();
      this.blockEntities.clear();
      this.rollbackBlocks.clear();
      this.currentTickPlacements.clear();
      this.glassUpdateWindows.clear();
      this.unconfirmedBreak = null;
      this.extraBreak = null;
//#else
      this.clearWorldState();
//#endif
   }

   @EventHandler(priority = 200)
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent event) {
      this.currentTickPlacements.clear();
//#if MC_1_21_11
      DimensionType currentDimension = WorldUtils.getDimension();
      if (currentDimension != this.dimension) {
         this.pendingPlacements.clear();
         this.confirmedPlacements.clear();
         this.rollbackBlocks.clear();
         this.glassUpdateWindows.clear();
         this.blockEntities.clear();
         this.unconfirmedBreak = null;
         this.extraBreak = null;
      }
      this.dimension = currentDimension;
//#else
      DimensionType currentDimension = WorldUtils.getDimension();
      if (currentDimension != this.dimension) {
         this.clearWorldState();
      }
      this.dimension = currentDimension;
//#endif
      this.refreshHandSnapshots();
   }

//#if MC_1_21_11
//#else
   private void clearWorldState() {
      this.pendingPlacements.clear();
      this.serverAirPositions.clear();
      this.ghostBlocks.clear();
      this.pendingGhostPlacements.clear();
      this.confirmedPlacements.clear();
      this.currentTickPlacements.clear();
      this.rollbackBlocks.clear();
      this.glassUpdateWindows.clear();
      this.blockEntities.clear();
      this.unconfirmedBreak = null;
      this.extraBreak = null;
   }

   private void enforceGhostBlocks() {
      if (this.ghostBlocks.isEmpty()) {
         return;
      }
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return;
      }
      AutoCrystalModule autoCrystal = ClientContext.getModule(AutoCrystalModule.class);
      boolean crystalGhost = autoCrystal != null && autoCrystal.isToggled()
         && autoCrystal.serverBlockPosSetting.getValue() && autoCrystal.ghostBaseSetting.getValue();
      GhostBlockModule ghostBlock = ClientContext.getModule(GhostBlockModule.class);
      boolean ghostActive = ghostBlock != null && ghostBlock.isToggled();
      if (!crystalGhost && !ghostActive) {
         synchronized (this.ghostBlocks) {
            for (Map.Entry<BlockPos, BlockState> entry : this.ghostBlocks.entrySet()) {
               BlockPos pos = entry.getKey();
               if (level.isLoaded(pos)) {
                  level.setBlockAndUpdate(pos, entry.getValue());
               }
            }
            this.ghostBlocks.clear();
         }
         return;
      }
      List<BlockPos> positions;
      synchronized (this.ghostBlocks) {
         positions = new ArrayList<>(this.ghostBlocks.keySet());
      }
      for (BlockPos position : positions) {
         if (!level.isLoaded(position)) {
            continue;
         }
         // Only the server update path removes a ghost entry. Anything else
         // (predictions, other client-side edits) must stay hidden.
         if (!level.getBlockState(position).isAir()) {
            level.setBlockAndUpdate(position, Blocks.AIR.defaultBlockState());
         }
      }
   }

//#endif
   private void trackGlassUpdate(BlockPos position, BlockState state) {
      if (!BlockInteractionUtils.isGlass(state)) {
         return;
      }
      long now = System.currentTimeMillis();
      int latencyDurationMillis = ClientContext.serverStateManager.getLatencyTicks() * (50) + (50);
      long activeDurationMillis = Math.min(250, latencyDurationMillis);
      Map<BlockPos, GlassUpdateWindow> windows = this.glassUpdateWindows;
      BlockPos immutableWindowPosition = position.immutable();
      long activeUntilMillis = now + activeDurationMillis;
      // Refresh an existing window instead of keeping its first (stale)
      // deadline: repeated updates for the same block must extend activity.
      windows.merge(
         immutableWindowPosition,
         new WorldStateManager.GlassUpdateWindow(activeUntilMillis, now + 10000L),
         (existingWindow, newWindow) -> new WorldStateManager.GlassUpdateWindow(
            Math.max(existingWindow.activeUntilMillis(), newWindow.activeUntilMillis()),
            Math.max(existingWindow.expiresAtMillis(), newWindow.expiresAtMillis())
         )
      );
   }

   private ItemStack resolveHandStack(InteractionHand hand) {
      ItemStack previous = hand == InteractionHand.MAIN_HAND ? this.mainHandSnapshot : this.offHandSnapshot;
      this.refreshHandSnapshots();
      ItemStack updated = hand == InteractionHand.MAIN_HAND ? this.mainHandSnapshot : this.offHandSnapshot;
      // Before the first snapshot both values are null; the use-item handler
      // dereferences the result, so never return null.
      if (updated == null || updated.isEmpty()) {
         return previous == null ? ItemStack.EMPTY : previous;
      }
      return updated;
   }

   public boolean hasKnownPlacement(BlockPos position) {
      return this.confirmedPlacements.contains(position)
         || this.pendingPlacements.containsKey(position);
   }

   @EventHandler
   private void onPacketReceive(
      PacketEvent.Receive event
   ) {
      if (event.getPacket() instanceof ClientboundBlockUpdatePacket blockUpdate) {
//#if MC_1_21_11
         this.rollbackBlocks.remove(blockUpdate.getPos());
         BlockState state = blockUpdate.getBlockState();
//#else
         BlockPos updatePosition = blockUpdate.getPos();
         BlockState updateState = blockUpdate.getBlockState();
         GhostPlacement ghostPlacement = this.pendingGhostPlacements.remove(updatePosition);
         if (ghostPlacement != null) {
            if (!updateState.isAir() && updateState.getBlock() == ghostPlacement.block()) {
               this.ghostBlocks.put(updatePosition.immutable(), updateState);
            }
         } else {
            BlockState ghostState = this.ghostBlocks.get(updatePosition);
            if (ghostState != null
               && (updateState.isAir() || !updateState.equals(ghostState))) {
               this.ghostBlocks.remove(updatePosition);
            }
         }
         this.rollbackBlocks.remove(updatePosition);
         this.serverAirPositions.remove(updatePosition);
         BlockState state = updateState;
//#endif
         if (state.isAir()) {
            this.confirmedPlacements.remove(blockUpdate.getPos());
            Map<BlockPos, PendingPlacement> pending = this.pendingPlacements;
            pending.remove(blockUpdate.getPos());
            Map<BlockPos, GlassUpdateWindow> windows = this.glassUpdateWindows;
            windows.remove(blockUpdate.getPos());
         } else {
            Map<BlockPos, PendingPlacement> pending = this.pendingPlacements;
            if (pending.remove(blockUpdate.getPos()) != null) {
               this.confirmedPlacements.add(blockUpdate.getPos());
            }
         }
//#if MC_1_21_11
         BlockPos updatePosition = blockUpdate.getPos();
         BlockState updateState = blockUpdate.getBlockState();
//#else
//#endif
         this.trackGlassUpdate(updatePosition, updateState);
      }
      if (event.getPacket() instanceof ClientboundSectionBlocksUpdatePacket sectionUpdate) {
         synchronized (this.rollbackBlocks) {
            BiConsumer<BlockPos, BlockState> sectionUpdates = (position, state) -> {
               this.rollbackBlocks.remove(position);
//#if MC_1_21_11
//#else
               this.serverAirPositions.remove(position);
               GhostPlacement ghostPlacement = this.pendingGhostPlacements.remove(position);
               if (ghostPlacement != null) {
                  if (!state.isAir() && state.getBlock() == ghostPlacement.block()) {
                     this.ghostBlocks.put(position.immutable(), state);
                  }
               } else {
                  BlockState ghostState = this.ghostBlocks.get(position);
                  if (ghostState != null && (state.isAir() || !state.equals(ghostState))) {
                     this.ghostBlocks.remove(position);
                  }
               }
//#endif
               if (state.isAir()) {
                  Map<BlockPos, GlassUpdateWindow> windows = this.glassUpdateWindows;
                  windows.remove(position.immutable());
               } else {
                  this.trackGlassUpdate(position, state);
               }
            };
            sectionUpdate.runUpdates(sectionUpdates);
         }
      }
//#if MC_1_21_11
//#else
      if (event.getPacket() instanceof ClientboundForgetLevelChunkPacket forgetPacket) {
         ChunkPos chunk = forgetPacket.pos();
         int chunkX = chunk.x();
         int chunkZ = chunk.z();
         // Ghost blocks survive chunk unloads: the server still has the block
         // and enforceGhostBlocks re-hides it when the chunk is loaded again.
         synchronized (this.pendingGhostPlacements) {
            this.pendingGhostPlacements.keySet().removeIf(position ->
               (position.getX() >> 4) == chunkX && (position.getZ() >> 4) == chunkZ
            );
         }
      }
//#endif
      if (event.getPacket() instanceof ClientboundLoginPacket login) {
         this.chunkRadius = login.chunkRadius();
      }
      if (event.getPacket() instanceof ClientboundSetChunkCacheRadiusPacket radiusUpdate) {
         this.chunkRadius = radiusUpdate.getRadius();
      }
   }

   public void saveBlockForRollback(BlockPos position) {
      // Immutable key: callers pass positions that may be reusable mutable
      // cursors, and the position is also replayed later from the snapshot.
      BlockPos key = position.immutable();
      if (!this.rollbackBlocks.containsKey(key)) {
         this.rollbackBlocks.put(key, new BlockStateSnapshot(
            BlockStateSnapshot.captureState(key), key, System.currentTimeMillis()
         ));
      }
   }

   /**
    * Immutable copy of the placement bookkeeping, for off-thread scans that
    * must not observe these maps while the client thread mutates them.
    */
   public record PlacementView(
      Set<BlockPos> activeGlassUpdates,
      Set<BlockPos> rollbackPositions,
      Set<BlockPos> currentTickPlacements,
      BlockPos unconfirmedBreak
   ) {
   }

//#if MC_1_21_11
//#else
   /**
    * Immutable copy of the server-side block bookkeeping, for off-thread scans.
    */
   public record ServerBlockView(
      Map<BlockPos, BlockState> ghostBlocks,
      Map<BlockPos, PendingPlacement> pendingPlacements,
      Map<BlockPos, Long> serverAirPositions
   ) {
   }
//#endif

   public PlacementView snapshotPlacementView() {
      Set<BlockPos> activeGlassUpdates = new HashSet<>();
      for (Entry<BlockPos, GlassUpdateWindow> entry : this.glassUpdateWindows.entrySet()) {
         if (entry.getValue().isActive()) {
            activeGlassUpdates.add(entry.getKey());
         }
      }
      Set<BlockPos> rollbackPositions;
      synchronized (this.rollbackBlocks) {
         rollbackPositions = new HashSet<>(this.rollbackBlocks.keySet());
      }
      Set<BlockPos> currentTickPlacements;
      synchronized (this.currentTickPlacements) {
         currentTickPlacements = new HashSet<>(this.currentTickPlacements);
      }
      return new PlacementView(activeGlassUpdates, rollbackPositions, currentTickPlacements, this.unconfirmedBreak);
   }

//#if MC_1_21_11
//#else
   public ServerBlockView snapshotServerBlockView() {
      Map<BlockPos, BlockState> ghostBlocks;
      synchronized (this.ghostBlocks) {
         ghostBlocks = new HashMap<>(this.ghostBlocks);
      }
      Map<BlockPos, PendingPlacement> pendingPlacements;
      synchronized (this.pendingPlacements) {
         pendingPlacements = new HashMap<>(this.pendingPlacements);
      }
      Map<BlockPos, Long> serverAirPositions;
      synchronized (this.serverAirPositions) {
         serverAirPositions = new HashMap<>(this.serverAirPositions);
      }
      return new ServerBlockView(ghostBlocks, pendingPlacements, serverAirPositions);
   }
//#endif

//#if MC_1_21_11
//#else
   private record GhostPlacement(long createdAtMillis, Block block) {
   }

//#endif
   private record GlassUpdateWindow(
      long activeUntilMillis,
      long expiresAtMillis
   ) {
      public boolean isActive() {
         return System.currentTimeMillis() < this.activeUntilMillis;
      }
      public boolean hasExpired() {
         return System.currentTimeMillis() >= this.expiresAtMillis;
      }
   }
}

