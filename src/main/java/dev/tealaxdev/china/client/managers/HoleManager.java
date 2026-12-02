package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.world.BlockStateUtils;
import dev.tealaxdev.china.client.utils.world.HoleInfo;
import dev.tealaxdev.china.client.managers.HoleScanTask;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.settings.options.DimensionType;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class HoleManager implements ClientAccess {

   private static final Direction[] horizontalDirections;

   private static final ScheduledExecutorService scanExecutor;

   private static final MutableBlockPos classificationCursor;

   private volatile List<HoleInfo> holes = new ArrayList<>();

   private boolean inHole;

   public boolean intersectsHole(BlockPos position) {
      return this.intersectsHole(new AABB(position));
   }

   public boolean intersectsHole(AABB bounds) {
      return this.holes.stream().anyMatch(
         hole -> {
            AABB holeBounds = hole.bounds();
            return holeBounds.intersects(bounds);
         }
      );
   }

   public List<HoleInfo> getHoles() {
      return this.holes;
   }

   public HoleInfo findIntersectingHole(BlockPos position) {
      Stream<HoleInfo> matchingHoles = this.holes.stream().filter(
            hole -> {
               AABB holeBounds = hole.bounds();
               return holeBounds.intersects(new AABB(position));
            }
      );
      Optional<HoleInfo> firstMatch = matchingHoles.findFirst();
      return firstMatch.orElse(null);
   }

   public boolean isInHole() {
      return this.inHole;
   }

   public HoleManager() {
      ClientAccess.eventBus.subscribe(this);
      ScheduledExecutorService executor = scanExecutor;
      HoleScanTask scanTask = new HoleScanTask(this);
      TimeUnit scanTimeUnit = TimeUnit.MILLISECONDS;
      // 33^3 block lookups per pass: 50 ms saturated a core and hammered the
      // chunk cache from a worker thread. Four passes per second is plenty for
      // hole rendering and combat prediction.
      executor.scheduleAtFixedRate(scanTask, 0L, 250L, scanTimeUnit);
   }

   static {
      Plane horizontalPlane = Plane.HORIZONTAL;
      horizontalDirections = horizontalPlane.stream().toArray((IntFunction<Direction[]>)Direction[]::new);
      scanExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
         Thread thread = new Thread(r, "cnclient-hole-scan");
         thread.setDaemon(true);
         return thread;
      });
      classificationCursor = new MutableBlockPos();
   }

   static HoleInfo classifyHole(
      BlockPos position, Direction fromDirection) {
      if (ClientAccess.cnclientMinecraft == null || ClientAccess.cnclientMinecraft.level == null) {
         return null;
      }
      BlockPos origin = position.immutable();
      classificationCursor.set(origin);
      if (BlockStateUtils.isBlockingExceptCarpet(classificationCursor)) {
         return null;
      }
      Direction down = Direction.DOWN;
      classificationCursor.set(origin.relative(down));
      BlockState floorState = ClientAccess.cnclientMinecraft.level.getBlockState(classificationCursor);
      if (!BlockStateUtils.isBlocking(floorState)) {
         return null;
      }
      if (floorState.getBlock() instanceof Portal) {
         return null;
      }
      if (floorState.getBlock() instanceof LiquidBlock) {
         return null;
      }
      Direction up = Direction.UP;
      classificationCursor.set(origin.relative(up));
      if (BlockStateUtils.isBlocking(classificationCursor)) {
         return null;
      }
      classificationCursor.set(origin.relative(up, 2));
      boolean trapped = BlockStateUtils.isBlocking(classificationCursor);
      HoleInfo.Safety safety = BlockStateUtils.isBlastResistantUnbreakable(
            floorState)
         ? HoleInfo.Safety.SAFE
         : HoleInfo.Safety.UNSAFE;
      Direction doubleDirection = null;
      for (Direction direction : horizontalDirections) {
         if (fromDirection == direction.getOpposite()) {
            continue;
         }
         classificationCursor.set(origin.relative(direction));
         BlockState sideState = ClientAccess.cnclientMinecraft.level.getBlockState(classificationCursor);
         if (!BlockStateUtils.isBlocking(classificationCursor)) {
            if (doubleDirection != null || fromDirection != null) {
               return null;
            }
            BlockPos adjacentBlock = origin.relative(direction);
            HoleInfo adjacentHole = classifyHole(adjacentBlock, direction);
            if (adjacentHole == null) {
               return null;
            }
            if (!adjacentHole.trapped()) {
               trapped = false;
            }
            if (safety == HoleInfo.Safety.SAFE) {
               safety = adjacentHole.safety();
            }
            doubleDirection = direction;
            continue;
         }
         Block anchorBlock = Blocks.RESPAWN_ANCHOR;
         if (sideState.is(anchorBlock)) {
            DimensionType anchorPolicy = ClientContext.worldStateManager.getDimension();
            if (!anchorPolicy.isNether()) {
               return null;
            }
         }
         if (BlockStateUtils.isWeakOrInstantlyBreakable(sideState)) {
            return null;
         }
         if (BlockStateUtils.isBlastResistantBreakable(sideState)) {
            safety = HoleInfo.Safety.UNSAFE;
         }
      }
      return new HoleInfo(safety, origin, createHoleBounds(origin, doubleDirection), trapped);
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      BlockPos roundedPosition = PlayerStateUtils.getLocalRoundedBlockPosition();
      this.inHole = this.intersectsHole(roundedPosition);
   }

   @EventHandler
   private void onDisconnect(MinecraftDisconnectEvent event) {
      this.holes = List.of();
      this.inHole = false;
   }

   public void setHoles(List<HoleInfo> updatedHoles) {
      this.holes = List.copyOf(updatedHoles);
   }

   private static AABB createHoleBounds(BlockPos position, Direction face) {
      AABB box = new AABB(position).expandTowards(0.0D, 1.0D, 0.0D);
      if (face == null) {
         return box;
      }
      Vec3i xVector = face.getUnitVec3i();
      double x = xVector.getX();
      Vec3i zVector = face.getUnitVec3i();
      double z = zVector.getZ();
      return box.expandTowards(x, 0.0D, z);
   }
}
