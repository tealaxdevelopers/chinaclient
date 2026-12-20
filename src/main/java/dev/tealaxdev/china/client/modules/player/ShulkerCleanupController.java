package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;

import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity.AnimationStatus;
import net.minecraft.world.phys.Vec3;

public class ShulkerCleanupController extends ChestStealerController {
   private static final long BREAK_TIMEOUT_MILLIS = 5000L;
   private final ElapsedTimer breakTimer = new ElapsedTimer();
   private boolean wasShulkerScreenOpen;
   private BlockPos breakingPosition;
   private Direction breakingDirection;

   public ShulkerCleanupController(ChestStealerModule module) {
      super(module);
   }

   private BlockPos findOpenShulkerToBreak() {
      BlockPos nearestPosition = null;

      double nearestDistance = 999.0D;

      for (Object loadedEntity : WorldUtils.getLoadedBlockEntities()) {
         BlockEntity blockEntity = (BlockEntity)loadedEntity;
         if (blockEntity instanceof ShulkerBoxBlockEntity shulker) {
            if (shulker.getAnimationStatus() != AnimationStatus.CLOSED) {
               Vec3 eyePosition = ClientAccess.mc().player.getEyePosition();
               Vec3 shulkerCenter = blockEntity.getBlockPos().getCenter();
               double distance = eyePosition.distanceTo(shulkerCenter);
               if (distance < nearestDistance) {
                  if (distance <= 5.0D) {
                     nearestDistance = distance;
                     nearestPosition = blockEntity.getBlockPos();
                  }
               }
            }
         }
      }

      return nearestPosition;
   }

   public void tick() {
      boolean shulkerScreenOpen = ClientAccess.mc().screen instanceof ShulkerBoxScreen;
      if (this.wasShulkerScreenOpen && !shulkerScreenOpen) {
         BlockPos position = this.findOpenShulkerToBreak();
         if (position != null) {
            Direction fallbackDirection = Direction.UP;
            Direction direction = (Direction)BlockInteractionUtils.getStrictDirectionsOrFallback(position, fallbackDirection).getFirst();
            MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
            if (gameMode != null) {
               gameMode.startDestroyBlock(position, direction);
               this.breakingPosition = position;
               this.breakingDirection = direction;
               this.breakTimer.reset();
            }
         }
      }

      this.wasShulkerScreenOpen = shulkerScreenOpen;
      this.continueBreaking();
   }

   /**
    * startDestroyBlock only starts the break. Without continued attack input
    * (which a module-driven break never has) the shulker never broke outside
    * creative, so keep calling continueDestroyBlock until the block is gone
    * or the break times out.
    */
   private void continueBreaking() {
      BlockPos position = this.breakingPosition;
      if (position == null) {
         return;
      }
      MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
      if (gameMode == null || ClientAccess.mc().player == null || ClientAccess.mc().level == null) {
         this.breakingPosition = null;
         this.breakingDirection = null;
         return;
      }
      if (!ClientAccess.mc().level.getBlockState(position).isAir()) {
         if (!this.breakTimer.hasElapsed(BREAK_TIMEOUT_MILLIS)) {
            gameMode.continueDestroyBlock(position, this.breakingDirection);
            return;
         }
         gameMode.stopDestroyBlock();
      }
      this.breakingPosition = null;
      this.breakingDirection = null;
   }

   /** Clears the screen-edge state so re-enable cannot break a nearby shulker. */
   public void reset() {
      this.wasShulkerScreenOpen = false;
      this.breakingPosition = null;
      this.breakingDirection = null;
   }

}
