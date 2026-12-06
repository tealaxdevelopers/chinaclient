package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.combat.TargetSelector;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult.SwingSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Traps a target in a two-high obsidian ring and detonates TNT in one of the
 * ring slots. The TNT goes on the side facing away from the player so the
 * opened blast side does not point back at us.
 */
public class TNTAuraModule extends Module {
   private static final Direction[] HORIZONTAL = {
      Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
   };

   private enum State {
      TRAPPING, PLACING_TNT, IGNITING, WAITING
   }

   private final Setting<Float> rangeSetting;
   private final Setting<Integer> placeDelaySetting;
   private final Setting<Integer> blocksPerTickSetting;
   private final Setting<Integer> tntDelaySetting;
   private final Setting<Integer> igniteDelaySetting;
   private final Setting<Boolean> autoDisableSetting;
   private final Setting<Boolean> rotateSetting;
   private final Setting<Boolean> playersSetting;
   private final Setting<Boolean> hostilesSetting;
   private final Setting<Boolean> animalsSetting;
   private final ElapsedTimer placeTimer = new ElapsedTimer();
   private final ElapsedTimer tntTimer = new ElapsedTimer();
   private final ElapsedTimer igniteTimer = new ElapsedTimer();
   private final ElapsedTimer waitTimer = new ElapsedTimer();
   private final ElapsedTimer attemptTimer = new ElapsedTimer();
   private final List<BlockPos> cagePositions = new ArrayList<>();
   private Entity target;
   private BlockPos targetBlock;
   private BlockPos cageCenter;
   private BlockPos tntPosition;
   private boolean tntFirst;
   private int stuckBatches;
   private State state = State.TRAPPING;

