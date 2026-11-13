package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.PlacementModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

public class PistonKickModule extends PlacementModule {
   private final Setting<Float> targetRangeSetting;
   private final Setting<Boolean> ignoreNakedsSetting;
   private final Setting<Boolean> inAirTargetSetting;

   public PistonKickModule() {
      super(
         "PistonKick",
         "Uses pistons to push enemies out of their comfort zone.",
         ModuleCategory.COMBAT,
         new String[0]
      );
      this.targetRangeSetting = this.add(new NumberSetting<>("TargetRange", 6.0F, 1.0F, 12.0F).withUnit("m"));
      this.ignoreNakedsSetting = this.add(new BooleanSetting("IgnoreNakeds", false));
      this.inAirTargetSetting = this.add(new BooleanSetting("InAirTarget", true));
      this.placementJumpSetting.setDefaultValue(false);
      this.placementRotateSetting.setDefaultValue(true);
      this.ignoreMissingPlacementBlocks();
      this.setDisableOnRespawn(true);
   }

   @Override
   protected InventoryUtils.SwapSlot findPlacementSwapSlot() {
      return InventoryUtils.findSwapSlot(Items.PISTON, false);
   }

   @Override
   public List<BlockPos> getPlacementPositions() {
      List<BlockPos> positions = new ArrayList<>();
      LocalPlayer localPlayer = ClientAccess.cnclientMinecraft.player;

      for (Player target : ClientAccess.cnclientMinecraft.level.players()) {
         if (target == localPlayer
            || !target.isAlive()
            || ClientContext.socialRegistry.isFriendPlayer(target)
            || target.distanceTo(localPlayer) > this.targetRangeSetting.getValue()) {
            continue;
         }
         if (this.ignoreNakedsSetting.getValue() && !PlayerStateUtils.hasArmor(target)) {
            continue;
         }
         if (!this.inAirTargetSetting.getValue() && !target.onGround()) {
            continue;
         }

         for (BlockPos occupied : PlayerStateUtils.getOccupiedBlockPositions(target)) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
               BlockPos sidePosition = occupied.relative(direction);
               if (!ClientAccess.cnclientMinecraft.level.getBlockState(sidePosition).canBeReplaced()) {
                  continue;
               }

               BlockPos supportPosition = sidePosition.below();
               if (!ClientAccess.cnclientMinecraft.level.getBlockState(supportPosition).is(Blocks.OBSIDIAN)
                  && !ClientAccess.cnclientMinecraft.level.getBlockState(supportPosition).is(Blocks.BEDROCK)) {
                  continue;
               }

               positions.add(sidePosition);
               if (!target.isShiftKeyDown()
                  && ClientAccess.cnclientMinecraft.level.getBlockState(sidePosition.above()).canBeReplaced()) {
                  positions.add(sidePosition.above());
               }
            }
         }
      }

      return positions;
   }

   @Override
   protected void onPlacementAttempt(BlockPos blockPos, boolean placementFailed) {
      if (placementFailed) {
         return;
      }
      if (!ClientAccess.cnclientMinecraft.level.getBlockState(blockPos).is(Blocks.PISTON)) {
         return;
      }
      this.powerPiston(blockPos);
   }

   private void powerPiston(BlockPos pistonPosition) {
      InventoryUtils.SwapSlot redstoneSlot = InventoryUtils.findSwapSlot(Items.REDSTONE_BLOCK, false);
      if (!redstoneSlot.isFound()) {
         return;
      }

      List<BlockPos> powerPositions = new ArrayList<>();
      BlockState pistonState = ClientAccess.cnclientMinecraft.level.getBlockState(pistonPosition);
      if (pistonState.is(Blocks.PISTON)) {
         Direction facing = pistonState.getValue(DirectionalBlock.FACING);
         powerPositions.add(pistonPosition.relative(facing.getOpposite()));
         for (Direction direction : Direction.values()) {
            if (direction.getAxis() != facing.getAxis()) {
               powerPositions.add(pistonPosition.relative(direction));
            }
         }
      } else {
         for (Direction direction : Direction.values()) {
            powerPositions.add(pistonPosition.relative(direction));
         }
      }

      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      int previousSlot = player.getInventory().getSelectedSlot();
      InventoryUtils.swapTo(redstoneSlot);
      try {
         for (BlockPos supportPosition : powerPositions) {
            if (!ClientAccess.cnclientMinecraft.level.getBlockState(supportPosition).canBeReplaced()) {
               continue;
            }

            Direction placementFace = BlockInteractionUtils.findSupportDirection(supportPosition, false);
            if (placementFace == null) {
               continue;
            }

            if (BlockInteractionUtils.placeBlockIgnoringCrystals(
               supportPosition,
               supportPosition.getCenter(),
               placementFace,
               false,
               InteractionHand.MAIN_HAND,
               redstoneSlot.getStack()
            )) {
               break;
            }
         }
      } finally {
         InventoryUtils.swapBack(previousSlot, redstoneSlot);
      }
   }
}
