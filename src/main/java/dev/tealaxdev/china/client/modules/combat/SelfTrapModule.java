/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SelfTrapModule extends AutoTrapModule {
   private static final double PHASE_BOUNDS_EPSILON = 1.0E-4D;
   private static final Direction[] HORIZONTAL_DIRECTIONS = {
      Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
   };

   private Setting<Boolean> onlyHoleSetting;
   private Setting<Boolean> onlyStandingSetting;
   private Setting<Boolean> smartSetting;
   protected Setting<Boolean> phasedSetting;
   protected Setting<Float> enemyRangeSetting;

   @Override
   public String getInfo() {
      if (this.phasedSetting != null && this.phasedSetting.getValue() && this.isLocalPhased()) {
         return "Phased";
      }

      return null;
   }

   private void initializeSelfTrapSettings() {
      BooleanSetting onlyHoleEditor = new BooleanSetting("OnlyHole", false);
      this.onlyHoleSetting = this.add(onlyHoleEditor);

      BooleanSetting onlyStandingEditor = new BooleanSetting("OnlyStanding", false);
      this.onlyStandingSetting = this.add(onlyStandingEditor);

      BooleanSetting smartEditor = new BooleanSetting("Smart", false);
      BooleanSetting phasedEditor = new BooleanSetting("Phased", false);
      this.phasedSetting = this.add(phasedEditor);
      Setting<Boolean> smartDependency = smartEditor.markVisibilityDependency();
      this.smartSetting = this.add(smartDependency);

      NumberSetting<Float> enemyRange = new NumberSetting<>(
         "EnemyRange",
         3.0F,
         1.0F,
         6.0F, unused -> this.smartSetting.isExpanded()
      );
      NumberSetting<Float> enemyRangeWithUnit = enemyRange.withUnit("m");
      this.enemyRangeSetting = this.add(enemyRangeWithUnit);
   }

   @Override
   protected boolean shouldPlaceBelow() {
      return false;
   }

   private Entity findNearestEnemy() {
      Iterable<Entity> entities = ClientAccess.cnclientMinecraft.level.entitiesForRendering();
      Spliterator<Entity> entitySpliterator = entities.spliterator();
      Stream<Entity> candidateStream = StreamSupport.stream(entitySpliterator, false).filter(candidate -> {
         if (candidate == ClientAccess.cnclientMinecraft.player) {
            return false;
         }

         float candidateDistance = ClientAccess.cnclientMinecraft.player.distanceTo(candidate);
         if (!(candidateDistance <= this.enemyRangeSetting.getValue() && candidate instanceof Player)) {
            return false;
         }
         SocialRegistry friends = ClientContext.socialRegistry;
         Component candidateName = candidate.getName();
         String name = candidateName.getString();

         return !friends.isFriendName(name) && candidate.isAlive();
      });
      LocalPlayer distancePlayer = ClientAccess.cnclientMinecraft.player;
      Comparator<Entity> nearestFirst = Comparator.comparing(distancePlayer::distanceToSqr);
      Optional<Entity> enemy = candidateStream.min(nearestFirst);
      return enemy.orElse(null);
   }

   private boolean shouldSkipUnsupportedPlacement(BlockPos blockPos) {
      boolean attackCheckFlag = true;

      if (!BlockInteractionUtils.canPlaceAt(blockPos, true, attackCheckFlag)) {
         return true;
      }

      Setting<Boolean> airPlaceSettingRef = this.placementAirPlaceSetting;

      if (airPlaceSettingRef.getValue()) {
         return false;
      }

      boolean strictDirectionSnapshot = BlockInteractionUtils.isStrictDirectionEnabled();
      Setting<Boolean> raytraceSettingRef = this.placementRaytraceSetting;

      boolean raytrace = raytraceSettingRef.getValue();
      return BlockInteractionUtils.findSupportDirection(blockPos, strictDirectionSnapshot, raytrace) == null;
   }

   @Override
   protected Player selectTarget() {
      return ClientAccess.cnclientMinecraft.player;
   }

   private boolean isLocalPhased() {
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      ClientLevel level = ClientAccess.cnclientMinecraft.level;
      if (player == null || level == null || player.isSpectator() || !player.isAlive() || player.isFallFlying()) {
         return false;
      }

      if (PlayerStateUtils.isLocalLowProfile()) {
         return true;
      }

      AABB bounds = player.getBoundingBox();
      return BlockPos.betweenClosedStream(bounds).anyMatch(position -> {
         BlockState state = level.getBlockState(position);
         VoxelShape shape = state.getCollisionShape(level, position);
         return !shape.isEmpty() && shape.bounds().move(position).intersects(bounds);
      });
   }

   private void addPhasedTrapPosition(
      List<BlockPos> positions,
      Set<BlockPos> occupiedPositions,
      AABB playerBounds,
      BlockPos candidate,
      boolean strictDirection,
      boolean airPlace
   ) {
      if (occupiedPositions.contains(candidate) || positions.contains(candidate)) {
         return;
      }
      if (BoundingBoxUtils.hasVolumeOverlap(new AABB(candidate), playerBounds)) {
         return;
      }
      if (WorldUtils.isPlacementOccupied(candidate)) {
         return;
      }

      // Anchor the trap on the block the player's body actually occupies instead
      // of the floored feet position. A phased player is often sunk half a block
      // into terrain, which made the old head/side offsets land inside their own
      // hitbox and every placement was rejected.
      if (!airPlace && this.findSupportDirection(candidate, strictDirection, positions) == null) {
         BlockPos supportNeighbor = this.findSupportNeighbor(candidate, positions);
         if (supportNeighbor != null
            && !positions.contains(supportNeighbor)
            && !WorldUtils.isPlacementOccupied(supportNeighbor)
            && !BoundingBoxUtils.hasVolumeOverlap(new AABB(supportNeighbor), playerBounds)) {
            positions.add(supportNeighbor);
         }
      }

      positions.add(candidate);
   }

   private List<BlockPos> collectPhasedTrapPositions() {
      ArrayList<BlockPos> positions = new ArrayList<>();
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (player == null) {
         return positions;
      }

      AABB bounds = player.getBoundingBox().deflate(PHASE_BOUNDS_EPSILON);
      int minX = Mth.floor(bounds.minX);
      int maxX = Mth.floor(bounds.maxX);
      int minY = Mth.floor(bounds.minY);
      int maxY = Mth.floor(bounds.maxY);
      int minZ = Mth.floor(bounds.minZ);
      int maxZ = Mth.floor(bounds.maxZ);

      Set<BlockPos> occupiedPositions = new HashSet<>();
      for (int y = minY; y <= maxY; y++) {
         for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
               occupiedPositions.add(new BlockPos(x, y, z));
            }
         }
      }

      boolean strictDirection = BlockInteractionUtils.isStrictDirectionEnabled();
      boolean airPlace = this.placementAirPlaceSetting.getValue();

      if (this.headSetting.getValue()) {
         for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
               BlockPos topCover = new BlockPos(x, maxY + 1, z);
               this.addPhasedTrapPosition(positions, occupiedPositions, bounds, topCover, strictDirection, airPlace);
            }
         }
      }

      // Head=true + Face=false is the "head only" mode: AutoTrap ignores the
      // remaining body offsets in that mode, so the phased collector does too.
      if (this.isHeadOnly()) {
         return positions;
      }

      if (this.antiStepSetting.getValue()) {
         for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
               BlockPos antiStepCover = new BlockPos(x, maxY + 2, z);
               this.addPhasedTrapPosition(positions, occupiedPositions, bounds, antiStepCover, strictDirection, airPlace);
            }
         }
      }

      if (this.faceSetting.getValue()) {
         int faceMinY = Math.min(minY + 1, maxY);
         for (int y = faceMinY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
               for (int z = minZ; z <= maxZ; z++) {
                  BlockPos bodyPosition = new BlockPos(x, y, z);
                  for (Direction direction : HORIZONTAL_DIRECTIONS) {
                     this.addPhasedTrapPosition(
                        positions, occupiedPositions, bounds, bodyPosition.relative(direction), strictDirection, airPlace
                     );
                  }
               }
            }
         }
      }

      if (this.legsSetting.getValue()) {
         for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
               BlockPos feetPosition = new BlockPos(x, minY, z);
               for (Direction direction : HORIZONTAL_DIRECTIONS) {
                  this.addPhasedTrapPosition(
                     positions, occupiedPositions, bounds, feetPosition.relative(direction), strictDirection, airPlace
                  );
               }
            }
         }
      }

      return positions;
   }

   @Override
   public List getPlacementPositions() {
      boolean phasedMode = this.phasedSetting.getValue() && this.isLocalPhased();
      List placements = super.getPlacementPositions();

      if (phasedMode) {
         placements = this.collectPhasedTrapPositions();
      }
      placements = new ArrayList(placements);

      placements.removeIf((java.util.function.Predicate<net.minecraft.core.BlockPos>)this::shouldSkipUnsupportedPlacement);

      if (!phasedMode && this.onlyStandingSetting.getValue() && PlayerStateUtils.isLocalHeightBelowOne()) {
         return Collections.emptyList();
      }
      if (this.smartSetting.getValue()) {
         if (this.findNearestEnemy() == null) {
            return Collections.emptyList();
         }
      }
      if (!phasedMode && this.onlyHoleSetting.getValue()) {
         if (!ClientContext.holeManager.isInHole()) {
            return Collections.emptyList();
         }
      }
      return placements;
   }

   public SelfTrapModule() {
      super("SelfTrap", "Covers you with blocks.", ModuleCategory.COMBAT);

      this.setDisableOnRespawn(true);

      this.initializeSelfTrapSettings();
      Setting<Float> range = this.rangeSetting;
      this.unregister(range);
      this.unregister(this.ignoreNakedsSetting);
      this.unregister(this.ignoreCrawlSetting);
      this.unregister(this.onlyPhasedSetting);
      this.unregister(this.logoutsSetting);
      this.unregister(this.belowSetting);
   }
}
