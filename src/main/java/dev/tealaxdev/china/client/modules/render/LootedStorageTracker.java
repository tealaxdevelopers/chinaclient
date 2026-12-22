package dev.tealaxdev.china.client.modules.render;

import dev.tealaxdev.china.client.utils.math.MathConstants;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeUseItemOnEvent;
import java.awt.Color;
import java.util.Set;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
public class LootedStorageTracker implements ClientAccess {
   private static final Color LOOTED_COLOR;
   private final Set<BlockPos> lootedPositions;
   private ClientLevel trackedLevel;
   public static Color getLootedColor() {
      return LOOTED_COLOR;
   }

   /**
    * Chest coordinates only mean something inside the level they were looted
    * in. Without this the set survives a disconnect or a dimension change and
    * every chest that happens to sit on a previously looted coordinate is
    * reported as looted on the next server.
    */
   private void resetOnLevelChange() {
      ClientLevel currentLevel = ClientAccess.mc().level;
      if (currentLevel != this.trackedLevel) {
         this.trackedLevel = currentLevel;
         this.lootedPositions.clear();
      }
   }

   void onBlockUpdate(BlockPos position, BlockState state) {
      this.resetOnLevelChange();
      if (state.isAir()) {
         this.lootedPositions.remove(position);
      } else {
         EnumProperty typeProperty = ChestBlock.TYPE;
         ChestType selectedChestType;
         if (state.hasProperty(typeProperty)) {
            EnumProperty chestTypeProperty = ChestBlock.TYPE;
            selectedChestType = (ChestType)state.getValue(chestTypeProperty);
         } else {
            selectedChestType = ChestType.SINGLE;
         }
         ChestType chestType = selectedChestType;
         if (chestType != ChestType.SINGLE) {
            Set<BlockPos> positionsToCheck = this.lootedPositions;
            Direction partnerDirection = this.getPartnerDirection(chestType, state);
            if (positionsToCheck.contains(position.relative(partnerDirection))) {
               // ClientboundSectionBlocksUpdatePacket#runUpdates hands over one
               // MutableBlockPos reused for every entry: storing the live cursor
               // would change its hash as it moves and corrupt the set.
               this.lootedPositions.add(position.immutable());
            }
         }
      }
   }

   public LootedStorageTracker() {
      // Block updates arrive on the packet thread while the ESP render thread
      // reads isLooted(): a plain HashSet raced and could corrupt on resize.
      this.lootedPositions = java.util.concurrent.ConcurrentHashMap.newKeySet(100);
   }

   static {
      LOOTED_COLOR = new Color(217,199,255);
   }

   public boolean isLooted(BlockEntity blockEntity) {
      this.resetOnLevelChange();
      if (this.isTrackedStorage(blockEntity)) {
         Set<BlockPos> positions = this.lootedPositions;
         if (positions.contains(blockEntity.getBlockPos())) {
            return true;
         }
      }
      return false;
   }

   private Direction getPartnerDirection(ChestType chestType, BlockState state) {
      EnumProperty facingProperty = ChestBlock.FACING;
      Direction facing = (Direction)state.getValue(facingProperty);
      float facingYaw = facing.toYRot();
      int yawOffset = MathConstants.NINETY_DEGREES;
      float partnerYaw = facingYaw + yawOffset * (chestType == ChestType.LEFT ? 1 : -1);
      double wrappedYaw = Mth.wrapDegrees(partnerYaw);
      return Direction.fromYRot(wrappedYaw);
   }

   private boolean isTrackedStorage(BlockEntity blockEntity) {
      return blockEntity instanceof ChestBlockEntity || blockEntity instanceof BarrelBlockEntity;
   }
   void onUseItemOn(MultiPlayerGameModeUseItemOnEvent event) {
      if (!event.isCancelled()) {
         this.resetOnLevelChange();
         LocalPlayer sneakCheckPlayer = ClientAccess.mc().player;
         if (!sneakCheckPlayer.isShiftKeyDown()) {
            BlockHitResult hit = event.getHitResult();
            BlockPos position = hit.getBlockPos();
            ClientLevel entityLevel = ClientAccess.mc().level;
            BlockEntity blockEntity = entityLevel.getBlockEntity(position);
            if (this.isTrackedStorage(blockEntity)) {
               if (this.lootedPositions.contains(position)) {
                  return;
               }
               ClientLevel stateLevel = ClientAccess.mc().level;
               BlockState state = stateLevel.getBlockState(position);
               EnumProperty typeProperty = ChestBlock.TYPE;
               ChestType selectedChestType;
               if (state.hasProperty(typeProperty)) {
                  EnumProperty chestTypeProperty = ChestBlock.TYPE;
                  selectedChestType = (ChestType)state.getValue(chestTypeProperty);
               } else {
                  selectedChestType = ChestType.SINGLE;
               }
               ChestType chestType = selectedChestType;
               if (chestType != ChestType.SINGLE) {
                  Set<BlockPos> positionsToMark = this.lootedPositions;
                  Direction partnerDirection = this.getPartnerDirection(chestType, state);
                  positionsToMark.add(position.relative(partnerDirection));
               }
               this.lootedPositions.add(position);
            }
            return;
         }
      }
   }
}
