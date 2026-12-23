package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.BlockUpdateAppliedEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.utils.movement.MovementPhysics;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.combat.ExtraBreakTarget;
import dev.tealaxdev.china.client.utils.movement.WallsVelocityHandler;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.modules.PlacementModule;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.utils.combat.BlockRaycastClassifier;
import dev.tealaxdev.china.client.utils.combat.BlockRaycastOverride;
import dev.tealaxdev.china.client.settings.options.BlockerTargetOffsets;
import dev.tealaxdev.china.client.settings.options.FeetPlaceModeChoice;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.managers.WorldStateManager;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.modules.exploit.MultiTaskModule;
import dev.tealaxdev.china.client.modules.player.SpeedMineModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.Setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FeetPlaceModule extends PlacementModule {
   private static AntiCheatModule antiCheat;
   private static SpeedMineModule speedMine;
   private final Setting<Boolean> fireworkSetting;
   private final Setting<SequentialMode> sequentialSetting;
   private final Setting<Boolean> centerSetting;
   private final Setting<Boolean> flattenSetting;
   private final Setting<Boolean> coverSetting;
   private final Setting<Boolean> faceSetting;
   private final Setting<Boolean> smartFaceSetting;
   private final Setting<BlockIgnoreMode> blockIgnoreSetting;
   private final Setting<Boolean> onlyObbySetting;
   private final Setting<Boolean> instantSetting;
   private final Setting<Boolean> phasedSetting;
   final Setting<FeetPlaceModeChoice> modeSetting;
   final Setting<Float> skidRangeSetting;
   final Setting<Boolean> skidExtendSetting;
   final Setting<Boolean> skidHeadSetting;
   final Setting<Boolean> skidMineExtendSetting;
   final Setting<Boolean> skidMineProtectSetting;
   final Setting<Float> skidMineThresholdSetting;
   final Setting<Boolean> skidSupportSetting;
   final Setting<SkidTiming> skidTimingSetting;
   final Setting<Boolean> skidPreExplosionSetting;
   final Setting<Boolean> skidPreTickSetting;
   private final FeetPlaceSkidMode skidMode;
   private final FeetPlaceFireworkSupport fireworkSupport;
   private final ElapsedTimer crystalCountTimer;
   private boolean recentPositionCorrection;
   private boolean sequentialPlacementComplete;
   private int nearbyCrystalCount;
   private boolean centered;

   @Override
   protected BlockPos getPlacementOrigin() {

      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         // No local player during a world transition. getPlacementPositions()
         // already returns an empty list in that window; this is a safe
         // fallback for any other caller instead of an NPE.
         return BlockPos.ZERO;
      }
      if (!EntityUtils.hasCollisionBelow(player)) {
         double x = player.getX();

         double y = player.getY();

         double z = player.getZ();
         return BlockPos.containing(x, y, z);
      } else {
         return super.getPlacementOrigin();
      }
   }

   @Override
   protected boolean disableForJumpOrSleep() {
      // Do not trust the cached flag: it is only refreshed inside the
      // placement cycle and can stay stale after a teleport correction.
      if (!ClientContext.serverStateManager.getTeleportAckTimer().hasElapsed(100L)) {
         return false;
      }
      return super.disableForJumpOrSleep();
   }

   @Override
   protected boolean shouldDiscardAttackedCrystal() {
      if (!this.instantSetting.getValue()) {
         if (!RotationManager.isMovementSyncEnabled()) {
            return false;
         }
      }

      return true;
   }

   @Override
   protected int getPlacementRotationPriority() {
      return 999;
   }

   @Override
   protected InventoryUtils.SwapSlot findPlacementSwapSlot() {
      if (this.onlyObbySetting.getValue()) {
         Item obsidian = Items.OBSIDIAN;

         return InventoryUtils.findSwapSlot(obsidian, false);
      } else {
         return super.findPlacementSwapSlot();
      }
   }

   @Override
   public void onEnable() {
      this.skidMode.reset();
      this.nearbyCrystalCount = 0;
      this.crystalCountTimer.reset();
      this.centered = false;
      this.recentPositionCorrection = false;
      this.sequentialPlacementComplete = false;
      if (!this.isWorldUnavailable()) {
         this.countNearbyCrystals();
      }

      super.onEnable();

      this.fireworkSupport.onEnable();
   }

   private void countNearbyCrystals() {
      Set<BlockPos> occupiedPositions = PlayerStateUtils.getSurroundPositions(ClientAccess.mc().player);

      Iterable<Entity> renderEntities = ClientAccess.mc().level.entitiesForRendering();
      Iterator<Entity> entities = renderEntities.iterator();

      while (entities.hasNext()) {
         Entity entity = entities.next();
         if (entity instanceof EndCrystal) {
            BlockPos crystalBase = entity.blockPosition().below();
            if (occupiedPositions.contains(crystalBase)) {
               this.nearbyCrystalCount++;
            }
         }
      }
   }

   private boolean isIgnoredMiningPosition(BlockPos position) {
      if (speedMine == null || !speedMine.isToggled()) {
         return false;
      }

      BlockPos miningPosition = speedMine.getRebreakPos();
      return miningPosition == null ? false : miningPosition.equals(position);
   }

   private boolean isIgnoredBlockPosition(BlockPos position, Set<BlockPos> enemyPositions) {
      return switch (this.blockIgnoreSetting.getValue()) {
         case NONE -> false;
         case MINING -> this.isIgnoredMiningPosition(position);
         case ENEMY -> enemyPositions.contains(position);
         case BOTH -> this.isIgnoredMiningPosition(position) || enemyPositions.contains(position);
      };
   }

   private Set<BlockPos> collectEnemyPositions() {
      Set<BlockPos> positions = new HashSet<>();
      for (Player player : ClientAccess.mc().level.players()) {
         if (!player.isAlive() || player == ClientAccess.mc().player
            || player.distanceTo(ClientAccess.mc().player) > 4.0F
            || ClientContext.socialRegistry.isFriendPlayer(player)) {
            continue;
         }
         for (BlockPos occupied : PlayerStateUtils.getOccupiedBlockPositions(player)) {
            BlockState state = ClientAccess.mc().level.getBlockState(occupied);
            if (state.isAir() || BlockRaycastClassifier.IGNORE_LOW_RESISTANCE.test(occupied, state) == BlockRaycastOverride.IGNORE) {
               for (Vec3i offset : BlockerTargetOffsets.SURROUND.getOffsets()) {
                  positions.add(occupied.offset(offset));
               }
            }
         }
      }
      return positions;
   }

   private int getPlayerHeightInBlocks() {
      double height = ClientAccess.mc().player.getBbHeight();
      return (int)Math.ceil(height);
   }

   private boolean shouldSkipFlattenPosition(BlockPos position) {
      BlockPos placementPosition = ClientContext.worldStateManager.getUnconfirmedBreak();

      if (ClientContext.holeManager.intersectsHole(position)) {
         if (!this.phasedSetting.getValue() && !ClientAccess.mc().player.onGround()) {
            return true;
         }
      }

      if (PlayerStateUtils.isLocalLowProfile() && !this.phasedSetting.getValue()) {
         if (antiCheat == null || !antiCheat.is2b2tEnabled()) {
            return true;
         }
      }

      if (!position.equals(placementPosition)) {
         if (speedMine != null && speedMine.getExtraBreakTarget() != null) {
            ExtraBreakTarget miningAction = speedMine.getExtraBreakTarget();

            if (position.equals(miningAction.getPosition())) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private Comparator<BlockPos> getPlacementComparator() {
      double latency = ClientContext.movementSpeedTracker.getCurrentSpeed();

      Comparator<BlockPos> directionComparator;
      if (latency <= 10.0D) {
         Function<BlockPos, Float> playerYawKey = position -> {
            float playerYaw = ClientAccess.mc().player.getYRot();
            BlockPos targetPosition = position;
            float capturedYaw = playerYaw;

            return this.getPlacementPriority(capturedYaw, targetPosition);
         };
         directionComparator = Comparator.comparing(playerYawKey);
      } else {
         Function<BlockPos, Float> movementYawKey = position -> {
            float movementYaw = MovementPhysics.getMovementYaw();

            BlockPos targetPosition = position;
            float capturedYaw = movementYaw;

            return this.getYawPlacementCost(capturedYaw, targetPosition);
         };
         directionComparator = Comparator.comparing(movementYawKey);
      }

      Function<BlockPos, Boolean> pendingPlacementKey = candidate -> {
         WorldStateManager worldState = ClientContext.worldStateManager;

         BlockPos targetPosition = candidate;

         boolean pendingPlacement = worldState.hasPendingPlacement(targetPosition);
         return pendingPlacement;
      };
      Comparator<BlockPos> pendingPlacementComparator = Comparator.comparing(pendingPlacementKey);
      return pendingPlacementComparator.thenComparing(directionComparator);
   }

   public static boolean centerPlayer() {
      if (!ClientAccess.mc().player.onGround()) {
         return false;
      }

      if (ClientContext.holeManager.isInHole()) {
         return false;
      }

      if (WallsVelocityHandler.hasRaisedPlayerCollision()) {
         return false;
      }

      Vec3 originalPosition = ClientAccess.mc().player.position();
      Vec3 centerPosition = new Vec3(
         Math.floor(ClientAccess.mc().player.getX()) + 0.5D,
         ClientAccess.mc().player.getY(),
         Math.floor(ClientAccess.mc().player.getZ()) + 0.5D
      );
      Vec3 centerDelta = centerPosition.subtract(originalPosition);
      double distance = centerDelta.length();

      double baseMoveSpeed = MovementPhysics.getBaseMoveSpeed(false);

      double maximumStep = baseMoveSpeed + 0.02D;
      if (distance > maximumStep) {
         double stepFraction = maximumStep / distance;
         Vec3 remainingDelta = centerPosition.subtract(originalPosition);
         Vec3 stepDelta = remainingDelta.scale(stepFraction);
         centerPosition = originalPosition.add(stepDelta);
      }

      ClientAccess.mc().player.setPos(centerPosition);
      double movedDistance = originalPosition.distanceTo(centerPosition);

      return movedDistance <= 0.01D;
   }

   @Override
   protected void runPlacementCycle() {
      if (this.modeSetting.getValue().isSkid()) {
         this.resetPlacementCycleCounter();
         this.skidMode.onCycle();
         return;
      }

      if (!ClientAccess.mc().player.isPassenger()) {
         // Center before collecting positions: this handler runs earlier in the
         // tick than the old pre-tick centering, so the origin block, hitbox
         // collision checks and strict-direction faces are computed from the
         // position the blocks are actually placed at.
         if (!this.centered && this.centerSetting.getValue()) {
            this.centered = centerPlayer();
         }
         ElapsedTimer timer = ClientContext.serverStateManager.getTeleportAckTimer();

         this.recentPositionCorrection = !timer.hasElapsed(
            100L
         );
         if (this.recentPositionCorrection) {
            LocalPlayer heightPlayer = ClientAccess.mc().player;
            this.placementBaselineY = heightPlayer.getY();
         }

         try {
            if (this.fireworkSetting.getValue()) {
               MultiTaskModule multiTask = multiTaskModule;

               if (!multiTask.isItemUseRestricted()) {
                  Minecraft client = ClientAccess.mc();
                  Runnable processFireworks = () -> {
                     FeetPlaceFireworkSupport support = this.fireworkSupport;
                     Setting<Boolean> placementAirPlaceSettingSnapshot = this.placementAirPlaceSetting;

                     boolean airPlaceEnabled = placementAirPlaceSettingSnapshot.getValue();
                     Setting<Boolean> raytraceSetting = this.placementRaytraceSetting;

                     boolean raytraceEnabled = raytraceSetting.getValue();

                     support.processFireworks(airPlaceEnabled, raytraceEnabled);
                  };

                  client.execute(processFireworks);
               }
            }

            super.runPlacementCycle();
         } catch (Throwable placementFailure) {
            ClientAccess.logger.debug("FeetPlace placement cycle failed", placementFailure);
         }
      }
   }

   private List<BlockPos> collectPlacementPositions(List<Integer> visitedHashes, BlockPos anchor, int offsetY) {
      InventoryUtils.SwapSlot blockSlot = this.findPlacementSwapSlot();
      Block defaultPlacementBlock = Blocks.OBSIDIAN;

      BlockState placementState = defaultPlacementBlock.defaultBlockState();
      if (blockSlot.isFound()) {
         ItemStack placementStack = blockSlot.getStack();

         if (placementStack.getItem() instanceof BlockItem blockItem) {
            Block placementBlock = blockItem.getBlock();
            placementState = placementBlock.defaultBlockState();
         }
      }

      List<BlockPos> placements = new ArrayList<>();
      int anchorHashCode = anchor.hashCode();
      Integer anchorHash = anchorHashCode;
      visitedHashes.add(anchorHash);

      Iterator<Vec3> offsetIterator = this.getRelativePlacementOffsets(offsetY).iterator();

      while (offsetIterator.hasNext()) {
         Vec3 offset = offsetIterator.next();
         BlockPos blockOffset = BlockPos.containing(offset);
         BlockPos position = anchor.offset(blockOffset);

         if (this.flattenSetting.getValue()) {
            double flattenOffsetY = offset.y;

            if (flattenOffsetY == -1.0D) {
               if (this.shouldSkipFlattenPosition(position)) {
                  continue;
               }
            }
         }

         if (this.coverSetting.getValue()) {
            double coverOffsetY = offset.y();

            if (coverOffsetY == this.getPlayerHeightInBlocks()) {
               if (PlayerStateUtils.isLocalLowProfile()) {
                  if (!RotationManager.is2b2tMode()) {
                     continue;
                  }
               }
            }
         }

         BlockState collisionState = placementState;
         ClientLevel collisionLevel = ClientAccess.mc().level;
         BlockPos collisionOrigin = BlockPos.ZERO;
         VoxelShape collisionShape = collisionState.getCollisionShape(collisionLevel, collisionOrigin);
         AABB workingBounds;
         if (collisionShape.isEmpty()) {
            workingBounds = new AABB(position);
         } else {
            workingBounds = collisionShape.bounds();
            workingBounds = BoundingBoxUtils.placeAtBlock(workingBounds, position);
         }

         AABB placementBounds = workingBounds;

         this.breakInstantlyMineableBlock(position);

         BlockState positionState = ClientAccess.mc().level.getBlockState(position);
         boolean occupied = !positionState.canBeReplaced();

         if (ClientContext.worldStateManager.hasActiveGlassUpdate(position)) {
            occupied = false;
         }

         if (occupied) {
            workingBounds = ClientAccess.mc().player.getBoundingBox();
            AABB positionBounds = new AABB(position);

            if (!BoundingBoxUtils.hasVolumeOverlap(workingBounds, positionBounds)) {
               continue;
            }
         }

         ClientLevel entityLevel = ClientAccess.mc().level;
         Class<LivingEntity> entityType = LivingEntity.class;
         Predicate<LivingEntity> blocksPlacement = entity -> {
            if (entity != ClientAccess.mc().player) {
               LivingEntity candidateEntity = entity;

               AABB entityBounds = candidateEntity.getBoundingBox();
               if (!BoundingBoxUtils.hasVolumeOverlap(placementBounds, entityBounds)) {
                  return false;
               }
            }

            return true;
         };
         List<LivingEntity> blockingEntities = entityLevel.getEntitiesOfClass(entityType, placementBounds, blocksPlacement);
         if (!blockingEntities.isEmpty()) {
            int positionHashCode = position.hashCode();
            Integer positionHash = positionHashCode;
            if (!visitedHashes.contains(positionHash) && offset.y == offsetY) {
               placements.addAll(this.collectPlacementPositions(visitedHashes, position, offsetY));
               continue;
            }
         }

         if (!occupied) {
            boolean strictDirection = BlockInteractionUtils.isStrictDirectionEnabled();
            Direction placementFace = BlockInteractionUtils.findSupportDirection(position, strictDirection);
            if (placementFace == null) {
               Setting<Boolean> placementAirPlaceSettingSnapshot = this.placementAirPlaceSetting;

               if (!placementAirPlaceSettingSnapshot.getValue()) {
                  boolean strictSupportDirection = BlockInteractionUtils.isStrictDirectionEnabled();

                  BlockPos supportPosition = BlockInteractionUtils.findSupportPosition(
                     position, 2, true, strictSupportDirection
                  );
                  if (supportPosition != null) {
                     placements.add(supportPosition);
                  }
               }
            }

            placements.add(position);
         }
      }

      return placements;
   }

   @Override
   protected void sortPlacementPositions(List positions) {


      positions.sort(this.getPlacementComparator());
   }

   private List<Vec3> getRelativePlacementOffsets(int offsetY) {
      List<Vec3> offsets = new ArrayList<>(List.of(
         new Vec3(-1.0D, offsetY, 0.0),
         new Vec3(1.0D, offsetY, 0.0),
         new Vec3(0.0, offsetY, 1.0D),
         new Vec3(0.0, offsetY, -1.0D)
      ));

      if (this.nearbyCrystalCount > 3) {
         if (this.smartFaceSetting.getValue()) {
            Stream<Vec3> offsetStream = offsets.stream();
            Function<Vec3, Vec3> raiseOffset = offset -> {
               return offset.add(0.0D, 1.0D, 0.0D);
            };
            Stream<Vec3> raisedOffsetStream = offsetStream.map(raiseOffset);
            List<Vec3> raisedOffsets = raisedOffsetStream.toList();
            offsets.addAll(raisedOffsets);
         }
      }

      if (this.faceSetting.getValue()) {
         // Face: also surround the player's head level, which is where crystal
         // explosions land when the attacker aims at the upper body.
         for (Vec3 faceOffset : List.of(
            new Vec3(-1.0D, offsetY + 1.0D, 0.0D),
            new Vec3(1.0D, offsetY + 1.0D, 0.0D),
            new Vec3(0.0D, offsetY + 1.0D, 1.0D),
            new Vec3(0.0D, offsetY + 1.0D, -1.0D)
         )) {
            if (!offsets.contains(faceOffset)) {
               offsets.add(faceOffset);
            }
         }
      }

      if (this.flattenSetting.getValue()) {
         Vec3 flattenOffset = new Vec3(0.0, offsetY - 1, 0.0);
         offsets.add(flattenOffset);
      }

      if (this.coverSetting.getValue()) {
         Vec3 coverOffset = new Vec3(0.0, offsetY + this.getPlayerHeightInBlocks(), 0.0);
         offsets.add(coverOffset);
      }

      return offsets;
   }

   private float getPlacementPriority(float yaw, BlockPos position) {
      int positionY = position.getY();

      BlockPos playerBlockPosition = PlayerStateUtils.getLocalRoundedBlockPosition();
      if (positionY == playerBlockPosition.getY()) {
         LocalPlayer player = ClientAccess.mc().player;

         if (this.hasNontrivialSurroundCollision(player)) {
            BlockPos distanceOrigin = PlayerStateUtils.getLocalRoundedBlockPosition();
            double targetX = position.getX();
            double targetY = position.getY();
            double targetZ = position.getZ();
            return (float)distanceOrigin.distToLowCornerSqr(targetX, targetY, targetZ);
         }
      }

      float capturedYaw = yaw;
      return this.getYawPlacementCost(capturedYaw, position);
   }

   @EventHandler
   private void runSequentialPlacement(BlockUpdateAppliedEvent event) {
      if (this.modeSetting.getValue().isSkid()) {
         return;
      }
      if (this.sequentialSetting.getValue() != SequentialMode.NONE
         && (this.sequentialSetting.getValue() == SequentialMode.STRONG || !this.sequentialPlacementComplete)) {
         this.runPlacementCycle();

         this.sequentialPlacementComplete = this.hasPlacedThisCycle();
      }
   }

   @EventHandler
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent event) {
      this.sequentialPlacementComplete = false;
      if (this.crystalCountTimer.hasElapsed(1000L)) {
         if (!this.isWorldUnavailable()) {
            this.nearbyCrystalCount = 0;
            this.countNearbyCrystals();
         }
         this.crystalCountTimer.reset();
      }
   }

   @Override
   public List getPlacementPositions() {
      if (this.isWorldUnavailable()) {
         return Collections.emptyList();
      }
      if (this.modeSetting.getValue().isSkid()) {
         return Collections.emptyList();
      }

      Boolean fireworkValue = this.fireworkSetting.getValue();
      Set<BlockPos> trackedPositions;
      if (fireworkValue) {
         trackedPositions = EntityUtils.getFireworkPositions();
      } else {
         trackedPositions = Collections.emptySet();
      }

      Set<BlockPos> fireworkPositions = trackedPositions;
      List<Integer> visitedHashes = new ArrayList<>();

      BlockPos placementOrigin = this.getPlacementOrigin();
      List<BlockPos> positions = this.collectPlacementPositions(visitedHashes, placementOrigin, 0);
      Set<BlockPos> enemyPositions = this.blockIgnoreSetting.getValue() == BlockIgnoreMode.ENEMY
         || this.blockIgnoreSetting.getValue() == BlockIgnoreMode.BOTH ? this.collectEnemyPositions() : Collections.emptySet();
      Predicate<BlockPos> discardPosition = position -> {
         if (!this.isIgnoredBlockPosition(position, enemyPositions)) {
            if (this.fireworkSetting.getValue()) {
               if (this.fireworkSupport.isTrackedFireworkPosition(fireworkPositions, position)) {
                  return true;
               }
            }

            return false;
         } else {
            return true;
         }
      };
      positions.removeIf(discardPosition);
      return positions;
   }

   @EventHandler
   private void observeSurroundPackets(
      PacketEvent.Receive event
   ) {
      if (this.isWorldUnavailable()) {
         return;
      }
      if (this.modeSetting.getValue().isSkid()) {
         this.skidMode.onPacketReceive(event.getPacket());
         return;
      }
      if (event.getPacket() instanceof ClientboundPlayerPositionPacket positionPacket) {
         // Receive handlers run on the netty thread; the live player position
         // must be read on the client thread (same pattern as the crystal
         // spawn handler below).
         PositionMoveRotation packetChange = positionPacket.change();
         Vec3 packetPosition = packetChange.position();
         Minecraft client = ClientAccess.mc();
         Runnable updateBaseline = () -> {
            LocalPlayer localPlayer = ClientAccess.mc().player;
            if (localPlayer == null) {
               return;
            }
            if (localPlayer.position().distanceToSqr(packetPosition) > 9.0D) {
               this.placementBaselineY = packetPosition.y;

               ElapsedTimer correctionTimer = ClientContext.serverStateManager.getTeleportAckTimer();

               correctionTimer.reset();
            }
         };
         client.execute(updateBaseline);
      }
      if (event.getPacket() instanceof ClientboundAddEntityPacket entityPacket) {
         if (entityPacket.getType() == EntityType.END_CRYSTAL) {
            if (this.smartFaceSetting.getValue()) {
               double spawnX = entityPacket.getX();
               double spawnY = entityPacket.getY();
               double spawnZ = entityPacket.getZ();
               BlockPos crystalPosition = BlockPos.containing(spawnX, spawnY, spawnZ);
               Minecraft client = ClientAccess.mc();
               Runnable countSpawnedCrystal = () -> {
                   // Deferred to the client thread; the player may be gone by then.
                   LocalPlayer localPlayer = ClientAccess.mc().player;
                   if (localPlayer == null) {
                      return;
                   }
                   Set<BlockPos> spawnSurroundPositions = PlayerStateUtils.getSurroundPositions(localPlayer);
                  BlockPos crystalBase = crystalPosition.below();
                  if (spawnSurroundPositions.contains(crystalBase)) {
                     this.nearbyCrystalCount++;
                  }
               };

               client.execute(countSpawnedCrystal);
            }
         }
      }

      if (this.fireworkSetting.getValue()) {
         this.fireworkSupport.observeSpawnPacket(event);
      }
   }

   private float getYawPlacementCost(float yaw, BlockPos position) {
      Vec3 targetCenter = position.getCenter();

      float targetYaw = RotationManager.getRotationsToPosition(targetCenter)[0];

      float yawDifference = Mth.degreesDifferenceAbs(yaw, targetYaw);
      float height = position.getY();

      return yawDifference + height * 0.001F;
   }

   private boolean hasNontrivialSurroundCollision(LivingEntity entity) {
      Set<BlockPos> occupiedPositions = PlayerStateUtils.getOccupiedBlockPositions(entity);
      Iterator<BlockPos> positions = occupiedPositions.iterator();

      while (positions.hasNext()) {
         BlockPos position = positions.next();

         BlockState blockState = ClientAccess.mc().level.getBlockState(position);
         ClientLevel collisionLevel = ClientAccess.mc().level;
         BlockPos collisionOrigin = BlockPos.ZERO;
         VoxelShape shape = blockState.getCollisionShape(collisionLevel, collisionOrigin);
         if (!shape.isEmpty()) {
            AABB bounds = shape.bounds();

            if (!BoundingBoxUtils.hasUnitDimensions(bounds)) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   protected boolean shouldHandleCrystalSpawn() {
      if (RotationManager.isMovementSyncEnabled()) {
         return this.instantSetting.getValue();
      } else {
         return ClientContext.crystalInteractionManager.isInstantAttackEnabled();
      }
   }

   public static void bindReferencedModules(ModuleRegistry modules) {
      antiCheat = (AntiCheatModule)modules.getModule(
         AntiCheatModule.class
      );
      speedMine = (SpeedMineModule)modules.getModule(
         SpeedMineModule.class
      );
   }

   public FeetPlaceModule() {
      super("FeetPlace", "Surrounds your feet with obby.", ModuleCategory.COMBAT, new String[]{"surround"});

      this.fireworkSetting = this.add(new BooleanSetting("Firework", false));
      this.sequentialSetting = this.add(new EnumSetting<>("Sequential", SequentialMode.NONE));
      this.centerSetting = this.add(new BooleanSetting("Center", true));
      this.flattenSetting = this.add(new BooleanSetting("Flatten", true));
      this.coverSetting = this.add(new BooleanSetting("Cover", false));
      this.faceSetting = this.add(new BooleanSetting("Face", false));
      this.smartFaceSetting = this.add(new BooleanSetting("SmartFace", false));
      this.blockIgnoreSetting = this.add(new EnumSetting<>("BlockIgnore", BlockIgnoreMode.NONE));
      this.onlyObbySetting = this.add(new BooleanSetting("OnlyObby", false));
      this.instantSetting = this.add(new BooleanSetting("Instant", false));
      this.phasedSetting = this.add(new BooleanSetting("Phased", false));
      this.modeSetting = this.add(new EnumSetting<>("Mode", FeetPlaceModeChoice.NORMAL));
      this.skidRangeSetting = this.add(new NumberSetting<>("SkidRange", 4.0F, 0.0F, 6.0F, this::isSkidMode));
      this.skidExtendSetting = this.add(new BooleanSetting("SkidExtend", true, this::isSkidMode));
      this.skidHeadSetting = this.add(new BooleanSetting("SkidHead", false, this::isSkidMode));
      this.skidMineExtendSetting = this.add(new BooleanSetting("SkidMineExtend", false, this::isSkidMode));
      this.skidMineProtectSetting = this.add(new BooleanSetting("SkidMineProtect", false, this::isSkidMode));
      this.skidMineThresholdSetting = this.add(new NumberSetting<>("SkidMineThreshold", 50.0F, 0.0F, 100.0F, this::isSkidMineThreshold));
      this.skidSupportSetting = this.add(new BooleanSetting("SkidSupport", false, this::isSkidMode));
      this.skidTimingSetting = this.add(new EnumSetting<>("SkidTiming", SkidTiming.VANILLA, this::isSkidMode));
      this.skidPreExplosionSetting = this.add(new BooleanSetting("SkidPreExplosion", false, this::isSkidPrePlace));
      this.skidPreTickSetting = this.add(new BooleanSetting("SkidPrePlaceTick", false, this::isSkidPrePlace));
      this.skidMode = new FeetPlaceSkidMode(this);
      this.fireworkSupport = new FeetPlaceFireworkSupport();
      this.crystalCountTimer = new ElapsedTimer();

      this.setDisableOnRespawn(true);
   }

   private boolean isSkidMode(Object ignored) {
      return this.modeSetting.getValue().isSkid();
   }

   private boolean isSkidMineThreshold(Object ignored) {
      return this.modeSetting.getValue().isSkid() && this.skidMineProtectSetting.getValue();
   }

   private boolean isSkidPrePlace(Object ignored) {
      return this.modeSetting.getValue().isSkid()
         && this.skidTimingSetting.getValue() == SkidTiming.SEQUENTIAL;
   }

   boolean skidAttack() {
      return this.placementAttackSetting.getValue();
   }

   int skidBatchSize() {
      return this.placementBptSetting.getValue();
   }

   int skidDelay() {
      return this.placementDelaySetting.getValue();
   }

   InventoryUtils.SwapSlot skidBlockSlot() {
      return this.findPlacementSwapSlot();
   }

   void skidPlace(List<BlockPos> positions) {
      // Packet-driven skid placements (pre-explosion, pre-tick, mine protect)
      // run outside the rotation tick, where the batch limit is 1. Without a
      // reset the counter from the last cycle is already at or above that
      // limit, so every single placement was silently skipped.
      this.resetPlacementCycleCounter();
      this.placePositions(positions);
   }

   boolean skidMultitaskPaused() {
      return multiTaskModule != null && multiTaskModule.shouldPauseModule(this);
   }

   BlockPos skidSpeedMinePos() {
      if (speedMine == null || !speedMine.isToggled()) {
         return null;
      }
      BlockPos mining = speedMine.getMiningPos();
      return mining != null ? mining : speedMine.getRebreakPos();
   }

   enum SkidTiming implements NamedEntry {
      VANILLA("Vanilla"), SEQUENTIAL("Sequential");

      private final String displayName;

      SkidTiming(String displayName) {
         this.displayName = displayName;
      }

      @Override
      public String getName() {
         return this.displayName;
      }
   }

   private enum BlockIgnoreMode implements NamedEntry {
      NONE("None"), MINING("Mining"), ENEMY("Enemy"), BOTH("Both");

      private final String displayName;

      BlockIgnoreMode(String displayName) {
         this.displayName = displayName;
      }

      @Override
      public String getName() {
         return this.displayName;
      }
   }

   private enum SequentialMode implements NamedEntry {
      NONE("None"),
      STRICT("Strict"),
      STRONG("Strong");

      private final String displayName;

      SequentialMode(String displayName) {
         this.displayName = displayName;
      }

      @Override
      public String getName() {
         return this.displayName;
      }
   }
}