   public TNTAuraModule() {
      super("TNTAura", "Traps a target with obsidian and detonates TNT on them.", ModuleCategory.COMBAT);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 4.5F, 1.0F, 6.0F).withUnit("m"));
      this.placeDelaySetting = this.add(new NumberSetting<>("PlaceDelay", 80, 0, 500).withUnit("ms"));
      this.blocksPerTickSetting = this.add(new NumberSetting<>("BlocksPerTick", 4, 1, 8));
      this.tntDelaySetting = this.add(new NumberSetting<>("TntDelay", 120, 0, 1000).withUnit("ms"));
      this.igniteDelaySetting = this.add(new NumberSetting<>("IgniteDelay", 100, 0, 500).withUnit("ms"));
      this.autoDisableSetting = this.add(new BooleanSetting("AutoDisable", false));
      this.rotateSetting = this.add(new BooleanSetting("Rotate", true));
      this.playersSetting = this.add(new BooleanSetting("Players", true));
      this.hostilesSetting = this.add(new BooleanSetting("Hostiles", false));
      this.animalsSetting = this.add(new BooleanSetting("Animals", false));
      this.resetTimers();
   }

   @Override
   public void onDisable() {
      this.target = null;
      this.resetAttempt();
   }

   @EventHandler
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent event) {
      if (this.isWorldUnavailable() || ClientAccess.cnclientMinecraft.gameMode == null) {
         return;
      }
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (player == null || !player.isAlive() || player.isSpectator() || ClientAccess.cnclientMinecraft.screen != null) {
         return;
      }

      if (this.target == null || !this.isValidTarget(this.target)) {
         this.target = this.findTarget();
         this.resetAttempt();
         if (this.target == null) {
            return;
         }
      }

      if (this.targetBlock != null) {
         BlockPos current = this.target.blockPosition();
         boolean moved = this.targetBlock.getX() != current.getX()
            || this.targetBlock.getZ() != current.getZ()
            || Math.abs(this.targetBlock.getY() - current.getY()) > 1;
         if (moved) {
            if (this.isTntAt(this.tntPosition)) {
               this.igniteTimer.reset();
               this.state = State.IGNITING;
               this.attemptTimer.reset();
            } else {
               this.resetAttempt();
            }
            return;
         }
      }

      if (this.state != State.WAITING && this.attemptTimer.hasElapsed(5000L)) {
         this.fail();
         return;
      }

      switch (this.state) {
         case TRAPPING -> this.tickTrapping();
         case PLACING_TNT -> this.tickPlacingTnt();
         case IGNITING -> this.tickIgniting();
         case WAITING -> this.tickWaiting();
      }
   }

   private void tickTrapping() {
      if (this.cageCenter == null) {
         if (this.placeTimer.hasElapsed(200L)) {
            this.initAttempt();
         }
         return;
      }
      if (!this.placeTimer.hasElapsed(this.placeDelaySetting.getValue())) {
         return;
      }

      if (this.tntFirst && !this.isTntAt(this.tntPosition)) {
         if (this.placeTnt()) {
            this.placeTimer.reset();
            return;
         }
      }

      if (this.placeCageBatch()) {
         this.stuckBatches = 0;
         this.placeTimer.reset();
         return;
      }

      if (this.hasRemainingCage()) {
         this.stuckBatches++;
         if (this.stuckBatches < 5) {
            this.placeTimer.reset();
            return;
         }
      }

      if (this.isTntAt(this.tntPosition)) {
         this.igniteTimer.reset();
         this.state = State.IGNITING;
      } else {
         this.tntTimer.reset();
         this.state = State.PLACING_TNT;
      }
   }

   private void tickPlacingTnt() {
      if (!this.tntTimer.hasElapsed(this.tntDelaySetting.getValue())) {
         return;
      }
      if (this.isTntAt(this.tntPosition) || this.placeTnt()) {
         this.igniteTimer.reset();
         this.state = State.IGNITING;
         return;
      }
      this.tntTimer.reset();
   }

   private void tickIgniting() {
      if (!this.igniteTimer.hasElapsed(this.igniteDelaySetting.getValue())) {
         return;
      }
      if (!this.isTntAt(this.tntPosition)) {
         this.tntTimer.reset();
         this.state = State.PLACING_TNT;
         return;
      }
      if (!this.igniteTnt()) {
         this.igniteTimer.reset();
         return;
      }
      this.waitTimer.reset();
      this.state = State.WAITING;
   }

   private void tickWaiting() {
      if (this.waitTimer.hasElapsed(1000L)) {
         this.target = null;
         this.resetAttempt();
      }
   }

   private void initAttempt() {
      if (this.target == null) {
         return;
      }
      this.targetBlock = this.target.blockPosition();
      BlockPos feet = this.targetBlock;
      if (!WorldUtils.isReplaceable(feet)) {
         feet = feet.above();
      }
      this.cageCenter = feet;

      if (!this.hasRequiredItems()) {
         this.cageCenter = null;
         return;
      }

      BlockPos chosenTnt = this.chooseTntPosition(feet);
      if (chosenTnt == null) {
         this.cageCenter = null;
         return;
      }
      this.tntPosition = chosenTnt;
      boolean roofTnt = chosenTnt.equals(feet.above(2));
      this.cagePositions.clear();
      this.cagePositions.addAll(this.ringPositions(feet));
      if (roofTnt) {
         this.cagePositions.addAll(this.roofRingPositions(feet));
      } else {
         this.cagePositions.remove(this.tntPosition);
      }
      this.tntFirst = this.tntPosition.getY() == feet.getY();
      this.stuckBatches = 0;
      this.state = State.TRAPPING;
      this.placeTimer.reset();
      this.attemptTimer.reset();
   }

   private BlockPos chooseTntPosition(BlockPos feet) {
      // Open ground: the roof TNT needs the roof ring, which sits on
      // non-visible top faces, so keep it for non-strict servers. If the
      // target is in a hole, the solid walls/ceiling can support it and are
      // visible even under strict mode.
      BlockPos roof = feet.above(2);
      if (this.canPlaceTnt(roof)) {
         boolean strict = BlockInteractionUtils.isStrictDirectionEnabled();
         if (strict) {
            if (BlockInteractionUtils.findSupportDirection(roof, true, true) != null) {
               return roof;
            }
         } else if (this.hasRoofSupport(roof)) {
            return roof;
         }
      }

      List<BlockPos> candidates = this.ringPositions(feet);
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      // Farthest slot first: the near-side obsidian then shields us from the blast.
      candidates.sort(Comparator.comparingDouble(
         (BlockPos candidate) -> -player.getEyePosition().distanceToSqr(Vec3.atCenterOf(candidate))
      ));
      for (BlockPos candidate : candidates) {
         if (candidate.getY() == feet.getY() && this.canPlaceTnt(candidate) && this.hasSupport(candidate)) {
            return candidate;
         }
      }
      for (BlockPos candidate : candidates) {
         // Head-level slots get their support from the feet ring placed below.
         if (candidate.getY() == feet.getY() + 1 && this.canPlaceTnt(candidate)) {
            return candidate;
         }
      }
      for (BlockPos candidate : candidates) {
         if (this.canPlaceTnt(candidate)) {
            return candidate;
         }
      }
      return null;
   }

   private boolean hasRoofSupport(BlockPos roof) {
      if (BlockInteractionUtils.findSupportDirection(roof, false, false) != null) {
         return true;
      }
      for (Direction direction : HORIZONTAL) {
         BlockPos neighbor = roof.relative(direction);
         // A free neighbour only hosts the roof ring if the ring block itself can
         // be supported there; once placed it is what supports the roof TNT.
         if (this.inRange(neighbor)
            && WorldUtils.isReplaceable(neighbor)
            && !WorldUtils.isPlacementOccupied(neighbor)
            && BlockInteractionUtils.findSupportDirection(neighbor, false, false) != null) {
            return true;
         }
      }
      return false;
   }

   private boolean hasSupport(BlockPos position) {
      if (BlockInteractionUtils.findSupportDirection(position, BlockInteractionUtils.isStrictDirectionEnabled(), true) != null) {
         return true;
      }
      return !BlockInteractionUtils.isStrictDirectionEnabled()
         && BlockInteractionUtils.findSupportDirection(position, false, false) != null;
   }

   private boolean canPlaceTnt(BlockPos position) {
      return this.inRange(position)
         && ClientAccess.cnclientMinecraft.level.isLoaded(position)
         && WorldUtils.isReplaceable(position)
         && !WorldUtils.isPlacementOccupied(position)
         && BlockInteractionUtils.canPlaceBlock(position, Blocks.TNT, false);
   }

   private boolean placeCageBatch() {
      InventoryUtils.SwapSlot obsidian = InventoryUtils.findSwapSlot(Items.OBSIDIAN, true);
      if (!obsidian.isFound()) {
         return false;
      }
      int previousSlot = InventoryUtils.getSelectedSlot();
      InventoryUtils.swapTo(obsidian);
      try {
         int placed = 0;
         for (BlockPos position : this.cagePositions) {
            if (position.equals(this.tntPosition) || !this.canPlaceCage(position)) {
               continue;
            }
            if (this.placeBlockAt(position, obsidian.hand(), Blocks.OBSIDIAN)) {
               placed++;
               if (placed >= this.blocksPerTickSetting.getValue()) {
                  break;
               }
            }
         }
         return placed > 0;
      } finally {
         InventoryUtils.swapBack(previousSlot, obsidian);
      }
   }

   private boolean placeTnt() {
      if (this.tntPosition == null) {
         return false;
      }
      InventoryUtils.SwapSlot tnt = InventoryUtils.findSwapSlot(Items.TNT, true);
      if (!tnt.isFound()) {
         return false;
      }
      int previousSlot = InventoryUtils.getSelectedSlot();
      InventoryUtils.swapTo(tnt);
      try {
         return this.placeBlockAt(this.tntPosition, tnt.hand(), Blocks.TNT);
      } finally {
         InventoryUtils.swapBack(previousSlot, tnt);
      }
   }

   private boolean placeBlockAt(BlockPos position, InteractionHand hand, Block expectedBlock) {
      if (!this.inRange(position) || !WorldUtils.isReplaceable(position)) {
         return false;
      }
      ItemStack heldStack = ClientAccess.cnclientMinecraft.player.getItemInHand(hand);
      if (!(heldStack.getItem() instanceof BlockItem blockItem) || blockItem.getBlock() != expectedBlock) {
         return false;
      }
      if (!BlockInteractionUtils.canPlaceBlock(position, expectedBlock, false)) {
         return false;
      }
      Direction support = BlockInteractionUtils.findSupportDirection(
         position, BlockInteractionUtils.isStrictDirectionEnabled(), true
      );
      boolean strict = BlockInteractionUtils.isStrictDirectionEnabled();
      if (support == null && !strict) {
         support = BlockInteractionUtils.findSupportDirection(position, false, false);
      }
      if (support == null) {
         return false;
      }
      if (this.rotateSetting.getValue()) {
         ClientContext.rotationManager.requestRotation(
            RotationManager.getRotationsToPosition(Vec3.atCenterOf(position)), 60
         );
      }
      boolean placed = BlockInteractionUtils.placeBlock(position, null, support, false, hand);
      return placed && ClientAccess.cnclientMinecraft.level.getBlockState(position).is(expectedBlock);
   }

   private boolean igniteTnt() {
      if (this.tntPosition == null) {
         return false;
      }
      InventoryUtils.SwapSlot igniter = InventoryUtils.findSwapSlot(Items.FLINT_AND_STEEL, true);
      if (!igniter.isFound()) {
         igniter = InventoryUtils.findSwapSlot(Items.FIRE_CHARGE, true);
      }
      if (!igniter.isFound()) {
         return false;
      }
      int previousSlot = InventoryUtils.getSelectedSlot();
      InventoryUtils.swapTo(igniter);
      try {
         if (this.rotateSetting.getValue()) {
            ClientContext.rotationManager.requestRotation(
               RotationManager.getRotationsToPosition(Vec3.atCenterOf(this.tntPosition)), 60
            );
         }
         BlockHitResult hit = new BlockHitResult(
            Vec3.atCenterOf(this.tntPosition).add(0.0, -0.5, 0.0), Direction.DOWN, this.tntPosition, false
         );
         InteractionResult result = ClientAccess.cnclientMinecraft.gameMode.useItemOn(
            ClientAccess.cnclientMinecraft.player, igniter.hand(), hit
         );
         if (result == null || !result.consumesAction()) {
            return false;
         }
         if (result instanceof InteractionResult.Success success && success.swingSource() == SwingSource.CLIENT) {
            ClientAccess.cnclientMinecraft.player.swing(igniter.hand());
         }
         return true;
      } finally {
         InventoryUtils.swapBack(previousSlot, igniter);
      }
   }

   private boolean hasRemainingCage() {
      for (BlockPos position : this.cagePositions) {
         if (!position.equals(this.tntPosition) && WorldUtils.isReplaceable(position) && this.inRange(position)) {
            return true;
         }
      }
      return false;
   }

   private boolean canPlaceCage(BlockPos position) {
      return this.inRange(position)
         && WorldUtils.isReplaceable(position)
         && !WorldUtils.isPlacementOccupied(position)
         && BlockInteractionUtils.canPlaceBlock(position, Blocks.OBSIDIAN, false);
   }

   private List<BlockPos> ringPositions(BlockPos feet) {
      List<BlockPos> positions = new ArrayList<>();
      BlockPos head = feet.above();
      for (Direction direction : HORIZONTAL) {
         positions.add(feet.relative(direction));
         positions.add(head.relative(direction));
      }
      return positions;
   }

   private List<BlockPos> roofRingPositions(BlockPos feet) {
      List<BlockPos> positions = new ArrayList<>();
      BlockPos roof = feet.above(2);
      for (Direction direction : HORIZONTAL) {
         positions.add(roof.relative(direction));
      }
      return positions;
   }

   private boolean hasRequiredItems() {
      if (!InventoryUtils.findSwapSlot(Items.TNT, true).isFound()
         || !InventoryUtils.findSwapSlot(Items.OBSIDIAN, true).isFound()) {
         return false;
      }
      return InventoryUtils.findSwapSlot(Items.FLINT_AND_STEEL, true).isFound()
         || InventoryUtils.findSwapSlot(Items.FIRE_CHARGE, true).isFound();
   }

   private boolean inRange(BlockPos position) {
      return ClientAccess.cnclientMinecraft.player.getEyePosition().distanceToSqr(Vec3.atCenterOf(position))
         <= this.rangeSetting.getValue() * this.rangeSetting.getValue();
   }

   private boolean isTntAt(BlockPos position) {
      return position != null && ClientAccess.cnclientMinecraft.level.getBlockState(position).is(Blocks.TNT);
   }

   private Entity findTarget() {
      TargetSelector selector = new TargetSelector()
         .range(this.rangeSetting.getValue() + 1.0F)
         .withPlayers(this.playersSetting.getValue())
         .withHostiles(this.hostilesSetting.getValue())
         .withAnimals(this.animalsSetting.getValue())
         .filter(entity -> ClientContext.socialRegistry == null || !ClientContext.socialRegistry.isFriendEntity(entity));
      return selector.select();
   }

   private boolean isValidTarget(Entity entity) {
      return entity.isAlive()
         && entity != ClientAccess.cnclientMinecraft.player
         && !entity.isSpectator()
         && ClientAccess.cnclientMinecraft.player.distanceTo(entity) <= this.rangeSetting.getValue() + 2.0F
         && (ClientContext.socialRegistry == null || !ClientContext.socialRegistry.isFriendEntity(entity));
   }

   private void fail() {
      this.target = null;
      this.resetAttempt();
      if (this.autoDisableSetting.getValue()) {
         this.disable();
      }
   }

   private void resetAttempt() {
      this.targetBlock = null;
      this.cageCenter = null;
      this.tntPosition = null;
      this.cagePositions.clear();
      this.tntFirst = false;
      this.stuckBatches = 0;
      this.state = State.TRAPPING;
      this.resetTimers();
   }

   private void resetTimers() {
      this.placeTimer.reset();
      this.tntTimer.reset();
      this.igniteTimer.reset();
      this.waitTimer.reset();
      this.attemptTimer.reset();
   }

   @Override
   public String getInfo() {
      return this.target == null ? null : this.target.getName().getString();
   }
}
