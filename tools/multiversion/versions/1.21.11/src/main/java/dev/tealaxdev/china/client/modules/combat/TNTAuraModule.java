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
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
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
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Places a small obsidian cage, drops TNT inside it and ignites it. */
public class TNTAuraModule extends Module {
   private enum State {
      TRAPPING, PLACING, IGNITING, WAITING
   }

   private final Setting<Float> rangeSetting;
   private final Setting<Integer> placeDelaySetting;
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
   private final List<BlockPos> cagePositions = new ArrayList<>();
   private Entity target;
   private BlockPos tntPosition;
   private State state = State.TRAPPING;

   public TNTAuraModule() {
      super("TNTAura", "Traps a target with obsidian and detonates TNT on them.", ModuleCategory.COMBAT);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 4.5F, 1.0F, 6.0F).withUnit("m"));
      this.placeDelaySetting = this.add(new NumberSetting<>("PlaceDelay", 80, 0, 500).withUnit("ms"));
      this.tntDelaySetting = this.add(new NumberSetting<>("TntDelay", 120, 0, 1000).withUnit("ms"));
      this.igniteDelaySetting = this.add(new NumberSetting<>("IgniteDelay", 100, 0, 500).withUnit("ms"));
      this.autoDisableSetting = this.add(new BooleanSetting("AutoDisable", false));
      this.rotateSetting = this.add(new BooleanSetting("Rotate", true));
      this.playersSetting = this.add(new BooleanSetting("Players", true));
      this.hostilesSetting = this.add(new BooleanSetting("Hostiles", false));
      this.animalsSetting = this.add(new BooleanSetting("Animals", false));
      this.placeTimer.reset();
      this.tntTimer.reset();
      this.igniteTimer.reset();
      this.waitTimer.reset();
   }

   @Override
   public void onDisable() {
      this.target = null;
      this.tntPosition = null;
      this.cagePositions.clear();
      this.state = State.TRAPPING;
   }

   @EventHandler
   private void onLocalPlayerTick(LocalPlayerTickEvent event) {
      if (this.isWorldUnavailable() || ClientAccess.cnclientMinecraft.gameMode == null) {
         return;
      }

      if (this.target == null || !this.isValidTarget(this.target)) {
         this.target = this.findTarget();
         this.cagePositions.clear();
         this.tntPosition = null;
         this.state = State.TRAPPING;
         if (this.target == null) {
            return;
         }
      }

      switch (this.state) {
         case TRAPPING -> this.tickTrapping();
         case PLACING -> this.tickPlacing();
         case IGNITING -> this.tickIgniting();
         case WAITING -> this.tickWaiting();
      }
   }

   private void tickTrapping() {
      if (!this.placeTimer.hasElapsed(this.placeDelaySetting.getValue())) {
         return;
      }
      if (this.cagePositions.isEmpty()) {
         // The TNT has to be picked before the cage: every ring slot gets
         // obsidian and a blocked slot can never receive the TNT afterwards.
         this.tntPosition = this.findTntPosition();
         if (this.tntPosition == null) {
            this.fail();
            return;
         }
         this.cagePositions.addAll(this.findCagePositions());
      }

      if (!this.isTntPlaced()) {
         if (this.placeBlock(this.tntPosition, Items.TNT, true)) {
            this.placeTimer.reset();
            return;
         }
      }

      for (BlockPos position : this.cagePositions) {
         if (position.equals(this.tntPosition)) {
            continue;
         }
         if (WorldUtils.isPlacementOccupied(position) || !WorldUtils.isReplaceable(position)) {
            continue;
         }
         if (this.placeBlock(position, Items.OBSIDIAN, false)) {
            this.placeTimer.reset();
            return;
         }
      }
      this.state = State.PLACING;
      this.tntTimer.reset();
   }

   private void tickPlacing() {
      if (!this.tntTimer.hasElapsed(this.tntDelaySetting.getValue())) {
         return;
      }
      if (this.tntPosition == null) {
         this.fail();
         return;
      }
      if (!this.isTntPlaced()) {
         if (!this.placeBlock(this.tntPosition, Items.TNT, true)) {
            this.fail();
            return;
         }
         this.tntTimer.reset();
         return;
      }
      this.igniteTimer.reset();
      this.state = State.IGNITING;
   }

   private boolean isTntPlaced() {
      return this.tntPosition != null
         && ClientAccess.cnclientMinecraft.level.getBlockState(this.tntPosition).is(Blocks.TNT);
   }

   private void tickIgniting() {
      if (!this.igniteTimer.hasElapsed(this.igniteDelaySetting.getValue()) || this.tntPosition == null) {
         return;
      }
      if (!ClientAccess.cnclientMinecraft.level.getBlockState(this.tntPosition).is(Blocks.TNT)) {
         this.fail();
         return;
      }
      int flintSlot = InventoryUtils.findHotbarSlot(Items.FLINT_AND_STEEL);
      if (flintSlot == -1) {
         this.fail();
         return;
      }
      int previous = InventoryUtils.getSelectedSlot();
      InventoryUtils.selectHotbarSlot(flintSlot);
      if (this.rotateSetting.getValue()) {
         ClientContext.rotationManager.requestRotation(
            RotationManager.getRotationsToPosition(Vec3.atCenterOf(this.tntPosition)), 60
         );
      }
      BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(this.tntPosition), Direction.UP, this.tntPosition, false);
      ClientAccess.cnclientMinecraft.gameMode.useItemOn(
         ClientAccess.cnclientMinecraft.player, InteractionHand.MAIN_HAND, hit
      );
      ClientAccess.cnclientMinecraft.player.swing(InteractionHand.MAIN_HAND);
      InventoryUtils.selectHotbarSlot(previous);
      this.state = State.WAITING;
      this.waitTimer.reset();
   }

   private void tickWaiting() {
      if (this.waitTimer.hasElapsed(1000L)) {
         this.target = null;
         this.tntPosition = null;
         this.cagePositions.clear();
         this.state = State.TRAPPING;
      }
   }

   private List<BlockPos> findCagePositions() {
      List<BlockPos> positions = new ArrayList<>();
      if (this.target == null) {
         return positions;
      }
      BlockPos feet = this.target.blockPosition();
      BlockPos head = feet.above(1);

      // Feet-level ring.
      positions.add(feet.north());
      positions.add(feet.south());
      positions.add(feet.east());
      positions.add(feet.west());

      // Head-level ring. No roof block above the target's head.
      positions.add(head.north());
      positions.add(head.south());
      positions.add(head.east());
      positions.add(head.west());
      return positions;
   }

   private BlockPos findTntPosition() {
      if (this.target == null) {
         return null;
      }
      BlockPos feet = this.target.blockPosition();
      BlockPos head = feet.above();
      // The target's own two blocks are obstructed, so the server rejects any
      // placement inside them. TNT must go to one of the free ring slots.
      BlockPos[] candidates = {
         feet.north(), feet.south(), feet.east(), feet.west(),
         head.north(), head.south(), head.east(), head.west()
      };
      for (BlockPos candidate : candidates) {
         if (this.canPlace(candidate, true)) {
            return candidate;
         }
      }
      return null;
   }

   private boolean placeBlock(BlockPos position, Item item, boolean allowEntityIntersection) {
      if (!this.canPlace(position, allowEntityIntersection)) {
         return false;
      }
      int hotbarSlot = InventoryUtils.findHotbarSlot(item);
      if (hotbarSlot == -1) {
         return false;
      }

      Direction support = BlockInteractionUtils.findSupportDirection(position, false, true);
      if (support == null) {
         support = BlockInteractionUtils.findSupportDirection(position, false, false);
      }
      if (support == null) {
         return false;
      }

      int previous = InventoryUtils.getSelectedSlot();
      InventoryUtils.selectHotbarSlot(hotbarSlot);
      if (this.rotateSetting.getValue()) {
         ClientContext.rotationManager.requestRotation(
            RotationManager.getRotationsToPosition(Vec3.atCenterOf(position)), 60
         );
      }

      Vec3 hitPosition = Vec3.atCenterOf(position)
         .add(Vec3.atLowerCornerOf(support.getUnitVec3i()).scale(0.5D));
      BlockHitResult hit = new BlockHitResult(
         hitPosition, support.getOpposite(), position.relative(support), false
      );
      ClientAccess.cnclientMinecraft.gameMode.useItemOn(
         ClientAccess.cnclientMinecraft.player, InteractionHand.MAIN_HAND, hit
      );
      ClientAccess.cnclientMinecraft.player.swing(InteractionHand.MAIN_HAND);
      InventoryUtils.selectHotbarSlot(previous);
      return true;
   }

   private boolean canPlace(BlockPos position, boolean allowEntityIntersection) {
      if (!ClientAccess.cnclientMinecraft.level.isLoaded(position) || !WorldUtils.isReplaceable(position)) {
         return false;
      }
      if (!allowEntityIntersection
         && this.target != null
         && this.target.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(position))) {
         return false;
      }
      return ClientAccess.cnclientMinecraft.player.getEyePosition().distanceToSqr(Vec3.atCenterOf(position))
         <= this.rangeSetting.getValue() * this.rangeSetting.getValue();
   }

   private Entity findTarget() {
      TargetSelector selector = new TargetSelector();
      selector = selector.range(this.rangeSetting.getValue() + 1.0F)
         .withPlayers(this.playersSetting.getValue())
         .withHostiles(this.hostilesSetting.getValue())
         .withAnimals(this.animalsSetting.getValue())
         .filter(entity -> ClientContext.socialRegistry == null || !ClientContext.socialRegistry.isFriendEntity(entity));
      return selector.select();
   }

   private boolean isValidTarget(Entity entity) {
      return entity.isAlive()
         && entity != ClientAccess.cnclientMinecraft.player
         && ClientAccess.cnclientMinecraft.player.distanceTo(entity) <= this.rangeSetting.getValue() + 2.0F
         && (ClientContext.socialRegistry == null || !ClientContext.socialRegistry.isFriendEntity(entity));
   }

   private void fail() {
      this.tntPosition = null;
      this.cagePositions.clear();
      if (this.autoDisableSetting.getValue()) {
         this.disable();
      } else {
         this.state = State.TRAPPING;
      }
   }
}
