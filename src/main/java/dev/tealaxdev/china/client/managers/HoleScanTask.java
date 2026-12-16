package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.utils.world.HoleInfo;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.phys.AABB;

public final class HoleScanTask implements Runnable {
   private static final org.slf4j.Logger LOGGER = LogUtils.getLogger();
   private static final MutableBlockPos scanCursor;
   private final HoleManager holeManager;
   private final AtomicBoolean scanQueued = new AtomicBoolean();
   private boolean failureLogged;

   private void scanNearbyHoles() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.player == null || minecraft.level == null) {
         return;
      }

      if (!this.holeManager.isDemanded()) {
         // Nothing reads hole data right now: skip the block walk and drop stale data
         // so the first reader after an idle period never sees an old position's holes.
         if (!this.holeManager.getHolesNoRequest().isEmpty()) {
            this.holeManager.setHoles(new ArrayList<>());
         }
         return;
      }

      ArrayList<HoleInfo> holes = new ArrayList<>();
      HashSet<Long> coveredPositions = new HashSet<>();
      LocalPlayer player = minecraft.player;
      BlockPos origin = player.blockPosition();
      for (int xOffset = -16; xOffset < 16; xOffset++) {
         for (int yOffset = -16; yOffset < 16; yOffset++) {
            for (int zOffset = -16; zOffset < 16; zOffset++) {
               MutableBlockPos cursor = scanCursor;
               int x = origin.getX() + xOffset;
               int y = origin.getY() + yOffset;
               int z = origin.getZ() + zOffset;
               cursor.set(x, y, z);
               long positionKey = scanCursor.asLong();
               if (!coveredPositions.contains(positionKey)) {
                  MutableBlockPos cursorForClassification = scanCursor;
                  HoleInfo hole = HoleManager.classifyHole(cursorForClassification, null);
                  if (hole != null) {
                     holes.add(hole);
                     AABB bounds = hole.bounds();
                     this.addCoveredPositions(coveredPositions, bounds, hole.trapped());
                  }
               }
            }
         }
      }

      this.holeManager.setHoles(holes);
   }

   void scanNow() {
      try {
         this.scanNearbyHoles();
      } catch (Throwable failure) {
         if (!this.failureLogged) {
            this.failureLogged = true;
            LOGGER.warn("Hole scan failed; keeping the previous hole list", failure);
         }
      }
   }

   public HoleScanTask(HoleManager holeManager) {
      this.holeManager = holeManager;
   }

   static {
      scanCursor = new MutableBlockPos();
   }

   @Override
   public void run() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null) {
         return;
      }
      // The scan runs on the client thread. While that thread lags, the fixed
      // 250 ms schedule keeps queueing passes and each one repeats the full
      // block walk, so keep at most one scan in flight.
      if (!this.scanQueued.compareAndSet(false, true)) {
         return;
      }
      // Chunk lookups and static cursor mutation are only safe on the client thread.
      try {
         minecraft.execute(() -> {
            this.scanQueued.set(false);
            try {
               this.scanNearbyHoles();
            } catch (Throwable failure) {
               if (!this.failureLogged) {
                  this.failureLogged = true;
                  LOGGER.warn("Hole scan failed; keeping the previous hole list", failure);
               }
            }
         });
      } catch (RuntimeException rejection) {
         // The client is shutting down and rejected the task; release the slot
         // so a later pass is not blocked forever.
         this.scanQueued.set(false);
      }
   }

   private void addCoveredPositions(Set<Long> positions, AABB bounds, boolean trapped) {
      for (int x = (int)bounds.minX; x < (int)bounds.maxX; x++) {
         for (int z = (int)bounds.minZ; z < (int)bounds.maxZ; z++) {
            int y = (int)bounds.minY;
            long floorPosition = BlockPos.asLong(x, y, z);
            positions.add(floorPosition);
            positions.add(BlockPos.asLong(x, (int)bounds.minY + 1, z));
            if (trapped) {
               int topY = (int)bounds.minY;
               topY += 2;
               positions.add(BlockPos.asLong(x, topY, z));
            }
         }
      }
   }
}
