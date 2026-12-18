package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.utils.world.BlockBreakEntry;
import dev.tealaxdev.china.client.utils.world.BlockBreakTracker;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
//#endif
import dev.tealaxdev.china.client.modules.PlacementModule;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.player.SpeedMineModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.BlockerModeChoice;
import dev.tealaxdev.china.client.settings.options.BlockerTargetOffsets;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.protocol.Packet;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BlockerModule extends PlacementModule {
   private static SpeedMineModule speedMineModule;

   private static SpeedMineModule getSpeedMineModule() {
      if (speedMineModule == null) {
         speedMineModule = ClientContext.getModule(SpeedMineModule.class);
      }
      return speedMineModule;
   }

   private final Setting<BlockerModeChoice> modeSetting;
   private final Setting<Float> blockDamageSetting;
   private final Setting<Boolean> targetsSetting;
   private final Setting<Boolean> fishSetting;
   private final Setting<Boolean> surroundSetting;
   private final Setting<Boolean> cornersSetting;
   private final Setting<Boolean> faceSetting;
   private final Setting<Boolean> cevSetting;
   private final Setting<Boolean> extendedSetting;
   private final Map<BlockPos, Long> destroyedPositionExpiries;

   @Override
   public String getInfo() {
      if (this.modeSetting.getValue() == BlockerModeChoice.DAMAGE) {
         return "%.1f".formatted(this.blockDamageSetting.getValue());
      } else {
         return (this.modeSetting.getValue()).getName();
      }
   }

   private boolean shouldProtectBelow() {
//#if MC_1_21_11
      if (!this.fishSetting.getValue() || ClientAccess.mc().player == null) {
//#else
      if (!this.fishSetting.getValue() || ClientAccess.mc().player == null) {
//#endif
         return false;
      }

      AABB playerBounds = ClientAccess.mc().player.getBoundingBox();

      double playerY = ClientAccess.mc().player.getY();
      AABB feetBounds = playerBounds.setMaxY(playerY);
      double minX = feetBounds.minX;
      int minBlockX = Mth.floor(minX);
      double maxX = feetBounds.maxX;
      int maxBlockX = Mth.floor(maxX);
      double minZ = feetBounds.minZ;
      int minBlockZ = Mth.floor(minZ);
      double maxZ = feetBounds.maxZ;
      int maxBlockZ = Mth.floor(maxZ);
      int occupiedColumns = (maxBlockX - minBlockX + 1) * (maxBlockZ - minBlockZ + 1);
      return occupiedColumns == 1;
   }

//#if MC_1_21_11
//#else
   private List<BlockPos> getCevPositions() {
      ArrayList<BlockPos> positions = new ArrayList<>();
      if (ClientAccess.mc().player == null) {
         return positions;
      }

      for (BlockPos occupiedPosition : PlayerStateUtils.getOccupiedBlockPositions(ClientAccess.mc().player)) {
         positions.add(occupiedPosition.above(2));
         positions.add(occupiedPosition.above(3));
      }

      if (this.extendedSetting.getValue()) {
         for (BlockPos surroundPosition : PlayerStateUtils.getSurroundPositions(ClientAccess.mc().player)) {
            positions.add(surroundPosition.above());
         }
      }

      return positions;
   }

//#endif
   private List<BlockPos> getTargetOffsets() {
      ArrayList<BlockPos> offsets = new ArrayList<>();
//#if MC_1_21_11
      if (ClientAccess.mc().player == null) {
         return offsets;
      }
      Collection<BlockPos> surroundPositions = PlayerStateUtils.getSurroundPositions(ClientAccess.mc().player);
//#else
      if (ClientAccess.mc().player == null) {
         return offsets;
      }
//#endif

      if (this.surroundSetting.getValue()) {
//#if MC_1_21_11
         offsets.addAll(surroundPositions);
//#else
         offsets.addAll(PlayerStateUtils.getSurroundPositions(ClientAccess.mc().player));
//#endif
      }

      if (this.cevSetting.getValue()) {
//#if MC_1_21_11
         for (BlockPos position : PlayerStateUtils.getOccupiedBlockPositions(ClientAccess.mc().player)) {
            offsets.add(position.above(2));
            offsets.add(position.above(3));
         }

         if (this.extendedSetting.getValue()) {
            for (BlockPos position : surroundPositions) {
               offsets.add(position.above());
            }
         }
//#else
         offsets.addAll(this.getCevPositions());
//#endif
      }

      // The surround/occupied sources are HashSets, so their iteration order
      // is arbitrary and the first target placed under a BPT limit flipped
      // between ticks. Distance order makes the closest threat win and the
      // decision reproducible; the coordinate tie-breakers keep it stable
      // even for equidistant positions.
      BlockPos origin = PlayerStateUtils.getLocalRoundedBlockPosition();
      double originX = origin.getX() + 0.5D;
      double originY = origin.getY() + 0.5D;
      double originZ = origin.getZ() + 0.5D;
      offsets.sort(
         Comparator.comparingDouble((BlockPos position) -> position.distToCenterSqr(originX, originY, originZ))
            .thenComparingInt(BlockPos::getY)
            .thenComparingInt(BlockPos::getX)
            .thenComparingInt(BlockPos::getZ)
      );

      return offsets;
   }

   @EventHandler
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent event) {
      synchronized (this.destroyedPositionExpiries) {
         Collection<Long> expiries = this.destroyedPositionExpiries.values();
         Predicate<Long> hasExpired = expiry -> System.currentTimeMillis() > expiry;
         expiries.removeIf(hasExpired);
      }
   }

   @Override
   public List<BlockPos> getPlacementPositions() {
//#if MC_1_21_11
      if (this.isWorldUnavailable() || ClientAccess.mc().player == null) {
         return Collections.emptyList();
      }
//#else
      if (this.isWorldUnavailable() || ClientAccess.mc().player == null) {
         return Collections.emptyList();
      }

//#endif
      BlockPos playerBlockPosition = PlayerStateUtils.getLocalRoundedBlockPosition();
      ArrayList<BlockPos> triggeredTargets = new ArrayList<>();

      Iterator<BlockPos> offsetIterator = this.getTargetOffsets().iterator();

      while (offsetIterator.hasNext()) {
         BlockPos targetPosition = offsetIterator.next();

         if (this.isTargetTriggered(targetPosition)) {
            triggeredTargets.add(targetPosition);
         }
      }

      ArrayList<BlockPos> placements = new ArrayList<>();

      if (this.shouldProtectBelow()) {
         BlockPos belowPlayerPosition = playerBlockPosition.below();

         if (this.isTargetTriggered(belowPlayerPosition)) {
            Iterator<BlockPos> belowSurroundIterator = PlayerStateUtils.getSurroundPositions(ClientAccess.mc().player).iterator();

            while (belowSurroundIterator.hasNext()) {
               BlockPos belowSurroundPosition = belowSurroundIterator.next();
               BlockPos belowSidePosition = belowSurroundPosition.below();
//#if MC_1_21_11
               placements.add(belowSidePosition);
//#else
               if (!placements.contains(belowSidePosition)) {
                  placements.add(belowSidePosition);
               }
//#endif
            }
         }
      }

      Iterator<BlockPos> targetIterator = triggeredTargets.iterator();

      while (targetIterator.hasNext()) {
         BlockPos triggeredTarget = targetIterator.next();
//#if MC_1_21_11
//#else

         // In DESTROY mode the broken block is already gone; replacing it directly
         // takes highest priority.
         if (this.modeSetting.getValue() == BlockerModeChoice.DESTROY) {
            if (!placements.contains(triggeredTarget)) {
               placements.add(triggeredTarget);
            }
         }

//#endif
         BlockerTargetOffsets surroundPattern = BlockerTargetOffsets.SURROUND;

         // Rounded feet Y - the same origin getOccupiedBlockPositions uses,
         // so the comparison stays aligned while jumping or falling.
         if (triggeredTarget.getY() == playerBlockPosition.getY()) {
            Iterator<Vec3i> surroundIterator = surroundPattern.getOffsets().iterator();

            while (surroundIterator.hasNext()) {
               Vec3i surroundOffset = surroundIterator.next();

               if (this.cornersSetting.getValue()) {
//#if MC_1_21_11
                  if (!triggeredTarget.offset(surroundOffset).equals(playerBlockPosition)) {
                     placements.add(triggeredTarget.offset(surroundOffset));
//#else
                  BlockPos cornerPos = triggeredTarget.offset(surroundOffset);
                  if (!cornerPos.equals(playerBlockPosition) && !placements.contains(cornerPos)) {
                     placements.add(cornerPos);
//#endif
                  }
               } else {
                  if (triggeredTarget.subtract(playerBlockPosition).equals(surroundOffset)) {
//#if MC_1_21_11
                     placements.add(triggeredTarget.offset(surroundOffset));
//#else
                     BlockPos backPos = triggeredTarget.offset(surroundOffset);
                     if (!placements.contains(backPos)) {
                        placements.add(backPos);
                     }
//#endif
                     break;
                  }
               }
            }
         }

         double targetY = triggeredTarget.getY();

//#if MC_1_21_11
         if (targetY == playerBlockPosition.getY() + 3.0D) {
            placements.add(triggeredTarget.below());
//#else
         if (targetY == playerBlockPosition.getY() + 3.0D) {
            BlockPos below = triggeredTarget.below();
            if (!placements.contains(below)) {
               placements.add(below);
            }
         } else if (targetY == playerBlockPosition.getY() + 2.0D) {
            BlockPos above = triggeredTarget.above();
            if (!placements.contains(above)) {
               placements.add(above);
            }
//#endif
         } else {
            if (this.faceSetting.getValue()) {
//#if MC_1_21_11
               placements.add(triggeredTarget.above());
//#else
               BlockPos above = triggeredTarget.above();
               if (!placements.contains(above)) {
                  placements.add(above);
               }
            }
         }
      }

      // Only crystals sitting on the Cev offsets are popped proactively.
      // The surround blocks stay untouched unless they are a real placement
      // target (the base PlacementModule attack pass handles those), so the
      // Blocker does not detonate random crystals next to the player.
      if (this.placementAttackSetting.getValue()) {
         for (BlockPos cevPosition : this.getCevPositions()) {
            if (!placements.contains(cevPosition)
               && BlockInteractionUtils.findCrystalAt(cevPosition) != null) {
               placements.add(cevPosition);
//#endif
            }
         }
      }

      return placements;
   }

   /**
    * Keeps the candidate order produced by {@link #getPlacementPositions()}.
    * The base implementation dedupes through a HashSet, which reorders the
    * list, so the first block placed under a batch limit changed every tick.
    *
    * @param positions Placement candidates to dedupe in place
    */
   @Override
   protected void deduplicatePlacementPositions(List positions) {
      if (positions == null || positions.size() <= 1) {
         return;
      }
      LinkedHashSet uniquePositions = new LinkedHashSet(positions);
      positions.clear();
      positions.addAll(uniquePositions);
   }

   /**
    * A successfully filled destroy target is no longer a target: dropping it
    * from the expiry map stops it from being retried until the entry expires.
    *
    * @param blockPos Position the placement was attempted at
    * @param placementFailed Whether the attempt failed
    */
   @Override
   protected void onPlacementAttempt(BlockPos blockPos, boolean placementFailed) {
      if (placementFailed) {
         return;
      }
      synchronized (this.destroyedPositionExpiries) {
         this.destroyedPositionExpiries.remove(blockPos);
      }
   }

//#if MC_1_21_11
//#else
   @Override
   protected boolean shouldAttackCrystalAt(BlockPos position) {
      return this.cevSetting.getValue() && this.getCevPositions().contains(position);
   }

//#endif
   private boolean isTargetTriggered(BlockPos position) {
      if (position == null) {
         return false;
      }
      switch (this.modeSetting.getValue()) {
         case DAMAGE:
            BlockBreakTracker breakManagerSnapshot = ClientContext.blockBreakTracker;
            if (breakManagerSnapshot == null) {
               return false;
            }
            float blockDamage = breakManagerSnapshot.getBreakProgress(position);
            Float minimumDamage = this.blockDamageSetting.getValue();
            return blockDamage >= minimumDamage;
         case INSTANT:
            if (ClientContext.blockBreakTracker == null) {
               return false;
            }
            return ClientContext.blockBreakTracker.isBreaking(position);
         case DESTROY:
            synchronized (this.destroyedPositionExpiries) {
               return this.destroyedPositionExpiries.containsKey(position);
            }
         default:
//#if MC_1_21_11
            throw new MatchException(null, null);
//#else
            throw new IllegalStateException("unexpected");
//#endif
      }
   }

   @EventHandler
   private void onInboundBlockUpdates(
      PacketEvent.Receive event
   ) {
      // Only the Destroy mode reads the destroyed-position log; the other
      // modes would pay for the tracking on every block update for nothing.
      if (this.modeSetting.getValue() != BlockerModeChoice.DESTROY) {
         return;
      }
      Packet packet = event.getPacket();

      if (!BlockUpdateBatch.isSupportedPacket(packet)) {
         return;
      }

      // PacketEvent.Receive is posted on the Netty thread, while the level,
      // the break tracker and the SpeedMine state belong to the client
      // thread. Only the immutable packet data is read here; the filtering
      // runs on the client thread. Tasks queued from channelRead0 execute in
      // order, so this task still sees the block state from before the
      // packet is applied.
      List<BlockUpdateBatch.Update> airUpdates = new ArrayList<>();

      for (BlockUpdateBatch.Update update : new BlockUpdateBatch(packet)) {
         BlockState updatedStateSnapshot = update.state();
//#if MC_1_21_11
         TagKey airTag = BlockTags.AIR;
         if (updatedStateSnapshot.is(airTag)) {
//#else
         if (updatedStateSnapshot.isAir()) {
//#endif
            airUpdates.add(update);
         }
      }

      if (airUpdates.isEmpty()) {
         return;
      }
      ClientAccess.mc().execute(() -> this.recordDestroyedPositions(airUpdates));
   }

   /**
    * Records positions that really turned from a solid block into air. Runs
    * on the client thread because the level, the break tracker and the
    * SpeedMine module are only safe to read there.
    *
    * @param updates Air block updates captured from the packet handler
    */
   private void recordDestroyedPositions(List<BlockUpdateBatch.Update> updates) {
      if (this.isWorldUnavailable()) {
         return;
      }
      SpeedMineModule sm = getSpeedMineModule();
      BlockPos miningPosition = sm == null ? null : sm.getMiningPos();

      for (BlockUpdateBatch.Update update : updates) {
         BlockPos updatedPosition = update.position();
         if (updatedPosition.equals(miningPosition)) {
            continue;
         }
         if (sm != null) {
            if (updatedPosition.equals(sm.getRebreakPos())) {
               continue;
            }
            var extraBreak = sm.getExtraBreakTarget();
            if (extraBreak != null && updatedPosition.equals(extraBreak.getPosition())) {
               continue;
            }
         }

         // Our own break progress is not an enemy destroy.
         if (isBrokenByLocalPlayer(updatedPosition)) {
            continue;
         }

         // Ignore updates for positions that were already empty or
         // replaceable (liquids, fire, post-destroy confirmations). Only a
         // solid block that just turned to air is a real destroy.
         BlockState previousState = ClientAccess.mc().level.getBlockState(updatedPosition);
         if (previousState.isAir() || previousState.canBeReplaced()) {
            continue;
         }

         synchronized (this.destroyedPositionExpiries) {
            long now = System.currentTimeMillis();

//#if MC_1_21_11
            long expiry = now + 150L;
//#else
            long expiry = now + 350L;
//#endif
            this.destroyedPositionExpiries.put(updatedPosition, expiry);
         }
      }
   }

   /**
    * True when the break tracker knows the local player as the breaker of
    * this position. Entries outlive the block (they are only marked broken),
    * so the breaker identity decides, not the entry activity.
    *
    * @param position Position of the block update
    * @return True if the local player broke that block
    */
   private static boolean isBrokenByLocalPlayer(BlockPos position) {
      BlockBreakTracker tracker = ClientContext.blockBreakTracker;
      LocalPlayer player = ClientAccess.mc().player;
      if (tracker == null || player == null) {
         return false;
      }
      int localPlayerId = player.getId();
      List<BlockBreakEntry> entries = tracker.getEntries();
      synchronized (entries) {
         for (BlockBreakEntry entry : entries) {
            if (entry.getEntityId() == localPlayerId && entry.getPosition().equals(position)) {
               return true;
            }
         }
      }
      return false;
   }

   public static void bindReferencedModules(ModuleRegistry registry) {
      speedMineModule = (SpeedMineModule)registry.getModule(
         SpeedMineModule.class
      );
   }

   public BlockerModule() {
      super("Blocker", "Blocks certain offsets to prevent crystal damage.", ModuleCategory.COMBAT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", BlockerModeChoice.DAMAGE));
      this.blockDamageSetting = this.add(new NumberSetting<>("BlockDamage", 0.8F, 0.1F, 1.0F));
      this.targetsSetting = this.add(new BooleanSetting("Targets", false).markAsGroup());
      this.fishSetting = this.add(new BooleanSetting("Fish", false).dependsOn(this.targetsSetting));
      this.surroundSetting = this.add(new BooleanSetting("Surround", true)
         .markVisibilityDependency().dependsOn(this.targetsSetting));
      this.cornersSetting = this.add(new BooleanSetting("Corners", false).dependsOn(this.targetsSetting, this.surroundSetting));
      this.faceSetting = this.add(new BooleanSetting("Face", true).dependsOn(this.targetsSetting, this.surroundSetting));
      this.cevSetting = this.add(new BooleanSetting("Cev", true)
         .markVisibilityDependency().dependsOn(this.targetsSetting));
      this.extendedSetting = this.add(new BooleanSetting("Extended", false).dependsOn(this.targetsSetting, this.cevSetting));
      this.destroyedPositionExpiries = new HashMap<>();
      this.placementJumpSetting.setDefaultValue(false);
      this.blockDamageSetting.addVisibilityPredicate( unused -> {
         return this.modeSetting.getValue() == BlockerModeChoice.DAMAGE;
      });
      this.ignoreMissingPlacementBlocks();
   }
}

