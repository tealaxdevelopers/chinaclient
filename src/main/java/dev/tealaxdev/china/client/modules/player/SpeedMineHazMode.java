package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeStartDestroyBlockEvent;
import dev.tealaxdev.china.client.settings.options.SpeedMineAutoSwapChoice;
import dev.tealaxdev.china.client.settings.options.SpeedMineValue121Choice;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * HAZ SpeedMine mode. Packet mines the clicked block at best tool speed with a
 * Grim decoy, then rebreaks it. A second block can run at the same time: the
 * first target is demoted to the secondary slot and finished later.
 */
final class SpeedMineHazMode {
   private static final int DECOY_Y_OFFSET = 2000;
   private static final double GRIM_MIN_EYE = 0.4;
   private static final double GRIM_MAX_EYE = 1.62;
   private static final int SECONDARY_TIMEOUT = 10;
   private static final double BREAK_AHEAD_EDGE = 0.05;

   private final SpeedMineModule owner;

   private BlockPos pos;
   private Direction direction;
   private int ticks;
   private double progress;
   private boolean started;
   private boolean finished;

   private BlockPos secondaryPos;
   private int secondaryTicks;
   private boolean secondaryHolding;
   private boolean secondarySilent;
   private boolean secondaryDesync;
   private int secondaryHeldSlot;
   private int secondaryRestoreSlot;
   private double secondaryProgress;

   private int stopCooldown;
   private long lastStopMs;
   private double delayBalance;

   SpeedMineHazMode(SpeedMineModule owner) {
      this.owner = owner;
   }

