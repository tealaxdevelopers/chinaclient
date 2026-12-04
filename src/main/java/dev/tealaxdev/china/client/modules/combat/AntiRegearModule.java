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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Breaks nearby storage blocks so enemies cannot regear from them.
 */
public class AntiRegearModule extends Module {
   private final Setting<Float> rangeSetting;
   private final Setting<Float> safeRangeSetting;
   private final Setting<Integer> delaySetting;
   private final Setting<Boolean> rotateSetting;
   private final Setting<Boolean> shulkersSetting;
   private final Setting<Boolean> chestsSetting;
   private final Setting<Boolean> enderChestsSetting;
   private final Setting<Boolean> barrelsSetting;
   private final ElapsedTimer delayTimer = new ElapsedTimer();
   private BlockPos miningTarget;
   private boolean miningStarted;
   private final ElapsedTimer miningTimer = new ElapsedTimer();
   private final ElapsedTimer skipTimer = new ElapsedTimer();
   private BlockPos skippedTarget;

   public AntiRegearModule() {
      super("AntiRegear", "Breaks enemy storage blocks before they can regear.", ModuleCategory.COMBAT);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 5.0F, 1.0F, 6.0F).withUnit("m"));
      this.safeRangeSetting = this.add(new NumberSetting<>("SafeRange", 2.0F, 0.0F, 6.0F).withUnit("m"));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 100, 0, 1000).withUnit("ms"));
      this.rotateSetting = this.add(new BooleanSetting("Rotate", true));
      this.shulkersSetting = this.add(new BooleanSetting("Shulkers", true));
      this.chestsSetting = this.add(new BooleanSetting("Chests", true));
      this.enderChestsSetting = this.add(new BooleanSetting("EnderChests", true));
      this.barrelsSetting = this.add(new BooleanSetting("Barrels", false));
      this.delayTimer.reset();
   }

   @Override
   public void onDisable() {
      this.miningTarget = null;
      this.miningStarted = false;
      this.skippedTarget = null;
      if (!this.isWorldUnavailable() && ClientAccess.cnclientMinecraft.gameMode != null) {
         ClientAccess.cnclientMinecraft.gameMode.stopDestroyBlock();
      }
   }

   @EventHandler
   private void onLocalPlayerTick(LocalPlayerTickEvent event) {
      if (this.isWorldUnavailable() || ClientAccess.cnclientMinecraft.gameMode == null) {
         this.miningTarget = null;
         return;
      }

      if (this.miningTarget != null) {
         BlockState state = ClientAccess.cnclientMinecraft.level.getBlockState(this.miningTarget);
         boolean stuck = this.miningStarted && this.miningTimer.hasElapsed(4000L);
         if (stuck) {
            // The server never broke it (no tool, out of reach, protected): move on instead of hanging here.
            this.skippedTarget = this.miningTarget;
            this.skipTimer.reset();
         }
         if (stuck || !this.isTargetBlock(state) || this.isInsideSafeRange(this.miningTarget) || this.distanceToSqr(this.miningTarget) > this.getEffectiveRange() * this.getEffectiveRange()) {
            ClientAccess.cnclientMinecraft.gameMode.stopDestroyBlock();
            this.miningTarget = null;
            this.miningStarted = false;
         }
      }

      if (this.miningTarget == null) {
         if (!this.delayTimer.hasElapsed(this.delaySetting.getValue())) {
            return;
         }
         this.miningTarget = this.findTarget();
         if (this.miningTarget == null) {
            return;
         }
         this.miningStarted = false;
         this.miningTimer.reset();
      }

      Direction direction = this.hitDirection(this.miningTarget);
      if (this.rotateSetting.getValue()) {
         ClientContext.rotationManager.requestRotation(
            RotationManager.getRotationsToPosition(Vec3.atCenterOf(this.miningTarget)), 40
         );
      }
      if (!this.miningStarted) {
         ClientAccess.cnclientMinecraft.gameMode.startDestroyBlock(this.miningTarget, direction);
         this.miningStarted = true;
      } else {
         ClientAccess.cnclientMinecraft.gameMode.continueDestroyBlock(this.miningTarget, direction);
      }
      ClientAccess.cnclientMinecraft.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
      this.delayTimer.reset();
   }

   private BlockPos findTarget() {
      Vec3 eye = ClientAccess.cnclientMinecraft.player.getEyePosition();
      double range = this.getEffectiveRange();
      double bestDistance = Double.MAX_VALUE;
      BlockPos best = null;
      BlockPos origin = ClientAccess.cnclientMinecraft.player.blockPosition();
      int radius = (int)Math.ceil(range);

      for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -radius, -radius), origin.offset(radius, radius, radius))) {
         BlockPos candidate = pos.immutable();
         if (eye.distanceToSqr(Vec3.atCenterOf(candidate)) > range * range) {
            continue;
         }
         if (!this.isTargetBlock(ClientAccess.cnclientMinecraft.level.getBlockState(candidate))) {
            continue;
         }
         if (this.isInsideSafeRange(candidate)) {
            continue;
         }
         if (candidate.equals(this.skippedTarget) && !this.skipTimer.hasElapsed(5000L)) {
            continue;
         }
         double distance = eye.distanceToSqr(Vec3.atCenterOf(candidate));
         if (distance < bestDistance) {
            bestDistance = distance;
            best = candidate;
         }
      }
      return best;
   }

   private boolean isTargetBlock(BlockState state) {
      Block block = state.getBlock();
      if (block instanceof ShulkerBoxBlock) {
         return this.shulkersSetting.getValue();
      }
      if (block instanceof EnderChestBlock) {
         return this.enderChestsSetting.getValue();
      }
      if (block instanceof ChestBlock) {
         return this.chestsSetting.getValue();
      }
      return block instanceof BarrelBlock && this.barrelsSetting.getValue();
   }

   /** The server rejects block breaking beyond the player's interaction range, so never target past it. */
   private double getEffectiveRange() {
      double reach = ClientAccess.cnclientMinecraft.player.blockInteractionRange();
      return Math.min(this.rangeSetting.getValue(), reach);
   }

   /** Storage blocks closer than SafeRange to the player are left alone (e.g. your own kit). */
   private boolean isInsideSafeRange(BlockPos pos) {
      float safeRange = this.safeRangeSetting.getValue();
      return safeRange > 0.0F && ClientAccess.cnclientMinecraft.player.position().distanceToSqr(Vec3.atCenterOf(pos)) < safeRange * safeRange;
   }

   private double distanceToSqr(BlockPos pos) {
      return ClientAccess.cnclientMinecraft.player.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos));
   }

   private Direction hitDirection(BlockPos pos) {
      Vec3 eye = ClientAccess.cnclientMinecraft.player.getEyePosition();
      double dx = eye.x - pos.getX() - 0.5D;
      double dy = eye.y - pos.getY() - 0.5D;
      double dz = eye.z - pos.getZ() - 0.5D;
      double ax = Math.abs(dx);
      double ay = Math.abs(dy);
      double az = Math.abs(dz);
      if (ax >= ay && ax >= az) {
         return dx > 0.0D ? Direction.EAST : Direction.WEST;
      }
      if (ay >= ax && ay >= az) {
         return dy > 0.0D ? Direction.UP : Direction.DOWN;
      }
      return dz > 0.0D ? Direction.SOUTH : Direction.NORTH;
   }
}
