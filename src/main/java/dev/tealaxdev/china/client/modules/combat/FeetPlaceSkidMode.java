package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * SKID FeetPlace mode. Replaces the normal placement cycle with the SKID
 * surround algorithm: builds the surround from the player hitbox, places in Y
 * order, can add support blocks and react to break and crystal packets.
 */
final class FeetPlaceSkidMode {
   private final FeetPlaceModule owner;
   private final List<BlockPos> surround = new ArrayList<>();
   private final List<BlockPos> placements = new ArrayList<>();
   private final Map<BlockPos, Long> packets = new HashMap<>();
   private final Map<Integer, long[]> mineProgress = new HashMap<>();
   private final Map<BlockPos, Long> mineProtectCooldown = new HashMap<>();

   FeetPlaceSkidMode(FeetPlaceModule owner) {
      this.owner = owner;
   }

   void reset() {
      this.surround.clear();
      this.placements.clear();
      this.packets.clear();
      this.mineProgress.clear();
      this.mineProtectCooldown.clear();
   }

   void onCycle() {
      LocalPlayer player = ClientAccess.mc().player;
      ClientLevel level = ClientAccess.mc().level;
      if (player == null || level == null || this.owner.isWorldUnavailable()) {
         return;
      }

      if (this.owner.skidMultitaskPaused()) {
         this.surround.clear();
         this.placements.clear();
         return;
      }

      InventoryUtils.SwapSlot blockSlot = this.owner.skidBlockSlot();
      if (!blockSlot.isFound()) {
         this.surround.clear();
         this.placements.clear();
         return;
      }

      this.surround.clear();
      this.surround.addAll(this.getSurround(player));
      if (this.surround.isEmpty()) {
         return;
      }

      if (this.owner.skidAttack()) {
         this.attackBlockingCrystals(this.surround);
      }

      this.placements.clear();
      this.placements.addAll(this.getPlacementsFromSurround(this.surround));
      if (this.placements.isEmpty()) {
         return;
      }

      if (this.owner.skidSupportSetting.getValue()) {
         List<BlockPos> supportBlocks = new ArrayList<>();
         for (BlockPos block : this.placements) {
            if (this.isAirPlace(block) && level.getBlockState(block).canBeReplaced()) {
               BlockPos below = block.below();
               if (!this.placements.contains(below) && !supportBlocks.contains(below)
                  && level.getBlockState(below).canBeReplaced()) {
                  supportBlocks.add(below);
               }
            }
         }
         this.placements.addAll(0, supportBlocks);
      }

      this.placements.sort(java.util.Comparator.comparingInt(Vec3i::getY));
      int limit = Math.min(this.owner.skidBatchSize(), this.placements.size());
      if (limit <= 0) {
         return;
      }
      List<BlockPos> batch = new ArrayList<>(this.placements.subList(0, limit));
      long now = System.currentTimeMillis();
      for (BlockPos pos : batch) {
         this.packets.put(pos, now);
      }
      this.owner.skidPlace(batch);
   }

   private List<BlockPos> getSurround(LocalPlayer player) {
      List<BlockPos> surroundBlocks = this.getSurroundNoDown(player);
      List<BlockPos> playerBlocks = this.getPlayerBlocks(player);
      BlockPos playerBlockPos = PlayerStateUtils.getRoundedBlockPosition(player);
      for (BlockPos playerPos : playerBlocks) {
         if (playerPos.equals(playerBlockPos)) {
            continue;
         }
         surroundBlocks.add(playerPos.below());
      }

      if (this.owner.skidMineExtendSetting.getValue()) {
         for (BlockPos surroundPos : new ArrayList<>(surroundBlocks)) {
            if (this.breakProgress(surroundPos) < 0.7F) {
               continue;
            }
            for (Direction direction : Direction.values()) {
               if (direction == Direction.DOWN) {
                  continue;
               }
               BlockPos blockerPos = surroundPos.relative(direction);
               if (playerBlocks.contains(blockerPos)) {
                  continue;
               }
               BlockPos enemyMining = this.owner.skidSpeedMinePos();
               if (enemyMining != null && enemyMining.equals(blockerPos)) {
                  continue;
               }
               surroundBlocks.add(blockerPos);
            }
         }
      }

      if (this.owner.skidHeadSetting.getValue()) {
         surroundBlocks.add(playerBlockPos.above(2));
      }

      return surroundBlocks;
   }