   void handleStartDestroy(MultiPlayerGameModeStartDestroyBlockEvent event) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || ClientAccess.mc().level == null) {
         return;
      }
      if (player.isCreative() || player.isSpectator()) {
         return;
      }
      if (!this.owner.isBlockAllowed(event.getPos())) {
         return;
      }
      event.cancel();

      if (this.isMining(event.getPos())) {
         return;
      }

      // Start the block behind first so it gets demoted to the secondary slot
      // and finishes on its own while the clicked block runs as the primary.
      BlockPos ahead = this.breakAheadPos(event.getPos());
      if (ahead != null) {
         this.startMine(ahead, this.validFace(ahead));
      }

      this.startMine(event.getPos(), event.getDirection());
   }

   void reset() {
      if (this.pos != null && this.started && !this.finished) {
         this.abortBreak();
      }
      this.clearSecondary();
      this.clearMine();
      this.pos = null;
      this.direction = null;
      this.stopCooldown = 0;
      this.delayBalance = 0;
      this.lastStopMs = 0;
   }

   private BlockPos breakAheadPos(BlockPos target) {
      LocalPlayer player = ClientAccess.mc().player;
      if (!this.owner.hazBreakAheadSetting.getValue() || !this.owner.hazDoubleBreakSetting.getValue()) {
         return null;
      }
      if (this.secondaryPos != null || this.pos != null && this.started && !this.finished) {
         return null;
      }

      Vec3 eye = player.getEyePosition();
      Vec3 dir = player.getLookAngle();
      AABB box = new AABB(target);

      double tEnter = Double.NEGATIVE_INFINITY;
      double tExit = Double.POSITIVE_INFINITY;
      Direction exitFace = null;

      for (Direction.Axis axis : Direction.Axis.values()) {
         double d = axis.choose(dir.x, dir.y, dir.z);
         double o = axis.choose(eye.x, eye.y, eye.z);
         double min = axis.choose(box.minX, box.minY, box.minZ);
         double max = axis.choose(box.maxX, box.maxY, box.maxZ);
         if (Math.abs(d) < 1.0E-7) {
            if (o < min || o > max) {
               return null;
            }
            continue;
         }
         double t1 = (min - o) / d;
         double t2 = (max - o) / d;
         double near = Math.min(t1, t2);
         double far = Math.max(t1, t2);
         if (near > tEnter) {
            tEnter = near;
         }
         if (far < tExit) {
            tExit = far;
            exitFace = Direction.fromAxisAndDirection(
               axis, d > 0 ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE);
         }
      }
      if (exitFace == null || tEnter > tExit || tExit <= 0) {
         return null;
      }

      // Reject exits that hug the border of the face, those are corner grazes.
      Vec3 exit = eye.add(dir.scale(tExit));
      for (Direction.Axis axis : Direction.Axis.values()) {
         if (axis == exitFace.getAxis()) {
            continue;
         }
         double p = axis.choose(exit.x, exit.y, exit.z)
            - axis.choose(target.getX(), target.getY(), target.getZ());
         if (p < BREAK_AHEAD_EDGE || p > 1 - BREAK_AHEAD_EDGE) {
            return null;
         }
      }

      BlockPos ahead = target.relative(exitFace);
      if (!this.owner.isInMiningRange(ahead)) {
         return null;
      }
      BlockState state = ClientAccess.mc().level.getBlockState(ahead);
      if (state.isAir() || !this.owner.isBlockAllowed(ahead) || !WorldUtils.canMineBlock(ahead)) {
         return null;
      }
      return ahead;
   }

   private void startMine(BlockPos target, Direction dir) {
      if (this.pos != null && this.started && !this.finished) {
         if (!this.owner.hazDoubleBreakSetting.getValue() || this.secondaryPos != null || !this.demote()) {
            this.abortBreak();
         }
      }

      this.pos = target.immutable();
      this.direction = dir;
      this.ticks = 0;
      this.progress = 0;
      this.started = false;
      this.finished = false;

      if (this.stopCooldown == 0 && this.canBegin()) {
         this.begin();
      }
   }

   private boolean canBegin() {
      long delay = System.currentTimeMillis() - this.lastStopMs;
      if (delay >= 275) {
         return true;
      }
      double cost = (300 - delay) * (this.owner.hazDecoySetting.getValue() ? 2 : 1);
      return this.delayBalance + cost <= 900;
   }

   private void trackStarts(int starts) {
      long delay = System.currentTimeMillis() - this.lastStopMs;
      for (int i = 0; i < starts; i++) {
         if (delay >= 275) {
            this.delayBalance *= 0.9;
         } else {
            this.delayBalance += 300 - delay;
         }
      }
      this.delayBalance = Mth.clamp(this.delayBalance, -1000, 1000);
   }

   private boolean isMining(BlockPos target) {
      return target.equals(this.pos) || target.equals(this.secondaryPos);
   }

   boolean hasActiveTarget() {
      return this.pos != null || this.secondaryPos != null;
   }

   private boolean demote() {
      BlockState state = ClientAccess.mc().level.getBlockState(this.pos);
      if (state.isAir()) {
         return false;
      }
      if (!this.stopBreak(this.bestSlot(state, this.pos), false)) {
         PacketSender.sendPlayerAction(Action.STOP_DESTROY_BLOCK, this.pos, this.validFace(this.pos));
      }
      this.secondaryPos = this.pos;
      this.secondaryTicks = this.ticks;
      this.secondaryHolding = false;
      this.secondarySilent = false;
      this.secondaryDesync = false;
      this.secondaryRestoreSlot = -1;
      this.secondaryProgress = Math.min(this.progress, 1);
      return true;
   }

   private void begin() {
      this.started = true;
      this.trackStarts(this.owner.hazDecoySetting.getValue() ? 2 : 1);
      if (this.faceMargin(this.direction, this.targetBox(this.pos)) <= 0) {
         this.direction = this.validFace(this.pos);
      }
      PacketSender.sendPlayerAction(Action.START_DESTROY_BLOCK, this.pos, this.direction);
      if (this.owner.hazDecoySetting.getValue()) {
         BlockPos decoyPos = this.pos.below(DECOY_Y_OFFSET);
         PacketSender.sendPlayerAction(Action.START_DESTROY_BLOCK, decoyPos, this.validFace(decoyPos));
      }
      if (this.owner.hazSwingSetting.getValue()) {
         PacketSender.sendSwing(InteractionHand.MAIN_HAND);
      }
   }

   void tick() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || ClientAccess.mc().level == null) {
         return;
      }

      if (this.stopCooldown > 0) {
         this.stopCooldown--;
      }

      this.tickSecondary();

      if (this.pos == null) {
         return;
      }

      if (!this.owner.isInMiningRange(this.pos)) {
         if (this.started && !this.finished) {
            this.abortBreak();
         }
         this.clearMine();
         return;
      }

      BlockState state = ClientAccess.mc().level.getBlockState(this.pos);

      if (!this.started) {
         if (state.isAir() || !this.owner.isBlockAllowed(this.pos)) {
            this.clearMine();
            return;
         }
         if (this.stopCooldown > 0 || !this.canBegin()) {
            return;
         }
         this.direction = this.validFace(this.pos);
         this.begin();
         return;
      }

      if (!this.finished) {
         if (state.isAir()) {
            this.clearMine();
            return;
         }

         int slot = this.bestSlot(state, this.pos);
         double delta = this.breakDelta(slot, state);
         if (delta <= 0) {
            this.abortBreak();
            this.clearMine();
            return;
         }

         this.ticks++;
         this.progress = Math.max(this.ticks - this.owner.hazFudgeTicksSetting.getValue(), 0) * delta;
         float threshold = this.owner.hazThresholdSetting.getValue();
         float renderProgress = (float) Math.min(this.progress / threshold, 1.0);
         this.owner.setHazRenderProgress(this.pos, renderProgress);
         if (this.progress >= threshold) {
            this.finished = this.stopBreak(slot, true);
            if (this.finished) {
               this.owner.setHazRenderProgress(this.pos, 1.0F);
            }
         }
         return;
      }

      if (!this.owner.hazRebreakSetting.getValue()) {
         this.clearMine();
         return;
      }
      if (state.isAir()) {
         return;
      }
      this.stopBreak(this.bestSlot(state, this.pos), true);
   }

   private void tickSecondary() {
      if (this.secondaryPos == null) {
         return;
      }

      BlockState state = ClientAccess.mc().level.getBlockState(this.secondaryPos);
      if (state.isAir()) {
         this.clearSecondary();
         return;
      }

      this.secondaryTicks++;
      int slot = this.bestSlot(state, this.secondaryPos);
      double delta = this.breakDelta(slot, state);
      if (delta <= 0) {
         this.clearSecondary();
         return;
      }

      int expected = Mth.ceil(1.0 / delta) - 1;
      this.secondaryProgress = Math.min(this.secondaryTicks * delta, 1);
      this.owner.setHazRenderProgress(this.secondaryPos, (float) this.secondaryProgress);

      if (this.secondaryTicks > expected + SECONDARY_TIMEOUT) {
         this.clearSecondary();
         return;
      }

      if (this.secondaryTicks >= expected - 1 && !this.secondaryHolding) {
         this.holdSecondaryTool(slot);
      }
   }

   private void holdSecondaryTool(int slot) {
      int held = this.heldSlot();
      if (slot == held) {
         this.secondaryHolding = true;
         this.secondarySilent = false;
         this.secondaryRestoreSlot = -1;
         return;
      }
      if (!this.canSwap()) {
         return;
      }
      this.secondaryHolding = true;
      this.secondaryHeldSlot = slot;
      this.secondaryRestoreSlot = held;
      this.secondaryDesync = false;
      if (this.silentSwapAllowed()) {
         this.secondarySilent = true;
         InventoryUtils.swapIntoSelectedSlot(slot);
      } else if (this.owner.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.SILENT) {
         // Silent without Alternative: tell only the server about the tool slot.
         // The delayed break ticks with the tool while the client keeps the
         // old slot, so the hotbar does not switch.
         this.secondarySilent = false;
         this.secondaryDesync = true;
         PacketSender.sendSelectedSlot(slot);
      } else {
         this.secondarySilent = false;
         InventoryUtils.selectHotbarSlotForPlacement(slot);
      }
   }

   private void clearSecondary() {
      if (this.secondaryHolding) {
         if (this.secondarySilent) {
            if (this.heldSlot() == this.secondaryHeldSlot) {
               InventoryUtils.swapIntoSelectedSlot(this.secondaryHeldSlot);
            }
         } else if (this.secondaryDesync) {
            // Put the server back on the slot the client shows.
            PacketSender.sendSelectedSlot(this.heldSlot());
         } else if (this.secondaryRestoreSlot != -1 && this.heldSlot() == this.secondaryHeldSlot) {
            InventoryUtils.selectHotbarSlotForPlacement(this.secondaryRestoreSlot);
         }
      }
      if (this.secondaryPos != null) {
         this.owner.removeHazRenderEntry(this.secondaryPos);
      }
      this.secondaryPos = null;
      this.secondaryTicks = 0;
      this.secondaryHolding = false;
      this.secondarySilent = false;
      this.secondaryDesync = false;
      this.secondaryRestoreSlot = -1;
      this.secondaryProgress = 0;
   }

   private boolean stopBreak(int slot, boolean cooldown) {
      // Do not steal the hand from an active eat or from the secondary tool hold.
      if (this.secondaryHolding) {
         return false;
      }
      if (this.owner.hazPauseOnEatSetting.getValue() && this.owner.isMainHandConsuming()) {
         return false;
      }

      SpeedMineAutoSwapChoice swapMode = this.owner.autoSwapModeSetting.getValue();
      int held = this.heldSlot();
      boolean doSwap = swapMode != SpeedMineAutoSwapChoice.NONE && slot != held;
      boolean silent = swapMode == SpeedMineAutoSwapChoice.SILENT;
      boolean silentInventory = silent && this.owner.isAlternativeAllowed();
      boolean tickMode = silent && this.owner.value121Setting.getValue() == SpeedMineValue121Choice.TICK;
      BlockPos target = this.pos;
      Direction face = this.validFace(target);

      if (doSwap) {
         if (silentInventory) {
            InventoryUtils.swapIntoSelectedSlot(slot);
         } else {
            InventoryUtils.selectHotbarSlotForPlacement(slot);
         }
      }

      if (cooldown) {
         this.stopCooldown = this.owner.hazBreakDelaySetting.getValue();
      }
      PacketSender.sendPlayerAction(Action.STOP_DESTROY_BLOCK, target, face);
      if (this.owner.hazSwingSetting.getValue()) {
         PacketSender.sendSwing(InteractionHand.MAIN_HAND);
      }

      if (doSwap) {
         int restoreSlot = held;
         if (silentInventory) {
            if (tickMode) {
               Runnable delayed = () -> {
                  PacketSender.sendPlayerAction(Action.STOP_DESTROY_BLOCK, target, face);
                  InventoryUtils.swapIntoSelectedSlot(slot);
               };
               ClientContext.taskScheduler.scheduleRotationTask(delayed, 1);
            } else {
               InventoryUtils.swapIntoSelectedSlot(slot);
            }
         } else if (silent) {
            // Silent mode without alternative: normal hotbar select, but the
            // previous slot goes back at once, so the switch stays out of sight.
            if (tickMode) {
               Runnable delayed = () -> {
                  PacketSender.sendPlayerAction(Action.STOP_DESTROY_BLOCK, target, face);
                  InventoryUtils.selectHotbarSlotForPlacement(restoreSlot);
               };
               ClientContext.taskScheduler.scheduleRotationTask(delayed, 1);
            } else {
               InventoryUtils.selectHotbarSlotForPlacement(restoreSlot);
            }
         } else if (this.owner.swapBackSetting.getValue()) {
            Runnable restoreTask = () -> InventoryUtils.selectHotbarSlotForPlacement(restoreSlot);
            ClientContext.taskScheduler.scheduleRotationTask(restoreTask, 1);
         }
      }
      return true;
   }

   void onSelectedSlotChange() {
      if (this.pos == null || !this.started || this.finished) {
         return;
      }
      if (!this.owner.isAlternativeAllowed()
         || this.owner.autoSwapModeSetting.getValue() != SpeedMineAutoSwapChoice.SILENT
         || !this.owner.swapResetSetting.getValue()) {
         return;
      }
      // A selected-slot change restarts the attempt, same as the Normal mode.
      this.started = false;
      this.ticks = 0;
      this.progress = 0;
   }

   private void abortBreak() {
      PacketSender.sendPlayerAction(Action.ABORT_DESTROY_BLOCK, this.pos, Direction.DOWN);
   }

   private boolean canSwap() {
      return this.owner.autoSwapModeSetting.getValue() != SpeedMineAutoSwapChoice.NONE;
   }

   private boolean silentSwapAllowed() {
      return this.owner.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.SILENT
         && this.owner.isAlternativeAllowed();
   }

   private int heldSlot() {
      return ClientAccess.mc().player.getInventory().getSelectedSlot();
   }

   private double breakDelta(int slot, BlockState state) {
      LocalPlayer player = ClientAccess.mc().player;
      ItemStack stack = player.getInventory().getItem(slot);
      // 1.21 Slow: the estimate uses the unenchanted tool while the tool is not held.
      if (this.owner.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.SILENT
         && this.owner.value121Setting.getValue() == SpeedMineValue121Choice.SLOW
         && slot != this.heldSlot()) {
         stack = new ItemStack(stack.getItem());
      }
      return WorldUtils.getBreakProgress(stack, state, this.owner.effectiveOnGround(player.onGround()), this.owner.isAirMineActive());
   }

   private Direction validFace(BlockPos target) {
      AABB box = this.targetBox(target);

      Direction best = Direction.UP;
      double bestMargin = -Double.MAX_VALUE;
      for (Direction dir : Direction.values()) {
         double margin = this.faceMargin(dir, box);
         if (margin > bestMargin) {
            bestMargin = margin;
            best = dir;
         }
      }
      return best;
   }

   private double faceMargin(Direction dir, AABB box) {
      LocalPlayer player = ClientAccess.mc().player;
      Vec3 now = player.position();
      Vec3 prev = new Vec3(player.xo, player.yo, player.zo);
      return Math.min(this.feetMargin(dir, box, now), this.feetMargin(dir, box, prev));
   }

   private double feetMargin(Direction dir, AABB box, Vec3 feet) {
      return switch (dir) {
         case UP -> feet.y + GRIM_MAX_EYE - box.maxY;
         case DOWN -> box.minY - (feet.y + GRIM_MIN_EYE);
         case EAST -> feet.x - box.maxX;
         case WEST -> box.minX - feet.x;
         case SOUTH -> feet.z - box.maxZ;
         case NORTH -> box.minZ - feet.z;
      };
   }

   private AABB targetBox(BlockPos target) {
      BlockState state = ClientAccess.mc().level.getBlockState(target);
      VoxelShape shape = state.getShape(ClientAccess.mc().level, target);
      return shape.isEmpty() ? new AABB(target) : shape.bounds().move(target);
   }

   private int bestSlot(BlockState state, BlockPos target) {
      LocalPlayer player = ClientAccess.mc().player;
      int best = player.getInventory().getSelectedSlot();
      double bestDelta = this.breakDelta(best, state);
      for (int i = 0; i < 9; i++) {
         double delta = this.breakDelta(i, state);
         if (delta > bestDelta) {
            best = i;
            bestDelta = delta;
         }
      }
      return best;
   }

   private void clearMine() {
      if (this.pos != null) {
         this.owner.removeHazRenderEntry(this.pos);
      }
      this.pos = null;
      this.direction = null;
      this.ticks = 0;
      this.progress = 0;
      this.started = false;
      this.finished = false;
   }
}
