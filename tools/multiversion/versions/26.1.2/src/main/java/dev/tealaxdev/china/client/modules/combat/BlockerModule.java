package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.utils.world.BlockBreakTracker;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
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
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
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
      if (!this.fishSetting.getValue() || ClientAccess.cnclientMinecraft.player == null) {
         return false;
      }

      AABB playerBounds = ClientAccess.cnclientMinecraft.player.getBoundingBox();

      double playerY = ClientAccess.cnclientMinecraft.player.getY();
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

   private List<BlockPos> getCevPositions() {
      ArrayList<BlockPos> positions = new ArrayList<>();
      if (ClientAccess.cnclientMinecraft.player == null) {
         return positions;
      }

      for (BlockPos occupiedPosition : PlayerStateUtils.getOccupiedBlockPositions(ClientAccess.cnclientMinecraft.player)) {
         positions.add(occupiedPosition.above(2));
         positions.add(occupiedPosition.above(3));
      }

      if (this.extendedSetting.getValue()) {
         for (BlockPos surroundPosition : PlayerStateUtils.getSurroundPositions(ClientAccess.cnclientMinecraft.player)) {
            positions.add(surroundPosition.above());
         }
      }

      return positions;
   }

   private List<BlockPos> getTargetOffsets() {
      ArrayList<BlockPos> offsets = new ArrayList<>();
      if (ClientAccess.cnclientMinecraft.player == null) {
         return offsets;
      }

      if (this.surroundSetting.getValue()) {
         offsets.addAll(PlayerStateUtils.getSurroundPositions(ClientAccess.cnclientMinecraft.player));
      }

      if (this.cevSetting.getValue()) {
         offsets.addAll(this.getCevPositions());
      }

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
      if (this.isWorldUnavailable() || ClientAccess.cnclientMinecraft.player == null) {
         return Collections.emptyList();
      }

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
            Iterator<BlockPos> belowSurroundIterator = PlayerStateUtils.getSurroundPositions(ClientAccess.cnclientMinecraft.player).iterator();

            while (belowSurroundIterator.hasNext()) {
               BlockPos belowSurroundPosition = belowSurroundIterator.next();
               BlockPos belowSidePosition = belowSurroundPosition.below();
               if (!placements.contains(belowSidePosition)) {
                  placements.add(belowSidePosition);
               }
            }
         }
      }

      Iterator<BlockPos> targetIterator = triggeredTargets.iterator();
      BlockPos localBlockPosition = BlockPos.containing((Position)ClientAccess.cnclientMinecraft.player.position());

      while (targetIterator.hasNext()) {
         BlockPos triggeredTarget = targetIterator.next();

         // In DESTROY mode the broken block is already gone; replacing it directly
         // takes highest priority.
         if (this.modeSetting.getValue() == BlockerModeChoice.DESTROY) {
            if (!placements.contains(triggeredTarget)) {
               placements.add(triggeredTarget);
            }
         }

         BlockerTargetOffsets surroundPattern = BlockerTargetOffsets.SURROUND;

         if (triggeredTarget.getY() == localBlockPosition.getY()) {
            Iterator<Vec3i> surroundIterator = surroundPattern.getOffsets().iterator();

            while (surroundIterator.hasNext()) {
               Vec3i surroundOffset = surroundIterator.next();

               if (this.cornersSetting.getValue()) {
                  BlockPos cornerPos = triggeredTarget.offset(surroundOffset);
                  if (!cornerPos.equals(localBlockPosition) && !placements.contains(cornerPos)) {
                     placements.add(cornerPos);
                  }
               } else {
                  if (triggeredTarget.subtract(localBlockPosition).equals(surroundOffset)) {
                     BlockPos backPos = triggeredTarget.offset(surroundOffset);
                     if (!placements.contains(backPos)) {
                        placements.add(backPos);
                     }
                     break;
                  }
               }
            }
         }

         double targetY = triggeredTarget.getY();

         if (targetY == localBlockPosition.getY() + 3.0D) {
            BlockPos below = triggeredTarget.below();
            if (!placements.contains(below)) {
               placements.add(below);
            }
         } else if (targetY == localBlockPosition.getY() + 2.0D) {
            BlockPos above = triggeredTarget.above();
            if (!placements.contains(above)) {
               placements.add(above);
            }
         } else {
            if (this.faceSetting.getValue()) {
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
            }
         }
      }

      return placements;
   }

   @Override
   protected boolean shouldAttackCrystalAt(BlockPos position) {
      return this.cevSetting.getValue() && this.getCevPositions().contains(position);
   }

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
            throw new IllegalStateException("unexpected");
      }
   }

   @EventHandler
   private void onInboundBlockUpdates(
      PacketEvent.Receive event
   ) {
      Packet packet = event.getPacket();

      if (BlockUpdateBatch.isSupportedPacket(packet)) {
         BlockUpdateBatch blockUpdates = new BlockUpdateBatch(event.getPacket());
         Iterator<BlockUpdateBatch.Update> updatesIterator = blockUpdates.iterator();
         SpeedMineModule sm = getSpeedMineModule();
         BlockPos miningPosition = sm == null ? null : sm.getMiningPos();

         while (updatesIterator.hasNext()) {
            BlockUpdateBatch.Update update = updatesIterator.next();

            BlockState updatedStateSnapshot = update.state();
            if (!updatedStateSnapshot.isAir()) {
               continue;
            }

            if (miningPosition != null) {
               if (miningPosition.equals(update.position())) {
                  continue;
               }
            }

            synchronized (this.destroyedPositionExpiries) {
               Map<BlockPos, Long> expiryMap = this.destroyedPositionExpiries;
               BlockPos updatedPosition = update.position();
               long now = System.currentTimeMillis();

               long expiry = now + 350L;
               expiryMap.put(updatedPosition, expiry);
            }
         }
      }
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