   private float breakProgress(BlockPos position) {
      if (dev.tealaxdev.china.client.ClientContext.blockBreakTracker == null) {
         return 0.0F;
      }
      return dev.tealaxdev.china.client.ClientContext.blockBreakTracker.getBreakProgress(position);
   }

   private List<BlockPos> getSurroundNoDown(LocalPlayer player) {
      List<BlockPos> surroundBlocks = new ArrayList<>();
      List<BlockPos> playerBlocks = this.getPlayerBlocks(player);
      for (BlockPos pos : playerBlocks) {
         for (Direction dir : Direction.values()) {
            if (!dir.getAxis().isHorizontal()) {
               continue;
            }
            BlockPos neighbor = pos.relative(dir);
            if (surroundBlocks.contains(neighbor) || playerBlocks.contains(neighbor)) {
               continue;
            }
            surroundBlocks.add(neighbor);
         }
      }
      return surroundBlocks;
   }

   private List<BlockPos> getPlayerBlocks(LocalPlayer player) {
      List<BlockPos> blocks = new ArrayList<>();
      if (this.owner.skidExtendSetting.getValue()) {
         AABB box = player.getBoundingBox();
         int minX = (int)Math.floor(box.minX + 1.0E-7);
         int minY = (int)Math.floor(box.minY + 1.0E-7);
         int minZ = (int)Math.floor(box.minZ + 1.0E-7);
         int maxX = (int)Math.floor(box.maxX - 1.0E-7);
         int maxY = (int)Math.floor(box.maxY - 1.0E-7);
         int maxZ = (int)Math.floor(box.maxZ - 1.0E-7);
         for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
               for (int z = minZ; z <= maxZ; z++) {
                  blocks.add(new BlockPos(x, y, z));
               }
            }
         }
      } else {
         blocks.add(PlayerStateUtils.getRoundedBlockPosition(player));
      }
      return blocks;
   }

   private List<BlockPos> getPlacementsFromSurround(List<BlockPos> surroundPositions) {
      List<BlockPos> result = new ArrayList<>();
      ClientLevel level = ClientAccess.mc().level;
      LocalPlayer player = ClientAccess.mc().player;
      if (level == null || player == null) {
         return result;
      }
      long now = System.currentTimeMillis();
      int delay = this.owner.skidDelay();
      double range = this.owner.skidRangeSetting.getValue();
      double rangeSquared = range * range;
      for (BlockPos surroundPos : surroundPositions) {
         Long placed = this.packets.get(surroundPos);
         if (delay > 0 && placed != null && now - placed < delay) {
            continue;
         }
         if (!level.getBlockState(surroundPos).canBeReplaced()) {
            continue;
         }
         if (player.getEyePosition().distanceToSqr(surroundPos.getCenter()) > rangeSquared) {
            continue;
         }
         if (BlockInteractionUtils.canPlaceBlock(surroundPos, null, true, this.owner.skidAttack())) {
            result.add(surroundPos);
         }
      }
      return result;
   }

   private void attackBlockingCrystals(List<BlockPos> positions) {
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return;
      }
      for (BlockPos pos : positions) {
         List<EndCrystal> crystals = level.getEntitiesOfClass(EndCrystal.class, new AABB(pos));
         if (crystals.isEmpty()) {
            continue;
         }
         BlockInteractionUtils.attackEntity(crystals.get(0));
         return;
      }
   }

   private boolean isAirPlace(BlockPos blockPos) {
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return false;
      }
      for (Direction dir : Direction.values()) {
         if (!level.getBlockState(blockPos.relative(dir)).canBeReplaced()) {
            return false;
         }
      }
      return true;
   }

   void onPacketReceive(Packet<?> packet) {
      Minecraft client = ClientAccess.mc();
      client.execute(() -> this.handlePacket(packet));
   }

   private void handlePacket(Packet<?> packet) {
      LocalPlayer player = ClientAccess.mc().player;
      ClientLevel level = ClientAccess.mc().level;
      if (player == null || level == null || this.owner.isWorldUnavailable()) {
         return;
      }

      if (packet instanceof ClientboundBlockDestructionPacket breakPacket
         && this.owner.skidMineProtectSetting.getValue()) {
         BlockPos minedPos = breakPacket.getPos();
         int entityId = breakPacket.getId();
         int stage = breakPacket.getProgress();

         if (stage < 0) {
            this.mineProgress.remove(entityId);
            return;
         }
         if (!this.surround.contains(minedPos)) {
            return;
         }

         float progressPercent = stage / 9.0F * 100.0F;
         long[] prev = this.mineProgress.get(entityId);
         float prevPercent = prev != null ? prev[1] / 9.0F * 100.0F : 0.0F;
         this.mineProgress.put(entityId, new long[]{minedPos.asLong(), stage});

         float threshold = this.owner.skidMineThresholdSetting.getValue();
         if (prevPercent < threshold && progressPercent >= threshold) {
            Long lastReact = this.mineProtectCooldown.get(minedPos);
            if (lastReact != null && System.currentTimeMillis() - lastReact < 500L) {
               return;
            }
            List<BlockPos> adjacent = this.getAdjacentPlacements(minedPos, player, level);
            if (!adjacent.isEmpty()) {
               this.owner.skidPlace(adjacent);
            }
            this.mineProtectCooldown.put(minedPos, System.currentTimeMillis());
         }
         return;
      }

      if (this.owner.skidTimingSetting.getValue() != FeetPlaceModule.SkidTiming.SEQUENTIAL) {
         return;
      }

      if (packet instanceof ClientboundBlockUpdatePacket blockUpdate) {
         BlockState state = blockUpdate.getBlockState();
         BlockPos targetPos = blockUpdate.getPos();
         if (this.surround.contains(targetPos)) {
            if (state.canBeReplaced()
               && BlockInteractionUtils.canPlaceBlock(targetPos, null, true, this.owner.skidAttack())) {
               this.placeSingle(targetPos);
            } else if (state.getBlock().getExplosionResistance() >= 600.0F) {
               this.packets.remove(targetPos);
            }
         }
      }

      if (packet instanceof ClientboundExplodePacket explosion
         && this.owner.skidPreExplosionSetting.getValue()) {
         Vec3 center = explosion.center();
         BlockPos pos = BlockPos.containing(center.x, center.y, center.z);
         if (this.surround.contains(pos)) {
            this.placeSingle(pos);
         }
      }

      if (packet instanceof ClientboundAddEntityPacket spawn
         && spawn.getType() == EntityType.END_CRYSTAL
         && this.owner.skidPreTickSetting.getValue()) {
         BlockPos pos = BlockPos.containing(spawn.getX(), spawn.getY(), spawn.getZ());
         if (this.surround.contains(pos)) {
            this.placeSingle(pos);
         }
      }
   }

   private void placeSingle(BlockPos target) {
      List<BlockPos> single = new ArrayList<>();
      single.add(target);
      this.packets.put(target, System.currentTimeMillis());
      this.owner.skidPlace(single);
   }

   private List<BlockPos> getAdjacentPlacements(BlockPos minedPos, LocalPlayer player, ClientLevel level) {
      List<BlockPos> result = new ArrayList<>();
      BlockPos playerBlock = player.blockPosition();
      for (Direction dir : Direction.values()) {
         BlockPos adjacent = minedPos.relative(dir);
         if (adjacent.equals(playerBlock) || adjacent.equals(playerBlock.above())) {
            continue;
         }
         if (!level.getBlockState(adjacent).canBeReplaced()) {
            continue;
         }
         if (!BlockInteractionUtils.canPlaceBlock(adjacent, null, true, this.owner.skidAttack())) {
            continue;
         }
         result.add(adjacent);
      }
      return result;
   }
}
